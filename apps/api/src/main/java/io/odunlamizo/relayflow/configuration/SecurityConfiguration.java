package io.odunlamizo.relayflow.configuration;

// Docs: docs/codebase-components.md#securityconfiguration

import com.fasterxml.jackson.databind.ObjectMapper;
import io.odunlamizo.relayflow.authentication.ApiKeyAuthenticationFilter;
import io.odunlamizo.relayflow.authentication.EmailPasswordUserDetailsService;
import io.odunlamizo.relayflow.authentication.GoogleLoginHandler;
import io.odunlamizo.relayflow.authentication.OAuth2UserProvisioningService;
import io.odunlamizo.relayflow.publicapi.PublicApiAuthenticationEntryPoint;
import io.odunlamizo.relayflow.publicapi.PublicApiProblemWriter;
import io.odunlamizo.relayflow.security.RateLimitFilter;
import io.odunlamizo.relayflow.workspace.repository.WorkspaceApiKeyRepository;
import jakarta.servlet.DispatcherType;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfiguration {

    private final OAuth2UserProvisioningService oauth2UserProvisioningService;

    private final EmailPasswordUserDetailsService emailPasswordUserDetailsService;

    private final GoogleLoginHandler googleLoginHandler;

    public SecurityConfiguration(
            OAuth2UserProvisioningService oauth2UserProvisioningService,
            EmailPasswordUserDetailsService emailPasswordUserDetailsService,
            GoogleLoginHandler googleLoginHandler) {
        this.oauth2UserProvisioningService = oauth2UserProvisioningService;
        this.emailPasswordUserDetailsService = emailPasswordUserDetailsService;
        this.googleLoginHandler = googleLoginHandler;
    }

    @Bean
    static PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(emailPasswordUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());

        return new ProviderManager(provider);
    }

    @Bean
    HttpSessionSecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    @Order(1)
    SecurityFilterChain publicApiFilterChain(
            HttpSecurity http,
            WorkspaceApiKeyRepository apiKeyRepository,
            PublicApiAuthenticationEntryPoint authenticationEntryPoint)
            throws Exception {
        ApiKeyAuthenticationFilter apiKeyFilter = new ApiKeyAuthenticationFilter(apiKeyRepository);

        http.securityMatcher("/public/v1/**")
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(apiKeyFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(
                        exceptionHandling ->
                                exceptionHandling.authenticationEntryPoint(
                                        authenticationEntryPoint))
                .authorizeHttpRequests(authorization -> authorization.anyRequest().authenticated());

        return http.build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Value("${relayflow.auth.google.enabled:false}") boolean googleAuthenticationEnabled)
            throws Exception {
        http.cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(
                        authorization ->
                                authorization
                                        .dispatcherTypeMatchers(
                                                DispatcherType.ASYNC, DispatcherType.ERROR)
                                        .permitAll()
                                        .requestMatchers(
                                                "/health",
                                                "/auth/me",
                                                "/auth/bootstrap-status",
                                                "/auth/bootstrap",
                                                "/auth/signup",
                                                "/auth/login",
                                                "/auth/login/2fa",
                                                "/auth/reset-password/*",
                                                "/telegram/webhook/**",
                                                "/whatsapp/webhook/**",
                                                "/oauth2/authorization/**",
                                                "/login/oauth2/code/**")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.GET, "/invites/*")
                                        .permitAll()
                                        .anyRequest()
                                        .authenticated())
                .exceptionHandling(
                        exceptionHandling ->
                                exceptionHandling.authenticationEntryPoint(
                                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .httpBasic(AbstractHttpConfigurer::disable);

        if (googleAuthenticationEnabled) {
            // Google asks for the openid scope, so its user lookup runs through oidcUserService.
            http.oauth2Login(
                    oauth2 ->
                            oauth2.userInfoEndpoint(
                                            userInformation ->
                                                    userInformation.oidcUserService(
                                                            oauth2UserProvisioningService))
                                    .successHandler(googleLoginHandler)
                                    .failureHandler(googleLoginHandler));
        }

        return http.build();
    }

    @Bean
    FilterRegistrationBean<RateLimitFilter> rateLimitFilterRegistration(
            StringRedisTemplate redis,
            ObjectMapper objectMapper,
            PublicApiProblemWriter problemWriter,
            @Value("${relayflow.ratelimit.enabled:true}") boolean enabled,
            @Value("${relayflow.ratelimit.login.limit:5}") int loginLimit,
            @Value("${relayflow.ratelimit.login.window-seconds:60}") int loginWindowSeconds,
            @Value("${relayflow.ratelimit.signup.limit:10}") int signupLimit,
            @Value("${relayflow.ratelimit.signup.window-seconds:3600}") int signupWindowSeconds,
            @Value("${relayflow.ratelimit.public-api.limit:60}") int publicApiLimit,
            @Value("${relayflow.ratelimit.public-api.window-seconds:60}")
                    int publicApiWindowSeconds,
            @Value("${relayflow.ratelimit.webhook.limit:120}") int webhookLimit,
            @Value("${relayflow.ratelimit.webhook.window-seconds:60}") int webhookWindowSeconds) {
        FilterRegistrationBean<RateLimitFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(
                new RateLimitFilter(
                        redis,
                        objectMapper,
                        problemWriter,
                        enabled,
                        loginLimit,
                        loginWindowSeconds,
                        signupLimit,
                        signupWindowSeconds,
                        publicApiLimit,
                        publicApiWindowSeconds,
                        webhookLimit,
                        webhookWindowSeconds));
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 1);
        registration.addUrlPatterns(
                "/auth/*", "/public/v1/*", "/telegram/webhook/*", "/whatsapp/webhook/*");

        return registration;
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${relayflow.web.base-url:http://localhost:3000}") String webBaseUrl) {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(webBaseUrl));
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
