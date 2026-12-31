# RelayFlow Codebase Components

This document explains the main named parts in the codebase: classes, records, enums, React components, hooks, exported functions, important constants, and contract schemas. It is organized by responsibility rather than folder names.

It intentionally focuses on components that define behavior or shared contracts. Tiny local variables inside a function are not listed unless they carry architectural meaning.

Every source file links to its section with a `// Docs: docs/codebase-components.md#<anchor>` line, and each section links back to its files with a `Source:` line. `hooks/check-codebase-components.mjs`, run by the pre-commit hook, fails when a link in either direction is missing or points at the wrong place, or when a class, record, enum, or exported function, component, or constant isn't described here.

## Table Of Contents

- [Backend Application And Configuration](#backend-application-and-configuration)
  - [`RelayFlowApiApplication`](#relayflowapiapplication)
  - [`SecurityConfiguration`](#securityconfiguration)
  - [`WebConfiguration`](#webconfiguration)
  - [`CredentialEncryptionService`](#credentialencryptionservice)
  - [`HibernateJsonConfiguration`](#hibernatejsonconfiguration)
  - [`RateLimitFilter`](#ratelimitfilter)
  - [`HealthController`](#healthcontroller)
- [Authentication Backend](#authentication-backend)
  - [`AuthenticationController`](#authenticationcontroller)
  - [`AuthenticationService`](#authenticationservice)
  - [`EmailPasswordUserDetailsService`](#emailpassworduserdetailsservice)
  - [`OAuth2UserProvisioningService`](#oauth2userprovisioningservice)
  - [`GoogleLoginHandler`](#googleloginhandler)
  - [`TwoFactorChallengeService`](#twofactorchallengeservice)
  - [`PasswordResetService`](#passwordresetservice)
  - [`PasswordResetToken`](#passwordresettoken)
  - [`ProfileController`](#profilecontroller)
  - [`ProfileService`](#profileservice)
  - [`TwoFactorService`](#twofactorservice)
  - [`SecurityUtils`](#securityutils)
  - [`User`](#user)
  - [`UserIdentity`](#useridentity)
  - [`UserPreferences`](#userpreferences)
  - [`UserMfaMethod`](#usermfamethod)
  - [`TwoFactorChallenge`](#twofactorchallenge)
  - [`AuthenticationProvider`](#authenticationprovider)
  - [`MfaMethodType`](#mfamethodtype)
  - [Auth DTO Records](#auth-dto-records)
  - [Profile DTO Records](#profile-dto-records)
  - [`UserRepository`](#userrepository)
  - [Authentication Satellite Repositories](#authentication-satellite-repositories)
  - [`ApiKeyAuthentication`](#apikeyauthentication)
  - [`ApiKeyAuthenticationFilter`](#apikeyauthenticationfilter)
  - [`AsyncConfiguration`](#asyncconfiguration)
  - [`LoggingConfiguration`](#loggingconfiguration)
  - [`RequestIdFilter`](#requestidfilter)
  - [`RequestIdTaskDecorator`](#requestidtaskdecorator)
  - [`LogfmtLayout`](#logfmtlayout)
  - [`GelfJsonProvider`](#gelfjsonprovider)
  - [`StructuredLogEvents`](#structuredlogevents)
- [Common Backend](#common-backend)
  - [`ResourceNotFoundException`](#resourcenotfoundexception)
  - [`PageResponse`](#pageresponse)
  - [`ErrorResponse`](#errorresponse)
  - [`CommonExceptionHandler`](#commonexceptionhandler)
  - [`MapUtils`](#maputils)
- [Workspace Backend](#workspace-backend)
  - [`WorkspaceController`](#workspacecontroller)
  - [`WorkspaceService`](#workspaceservice)
  - [`WorkspaceMapper`](#workspacemapper)
  - [`WorkspaceAuthorizationService`](#workspaceauthorizationservice)
  - [`ApiKeyService`](#apikeyservice)
  - [`ApiKeyController`](#apikeycontroller)
  - [`SecretService`](#secretservice)
  - [`SecretController`](#secretcontroller)
  - [`WorkspaceInviteService`](#workspaceinviteservice)
  - [`WorkspaceInviteController`](#workspaceinvitecontroller)
- [Workspace Domain Entities And Enums](#workspace-domain-entities-and-enums)
  - [`Workspace`](#workspace)
  - [`ContactFieldDefinition`](#contactfielddefinition)
  - [`WorkspaceProviderSettings`](#workspaceprovidersettings)
  - [`ContactTagDefinition`](#contacttagdefinition)
  - [`WorkspaceMember`](#workspacemember)
  - [`WorkspaceRole`](#workspacerole)
  - [`WorkspacePermission`](#workspacepermission)
  - [`WorkspaceInvite`](#workspaceinvite)
  - [`WorkspaceApiKey`](#workspaceapikey)
  - [`ContactAccess`](#contactaccess)
  - [`WorkspaceSecret`](#workspacesecret)
  - [`ReservedContactField`](#reservedcontactfield)
- [Workspace DTO Records](#workspace-dto-records)
- [Workspace Repositories](#workspace-repositories)
- [Channel Backend](#channel-backend)
  - [`ChannelAccountController`](#channelaccountcontroller)
  - [`ChannelAccountService`](#channelaccountservice)
  - [`ChannelAccountMapper`](#channelaccountmapper)
- [Channel Domain Entities And Enums](#channel-domain-entities-and-enums)
  - [`ChannelAccount`](#channelaccount)
  - [`ChannelProvider`](#channelprovider)
  - [`ChannelAccountStatus`](#channelaccountstatus)
- [Channel DTO Records](#channel-dto-records)
- [Channel Repositories](#channel-repositories)
- [Contact Backend](#contact-backend)
  - [`ContactController`](#contactcontroller)
  - [`ContactService`](#contactservice)
  - [`ContactTagService`](#contacttagservice)
  - [`ContactAccessService`](#contactaccessservice)
  - [`ContactMapper`](#contactmapper)
  - [`ReservedContactFieldResolver`](#reservedcontactfieldresolver)
  - [`ContactDisplayNameSync`](#contactdisplaynamesync)
  - [`ContactAccessController`](#contactaccesscontroller)
  - [`PhoneNumberNormalizer`](#phonenumbernormalizer)
  - [Contact Exceptions](#contact-exceptions)
- [Contact Domain Entities And Enums](#contact-domain-entities-and-enums)
  - [`Contact`](#contact)
  - [`ExternalIdentity`](#externalidentity)
  - [`WhitelistedPhoneNumber`](#whitelistedphonenumber)
- [Contact DTO Records](#contact-dto-records)
- [Contact Repositories](#contact-repositories)
- [Messaging Backend](#messaging-backend)
  - [`MessagingController`](#messagingcontroller)
  - [`MessagingService`](#messagingservice)
  - [`MessagingMapper`](#messagingmapper)
  - [`MessagingExceptionHandler`](#messagingexceptionhandler)
  - [`ConversationLockedException`](#conversationlockedexception)
  - [`ConversationNotFoundException`](#conversationnotfoundexception)
  - [`OutboundMessageEvent`](#outboundmessageevent)
- [Messaging Domain Entities And Enums](#messaging-domain-entities-and-enums)
  - [`Conversation`](#conversation)
  - [`ConversationStatus`](#conversationstatus)
  - [`Message`](#message)
  - [`MessageDirection`](#messagedirection)
  - [`MessageSenderType`](#messagesendertype)
  - [`EscalationType` And `EscalationResolution`](#escalationtype-and-escalationresolution)
  - [`TranscriptionStatus`](#transcriptionstatus)
- [Messaging DTO Records](#messaging-dto-records)
- [Messaging Repositories](#messaging-repositories)
- [Public API Backend](#public-api-backend)
  - [`PublicApiController`](#publicapicontroller)
  - [`PublicApiProblem`](#publicapiproblem)
  - [`PublicApiExceptionResolver`](#publicapiexceptionresolver)
  - [`PublicApiProblemWriter`](#publicapiproblemwriter)
  - [`PublicApiAuthenticationEntryPoint`](#publicapiauthenticationentrypoint)
- [Webhook And Email Backend](#webhook-and-email-backend)
  - [`WebhookService`](#webhookservice)
  - [`WebhookDispatchService`](#webhookdispatchservice)
  - [`WebhookController`](#webhookcontroller)
  - [`WebhookUrlValidator`](#webhookurlvalidator)
  - [Webhook DTO Records](#webhook-dto-records)
  - [`EmailService` And `SmtpEmailService`](#emailservice-and-smtpemailservice)
  - [`WorkspaceWebhook`](#workspacewebhook)
  - [`WebhookEventType`](#webhookeventtype)
  - [`ContactSnapshotBuilder`](#contactsnapshotbuilder)
  - [`ContactSnapshot`](#contactsnapshot)
  - [`ContactMergedPayload`](#contactmergedpayload)
- [SSE Backend](#sse-backend)
  - [`SseController`](#ssecontroller)
  - [`WorkspaceSseService`](#workspacesseservice)
  - [`SseBroadcastEvent`](#ssebroadcastevent)
  - [`SseEventType`](#sseeventtype)
- [Telegram Backend](#telegram-backend)
  - [`TelegramController`](#telegramcontroller)
  - [`TelegramAdapter`](#telegramadapter)
  - [`TelegramWebhookRegistrar`](#telegramwebhookregistrar)
  - [`TelegramFormatter`](#telegramformatter)
  - [`TelegramMediaDownloader`](#telegrammediadownloader)
  - [`TelegramSendException`](#telegramsendexception)
  - [`TelegramExceptionHandler`](#telegramexceptionhandler)
  - [`TelegramFailures`](#telegramfailures)
  - [Telegram DTO Records](#telegram-dto-records)
- [WhatsApp Backend](#whatsapp-backend)
  - [`WhatsAppController`](#whatsappcontroller)
  - [`WhatsAppAdapter`](#whatsappadapter)
  - [`WhatsAppCredentials`](#whatsappcredentials)
  - [`WhatsAppMediaDownloader`](#whatsappmediadownloader)
  - [`WhatsAppSendException`](#whatsappsendexception)
  - [WhatsApp DTO Records](#whatsapp-dto-records)
- [Workflow Backend](#workflow-backend)
  - [`WorkflowController`](#workflowcontroller)
  - [`WorkflowService`](#workflowservice)
  - [`WorkflowGraphValidator`](#workflowgraphvalidator)
  - [`WorkflowValidationException`](#workflowvalidationexception)
  - [`WorkflowExceptionHandler`](#workflowexceptionhandler)
  - [`WorkflowRunCleanupScheduler`](#workflowruncleanupscheduler)
  - [`WorkflowStartupRecovery`](#workflowstartuprecovery)
- [Workflow Domain Entities And Enums](#workflow-domain-entities-and-enums)
  - [`NodeType`](#nodetype)
  - [`WorkflowDefinition`](#workflowdefinition)
  - [`WorkflowRun`](#workflowrun)
  - [`WorkflowRunStep`](#workflowrunstep)
  - [`WorkflowRunStatus`](#workflowrunstatus)
  - [`WorkflowRunStepStatus`](#workflowrunstepstatus)
- [Workflow DTO Records](#workflow-dto-records)
- [Workflow Engine Components](#workflow-engine-components)
  - [`WorkflowEngineService`](#workflowengineservice)
  - [`ExecutionContext`](#executioncontext)
  - [`VariableInterpolator`](#variableinterpolator)
  - [`GraphNode`](#graphnode)
  - [`GraphEdge`](#graphedge)
  - [`NodeExecutor`](#nodeexecutor)
  - [`NodeExecutionResult`](#nodeexecutionresult)
  - [`NodeExecutionException`](#nodeexecutionexception)
  - [Workflow Trigger Events](#workflow-trigger-events)
  - [`WorkflowTriggerListener`](#workflowtriggerlistener)
  - [`WorkflowResumeListener`](#workflowresumelistener)
  - [`ReplyRouter`](#replyrouter)
  - [`VoiceReplyConverter`](#voicereplyconverter)
  - [`WorkflowMessageSender`](#workflowmessagesender)
- [Workflow Node Executors](#workflow-node-executors)
  - [`TriggerNodeExecutor`](#triggernodeexecutor)
  - [`SendMessageNodeExecutor`](#sendmessagenodeexecutor)
  - [`ConditionNodeExecutor`](#conditionnodeexecutor)
  - [`HttpRequestNodeExecutor`](#httprequestnodeexecutor)
  - [`SetVariableNodeExecutor`](#setvariablenodeexecutor)
  - [`SetContactFieldNodeExecutor`](#setcontactfieldnodeexecutor)
  - [`SetContactTagNodeExecutor`](#setcontacttagnodeexecutor)
  - [`WaitForReplyNodeExecutor`](#waitforreplynodeexecutor)
  - [`JumpToNodeExecutor`](#jumptonodeexecutor)
  - [`EndConversationNodeExecutor`](#endconversationnodeexecutor)
- [Hooks](#hooks)
  - [`FeelHookEvaluator`](#feelhookevaluator)
  - [`HookFunctionProvider`](#hookfunctionprovider)
  - [`BuiltInHook`](#builtinhook)
  - [`HookService`](#hookservice)
  - [`HookController`](#hookcontroller)
  - [`Hook`](#hook)
- [Knowledge Sources](#knowledge-sources)
  - [`KnowledgeSourceFetcher`](#knowledgesourcefetcher)
  - [`KnowledgeTemplateRenderer`](#knowledgetemplaterenderer)
  - [`KnowledgeSourceService`](#knowledgesourceservice)
  - [`KnowledgeSourceController`](#knowledgesourcecontroller)
  - [`KnowledgeSource`](#knowledgesource)
  - [Knowledge DTO Records](#knowledge-dto-records)
  - [`KnowledgeSourceRepository`](#knowledgesourcerepository)
- [Broadcasts](#broadcasts)
  - [`BroadcastService`](#broadcastservice)
  - [`BroadcastDispatcher`](#broadcastdispatcher)
  - [`Broadcast`](#broadcast)
  - [Broadcast DTO Records](#broadcast-dto-records)
  - [Broadcast Repositories](#broadcast-repositories)
- [Workflow Repositories](#workflow-repositories)
- [Frontend Route Components](#frontend-route-components)
  - [Root Layout Components](#root-layout-components)
  - [Root Route](#root-route)
  - [Health Route](#health-route)
  - [Auth Pages](#auth-pages)
  - [Setup Page](#setup-page)
  - [Inbox Pages](#inbox-pages)
  - [Workflow Pages](#workflow-pages)
  - [Contacts Pages](#contacts-pages)
  - [Invite Pages](#invite-pages)
  - [Reset Password Page](#reset-password-page)
  - [Profile Pages](#profile-pages)
  - [Settings Pages](#settings-pages)
- [Frontend Common Components](#frontend-common-components)
  - [`Spinner`](#spinner)
  - [`LoadingButton`](#loadingbutton)
  - [`EmptyState`](#emptystate)
  - [`ConfirmModal`](#confirmmodal)
  - [`IconButton`](#iconbutton)
  - [`FormattedText`](#formattedtext)
  - [`PopoverMenu`](#popovermenu)
  - [`DesktopOnly`](#desktoponly)
  - [`InviteStatusMessage`](#invitestatusmessage)
  - [`GoogleIcon`](#googleicon)
  - [`CopyButton`](#copybutton)
  - [`Select`](#select)
- [Frontend Providers](#frontend-providers)
  - [`QueryProvider`](#queryprovider)
  - [`ToastProvider`](#toastprovider)
- [Frontend Workspace Components](#frontend-workspace-components)
  - [`WorkspaceNav`](#workspacenav)
  - [`AppHeader`](#appheader)
  - [`WorkspaceSwitcher`](#workspaceswitcher)
  - [`CreateWorkspaceForm`](#createworkspaceform)
  - [`NoWorkspaceMessage`](#noworkspacemessage)
- [Frontend Inbox Components](#frontend-inbox-components)
  - [`InboxShell`](#inboxshell)
  - [`ConversationList`](#conversationlist)
  - [`ConversationItem`](#conversationitem)
  - [`MessageThread`](#messagethread)
  - [`MessageBubble`](#messagebubble)
  - [`VoicePlayer`](#voiceplayer)
  - [`VoicePlayer.test.tsx`](#voiceplayertesttsx)
  - [`MessageComposer`](#messagecomposer)
- [Frontend Contacts Components](#frontend-contacts-components)
  - [`ContactsShell`](#contactsshell)
  - [`ContactDetailPanel`](#contactdetailpanel)
  - [`ContactTagPill`](#contacttagpill)
  - [`ContactTagEditor`](#contacttageditor)
  - [`MergeContactModal`](#mergecontactmodal)
- [Frontend Profile Components](#frontend-profile-components)
  - [`ProfileShell`](#profileshell)
  - [`ConnectTelegramForm`](#connecttelegramform)
  - [`ConnectWhatsAppForm`](#connectwhatsappform)
- [Frontend Settings Components](#frontend-settings-components)
  - [`SettingsShell`](#settingsshell)
  - [`ChannelsList`](#channelslist)
  - [`MembersList`](#memberslist)
  - [`IntegrationsPanel`](#integrationspanel)
  - [`SecretsPanel`](#secretspanel)
  - [`HooksPanel`](#hookspanel)
  - [`KnowledgeSourcesPanel`](#knowledgesourcespanel)
  - [`KnowledgeSourcesPanel.test.tsx`](#knowledgesourcespaneltesttsx)
  - [`KnowledgeAnswerPreview`](#knowledgeanswerpreview)
  - [`KnowledgeSourcePicker`](#knowledgesourcepicker)
  - [`KnowledgeSourcePicker.test.tsx`](#knowledgesourcepickertesttsx)
  - [`GeneralPanel`](#generalpanel)
  - [`ProvidersPanel`](#providerspanel)
  - [`ProvidersPanel.test.tsx`](#providerspaneltesttsx)
  - [`CreateApiKeyModal`](#createapikeymodal)
  - [`WebhookConfigPanel`](#webhookconfigpanel)
  - [`WebhookSecretModal`](#webhooksecretmodal)
- [Frontend Workflow Builder Components](#frontend-workflow-builder-components)
  - [`WorkflowEditor`](#workfloweditor)
  - [`EditorCanvas`](#editorcanvas)
  - [`NodeConfigPanel`](#nodeconfigpanel)
  - [`VariablePicker`](#variablepicker)
  - [`RunsShell`](#runsshell)
  - [`RunsList`](#runslist)
  - [`RunDetail`](#rundetail)
  - [`WorkflowsShell`](#workflowsshell)
  - [`WorkflowsList`](#workflowslist)
  - [`DeletableEdge`](#deletableedge)
- [Frontend Workflow Node Components](#frontend-workflow-node-components)
  - [`WorkflowNode`](#workflownode)
  - [`TriggerNode`](#triggernode)
  - [`SendMessageNode`](#sendmessagenode)
  - [`ConditionNode`](#conditionnode)
  - [`HttpRequestNode`](#httprequestnode)
  - [`SetVariableNode`](#setvariablenode)
  - [`SetContactFieldNode`](#setcontactfieldnode)
  - [`SetContactTagNode`](#setcontacttagnode)
  - [`OutputLabel`](#outputlabel)
  - [`WaitForReplyNode`](#waitforreplynode)
  - [`JumpToNode`](#jumptonode)
  - [`EndConversationNode`](#endconversationnode)
  - [`nodes/index.ts`](#nodesindexts)
- [Frontend Hooks](#frontend-hooks)
  - [Auth Hooks](#auth-hooks)
  - [Profile Hooks](#profile-hooks)
  - [Workspace Hooks](#workspace-hooks)
  - [Channel Hooks](#channel-hooks)
  - [Contact Hooks](#contact-hooks)
  - [Inbox Hooks](#inbox-hooks)
  - [AI Agent Hooks](#ai-agent-hooks)
  - [Provider Settings Hooks](#provider-settings-hooks)
  - [Workflow Hooks](#workflow-hooks)
  - [Integration Hooks](#integration-hooks)
  - [Knowledge Source Hooks](#knowledge-source-hooks)
- [Frontend API Libraries](#frontend-api-libraries)
  - [`message-formatting.ts`](#message-formattingts)
  - [`insert-at-cursor.ts`](#insert-at-cursorts)
  - [`authentication-api.ts`](#authentication-apits)
  - [`messaging-api.ts`](#messaging-apits)
  - [`server-authentication.ts`](#server-authenticationts)
  - [`workspace-role.ts`](#workspace-rolets)
  - [`server-messaging-api.ts`](#server-messaging-apits)
  - [`error-message.ts`](#error-messagets)
  - [`proxy.ts`](#proxyts)
  - [`api-base-url.ts`](#api-base-urlts)
  - [`api-client.ts`](#api-clientts)
  - [`countries.ts`](#countriests)
- [Frontend Tests](#frontend-tests)
  - [`page.test.tsx`](#pagetesttsx)
  - [`ConversationList.test.tsx`](#conversationlisttesttsx)
  - [`MembersList.test.tsx`](#memberslisttesttsx)
  - [`WorkspaceSwitcher.test.tsx`](#workspaceswitchertesttsx)
  - [`messaging-api.test.ts`](#messaging-apitestts)
  - [`server-messaging-api.test.ts`](#server-messaging-apitestts)
  - [`api-base-url.test.ts`](#api-base-urltestts)
  - [`message-formatting.test.ts`](#message-formattingtestts)
  - [`proxy.test.ts`](#proxytestts)
  - [`DesktopOnly.test.tsx`](#desktoponlytesttsx)
  - [`test/setup.ts`](#testsetupts)
- [Backend Tests](#backend-tests)
- [Contracts And Schemas](#contracts-and-schemas)
  - [`openapi.yaml`](#openapiyaml)
  - [`message-event.schema.json`](#message-eventschemajson)
  - [`webhook-event.schema.json`](#webhook-eventschemajson)
  - [`workflow-definition.schema.json`](#workflow-definitionschemajson)
- [Frontend Configuration Constants](#frontend-configuration-constants)
  - [`tailwind.config.ts`](#tailwindconfigts)
  - [`globals.css`](#globalscss)
  - [`next.config.mjs`, `postcss.config.mjs`, `eslint.config.mjs`, `vitest.config.ts`](#nextconfigmjs-postcssconfigmjs-eslintconfigmjs-vitestconfigts)
- [AI Agent Backend](#ai-agent-backend)
  - [`AiAgentConfiguration`](#aiagentconfiguration)
  - [`AiAgentInvocationLog`](#aiagentinvocationlog)
  - [`ConversationAiDraft`](#conversationaidraft)
  - [`AiAgentConfigurationService`](#aiagentconfigurationservice)
  - [`AiAgentConfigurationsController`](#aiagentconfigurationscontroller)
  - [`AiAgentConfigurationDetailController`](#aiagentconfigurationdetailcontroller)
  - [`ChannelAiAgentConfigurationController`](#channelaiagentconfigurationcontroller)
  - [`ConversationAiDraftController`](#conversationaidraftcontroller)
  - [`ConversationAgentWorkflowController`](#conversationagentworkflowcontroller)
  - [`ManualWorkflowTriggerService`](#manualworkflowtriggerservice)
  - [`AiAgentInvocationSlotClaimer`](#aiagentinvocationslotclaimer)
  - [`AiAgentInvocationService`](#aiagentinvocationservice)
  - [`AiAgentTriggerListener`](#aiagenttriggerlistener)
  - [`AiAgentContextAssembler`](#aiagentcontextassembler)
  - [`ExtractedDataValidator`](#extracteddatavalidator)
  - [`ContactCustomFieldWriter`](#contactcustomfieldwriter)
  - [`AgentWorkflowContext`](#agentworkflowcontext)
  - [`AiAgentInvocationCleanupScheduler`](#aiagentinvocationcleanupscheduler)
  - [`PublishedWorkflowMappings`](#publishedworkflowmappings)
  - [LLM Abstraction](#llm-abstraction)
  - [AI Agent Domain Records](#ai-agent-domain-records)
  - [AI Agent DTO Records](#ai-agent-dto-records)
  - [AI Agent Repositories](#ai-agent-repositories)
- [Plugins](#plugins)
  - [Plugin API](#plugin-api)
  - [Plugin Registry](#plugin-registry)
  - [Official Plugins](#official-plugins)
- [Voice Messages](#voice-messages)
  - [`InboundAudio` And `InboundAudioReceivedEvent`](#inboundaudio-and-inboundaudioreceivedevent)
  - [`ChannelMediaDownloader`](#channelmediadownloader)
  - [`AudioProviderResolver`](#audioproviderresolver)
  - [`VoiceMessageProcessor`](#voicemessageprocessor)
  - [`MessageAudioController` And `MessageAudioService`](#messageaudiocontroller-and-messageaudioservice)
- [Provider Settings](#provider-settings)
  - [`ProviderSettingsController`](#providersettingscontroller)
  - [`ProviderSettingsService`](#providersettingsservice)
  - [Provider Settings DTO Records](#provider-settings-dto-records)
- [AI Agent Frontend Components](#ai-agent-frontend-components)
  - [`AiAgentPanel`](#aiagentpanel)
  - [`AiDraftBanner`](#aidraftbanner)
  - [`RunWorkflowMenu`](#runworkflowmenu)
  - [`RunWorkflowMenu.test.tsx`](#runworkflowmenutesttsx)
- [`apps/marketing`](#appsmarketing)
  - [`deployment-artifacts.ts` And The Self-Hosting Docs Page](#deployment-artifactsts-and-the-self-hosting-docs-page)
  - [Changelog Page And `changelog.ts`](#changelog-page-and-changelogts)
  - [Public API Docs Page And `public-api.ts`](#public-api-docs-page-and-public-apits)
  - [Marketing Components](#marketing-components)

## Backend Application And Configuration

### `RelayFlowApiApplication`

Source: [`RelayFlowApiApplication.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/RelayFlowApiApplication.java)

The Spring Boot entry point. It starts the API process and enables Spring Boot component scanning for controllers, services, repositories, schedulers, and configuration.

We need it because every backend capability hangs off the Spring application context.

### `SecurityConfiguration`

Source: [`SecurityConfiguration.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/configuration/SecurityConfiguration.java)

Defines authentication and request security behavior.

Important beans:

- `PasswordEncoder`: BCrypt password hashing for email/password users.
- `AuthenticationManager`: authenticates email/password credentials through `EmailPasswordUserDetailsService`.
- `HttpSessionSecurityContextRepository`: stores authenticated sessions in the servlet session.
- `SecurityFilterChain`: permits public auth, health, and Telegram/WhatsApp webhook paths; protects the rest. A request without a valid session gets `401` (not Spring's default `403`, or a redirect to Google when Google login is on), which the web app's API clients answer by sending the browser to `/login`.
- `CorsConfigurationSource`: allows credentialed frontend requests from `relayflow.web.base-url`.

We need it to make browser sessions, Google OAuth, email login, and protected API routes work consistently.

### `WebConfiguration`

Source: [`WebConfiguration.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/configuration/WebConfiguration.java)

Defines web-level backend infrastructure, including the `RestTemplate` bean used by Telegram webhook registration and Telegram API calls.

We need it so integrations can share a configured HTTP client instead of each service constructing its own.

### `CredentialEncryptionService`

Source: [`CredentialEncryptionService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/security/CredentialEncryptionService.java)

Encrypts and decrypts channel credentials such as Telegram bot tokens.

Important methods:

- `encrypt(String plaintext)`: stores sensitive channel credentials safely.
- `decrypt(String ciphertext)`: recovers credentials only when needed for outbound provider calls or webhook registration.

We need it because channel credentials are product-critical secrets and should not be persisted as plaintext.

### `HibernateJsonConfiguration`

Source: [`HibernateJsonConfiguration.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/configuration/HibernateJsonConfiguration.java)

Registers a `HibernatePropertiesCustomizer` that makes Hibernate read and write JSON columns with the application's own `ObjectMapper`.

We need it because the FEEL engine's Scala Jackson module is registered on that mapper, and without this Hibernate's default mapper read JSONB arrays back as Scala lists instead of Java lists.

### `RateLimitFilter`

Source: [`RateLimitFilter.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/security/RateLimitFilter.java)

Redis-backed, fixed-window servlet filter in `io.odunlamizo.relayflow.security`, registered by `SecurityConfiguration` just after `RequestIdFilter`. Rules match the decoded request path. Each private `RateLimitRule` pairs a path pattern with a bucket, limit, and window, and a `KeySource` decides whether requests are counted per client IP (`X-Forwarded-For`, else the remote address) or per API key (`X-Api-Key`, hashed). Rules cover login, 2FA and password reset; signup and bootstrap; `/public/v1/**`; and the Telegram and WhatsApp webhooks.

A rejected request gets `429` with a `Retry-After` header. On `/public/v1` the body is a `RATE_LIMITED` problem written by `PublicApiProblemWriter`; everywhere else it's an `ErrorResponse`. Turned off with `RATE_LIMIT_ENABLED=false`.

We need it to slow down credential stuffing, signup spam, API abuse, and webhook floods.

### `HealthController`

Source:

- [`HealthController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/health/HealthController.java)
- [`HealthResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/health/HealthResponse.java)

`GET /health` returns `HealthResponse` (`{"status": "ok"}`). Unauthenticated; used by the API container's Docker `HEALTHCHECK` and the Compose `depends_on` health conditions.

We need it so the deployment knows when the API is ready to take traffic.

## Authentication Backend

### `AuthenticationController`

Source: [`AuthenticationController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/AuthenticationController.java)

HTTP controller for auth routes.

Endpoints:

- `me`: returns the current session user.
- `bootstrapStatus`: returns whether this self-hosted instance has completed first-run setup (`userRepository.count() == 0`). Polled by the frontend to decide between `/setup`, `/login`, and `/inbox`.
- `bootstrap`: one-time first-run endpoint that creates the initial administrator account and workspace and establishes a session. Only succeeds while the instance has zero users; a second call returns `409`.
- `signup`: creates an email/password account from an accepted invite token (see [Invite-Gated Signup](#workspaceinviteservice)) and establishes a session. There is no open public signup — an account can only be created by bootstrapping the instance or accepting a workspace invite.
- `login`: authenticates credentials and either establishes a session or returns a 2FA challenge.
- `login2FA`: verifies a TOTP code for a pending login challenge and establishes a session.
- `resetPassword`: public — consumes a `PasswordResetToken` and sets a new password. See [`PasswordResetService`](#passwordresetservice).
- `logout`: invalidates the server session and expires the `JSESSIONID` browser cookie.

We need it as the public API boundary for session state.

### `AuthenticationService`

Source: [`AuthenticationService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/AuthenticationService.java)

Business logic for authentication.

Important methods:

- `signup`: rejects if the email is already registered, creates the `User`/`UserPreferences`/`UserIdentity` rows, marks the email identity verified without a round-trip (the invite itself is the vouch — `WorkspaceInviteService.acceptInvite` already applies a case-insensitive email match and rejects revoked/expired invites), then calls `acceptInvite` to add the user to the invite's workspace. The whole method is `@Transactional`, so a bad/expired/mismatched invite token rolls back the user rows created above.
- `bootstrap`: guarded by `userRepository.count() == 0` (throws `409` otherwise). Creates the administrator's `User`/`UserPreferences`/`UserIdentity`, marks the identity verified for the same reason as signup (no mail server is guaranteed to be configured yet on a fresh instance), creates the first workspace via `WorkspaceService.createWorkspace`, and establishes a session.
- `getInstanceStatus`: read-only check of `userRepository.count() > 0`, backing `bootstrapStatus`.
- `login`: authenticates through Spring Security and returns user profile state or a short-lived 2FA challenge (issued by [`TwoFactorChallengeService`](#twofactorchallengeservice)).
- `login2FA`: verifies the TOTP challenge and establishes a session. Each challenge accepts five attempts, counted even when the code is rejected; after that the user logs in again. Google logins with 2FA turned on finish here too.
- `getCurrentUser`: normalizes OAuth and email principals into `AuthenticatedUserResponse`.
- `establishSession`: writes an authenticated security context into the session.
- `establishSessionForUser`: creates a session without requiring plaintext password after signup, instance bootstrap, or 2FA completion.

We need it to keep controller code thin and centralize session/user lifecycle rules.

### `EmailPasswordUserDetailsService`

Source: [`EmailPasswordUserDetailsService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/EmailPasswordUserDetailsService.java)

Loads RelayFlow users by email for Spring Security's DAO authentication provider.

We need it so the Spring authentication manager can validate email/password login against the database.

### `OAuth2UserProvisioningService`

Source: [`OAuth2UserProvisioningService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/OAuth2UserProvisioningService.java)

Extends Spring's `OidcUserService` and decides who may sign in with Google. Google login asks for the `openid` scope, so this service is registered with `oidcUserService(...)` in `SecurityConfiguration`.

Rules, in order:

1. The Google email must be verified (`email_verified`), otherwise the login fails with `email_not_verified`.
2. A known Google identity (matched by Google subject) signs in as its user.
3. Otherwise, an existing user with the same email gets a `GOOGLE` identity linked to it.
4. Otherwise, the email must have a pending workspace invite. A new user is created and every pending invite for that email is accepted (`WorkspaceInviteService.acceptPendingInvites`).
5. Anyone else is refused with `not_invited`, and no rows are written.

Display name and avatar come from Google only when the user doesn't already have them.

We need it so only existing users and invited people can sign in with Google, and each email belongs to one user.

### `GoogleLoginHandler`

Source: [`GoogleLoginHandler.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/GoogleLoginHandler.java)

Success and failure handler for Google login.

- Success: if the user has TOTP turned on, it invalidates the session Spring just created, issues a 2FA challenge, and redirects to `{webBaseUrl}/login?challenge=<token>`; the login page then shows the OTP step and calls `/auth/login/2fa`. Otherwise it redirects to `webBaseUrl`.
- Failure: redirects to `{webBaseUrl}/login?error=<code>`, where the code is `not_invited`, `email_not_verified`, or `google_failed` for anything else.

We need it so Google login respects RelayFlow's 2FA and the login page can explain why a Google login was refused.

### `TwoFactorChallengeService`

Source: [`TwoFactorChallengeService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/TwoFactorChallengeService.java)

- `hasTwoFactorEnabled(user)`: whether the user has an enabled TOTP method.
- `issueChallenge(user)`: saves a `TwoFactorChallenge` that expires after five minutes and returns its token.
- `recordAttempt(challenge)`: counts a code attempt, and returns `false` once the challenge has used all five.

We need it so password login and Google login issue 2FA challenges the same way.

### `PasswordResetService`

Source: [`PasswordResetService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/PasswordResetService.java)

`@Service` in `io.odunlamizo.relayflow.authentication`. There is no self-service "change password" form — this is the only way a password gets set after signup.

Important methods:

- `issueForUser(userId)`: creates a `PasswordResetToken` and emails a `{webBaseUrl}/reset-password/{token}` link to the user's address. Throws `400` if the user has no `EMAIL` identity (e.g. a Google-only account — nothing to reset). Shared by both callers: `ProfileService.requestPasswordReset` (self-service) and `WorkspaceService.generatePasswordResetForMember` (administrator-on-behalf-of-a-member), so the shape can't drift between them.
- `resetPassword(token, newPassword)`: validates the token (`PasswordResetToken.isValid()` — exists, unused, unexpired), sets the new BCrypt-encoded credential on the `EMAIL` identity, and marks the token used.

We need it as the single place password-setting logic lives, since it's reached from two different permission contexts (self, and a workspace manager).

### `PasswordResetToken`

Source: [`PasswordResetToken.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/domain/PasswordResetToken.java)

JPA entity mapped to `password_reset_tokens`, in `io.odunlamizo.relayflow.authentication.domain`. Modeled on `WorkspaceInvite` — `token` is a random `UUID` (unique), `expires_at` is stamped 60 minutes past `created_at` in `@PrePersist`, and `used_at` (rather than a status enum or soft-delete column) tracks consumption. `isValid()` returns `usedAt == null && now < expiresAt`.

We need it so a reset link is single-use and time-boxed without a separate session-tracking mechanism.

### `ProfileController`

Source: [`ProfileController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/profile/ProfileController.java)

HTTP controller for current-user profile and security routes.

Endpoints:

- `getProfile`
- `updateProfile`
- `requestPasswordReset`: emails the current user a password reset link via `PasswordResetService.issueForUser`.
- `setup2FA`
- `enable2FA`
- `disable2FA`

We need it to keep account management separate from login/session endpoints.

### `ProfileService`

Source: [`ProfileService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/profile/ProfileService.java)

Business service for profile and MFA state.

Important methods:

- `getProfile`
- `updateProfile`
- `requestPasswordReset`: thin delegate to `PasswordResetService.issueForUser`.
- `setup2FA`
- `enable2FA`
- `disable2FA`

We need it to coordinate user, identity, and MFA tables in one account-management layer.

### `TwoFactorService`

Source: [`TwoFactorService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/profile/TwoFactorService.java)

TOTP helper for generating secrets, building `otpauth://` URIs, and verifying authenticator codes.

Important methods:

- `generateSecret`
- `buildOtpauthUri`
- `isInvalidCode`

We need it to keep MFA cryptographic details out of controller/service workflow code.

### `SecurityUtils`

Source: [`SecurityUtils.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/SecurityUtils.java)

Utility component for resolving the current RelayFlow user ID from Spring `Authentication`. Handles both email/password (`UserDetails`) and Google OAuth2 (`OAuth2User`) principals by resolving the principal's email and looking up the `User` row.

We need it because controllers should not duplicate principal parsing logic.

### `User`

Source: [`User.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/domain/User.java)

JPA entity mapped to `users`.

Important fields:

- `id`: UUID primary key.
- `email`: login identifier. `setEmail` trims and lowercases it, and the database keeps it unique regardless of case (`V16__case_insensitive_user_email.sql`).
- `displayName`, `avatarUrl`: profile fields.
- `administrator`: true for the one user who runs the instance and every workspace (`V19__administrator.sql`).
- `createdAt`, `updatedAt`, `deletedAt`: lifecycle fields (soft delete via `deletedAt`).

We need it as the durable person/account anchor for workspaces and workspace membership. Login methods, preferences, and MFA are now satellite tables.

### `UserIdentity`

Source: [`UserIdentity.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/domain/UserIdentity.java)

JPA entity representing one authentication identity for a user.

Important fields:

- `user`
- `provider`
- `providerSubject`
- `credential`
- `verified`
- `createdAt`

We need it so one user can have multiple login methods, such as email/password and Google OAuth.

### `UserPreferences`

Source: [`UserPreferences.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/domain/UserPreferences.java)

JPA entity for per-user preferences — currently just `userId`/`createdAt`/`updatedAt` with no preference fields of its own (the one it had, `receiveEmailUpdates`, was removed along with the marketing-email opt-in checkbox now that RelayFlow is self-hosted-only). Kept as the landing spot for any future per-user setting rather than deleted outright.

We need it to keep preferences out of the core identity row.

### `UserMfaMethod`

Source: [`UserMfaMethod.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/domain/UserMfaMethod.java)

JPA entity for second-factor methods.

Important fields:

- `user`
- `type`
- `credential`
- `enabled`
- `createdAt`

We need it to support TOTP today and future MFA methods without changing the `users` table.

### `TwoFactorChallenge`

Source: [`TwoFactorChallenge.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/domain/TwoFactorChallenge.java)

JPA entity for short-lived login challenges issued after password or Google verification when 2FA is enabled.

Important fields:

- `user`
- `token`
- `expiresAt`
- `attempts`

We need it so password verification and OTP verification can happen as two separate HTTP requests.

### `AuthenticationProvider`

Source: [`AuthenticationProvider.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/domain/AuthenticationProvider.java)

Enum of supported identity providers: email and Google.

We need it so user records can be interpreted correctly during login.

### `MfaMethodType`

Source: [`MfaMethodType.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/domain/MfaMethodType.java)

Enum of MFA method types: TOTP and SMS.

We need it so MFA support can grow beyond TOTP without redesigning the table.

### Auth DTO Records

Source:

- [`AuthenticatedUserResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/dto/AuthenticatedUserResponse.java)
- [`BootstrapRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/dto/BootstrapRequest.java)
- [`BootstrapResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/dto/BootstrapResponse.java)
- [`InstanceStatusResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/dto/InstanceStatusResponse.java)
- [`Login2FARequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/dto/Login2FARequest.java)
- [`LoginRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/dto/LoginRequest.java)
- [`ResetPasswordRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/dto/ResetPasswordRequest.java)
- [`SignupRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/dto/SignupRequest.java)
- [`SignupResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/dto/SignupResponse.java)

- `SignupRequest`: name, email, password, and the required `inviteToken` — signup cannot happen without an accepted invite.
- `SignupResponse`: authenticated state, user ID, email, display name, and the workspace ID the invite granted access to.
- `BootstrapRequest`: administrator name, email, password, and initial workspace name for first-run instance setup.
- `BootstrapResponse`: same shape as `SignupResponse`, returned after the administrator account and workspace are created.
- `InstanceStatusResponse`: `bootstrapped` flag — whether `POST /auth/bootstrap` has already been used on this instance.
- `LoginRequest`: email and password.
- `Login2FARequest`: 2FA challenge token and OTP.
- `AuthenticatedUserResponse`: normalized auth/session state for the frontend.
- `ResetPasswordRequest`: new password only — no current password, since possessing a valid token is the proof.

We need these records as stable API contracts between backend and frontend.

### Profile DTO Records

Source:

- [`OtpRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/profile/dto/OtpRequest.java)
- [`ProfileResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/profile/dto/ProfileResponse.java)
- [`Setup2FAResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/profile/dto/Setup2FAResponse.java)
- [`UpdateProfileRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/profile/dto/UpdateProfileRequest.java)

- `ProfileResponse`: user profile, providers, and 2FA state.
- `UpdateProfileRequest`: display name.
- `Setup2FAResponse`: `otpauth://` URI for QR display.
- `OtpRequest`: authenticator code.

We need these records for account-management UI/backend contracts.

### `UserRepository`

Source: [`UserRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/repository/UserRepository.java)

Spring Data repository for `User`. Also backs `AuthenticationService.getInstanceStatus`/`bootstrap` via `count()`.

Important queries include `findByEmail`, which matches regardless of case, `lockAdministrator`, and `revokeAdministratorRole`/`grantAdministratorRole` for transfers.

We need it to keep persistence access declarative and testable.

### Authentication Satellite Repositories

Source:

- [`PasswordResetTokenRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/repository/PasswordResetTokenRepository.java)
- [`TwoFactorChallengeRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/repository/TwoFactorChallengeRepository.java)
- [`UserIdentityRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/repository/UserIdentityRepository.java)
- [`UserMfaMethodRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/repository/UserMfaMethodRepository.java)
- [`UserPreferencesRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/repository/UserPreferencesRepository.java)

- `UserIdentityRepository`: looks up identities by provider subject or user/provider.
- `UserPreferencesRepository`: stores per-user preferences.
- `UserMfaMethodRepository`: stores enabled/pending MFA methods.
- `TwoFactorChallengeRepository`: stores short-lived 2FA login challenges.
- `PasswordResetTokenRepository`: looks up a `PasswordResetToken` by its token UUID.

We need these repositories because login methods, profile preferences, and MFA are deliberately split out of the core `User` table.

### `ApiKeyAuthentication`

Source: [`ApiKeyAuthentication.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/ApiKeyAuthentication.java)

Spring Security `Authentication` implementation representing a validated workspace API key.

Important value:

- `workspaceId`: workspace authorized by the API key.

We need it so public API controllers can resolve workspace scope without a browser session.

### `ApiKeyAuthenticationFilter`

Source: [`ApiKeyAuthenticationFilter.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/authentication/ApiKeyAuthenticationFilter.java)

Security filter that reads `X-Api-Key`, hashes it, validates a non-revoked/non-expired workspace API key, and populates the security context.

Important behavior:

- updates `lastUsedAt` at most once per hour.
- ignores invalid keys so protected public endpoints return unauthorized.

We need it to authenticate external systems through API keys.

### `AsyncConfiguration`

Source: [`AsyncConfiguration.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/configuration/AsyncConfiguration.java)

Spring async executor configuration.

Important executors:

- shared async executor for workflow/background tasks.
- `webhookExecutor` for outbound webhook delivery.

We need it so workflow execution and webhook delivery do not block inbound HTTP/webhook request handling.

### `LoggingConfiguration`

Source: [`LoggingConfiguration.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/configuration/LoggingConfiguration.java)

Registers `RequestIdFilter` ahead of every other servlet filter and fails startup when `LOG_FORMAT` is not `text`, `json`, `ecs`, `gelf`, or `logfmt`. `logback-spring.xml` defines one console appender per format: `text` uses the standard Spring Boot console pattern, `json` uses `LogstashEncoder` with Datadog field names, `ecs` uses `LoggingEventCompositeJsonEncoder` with Elastic Common Schema field names, `gelf` uses `GelfJsonProvider`, and `logfmt` uses `LogfmtLayout`.

We need it so self-hosted deployments can ship structured logs to Datadog or any other log agent.

### `RequestIdFilter`

Source: [`RequestIdFilter.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/logging/RequestIdFilter.java)

Puts a `requestId` into the logging MDC for the duration of each HTTP request and returns it in the `X-Request-Id` response header. Reuses a well-formed incoming `X-Request-Id` (letters, digits, `.`, `_`, `-`, up to 128 characters) and generates a UUID otherwise.

We need it to tie together every log line written while handling one request.

### `RequestIdTaskDecorator`

Source: [`RequestIdTaskDecorator.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/logging/RequestIdTaskDecorator.java)

Copies the submitting thread's `requestId` into tasks run on the async executor.

We need it so logs from `@Async` listeners and webhook delivery carry the request that triggered them.

### `LogfmtLayout`

Source: [`LogfmtLayout.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/logging/LogfmtLayout.java)

Writes each log event as one line of `key=value` pairs: `timestamp`, `level`, `logger`, `thread`, `msg`, MDC entries, structured arguments, and `error.kind` / `error.message` / `error.stack` for exceptions. Values containing spaces, `=`, `"` or control characters are quoted and escaped.

We need it for `LOG_FORMAT=logfmt`.

### `GelfJsonProvider`

Source: [`GelfJsonProvider.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/logging/GelfJsonProvider.java)

Writes each log event as a GELF 1.1 object: `version`, `host`, `short_message`, `full_message` (stack trace), `timestamp` in epoch seconds, syslog `level`, and `_`-prefixed additional fields for the logger, thread, MDC entries, structured arguments and exception.

We need it for `LOG_FORMAT=gelf`.

### `StructuredLogEvents`

Source: [`StructuredLogEvents.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/logging/StructuredLogEvents.java)

Extracts the `kv(...)` structured arguments from a log event and strips their placeholders from the message template.

We need it so `LogfmtLayout` and `GelfJsonProvider` can write key/value pairs as fields and keep the message free of them.

## Common Backend

`io.odunlamizo.relayflow.common` — small infrastructure shared across every other backend package, not owned by any single domain.

### `ResourceNotFoundException`

Source: [`ResourceNotFoundException.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/common/ResourceNotFoundException.java)

Runtime exception used when workspace-scoped data is missing or not accessible in that workspace.

We need it to avoid leaking whether records exist outside the requested workspace.

### `PageResponse`

Source: [`PageResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/common/dto/PageResponse.java)

`record PageResponse<T>(List<T> items, boolean hasMore, String nextCursor)` — generic paginated API response, used by every list endpoint across `workspace`, `channel`, `contact`, and `messaging`.

We need it so pagination shape doesn't drift between domains.

### `ErrorResponse`

Source: [`ErrorResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/common/dto/ErrorResponse.java)

`record ErrorResponse(String message, Instant timestamp)` — normalized API error body.

We need it so the frontend receives a consistent error shape regardless of which domain threw.

### `CommonExceptionHandler`

Source: [`CommonExceptionHandler.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/common/CommonExceptionHandler.java)

Global REST exception handler for exceptions that aren't specific to one domain — domain-specific exceptions (`ConversationLockedException` in `MessagingExceptionHandler`, `TelegramSendException` in `TelegramExceptionHandler`, `WorkflowValidationException` in `WorkflowExceptionHandler`) each have their own small `@RestControllerAdvice` in their own package instead.

`@Order(Ordered.LOWEST_PRECEDENCE)` on this class is load-bearing, not decorative: with no explicit `@Order` on any of the four advice beans, Spring resolves exception handlers per-advice-bean and stops at the first one (in whatever order tied-priority beans happen to land in) that has *any* matching method — it does not search every bean for the most specific match. This class's catch-all `Exception` handler matches everything, so without an explicit lowest-precedence order it could intercept e.g. a `WorkflowValidationException` before `WorkflowExceptionHandler` (`@Order(Ordered.HIGHEST_PRECEDENCE)`) ever got a chance, silently downgrading a specific `400` with a real message into a generic `500` — which is exactly what happened before this was fixed.

Handles:

- `ResourceNotFoundException` as `404`.
- `IllegalArgumentException` as `409`.
- validation errors as `400`.
- missing required request parameters as `400`.
- `AccessDeniedException` as `403`.
- `ResponseStatusException` — preserves its own status and reason.
- `AsyncRequestTimeoutException` (SSE emitter timeout) — bodiless `503`.
- unexpected exceptions as `500` with a generic message.

We need it so the frontend receives consistent `{ message, timestamp }` error responses.

### `MapUtils`

Source: [`MapUtils.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/common/MapUtils.java)

`copyMap(source)`: returns a mutable `LinkedHashMap` copy of `source`, or an empty one if `source` is null. Used by `ChannelAccountService`, `ContactService`, and `MessagingService` to defensively copy an incoming request's JSONB-bound map field (`metadata`, `rawProfile`, `rawPayload`) before persisting it.

We need it because that copy-or-empty logic was duplicated identically in all three services after the messaging domain split.

## Workspace Backend

`io.odunlamizo.relayflow.workspace` — workspace CRUD, membership, invites, and API keys. Owns the tenant boundary the other domains (`channel`, `contact`, `messaging`) are scoped within.

### `WorkspaceController`

Source: [`WorkspaceController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/WorkspaceController.java)

HTTP controller for workspace and workspace-member routes.

Important methods:

- `listWorkspaces`, `createWorkspace`
- `updateWorkspace`, `updateContactFieldDefinitions`
- `listMembers`, `inviteMember`, `updateMember`, `removeMember`, `generatePasswordResetForMember` — manager-only
- `transferAdministrator` — administrator only

We need it as the REST boundary for workspace settings and team management.

### `WorkspaceService`

Source: [`WorkspaceService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/WorkspaceService.java)

Business service for workspace and membership persistence.

Important methods:

- `createWorkspace`: creates a workspace and administrator membership, or throws `403` if the user isn't the administrator. Locks the administrator's row so a transfer can't run at the same time. Used both by `AuthenticationService.bootstrap` (first-run instance setup) and by the authenticated "create another workspace" flow.
- `listWorkspaces`: lists workspaces by membership. Also used by `SseController` to check that a subscriber is a member of the workspace it's connecting to.
- `updateContactFieldDefinitions`: validates no key collides with a `ReservedContactField` key, then replaces `Workspace.contactFieldDefinitions`.
- `listWorkspaceMembers`, `inviteWorkspaceMember`, `updateWorkspaceMember`, `removeWorkspaceMember`: member management that never adds, changes or removes the administrator. Only the administrator can add, change or remove managers.
- `addMember`: adds a user as a member with the given permissions, restoring their membership if they were removed. Also used by `WorkspaceInviteService.acceptInvite`.
- `transferAdministrator`: makes another user the administrator, with that role in every workspace, adding them where needed. The previous administrator stays as a manager.
- `generatePasswordResetForMember`: resolves `WorkspaceMember` → `userId`, then delegates to `PasswordResetService.issueForUser` — the same issuing path a member's own self-service request uses.
- `deleteWorkspace`: removes all workspace-owned data — reaches into `channel`/`contact`/`messaging`/`workflow`/`agent` repositories directly for the cascade, since those domains don't expose their own bulk-delete-by-workspace service method.
- `getWorkspace`: looks up a workspace by ID or throws `ResourceNotFoundException`. Called by `ChannelAccountService`, `ContactService`, and `MessagingService` to validate a workspace exists before scoping a query to it — the one piece of cross-domain API `workspace` exposes to the other three.

We need it because workspace/membership has cross-entity rules that should not live in controllers or repositories.

### `WorkspaceMapper`

Source: [`WorkspaceMapper.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/WorkspaceMapper.java)

Maps the `Workspace` JPA entity to `WorkspaceResponse`.

We need it to isolate the API response shape from the persistence entity shape.

### `WorkspaceAuthorizationService`

Source: [`WorkspaceAuthorizationService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/WorkspaceAuthorizationService.java)

Service that resolves the authenticated user's workspace membership and checks for managers or granular permissions. Used by every controller across `workspace`, `channel`, `contact`, and `messaging` that needs to authorize a workspace-scoped request.

Important methods:

- `assertMember`: any workspace member can proceed.
- `assertManager`: only managers and the administrator can proceed.
- `getUser`: resolves the authenticated user ID to check who is making the request.
- `assertPermission`: managers and the administrator bypass checks; members need the requested `WorkspacePermission`.

We need it so mutating workspace-scoped endpoints can enforce roles and delegated access.

### `ApiKeyService`

Source: [`ApiKeyService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/ApiKeyService.java)

Creates, lists, revokes, hashes, and validates workspace API keys.

Important behaviors:

- returns the plaintext key only during creation.
- stores only a SHA-256 key hash and safe prefix.
- supports optional expiry and revocation.

We need it so external systems can call RelayFlow public endpoints without browser sessions.

### `ApiKeyController`

Source: [`ApiKeyController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/ApiKeyController.java)

REST controller for workspace API key management.

Endpoints:

- `listApiKeys`
- `createApiKey`
- `revokeApiKey`

We need it to let authorized workspace users manage public API credentials.

### `SecretService`

Source: [`SecretService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/SecretService.java)

Creates, lists, updates, and deletes named workspace secrets — encrypted values (e.g. a third-party API key) a workflow's HTTP Request node can reference as `{{secrets.NAME}}` without the plaintext ever appearing in the workflow definition or a run log.

Important behaviors:

- `listSecrets`/the API response never include the value — only `id`, `name`, `createdAt`, `updatedAt`.
- `resolveDecrypted(workspaceId, name)` is `public` (not package-private) only because its sole caller, `HttpRequestNodeExecutor`, is in a different package. Never expose it via a controller, and never write its result to a variable, a run snapshot, or a log line.
- create/update reject a duplicate `(workspaceId, name)` with `409 CONFLICT`.

We need it so a workflow can call an authenticated external API without the credential living in plaintext anywhere a workspace member (or a run log) could read it back.

### `SecretController`

Source: [`SecretController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/SecretController.java)

REST controller at `/workspaces/{workspaceId}/secrets`. All endpoints, including the list read, require `SECRETS_WRITE` — same Integrations-tier gating as API keys and webhooks.

Endpoints: `GET` (`listSecrets`), `POST` (`createSecret`), `PUT /{secretId}` (`updateSecret` — replaces the value; the old one is not recoverable), `DELETE /{secretId}`.

### `WorkspaceInviteService`

Source: [`WorkspaceInviteService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/WorkspaceInviteService.java)

Creates, lists, revokes, previews, and accepts workspace invites.

Important behaviors:

- stores expiring invite tokens.
- carries a permission set into accepted membership.
- `acceptInvite(token, userId)`: idempotent on `ACCEPTED` (returns the workspace ID so the caller can redirect), throws `410 GONE` on `REVOKED`/`EXPIRED`, and requires a case-insensitive match between the accepting user's email and the invite's email (`403` otherwise).
- `hasPendingInvite(email)` / `acceptPendingInvites(user)`: used by [`OAuth2UserProvisioningService`](#oauth2userprovisioningservice) to let an invited person create their account with Google and join every workspace that invited them.

There is no open public signup endpoint — `AuthenticationController.signup` calls `AuthenticationService.signup`, which creates the user rows and then calls `acceptInvite` directly to add the new user to the invite's workspace, reusing all of the above validation. Google login follows the same rule: it only creates an account for an email with a pending invite. An invite is the only way to create an account outside of first-run instance bootstrap (see [Instance Bootstrap](#authenticationcontroller)).

We need it for controlled onboarding of additional workspace users, and now for gating account creation entirely.

### `WorkspaceInviteController`

Source: [`WorkspaceInviteController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/WorkspaceInviteController.java)

REST controller for workspace invites.

Endpoints:

- `listInvites`
- `createInvite`
- `revokeInvite`
- `previewInvite`
- `acceptInvite`

We need it for both invite management by managers and the public invite acceptance flow.

## Workspace Domain Entities And Enums

### `Workspace`

Source: [`Workspace.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/domain/Workspace.java)

JPA entity for a company/team workspace.

Important fields:

- `name`
- `contactTagDefinitions`: `List<ContactTagDefinition>` JSONB (migration `V8__contact_tags.sql`, which also adds `contacts.tags`) — the workspace's contact tags and the values each can take.
- `contactFieldDefinitions`: `List<ContactFieldDefinition>` JSONB — the workspace's custom contact field schema. A key here can't collide with a `ReservedContactField` key (enforced in `WorkspaceService.updateContactFieldDefinitions`).
- `providerSettings`: `WorkspaceProviderSettings` JSONB (migration `V13__workspace_provider_settings.sql`) — the workspace's chat model, transcription, and storage plugins and models.

We need it as the tenant boundary for conversations, channels, workflows, and members.

### `ContactFieldDefinition`

Source: [`ContactFieldDefinition.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/domain/ContactFieldDefinition.java)

`record ContactFieldDefinition(String key, String label, String description)` — one entry in `Workspace.contactFieldDefinitions`.

We need it so operators can define custom fields the AI agent extracts and/or a workflow writes onto a contact, beyond the four reserved fields.

### `WorkspaceProviderSettings`

Source: [`WorkspaceProviderSettings.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/domain/WorkspaceProviderSettings.java)

`record WorkspaceProviderSettings(llmProvider, llmModels, transcriptionProvider, transcriptionModels, storageProvider)` — `Workspace.providerSettings`. Each provider is a plugin ID, or null to use the instance's. `llmModels` and `transcriptionModels` map a plugin ID to the model the workspace uses with it; a plugin with no entry uses the instance's model. `NONE` chooses nothing, and is what a workspace starts with. `llmModel(providerId)` and `transcriptionModel(providerId)` look up one model.

We need it so each workspace can choose its own plugins and models, with the instance's as the fallback.

### `ContactTagDefinition`

Source: [`ContactTagDefinition.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/domain/ContactTagDefinition.java)

`record ContactTagDefinition(String key, String label, List<String> values, Map<String, String> colors)` — one entry in `Workspace.contactTagDefinitions`. `values` is the fixed list a contact's tag can be set to; `colors` optionally maps a value to one of `ContactTagDefinition.COLORS` for display.

`WorkspaceService.updateContactTagDefinitions` replaces the list (`PUT /workspaces/{id}/contact-tag-definitions`, `CONTACT_FIELDS_WRITE`). Every tag needs a unique key and at least one value, with no blanks or duplicates, and colours only for its own values and from the palette. Removing a value (or a whole tag) is refused (409) while any contact still has it, counted by `ContactRepository.countWithTag`.

We need it so a workspace can label contacts with controlled values, such as a status, that integrations and workflows can rely on.

### `WorkspaceMember`

Source: [`WorkspaceMember.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/domain/WorkspaceMember.java)

JPA entity linking users to workspaces with a role.

Important fields:

- `workspaceId`
- `userId`
- `role`
- `permissions`
- `joinedAt`

We need it for roles and granular workspace authorization.

### `WorkspaceRole`

Source: [`WorkspaceRole.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/domain/WorkspaceRole.java)

Enum for workspace roles: administrator, manager and member. A workspace can have any number of managers; `canManageWorkspace()` is true for them and the administrator.

The administrator (`User.administrator`) has that role in every workspace. Member updates can't change it; the role moves for the whole instance through `PUT /administrator`.

We need it so membership can become permission-aware while preserving a single administrator.

### `WorkspacePermission`

Source: [`WorkspacePermission.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/domain/WorkspacePermission.java)

Enum of granular permissions for workspace members who aren't managers.

Values:

- `INBOX`
- `CONTACTS_DELETE`
- `CONTACT_FIELDS_WRITE`
- `WORKFLOWS_WRITE`
- `WORKFLOWS_DELETE`
- `CHANNELS_WRITE`
- `CHANNELS_DELETE`
- `AI_AGENT_WRITE`
- `API_KEYS_WRITE`
- `WEBHOOKS_WRITE`
- `SECRETS_WRITE`

We need it to delegate specific capabilities without making every teammate a manager.

### `WorkspaceInvite`

Source: [`WorkspaceInvite.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/domain/WorkspaceInvite.java)

JPA entity for an expiring workspace invitation.

Important fields:

- `workspaceId`
- `email`
- `invitedBy`
- `token`
- `permissions`
- `createdAt`
- `expiresAt`
- `acceptedAt`
- `revokedAt`

`InviteStatus` (nested enum: `PENDING`, `ACCEPTED`, `REVOKED`, `EXPIRED`) is derived from those timestamps by `status()`.

We need it to invite users with a defined permission set and track invite state.

### `WorkspaceApiKey`

Source: [`WorkspaceApiKey.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/domain/WorkspaceApiKey.java)

JPA entity for workspace public API credentials.

Important fields:

- `workspaceId`
- `name`
- `keyPrefix`
- `keyHash`
- `createdBy`
- `lastUsedAt`
- `revokedAt`
- `expiresAt`

We need it to authenticate external systems while storing no plaintext API key.

### `WorkspaceSecret`

Source: [`WorkspaceSecret.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/domain/WorkspaceSecret.java)

JPA entity for one named, encrypted secret a workspace's workflows can reference.

Important fields:

- `workspaceId`
- `name`: referenced in a workflow as `{{secrets.NAME}}`.
- `encryptedValue`: AES-256-GCM via `CredentialEncryptionService`. Never returned by the API.

Unique on `(workspaceId, name)`.

We need it to let a workflow's HTTP Request node use a real credential without the plaintext ever being stored, returned by the API, or logged.

### `ReservedContactField`

Source: [`ReservedContactField.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/domain/ReservedContactField.java)

Enum: `DISPLAY_NAME` (`"displayName"`), `FIRST_NAME` (`"firstName"`), `LAST_NAME` (`"lastName"`), `PHONE` (`"phone"`), `EMAIL` (`"email"`), `COUNTRY` (`"country"`). Contact fields RelayFlow already derives automatically — a workspace can't redefine any of these as a custom field. Lives in `workspace.domain` (validated against `Workspace.contactFieldDefinitions`), even though the resolver that uses it (`ReservedContactFieldResolver`) lives in `contact`.

`isReserved(candidateKey)` does a case-insensitive comparison against each enum value's `key()` (`field.key.equalsIgnoreCase(trimmed)`) — both sides must be compared case-insensitively, not just the candidate, since a key like `displayName` isn't all-lowercase.

Carries no label or description — those are presentation copy that live in the frontend (`RESERVED_CONTACT_FIELDS` in `messaging-api.ts`), mirroring how `WorkspacePermission` carries no display copy either.

We need it as the single source of truth for which keys are reserved, used by `ReservedContactFieldResolver`, `ContactCustomFieldWriter`, `SetContactFieldNodeExecutor`, and `WorkspaceService.updateContactFieldDefinitions`'s validation.

### `ContactAccess`

Source: [`ContactAccess.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/domain/ContactAccess.java)

Enum stored on `Workspace.contactAccess`: `ALL` accepts messages from everyone, `WHITELIST` only from numbers in `whitelisted_phone_numbers`. See [`ContactAccessService`](#contactaccessservice).

We need it to make the workspace's sender policy explicit.

## Workspace DTO Records

Source:

- [`ApiKeyResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/ApiKeyResponse.java)
- [`CreateApiKeyRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/CreateApiKeyRequest.java)
- [`CreateApiKeyResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/CreateApiKeyResponse.java)
- [`CreateInviteRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/CreateInviteRequest.java)
- [`CreateWorkspaceRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/CreateWorkspaceRequest.java)
- [`InviteMemberRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/InviteMemberRequest.java)
- [`InvitePreviewResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/InvitePreviewResponse.java)
- [`SaveSecretRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/SaveSecretRequest.java)
- [`SecretResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/SecretResponse.java)
- [`UpdateContactAccessRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/UpdateContactAccessRequest.java)
- [`UpdateContactFieldDefinitionsRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/UpdateContactFieldDefinitionsRequest.java)
- [`UpdateContactTagDefinitionsRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/UpdateContactTagDefinitionsRequest.java)
- [`UpdateMemberRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/UpdateMemberRequest.java)
- [`UpdateWorkspaceRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/UpdateWorkspaceRequest.java)
- [`WorkspaceInviteResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/WorkspaceInviteResponse.java)
- [`WorkspaceMemberResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/WorkspaceMemberResponse.java)
- [`WorkspaceResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/dto/WorkspaceResponse.java)

- `CreateWorkspaceRequest`, `UpdateWorkspaceRequest`, `WorkspaceResponse`
- `UpdateContactFieldDefinitionsRequest`
- `InviteMemberRequest`, `UpdateMemberRequest`, `WorkspaceMemberResponse`
- `CreateInviteRequest`, `WorkspaceInviteResponse`, `InvitePreviewResponse`, `InviteAcceptedResponse` (nested in `WorkspaceInviteController`: the joined `workspaceId`)
- `UpdateContactAccessRequest` (`contactAccess` and an optional default `phoneRegion` for local numbers), `UpdateContactTagDefinitionsRequest` (the full list of tag definitions; null becomes empty)
- `CreateApiKeyRequest`, `ApiKeyResponse`, `CreateApiKeyResponse`
- `SaveSecretRequest` (create and update share this — `name`, `value`), `SecretResponse` (never includes the value)

We need these records to keep frontend/backend data exchange explicit and stable.

## Workspace Repositories

Source:

- [`WorkspaceApiKeyRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/repository/WorkspaceApiKeyRepository.java)
- [`WorkspaceInviteRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/repository/WorkspaceInviteRepository.java)
- [`WorkspaceMemberRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/repository/WorkspaceMemberRepository.java)
- [`WorkspaceRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/repository/WorkspaceRepository.java)
- [`WorkspaceSecretRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workspace/repository/WorkspaceSecretRepository.java)

- `WorkspaceRepository`
- `WorkspaceMemberRepository`
- `WorkspaceInviteRepository`
- `WorkspaceApiKeyRepository`
- `WorkspaceSecretRepository`

These are Spring Data persistence interfaces. Their custom query methods express workspace lookup, member permission lookup, invite lookup, API key lookup by hash, and cleanup deletes.

We need them so services do not contain SQL or persistence boilerplate.

## Channel Backend

`io.odunlamizo.relayflow.channel` — connected messaging channels (Telegram, WhatsApp, ...) that route inbound/outbound messages.

### `ChannelAccountController`

Source: [`ChannelAccountController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/channel/ChannelAccountController.java)

HTTP controller for channel account routes.

Important methods:

- `listChannelAccounts`, `createChannelAccount`, `reconnectChannelAccount` — require `CHANNELS_WRITE`.
- `disconnectChannelAccount` (`POST /{id}/disconnect`) — reversible, requires `CHANNELS_WRITE`.
- `deleteChannelAccount` (`DELETE /{id}`) — permanent, requires `CHANNELS_DELETE` (which itself requires `CHANNELS_WRITE` — see `WorkspacePermission.validateDependencies`).

We need it as the REST boundary for channel connection management.

### `ChannelAccountService`

Source: [`ChannelAccountService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/channel/ChannelAccountService.java)

Business service for channel account persistence.

Important methods:

- `createChannelAccount`: persists encrypted channel credentials and registers Telegram webhook.
- `disconnectChannelAccount` / `reconnectChannelAccount`: toggles `ChannelAccountStatus` between `ACTIVE`/`DISABLED` without deleting anything; inbound/outbound message flow is gated on `ACTIVE`.
- `deleteChannelAccount`: calls `channelAccountRepository.delete(channelAccount)`, which Hibernate turns into a soft delete (see `ChannelAccount`'s `@SQLDelete`/`@SQLRestriction`) rather than an actual row delete — conversations and messages tied to the channel are preserved, the channel just disappears from every query and can't be reconnected.
- `getChannelAccount`: looks up a channel account within a workspace or throws `ResourceNotFoundException`. Called by `ContactService` (creating an external identity) and `MessagingService` (creating a conversation).

We need it because channel account provisioning has credential-encryption and webhook-registration rules that should not live in a controller.

### `ChannelAccountMapper`

Source: [`ChannelAccountMapper.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/channel/ChannelAccountMapper.java)

Maps the `ChannelAccount` JPA entity to `ChannelAccountResponse`, adding `webhookUrl` (`<relayflow.api.base-url>/telegram/webhook/<id>` or `/whatsapp/webhook/<id>`; `null` for providers without webhooks).

We need it to isolate the API response shape from the persistence entity shape.

## Channel Domain Entities And Enums

### `ChannelAccount`

Source: [`ChannelAccount.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/channel/domain/ChannelAccount.java)

JPA entity for a connected channel. `@SQLDelete`/`@SQLRestriction` make every `repository.delete(...)` call a soft delete (`deleted_at = NOW()`) and every query exclude soft-deleted rows automatically — callers never need to filter `deletedAt` themselves.

Important fields:

- `workspace`: owner workspace.
- `provider`: channel provider.
- `name`: display name.
- `status`: `ACTIVE` or `DISABLED` — independent of `deletedAt`; disconnect/reconnect toggle this, delete sets `deletedAt`.
- `encryptedCredentials`: encrypted bot token or provider credentials.
- `aiAgentConfiguration`: nullable `ManyToOne` to `AiAgentConfiguration` — this channel's explicit AI agent assignment; null means it uses whichever config is currently the workspace default (see [AI Agent Backend](#ai-agent-backend)).
- `metadata`: provider-specific data.

We need it to route inbound/outbound messages through the correct adapter.

### `ChannelProvider`

Source: [`ChannelProvider.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/channel/domain/ChannelProvider.java)

Enum of supported/planned channels: Telegram, WhatsApp, Instagram, Messenger, web chat, email, SMS.

We need it to keep the data model channel-agnostic.

### `ChannelAccountStatus`

Source: [`ChannelAccountStatus.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/channel/domain/ChannelAccountStatus.java)

Enum for `ACTIVE` or `DISABLED`.

We need it to stop message flow without deleting account history.

## Channel DTO Records

Source:

- [`ChannelAccountResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/channel/dto/ChannelAccountResponse.java)
- [`CreateChannelAccountRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/channel/dto/CreateChannelAccountRequest.java)

- `CreateChannelAccountRequest`, `ChannelAccountResponse`

We need these records to keep frontend/backend data exchange explicit and stable.

## Channel Repositories

Source: [`ChannelAccountRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/channel/repository/ChannelAccountRepository.java)

- `ChannelAccountRepository`

Spring Data persistence interface. Its custom query methods express workspace scoping, active channel filtering, and cleanup deletes.

We need it so the service does not contain SQL or persistence boilerplate.

## Contact Backend

`io.odunlamizo.relayflow.contact` — customer contacts and their per-channel external identities.

### `ContactController`

Source: [`ContactController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/ContactController.java)

HTTP controller for contact and external identity routes.

Important methods:

- `listContacts`, `createContact`, `getContact`, `mergeContacts`, `deleteContact`
- `updateContactCustomFields` — requires `CONTACT_FIELDS_WRITE` permission or manager role
- `createExternalIdentity`

`listContacts`, `createContact`, `getContact`, and `createExternalIdentity` require workspace membership (`assertMember`).

We need it as the REST boundary for the contacts UI and channel adapters creating identities.

### `ContactTagService`

Source: [`ContactTagService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/ContactTagService.java)

`applyTags(contact, changes)` sets each given tag to its value, or clears it when the value is blank or null. An undefined tag throws `UnknownContactTagException` and a value outside its allowed list throws `InvalidContactTagValueException`. Both are 400 `ResponseStatusException`s, so the internal API's error body is unchanged, while the public API maps them to its own `UNKNOWN_TAG` and `INVALID_TAG_VALUE` codes. Saves and sends `contact.updated` only when the tags actually change. Used by the contact page (`PATCH /contacts/{id}/tags`), the public API (`PUT /public/v1/contacts/{id}/tags`), and `SetContactTagNodeExecutor`.

We need it so every way of setting a tag enforces the same rules.

### `ContactAccessService`

Source: [`ContactAccessService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/ContactAccessService.java)

Decides who can message a workspace (`Workspace.contactAccess`: `ALL` or `WHITELIST`) and manages its whitelist (`whitelisted_phone_numbers`).

- `isAllowed(workspace, phone)`: always true under `ALL`; under `WHITELIST`, true only if the number, normalized to E.164 with `Workspace.phoneRegion` as the default country, is whitelisted.
- `addToWhitelist`: normalizes every number, rejects the batch (400) if any is invalid, and skips ones already listed.
- `updateSettings`: sets the mode and default country, which must be a supported two-letter code.

`ContactAccessController` exposes these to managers under `/workspaces/{id}/contact-access` and `/workspaces/{id}/whitelist`. `PhoneNumberNormalizer` does the E.164 conversion with libphonenumber; bare digits and a `00` prefix are read as international.

We need it so a workspace can limit its channels to known people.

### `ContactService`

Source: [`ContactService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/ContactService.java)

Business service for contact and external identity persistence.

Important methods:

- `listContacts`, `createContact`, `getContactDetail`
- `deleteContact`: in one transaction, discards the contact's AI drafts, fails their `RUNNING`/`WAITING` workflow runs ("Contact was deleted"), soft-deletes their messages, conversations, and external identities, then the contact; sends `contact.deleted` and a `conversation.updated` SSE event per removed conversation. With the identities gone, a returning sender becomes a new contact (V10 limits the identity unique index to non-deleted rows).
- `mergeContacts`: moves the source's identities and conversations to the target, deletes the source, and sends `contact.merged`.
- `updateContactCustomFields`: replaces `Contact.customFields`, calls `ContactDisplayNameSync.apply(contact)` (so manually editing `firstName`/`lastName` keeps `displayName` in sync, the same as the AI extraction and workflow Set Contact Field paths), then returns `getContactDetail`.
- `getContactDetail`: merges `ReservedContactFieldResolver`'s auto-derived values with `Contact.customFields` — an explicitly-stored value always overrides a derived one.
- `updateContactTags`: applies tag changes via `ContactTagService` and returns the contact detail.
- `createExternalIdentity`
- `getContact`: looks up a contact within a workspace or throws `ContactNotFoundException`, a `ResourceNotFoundException` the public API reports as `CONTACT_NOT_FOUND`. Called by `MessagingService` when creating a conversation.

We need it because contacts have cross-entity rules (merge reassignment, derived-field precedence) that should not live in controllers or repositories.

### `ContactMapper`

Source: [`ContactMapper.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/ContactMapper.java)

Maps `Contact` and `ExternalIdentity` JPA entities to their response DTOs.

We need it to isolate the API response shape from the persistence entity shape.

### `ReservedContactFieldResolver`

Source: [`ReservedContactFieldResolver.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/ReservedContactFieldResolver.java)

`@Component` in the `contact` package. `resolve(contact, identities)` returns the reserved contact field values ({@link ReservedContactField}) that can already be derived from existing data, without asking the AI agent or an operator: `displayName` from `Contact.displayName`, `firstName`/`lastName` from a Telegram `ExternalIdentity`'s `rawProfile` (populated by `TelegramAdapter.buildRawProfile` from the inbound update's `from` user), `phone` (and, via `libphonenumber`, `country`) from a WhatsApp or SMS `ExternalIdentity`, `email` from an EMAIL identity. A key is omitted (not included with an empty value) when nothing can be derived.

Used by `ContactService.getContactDetail` to seed a contact's `customFields` response before the explicitly-stored values overwrite it (derived values only ever fill a gap, never override an explicit one), and by `AiAgentContextAssembler` to compute the "Already known"/"Still missing" contact footer. Not used by `ContactCustomFieldWriter` — that gap-fill check looks only at explicitly-stored `Contact.customFields`, so a reserved key the resolver could derive but that hasn't been explicitly stored yet is still written by the AI agent (recording that it was captured, and firing `contact.updated`).

We need it so reserved fields are auto-filled wherever RelayFlow can already derive them.

### `ContactDisplayNameSync`

Source: [`ContactDisplayNameSync.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/ContactDisplayNameSync.java)

`apply(contact)` sets `Contact.displayName` to `"firstName lastName"` (trimmed) whenever either is present in `customFields`, leaving `displayName` untouched otherwise. Called by all three writers of `Contact.customFields`: `ContactCustomFieldWriter` (AI extraction), `SetContactFieldNodeExecutor` (a workflow's Set Contact Field node), and `ContactService.updateContactCustomFields` (a human manually editing a contact's fields).

We need it because `displayName` is otherwise whatever the channel reported at contact-creation time — Telegram already concatenates firstName/lastName itself (`TelegramAdapter.buildDisplayName`), but WhatsApp's `displayName` is the contact's own freeform profile name (e.g. a nickname or emoji), which stays stuck on that value forever unless something reconciles it once a real name is collected.

### `ContactAccessController`

Source: [`ContactAccessController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/ContactAccessController.java)

Manager-only endpoints for a workspace's sender policy: `PUT /workspaces/{workspaceId}/contact-access` sets `ALL` or `WHITELIST` (with an optional default region), and `GET`/`POST`/`DELETE /workspaces/{workspaceId}/whitelist[/{entryId}]` list, add, and remove whitelisted numbers. Delegates to `ContactAccessService`.

We need it so managers can manage who can message the workspace from settings.

### `PhoneNumberNormalizer`

Source: [`PhoneNumberNormalizer.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/PhoneNumberNormalizer.java)

Wraps libphonenumber. `toE164(raw, defaultRegion)` returns the number in E.164: a `+` number, bare digits, or a `00` prefix is read as international; a local number needs `defaultRegion`; text is rejected. `isSupportedRegion(region)` checks a two-letter region code.

We need it so whitelist entries and incoming WhatsApp and Telegram numbers compare in one format.

### Contact Exceptions

Source:

- [`ContactNotFoundException.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/ContactNotFoundException.java)
- [`InvalidContactTagValueException.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/InvalidContactTagValueException.java)
- [`UnknownContactTagException.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/UnknownContactTagException.java)

- `ContactNotFoundException`: a `ResourceNotFoundException` ("Contact not found") thrown by `ContactService.getContact`. The public API reports it as `CONTACT_NOT_FOUND`.
- `UnknownContactTagException` and `InvalidContactTagValueException`: thrown by `ContactTagService` for an undefined tag or a value outside its allowed list. Both are `400` `ResponseStatusException`s, so the internal API's body is unchanged; the public API reports them as `UNKNOWN_TAG` and `INVALID_TAG_VALUE`.

We need them so the public API can give each failure its own code without matching on message text.

## Contact Domain Entities And Enums

### `Contact`

Source: [`Contact.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/domain/Contact.java)

JPA entity for a customer/contact inside a workspace.

Important fields:

- `displayName`
- `tags`: `Map<String, String>` JSONB — the contact's tag values, one per tag key, always one of that tag's allowed values. Written only through `ContactTagService`.
- `customFields`: `Map<String, String>` JSONB — explicitly-stored custom field values, keyed by a reserved key (see `ReservedContactField`) or a workspace-defined `ContactFieldDefinition` key. Written by manual edits, AI extraction (`ContactCustomFieldWriter`), or a workflow's Set Contact Field node. `ContactService.getContactDetail` merges this with `ReservedContactFieldResolver`'s auto-derived values for the API response — an explicitly-stored value always wins.

We need it to group identities and conversations around the human customer.

### `ExternalIdentity`

Source: [`ExternalIdentity.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/domain/ExternalIdentity.java)

JPA entity linking a contact to an external provider identity, such as a Telegram user/chat.

Important fields:

- `channelAccount`
- `provider`
- `externalUserId`
- `externalConversationId`
- `username`
- `rawProfile`
- `verifiedPhoneNumber`: E.164, set only when a Telegram user shares their number with the `request_contact` button. The whitelist check uses it, never the contact's `phone` field, which the AI agent, workflows, or a person can set.

We need it to map channel-specific sender IDs back to RelayFlow contacts.

### `WhitelistedPhoneNumber`

Source: [`WhitelistedPhoneNumber.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/domain/WhitelistedPhoneNumber.java)

JPA entity for one number on a workspace's whitelist (`whitelisted_phone_numbers`): `workspaceId`, `phoneNumber` (E.164), and `createdAt`.

We need it to store the numbers allowed to message a workspace in `WHITELIST` mode.

## Contact DTO Records

Source:

- [`AddWhitelistedPhoneNumbersRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/dto/AddWhitelistedPhoneNumbersRequest.java)
- [`ContactDetailResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/dto/ContactDetailResponse.java)
- [`ContactResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/dto/ContactResponse.java)
- [`CreateContactRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/dto/CreateContactRequest.java)
- [`CreateExternalIdentityRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/dto/CreateExternalIdentityRequest.java)
- [`ExternalIdentityResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/dto/ExternalIdentityResponse.java)
- [`MergeContactRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/dto/MergeContactRequest.java)
- [`UpdateContactCustomFieldsRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/dto/UpdateContactCustomFieldsRequest.java)
- [`UpdateContactTagsRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/dto/UpdateContactTagsRequest.java)
- [`WhitelistedPhoneNumberResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/dto/WhitelistedPhoneNumberResponse.java)

- `CreateContactRequest`, `ContactResponse`, `ContactDetailResponse`, `MergeContactRequest`
- `UpdateContactCustomFieldsRequest`
- `CreateExternalIdentityRequest`, `ExternalIdentityResponse`
- `UpdateContactTagsRequest`: tag key to value; a blank or null value clears the tag.
- `AddWhitelistedPhoneNumbersRequest`, `WhitelistedPhoneNumberResponse`

We need these records to keep frontend/backend data exchange explicit and stable.

## Contact Repositories

Source:

- [`ContactRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/repository/ContactRepository.java)
- [`ExternalIdentityRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/repository/ExternalIdentityRepository.java)
- [`WhitelistedPhoneNumberRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/contact/repository/WhitelistedPhoneNumberRepository.java)

- `ContactRepository`
- `ExternalIdentityRepository` — includes `softDeleteByContact`, used when a contact is deleted.
- `WhitelistedPhoneNumberRepository` — `findByWorkspace` (newest first), `findInWorkspace`, `findExisting` (which of a set of numbers are already listed), `existsByWorkspaceAndPhoneNumber`.

These are Spring Data persistence interfaces. Their custom query methods express workspace scoping, pagination, contact merge reassignment, and cleanup deletes.

We need them so services do not contain SQL or persistence boilerplate.

## Messaging Backend

`io.odunlamizo.relayflow.messaging` — conversations and messages, the inbox core. Depends on `workspace`, `channel`, and `contact` for validating the parties a conversation references, but nothing in those three depends back on it.

### `MessagingController`

Source: [`MessagingController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/MessagingController.java)

HTTP controller for conversation and message routes.

Important methods:

- `createConversation`, `listConversations`, `getConversation`, `updateConversation`
- `listMessages`, `createMessage`

`createConversation`, `listConversations`, `getConversation`, and `listMessages` require workspace membership (`assertMember`).

We need it as the REST boundary for the inbox UI.

### `MessagingService`

Source: [`MessagingService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/MessagingService.java)

Business service for conversation and message persistence.

Important methods:

- `createExternalIdentity`, `createConversation`
- `listConversations`: a workspace's conversations, filtered by contact, channel account, or both.
- `getConversation`, `listMessages`
- `updateConversationStatus`: closing unassigns the conversation, cancels its `RUNNING`/`WAITING` workflow runs (`CANCELLED`, "Stopped because the conversation was closed"), and clears `lockedByWorkflow`.
- `createMessage`: reopens a closed conversation unless called with `reopenIfClosed = false`, stores messages, updates conversation timestamps, emits SSE events, and publishes outbound delivery events. Also auto-assigns an unassigned conversation to the first agent who replies, and clears `Conversation.escalatedAt`/`escalationReason`/`escalationType` on that same first human (`MessageSenderType.AGENT`) outbound reply.

We need it because messaging has cross-entity rules that should not live in controllers or repositories.

### `MessagingMapper`

Source: [`MessagingMapper.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/MessagingMapper.java)

Maps `Conversation` and `Message` JPA entities to their response DTOs.

We need it to isolate the API response shape from the persistence entity shape.

### `MessagingExceptionHandler`

Source: [`MessagingExceptionHandler.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/MessagingExceptionHandler.java)

`@RestControllerAdvice` scoped to this package's one domain-specific exception, `@Order(Ordered.HIGHEST_PRECEDENCE)` so it's always checked before `CommonExceptionHandler`'s catch-all. See [`CommonExceptionHandler`](#commonexceptionhandler) for the generic handlers shared across all domains, and why the order matters.

Handles:

- `ConversationLockedException` as `409`.

We need it so a locked-conversation write attempt gets a clear, specific response instead of falling through to a generic `500`.

### `ConversationLockedException`

Source: [`ConversationLockedException.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/ConversationLockedException.java)

Runtime exception thrown when an agent or public API client tries to send a message while an active workflow owns the conversation.

We need it to enforce workflow-driven conversations without silently dropping agent replies.

### `ConversationNotFoundException`

Source: [`ConversationNotFoundException.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/ConversationNotFoundException.java)

A `ResourceNotFoundException` ("Conversation not found") thrown when a conversation isn't in the workspace. The internal API answers `404` as before; the public API reports it as `CONVERSATION_NOT_FOUND`.

We need it so the public API can tell a missing conversation from a missing contact.

### `OutboundMessageEvent`

Source: [`OutboundMessageEvent.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/OutboundMessageEvent.java)

Application event carrying a saved outbound message, its channel account, and optional button option labels.

We need it to decouple message persistence from provider delivery. The messaging service saves the message; adapters deliver it, optionally rendering Ask Question options as provider-native controls.

## Messaging Domain Entities And Enums

### `Conversation`

Source: [`Conversation.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/domain/Conversation.java)

JPA entity for a customer thread.

Important fields:

- `workspace`
- `contact`
- `channelAccount`
- `status`
- `lockedByWorkflow`: true while a workflow run owns the conversation.
- `lockedByAiAgent`: true during an active AI agent invocation pipeline run.
- `assigneeId`
- `lastMessageAt`
- `escalatedAt` / `escalationReason` / `escalationType`: set by `AiAgentInvocationService.broadcastEscalation` when the AI agent escalates. `EscalationType` is `KEYWORD_MATCHED`, `AI_REQUESTED`, `CLARIFICATION_FAILED`, `LLM_FAILED` or `INTERNAL_ERROR`, and each declares an `EscalationResolution`: `HUMAN_REPLY` (only a human clears it) or `AI_RECOVERY` (temporary; `AiAgentInvocationService.resolveTemporaryEscalation` also clears it on the next successful LLM call and pushes `conversation.updated`). `MessagingService.createMessage` clears every type on the next outbound message from a human agent (`MessageSenderType.AGENT`).
- `isAwaitingHumanReply()`: true while an escalation whose resolution is `HUMAN_REPLY` is open and was raised in the current session (`escalatedAt` not before `sessionStartedAt`), so a reopened conversation isn't held back by an old one. `AiAgentInvocationService` skips the agent while it's true.
- `sessionStartedAt`: reset to `now()` whenever the conversation is reopened. Used by `AiAgentContextAssembler` to scope history to the current session only, preventing old closed-conversation messages from polluting the LLM context.

We need it as the inbox unit users read, select, and reply to. `lockedByWorkflow` and `lockedByAiAgent` prevent agents from interrupting active automation; `escalatedAt` surfaces conversations that need a human without gating who can reply.

### `ConversationStatus`

Source: [`ConversationStatus.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/domain/ConversationStatus.java)

Enum for open, pending, and closed conversation states.

We need it for inbox filtering and workflow behavior such as reopening closed conversations.

### `Message`

Source: [`Message.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/domain/Message.java)

JPA entity for inbound/outbound messages.

Important fields:

- `direction`
- `senderType`
- `text`
- `providerMessageId`
- `rawPayload`
- `createdAt`
- `audioMimeType`, `audioDurationSeconds`: set on voice notes and audio files.
- `audioStorageProvider`, `audioStorageKey`: the storage plugin and key holding the recording; null when it wasn't stored.
- `transcriptionStatus`: a `TranscriptionStatus`; null for messages without audio. A voice note's `text` is its transcript.

We need it as a durable conversation timeline.

### `MessageDirection`

Source: [`MessageDirection.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/domain/MessageDirection.java)

Enum for inbound versus outbound messages.

We need it to render messages correctly and decide whether delivery is required.

### `MessageSenderType`

Source: [`MessageSenderType.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/domain/MessageSenderType.java)

Enum for contact, agent, system, and workflow messages.

We need it to distinguish human replies from workflow/system automation.

### `TranscriptionStatus`

Source: [`TranscriptionStatus.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/domain/TranscriptionStatus.java)

Enum on a message with audio: `PENDING` (saved, not yet processed), `TRANSCRIBED`, `FAILED` (download or transcription failed), `NO_PROVIDER` (no installed transcription plugin is chosen).

### `EscalationType` And `EscalationResolution`

Source:

- [`EscalationResolution.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/domain/EscalationResolution.java)
- [`EscalationType.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/domain/EscalationType.java)

`EscalationType` records why a conversation was escalated: `KEYWORD_MATCHED`, `AI_REQUESTED`, `CLARIFICATION_FAILED`, `LLM_FAILED`, or `INTERNAL_ERROR`. Each carries an `EscalationResolution`: `HUMAN_REPLY` for the first three, `AI_RECOVERY` for the last two. A human reply clears any escalation; an `AI_RECOVERY` one is also cleared by the AI agent's next successful LLM call.

We need them so temporary failures don't leave a conversation flagged once the agent works again.

## Messaging DTO Records

Source:

- [`ConversationResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/dto/ConversationResponse.java)
- [`CreateConversationRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/dto/CreateConversationRequest.java)
- [`CreateMessageRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/dto/CreateMessageRequest.java)
- [`MessageAudioResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/dto/MessageAudioResponse.java)
- [`MessageResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/dto/MessageResponse.java)
- [`UpdateAssigneeRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/dto/UpdateAssigneeRequest.java)
- [`UpdateConversationRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/dto/UpdateConversationRequest.java)

- `CreateConversationRequest`, `UpdateConversationRequest`, `ConversationResponse`
- `CreateMessageRequest`, `MessageResponse`
- `MessageAudioResponse`: `MessageResponse.audio` — `mimeType`, `durationSeconds`, `stored` (the recording plays from `GET /conversations/{id}/messages/{messageId}/audio`), and `transcriptionStatus`. Null for messages without audio.
- `UpdateAssigneeRequest`: `assigneeId`; null unassigns the conversation.

We need these records to keep frontend/backend data exchange explicit and stable.

## Messaging Repositories

Source:

- [`ConversationRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/repository/ConversationRepository.java)
- [`MessageRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/messaging/repository/MessageRepository.java)

- `ConversationRepository` — includes `findIdsByContact` and `softDeleteByContact`, used when a contact is deleted.
- `MessageRepository` — includes `softDeleteByConversations`, used when a contact is deleted.

These are Spring Data persistence interfaces. Their custom query methods express workspace scoping, conversation lookup, message cursors, and cleanup deletes.

We need them so services do not contain SQL or persistence boilerplate.

## Public API Backend

### `PublicApiController`

Source: [`PublicApiController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/publicapi/PublicApiController.java)

API-key-authenticated controller under `/public/v1`, in `io.odunlamizo.relayflow.publicapi`.

Endpoints:

- `listConversations`
- `getConversation`
- `listMessages`
- `sendMessage`: calls `MessagingService.createMessage` with `reopenIfClosed = false`, so a closed conversation stays closed.
- `createBroadcast` (`POST /broadcasts`, `202`), `getBroadcast` (`GET /broadcasts/{broadcastId}`), `listBroadcastRecipients` (`GET /broadcasts/{broadcastId}/recipients`): see [`BroadcastService`](#broadcastservice).

We need it so third-party systems can inspect conversations and send outbound replies for a workspace.

### `PublicApiProblem`

Source: [`PublicApiProblem.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/publicapi/PublicApiProblem.java)

Enum of every public API error. Each constant's name is the `code` clients branch on, and carries its HTTP status, a `title`, and a `type` URI derived from the name (`CONVERSATION_NOT_FOUND` → `/problems/conversation-not-found`).

We need it so the codes, statuses, and titles are defined once and the OpenAPI contract's `Problem.code` enum has a single source.

### `PublicApiExceptionResolver`

Source: [`PublicApiExceptionResolver.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/publicapi/PublicApiExceptionResolver.java)

`HandlerExceptionResolver` that turns every exception on a `/public/v1` request into RFC 9457 problem details (`application/problem+json`), and returns `null` for every other path so the `@RestControllerAdvice` handlers keep the internal API's `ErrorResponse`. Ordered just after Spring Boot's error-attributes resolver, ahead of the advice beans. A resolver rather than an advice because it also sees errors raised before a controller is chosen — an unknown path (`ENDPOINT_NOT_FOUND`), a wrong method (`METHOD_NOT_ALLOWED`, with an `Allow` header), or a non-JSON body (`UNSUPPORTED_MEDIA_TYPE`). Unexpected exceptions become `INTERNAL_ERROR` with a generic `detail` and are logged at `ERROR`; channel delivery failures log at `WARN`; everything else logs at `INFO`.

We need it so a public API client gets one machine-readable error format for every failure.

### `PublicApiProblemWriter`

Source:

- [`PublicApiProblemWriter.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/publicapi/PublicApiProblemWriter.java)
- [`ProblemResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/publicapi/dto/ProblemResponse.java)

Writes a `ProblemResponse` (`type`, `title`, `status`, `detail`, `instance`, `code`) straight to the servlet response, and decides whether a request is a public API request (`isPublicApiRequest`). Shared by `PublicApiExceptionResolver`, `PublicApiAuthenticationEntryPoint`, and `RateLimitFilter`.

We need it so errors raised in filters, before Spring MVC runs, use the same format as errors raised in the controller.

### `PublicApiAuthenticationEntryPoint`

Source: [`PublicApiAuthenticationEntryPoint.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/publicapi/PublicApiAuthenticationEntryPoint.java)

The public API security chain's `AuthenticationEntryPoint`: answers a request without a valid key with a 401 problem — `MISSING_API_KEY` when there's no `X-Api-Key` header, `INVALID_API_KEY` when the key is unknown, revoked, or expired.

We need it because, without an entry point, Spring Security answered these requests with an empty `403`.

## Webhook And Email Backend

### `WebhookService`

Source: [`WebhookService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/webhook/WebhookService.java)

Creates, lists, updates, deletes, and rotates a workspace's webhooks, in `io.odunlamizo.relayflow.webhook`. A workspace can have any number of webhooks, each its own row (`WorkspaceWebhook`) with its own URL, enabled state, and event subscriptions.

Important methods:

- `listWebhooks(workspaceId)`: every webhook for the workspace.
- `createWebhook(workspaceId, request)`: validates the URL (`WebhookUrlValidator`, SSRF protection), auto-generates a signing secret, persists, returns the config with `generatedSecret` populated (the only response that ever includes it).
- `updateWebhook(workspaceId, webhookId, request)`: updates URL/enabled/events; never touches the secret.
- `deleteWebhook(workspaceId, webhookId)`.
- `rotateSecret(workspaceId, webhookId)`: generates and persists a new secret, returns the plaintext value once.

We need it to centralize webhook URL, encrypted secret, enabled state, and subscribed events.

### `WebhookDispatchService`

Source: [`WebhookDispatchService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/webhook/WebhookDispatchService.java)

Asynchronous webhook delivery service.

Important behavior:

- signs payloads with `X-RelayFlow-Signature`.
- posts JSON payloads to the configured URL.
- retries failed deliveries with backoff.
- supports `contact.created`, `contact.updated`, `contact.deleted`, and `contact.merged`.

We need it to notify external systems when RelayFlow creates important records.

### `WebhookController`

Source: [`WebhookController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/webhook/WebhookController.java)

REST controller at `/workspaces/{workspaceId}/webhooks` for a workspace's webhooks. All endpoints require `WEBHOOKS_WRITE` permission or manager role, including the list read — webhook URLs are treated as sensitive, unlike most other list endpoints.

Endpoints:

- `GET` — `listWebhooks`
- `POST` — `createWebhook`
- `PUT /{webhookId}` — `updateWebhook`
- `DELETE /{webhookId}` — `deleteWebhook`
- `POST /{webhookId}/rotate-secret` — `rotateSecret`

We need it so authorized users can manage outbound integration webhooks.

### `WebhookUrlValidator`

Source: [`WebhookUrlValidator.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/webhook/WebhookUrlValidator.java)

`validate(url)` throws when a webhook URL resolves to a loopback, link-local, private, multicast, or wildcard address; `isSafe(url)` returns the same check as a boolean. Run when a URL is saved and again at delivery time, since DNS can change in between.

We need it so webhooks can't be used to reach the server's internal network (SSRF).

### Webhook DTO Records

Source:

- [`RotateWebhookSecretResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/webhook/dto/RotateWebhookSecretResponse.java)
- [`SaveWebhookRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/webhook/dto/SaveWebhookRequest.java)
- [`WebhookConfigResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/webhook/dto/WebhookConfigResponse.java)

- `SaveWebhookRequest`: `url` (required, max 2048), `enabled`, and `events`; used for create and update.
- `WebhookConfigResponse`: the webhook's settings; `generatedSecret` is set only on the create response.
- `RotateWebhookSecretResponse`: the new `secret`, returned once.

We need these as the webhook settings API contract.

### `EmailService` And `SmtpEmailService`

Source:

- [`EmailService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/email/EmailService.java)
- [`SmtpEmailService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/email/SmtpEmailService.java)

Email abstraction and its SMTP-backed implementation for transactional emails: `sendInvite`,
`sendEmailVerification`, `sendPasswordReset`, `sendDowngradeNotice`. SMTP works with any provider
(Resend, SES, Mailgun, Postmark, Gmail, a self-hosted mail server) rather than locking self-hosters
into one vendor's REST API. When `smtp.host` is blank, every method falls back to logging the link
at `INFO` instead of sending, so these flows are testable locally with no mail server.

We need them so invite/verification/reset delivery can be swapped or disabled without changing the domain logic that calls them.

### `WorkspaceWebhook`

Source:

- [`WorkspaceWebhookRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/webhook/WorkspaceWebhookRepository.java)
- [`WorkspaceWebhook.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/webhook/domain/WorkspaceWebhook.java)

JPA entity for one of a workspace's outbound webhooks, in `io.odunlamizo.relayflow.webhook.domain`. A workspace can own any number of rows — `id` is its own primary key and `workspaceId` scopes it.

Important fields:

- `id`
- `workspaceId`
- `url`
- `secret`
- `enabled`
- `events`
- `createdAt`
- `updatedAt`

We need it to persist webhook delivery settings and encrypted signing secrets.

`WorkspaceWebhookRepository` (in `io.odunlamizo.relayflow.webhook`) has `findByWorkspace` and `findInWorkspace`.

### `WebhookEventType`

Source: [`WebhookEventType.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/webhook/domain/WebhookEventType.java)

Enum of outbound webhook event types, in `io.odunlamizo.relayflow.webhook.domain` alongside `WorkspaceWebhook`.

Values:

- `CONTACT_CREATED` maps to payload event name `contact.created`.
- `CONTACT_UPDATED` maps to payload event name `contact.updated` — dispatched from every contact-field write path: manual edit (`ContactService.updateContactCustomFields`), AI extraction (`ContactCustomFieldWriter`), and the workflow Set Contact Field node (`SetContactFieldNodeExecutor`).
- `CONTACT_DELETED` maps to `contact.deleted` — dispatched by `ContactService.deleteContact` with a `ContactSnapshot` taken before the delete.
- `CONTACT_MERGED` maps to `contact.merged` — dispatched by `ContactService.mergeContacts` with a `ContactMergedPayload`. A merge doesn't also send `contact.deleted` for the merged-away contact.

We need it so persisted webhook subscriptions and dispatched payload names stay aligned.

### `ContactSnapshotBuilder`

Source: [`ContactSnapshotBuilder.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/webhook/ContactSnapshotBuilder.java)

Static builder in `io.odunlamizo.relayflow.webhook` (not `.domain` — it's a builder/utility, not a domain entity or enum, so it stays alongside `WebhookDispatchService`/`WebhookService`). `build(contact)` returns a `ContactSnapshot`, shared by every contact webhook (the write paths above, deletion, and both sides of a merge) so the shape can't drift between them. Custom field values are flattened directly onto the contact map (`{id, displayName, orderNumber: "123", ...}`), not nested under a `customFields` key. Tags are nested under `tags`.

We need it because the same payload had to be built from three different packages (`contact`, `agent`, `workflow.engine.executor`), all of which already depend on `io.odunlamizo.relayflow.webhook` for `WebhookDispatchService`.

### `ContactSnapshot`

Source: [`ContactSnapshot.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/webhook/dto/ContactSnapshot.java)

`record ContactSnapshot(Map<String, Object> contact)` in `io.odunlamizo.relayflow.webhook.dto` — the `contact.updated` and `contact.deleted` webhook payload. Its one field is a dynamically-keyed map (arbitrary custom field keys) rather than a fixed set of record components, since a record can't declare fields unknown at compile time.

We need it so the outer payload shape (`{"contact": {...}}`) is a typed DTO like the rest of `webhook.dto`, even though the inner contact map stays dynamic.

### `ContactMergedPayload`

Source: [`ContactMergedPayload.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/webhook/dto/ContactMergedPayload.java)

`record ContactMergedPayload(Map<String, Object> contact, Map<String, Object> mergedContact)` — the `contact.merged` payload: the kept contact and the one merged into it and deleted, both in the `ContactSnapshotBuilder` shape.

We need it so a consumer can tell a merge from a deletion and move the merged-away contact's data to the kept one.

## SSE Backend

### `SseController`

Source: [`SseController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/sse/SseController.java)

Exposes `GET /sse/workspace/{workspaceId}` as a text/event-stream endpoint. Responds with `Cache-Control: no-cache, no-transform` and `X-Accel-Buffering: no` so the web app's `/backend` proxy doesn't gzip the stream and nginx doesn't buffer it — either would hold events back.

We need it for real-time inbox updates without polling every second.

### `WorkspaceSseService`

Source: [`WorkspaceSseService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/sse/WorkspaceSseService.java)

Tracks workspace SSE emitters and broadcasts named events.

Important methods:

- `subscribe`: creates/registers an emitter for a workspace.
- `broadcast`: sends payloads to all active emitters in a workspace.

We need it so message and workspace changes can update open browser sessions immediately.

- `sendHeartbeats`: every 15 seconds sends an SSE comment to every open stream, so proxies with idle timeouts (Next.js's rewrite proxy drops a proxied response after 30s of silence) don't close quiet connections.
- `subscribe`: opens a stream with a 5-minute lifetime. It first sends `retry: 1000` so the browser reconnects after 1 second, and on timeout it removes the stream and calls `complete()`, closing the connection so the browser reconnects straight away.

### `SseBroadcastEvent`

Source: [`SseBroadcastEvent.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/sse/SseBroadcastEvent.java)

Application event containing `workspaceId`, `eventType` (`SseEventType`), and `payload`.

We need it to decouple domain transactions from SSE delivery.

### `SseEventType`

Source: [`SseEventType.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/sse/SseEventType.java)

Enum of SSE event names: `MESSAGE_CREATED`, `CONVERSATION_UPDATED`, `AI_DRAFT_CREATED`, `AI_ESCALATED`. `getEventName()` returns the dot-notation string (e.g. `"message.created"`) sent as the SSE event's `event:` field.

We need it so the ten-plus call sites that publish an `SseBroadcastEvent` share one source of truth for event names instead of each repeating the same string literal.

## Telegram Backend

### `TelegramController`

Source: [`TelegramController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/telegram/TelegramController.java)

HTTP controller for Telegram webhooks.

Endpoints:

- `webhook`: dedicated bot webhook per channel account, at `POST /telegram/webhook/{channelAccountId}`.

We need it as Telegram's inbound HTTP entry point.

### `TelegramAdapter`

Source: [`TelegramAdapter.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/telegram/TelegramAdapter.java)

Telegram integration service.

Important methods:

- `handleWebhook`: accepts dedicated bot updates.
- `processInboundMessage`: normalizes a Telegram message into contact, external identity, conversation, and message records. A `voice` or `audio` message is saved with `transcriptionStatus` `PENDING` and published as an `InboundAudioReceivedEvent` in place of the workflow events.
- `onOutboundMessage`: listens for outbound messages and sends them through Telegram.
- `sendTelegramMessage`: converts the text with `TelegramFormatter` and calls Telegram Bot API (`parse_mode: HTML`) with retry, attaching a one-time reply keyboard when button options are present.
- `sendTelegramMessageQuietly`: best-effort bot replies for linking/error hints.
- `createIdentity`, `createConversation`, `buildDisplayName`: helper methods for inbound normalization.
- `admitThroughWhitelist`: in a whitelist-only workspace, asks an unknown sender to share their phone number (`request_contact` keyboard). A shared, whitelisted number is saved as the identity's `verifiedPhoneNumber` (creating the contact if needed) and copied to the contact's `phone` field; any other number is told it isn't registered and nothing is stored. Saved contacts are checked by `verifiedPhoneNumber`, so one without it is asked to share their number.
- `resolveAudio`: reads a `voice` or `audio` attachment into an `InboundAudio`.
- `buildRawProfile`: captures the inbound update's `firstName`/`lastName` (trimmed, omitted if blank) onto the `ExternalIdentity.rawProfile` map, so `ReservedContactFieldResolver` can derive them.

We need it to keep Telegram-specific behavior out of the channel-agnostic messaging service.

### `TelegramWebhookRegistrar`

Source: [`TelegramWebhookRegistrar.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/telegram/TelegramWebhookRegistrar.java)

Registers a Telegram webhook for a dedicated bot token.

We need it so workspace-owned Telegram bots can receive inbound updates automatically.

### `TelegramMediaDownloader`

Source: [`TelegramMediaDownloader.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/telegram/TelegramMediaDownloader.java)

`ChannelMediaDownloader` for Telegram: calls `getFile` with the bot token for the file's path, then downloads it from `api.telegram.org/file/bot<token>/<path>`.

### `TelegramFormatter`

Source: [`TelegramFormatter.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/telegram/TelegramFormatter.java)

`toHtml(text)` converts WhatsApp-style formatting to Telegram HTML: `*bold*` → `<b>`, `_italic_` → `<i>`, `~strike~` → `<s>`, `` `code` `` → `<code>`, ```` ```block``` ```` → `<pre>`, and a line starting with `- ` or `* ` → `• `. Everything else is HTML-escaped. A marker only counts at a word boundary with no space just inside it, styles don't span lines, nothing inside code is formatted, and the earliest outermost match wins so tags never overlap. The same rules are in the web app's `message-formatting.ts`.

We need it so one message text formats the same on WhatsApp (which reads these markers natively) and Telegram, and so `<` or `&` in a message can't make Telegram reject it.

### `TelegramSendException`

Source: [`TelegramSendException.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/telegram/TelegramSendException.java)

Exception thrown when Telegram delivery fails.

We need it so outbound message creation can roll back and surface a useful `502` to the frontend.

### `TelegramExceptionHandler`

Source: [`TelegramExceptionHandler.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/telegram/TelegramExceptionHandler.java)

`@RestControllerAdvice` scoped to `TelegramSendException`, `@Order(Ordered.HIGHEST_PRECEDENCE)` so it's always checked before `CommonExceptionHandler`'s catch-all. See [`CommonExceptionHandler`](#commonexceptionhandler) for why the order matters.

Handles:

- `TelegramSendException` as `502`.

### `TelegramFailures`

Source: [`TelegramFailures.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/telegram/TelegramFailures.java)

`describe(exception)` turns a Telegram API failure into `HTTP <status>: <body>`, or the exception's class name, for logs and `TelegramSendException` messages.

We need it because the Telegram API URL contains the bot token, and the default exception message includes the URL.

### Telegram DTO Records

Source:

- [`TelegramAudio.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/telegram/dto/TelegramAudio.java)
- [`TelegramChat.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/telegram/dto/TelegramChat.java)
- [`TelegramContact.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/telegram/dto/TelegramContact.java)
- [`TelegramMessage.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/telegram/dto/TelegramMessage.java)
- [`TelegramUser.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/telegram/dto/TelegramUser.java)
- [`TelegramWebhookPayload.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/telegram/dto/TelegramWebhookPayload.java)

- `TelegramWebhookPayload`
- `TelegramMessage`
- `TelegramUser`
- `TelegramChat`
- `TelegramContact`
- `TelegramAudio`: a `voice` or `audio` attachment — `fileId`, `duration`, `mimeType`.

We need these records to deserialize Telegram's webhook JSON into typed Java data.

## WhatsApp Backend

### `WhatsAppController`

Source: [`WhatsAppController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/WhatsAppController.java)

HTTP controller for WhatsApp Business Cloud API webhooks.

Endpoints:

- `verifyWebhook`: handles Meta's `hub.challenge` verification request.
- `webhook`: accepts inbound WhatsApp webhook payloads.

We need it as WhatsApp's inbound HTTP entry point.

### `WhatsAppAdapter`

Source: [`WhatsAppAdapter.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/WhatsAppAdapter.java)

WhatsApp integration service.

Important methods:

- `verifyWebhook`: validates Meta verification mode/token and returns the challenge text.
- `handleWebhook`: accepts inbound WhatsApp payloads.
- `processInboundMessage`: normalizes supported text, interactive button-reply, or audio messages into contact, identity, conversation, and message records. Drops the message first if `ContactAccessService.isAllowed` rejects the sender's number. An audio message is saved with `transcriptionStatus` `PENDING` and published as an `InboundAudioReceivedEvent` in place of the workflow events.
- `onOutboundMessage`: listens for outbound messages and sends them through WhatsApp.
- `sendWhatsAppMessage`: calls Meta Graph API with retry, sending 1-3 options as native interactive buttons and 4+ options as numbered plain text.
- `resolveMessageText`: extracts text from inbound plain text and interactive button replies.
- `resolveAudio`: reads an `audio` message into an `InboundAudio`.
- `createIdentity`, `createConversation`, `resolveDisplayName`: helper methods for inbound normalization.

We need it to keep WhatsApp-specific webhook, credential, and Graph API behavior out of the channel-agnostic messaging service.

### `WhatsAppMediaDownloader`

Source: [`WhatsAppMediaDownloader.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/WhatsAppMediaDownloader.java)

`ChannelMediaDownloader` for WhatsApp: looks up the media ID on the Graph API for a download URL, then fetches it. Both requests send the channel's access token.

### `WhatsAppCredentials`

Source: [`WhatsAppCredentials.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/WhatsAppCredentials.java)

Plaintext credential record that is JSON-serialized and encrypted in `channel_accounts.encrypted_credentials`.

Important fields:

- `accessToken`
- `phoneNumberId`
- `verifyToken`

We need it because WhatsApp requires both outbound Graph API credentials and a webhook verification secret.

### `WhatsAppSendException`

Source: [`WhatsAppSendException.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/WhatsAppSendException.java)

Exception thrown when outbound WhatsApp delivery fails after retry.

We need it so failed WhatsApp delivery can be surfaced to callers and avoid pretending a message was delivered.

### WhatsApp DTO Records

Source:

- [`WhatsAppAudio.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/dto/WhatsAppAudio.java)
- [`WhatsAppButtonReply.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/dto/WhatsAppButtonReply.java)
- [`WhatsAppChange.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/dto/WhatsAppChange.java)
- [`WhatsAppContactEntry.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/dto/WhatsAppContactEntry.java)
- [`WhatsAppContactProfile.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/dto/WhatsAppContactProfile.java)
- [`WhatsAppEntry.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/dto/WhatsAppEntry.java)
- [`WhatsAppInteractive.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/dto/WhatsAppInteractive.java)
- [`WhatsAppMessage.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/dto/WhatsAppMessage.java)
- [`WhatsAppTextBody.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/dto/WhatsAppTextBody.java)
- [`WhatsAppValue.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/dto/WhatsAppValue.java)
- [`WhatsAppWebhookPayload.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/whatsapp/dto/WhatsAppWebhookPayload.java)

- `WhatsAppWebhookPayload`
- `WhatsAppEntry`
- `WhatsAppChange`
- `WhatsAppValue`
- `WhatsAppContactEntry`
- `WhatsAppContactProfile`
- `WhatsAppMessage`
- `WhatsAppTextBody`
- `WhatsAppInteractive`
- `WhatsAppButtonReply`
- `WhatsAppAudio`: an `audio` message's media `id`, `mimeType`, and `voice` flag.

We need these records to deserialize Meta's webhook JSON into typed Java data.

## Workflow Backend

### `WorkflowController`

Source: [`WorkflowController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/WorkflowController.java)

REST controller for workflow definition CRUD.

Important methods:

- `listWorkflows`
- `createWorkflow`
- `getWorkflow`
- `updateWorkflow`
- `deleteWorkflow`

`listWorkflows` and `getWorkflow` require workspace membership (`assertMember`).

We need it so the workflow builder UI can create, edit, publish, and delete workflow definitions.

### `WorkflowService`

Source: [`WorkflowService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/WorkflowService.java)

Business service for workflow definitions.

Important methods:

- `listWorkflows`
- `createWorkflow`
- `getWorkflow`
- `updateWorkflow`
- `deleteWorkflow`
- `getDefinition`
- `getWorkspace`
- `toDto`

We need it to validate workspace ownership existence, apply partial updates, and validate graphs before enabling workflows.

### `WorkflowGraphValidator`

Source: [`WorkflowGraphValidator.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/WorkflowGraphValidator.java)

Validates workflow graph JSON before publish.

Important validation rules:

- exactly one trigger node.
- known trigger event.
- known node types.
- every node is reachable from the trigger.
- Jump To links count as reachability paths even though they are stored in node data rather than edges.
- every condition branch has an edge.
- every non-last condition branch has at least one condition configured, and every condition has a variable selected — the last branch is exempt from both. A condition without an operator means "is equal to", in the editor and the engine (see `ConditionNodeExecutor` — it's the implicit fallback and its conditions are never evaluated).
- the required node content exists.
- defined Ask Question options and "Other" branch are connected.
- Jump To nodes have a configured target, cannot target themselves, and reference an existing node.
- HTTP Request nodes have a non-blank URL.
- Set Variable nodes have a non-blank variable name.
- Set Contact Field nodes have a field selected.
- Set Contact Tag nodes have a tag selected.
- Condition nodes: every non-fallback branch has at least one condition row with both `variable` and `operator` set. The last branch is always the fallback and is exempt.

We need it because draft graphs can be incomplete, but published workflows must be executable.

### `WorkflowValidationException`

Source: [`WorkflowValidationException.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/WorkflowValidationException.java)

Runtime exception for publish-time workflow validation failures.

We need it so frontend can display actionable validation errors.

### `WorkflowExceptionHandler`

Source: [`WorkflowExceptionHandler.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/WorkflowExceptionHandler.java)

`@RestControllerAdvice` scoped to `WorkflowValidationException`, `@Order(Ordered.HIGHEST_PRECEDENCE)` so it's always checked before `CommonExceptionHandler`'s catch-all. See [`CommonExceptionHandler`](#commonexceptionhandler) for why the order matters.

Handles:

- `WorkflowValidationException` as `400`, with the exception's message as the response body.

### `WorkflowRunCleanupScheduler`

Source: [`WorkflowRunCleanupScheduler.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/WorkflowRunCleanupScheduler.java)

Two scheduled jobs:

- `cleanupExpiredRuns` (hourly): deletes runs and their steps older than `relayflow.workflow.run-retention-days`.
- `expireWaitingRuns` (every minute): hands each `WAITING` run past its `expiresAt` to `WorkflowEngineService.expireWaitingRun`, which follows the Ask Question's "No reply" path.

We need it so run history doesn't grow forever and unanswered questions don't wait forever.

### `WorkflowStartupRecovery`

Source: [`WorkflowStartupRecovery.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/WorkflowStartupRecovery.java)

On `ApplicationReadyEvent`, fails every run still marked `RUNNING` through `WorkflowEngineService.failInterruptedRun`, and logs how many it found.

We need it because a run that was executing when the API stopped can never finish, and would otherwise keep its conversation locked.

## Workflow Domain Entities And Enums

### `NodeType`

Source: [`NodeType.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/NodeType.java)

Enum of workflow node type identifiers understood by the backend.

Important values:

- `TRIGGER`
- `SEND_MESSAGE`
- `CONDITION`
- `HTTP_REQUEST`
- `SET_VARIABLE`
- `SET_CONTACT_FIELD`
- `END_CONVERSATION`
- `WAIT_FOR_REPLY`
- `JUMP_TO`

Important methods:

- `getValue`: returns the camelCase graph JSON type string.
- `fromValue`: resolves a graph JSON type string back to a known enum value.

We need it so the validator, engine, and executors share one source of truth for recognized workflow node types.

### `WorkflowDefinition`

Source: [`WorkflowDefinition.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/domain/WorkflowDefinition.java)

JPA entity storing a workflow's name, enabled state, and `draftGraph` JSON.

We need it as the saved graph edited by the builder and executed by the engine.

### `WorkflowRun`

Source: [`WorkflowRun.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/domain/WorkflowRun.java)

JPA entity for one workflow execution.

Important fields:

- `workflowDefinition`
- `workspace`
- `conversation`
- `status`
- `startedAt`, `finishedAt`
- `errorMessage`
- `waitingAtNodeId`
- `contextSnapshot`
- `steps`

We need it for observability, retries/resume, and future run log UI.

### `WorkflowRunStep`

Source: [`WorkflowRunStep.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/domain/WorkflowRunStep.java)

JPA entity for one executed workflow node.

Important fields:

- `nodeId`
- `nodeType`
- `status`
- `inputSnapshot`
- `outputSnapshot`
- `errorMessage`
- `startedAt`, `finishedAt`, `durationMs`

We need it so every workflow run is inspectable step by step.

### `WorkflowRunStatus`

Source: [`WorkflowRunStatus.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/domain/WorkflowRunStatus.java)

Enum for run lifecycle: running, completed, failed, waiting, cancelled. `CANCELLED` means the conversation was closed while the run was running or waiting.

We need it to distinguish active, done, broken, paused, and stopped workflow runs.

### `WorkflowRunStepStatus`

Source: [`WorkflowRunStepStatus.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/domain/WorkflowRunStepStatus.java)

Enum for step lifecycle.

We need it for per-node execution logs.

## Workflow DTO Records

Source:

- [`CreateWorkflowDefinitionRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/dto/CreateWorkflowDefinitionRequest.java)
- [`UpdateWorkflowDefinitionRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/dto/UpdateWorkflowDefinitionRequest.java)
- [`WorkflowDefinitionResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/dto/WorkflowDefinitionResponse.java)
- [`WorkflowRunDetailResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/dto/WorkflowRunDetailResponse.java)
- [`WorkflowRunResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/dto/WorkflowRunResponse.java)
- [`WorkflowRunStepResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/dto/WorkflowRunStepResponse.java)

- `CreateWorkflowDefinitionRequest`: workspace ID and name.
- `UpdateWorkflowDefinitionRequest`: optional name, enabled state, and draft graph.
- `WorkflowDefinitionResponse`: API shape of a workflow definition.
- `WorkflowRunResponse`: one run in the run history list (status, timing, error, and the node it's waiting at).
- `WorkflowRunDetailResponse`: the same fields plus its `steps`.
- `WorkflowRunStepResponse`: one step's node, status, input and output snapshots, error, and duration.

We need these as the builder API contract.

## Workflow Engine Components

### `WorkflowEngineService`

Source: [`WorkflowEngineService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/WorkflowEngineService.java)

Core workflow runtime.

Important methods:

- `executeWorkflow`: starts a run from a trigger event. An unpublished (`enabled = false`) workflow never runs, whoever calls it.
- `resumeWorkflow`: resumes a run paused by Ask Question.
- `expireWaitingRun`: called by `WorkflowRunCleanupScheduler` for a `WAITING` run past its `expiresAt`. Records the Ask Question step as `FAILED` ("No reply within N minutes") and follows the node's `noReply` edge, or its `invalid` edge when it has a `validationHook`. The run then finishes `COMPLETED` as usual; with neither edge connected it is marked `FAILED`.
- `setConversationLock`: marks a conversation as workflow-owned or releases it.
- `walk`: traverses the graph.
- `executeStep`: executes one node and records its step log.
- `resolveNextNode`: chooses the next node based on source handles.
- direct Jump To handling: skips normal edge resolution when a node result includes `jumpToNodeId`.
- `resolveReplyTarget`: after `ReplyRouter` decides on a reply, finds the node to continue at. A validated reply's `valid` handle falls back to the node's unlabelled edge; `invalid` has no fallback, so with nothing connected the run ends.
- reply retries: when `ReplyRouter` returns a retry, `resumeWorkflow` sends the hook's error message via `WorkflowMessageSender`, increments `WorkflowRun.replyAttempts`, and leaves the run `WAITING` with its context untouched. `replyAttempts` resets to 0 whenever the run leaves the waiting node.
- `buildContext`: seeds built-in variables from workspace, conversation, contact, and triggering message.
- `newStep`, `finishStep`: create durable step logs.
- `parseNodes`, `parseEdges`, `buildAdjacency`: convert graph JSON into runtime records.

We need it to turn saved workflow graph definitions into real automation execution and to keep agent replies from racing active workflow runs.

### `ExecutionContext`

Source: [`ExecutionContext.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/ExecutionContext.java)

Mutable variable store for one workflow run.

Important methods:

- `setVariable`: creates or overwrites variables.
- `removeVariable`: deletes a variable, so it reads as not set.
- `interpolate`: resolves `{{variable}}` placeholders.
- `snapshot`: captures variables for run logs.

We need it because RelayFlow's core automation promise depends on explicit, overwritable variables.

### `VariableInterpolator`

Source: [`VariableInterpolator.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/VariableInterpolator.java)

Static utility for resolving placeholders in text.

Important methods:

- `interpolate`
- `resolve`

`{{secrets.NAME}}` is a reserved namespace `interpolate` deliberately passes through unresolved — it's the only placeholder kind not resolved here. Only `HttpRequestNodeExecutor` resolves it, in a second pass after `interpolate` runs, so a decrypted secret never enters the variable map or a persisted run snapshot.

We need it so messages, URLs, headers, bodies, and condition values can use workflow variables.

### `GraphNode`

Source: [`GraphNode.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/GraphNode.java)

Runtime record for a parsed graph node: `id`, `type`, and `data`.

We need it to avoid passing raw map structures into executors.

### `GraphEdge`

Source: [`GraphEdge.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/GraphEdge.java)

Runtime record for a parsed graph edge: `id`, `source`, `target`, and `sourceHandle`.

We need it to choose the next node after conditions, HTTP branches, and Ask Question options.

### `NodeExecutor`

Source: [`NodeExecutor.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/NodeExecutor.java)

Interface implemented by each node type.

Important methods:

- `nodeType`: identifies which graph node type the executor handles.
- `execute`: performs node behavior and returns routing/output info.

We need it so node behavior is pluggable and the engine does not contain every node's business logic.

The backend now returns `NodeType` from `nodeType`, not a raw string, so node identity is centralized.

### `NodeExecutionResult`

Source: [`NodeExecutionResult.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/NodeExecutionResult.java)

Record returned from node execution.

Important factory methods:

- `next`: proceed through default edge.
- `handle`: proceed through a named branch/handle.
- `waiting`: pause the run.
- `jumpTo`: redirect execution directly to another node ID.

We need it to standardize how nodes communicate routing, output, wait state, and direct jumps to the engine.

### `NodeExecutionException`

Source: [`NodeExecutionException.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/NodeExecutionException.java)

Runtime exception for node-level failures.

We need it so failed steps can be logged and runs can be marked failed.

### Workflow Trigger Events

Source:

- [`ConversationMessageReceivedEvent.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/ConversationMessageReceivedEvent.java)
- [`ConversationOpenedEvent.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/ConversationOpenedEvent.java)

- `ConversationOpenedEvent`: published when an inbound message opens or reopens a conversation.
- `ConversationMessageReceivedEvent`: published when a message arrives in an already-open conversation.

We need these events to start workflows and resume waiting workflows after transactions commit.

### `WorkflowTriggerListener`

Source: [`WorkflowTriggerListener.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/WorkflowTriggerListener.java)

Listens for `ConversationOpenedEvent` and starts enabled workflows whose trigger is `conversation_opened`.

We need it to connect inbound conversations to workflow automation without blocking the Telegram webhook transaction.

### `WorkflowResumeListener`

Source: [`WorkflowResumeListener.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/WorkflowResumeListener.java)

Listens for `ConversationMessageReceivedEvent` and resumes `WAITING` workflow runs for the conversation.

We need it to implement Ask Question / wait-for-reply behavior.

### `ReplyRouter`

Source: [`ReplyRouter.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/ReplyRouter.java)

Decides what a contact's reply to an Ask Question node does: which variables to set and which handle to follow, or that the question should be asked again.

Important behavior:

- defined mode: matches the reply against options by text (case-insensitive), then by position ("1", "2", …); saves the canonical option text; unmatched replies follow `default` ("Other").
- generic mode, no `validationHook`: saves the raw reply into `responseVariable` and follows the unlabelled edge.
- generic mode with `validationHook` (`builtin:<key>` or `custom:<id>`): runs the hook via `HookService.runHook`, passing `validationErrorMessage` as an optional override.
  - accepted → saves the hook's (possibly transformed) value into `responseVariable`, sets any extra variables the hook returned, follows `valid`.
  - rejected with attempts left (`maxAttempts`, default 3, clamped to 1–10) → returns a retry carrying the error message; nothing is saved.
  - rejected on the last attempt → follows `invalid`.
  - hook error (unknown hook, FEEL failure, timeout) → throws `NodeExecutionException`, failing the run.
  - a rejected voice reply (the engine passes `voiceReply` when the message has a `transcriptionStatus`) goes through `VoiceReplyConverter` first. When it returns a value, the hook runs again on it, and an accepted result replaces the rejection. Typed replies are never converted.
- returns an `output` map (reply, convertedReply, hook, outcome, value/attempt) that the engine records as a run step whenever a hook ran.

We need it to route replies and validation retries for Ask Question nodes.

### `VoiceReplyConverter`

Source: [`VoiceReplyConverter.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/VoiceReplyConverter.java)

Asks the chat model to turn a rejected voice reply into the value its hook expects, such as "Five thousand naira." into `5000`.

Important behavior:

- uses the workspace's chat model provider and model, then the instance's, through `LlmClientFactory.getClient(settings, null)`; there's no agent provider.
- sends the interpolated question, the transcript, and the hook's error message.
- returns nothing when no provider is chosen, the call fails, the reply is empty, or it matches the transcript, so the reply stays rejected.

We need it because transcripts are written as sentences, with punctuation and numbers as words, which strict hooks reject.

### `WorkflowMessageSender`

Source: [`WorkflowMessageSender.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/WorkflowMessageSender.java)

Persists a workflow-authored outbound message, broadcasts `message.created` over SSE, and publishes `OutboundMessageEvent` (with optional button options) for the channel adapter.

Used by Send Message, Ask Question, and validation retries.

## Workflow Node Executors

### `TriggerNodeExecutor`

Source: [`TriggerNodeExecutor.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/executor/TriggerNodeExecutor.java)

No-op executor for the trigger node.

We need it because the trigger is part of the graph and must be recorded/traversed, even though it does not perform an action.

### `SendMessageNodeExecutor`

Source: [`SendMessageNodeExecutor.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/executor/SendMessageNodeExecutor.java)

Interpolates the node's message and sends it through `WorkflowMessageSender`. The text may use WhatsApp-style formatting, which the Telegram adapter converts.

We need it to let workflows respond to contacts through the active channel.

### `ConditionNodeExecutor`

Source: [`ConditionNodeExecutor.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/executor/ConditionNodeExecutor.java)

Evaluates configured branches, in order, against variables — returns the first branch whose conditions pass.

Supported operators include equality, comparison, contains, starts/ends with, is set, and is not set.

The **last** branch in the list is always the fallback: it's taken unconditionally once every earlier branch has failed, and its own conditions (if any) are ignored entirely at that point — it doesn't need to have any configured. Every non-last branch, by contrast, must have at least one condition — a non-last branch with none always evaluates to `false` (never matches, effectively dead code), which `WorkflowGraphValidator` rejects at publish time (`"branch '<label>' ... has no conditions configured"`) precisely because it can't ever do anything. See `NodeConfigPanel`'s `ConditionForm` for how the config UI reflects this (no conditions/delete UI on the last branch).

We need it for branching automation logic.

### `HttpRequestNodeExecutor`

Source: [`HttpRequestNodeExecutor.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/executor/HttpRequestNodeExecutor.java)

Executes configurable HTTP requests.

Important config fields:

- `method`
- `url`
- `headers`
- `body`
- `contentType`
- `timeoutSeconds`
- `responseStatusVariable`
- `responseMappings`

It routes to `success` on 2xx and `error` otherwise, storing `error.message` on failure.

Just before sending, it removes `responseStatusVariable` and every `responseMappings` variable, after the request has been built so the request can still use their old values. A call that gets no response (timeout, connection failure) therefore leaves the status variable not set, and a mapped field missing from the response leaves its variable not set, instead of either keeping a value from an earlier call in the same run — which matters when a Jump To sends the run back through the same node.

After the normal `context.interpolate(...)` pass, `url`, each header value, and `body` also go through a second `resolveSecrets` pass that resolves any `{{secrets.NAME}}` left untouched by `VariableInterpolator` — via `SecretService.resolveDecrypted`, fetched fresh per call, never cached or assigned to a variable. An unresolvable secret name throws `NodeExecutionException`, failing the step loudly rather than sending a request with a blank credential.

We need it to integrate workflows with external APIs while giving users timeout and response mapping control.

### `SetVariableNodeExecutor`

Source: [`SetVariableNodeExecutor.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/executor/SetVariableNodeExecutor.java)

Sets or overwrites a workflow variable.

Important config fields:

- `variableName`
- `value`

We need it to directly address the product goal that variables must be overridable.

### `SetContactFieldNodeExecutor`

Source: [`SetContactFieldNodeExecutor.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/executor/SetContactFieldNodeExecutor.java)

Writes a value to a contact's custom field — a reserved key or a workspace-defined `ContactFieldDefinition` key.

Important config fields:

- `fieldKey`
- `value`

Important behavior:

- Loads the `Conversation` (and its `Contact`/`Workspace`) via `ConversationRepository`, checks `fieldKey` against `ReservedContactField.isReserved` and `Workspace.contactFieldDefinitions` — an unwritable key is a no-op, recorded in the step output as `skipped`.
- Unlike `ContactCustomFieldWriter`'s AI-extraction path, this always overwrites — it's a deliberate, operator-configured action (like a manual edit), not a speculative guess that needs a "don't clobber" guard.
- Calls `ContactDisplayNameSync.apply(contact)` after writing, so setting `firstName`/`lastName` through this node keeps `displayName` in sync the same way an AI extraction does.

We need it as the third way (alongside manual edit and AI extraction) to set a contact field value, for channels or data sources the AI agent can't reach and auto-derivation doesn't cover.

### `SetContactTagNodeExecutor`

Source: [`SetContactTagNodeExecutor.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/executor/SetContactTagNodeExecutor.java)

Sets a contact tag (`tagKey`) to `value` (interpolated), or clears it when the value is blank, through `ContactTagService`, so an undefined tag or disallowed value fails the step with the same message the API gives. Updates `contact.tags.<key>` for later steps.

We need it so a workflow can record a status, such as `kyc_status = verified`, on the contact.

### `WaitForReplyNodeExecutor`

Source: [`WaitForReplyNodeExecutor.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/executor/WaitForReplyNodeExecutor.java)

Sends a question to the contact and returns a waiting result.

Modes:

- generic: save reply text into `responseVariable` — or, with a `validationHook` set, validate it first and branch into `valid` / `invalid` (see `ReplyRouter`).
- defined: route based on exact option match or option number, optionally saving the selected value into `responseVariable`, with default "Other" branch.

Every mode also has a `noReply` output, followed when the contact doesn't reply within `timeoutMinutes` (see `WorkflowEngineService.expireWaitingRun`).

It publishes option labels through `OutboundMessageEvent` so adapters can render Telegram reply keyboards or WhatsApp interactive buttons.

We need it for interactive customer automations.

### `JumpToNodeExecutor`

Source: [`JumpToNodeExecutor.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/executor/JumpToNodeExecutor.java)

Redirects execution directly to another node by ID, bypassing normal edge traversal.

Important config fields:

- `targetNodeId`
- `maxJumps`

Important behavior:

- stores a per-node jump counter in the execution context.
- stops the branch normally when the configured jump limit is reached.

We need it to support controlled workflow loops without allowing unbounded execution.

### `EndConversationNodeExecutor`

Source: [`EndConversationNodeExecutor.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/engine/executor/EndConversationNodeExecutor.java)

Optionally sends a closing message and marks the conversation closed.

We need it for workflows that complete support flows or hand off after resolution.

## Hooks

Hooks (package `io.odunlamizo.relayflow.hook`) are FEEL (DMN's Friendly Enough Expression Language) expressions run against a value. There are two hook points: an open-ended Ask Question reply (`validationHook` on the node) and a value an AI agent extracts (`validationHook` on an `ExtractionField`, run by `ExtractedDataValidator`). Built-in and user-defined hooks are evaluated identically, via Camunda's `feel-engine` (`org.camunda.feel:feel-engine`).

### `FeelHookEvaluator`

Source: [`FeelHookEvaluator.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/hook/FeelHookEvaluator.java)

Evaluates a hook expression. The expression sees `value` (the input) and `variables` (the run's variables, nested by their dotted names — `contact.name` becomes `variables.contact.name`; a name clashing with an existing value is skipped).

Result interpretation:

- `true` → accept the value unchanged.
- `false` / `null` → reject with the hook's error message.
- a context with a `valid` entry → full control: `{valid: true, value: …, variables: {…}}` or `{valid: false, error: "…"}`. Each context entry can see the earlier ones, so `value` must come last or it shadows the input for the entries after it.
- anything else → accept, storing the result in place of the original value. Results are converted to JSON-safe values (dates and durations become ISO strings; FEEL returns whole numbers as `Long` and decimals as `Double`).

Safety:

- FEEL external functions (Java method calls from an expression) are disabled.
- FEEL has no recursion, but a large `for` range can still take a long time or a lot of memory. Each evaluation runs on a dedicated 4-thread pool (queue of 100) with a 2-second timeout. A timed-out evaluation can't be interrupted, so its thread stays busy until it finishes — the bounded pool only caps how many can pile up. Only members with `WORKFLOWS_WRITE` can author hooks.
- `getSuppressedFailures()` (e.g. a misspelled function name that silently evaluated to `null`) are returned as `warnings` for the authoring UI.

We need it so workspaces can validate and transform replies with their own rules without running arbitrary code on the server.

### `HookFunctionProvider`

Source: [`HookFunctionProvider.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/hook/HookFunctionProvider.java)

Java-backed FEEL functions available to every hook, on top of FEEL's standard library:

- `is email(text)`
- `is url(text)` — http/https with a host.
- `normalize phone number(text)` — strips spaces, dots, dashes, parentheses; `00` → `+`; `null` unless 7–15 digits remain.
- `parse date(text)` — ISO dates and written-month formats (`23 September 2026`, `Sep 23, 2026`); numeric formats like `09/10/2026` are not accepted; impossible dates are `null`.

A non-text argument yields `false` / `null`, so hooks built on these reject rather than fail.

### `BuiltInHook`

Source: [`BuiltInHook.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/hook/domain/BuiltInHook.java)

Enum of hooks every workspace has: `EMAIL`, `PHONE_NUMBER`, `NUMBER`, `WHOLE_NUMBER`, `DATE`, `URL`. Each is a plain FEEL expression plus a display name, description, and default error message; referenced as `builtin:<lowercase name>` (e.g. `builtin:phone_number`). The settings UI lets users copy one into a custom hook to adapt it.

### `HookService`

Source: [`HookService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/hook/HookService.java)

- `listBuiltInHooks`, `listHooks`.
- `createHook` / `updateHook`: reject an expression FEEL can't parse (400) and a duplicate name (409).
- `deleteHook`: refuses (409, naming them) while any of the workspace's workflow graphs or AI agents' extraction fields references `custom:<id>`.
- `hookExists`: whether a `builtin:` / `custom:` key resolves in the workspace — used by `AiAgentConfigurationService` to reject an extraction field pointing at a missing hook.
- `testHook`: evaluates an unsaved expression against a sample value — backs the editor's "Test" box.
- `runHook`: resolves `builtin:` / `custom:` keys (custom hooks are workspace-scoped) and evaluates; an unknown key is an `ERROR` outcome.
- `validateHookReferences`: called by `WorkflowService` when a workflow is enabled, alongside `WorkflowGraphValidator` — fails if an Ask Question node references a hook that doesn't exist.

Editing a custom hook applies immediately to every workflow and AI agent using it.

### `HookController`

Source: [`HookController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/hook/HookController.java)

REST controller at `/workspaces/{workspaceId}/hooks`. Reads (`GET`, `GET /built-in`) need workspace membership; `POST`, `PUT /{hookId}`, `DELETE /{hookId}`, and `POST /test` need `WORKFLOWS_WRITE`.

### `Hook`

Source:

- [`Hook.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/hook/domain/Hook.java)
- [`HookOutcome.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/hook/domain/HookOutcome.java)
- [`HookOutcomeStatus.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/hook/domain/HookOutcomeStatus.java)
- [`BuiltInHookResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/hook/dto/BuiltInHookResponse.java)
- [`HookResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/hook/dto/HookResponse.java)
- [`SaveHookRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/hook/dto/SaveHookRequest.java)
- [`TestHookRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/hook/dto/TestHookRequest.java)
- [`TestHookResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/hook/dto/TestHookResponse.java)

JPA entity (`hooks`, migration `V6__hooks_and_escalation_types.sql`) for a user-defined hook: `name` (unique per workspace), optional `description`, `expression`, `errorMessage`. `key()` returns the node reference, `custom:<id>`.

DTOs: `SaveHookRequest`, `HookResponse`, `BuiltInHookResponse`, `TestHookRequest`, `TestHookResponse`. Outcome types: `HookOutcome`, `HookOutcomeStatus` (`ACCEPTED`, `REJECTED`, `ERROR`).

## Knowledge Sources

Knowledge sources (package `io.odunlamizo.relayflow.knowledge`) let an AI agent's knowledge base include live business data. A source is a named GET request that returns JSON; a knowledge question or answer refers to one of its values as `{{sources.NAME.path}}`, and the agent sees the current value each time it replies. Sources belong to the workspace, so every agent can use them. They hold business data, not anything about the contact, so one response serves every conversation.

### `KnowledgeSourceFetcher`

Source: [`KnowledgeSourceFetcher.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/KnowledgeSourceFetcher.java)

- `fetchUncached(workspaceId, url, headers)`: sends the GET, with `Accept: application/json` (a header of the source's own replaces it), following redirects, with a 5-second connect and response timeout. `{{secrets.NAME}}` in the URL or a header value is replaced with the decrypted secret just before sending; the value never appears in results or logs. Returns a `FetchResult` (`statusCode`, raw `body`, parsed `json`, `error`); `error` is set for an unknown secret, an invalid URL or header, a timeout or connection failure, a non-2xx status, or a body that isn't JSON.
- `fetch(source)`: the same, but reuses a successful response for the source's `cacheSeconds`. The cache is in memory, per API instance, keyed by source ID and its `updatedAt`, so editing a source fetches it fresh. Failures aren't kept, so the next reply tries again. `evict(sourceId)` drops an entry.

### `KnowledgeTemplateRenderer`

Source:

- [`KnowledgeTemplateRenderer.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/KnowledgeTemplateRenderer.java)
- [`RenderedKnowledge.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/RenderedKnowledge.java)

Fills `{{sources.NAME.path}}` placeholders. `path` is dot-separated with `[n]` for array items (`rates.usd`, `branches[0].city`, or `[0].name` for a top-level array); with no path the whole response is used. Spaces inside the braces are allowed.

- `renderKnowledgeBase(workspaceId, entries)`: returns `RenderedKnowledge` (the entries with values filled in, and `failures`). Each source referenced is looked up once and all are fetched at the same time. A value that's text, a number, or a boolean is inserted as text; an object or array as compact JSON.
- A placeholder that can't be filled becomes `(unavailable)` (`UNAVAILABLE`) and adds a failure: an unknown source name, a failed fetch (`rates: HTTP 503`), or nothing (or `null`) at the path. Failures are logged as a warning.
- Knowledge with no placeholders is returned as it is, without a query.
- `renderText(workspaceId, text)`: the same for one text, used by the preview endpoint.

Called by `AiAgentInvocationService` before each LLM call. The filled-in values are never saved.

### `KnowledgeSourceService`

Source: [`KnowledgeSourceService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/KnowledgeSourceService.java)

- `listSources`, `createSource`, `updateSource`, `deleteSource`. Names are unique per workspace (409). `cacheSeconds` defaults to 60. Fields are trimmed, and headers with a blank value are saved with `""`.
- Renaming or deleting a source is refused (409, naming the agents) while an AI agent's knowledge base refers to it.
- Updating or deleting a source drops its cached response.
- `testSource(workspaceId, request)`: fetches an unsaved URL and headers without the cache and returns the status, the response formatted as JSON (or raw when it isn't JSON) cut to 20,000 characters, and any error. Backs the editor's Test button.
- `listFields(workspaceId, sourceId)`: fetches a saved source through the cache and lists its value paths (such as `rates.usd` or `[0].name`) with each one's current value, cut to 60 characters. Only the first item of an array is used, at most 200 fields are listed, and keys a path can't reach (with `.`, `[`, `]`, `{` or `}`) and null values are left out. A failed fetch returns no fields and the error. Backs `KnowledgeSourcePicker`.
- `preview(workspaceId, text)`: fills a knowledge text with live values. Backs "Preview with live values" in `AiAgentPanel`.

### `KnowledgeSourceController`

Source: [`KnowledgeSourceController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/KnowledgeSourceController.java)

REST controller at `/workspaces/{workspaceId}/knowledge-sources`: `GET`, `POST`, `PUT /{sourceId}`, `DELETE /{sourceId}`, `GET /{sourceId}/fields`, `POST /test`, and `POST /preview`. Every endpoint needs `AI_AGENT_WRITE`, including the list, since headers can hold API keys typed in directly.

### `KnowledgeSource`

Source:

- [`KnowledgeSource.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/domain/KnowledgeSource.java)
- [`KnowledgeSourceHeader.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/domain/KnowledgeSourceHeader.java)

JPA entity (`knowledge_sources`, migration `V14__knowledge_sources.sql`): `name` (unique per workspace, `[A-Za-z][A-Za-z0-9_]*` so it fits a placeholder), `url`, `headers` (JSONB list of `KnowledgeSourceHeader` `{key, value}`), and `cacheSeconds` (0–3600; 0 fetches for every reply).

### Knowledge DTO Records

Source:

- [`SaveKnowledgeSourceRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/dto/SaveKnowledgeSourceRequest.java)
- [`KnowledgeSourceResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/dto/KnowledgeSourceResponse.java)
- [`TestKnowledgeSourceRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/dto/TestKnowledgeSourceRequest.java)
- [`TestKnowledgeSourceResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/dto/TestKnowledgeSourceResponse.java)
- [`PreviewKnowledgeRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/dto/PreviewKnowledgeRequest.java)
- [`PreviewKnowledgeResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/dto/PreviewKnowledgeResponse.java)
- [`KnowledgeSourceField.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/dto/KnowledgeSourceField.java)
- [`KnowledgeSourceFieldsResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/dto/KnowledgeSourceFieldsResponse.java)

`SaveKnowledgeSourceRequest` validates the name pattern, a URL of up to 2,000 characters, up to 20 headers, and `cacheSeconds` of 0–3600.

### `KnowledgeSourceRepository`

Source: [`KnowledgeSourceRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/knowledge/repository/KnowledgeSourceRepository.java)

`findByWorkspace`, `findInWorkspace`, `findByWorkspaceAndNames`, and `findAiAgentNamesReferencing(workspaceId, sourceName)`, a native query matching `{{sources.NAME.`, `{{sources.NAME[` or `{{sources.NAME}}` in an agent's `knowledge_base` JSON, so `rates` doesn't match `rates_v2`.

## Broadcasts

Broadcasts (package `io.odunlamizo.relayflow.broadcast`) send one message to many conversations through the public API. The caller gets a broadcast ID straight away, RelayFlow sends in the background, and the caller reads back each recipient's status.

### `BroadcastService`

Source: [`BroadcastService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/broadcast/BroadcastService.java)

- `createBroadcast(workspaceId, request)`: saves the broadcast and one `BroadcastRecipient` per entry, in request order (`position` starts at 1). A `reference` already used in the workspace returns that broadcast and saves nothing, including when another request with the same `reference` saves it first (the unique constraint's `DataIntegrityViolationException` is caught outside the transaction and the saved broadcast is returned).
  - Each recipient needs exactly one of `conversationId` and `contactId`; a `contactId` uses the contact's most recent conversation.
  - `{{name}}` in the message (letters, digits and `_`, spaces allowed inside the braces) is filled from the recipient's `variables` by `render`. A missing variable, a filled-in message that's blank, or one over 4096 characters (`MAX_MESSAGE_LENGTH`) fails the whole request with `IllegalArgumentException` (`INVALID_REQUEST`).
  - A conversation that can't be found, a contact with no conversation, and a repeat of an earlier recipient's conversation are saved as `SKIPPED` with the reason. The rest are `PENDING`.
  - When nothing is `PENDING`, the broadcast is `COMPLETED` straight away.
- `getBroadcast(workspaceId, broadcastId)`: the broadcast with counts per recipient status. Unknown or another workspace's ID throws `ResourceNotFoundException`.
- `listRecipients(workspaceId, broadcastId, page, size)`: recipients by `position`, up to 100 a page.

### `BroadcastDispatcher`

Source: [`BroadcastDispatcher.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/broadcast/BroadcastDispatcher.java)

`sendDue()` runs every second and sends up to `MESSAGES_PER_SECOND` (10) `PENDING` recipients, oldest broadcast first. Each one goes through `MessagingService.createMessage` as an outbound `SYSTEM` message with `rawPayload.broadcastId`, without reopening a closed conversation, so it appears in the inbox and doesn't clear an escalation or AI draft. Success marks the recipient `SENT` with `messageId` and `sentAt`; any exception, such as a disabled channel, a conversation locked by a workflow, or WhatsApp refusing a message outside the 24-hour window, marks it `FAILED` with the exception message. After a batch, broadcasts with nothing `PENDING` are marked `COMPLETED`. Pending recipients are kept in the database, so sending carries on after a restart.

`spring.task.scheduling.pool.size=4` gives scheduled jobs their own threads, so a slow batch doesn't hold up SSE heartbeats.

### `Broadcast`

Source:

- [`Broadcast.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/broadcast/domain/Broadcast.java)
- [`BroadcastRecipient.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/broadcast/domain/BroadcastRecipient.java)
- [`BroadcastStatus.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/broadcast/domain/BroadcastStatus.java)
- [`BroadcastRecipientStatus.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/broadcast/domain/BroadcastRecipientStatus.java)

JPA entities (migration `V17__broadcasts.sql`).

- `Broadcast` (`broadcasts`): `workspaceId`, `message`, `reference` (unique per workspace when set), `status` (`BroadcastStatus`: `SENDING`, `COMPLETED`), `createdAt`, `completedAt`.
- `BroadcastRecipient` (`broadcast_recipients`, deleted with its broadcast): `broadcastId`, `position`, `conversationId`, `contactId`, `text` (the filled-in message), `status` (`BroadcastRecipientStatus`: `PENDING`, `SENT`, `FAILED`, `SKIPPED`), `error`, `messageId`, `sentAt`.

### Broadcast DTO Records

Source:

- [`CreateBroadcastRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/broadcast/dto/CreateBroadcastRequest.java)
- [`BroadcastRecipientRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/broadcast/dto/BroadcastRecipientRequest.java)
- [`BroadcastResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/broadcast/dto/BroadcastResponse.java)
- [`BroadcastCounts.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/broadcast/dto/BroadcastCounts.java)
- [`BroadcastRecipientResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/broadcast/dto/BroadcastRecipientResponse.java)

`CreateBroadcastRequest` validates a message of up to 4096 characters, a `reference` of up to 200, and 1–1000 recipients. `BroadcastResponse` carries `BroadcastCounts` (`total`, `pending`, `sent`, `failed`, `skipped`).

### Broadcast Repositories

Source:

- [`BroadcastRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/broadcast/repository/BroadcastRepository.java)
- [`BroadcastRecipientRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/broadcast/repository/BroadcastRecipientRepository.java)

- `BroadcastRepository`: `findInWorkspace`, `findByReference`, and `completeFinished(now)`, which marks every `SENDING` broadcast with no `PENDING` recipient `COMPLETED`.
- `BroadcastRecipientRepository`: `findNextPending` (oldest broadcast first, then `position`), `findByBroadcast`, and `countByStatus`.

## Workflow Repositories

Source:

- [`HookRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/hook/repository/HookRepository.java)
- [`WorkflowDefinitionRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/repository/WorkflowDefinitionRepository.java)
- [`WorkflowRunRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/repository/WorkflowRunRepository.java)
- [`WorkflowRunStepRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/workflow/repository/WorkflowRunStepRepository.java)

- `WorkflowDefinitionRepository`
- `WorkflowRunRepository` — includes `endActiveForConversations`, which ends `RUNNING`/`WAITING` runs with a given status and reason: `FAILED` when their contact is deleted, `CANCELLED` when their conversation is closed.
- `WorkflowRunStepRepository`
- `HookRepository` — includes `findWorkflowNamesReferencing` and `findAiAgentNamesReferencing`, native queries over `workflow_definitions.draft_graph` and `ai_agent_configs.extraction_fields` used to block deleting a hook still in use.

These persist workflow definitions and execution logs.

We need them for builder state, runtime lookup, waiting-run resume, and the run logs UI.

## Frontend Route Components

### Root Layout Components

Source:

- [`apps/web/src/app/authentication-panel.tsx`](../apps/web/src/app/authentication-panel.tsx)
- [`apps/web/src/app/layout.tsx`](../apps/web/src/app/layout.tsx)

- `RootLayout`: global HTML/body wrapper, fonts, Material Symbols stylesheet, `QueryProvider`, and `ToastProvider`.
- `metadata`: global title/description.
- `viewport`: responsive viewport settings.
- `inter`, `jetBrainsMono`: Next font variables.
- `AuthenticationPanel` (`src/app/authentication-panel.tsx`): account-menu widget on the right of `AppHeader`, the top bar shared by every protected route layout (inbox, settings, contacts, workflows, profile). Shows a `Log in` / `Get started` link pair when signed out, or an avatar dropdown (profile link, sign out) when signed in. Guards against SSR/client hydration mismatch with a `useSyncExternalStore`-based `mounted` check rather than a `useState`+`useEffect` pattern.

We need these to make every page share providers, typography, and icon font setup, and to give every protected route a consistent account-menu entry point.

### Root Route

Source: [`apps/web/src/app/page.tsx`](../apps/web/src/app/page.tsx)

- `page.tsx` (`Home`): the root route renders no page of its own; the marketing site is the separate [`apps/marketing`](#appsmarketing) app. `Home` is a server component that checks `serverAuthenticationApi.getInstanceStatus()` and `getAuthenticationStatus()` and redirects to `/setup` (instance not yet bootstrapped), `/login` (unauthenticated), or `/inbox` (authenticated).

We need it as a pure traffic-router now that apps/web is a self-hosted-only app with no public marketing surface of its own.

### Health Route

Source: [`apps/web/src/app/api/health/route.ts`](../apps/web/src/app/api/health/route.ts)

- `api/health/route.ts`: `GET /api/health` returns `{"status": "ok"}` (`dynamic = "force-dynamic"`, so it's never cached). Used by the web container's Docker health check.

We need it so the deployment knows when the web app is serving.

### Auth Pages

Source:

- [`apps/web/src/app/(authentication)/layout.tsx`](../apps/web/src/app/(authentication)/layout.tsx)
- [`apps/web/src/app/(authentication)/login/layout.tsx`](../apps/web/src/app/(authentication)/login/layout.tsx)
- [`apps/web/src/app/(authentication)/login/page.tsx`](../apps/web/src/app/(authentication)/login/page.tsx)
- [`apps/web/src/app/(authentication)/signup/layout.tsx`](../apps/web/src/app/(authentication)/signup/layout.tsx)
- [`apps/web/src/app/(authentication)/signup/page.tsx`](../apps/web/src/app/(authentication)/signup/page.tsx)
- [`apps/web/src/app/workflows/(list)/layout.tsx`](../apps/web/src/app/workflows/(list)/layout.tsx)
- [`apps/web/src/app/workflows/[id]/layout.tsx`](../apps/web/src/app/workflows/[id]/layout.tsx)

- `(authentication)/layout.tsx`: auth page shell.
- `login/page.tsx`: login form and Google login entry point. Shows the 2FA code step when the URL has `?challenge=<token>`, and a Google login error when it has `?error=<code>` (`not_invited`, `email_not_verified`, `google_failed`).
- `signup/page.tsx`: signup form; requires a `?token=` invite token in the URL. Loads the invite preview via `useInvitePreview`, pre-fills the invite's email (read-only), and shows an "You need an invite" state with a link back to `/login` when no token is present. There is no self-serve signup — see [`WorkspaceInviteService`](#workspaceinviteservice).
- `login/layout.tsx`, `signup/layout.tsx`: set the page title (`metadata`) and render the page unchanged.
- login/signup `apiBaseUrl`: backend OAuth base URL used by Google buttons.

We need them for invite-gated account creation and login.

### Setup Page

Source:

- [`apps/web/src/app/setup/layout.tsx`](../apps/web/src/app/setup/layout.tsx)
- [`apps/web/src/app/setup/page.tsx`](../apps/web/src/app/setup/page.tsx)

- `setup/layout.tsx`: calls `redirectIfBootstrapped()` (redirects to `/login` if the instance already has an administrator account), then renders the RelayFlow-branded card shell.
- `setup/page.tsx`: first-run instance bootstrap form — administrator name, email, password, and initial workspace name — submitted via `useBootstrap`. On success, routes to `/inbox`. This screen can only ever run once per instance; see [Instance Bootstrap](#authenticationcontroller).

We need it so a freshly deployed self-hosted instance can create its first administrator account without any pre-seeded credentials or an email round-trip.

### Inbox Pages

Source:

- [`apps/web/src/app/inbox/layout.tsx`](../apps/web/src/app/inbox/layout.tsx)
- [`apps/web/src/app/inbox/page.tsx`](../apps/web/src/app/inbox/page.tsx)

- `inbox/layout.tsx`: inbox route shell.
- `inbox/page.tsx`: server component that resolves workspace ID and renders `InboxShell`. With no `workspaceId`, it redirects to the first workspace from `serverMessagingApi.listWorkspaces()`, or, when there are none, renders `CreateWorkspaceForm` for the administrator and `NoWorkspaceMessage` for anyone else.
- `SearchParams`, `Props`: route helper types.

We need these to protect and bootstrap the inbox view.

### Workflow Pages

Source:

- [`apps/web/src/app/workflows/(list)/page.tsx`](../apps/web/src/app/workflows/(list)/page.tsx)
- [`apps/web/src/app/workflows/[id]/page.tsx`](../apps/web/src/app/workflows/[id]/page.tsx)
- [`apps/web/src/app/workflows/[id]/runs/page.tsx`](../apps/web/src/app/workflows/[id]/runs/page.tsx)

- `workflows/(list)/page.tsx`: resolves workspace and renders `WorkflowsShell`.
- `workflows/[id]/page.tsx`: renders `WorkflowEditor` inside `DesktopOnly`, so phones get a message and a link back to the workflow list.
- `workflows/[id]/runs/page.tsx`: renders `RunsShell` for the workflow's run history; redirects to `/workflows` without a `workspaceId`.
- workflow route `layout.tsx` files: call `requireAuthentication()` and render `AppHeader` above the page.
- workflow `metadata`: route title/description.

We need them for workflow list and builder routes.

### Contacts Pages

Source:

- [`apps/web/src/app/contacts/(list)/layout.tsx`](../apps/web/src/app/contacts/(list)/layout.tsx)
- [`apps/web/src/app/contacts/(list)/page.tsx`](../apps/web/src/app/contacts/(list)/page.tsx)

- `contacts/(list)/page.tsx`: resolves workspace and renders `ContactsShell`.
- `contacts/(list)/layout.tsx`: contacts route wrapper.

We need them for the workspace contact-management surface.

### Invite Pages

Source:

- [`apps/web/src/app/invite/InviteAcceptCard.tsx`](../apps/web/src/app/invite/InviteAcceptCard.tsx)
- [`apps/web/src/app/invite/page.tsx`](../apps/web/src/app/invite/page.tsx)

- `invite/page.tsx`: reads `?token=` from the query string, loads the invite preview server-side, and renders `InviteAcceptCard`. An accepted, expired, or revoked invite shows `InviteStatusMessage` instead (also used by the signup page).

We need it so invited users can inspect and accept workspace invitations.

### Reset Password Page

Source:

- [`apps/web/src/app/reset-password/[token]/ResetPasswordForm.tsx`](../apps/web/src/app/reset-password/[token]/ResetPasswordForm.tsx)
- [`apps/web/src/app/reset-password/[token]/page.tsx`](../apps/web/src/app/reset-password/[token]/page.tsx)

- `reset-password/[token]/page.tsx`: server component; renders the RelayFlow-branded card shell (same layout as `/setup`/`/login`) around `ResetPasswordForm`. Unlike `/setup`/`/login`, this route has no auth-state redirect — it must stay reachable whether the visitor is logged out, or logged into a different account than the one being reset.
- `reset-password/[token]/ResetPasswordForm.tsx`: client component. New/confirm password fields with client-side match validation (mirrors the removed self-service change-password form), submits via `useResetPassword`. No preview/validation step before rendering the form — an invalid or expired token only surfaces as an inline error on submit, from the `400`/`404` `PasswordResetService.resetPassword` returns. On success, replaces the form with a confirmation and a link to `/login`.

We need it as the one place a password is ever actually set after signup — reached both from a self-requested link and one a manager generates for a member.

### Profile Pages

Source:

- [`apps/web/src/app/profile/layout.tsx`](../apps/web/src/app/profile/layout.tsx)
- [`apps/web/src/app/profile/page.tsx`](../apps/web/src/app/profile/page.tsx)

- `profile/layout.tsx`: protected profile shell; redirects unauthenticated visitors away.
- `profile/page.tsx`: renders `ProfileShell` behind a suspense boundary.

We need them for current-user account and security settings.

### Settings Pages

Source:

- [`apps/web/src/app/settings/layout.tsx`](../apps/web/src/app/settings/layout.tsx)
- [`apps/web/src/app/settings/page.tsx`](../apps/web/src/app/settings/page.tsx)

- `settings/page.tsx`: resolves workspace and renders `SettingsShell`.
- `settings/layout.tsx`: settings route wrapper.
- settings `metadata`: route metadata.

We need them to separate workspace configuration from inbox conversation work.

## Frontend Common Components

### `Spinner`

Source: [`apps/web/src/components/common/Spinner.tsx`](../apps/web/src/components/common/Spinner.tsx)

Reusable loading indicator.

Important values:

- `Size`: `sm`, `md`, `lg`.
- `sizeClasses`: maps size to Tailwind dimensions.

We need it for consistent loading states.

### `LoadingButton`

Source: [`apps/web/src/components/common/LoadingButton.tsx`](../apps/web/src/components/common/LoadingButton.tsx)

A `<button>` that shows a spinner and disables itself while `isLoading`, passing every other button prop through. Used for save, submit, and confirm actions.

We need it so pending actions look the same everywhere and can't be submitted twice.

### `EmptyState`

Source: [`apps/web/src/components/common/EmptyState.tsx`](../apps/web/src/components/common/EmptyState.tsx)

Reusable empty-state component with icon, title, description, and optional action.

We need it for inbox/workflow/settings states where there is no data yet.

### `ConfirmModal`

Source: [`apps/web/src/components/common/ConfirmModal.tsx`](../apps/web/src/components/common/ConfirmModal.tsx)

Reusable confirmation dialog, including destructive action support and pending state.

We need it before operations like channel disconnect.

### `IconButton`

Source: [`apps/web/src/components/common/IconButton.tsx`](../apps/web/src/components/common/IconButton.tsx)

Icon-only button (`icon`, `label`, `onClick`, optional `destructive` and `disabled`). Grey icon with no background; on hover it darkens, or turns red when `destructive`. `label` is both the tooltip and the accessible name.

We need it so every edit, delete, and similar icon action looks and behaves the same.

### `FormattedText`

Source: [`apps/web/src/components/common/FormattedText.tsx`](../apps/web/src/components/common/FormattedText.tsx)

Renders message text with WhatsApp-style formatting (bold, italic, strikethrough, code, code block) as React elements, using `parseFormattedText` from `lib/message-formatting.ts`. Used by `MessageBubble`, `AiDraftBanner`, and the Send Message node preview.

### `DesktopOnly`

Source: [`apps/web/src/components/common/DesktopOnly.tsx`](../apps/web/src/components/common/DesktopOnly.tsx)

Wraps a screen that needs a computer. Below 768px wide (`matchMedia('(min-width: 768px)')`, Tailwind's `md`) it renders a message (`title`, `message`, optional `back` link) instead of its children, which aren't mounted. The server and first render assume a wide screen, so desktop never flashes the message. Used for the workflow editor and the AI Agent, Integrations, and Hooks settings sections.

We need it so screens that aren't usable on a phone say so instead of rendering broken.

### `PopoverMenu`

Source: [`apps/web/src/components/common/PopoverMenu.tsx`](../apps/web/src/components/common/PopoverMenu.tsx)

Small dropdown menu: `trigger(toggle)` renders the button, `items` are `{ key, content, onSelect, selected? }`. Closes on selection, an outside click, or Escape; a selected item shows a check. `align="end"` opens it right-aligned under the button, for buttons near the right edge.

We need it for compact pick-one menus, such as changing a contact's tag or picking a workflow to run.

### `GoogleIcon`

Source: [`apps/web/src/components/common/GoogleIcon.tsx`](../apps/web/src/components/common/GoogleIcon.tsx)

Small SVG Google brand icon component.

We need it for Google login/signup buttons without importing a large icon library.

### `CopyButton`

Source: [`apps/web/src/components/common/CopyButton.tsx`](../apps/web/src/components/common/CopyButton.tsx)

Small button that copies a given `text` prop to the clipboard via `navigator.clipboard`, showing a checkmark for 2 seconds after copying.

We need it for webhook URLs shown in `ChannelsList`.

### `Select`

Source: [`apps/web/src/components/common/Select.tsx`](../apps/web/src/components/common/Select.tsx)

Reusable styled select control. Long option lists scroll within a fixed height.

Important type:

- `SelectOption`

We need it because workflow configuration panels use many controlled select inputs.

### `InviteStatusMessage`

Source: [`apps/web/src/components/invite/InviteStatusMessage.tsx`](../apps/web/src/components/invite/InviteStatusMessage.tsx)

Card shown instead of the accept or signup form when an invite is `ACCEPTED` (with a link to the inbox), `EXPIRED`, or `REVOKED` (both say to ask a workspace manager for a new invite). Used by `invite/page.tsx` and the signup page.

We need it so both entry points explain a dead invite the same way.

## Frontend Providers

### `QueryProvider`

Source: [`apps/web/src/components/providers/QueryProvider.tsx`](../apps/web/src/components/providers/QueryProvider.tsx)

Wraps the app in a TanStack Query `QueryClientProvider`.

Important behavior:

- default query `staleTime`: 30 seconds.
- default retry count: 1.

We need it for API caching and mutation invalidation across the app.

### `ToastProvider`

Source: [`apps/web/src/components/providers/ToastProvider.tsx`](../apps/web/src/components/providers/ToastProvider.tsx)

Provides app-wide toast notifications.

Important components/functions/constants:

- `ToastKind`: `error` or `success`.
- `Toast`, `ToastInput`, `ToastContextValue`: toast state types.
- `ToastContext`: React context.
- `TOAST_STYLES`, `TOAST_ICONS`: visual maps.
- `TOAST_EVENT`: custom browser event name.
- `ToastProvider`: exposes `showToast` without forcing page rerenders.
- `ToastViewport`: owns toast state and rendering.
- `useToast`: hook for mutation error/success feedback.

We need it so API errors appear consistently without adding a third-party toast library.

## Frontend Workspace Components

### `WorkspaceNav`

Source: [`apps/web/src/components/workspace/WorkspaceNav.tsx`](../apps/web/src/components/workspace/WorkspaceNav.tsx)

Icon sidebar linking to inbox, contacts, workflows, and settings for a workspace. Links are built with `workspaceUrl`, shared with `WorkspaceSwitcher`.

Important helper:

- `DesktopNavItem`: renders a sidebar icon link with tooltip and active state.

We need it as the persistent app navigation.

### `AppHeader`

Source:

- [`apps/web/src/components/workspace/AppHeader.tsx`](../apps/web/src/components/workspace/AppHeader.tsx)
- [`apps/web/src/components/workspace/HeaderWorkspaceSwitcher.tsx`](../apps/web/src/components/workspace/HeaderWorkspaceSwitcher.tsx)

Top bar shared by every protected route layout: the RelayFlow logo, then `HeaderWorkspaceSwitcher`, with `AuthenticationPanel` on the right. `HeaderWorkspaceSwitcher` reads `workspaceId` from the URL and renders `/ <WorkspaceSwitcher>`, or nothing on pages with no workspace (profile).

### `WorkspaceSwitcher`

Source: [`apps/web/src/components/workspace/WorkspaceSwitcher.tsx`](../apps/web/src/components/workspace/WorkspaceSwitcher.tsx)

Dropdown in `AppHeader` for switching workspaces and, for the administrator, creating a new workspace inline. Switching keeps the current section via `workspaceUrl(pathname, workspaceId, hash)`: inbox, contacts, workflows, and settings (with its `#section`) stay put; a specific workflow goes to the workflow list; anything else goes to the inbox. A newly created workspace opens in its inbox.

Important functions:

- `workspaceUrl`
- `close`
- `selectWorkspace`
- `handleCreate`

Important refs/state:

- `containerRef`
- `inputRef`
- `isOpen`
- `showCreate`
- `newName`

We need it because users may belong to multiple workspaces.

### `CreateWorkspaceForm`

Source: [`apps/web/src/components/workspace/CreateWorkspaceForm.tsx`](../apps/web/src/components/workspace/CreateWorkspaceForm.tsx)

Standalone workspace creation form.

We need it for when the administrator has no workspace yet.

### `NoWorkspaceMessage`

Source: [`apps/web/src/components/workspace/NoWorkspaceMessage.tsx`](../apps/web/src/components/workspace/NoWorkspaceMessage.tsx)

Tells a user with no workspace to ask a workspace manager for an invite.

We need it because only the administrator can create workspaces.

## Frontend Inbox Components

### `InboxShell`

Source: [`apps/web/src/components/inbox/InboxShell.tsx`](../apps/web/src/components/inbox/InboxShell.tsx)

Top-level inbox layout.

Important functions:

- `selectConversation`
- `handleBack`

It combines `WorkspaceNav`, `ConversationList`, and `MessageThread`.

We need it to coordinate sidebar selection, mobile layout behavior, and real-time workspace events.

### `ConversationList`

Source: [`apps/web/src/components/inbox/ConversationList.tsx`](../apps/web/src/components/inbox/ConversationList.tsx)

Displays the conversation list, paginated with infinite scroll. Two distinct empty states based on `useChannelAccounts`: if the workspace has no `ACTIVE` channel, the empty state links to `/settings` to connect one; if a channel is already connected but there are simply no conversations yet, it shows a plain "No conversations yet" message instead.

We need it as the inbox conversation selector.

### `ConversationItem`

Source: [`apps/web/src/components/inbox/ConversationItem.tsx`](../apps/web/src/components/inbox/ConversationItem.tsx)

Renders one conversation row.

Important values/functions:

- `STATUS_DOT`: maps status to color.
- `LOCALE`: timestamp locale.
- `formatTimestamp`: human-readable row timestamp.

Shows a red "error" icon next to the contact name when `conversation.escalatedAt` is set, titled with `escalationReason`.

We need it to make the conversation list scannable.

### `MessageThread`

Source: [`apps/web/src/components/inbox/MessageThread.tsx`](../apps/web/src/components/inbox/MessageThread.tsx)

Displays selected conversation messages and composer.

Important values:

- `STATUS_CHIP`: maps conversation state to chip styles.

Shows an "Escalated" pill in the header (same slot as the "Workflow" lock pill) when `conversation.escalatedAt` is set, titled with `escalationReason`. The contact's tags (`conversation.contactTags`) show as small `ContactTagPills` after the channel line, under the contact's name, wrapping below it when there isn't room. The thread reserves space for the mobile tab bar (`pb-14 md:pb-0`) so the composer stays above it.

Important state:

- `composerPrefill`: lifted state that pre-fills the composer when the agent clicks Edit on a draft.
- `isEditingAiDraft`: lifted state set alongside `composerPrefill` when Edit is clicked, passed to `MessageComposer` so its next send routes through `sendDraft` instead of a normal agent message. Reset to `false` on every conversation switch and whenever the draft disappears (sent/discarded), so it can never leak into an unrelated send.

Renders `AiDraftBanner` above the composer when an AI draft exists for the conversation. Shows `RunWorkflowMenu` in the header when the conversation is open and no workflow owns it. While a workflow owns it, the Close button's title says closing stops the workflow.

We need it as the main reading/reply surface.

### `MessageBubble`

Source: [`apps/web/src/components/inbox/MessageBubble.tsx`](../apps/web/src/components/inbox/MessageBubble.tsx)

Source: [`apps/web/src/hooks/use-message-audio-url.ts`](../apps/web/src/hooks/use-message-audio-url.ts)

Renders one message bubble, with its text formatted by `FormattedText`. A message with `audio` gets a `VoicePlayer` when the recording is stored, or a "Recording not kept" line, and a `StatusLine` with an icon for `PENDING` (a spinner), `FAILED`, or `NO_PROVIDER` transcriptions; `NO_PROVIDER` links to Settings → Providers. Its `text` is the transcript, shown under a divider. Voice message bubbles get more padding and space around them.

Important functions:

- `formatMessageTime`
- `useMessageAudioUrl(message)`: the playback URL from `MessagingApiClient.messageAudioUrl`, or null when the recording isn't stored.

We need it for readable inbound/outbound timeline rendering.

### `VoicePlayer`

Source: [`apps/web/src/components/inbox/VoicePlayer.tsx`](../apps/web/src/components/inbox/VoicePlayer.tsx)

Plays a voice message recording with a round play/pause button, a seek bar, and elapsed / total time. The total starts from the message's `durationSeconds` and is replaced by the recording's own length once it loads. The `<audio>` element is hidden and loads nothing until played. A recording that can't be played shows "Couldn't play this recording" in place of the time.

We need it so voice messages look the same in every browser and follow the app's colours.

### `VoicePlayer.test.tsx`

Source: [`apps/web/src/components/inbox/VoicePlayer.test.tsx`](../apps/web/src/components/inbox/VoicePlayer.test.tsx)

Covers playing and pausing a recording with its total time shown, and the message when playback fails.

### `MessageBubble.test.tsx`

Source: [`apps/web/src/components/inbox/MessageBubble.test.tsx`](../apps/web/src/components/inbox/MessageBubble.test.tsx)

Covers a stored, transcribed voice message (player, total time, transcript), one with no recording or transcription provider (with the link to Settings → Providers), and one still being transcribed.

### `MessageComposer`

Source: [`apps/web/src/components/inbox/MessageComposer.tsx`](../apps/web/src/components/inbox/MessageComposer.tsx)

Form for sending outbound agent messages.

Important behavior:

- disables itself and shows a workflow-ownership notice when `lockedByWorkflow` is true.
- accepts `prefillText` and `onPrefillConsumed` props; a `useEffect` syncs the text and focuses the textarea when `prefillText` changes. Used when an agent clicks Edit on an AI draft.
- accepts `isEditingAiDraft` and `onDraftSent` props (set by `MessageThread` when an AI draft's Edit button is clicked). When `isEditingAiDraft` is true, submitting calls `useSendAiDraft(text)` instead of the normal `useSendMessage({ senderType: "AGENT" })` path — so sending a human-edited AI draft is still recorded as a `SYSTEM` message and doesn't auto-assign the conversation or release the AI agent's lock the way a normal agent-composed message would (see `MessagingService.createMessage`). Calls `onDraftSent` on success so `MessageThread` can clear the editing flag.

We need it to let agents reply from the inbox without interrupting active workflow runs, and to make editing an AI draft's wording behave as fine-tuning the AI's output rather than a human taking over the conversation.

## Frontend Contacts Components

### `ContactsShell`

Source: [`apps/web/src/components/contacts/ContactsShell.tsx`](../apps/web/src/components/contacts/ContactsShell.tsx)

Top-level contacts layout with table, selected contact state, detail panel, delete confirmation, and merge modal.

Important helpers:

- `formatDate`
- `contactInitial`
- `ActionMenu`
- `ContactRow`: the Channels column shows each identity's provider badge (e.g. "Telegram") only — not the specific channel account name, since the list narrows to `md:w-80`/`lg:w-96` whenever the detail panel is open and there's no room for a longer label there. The channel account name (`useChannelAccounts`, matched via `identity.channelAccountId`) is still surfaced as a `title` hover tooltip on the badge at no layout cost; the full breakdown lives in `ContactDetailPanel`, which has room for it.

We need it for browsing, selecting, deleting, and merging contacts.

### `ContactDetailPanel`

Source: [`apps/web/src/components/contacts/ContactDetailPanel.tsx`](../apps/web/src/components/contacts/ContactDetailPanel.tsx)

Side panel for one contact.

Important helpers/constants:

- `CHANNEL_META`
- `formatDateFull`
- `contactInitial`
- Each connected-channel list item shows the specific `ChannelAccount`'s name (`useChannelAccounts`, matched via `identity.channelAccountId`) above the `@username`/`ID:` lines, alongside the provider badge — this is what actually differentiates two channel accounts of the same provider (e.g. two separate Telegram bots), which the provider badge alone can't.
- `ContactCustomFieldsSection`: lists reserved fields (`RESERVED_CONTACT_FIELD_KEYS`) and the workspace's defined `contactFieldDefinitions` together as one field list. Always viewable; editable only when the current member has `CONTACT_FIELDS_WRITE` (or is a manager) — a member without it sees the same rows read-only, with "Not set" for an empty value, rather than the section being hidden. Keyed by `contact.id` on the parent so switching contacts remounts fresh local edit state instead of needing a sync effect. Its Save button is right-aligned.

`ContactTagEditor` sits in the identity block, under the contact's name and added date.

We need it to show linked channel identities and jump to the contact's inbox conversations.

### `ContactTagPill`

Source: [`apps/web/src/components/contacts/ContactTagPill.tsx`](../apps/web/src/components/contacts/ContactTagPill.tsx)

`ContactTagPill` renders one tag value as a rounded pill tinted with its colour (`CONTACT_TAG_COLORS`: neutral, blue, green, yellow, orange, red, purple, teal), optionally prefixed with the tag label, in a `default` or `small` size, and as a button when given `onClick`. `tagColor(definition, value)` reads the value's colour from `ContactTagDefinition.colors`, defaulting to neutral. `ContactTagPills` lists a contact's set tags read-only (used in the inbox header); `CONTACT_TAG_SWATCH_CLASS` gives the solid swatch for each colour in settings.

We need it so tags look the same everywhere they appear.

### `ContactTagEditor`

Source: [`apps/web/src/components/contacts/ContactTagEditor.tsx`](../apps/web/src/components/contacts/ContactTagEditor.tsx)

A contact's tags as pills. With `CONTACT_FIELDS_WRITE`, clicking a pill opens a `PopoverMenu` of that tag's values plus "Clear", and "Add tag" lists the values of tags the contact doesn't have; each choice saves immediately through `useUpdateContactTags`. Without it, the pills are read-only.

We need it so tags can be changed in one click from the contact panel.

### `MergeContactModal`

Source: [`apps/web/src/components/contacts/MergeContactModal.tsx`](../apps/web/src/components/contacts/MergeContactModal.tsx)

Modal that lets a user choose a target contact and merge the selected source contact into it.

Important helpers:

- `contactInitial`
- local search/filter state.
- merge error display.

We need it to clean up duplicate contacts while preserving identities and conversations.

## Frontend Profile Components

### `ProfileShell`

Source: [`apps/web/src/components/profile/ProfileShell.tsx`](../apps/web/src/components/profile/ProfileShell.tsx)

Client-side profile management screen.

Important sections:

- personal information (display name, read-only email).
- password, for email/password accounts — no in-place change form; `PasswordSection` sends the current user a reset link (`useRequestPasswordReset` → `POST /profile/request-password-reset`) and shows a toast, matching how the flow completes at `/reset-password/{token}` rather than on this page.
- TOTP two-factor setup, enable, and disable flow.

Important dependency:

- `QRCodeSVG`: renders QR codes from the backend `otpauth://` URI.

We need it so users can manage account details and security without leaving RelayFlow.

### `ConnectTelegramForm`

Source: [`apps/web/src/components/inbox/ConnectTelegramForm.tsx`](../apps/web/src/components/inbox/ConnectTelegramForm.tsx)

Form for adding a Telegram bot token to a workspace.

We need it for channel setup in settings.

### `ConnectWhatsAppForm`

Source: [`apps/web/src/components/inbox/ConnectWhatsAppForm.tsx`](../apps/web/src/components/inbox/ConnectWhatsAppForm.tsx)

Form for adding a WhatsApp Business Cloud API channel to a workspace.

Important fields:

- display name.
- access token.
- phone number ID.
- verify token.

We need it for WhatsApp channel setup in settings.

## Frontend Settings Components

### `SettingsShell`

Source: [`apps/web/src/components/settings/SettingsShell.tsx`](../apps/web/src/components/settings/SettingsShell.tsx)

Settings page layout with `WorkspaceNav`, a responsive settings subnav (horizontal tab strip on mobile/tablet, vertical sidebar on desktop), and general, channel, member, AI agent, knowledge source, integration, hooks, and providers sections. One section shows at a time, chosen by the URL hash (`#general`, `#hooks`, …) so reloads, shared links, and back/forward keep the section; with no or an unavailable hash, the first permitted section shows. Inactive sections stay mounted but hidden, so unsaved edits survive switching, and switching resets the content scroll.

Section visibility is permission-gated: `General` (workspace name, contact fields and tags, contact access) and `Channels` require the manager role or the relevant granular permission; `AI Agent` and `Knowledge sources` require `AI_AGENT_WRITE`; `Integrations` requires `API_KEYS_WRITE`, `WEBHOOKS_WRITE`, or `SECRETS_WRITE`; `Hooks` requires `WORKFLOWS_WRITE`; `Providers` requires the manager role; `Members` is always shown.

The AI Agent, Integrations, and Hooks sections are wrapped in `DesktopOnly`, so phones see a message there while the other sections stay usable.

We need it to create a stable place for general, channel, member, invite, AI agent, API key, and webhook settings.

### `ChannelsList`

Source: [`apps/web/src/components/settings/ChannelsList.tsx`](../apps/web/src/components/settings/ChannelsList.tsx)

Lists connected channel accounts and provides the connect/disconnect/delete/reconnect UI, plus each channel's AI agent assignment. Active channels show their `webhookUrl`, which the API builds from `RELAYFLOW_API_BASE_URL`.

Important constants:

- `PROVIDER_LABEL`: provider display names.
- `PROVIDER_ICON`: provider icon names.

Important helpers:

- `ChannelItem`: renders one channel, its provider-specific webhook URL with a `CopyButton` when active, and separate Disconnect/Delete actions, each with its own `ConfirmModal`. Disconnect (`useDisconnectChannelAccount`) is reversible via Reconnect; Delete (`useDeleteChannelAccount`) is permanent.
- `AiAgentAssignmentRow`: a `Select` dropdown per channel listing every named AI agent config (`useAiAgentConfigurations`) by name — no separate generic "Workspace Default" pseudo-option. Whichever config is currently flagged default has `· Default` appended to its own label; selecting it sets the channel's assignment to `null` (dynamically follows whichever config is default, even if that changes later) rather than that config's literal ID, same pattern as the LLM Provider picker in `AiAgentPanel`. Reads/writes via `useChannelAiAgentAssignment`/`useSetChannelAiAgentAssignment`.
- `ProviderButton`: selects Telegram or WhatsApp connection flow.

We need it because channel setup should live in workspace settings rather than the inbox conversation list.

### `MembersList`

Source: [`apps/web/src/components/settings/MembersList.tsx`](../apps/web/src/components/settings/MembersList.tsx)

Workspace member and invite management UI.

Important capabilities:

- list current members.
- invite a member with selected permissions.
- update member permissions.
- remove members.
- change a member's role between manager and member (administrator only); managers can edit and remove members but not other managers.
- generate a password reset link for a member (manager-only, `password` icon button next to Edit permissions/Remove — gated the same way, `viewerCanManage && !isAdministrator`) via `useGenerateMemberPasswordReset`.
- list and revoke pending invites.

`PERMISSION_GROUPS` is the actual grantable-permission checklist shown for both inviting and editing a member (`ALL_PERMISSION_LABELS` is a separate flat map used only for the collapsed pill display) — every `WorkspacePermission` value must have an entry here or a manager has no UI control to grant it, even if the backend already checks for it.

We need it so managers can control who can operate the workspace.

### `IntegrationsPanel`

Source: [`apps/web/src/components/settings/IntegrationsPanel.tsx`](../apps/web/src/components/settings/IntegrationsPanel.tsx)

Settings panel that groups API keys, workflow secrets, and webhook configuration — each its own subsection, gated independently by `canManageApiKeys`/`canManageSecrets`/`canManageWebhook`.

We need it so external integration setup lives in one settings area.

### `SecretsPanel`

Source: [`apps/web/src/components/settings/SecretsPanel.tsx`](../apps/web/src/components/settings/SecretsPanel.tsx)

Settings subsection for a workspace's named secrets (`useSecrets`). List with a "New secret" create modal and, per row, Edit and Delete.

Important behavior:

- Create asks for both `name` (validated client-side against the same `[A-Za-z][A-Za-z0-9_]*` pattern the backend enforces) and `value`.
- Edit (`EditSecretModal`) only ever asks for a new `value` — the name field isn't rendered at all in this mode (the modal title already names the secret being edited), and the value field is always blank; there is no way to view or prefill the current value, by design.
- The list only ever shows `name` and timestamps — the value is never returned by the API to begin with.

We need it so a workspace can manage the credentials its workflows and knowledge sources call external APIs with, without ever exposing them again after creation.

### `HooksPanel`

Source: [`apps/web/src/components/settings/HooksPanel.tsx`](../apps/web/src/components/settings/HooksPanel.tsx)

Settings section (`#hooks`, shown to managers and members with `WORKFLOWS_WRITE`) for hooks.

Important behavior:

- Custom hooks list with create, edit, and delete; a delete blocked because a workflow or AI agent still uses the hook shows the API's 409 message above the list.
- Built-in hooks are read-only; each has a "Copy into a custom hook" action that opens the editor prefilled with its expression and error message.
- The editor modal (`HookEditorModal`) takes a name, optional description, FEEL expression, and error message, and embeds `HookTester` — a sample-reply box that calls the test endpoint and shows accepted (with the stored value and extra variables), rejected (with the message the contact would see), or error, plus any FEEL warnings. Enter in the sample box runs the test instead of submitting the form.

### `KnowledgeSourcesPanel`

Source: [`apps/web/src/components/settings/KnowledgeSourcesPanel.tsx`](../apps/web/src/components/settings/KnowledgeSourcesPanel.tsx)

Settings section (`#knowledge-sources`, shown to managers and members with `AI_AGENT_WRITE`) for the workspace's knowledge sources (`useKnowledgeSources`). Lists each source's name, URL, and how often it's fetched, with Edit and Delete.

Important behavior:

- The editor (`KnowledgeSourceEditor`) asks for the name, URL, headers, and how long to reuse a response. Headers with a blank name are dropped on save.
- Each header value has a `VariablePicker` listing the workspace's secrets (`useSecrets`) as `{{secrets.NAME}}`. Listing secrets needs `SECRETS_WRITE`, so for other members the list is empty.
- Test (`useTestKnowledgeSource`) fetches what's in the form, saved or not, and shows the status and the formatted response, so the right field path can be picked.
- A refused delete (the source is in use) shows the API's message above the list.

We need it so a workspace can connect live data to its AI agents' knowledge without code.

### `KnowledgeSourcesPanel.test.tsx`

Source: [`apps/web/src/components/settings/KnowledgeSourcesPanel.test.tsx`](../apps/web/src/components/settings/KnowledgeSourcesPanel.test.tsx)

Covers the list, saving a new source without blank headers, inserting a secret into a header value from the picker, and showing a test response.

### `KnowledgeAnswerPreview`

Source: [`apps/web/src/components/settings/KnowledgeAnswerPreview.tsx`](../apps/web/src/components/settings/KnowledgeAnswerPreview.tsx)

Shown under a knowledge answer in `AiAgentPanel` that contains `{{sources.`. "Preview with live values" (`usePreviewKnowledge`) shows the answer as the agent would see it, with any failures listed in red. The result hides once the answer is edited.

### `KnowledgeSourcePicker`

Source: [`apps/web/src/components/settings/KnowledgeSourcePicker.tsx`](../apps/web/src/components/settings/KnowledgeSourcePicker.tsx)

The `{{…}}` button on a knowledge answer in `AiAgentPanel`. It lists the workspace's sources (`useKnowledgeSources`); picking one shows "The whole response" and the source's fields with their current values (`useKnowledgeSourceFields`), or the fetch error. Picking one passes the expression to `onSelect`, such as `sources.rates.usd`, or `sources.rates[0].usd` for a path that starts with an array index.

We need it so a knowledge answer can use a live value without knowing the response's shape or the path syntax.

### `KnowledgeSourcePicker.test.tsx`

Source: [`apps/web/src/components/settings/KnowledgeSourcePicker.test.tsx`](../apps/web/src/components/settings/KnowledgeSourcePicker.test.tsx)

Covers listing a source's fields with their values and the placeholder path a picked field gives, with and without a leading array index.

### `GeneralPanel`

Source:

- [`apps/web/src/components/settings/ContactAccessSection.tsx`](../apps/web/src/components/settings/ContactAccessSection.tsx)
- [`apps/web/src/components/settings/ContactTagsSection.tsx`](../apps/web/src/components/settings/ContactTagsSection.tsx)
- [`apps/web/src/components/settings/GeneralPanel.tsx`](../apps/web/src/components/settings/GeneralPanel.tsx)

Settings home for basic workspace-level configuration.

- Workspace rename: manager-only. Tracks a local `edited` override over the fetched workspace name so the input stays controlled while typing, and disables the save button until the trimmed value differs from the persisted name. Uses `useWorkspace` and `useUpdateWorkspace`.
- Contact fields: defines the workspace's custom contact field schema (key/label/description). Visible to every member (read-only list, including the six reserved fields shown plainly alongside custom ones with no "Reserved" badge or callout — just what each field is, not how/whether it's auto-filled); the add/edit/remove form only renders for a member with `CONTACT_FIELDS_WRITE` or manager role. Blocks saving (and flags inline) if a key collides with a reserved key, via `isReservedContactFieldKey` — a case-insensitive check on both sides, since a reserved key like `displayName` isn't all-lowercase.
- Contact tags (`ContactTagsSection`): each tag shows as a card (label, key, value pills). With `CONTACT_FIELDS_WRITE`, edit opens `ContactTagForm` in place of the card (key, comma-separated values, a colour per value from swatches) with its own Cancel/Save, one tag at a time; "Add tag" opens an empty form; delete asks in a `ConfirmModal` and saves immediately. Each save sends the full list, and drops colours for values no longer listed.
- Contact access (`ContactAccessSection`, manager-only): a two-option toggle picks who can message and saves immediately; turning on the whitelist while it's empty asks for confirmation first. The whitelist only shows in whitelist mode: a single input adds one or more comma-separated numbers, a default-country `Select` (country names from `countryOptions` in `lib/countries.ts`, built with `Intl.DisplayNames`) saves on change, and the list removes a number after a `ConfirmModal`, with a search box once it passes 10 entries.

We need it as the settings home for basic workspace-level configuration that doesn't belong under channels, members, or integrations.

### `ProvidersPanel`

Source: [`apps/web/src/components/settings/ProvidersPanel.tsx`](../apps/web/src/components/settings/ProvidersPanel.tsx)

Manager-only settings panel under `#providers` in `SettingsShell`. Shows a section each for the chat model, transcription, and storage plugins, from `useProviderSettings`. Each section has a row of pills: "Instance default (…)" (null, naming the plugin the instance would use, or "none"), one per installed plugin, marked `(not configured)` when it reports a `configurationProblem`, and a `(not installed)` pill when the saved choice has no plugin. A warning explains what won't work when no plugin of that type is installed, none is chosen, the chosen one isn't configured, or it has no model. The chat model and transcription sections also have a model field for the plugin in effect; its placeholder is the instance's model, or "Required". One Save button sends everything through `useUpdateProviderSettings`, and is disabled until something changes.

We need it so managers can choose the workspace's plugins and models without server access.

### `ProvidersPanel.test.tsx`

Source: [`apps/web/src/components/settings/ProvidersPanel.test.tsx`](../apps/web/src/components/settings/ProvidersPanel.test.tsx)

Covers marking the instance default with its model as the placeholder, warning when nothing is chosen, flagging a plugin whose settings are missing, a chosen plugin that isn't installed, and a provider type with none installed, and saving a chosen provider with its model.

### `CreateApiKeyModal`

Source: [`apps/web/src/components/settings/CreateApiKeyModal.tsx`](../apps/web/src/components/settings/CreateApiKeyModal.tsx)

Modal for naming an API key, optionally setting expiry, and showing the plaintext key once after creation.

We need it to make one-time secret handling explicit in the UI.

### `WebhookConfigPanel`

Source: [`apps/web/src/components/settings/WebhookConfigPanel.tsx`](../apps/web/src/components/settings/WebhookConfigPanel.tsx)

Settings panel for a workspace's webhooks (`useWebhooks` — any number of them), tab-structured the same way as `AiAgentPanel`: a row of `WebhookTab`s (one per webhook, labeled by URL hostname with an enabled/disabled dot, truncated at `max-w-[9rem]` since hostnames can run long) plus a dashed "New webhook" tab. Selecting a tab shows that webhook's form below.

Important behavior:

- `WebhookForm` renders the selected webhook's fields (create form when `webhook` is `null`, edit form otherwise) — URL, enabled toggle, subscribed events, secret rotation, and deletion. It's remounted via a `key` on the tab/create identity, so its local form state is always fresh when switching tabs, not stale from the previously selected webhook.
- Cancel (in the new-webhook form) only renders when `onCancel` is passed — omitted when the workspace has zero webhooks yet, since there's nothing to cancel back to.
- Save button always reads "Save" (not "Create webhook" vs "Save changes"), and is disabled whenever the form's `url`/`enabled`/`events` match the currently-saved webhook (or the defaults, for a not-yet-created one) — same `isUnchanged`-gates-the-submit-button pattern as `AiAgentPanel`. A new webhook defaults `enabled` to `false`, not `true` — creating one shouldn't start delivering events until the administrator explicitly turns it on.
- `revealedSecret` is lifted to the parent panel (not owned by `WebhookForm`) since a form remounts on tab switch/create/delete, which would otherwise wipe it. Renders `WebhookSecretModal` to show a newly-generated or newly-rotated secret — the one place a plaintext secret is ever shown, and only once.

We need it to configure outbound workspace webhooks safely.

### `WebhookSecretModal`

Source: [`apps/web/src/components/settings/WebhookSecretModal.tsx`](../apps/web/src/components/settings/WebhookSecretModal.tsx)

Modal that reveals a webhook secret in plaintext exactly once, with a copy button — used for both webhook creation (`generatedSecret` from the save response) and secret rotation (`secret` from `useRotateWebhookSecret`).

We need it so managers can retrieve a webhook secret exactly once, at the moment it's generated or rotated — RelayFlow never stores or displays it again afterward.

## Frontend Workflow Builder Components

### `WorkflowEditor`

Source: [`apps/web/src/components/workflows/WorkflowEditor.tsx`](../apps/web/src/components/workflows/WorkflowEditor.tsx)

React Flow provider wrapper for the workflow editor.

We need it because React Flow hooks require `ReactFlowProvider`.

### `EditorCanvas`

Main workflow builder implementation.

Important state:

- `nodes`, `edges`: React Flow graph state.
- `name`: workflow name.
- `isDirty`: unsaved graph/name changes.
- `publishError`: backend validation error.
- `nodeIdRef`: local dropped-node ID counter, `${type}-${++nodeIdRef.current}`. Synced to the highest numeric ID suffix already present in the graph both when a workflow loads from the backend and when one is imported (`maxNodeIdSuffix`) — without the load-time sync, opening an existing workflow left this counter at `0`, so the first node dropped of a given type could collide with a real node's existing ID (e.g. dropping a second `condition` node into a saved graph that already has `condition-1` would generate `id: "condition-1"` again) — two array entries sharing one ID get merged/deduped, which looked like the newly-dropped node vanishing and an existing node's data getting silently overwritten.

Important functions:

- `maxNodeIdSuffix(nodes)`: module-level helper — highest `-<N>` suffix across the given nodes' IDs, used by both the load effect and the import handler.
- `onConnect`: adds graph edges.
- `onDragOver`: enables node drops.
- `onDrop`: creates a new node from palette item.
- `handleSave`: saves draft graph.
- `handlePublishToggle`: publishes/unpublishes and surfaces validation errors.
- `closeConfigPanel`: deselects selected node.

Important constants:

- `edgeTypes`: maps React Flow default edge to `DeletableEdge`.
- `nodeTypes`: maps workflow node type strings to React components.
- `palette`: draggable node palette.

We need it as the central no-code workflow editing surface.

### `NodeConfigPanel`

Source: [`apps/web/src/components/workflows/NodeConfigPanel.tsx`](../apps/web/src/components/workflows/NodeConfigPanel.tsx)

Side panel for editing selected node data.

Important helpers:

- `extractWorkflowVariables`: finds user-defined variables from Set Variable, HTTP response mappings, and Ask Question nodes.
- `Field`: reusable label/action wrapper.
- `ConditionValueField`, `HeaderRow`: smaller controlled field components with their own refs.
- `writableContactFieldOptions`: `SelectOption[]` combining `RESERVED_CONTACT_FIELD_KEYS` and the workspace's `contactFieldDefinitions` — the dropdown source for `SetContactFieldForm`'s field picker. `contactFieldVariables` (the `contact.data.<key>` entries offered by the `{{…}}` variable picker for *reading*) covers the same reserved-plus-workspace-defined set, so a field that's writable is also readable via the picker.
- `extractionFieldVariables`: `agent.data.<key>` picker entries built from the workspace's default AI Agent config's `extractionFields` (`useAiAgentConfigurations().find(c => c.isDefault)`, not any config a channel is specifically assigned to), excluding any key that's also a reserved contact field or workspace `ContactFieldDefinition` — that data is already reachable via `contact.data.<key>`, so offering both would just be a confusing duplicate for the common case where every extraction field is a contact field (e.g. `firstName`, `phone`). An extraction field defined only on a non-default config doesn't appear here.
- `ReplyValidationFields` (open-ended Ask Question only): picks a built-in or custom hook, an optional error-message override, and max attempts. Turning validation on moves the node's unlabelled outgoing edge to `valid`; turning it off moves `valid` back and drops any `invalid` edge.
- `secretVariables`/`httpRequestVariables`: `secrets.<name>` entries (`useSecrets`) are merged into `variables` only for the value passed to `HttpRequestForm` — every other node form still gets the plain `variables` array. `{{secrets.NAME}}` is only ever resolved by `HttpRequestNodeExecutor` on the backend, so offering it in another node's picker would silently go unresolved.

Important constants:

- `inputCls`
- `TRIGGER_EVENTS`
- `CONDITION_OPERATORS`
- `NO_VALUE_OPERATORS`
- `HTTP_METHODS`
- `BODY_METHODS`
- `CONTENT_TYPES`
- `BODY_PLACEHOLDERS`
- `RESPONSE_TYPE_OPTIONS`
- `TYPE_LABEL`
- `WHATSAPP_BUTTON_TITLE_LIMIT` (20) — `WaitForReplyForm` shows an inline warning under an option's text input once it exceeds this length, since WhatsApp truncates interactive button titles beyond it (only checked for three or fewer options, since that's the button-eligible range — see the `WhatsApp uses native buttons for up to three options` behavior in `TelegramAdapter`/`WhatsAppAdapter`).

Important form parts:

- `TriggerForm`
- `FormattedMessageField`: a message box with a variable picker, a formatting toolbar (`FormattingToolbar`: bold, italic, strikethrough, code, code block, bulleted list), and a live preview. Used for Send Message's message, Ask Question's question, and End Conversation's closing message.
- `SendMessageForm`
- `ConditionForm`
- `KeyValueEditor`
- `ResponseMappingEditor`
- `HttpRequestForm`
- `SetVariableForm`
- `SetContactFieldForm`
- `EndConversationForm`
- `WaitForReplyForm`

`ConditionForm` notes:

- The **last** branch in a condition node's branch list is the implicit "else"/default (see `ConditionNodeExecutor` — the backend always takes it once every earlier branch has failed, ignoring any conditions on it). The form reflects that: the last branch shows a "Default branch — taken when no other branch matches" note instead of the conditions list, "Add condition" button, and delete button — editing conditions or deleting it would have no effect (delete) or be silently ignored by the executor (conditions), so the UI doesn't offer either.
- `addBranch()` appends the new branch to the end of the array with an empty `label`, rather than baking in a literal `"Branch N"` string — the label input's placeholder is `Branch ${idx + 1}` instead, so an unedited branch's displayed number tracks its current position (matching `ConditionNode`'s canvas-rendering fallback, `branch.label || \`Branch ${i + 1}\``) even as branches are added or removed around it. Only an actually-typed label is frozen regardless of position; a label baked in before this fix (a literal `"Branch N"` string already saved) is indistinguishable from a real custom label and stays frozen until manually edited.

We need it to turn graph nodes into user-editable automation configuration.

### `VariablePicker`

Source: [`apps/web/src/components/workflows/VariablePicker.tsx`](../apps/web/src/components/workflows/VariablePicker.tsx)

Dropdown for inserting variables into text fields.

Important values/components:

- `WorkflowVariable`: `{ name, label, group }` — `group` is `"contact" | "ai" | "conversation" | "workflow" | "secrets"`.
- `VARIABLE_FILTERS`: the `upper`, `lower`, and `title` filters, mirroring `VariableInterpolator` on the backend.
- `findUnknownFilters(text)`: the filter names in `{{name|filter}}` placeholders that aren't in `VARIABLE_FILTERS`.
- `FilterWarning`: shows those unknown filters under a text field, since the backend leaves them unapplied.
- `BUILT_IN_VARIABLES`: `contact.id`, `contact.name`, `contact.username`, `contact.message` (group `"contact"`); `conversation.channel` (group `"conversation"`); `agent.reply`, `agent.confidence` (group `"ai"`). `conversation.id` and `workspace.id` are populated at runtime (`WorkflowEngineService`) but deliberately excluded from this list — internal IDs not meant for the common case. `contact.id` is included despite being an internal ID too, since it has a real, common use: referencing the contact by RelayFlow's own ID in an HTTP Request header/body to an external system.
- `VariablePicker`: renders one section per non-empty group, in a fixed order — Contact, AI agent, Conversation, From workflow (the caller-supplied `"workflow"`-group entries, e.g. `extractWorkflowVariables`'s Set Variable/HTTP response/Ask Question outputs), then Secrets — instead of one flat "Built-in" bucket.
- `VariableGroup`: renders one section's heading + variable rows (each with `{{…}}`/`AA`/`aa`/`Aa` insert buttons for the raw value or an `upper`/`lower`/`title` filter). The `allowFilters` prop turns off the `AA`/`aa`/`Aa` buttons for a section — used for Secrets, since a case transform on a credential value doesn't make sense.

We need it so users can discover and insert valid `{{variable}}` placeholders without memorizing names, grouped so contact data, AI-agent data, and workflow-local variables aren't all mixed into one undifferentiated list.

### `RunsShell`

Source: [`apps/web/src/components/workflows/runs/RunsShell.tsx`](../apps/web/src/components/workflows/runs/RunsShell.tsx)

Run logs page for one workflow (`/workflows/{id}/runs`): a header linking back to the editor, `RunsList` on the left, and `RunDetail` for the selected run.

### `RunsList`

Source: [`apps/web/src/components/workflows/runs/RunsList.tsx`](../apps/web/src/components/workflows/runs/RunsList.tsx)

Paginated run history (`useWorkflowRuns`), newest first, with a status badge per run. Selecting a run shows it in `RunDetail`.

### `RunDetail`

Source: [`apps/web/src/components/workflows/runs/RunDetail.tsx`](../apps/web/src/components/workflows/runs/RunDetail.tsx)

One run's status, timing, and error, plus each step's input and output snapshots (`useWorkflowRun`). Each step's variables are shown as changes from the previous step.

We need these so operators can see exactly what a workflow did and why.

### `WorkflowsShell`

Source: [`apps/web/src/components/workflows/WorkflowsShell.tsx`](../apps/web/src/components/workflows/WorkflowsShell.tsx)

Workflow list layout using `WorkspaceNav`, workspace switcher/create controls, and `WorkflowsList`.

We need it as the workflow home screen.

### `WorkflowsList`

Source: [`apps/web/src/components/workflows/WorkflowsList.tsx`](../apps/web/src/components/workflows/WorkflowsList.tsx)

Lists workflow definitions and links to the editor.

We need it so users can choose which workflow to edit.

### `DeletableEdge`

Source: [`apps/web/src/components/workflows/edges/DeletableEdge.tsx`](../apps/web/src/components/workflows/edges/DeletableEdge.tsx)

Custom React Flow edge component with a delete affordance.

We need it so users can remove graph connections without complex keyboard interactions.

## Frontend Workflow Node Components

### `WorkflowNode`

Source: [`apps/web/src/components/workflows/nodes/WorkflowNode.tsx`](../apps/web/src/components/workflows/nodes/WorkflowNode.tsx)

Base visual node wrapper shared by all workflow nodes.

Important props include icon, label, selected state, source/target handle flags, footer, and children.

We need it for consistent node appearance and connection handles.

### `TriggerNode`

Source: [`apps/web/src/components/workflows/nodes/TriggerNode.tsx`](../apps/web/src/components/workflows/nodes/TriggerNode.tsx)

Visual node for workflow trigger configuration.

Important type/constant:

- `TriggerNodeData`
- `EVENT_LABELS`

We need it as the graph start point.

### `SendMessageNode`

Source: [`apps/web/src/components/workflows/nodes/SendMessageNode.tsx`](../apps/web/src/components/workflows/nodes/SendMessageNode.tsx)

Visual node for outbound message actions.

Important type:

- `SendMessageNodeData`

We need it to represent automated replies in the graph.

### `ConditionNode`

Source: [`apps/web/src/components/workflows/nodes/ConditionNode.tsx`](../apps/web/src/components/workflows/nodes/ConditionNode.tsx)

Visual branching node.

Important types/constants:

- `ConditionOperator`
- `ConditionBranch`
- `ConditionNodeData`
- `DEFAULT_CONDITION_BRANCHES`

We need it to support multi-branch logic.

### `HttpRequestNode`

Source: [`apps/web/src/components/workflows/nodes/HttpRequestNode.tsx`](../apps/web/src/components/workflows/nodes/HttpRequestNode.tsx)

Visual HTTP integration node.

Important types:

- `HttpHeader`
- `ResponseMapping`
- `HttpRequestNodeData`

We need it to show external API calls and configured mappings on the canvas.

### `SetVariableNode`

Source: [`apps/web/src/components/workflows/nodes/SetVariableNode.tsx`](../apps/web/src/components/workflows/nodes/SetVariableNode.tsx)

Visual variable assignment node.

Important type:

- `SetVariableNodeData`

We need it to represent variable creation/override steps.

### `SetContactFieldNode`

Source: [`apps/web/src/components/workflows/nodes/SetContactFieldNode.tsx`](../apps/web/src/components/workflows/nodes/SetContactFieldNode.tsx)

Visual contact-field-write node.

Important type:

- `SetContactFieldNodeData`

We need it to represent a workflow deliberately writing a contact field, distinct from Set Variable (run-scoped, not persisted).

### `SetContactTagNode`

Source: [`apps/web/src/components/workflows/nodes/SetContactTagNode.tsx`](../apps/web/src/components/workflows/nodes/SetContactTagNode.tsx)

Visual node for setting or clearing a contact tag (`tagKey`, `value`; a blank value clears the tag).

Important type:

- `SetContactTagNodeData`

We need it so workflows can label contacts with controlled values.

### `OutputLabel`

Source: [`apps/web/src/components/workflows/nodes/OutputLabel.tsx`](../apps/web/src/components/workflows/nodes/OutputLabel.tsx)

Label drawn under a node's output handle (`left` position, colour class, optional `title`). Every branching node (Condition, HTTP Request, Ask Question) uses it, so labels share one size, line height, and baseline.

### `WaitForReplyNode`

Source: [`apps/web/src/components/workflows/nodes/WaitForReplyNode.tsx`](../apps/web/src/components/workflows/nodes/WaitForReplyNode.tsx)

Visual Ask Question node. Open-ended mode has a reply output (no handle id); with a `validationHook` it has `valid` / `invalid` instead; defined mode has one handle per option plus `default` ("Other"). Every mode also has a `noReply` handle, labelled "No reply", followed when the question times out.

Important types:

- `WaitForReplyOption`
- `WaitForReplyNodeData`
- `DEFAULT_TIMEOUT_MINUTES`: 24 hours, the reply timeout when none is set.

We need it for workflows that pause and continue based on a customer's reply.

### `JumpToNode`

Source: [`apps/web/src/components/workflows/nodes/JumpToNode.tsx`](../apps/web/src/components/workflows/nodes/JumpToNode.tsx)

Visual node for redirecting execution to another node.

Important type:

- `JumpToNodeData`

Important data fields:

- `targetNodeId`
- `targetNodeLabel`
- `maxJumps`

We need it to let workflow builders create bounded loops or return to an earlier step deliberately.

### `EndConversationNode`

Source: [`apps/web/src/components/workflows/nodes/EndConversationNode.tsx`](../apps/web/src/components/workflows/nodes/EndConversationNode.tsx)

Visual conversation-close node.

Important type:

- `EndConversationNodeData`

We need it to represent automation termination that closes a conversation.

### `nodes/index.ts`

Source: [`apps/web/src/components/workflows/nodes/index.ts`](../apps/web/src/components/workflows/nodes/index.ts)

Barrel export for workflow node components and shared node types.

We need it to simplify imports in `WorkflowEditor`.

## Frontend Hooks

### Auth Hooks

Source:

- [`apps/web/src/hooks/use-authentication.ts`](../apps/web/src/hooks/use-authentication.ts)
- [`apps/web/src/hooks/use-bootstrap.ts`](../apps/web/src/hooks/use-bootstrap.ts)
- [`apps/web/src/hooks/use-login-2fa.ts`](../apps/web/src/hooks/use-login-2fa.ts)
- [`apps/web/src/hooks/use-login.ts`](../apps/web/src/hooks/use-login.ts)
- [`apps/web/src/hooks/use-logout.ts`](../apps/web/src/hooks/use-logout.ts)
- [`apps/web/src/hooks/use-reset-password.ts`](../apps/web/src/hooks/use-reset-password.ts)
- [`apps/web/src/hooks/use-signup.ts`](../apps/web/src/hooks/use-signup.ts)

- `useAuthentication`: fetches current session user.
- `useLogin`: login mutation with error toast support and 2FA challenge handling.
- `useLogin2FA`: completes the OTP challenge after password login.
- `useSignup`: invite-gated signup mutation with error toast support.
- `useBootstrap`: first-run instance bootstrap mutation with error toast support.
- `useResetPassword`: consumes a `/reset-password/{token}` link and sets a new password — no toast, since `ResetPasswordForm` renders its own inline success/error state instead.
- `useLogout`: logout mutation and cache cleanup.

We need them to keep auth forms/components declarative.

### Profile Hooks

Source:

- [`apps/web/src/hooks/use-disable-2fa.ts`](../apps/web/src/hooks/use-disable-2fa.ts)
- [`apps/web/src/hooks/use-enable-2fa.ts`](../apps/web/src/hooks/use-enable-2fa.ts)
- [`apps/web/src/hooks/use-profile.ts`](../apps/web/src/hooks/use-profile.ts)
- [`apps/web/src/hooks/use-request-password-reset.ts`](../apps/web/src/hooks/use-request-password-reset.ts)
- [`apps/web/src/hooks/use-setup-2fa.ts`](../apps/web/src/hooks/use-setup-2fa.ts)
- [`apps/web/src/hooks/use-update-profile.ts`](../apps/web/src/hooks/use-update-profile.ts)

- `useProfile`: fetches current profile state.
- `useUpdateProfile`: updates display name.
- `useRequestPasswordReset`: emails the current user a password reset link; success/error surfaced via toast.
- `useSetup2FA`: starts TOTP setup and returns an `otpauth://` URI.
- `useEnable2FA`: verifies OTP and enables TOTP.
- `useDisable2FA`: verifies OTP and disables TOTP.

We need them to keep profile/security mutations outside the profile component.

### Workspace Hooks

Source:

- [`apps/web/src/hooks/use-accept-invite.ts`](../apps/web/src/hooks/use-accept-invite.ts)
- [`apps/web/src/hooks/use-add-to-whitelist.ts`](../apps/web/src/hooks/use-add-to-whitelist.ts)
- [`apps/web/src/hooks/use-create-invite.ts`](../apps/web/src/hooks/use-create-invite.ts)
- [`apps/web/src/hooks/use-create-workspace.ts`](../apps/web/src/hooks/use-create-workspace.ts)
- [`apps/web/src/hooks/use-current-member.ts`](../apps/web/src/hooks/use-current-member.ts)
- [`apps/web/src/hooks/use-generate-member-password-reset.ts`](../apps/web/src/hooks/use-generate-member-password-reset.ts)
- [`apps/web/src/hooks/use-invite-member.ts`](../apps/web/src/hooks/use-invite-member.ts)
- [`apps/web/src/hooks/use-invite-preview.ts`](../apps/web/src/hooks/use-invite-preview.ts)
- [`apps/web/src/hooks/use-remove-from-whitelist.ts`](../apps/web/src/hooks/use-remove-from-whitelist.ts)
- [`apps/web/src/hooks/use-remove-member.ts`](../apps/web/src/hooks/use-remove-member.ts)
- [`apps/web/src/hooks/use-revoke-invite.ts`](../apps/web/src/hooks/use-revoke-invite.ts)
- [`apps/web/src/hooks/use-update-contact-access.ts`](../apps/web/src/hooks/use-update-contact-access.ts)
- [`apps/web/src/hooks/use-update-contact-field-definitions.ts`](../apps/web/src/hooks/use-update-contact-field-definitions.ts)
- [`apps/web/src/hooks/use-update-contact-tag-definitions.ts`](../apps/web/src/hooks/use-update-contact-tag-definitions.ts)
- [`apps/web/src/hooks/use-update-member.ts`](../apps/web/src/hooks/use-update-member.ts)
- [`apps/web/src/hooks/use-update-workspace.ts`](../apps/web/src/hooks/use-update-workspace.ts)
- [`apps/web/src/hooks/use-whitelist.ts`](../apps/web/src/hooks/use-whitelist.ts)
- [`apps/web/src/hooks/use-workspace-invites.ts`](../apps/web/src/hooks/use-workspace-invites.ts)
- [`apps/web/src/hooks/use-workspace-members.ts`](../apps/web/src/hooks/use-workspace-members.ts)
- [`apps/web/src/hooks/use-workspaces.ts`](../apps/web/src/hooks/use-workspaces.ts)

- `useWorkspaces`: fetches workspaces.
- `useWorkspace`: selects one workspace from the cached list.
- `useCreateWorkspace`: creates a workspace and invalidates workspace queries.
- `useUpdateWorkspace`: renames a workspace and invalidates workspace queries.
- `useUpdateContactFieldDefinitions` / `useUpdateContactTagDefinitions`: save the workspace's contact field and tag definitions.
- `useUpdateContactAccess`: saves who can message and the default country, and invalidates workspace queries.
- `useWhitelist`: fetches the workspace's whitelisted phone numbers.
- `useAddToWhitelist` / `useRemoveFromWhitelist`: add numbers to or remove one from the whitelist.
- `useCurrentMember`: fetches current workspace membership/permissions.
- `useWorkspaceMembers`: fetches workspace members.
- `useUpdateMember`: updates member role/permissions.
- `useRemoveMember`: removes a member.
- `useGenerateMemberPasswordReset`: manager action — emails a member a password reset link; success/error surfaced via toast.
- `useWorkspaceInvites`: fetches pending invites.
- `useCreateInvite` / `useInviteMember`: creates invites.
- `useRevokeInvite`: revokes invites.
- `useInvitePreview`: loads public invite preview data.
- `useAcceptInvite`: accepts an invite.

We need them for workspace-first navigation.

### Channel Hooks

Source:

- [`apps/web/src/hooks/use-channel-accounts.ts`](../apps/web/src/hooks/use-channel-accounts.ts)
- [`apps/web/src/hooks/use-channel-ai-agent-assignment.ts`](../apps/web/src/hooks/use-channel-ai-agent-assignment.ts)
- [`apps/web/src/hooks/use-connect-telegram.ts`](../apps/web/src/hooks/use-connect-telegram.ts)
- [`apps/web/src/hooks/use-connect-whatsapp.ts`](../apps/web/src/hooks/use-connect-whatsapp.ts)
- [`apps/web/src/hooks/use-delete-channel-account.ts`](../apps/web/src/hooks/use-delete-channel-account.ts)
- [`apps/web/src/hooks/use-disconnect-channel-account.ts`](../apps/web/src/hooks/use-disconnect-channel-account.ts)
- [`apps/web/src/hooks/use-reconnect-channel-account.ts`](../apps/web/src/hooks/use-reconnect-channel-account.ts)
- [`apps/web/src/hooks/use-set-channel-ai-agent-assignment.ts`](../apps/web/src/hooks/use-set-channel-ai-agent-assignment.ts)

- `useChannelAccounts`: fetches connected channels.
- `useConnectTelegram`: connects a Telegram bot token.
- `useConnectWhatsApp`: connects WhatsApp Business Cloud API credentials.
- `useDisconnectChannelAccount`: reversible — sets a channel to `DISABLED`.
- `useDeleteChannelAccount`: permanently deletes a channel.
- `useReconnectChannelAccount`: re-enables a disabled channel.
- `useChannelAiAgentAssignment` / `useSetChannelAiAgentAssignment`: read/write which named AI agent config a channel is assigned to (`null` means it follows the workspace default).

We need them for settings/channel management.

### Contact Hooks

Source:

- [`apps/web/src/hooks/use-contact.ts`](../apps/web/src/hooks/use-contact.ts)
- [`apps/web/src/hooks/use-contacts.ts`](../apps/web/src/hooks/use-contacts.ts)
- [`apps/web/src/hooks/use-delete-contact.ts`](../apps/web/src/hooks/use-delete-contact.ts)
- [`apps/web/src/hooks/use-merge-contact.ts`](../apps/web/src/hooks/use-merge-contact.ts)
- [`apps/web/src/hooks/use-update-contact-custom-fields.ts`](../apps/web/src/hooks/use-update-contact-custom-fields.ts)
- [`apps/web/src/hooks/use-update-contact-tags.ts`](../apps/web/src/hooks/use-update-contact-tags.ts)

- `useContacts`: infinite query for contact pages.
- `useContact`: fetches one contact detail.
- `useDeleteContact`: deletes a contact and invalidates contact caches.
- `useMergeContact`: merges contacts and invalidates affected caches.
- `useUpdateContactCustomFields`: saves a contact's field values.
- `useUpdateContactTags`: sets or clears a contact's tags.

We need them for contact-management screens.

### Inbox Hooks

Source:

- [`apps/web/src/hooks/use-conversations.ts`](../apps/web/src/hooks/use-conversations.ts)
- [`apps/web/src/hooks/use-messages.ts`](../apps/web/src/hooks/use-messages.ts)
- [`apps/web/src/hooks/use-send-message.ts`](../apps/web/src/hooks/use-send-message.ts)
- [`apps/web/src/hooks/use-update-conversation-assignee.ts`](../apps/web/src/hooks/use-update-conversation-assignee.ts)
- [`apps/web/src/hooks/use-update-conversation.ts`](../apps/web/src/hooks/use-update-conversation.ts)
- [`apps/web/src/hooks/use-workspace-events.ts`](../apps/web/src/hooks/use-workspace-events.ts)

- `useConversations`: infinite query for conversations.
- `useUpdateConversationAssignee`: assigns or unassigns a conversation.
- `useMessages`: infinite query for messages.
- `useSendMessage`: creates outbound messages and invalidates conversation/message caches.
- `useUpdateConversation`: changes conversation status.
- `useWorkspaceEvents`: opens SSE, refreshes messages and conversations whenever the stream (re)connects so events missed during a reconnect aren't lost, and invalidates React Query caches on `message.created`, `ai.draft.created`, `ai.escalated` and `conversation.updated` events (the last two just invalidate the conversation list so `ConversationItem`/`MessageThread` pick up escalation, status and assignee changes).

Important constants:

- `PAGE_SIZE`: conversation page size.
- `LIMIT`: message page size.
- `API_BASE_URL`: SSE base URL.

We need them for real-time inbox state.

### AI Agent Hooks

Source:

- [`apps/web/src/hooks/use-ai-agent-configurations.ts`](../apps/web/src/hooks/use-ai-agent-configurations.ts)
- [`apps/web/src/hooks/use-conversation-ai-draft.ts`](../apps/web/src/hooks/use-conversation-ai-draft.ts)
- [`apps/web/src/hooks/use-create-ai-agent-configuration.ts`](../apps/web/src/hooks/use-create-ai-agent-configuration.ts)
- [`apps/web/src/hooks/use-delete-ai-agent-configuration.ts`](../apps/web/src/hooks/use-delete-ai-agent-configuration.ts)
- [`apps/web/src/hooks/use-discard-ai-draft.ts`](../apps/web/src/hooks/use-discard-ai-draft.ts)
- [`apps/web/src/hooks/use-send-ai-draft.ts`](../apps/web/src/hooks/use-send-ai-draft.ts)
- [`apps/web/src/hooks/use-set-default-ai-agent-configuration.ts`](../apps/web/src/hooks/use-set-default-ai-agent-configuration.ts)
- [`apps/web/src/hooks/use-trigger-workflow-from-draft.ts`](../apps/web/src/hooks/use-trigger-workflow-from-draft.ts)
- [`apps/web/src/hooks/use-conversation-agent-workflows.ts`](../apps/web/src/hooks/use-conversation-agent-workflows.ts)
- [`apps/web/src/hooks/use-run-conversation-agent-workflow.ts`](../apps/web/src/hooks/use-run-conversation-agent-workflow.ts)
- [`apps/web/src/hooks/use-update-ai-agent-configuration.ts`](../apps/web/src/hooks/use-update-ai-agent-configuration.ts)

- `useAiAgentConfigurations(workspaceId)`: fetches every named AI agent config in the workspace; query key `["ai-agent-configurations", workspaceId]`.
- `useCreateAiAgentConfiguration(workspaceId)`: creates a new named config.
- `useUpdateAiAgentConfiguration(workspaceId, configurationId)`: PUTs a config and updates the cache via `setQueryData` on success.
- `useDeleteAiAgentConfiguration(workspaceId)`: deletes a config.
- `useSetDefaultAiAgentConfiguration(workspaceId)`: flags a config as the workspace's default.
- `useConversationAiDraft(workspaceId, conversationId)`: fetches the active AI draft; `retry: false`; enabled only when both IDs are truthy.
- `useSendAiDraft(workspaceId, conversationId)`: mutation function takes an optional `text` — POSTs to `/ai-draft/send` with `{ text }` when provided (sends a human-edited version of the draft), or no body otherwise (sends the draft's own `proposedReply`); invalidates draft, messages, and conversations on success.
- `useDiscardAiDraft(workspaceId, conversationId)`: DELETEs the draft; invalidates the draft query.
- `useTriggerWorkflowFromDraft(workspaceId, conversationId)`: mutation that POSTs to `/ai-draft/trigger-workflow/{workflowId}`; invalidates the draft and conversations queries on success. Used by `AiDraftBanner` in workflow suggestion mode.
- `useConversationAgentWorkflows(workspaceId, conversationId)`: the conversation's AI agent's published workflows; query key `["agent-workflows", workspaceId, conversationId]`.
- `useRunConversationAgentWorkflow(workspaceId, conversationId)`: mutation that POSTs to `/agent-workflows/{workflowId}/run`; invalidates the draft and conversations queries on success. Used by `RunWorkflowMenu`.

We need them to keep AI agent API access outside UI components and consistent with the hook-as-service-layer pattern.

### Provider Settings Hooks

Source:

- [`apps/web/src/hooks/use-provider-settings.ts`](../apps/web/src/hooks/use-provider-settings.ts)
- [`apps/web/src/hooks/use-update-provider-settings.ts`](../apps/web/src/hooks/use-update-provider-settings.ts)

- `useProviderSettings(workspaceId)`: fetches `GET /workspaces/{workspaceId}/provider-settings`; query key `["provider-settings", workspaceId]`. Used by `ProvidersPanel`, and by `AiAgentPanel` for its LLM Provider picker.
- `useUpdateProviderSettings(workspaceId)`: PUTs the settings and puts the response in the cache.

We need them to keep provider settings API access outside UI components.

### Workflow Hooks

Source:

- [`apps/web/src/hooks/use-create-workflow.ts`](../apps/web/src/hooks/use-create-workflow.ts)
- [`apps/web/src/hooks/use-delete-workflow.ts`](../apps/web/src/hooks/use-delete-workflow.ts)
- [`apps/web/src/hooks/use-rename-workflow.ts`](../apps/web/src/hooks/use-rename-workflow.ts)
- [`apps/web/src/hooks/use-save-workflow.ts`](../apps/web/src/hooks/use-save-workflow.ts)
- [`apps/web/src/hooks/use-workflow-run.ts`](../apps/web/src/hooks/use-workflow-run.ts)
- [`apps/web/src/hooks/use-workflow-runs.ts`](../apps/web/src/hooks/use-workflow-runs.ts)
- [`apps/web/src/hooks/use-workflow.ts`](../apps/web/src/hooks/use-workflow.ts)
- [`apps/web/src/hooks/use-workflows.ts`](../apps/web/src/hooks/use-workflows.ts)

- `useWorkflows`: fetches workflow definitions.
- `useWorkflow`: fetches one workflow.
- `useCreateWorkflow`: creates a workflow and updates workflow caches.
- `useSaveWorkflow`: patches workflow name, graph, and enabled state.
- `useRenameWorkflow` / `useDeleteWorkflow`: rename or delete a workflow from the list.
- `useWorkflowRuns`: paginated run history for a workflow.
- `useWorkflowRun`: one run with its steps.

We need them to keep workflow builder API access outside UI components.

### Knowledge Source Hooks

Source:

- [`apps/web/src/hooks/use-knowledge-sources.ts`](../apps/web/src/hooks/use-knowledge-sources.ts)
- [`apps/web/src/hooks/use-save-knowledge-source.ts`](../apps/web/src/hooks/use-save-knowledge-source.ts)
- [`apps/web/src/hooks/use-delete-knowledge-source.ts`](../apps/web/src/hooks/use-delete-knowledge-source.ts)
- [`apps/web/src/hooks/use-test-knowledge-source.ts`](../apps/web/src/hooks/use-test-knowledge-source.ts)
- [`apps/web/src/hooks/use-preview-knowledge.ts`](../apps/web/src/hooks/use-preview-knowledge.ts)
- [`apps/web/src/hooks/use-knowledge-source-fields.ts`](../apps/web/src/hooks/use-knowledge-source-fields.ts)

- `useKnowledgeSources`: lists the workspace's sources (query key `["knowledge-sources", workspaceId]`).
- `useSaveKnowledgeSource(workspaceId, sourceId?)`: creates a source, or updates it when `sourceId` is given, then refreshes the list.
- `useDeleteKnowledgeSource`: deletes a source, then refreshes the list.
- `useTestKnowledgeSource`: fetches an unsaved source once.
- `useKnowledgeSourceFields(workspaceId, sourceId)`: lists a saved source's fields (query key `["knowledge-sources", workspaceId, sourceId, "fields"]`, so saving a source refreshes it too); idle while `sourceId` is null.
- `usePreviewKnowledge`: fills a knowledge text with live values.

### Integration Hooks

Source:

- [`apps/web/src/hooks/use-api-keys.ts`](../apps/web/src/hooks/use-api-keys.ts)
- [`apps/web/src/hooks/use-built-in-hooks.ts`](../apps/web/src/hooks/use-built-in-hooks.ts)
- [`apps/web/src/hooks/use-create-api-key.ts`](../apps/web/src/hooks/use-create-api-key.ts)
- [`apps/web/src/hooks/use-create-hook.ts`](../apps/web/src/hooks/use-create-hook.ts)
- [`apps/web/src/hooks/use-create-secret.ts`](../apps/web/src/hooks/use-create-secret.ts)
- [`apps/web/src/hooks/use-create-webhook.ts`](../apps/web/src/hooks/use-create-webhook.ts)
- [`apps/web/src/hooks/use-delete-hook.ts`](../apps/web/src/hooks/use-delete-hook.ts)
- [`apps/web/src/hooks/use-delete-secret.ts`](../apps/web/src/hooks/use-delete-secret.ts)
- [`apps/web/src/hooks/use-delete-webhook.ts`](../apps/web/src/hooks/use-delete-webhook.ts)
- [`apps/web/src/hooks/use-hooks.ts`](../apps/web/src/hooks/use-hooks.ts)
- [`apps/web/src/hooks/use-revoke-api-key.ts`](../apps/web/src/hooks/use-revoke-api-key.ts)
- [`apps/web/src/hooks/use-rotate-webhook-secret.ts`](../apps/web/src/hooks/use-rotate-webhook-secret.ts)
- [`apps/web/src/hooks/use-secrets.ts`](../apps/web/src/hooks/use-secrets.ts)
- [`apps/web/src/hooks/use-test-hook.ts`](../apps/web/src/hooks/use-test-hook.ts)
- [`apps/web/src/hooks/use-update-hook.ts`](../apps/web/src/hooks/use-update-hook.ts)
- [`apps/web/src/hooks/use-update-secret.ts`](../apps/web/src/hooks/use-update-secret.ts)
- [`apps/web/src/hooks/use-update-webhook.ts`](../apps/web/src/hooks/use-update-webhook.ts)
- [`apps/web/src/hooks/use-webhooks.ts`](../apps/web/src/hooks/use-webhooks.ts)

- `useApiKeys`: fetches workspace API keys.
- `useCreateApiKey`: creates a key and exposes the one-time plaintext secret.
- `useRevokeApiKey`: revokes a key.
- `useSecrets`: fetches a workspace's named secrets — names and timestamps only, never values.
- `useCreateSecret` / `useUpdateSecret`: create or replace one secret's value.
- `useDeleteSecret`: deletes one secret.
- `useWebhooks`: fetches every webhook configured for the workspace.
- `useCreateWebhook` / `useUpdateWebhook`: create or update one webhook.
- `useDeleteWebhook`: deletes one webhook.
- `useRotateWebhookSecret`: rotates one webhook's signing secret and exposes the one-time plaintext value.
- `useBuiltInHooks`: fetches the built-in hook catalogue (`staleTime: Infinity` — it only changes with a release).
- `useHooks`: fetches the workspace's custom hooks.
- `useCreateHook` / `useUpdateHook` / `useDeleteHook`: manage one custom hook.
- `useTestHook`: evaluates an unsaved expression against a sample reply.

We need them for API key and webhook settings without embedding fetch logic in components.

## Frontend API Libraries

### `message-formatting.ts`

Source: [`apps/web/src/lib/message-formatting.ts`](../apps/web/src/lib/message-formatting.ts)

- `parseFormattedText(text)`: parses WhatsApp-style markers into a tree of text, bold, italic, strike, code, and code block nodes (with `- ` / `* ` line starts shown as `• `), with the same rules as the API's `TelegramFormatter`.
- `bulletLines(value, start, end)`: adds `- ` to each selected line (or the current line) that isn't already a bullet.
- `wrapSelection(value, start, end, marker)`: wraps the selected text in a marker (a code block goes on its own lines) and returns the new value and selection.

### `insert-at-cursor.ts`

Source: [`apps/web/src/lib/insert-at-cursor.ts`](../apps/web/src/lib/insert-at-cursor.ts)

- `insertAtCursor(element, value, text, onChange)`: replaces the selection in an input or textarea with `text` (or appends it when there's no element), then puts the cursor after it. Used with the variable pickers in `NodeConfigPanel`, `KnowledgeSourcesPanel`, and `AiAgentPanel`.

### `authentication-api.ts`

Source: [`apps/web/src/lib/authentication-api.ts`](../apps/web/src/lib/authentication-api.ts)

Frontend auth API wrapper.

Important types:

- `SignupPayload`: includes the required `inviteToken`.
- `SignupResponse`
- `BootstrapPayload`
- `BootstrapResponse`
- `InstanceStatusResponse`
- `LoginPayload`
- `Login2FAPayload`
- `AuthenticatedUserResponse`
- `ProfileResponse`
- `UpdateProfilePayload`
- `ResetPasswordPayload`
- `Setup2FAResponse`
- `OtpPayload`

`AuthenticationApiClient` wraps the calls, exported as the `authenticationApi` singleton (base URL from `apiBaseUrl()`). It re-exports `ApiError`.

Methods:

- `signup`
- `bootstrap`
- `getInstanceStatus`
- `getCurrentUser`
- `login`
- `login2FA`
- `logout`
- `resetPassword`
- `getProfile`
- `updateProfile`
- `requestPasswordReset`
- `setup2FA`
- `enable2FA`
- `disable2FA`

We need it so auth-related network calls are centralized.

### `messaging-api.ts`

Source: [`apps/web/src/lib/messaging-api.ts`](../apps/web/src/lib/messaging-api.ts)

Main typed API client for messaging, channels, workspaces, contacts, members, invites, integrations, and workflows.

Important exported types:

- provider/status/message/workflow/permission/webhook union types.
- request/response types mirroring OpenAPI.
- `PageResponse<T>`.

Important classes/constants/functions:

- `MessagingApiClient`: wraps all API calls through one private `request()`; failures throw `ApiError` from `api-client.ts`.
- `messagingApi`: shared client instance, using `apiBaseUrl()`.
- `RESERVED_CONTACT_FIELD_KEYS`, `isReservedContactFieldKey(key)`, `RESERVED_CONTACT_FIELDS`: the six reserved contact field keys and their labels and descriptions — presentation copy the backend's `ReservedContactField` deliberately doesn't carry.

We need it so hooks/components do not hand-roll fetch calls.

### `server-authentication.ts`

Source: [`apps/web/src/lib/server-authentication.ts`](../apps/web/src/lib/server-authentication.ts)

Server-side auth and instance-status helpers used by Next routes/layouts.

Important pieces:

- `ServerAuthenticationClient`, exported as the `serverAuthenticationApi` singleton (base URL from `serverApiBaseUrl()`):
  - `getAuthenticationStatus()`: fetches `/auth/me` forwarding the request's session cookie, so Server Components can check auth without a client round-trip.
  - `getInstanceStatus()`: fetches `/auth/bootstrap-status`; fails safe by treating the instance as already bootstrapped on any error, so a transient API outage never traps every visitor on `/setup`.
- `requireAuthentication`: redirects to `/login` if unauthenticated.
- `redirectIfAuthenticated`: redirects to `/inbox` (or a given destination) if already authenticated.
- `redirectIfNotBootstrapped`: redirects to `/setup` if the instance hasn't completed first-run setup.
- `redirectIfBootstrapped`: redirects to `/login` if the instance has already completed first-run setup — used by `setup/layout.tsx` so `/setup` can't be revisited after the fact.

We need it to protect server-rendered app routes, prevent logged-in users from staying on auth pages, and gate the one-time `/setup` route.

### `workspace-role.ts`

Source: [`apps/web/src/lib/workspace-role.ts`](../apps/web/src/lib/workspace-role.ts)

`canManageWorkspace(member)`: true for managers and the administrator.

We need it so every screen decides who bypasses individual permissions the same way.

### `server-messaging-api.ts`

Source: [`apps/web/src/lib/server-messaging-api.ts`](../apps/web/src/lib/server-messaging-api.ts)

Server-only `ServerMessagingApiClient` for Server Components, exported as the `serverMessagingApi` singleton. Its private `request()` forwards the request's cookies, and non-2xx responses throw the shared `ApiError`.

- `listWorkspaces()`: `GET /workspaces`; returns an empty list on any error. Used by the inbox, contacts, and workflows list pages to pick a default workspace.
- `getInvitePreview(token)`: `GET /invites/{token}`; returns `null` on any error. Used by `invite/page.tsx`.

We need it so server-rendered pages read workspace and invite data through one API client.

### `error-message.ts`

Source: [`apps/web/src/lib/error-message.ts`](../apps/web/src/lib/error-message.ts)

Normalizes unknown errors into user-displayable strings.

We need it so mutation hooks can show clean toast messages.

### `proxy.ts`

Source: [`apps/web/src/proxy.ts`](../apps/web/src/proxy.ts)

Next middleware for the API proxy and route-level cookie checks.

Important pieces:

- `apiProxyTarget`: maps `/backend/<path>?<query>` to `<RELAYFLOW_API_INTERNAL_URL>/<path>?<query>`.
- `proxy`: rewrites `/backend/*` requests to the API (read at runtime, so one built image works for any deployment), and redirects visitors without a session cookie away from protected pages.
- `SESSION_COOKIE`
- `config`

We need it so the browser only ever talks to the web app's domain: the API's session cookie then belongs to that domain, which the server-rendered pages and the cookie check rely on, wherever the API is hosted. Webhooks still reach the API directly at `RELAYFLOW_API_BASE_URL`.

### `api-base-url.ts`

Source: [`apps/web/src/lib/api-base-url.ts`](../apps/web/src/lib/api-base-url.ts)

- `BROWSER_API_BASE_URL`: `/backend`, used for links and the SSE connection so server and browser render the same value.
- `serverApiBaseUrl()`: `RELAYFLOW_API_INTERNAL_URL` (default `http://localhost:8080`), used by server-rendered pages.
- `apiBaseUrl()`: picks between the two depending on where it runs; the default for the API clients.

### `api-client.ts`

Source: [`apps/web/src/lib/api-client.ts`](../apps/web/src/lib/api-client.ts)

Shared by every API client, so `error instanceof ApiError` works across them.

- `ApiError`: fetch error with the HTTP `status` and the parsed response `details`.
- `readResponseBody(response)`: reads JSON or text depending on the content type.
- `apiErrorMessage(status, details)`: the backend's `message`, or `Request failed with status <status>`.
- `RequestOptions`: `method` and `body` for a request.

We need it so error handling is the same for every client.

### `countries.ts`

Source: [`apps/web/src/lib/countries.ts`](../apps/web/src/lib/countries.ts)

`countryOptions(locale)`: every two-letter region `Intl.DisplayNames` can name, as `SelectOption`s sorted by name, skipping non-country codes such as `EU` and `UN`. Used for the default region in contact access settings.

We need it so the region list comes from the browser instead of a hand-maintained table.

## Frontend Tests

### `page.test.tsx`

Source: [`apps/web/src/app/page.test.tsx`](../apps/web/src/app/page.test.tsx)

Tests the root route (`Home`)'s redirect logic: `/setup` when not bootstrapped, `/inbox` when authenticated, `/login` otherwise. Mocks `next/navigation`'s `redirect` (a throw-based API) as a plain spy, and mocks `getInstanceStatus`/`getServerAuthenticationStatus` from `server-authentication.ts`.

We need it to protect the instance-bootstrap/auth routing decision that gates every visitor before they reach a real page.

### `ConversationList.test.tsx`

Source: [`apps/web/src/components/inbox/ConversationList.test.tsx`](../apps/web/src/components/inbox/ConversationList.test.tsx)

Tests inbox conversation list states.

Important helpers:

- `mockConversationsHook`
- `baseHookReturn`
- `renderList`

We need it to protect the empty/loading/populated conversation list behavior.

### `MembersList.test.tsx`

Source: [`apps/web/src/components/settings/MembersList.test.tsx`](../apps/web/src/components/settings/MembersList.test.tsx)

Tests who can edit roles, edit members and remove them.

We need it because the screen must match the API's role rules.

### `WorkspaceSwitcher.test.tsx`

Source: [`apps/web/src/components/workspace/WorkspaceSwitcher.test.tsx`](../apps/web/src/components/workspace/WorkspaceSwitcher.test.tsx)

Tests workspace dropdown behavior and `workspaceUrl`'s section mapping.

Important values/helpers:

- `mockPush`
- `mockCreateWorkspace`
- `renderSwitcher`

We need it because workspace switching affects navigation across the app.

### `messaging-api.test.ts`

Source: [`apps/web/src/lib/messaging-api.test.ts`](../apps/web/src/lib/messaging-api.test.ts)

Tests API client behavior: workspace creation with session credentials, contact tag changes (null clears a tag), tag definitions, message list query parameters, the hook test endpoint, and `ApiError` details.

We need it to protect fetch URL construction and error handling.

### `server-messaging-api.test.ts`

Source: [`apps/web/src/lib/server-messaging-api.test.ts`](../apps/web/src/lib/server-messaging-api.test.ts)

Tests that `listWorkspaces` forwards the request's cookies, and that `listWorkspaces` and `getInvitePreview` return an empty list and `null` when the request fails.

### `api-base-url.test.ts`

Source: [`apps/web/src/lib/api-base-url.test.ts`](../apps/web/src/lib/api-base-url.test.ts)

Tests that the server uses `RELAYFLOW_API_INTERNAL_URL` without a trailing slash (falling back to `http://localhost:8080`), and the browser uses `/backend`.

### `message-formatting.test.ts`

Source: [`apps/web/src/lib/message-formatting.test.ts`](../apps/web/src/lib/message-formatting.test.ts)

Tests `parseFormattedText` (each style, code blocks, nesting, markers inside words or next to spaces, no overlaps, bullets, no spanning lines), `bulletLines`, and `wrapSelection`.

### `proxy.test.ts`

Source: [`apps/web/src/proxy.test.ts`](../apps/web/src/proxy.test.ts)

Tests that `/backend` paths map to the internal API with the query string kept, that they're rewritten rather than redirected, and that visitors without a session still go to the login page.

### `DesktopOnly.test.tsx`

Source: [`apps/web/src/components/common/DesktopOnly.test.tsx`](../apps/web/src/components/common/DesktopOnly.test.tsx)

Tests that wide screens see the content and narrow screens see the message and back link.

### `test/setup.ts`

Source: [`apps/web/src/test/setup.ts`](../apps/web/src/test/setup.ts)

Vitest setup file (`setupFiles` in `vitest.config`): loads the `@testing-library/jest-dom` matchers for every web test.

## Backend Tests

Source:

- [`AuthenticationIT.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/authentication/AuthenticationIT.java)
- [`BroadcastIT.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/broadcast/BroadcastIT.java)
- [`BroadcastServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/broadcast/BroadcastServiceTest.java)
- [`BroadcastDispatcherTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/broadcast/BroadcastDispatcherTest.java)
- [`GoogleLoginHandlerTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/authentication/GoogleLoginHandlerTest.java)
- [`OAuth2UserProvisioningServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/authentication/OAuth2UserProvisioningServiceTest.java)
- [`ContactLifecycleIT.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/contact/ContactLifecycleIT.java)
- [`ApplicationIntegrationTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/support/ApplicationIntegrationTest.java)

- [`RelayFlowApiApplicationIT.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/RelayFlowApiApplicationIT.java)
- [`RelayFlowApiApplicationSmokeTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/RelayFlowApiApplicationSmokeTest.java)
- [`AgentWorkflowContextTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/agent/AgentWorkflowContextTest.java)
- [`AiAgentConfigurationServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/agent/AiAgentConfigurationServiceTest.java)
- [`ConversationAgentWorkflowControllerTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/agent/ConversationAgentWorkflowControllerTest.java)
- [`ManualWorkflowTriggerServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/agent/ManualWorkflowTriggerServiceTest.java)
- [`AiAgentContextAssemblerTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/agent/AiAgentContextAssemblerTest.java)
- [`AiAgentInvocationServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/agent/AiAgentInvocationServiceTest.java)
- [`ContactCustomFieldWriterTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/agent/ContactCustomFieldWriterTest.java)
- [`PublishedWorkflowMappingsTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/agent/PublishedWorkflowMappingsTest.java)
- [`AgentLlmResponseParserTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/agent/llm/AgentLlmResponseParserTest.java)
- [`LlmClientFactoryTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/agent/llm/LlmClientFactoryTest.java)
- [`LlmPlatformConfigServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/agent/llm/LlmPlatformConfigServiceTest.java)
- [`LlmClientTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/agent/llm/LlmClientTest.java)
- [`LlmPromptsTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/agent/llm/LlmPromptsTest.java)
- [`AudioProviderResolverTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/audio/AudioProviderResolverTest.java)
- [`VoiceMessageIT.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/audio/VoiceMessageIT.java)
- [`VoiceMessageProcessorTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/audio/VoiceMessageProcessorTest.java)
- [`PluginRegistryTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/pluginregistry/PluginRegistryTest.java)
- [`ProviderSettingsControllerTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/providersettings/ProviderSettingsControllerTest.java)
- [`ProviderSettingsServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/providersettings/ProviderSettingsServiceTest.java)
- [`WorkspaceProviderSettingsIT.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/providersettings/WorkspaceProviderSettingsIT.java)
- [`ChannelAccountControllerTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/channel/ChannelAccountControllerTest.java)
- [`ChannelAccountMapperTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/channel/ChannelAccountMapperTest.java)
- [`HibernateJsonConfigurationTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/configuration/HibernateJsonConfigurationTest.java)
- [`ContactAccessServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/contact/ContactAccessServiceTest.java)
- [`ContactServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/contact/ContactServiceTest.java)
- [`ContactTagServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/contact/ContactTagServiceTest.java)
- [`PhoneNumberNormalizerTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/contact/PhoneNumberNormalizerTest.java)
- [`ReservedContactFieldResolverTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/contact/ReservedContactFieldResolverTest.java)
- [`BuiltInHookTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/hook/BuiltInHookTest.java)
- [`FeelHookEvaluatorTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/hook/FeelHookEvaluatorTest.java)
- [`HookControllerTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/hook/HookControllerTest.java)
- [`HookServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/hook/HookServiceTest.java)
- [`KnowledgeSourceControllerTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/knowledge/KnowledgeSourceControllerTest.java)
- [`KnowledgeSourceFetcherTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/knowledge/KnowledgeSourceFetcherTest.java)
- [`KnowledgeSourceRepositoryIT.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/knowledge/KnowledgeSourceRepositoryIT.java)
- [`KnowledgeSourceServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/knowledge/KnowledgeSourceServiceTest.java)
- [`KnowledgeTemplateRendererTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/knowledge/KnowledgeTemplateRendererTest.java)
- [`GelfJsonProviderTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/logging/GelfJsonProviderTest.java)
- [`LogfmtLayoutTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/logging/LogfmtLayoutTest.java)
- [`RequestIdFilterTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/logging/RequestIdFilterTest.java)
- [`MessagingControllerTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/messaging/MessagingControllerTest.java)
- [`MessagingServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/messaging/MessagingServiceTest.java)
- [`ConversationFilterIT.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/messaging/ConversationFilterIT.java)
- [`PublicApiAuthenticationEntryPointTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/publicapi/PublicApiAuthenticationEntryPointTest.java)
- [`PublicApiAuthenticationIT.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/publicapi/PublicApiAuthenticationIT.java)
- [`PublicApiControllerTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/publicapi/PublicApiControllerTest.java)
- [`RateLimitFilterTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/security/RateLimitFilterTest.java)
- [`SseControllerTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/sse/SseControllerTest.java)
- [`WorkspaceSseServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/sse/WorkspaceSseServiceTest.java)
- [`TelegramFormatterTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/telegram/TelegramFormatterTest.java)
- [`ReplyRouterTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/workflow/engine/ReplyRouterTest.java)
- [`VoiceReplyConverterTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/workflow/engine/VoiceReplyConverterTest.java)
- [`WorkflowEngineServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/workflow/engine/WorkflowEngineServiceTest.java)
- [`ConditionNodeExecutorTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/workflow/engine/executor/ConditionNodeExecutorTest.java)
- [`HttpRequestNodeExecutorTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/workflow/engine/executor/HttpRequestNodeExecutorTest.java)
- [`SetContactFieldNodeExecutorTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/workflow/engine/executor/SetContactFieldNodeExecutorTest.java)
- [`SecretServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/workspace/SecretServiceTest.java)
- [`WorkspaceControllerTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/workspace/WorkspaceControllerTest.java)
- [`WorkspaceServiceTest.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/workspace/WorkspaceServiceTest.java)
- [`AdministratorIT.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/workspace/AdministratorIT.java)
- [`AdministratorMigrationIT.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/workspace/AdministratorMigrationIT.java)
- [`WorkspaceManagerIT.java`](../apps/api/src/test/java/io/odunlamizo/relayflow/workspace/WorkspaceManagerIT.java)

Unit tests use JUnit 5, Mockito, and AssertJ; controller tests are `@WebMvcTest` with MockMvc. `*IT` classes start the whole app against a Postgres Testcontainer, with the Flyway migrations run by the `test` profile, and only run with `mvn -Pintegration-test verify`.

- `ApplicationIntegrationTest`: shared integration test base with a Spring-managed PostgreSQL container, the real application context and security filters, transactional rollback, and database fixture helpers.
- `AuthenticationIT`: bootstrap creates the administrator and session and rejects a second setup; login sessions persist across requests; login matches the email regardless of case; logout invalidates the session; password reset changes the stored hash and rejects expired or reused tokens; a 2FA challenge stops accepting codes after five wrong ones.
- `OAuth2UserProvisioningServiceTest`: Google login signs in a returning Google user, links Google to an existing account with the same email, creates an invited user and accepts their invites, and rejects uninvited or unverified emails. `GoogleLoginHandlerTest`: users without 2FA go to the app, users with 2FA lose the session and get a challenge, and failures redirect to the login page with an error code.
- `BroadcastIT`: a broadcast queues known conversations, skips unknown ones, reuses its `reference`, records a failed send, and completes. `BroadcastServiceTest`: variables are filled and a missing one or a blank result is rejected; unknown, contactless and duplicate recipients are skipped; a broadcast with nothing to send completes; a known reference, or one saved by a concurrent request, returns the existing broadcast; a recipient needs exactly one ID. `BroadcastDispatcherTest`: a sent message is a `SYSTEM` message and marks the recipient sent; a failure records its reason; finished broadcasts are completed after a batch.
- `ContactLifecycleIT`: merging reassigns identities and conversations and hides the source contact; deletion soft-deletes related data; merging two identities on the same channel is rejected.
- `RelayFlowApiApplicationIT`: the application context starts against a real database. `RelayFlowApiApplicationSmokeTest`: the main class exists.
- `HibernateJsonConfigurationTest`: JSON columns read arrays as Java lists.
- `RequestIdFilterTest`, `LogfmtLayoutTest`, `GelfJsonProviderTest`: request ID reuse and replacement, and the logfmt and GELF output formats.
- `RateLimitFilterTest`: a public API rejection is a `RATE_LIMITED` problem; an internal one keeps `ErrorResponse`; percent-encoded paths are limited too.
- `PublicApiControllerTest`: every public API error code and its status, and broadcast creation (`202`, no recipients, a missing variable, an unknown broadcast). `PublicApiAuthenticationEntryPointTest`: missing and rejected keys. `PublicApiAuthenticationIT`: the same through the real security chain.
- `AdministratorIT`: only the administrator creates workspaces or transfers the role, and a transfer moves every workspace. `AdministratorMigrationIT`: `V19` picks the oldest workspace's owner, else the oldest account, and makes other owners managers. `WorkspaceManagerIT`: managers manage the workspace and its members, only the administrator adds or removes managers, and a removed member can rejoin.
- `WorkspaceControllerTest`, `WorkspaceServiceTest`, `SecretServiceTest`: workspace creation rules, contact tag definition rules, and secret encryption, lookup, and conflicts.
- `ChannelAccountControllerTest`, `ChannelAccountMapperTest`: channel account endpoints, and the webhook URL each provider gets.
- `ContactServiceTest`, `ContactTagServiceTest`, `ContactAccessServiceTest`, `PhoneNumberNormalizerTest`, `ReservedContactFieldResolverTest`: contact delete and merge webhooks and cleanup, tag rules, whitelist checks, number normalization, and derived reserved fields.
- `MessagingControllerTest`, `MessagingServiceTest`: conversation and message endpoints, when a reply reopens a closed conversation, closing one cancelling its workflow runs. `ConversationFilterIT`: conversations filtered by channel account, contact, or both.
- `SseControllerTest`, `WorkspaceSseServiceTest`: the stream's no-transform headers and its retry hint.
- `TelegramFormatterTest`: Markdown-style markers to Telegram HTML.
- `FeelHookEvaluatorTest`, `BuiltInHookTest`, `HookServiceTest`, `HookControllerTest`: FEEL evaluation results, the built-in hooks, hook CRUD rules, and the test endpoint.
- `KnowledgeTemplateRendererTest`, `KnowledgeSourceFetcherTest`, `KnowledgeSourceServiceTest`, `KnowledgeSourceControllerTest`, `KnowledgeSourceRepositoryIT`: filling placeholders and marking failures unavailable, fetching each source once, secrets in headers, the response cache, listing a source's fields, refusing to rename or delete a source in use, request validation and permissions, and the source queries against Postgres.
- `WorkflowEngineServiceTest`, `ReplyRouterTest`, `VoiceReplyConverterTest`: "No reply" handling, unpublished workflows, reply routing with and without hooks, and converting rejected voice replies.
- `ConditionNodeExecutorTest`, `HttpRequestNodeExecutorTest`, `SetContactFieldNodeExecutorTest`: the default operator, secret resolution without leaking into output, and contact field writes.
- `AiAgentInvocationServiceTest`, `AiAgentConfigurationServiceTest`, `AiAgentContextAssemblerTest`, `AgentWorkflowContextTest`, `ContactCustomFieldWriterTest`, `PublishedWorkflowMappingsTest`: escalation types, hand-off replies and staying quiet until a person replies, handing off when a message is still unclear after a clarifying question, sending clarifying questions instead of drafting them, the hand-off message setting, rejected extractions, agent resolution per channel, the known/missing field footer, workflow variables, extracted field writes, published-only workflow mappings, and live knowledge values in the prompt.
- `ManualWorkflowTriggerServiceTest`, `ConversationAgentWorkflowControllerTest`: listing the agent's published workflows, starting one with the draft's data and clearing the escalation, and refusing a closed conversation, an unmapped workflow, an active run, or an agent reply in progress.
- `AgentLlmResponseParserTest`, `LlmClientFactoryTest`, `LlmPlatformConfigServiceTest`, `LlmPromptsTest`, `LlmClientTest`: LLM response parsing, provider and model selection across the agent, workspace, and instance, with fallbacks when a plugin isn't installed, the extraction prompt, and how `LlmClient` builds the request, picks the model, and handles plugin errors.
- `PluginRegistryTest`: loading providers from JARs in the plugin directory, passing them settings, skipping one that fails to load, and rejecting two with the same ID.
- `VoiceMessageProcessorTest`, `VoiceMessageIT`: a voice note's storage, transcription, and the events it fires for each outcome; a Telegram voice update saved as pending; and audio playback for workspace members only.
- `AudioProviderResolverTest`: the workspace's transcription and storage plugins and models ahead of the instance's, and the fallbacks when a plugin isn't installed or none is chosen.
- `ProviderSettingsServiceTest`, `ProviderSettingsControllerTest`, `WorkspaceProviderSettingsIT`: listing the workspace's choices next to the instance's, saving them, rejecting a plugin that isn't installed while keeping one already saved, manager-only changes, and the settings' round trip through the database.

We need them to protect the behavior each describes; the pre-commit hook runs the unit tests.

## Contracts And Schemas

### `openapi.yaml`

OpenAPI contract for backend REST endpoints.

It documents health, instance bootstrap, auth and password reset, profile, workspaces (contact fields, tags, contact access and whitelist), members, invites, API keys, webhooks, secrets, hooks, AI agents and drafts, public API, channels, contacts, external identities, conversations, messages, workflows and runs, SSE, Telegram webhooks, and WhatsApp webhooks.

We need it as the external API source of truth and future client-generation input.

### `message-event.schema.json`

JSON schema for normalized message events.

Important fields:

- `workspaceId`
- `channelAccountId`
- `provider`
- `direction`
- `externalConversationId`
- `externalSenderId`
- `providerMessageId`
- `text`
- `rawPayload`

We need it for channel-normalized message event contracts.

### `webhook-event.schema.json`

JSON schema for outbound workspace webhook payloads.

Important fields:

- `event`
- `timestamp`
- `workspaceId`
- `data`

Currently documented event data:

- `contact.created`: includes contact and channel details.
- `contact.updated`, `contact.deleted`: `{"contact": {...}}`, the contact's id, display name, custom fields, and tags.
- `contact.merged`: `{"contact": {...}, "mergedContact": {...}}`.

We need it so third-party webhook consumers have a stable payload contract.

### `workflow-definition.schema.json`

JSON schema for persisted workflow graph JSON.

It matches the React Flow-style graph: `nodes`, `edges`, node `type`, node `position`, and node `data`, with each node type's settings and the edge `sourceHandle` values the engine follows.

We need it to document and eventually validate/import/export workflow definitions outside the UI.

## Frontend Configuration Constants

### `tailwind.config.ts`

Defines RelayFlow design tokens and Tailwind extensions.

Important parts:

- CSS variable color palette. In the neutral scale, `neutral-100` is white for surfaces (cards, panels, inputs) and `neutral-200` is the light grey page background, also used for subtle borders and hover states.
- dark/light variable blocks.
- custom font families.
- extra semantic colors such as teal and orange.

We need it so components use consistent design tokens instead of arbitrary colors.

### `globals.css`

Global CSS reset and root styles.

We need it to bind Tailwind base styles, fonts, body background, text color, and Material Symbols behavior.

### `next.config.mjs`, `postcss.config.mjs`, `eslint.config.mjs`, `vitest.config.ts`

Tooling configuration for Next, Tailwind/PostCSS, ESLint, and Vitest.

We need them to keep local development, linting, tests, and builds predictable.

## AI Agent Backend

### `AiAgentConfiguration`

Source: [`AiAgentConfiguration.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/domain/AiAgentConfiguration.java)

JPA entity mapped to `ai_agent_configs`. A workspace can have any number of named, reusable agent configs; exactly one is flagged as the workspace's default at a time (`is_default`, enforced by the partial unique index `uq_ai_agent_config_default` on `(workspace_id) WHERE is_default IS TRUE`). A `ChannelAccount` optionally references one via its own nullable `ai_agent_configuration_id` FK — the entity itself has no back-reference to any channel, since the relationship is now channel-owns-the-pointer rather than one-config-per-channel.

Important fields:

- `workspace`
- `name`: display name shown in the AI Agent settings panel (default `"AI Agent"`).
- `defaultConfig`: maps to `is_default` — whether this is the workspace's default config, used by any channel with no explicit assignment. (Named `defaultConfig`, not `isDefault`, to sidestep a Lombok boolean-getter naming quirk with an `is`-prefixed field.)
- `enabled`
- `autonomyCeiling`: `DRAFT_ONLY` or `AUTO_SEND`
- `llmProvider`: nullable chat model plugin ID — which LLM this agent calls. Null means it follows the workspace's chat model provider (see `WorkspaceProviderSettings`); set means it uses that provider while its plugin is installed. `AiAgentConfigurationService` rejects a new value whose plugin isn't installed with a 400. The model comes from the workspace's settings, then the instance's (see [LLM Abstraction](#llm-abstraction)) — an agent picks a provider, not a model.
- `instructions`: free-text system prompt for the LLM
- `knowledgeBase`: `List<KnowledgeEntry>` stored as JSONB — Q&A pairs injected into the system prompt
- `escalationKeywords`: `List<String>` JSONB — deterministic pre-LLM keyword check
- `handoffMessage`: sent to the customer when the agent escalates without a reply of its own: on a keyword match, when the LLM escalates with a blank reply, or when a message is still unclear after a clarifying question. Defaults to `DEFAULT_HANDOFF_MESSAGE`.
- `workflowMappings`: `List<WorkflowMapping>` JSONB — maps workflow IDs to trigger descriptions shown to the LLM
- `extractionFields`: `List<ExtractionField>` JSONB (key, description, optional `validationHook`, `askIfMissing`) — fields the LLM is prompted to pull from the conversation. `askIfMissing` false means the field is captured only when the customer mentions it and is never asked for (a missing value means true, so fields saved before the flag existed keep being asked for); only a key on this list is ever exposed as an `agent.data.<key>` workflow variable or considered for contact persistence (see `AgentWorkflowContext` and `ContactCustomFieldWriter`)

We need it to let a workspace define multiple agent personas (e.g. a sales agent and a support agent) and assign each channel to the one it should use, without duplicating shared identity/routing fields onto the channel itself.

### `AiAgentInvocationLog`

Source: [`AiAgentInvocationLog.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/domain/AiAgentInvocationLog.java)

JPA entity mapped to `ai_agent_invocation_logs`. One row per agent pipeline run.

Important fields:

- `workspace`, `conversation`
- `status`: `RUNNING`, `CLARIFYING`, `ESCALATED`, `DRAFTED`, `SENT`, `FAILED`
- `inputSnapshot`, `outputSnapshot`: JSONB observability snapshots
- `escalationReason`
- `startedAt`, `finishedAt`

A unique partial index `uq_ai_invocation_conversation_active` on `(conversation_id) WHERE status IN ('RUNNING', 'CLARIFYING')` is the primary race-condition fence — only one active invocation per conversation is allowed.

We need it for observability and to prevent concurrent agent invocations on the same conversation.

### `ConversationAiDraft`

Source: [`ConversationAiDraft.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/domain/ConversationAiDraft.java)

JPA entity mapped to `conversation_ai_drafts`. One row per conversation (unique constraint).

Important fields:

- `workspace`, `conversation`
- `invocationLogId`
- `proposedReply`
- `suggestedActions`: `List<String>` JSONB
- `extractedData`: `Map<String, String>` JSONB — accumulates extraction across turns while the draft sits un-actioned, merged (not replaced) on each new AI turn by `AiAgentInvocationService.mergeWithPendingDraft`. The draft is deleted rather than merged into if it predates `Conversation.sessionStartedAt`.

We need it to hold the AI-proposed reply — and what it has extracted so far — until an agent sends, edits, discards, or approves a workflow from it.

### `AiAgentConfigurationService`

Source: [`AiAgentConfigurationService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/AiAgentConfigurationService.java)

Business service for AI agent configuration CRUD and draft actions.

Important methods:

- `listConfigurations(workspaceId)`: every named config in the workspace.
- `createConfiguration(workspaceId, request)`: creates a new named config; the workspace's first-ever config is automatically flagged as the default.
- `updateConfiguration(workspaceId, configurationId, request)`: applies partial updates to one config.
- `deleteConfiguration(workspaceId, configurationId)`: deletes a config. If it was the workspace's default, another remaining config (the first one found) is automatically promoted to default — a workspace with any configs at all always has exactly one default.
- `setDefaultConfiguration(workspaceId, configurationId)`: clears the workspace's current default (`AiAgentConfigurationRepository.clearDefault`) and flags this one instead.
- `getChannelAssignment(workspaceId, channelAccountId)` / `assignConfigurationToChannel(workspaceId, channelAccountId, configurationId)`: read/write a channel's `aiAgentConfiguration` FK directly; `configurationId: null` clears the assignment, reverting the channel to the workspace default.
- `resolveEnabledConfiguration(workspaceId, channelAccountId)` (package-private, used by the invocation pipeline): the channel's own assignment if present and enabled — an explicit assignment is authoritative and does **not** fall back to the default even if it's disabled — otherwise the workspace's enabled default. Returns empty if neither applies, meaning the agent doesn't run for this conversation.
- `getDraft(workspaceId, conversationId)`: returns the active draft for a conversation.
- `sendDraft(workspaceId, conversationId, editedReply)`: sends `editedReply` if non-blank, otherwise the draft's `proposedReply`, as an outbound `SYSTEM` message via `MessagingService`, then deletes the draft. Always `SYSTEM`, never `AGENT` — even a human-edited reply must not auto-assign the conversation to whoever clicked send or release the AI agent's lock on it (`MessagingService.createMessage`'s auto-assign/unlock logic only fires for `AGENT`-sent messages, so editing a draft's wording is fine-tuning the AI's output, not a human taking over).
- `discardDraft(workspaceId, conversationId)`: deletes the draft without sending.
- `triggerWorkflowFromDraft(workspaceId, conversationId, workflowId)`: validates that the draft's `suggestedActions` contains `trigger_workflow:<workflowId>` and that the workflow is published (409 otherwise), deletes the draft, and calls `WorkflowEngineService.executeWorkflow()`. The draft's `proposedReply` is never sent as a message here — it's only carried forward as the `agent.reply` workflow variable, so a workflow's own `Send Message` node must reference `{{agent.reply}}` explicitly to reuse that text.

We need it to keep controller code thin.

### `AiAgentConfigurationsController`

Source: [`AiAgentConfigurationsController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/AiAgentConfigurationsController.java)

REST controller at `/workspaces/{workspaceId}/ai-agent-configs`.

- `GET`: any workspace member (`assertMember`) — lists every named config in the workspace.
- `POST`: requires `AI_AGENT_WRITE` permission or manager role — creates a new config.

### `AiAgentConfigurationDetailController`

Source: [`AiAgentConfigurationDetailController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/AiAgentConfigurationDetailController.java)

REST controller at `/workspaces/{workspaceId}/ai-agent-configs/{configurationId}` — one config.

- `PUT`: requires `AI_AGENT_WRITE`.
- `DELETE`: requires `AI_AGENT_WRITE`.
- `POST /set-default`: requires `AI_AGENT_WRITE` — flags this config as the workspace's default.

### `ChannelAiAgentConfigurationController`

Source: [`ChannelAiAgentConfigurationController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/ChannelAiAgentConfigurationController.java)

REST controller at `/workspaces/{workspaceId}/channel-accounts/{channelAccountId}/ai-agent-config` — one channel's assignment.

- `GET`: any workspace member (`assertMember`) — `{ configurationId }`, null when the channel has no explicit assignment (it uses the workspace default).
- `PUT`: requires `AI_AGENT_WRITE` permission or manager role — sets or clears (`configurationId: null`) the channel's assignment.

### `ConversationAiDraftController`

Source: [`ConversationAiDraftController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/ConversationAiDraftController.java)

REST controller at `/workspaces/{workspaceId}/conversations/{conversationId}/ai-draft`.

All endpoints require `INBOX` permission. Endpoints: `GET`, `POST /send` (optional `SendAiDraftRequest` body), `DELETE`, `POST /trigger-workflow/{workflowId}`.

`POST /send`'s optional `{ text }` body replaces the draft's `proposedReply` as the sent message text — lets the frontend send a human-edited version of the AI's draft (see `AiAgentConfigurationService.sendDraft`).

`POST /trigger-workflow/{workflowId}` validates that `workflowId` is in the draft's `suggestedActions`, discards the draft, and triggers the workflow — used when `DRAFT_ONLY` mode holds a workflow suggestion for human approval.

### `ConversationAgentWorkflowController`

Source: [`ConversationAgentWorkflowController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/ConversationAgentWorkflowController.java)

REST controller at `/workspaces/{workspaceId}/conversations/{conversationId}/agent-workflows`. Both endpoints require `INBOX` permission.

- `GET`: the conversation's AI agent's published workflows, as `WorkflowMapping`s.
- `POST /{workflowId}/run`: starts one of them; 204.

We need it so a person can start the workflow the AI agent couldn't pick.

### `ManualWorkflowTriggerService`

Source: [`ManualWorkflowTriggerService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/ManualWorkflowTriggerService.java)

Starts one of the AI agent's workflows on a person's request.

Important behavior:

- the agent is the channel's assigned configuration, then the workspace default, enabled or not; its workflow mappings are filtered by `PublishedWorkflowMappings`.
- `runWorkflow` refuses a closed conversation (409), a workflow that isn't one of the agent's published ones (404), a conversation with a `RUNNING` or `WAITING` run (409), and an agent reply in progress (409).
- it ends a `CLARIFYING` agent turn, deletes the AI draft, clears the escalation and `lockedByAiAgent`, and starts the workflow with `AgentWorkflowContext`. `agent.data.*` comes from the draft's extracted data; `agent.reply` is empty.
- broadcasts `CONVERSATION_UPDATED`.

We need it as the fallback when the AI agent can't tell which workflow the contact wants.

### `AiAgentInvocationSlotClaimer`

Source: [`AiAgentInvocationSlotClaimer.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/AiAgentInvocationSlotClaimer.java)

Package-private `@Component` with a `@Transactional(REQUIRES_NEW)` method `tryClaim(conversation, triggeringMessage)`.

Inserts an `AiAgentInvocationLog(RUNNING)` via `saveAndFlush()`. Returns `Optional.empty()` on `DataIntegrityViolationException` (unique slot already held). The inner transaction is isolated so a constraint failure only rolls back the claim attempt, not the outer pipeline transaction.

We need it because catching a constraint violation inside the same `@Transactional` method marks the outer transaction rollback-only; the separate bean with `REQUIRES_NEW` cleanly isolates the failure.

### `AiAgentInvocationService`

Source: [`AiAgentInvocationService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/AiAgentInvocationService.java)

Core agent pipeline service. Runs `@Async` after the inbound message transaction commits, in its own `@Transactional(REQUIRES_NEW)`.

Important method: `invoke(staleConversation, triggeringMessage)`

`staleConversation` is the `Conversation` object `AiAgentTriggerListener` loaded inside its own, already-committed-and-closed transaction — by the time this `@Async` method runs, that object is detached and its lazy associations can't be resolved (a `LazyInitializationException` risk, not a session-boundary/reopen concept). `invoke()` reads only `staleConversation.getId()` and immediately re-fetches a fresh, session-attached `Conversation` for everything else.

Flow:

1. Re-fetch a fresh `Conversation` by ID; abort if it no longer exists or `isAwaitingHumanReply()` — the agent stays quiet after handing a conversation to a human, until a team member replies.
2. Resolve the enabled `AiAgentConfiguration` for the conversation's channel account (`AiAgentConfigurationService.resolveEnabledConfiguration`) — the channel's own explicit assignment if present and enabled (authoritative — no fallback even if disabled), otherwise the workspace's enabled default; abort if neither applies.
3. Close any prior `CLARIFYING` log for this conversation (frees the unique slot).
4. Claim the slot via `AiAgentInvocationSlotClaimer.tryClaim()`. If it returns empty, another invocation is already active — return immediately.
5. Re-check for an active `WorkflowRun` committed in the race window since step 4.
6. `runPipeline`: deterministic keyword escalation check (a match sends the config's `handoffMessage` and escalates as `KEYWORD_MATCHED`), then fill the knowledge base's live values (`KnowledgeTemplateRenderer.renderKnowledgeBase`; any failures are recorded in `outputSnapshot.knowledgeFailures`), assemble context via `AiAgentContextAssembler`, and call the `LlmClient` from `llmClientFactory.getClient(workspace.getProviderSettings(), configuration.getLlmProvider())` — the config's own provider if set, otherwise the workspace's, otherwise the instance's (see [LLM Abstraction](#llm-abstraction)). The same client serves the run's conversion and correction calls. If the call itself failed (`response.failed()` — network, auth, bad status, unparseable body), escalate immediately rather than falling through to drafting or sending; see `AgentLlmResponse`.
7. `ExtractedDataValidator.validate(...)` runs each extracted value through its field's `validationHook`, if any. For each rejected value, `convertRejectedValues` asks the LLM once to convert it to the required format (`RejectedExtraction.conversionRequest()`: the field, the customer's answer, and the hook's rejection reason) and re-runs the hook; a converted value the hook accepts is used as if the customer had sent it. Only the accepted (and possibly rewritten) values go on; values still rejected are recorded in `outputSnapshot.rejectedExtractions`.
8. `contactCustomFieldWriter.apply(...)` runs with the accepted values right after validation, before any branching below — including the draft path.
9. `mergeWithPendingDraft(conversation, validation.acceptedData())` merges this turn's extraction into any existing draft's already-accumulated `extractedData`, unless that draft predates `conversation.sessionStartedAt` — a draft from before the conversation was last reopened is deleted instead of merged, so extracted data never leaks from a previous session into a new one. The merged result (`accumulatedExtractedData`) is what workflow-trigger and draft-save use below, not just this turn's data.
10. `sanitizeSuggestedActions(...)` drops any `trigger_workflow:<id>` action whose `<id>` isn't a configured `WorkflowMapping` to a published workflow (`PublishedWorkflowMappings`) — a defense against the LLM hallucinating a workflow ID that doesn't exist for this workspace. The *raw*, unsanitized `suggestedActions` are still recorded in `invocationLog.outputSnapshot` for debugging. If any extracted value was rejected, `trigger_workflow:` actions are dropped too, so a workflow doesn't start while a value it may need is being corrected.
11. Decision:
    - `escalate` → send the LLM's reply, or the config's `handoffMessage` when the reply is blank (`sendHandoffReply`; nothing is sent under `DRAFT_ONLY`), then stamp `Conversation.escalatedAt`/`escalationReason`, broadcast `ai.escalated` SSE + ESCALATED (see `broadcastEscalation`; cleared later by `MessagingService.createMessage` on the next human reply).
    - `needsClarification` again, with no rejected value, when the agent's previous turn this session was a clarifying question it sent (`previousReplyAskedForClarification`: the latest invocation log since `sessionStartedAt` is SENT with `needsClarification` true) → send the config's `handoffMessage` and escalate as `CLARIFICATION_FAILED`, so the agent asks once and then hands off instead of asking forever.
    - otherwise, if a value was rejected, `correctionReply()` makes a second LLM call — the original history, with `ExtractionValidation.correctionInstruction(draftReply)` appended to the system prompt (which value was rejected and why, the draft, and a rule to say what was wrong rather than re-ask) — with no extraction fields, so it can't bring a rejected value back. Its reply replaces the original for the branches below; if it fails or is blank, `ExtractionValidation.fallbackReply()` (the hooks' error messages) is used.
    - sanitized `trigger_workflow:` action present and autonomy ceiling is not `DRAFT_ONLY` → `triggerWorkflow()` — builds `AgentWorkflowContext` from `accumulatedExtractedData`, deletes the pending draft, calls `WorkflowEngineService.executeWorkflow()` + SENT.
    - `draftOnly` OR (`confidence == "low"` AND NOT `needsClarification`) → `saveDraft()` updates the existing `ConversationAiDraft` in place (merging `accumulatedExtractedData` and the sanitized `suggestedActions`) instead of delete-and-recreate, so a workflow suggestion isn't lost across drafted turns + broadcast + DRAFTED (human approves via `POST /trigger-workflow/{workflowId}`).
    - else → send reply + SENT. This includes a clarifying question under `AUTO_SEND`, even at low confidence, since asking is safe to send.

We need it to handle the full agent decision loop safely with an isolated slot-claim mechanism, and to make contact-field extraction and draft state resilient to a conversation being reopened mid-collection.

### `AiAgentTriggerListener`

Source: [`AiAgentTriggerListener.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/AiAgentTriggerListener.java)

Spring event listener with `@Async @TransactionalEventListener(phase = AFTER_COMMIT)`.

Listens for `ConversationOpenedEvent` and `ConversationMessageReceivedEvent`. On each event, checks that the conversation's channel account (or, absent an override, the workspace) has an enabled config, and that no `WorkflowRun` is active, before calling `AiAgentInvocationService.invoke()`.

We need it to run the agent asynchronously after the inbound message transaction commits.

### `AiAgentContextAssembler`

Source: [`AiAgentContextAssembler.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/AiAgentContextAssembler.java)

Builds the `AgentLlmRequest` from config and conversation history.

Important behavior:

- Fetches the last 20 messages created at or after `conversation.sessionStartedAt` (newest-first), reverses to chronological order. This scopes history to the current session so prior closed-conversation messages never pollute the context.
- Constructs the system prompt from `instructions` + `# WORKFLOW ROUTING` block (from the `workflowMappings` whose workflow is published, via `PublishedWorkflowMappings`, with directive wording: "MUST trigger that workflow — set reply to '' — Never write a reply AND trigger a workflow at the same time", and to trigger as soon as the request matches without asking for details first, asking before triggering only for fields listed as "Still missing") + `# KNOWLEDGE BASE` (from the `RenderedKnowledge` passed in: the config's `knowledgeBase` with live values filled in by `KnowledgeTemplateRenderer`). When any value is `(unavailable)`, the block ends with a rule never to guess it and to set `escalate` when the customer needs it.
- Appends a `<context>Contact: name | Channel: PROVIDER</context>` block to the last inbound message only — an XML-style tag rather than a bare `[...]` bracket, so `LlmPrompts`'s format instruction can tell the model this is internal metadata it must never repeat verbatim in its reply. When `extractionFields` is configured, also appends `| Already known: key=value, ...` and `| Still missing: key, ...` inside the tag ("Still missing" lists only `askIfMissing` fields, so the agent never works through a capture-only field) — the same effective-value precedence as `ContactService.getContactDetail` (explicitly-stored `Contact.customFields` over `ReservedContactFieldResolver`'s derived values), computed via an injected `ExternalIdentityRepository` and `ReservedContactFieldResolver`. Either segment is omitted if empty; with no extraction fields configured the block is just `<context>Contact: ... | Channel: ...</context>`. This steers the agent toward asking only for fields it doesn't already effectively know, instead of re-asking for information already on file.

We need it to keep LLM prompt construction separate from the invocation pipeline, and to give the agent visibility into what it already knows about the contact so extraction feels like a conversation, not a form.

### `ExtractedDataValidator`

Source: [`ExtractedDataValidator.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/ExtractedDataValidator.java)

`@Service` in the `agent` package. `validate(workspaceId, extractedData, extractionFields)` runs each extracted value through its `ExtractionField.validationHook` via `HookService.runHook`, with no variables — a hook sees only that one value. Returns an `ExtractionValidation`: `acceptedData` and `rejections` (`RejectedExtraction`: key, value, contact-facing reason).

- No hook, or a blank value → passed through unchanged.
- `ACCEPTED` → the hook's result replaces the value (stringified).
- `REJECTED` → a rejection with the hook's error message.
- `ERROR` (unknown hook, timeout, evaluation failure) → logged and rejected with a generic "could you send it again" reason, so unchecked data is never stored.

`AiAgentConfigurationService` refuses to save an extraction field whose hook doesn't exist (400); a blank hook is stored as none.

We need it so the agent never stores or acts on an extracted value the workspace's own rules reject, and asks the contact to correct it instead.

### `ContactCustomFieldWriter`

Source: [`ContactCustomFieldWriter.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/ContactCustomFieldWriter.java)

`@Service` in the `agent` package. `apply(conversation, extractedData, extractionFields)` persists LLM-extracted data onto the contact's `customFields`. Called unconditionally, immediately after every LLM response.

Important behavior:

- A key is only ever written if it's both a configured `extractionFields` key *and* a writable contact field key — one of the reserved keys (`ReservedContactField`) or a key the workspace has defined (`Workspace.contactFieldDefinitions`). A hallucinated or unconfigured key is dropped rather than persisted.
- Checks only the *explicitly-stored* value in `Contact.customFields` before writing — not `ReservedContactFieldResolver`'s derived-effective value. A reserved key the resolver could already derive (e.g. `firstName` from a Telegram profile) but that hasn't been explicitly stored yet is still written: the point is to record that the AI itself captured it, and to fire `contact.updated` so a webhook consumer sees the field even when it was independently derivable.
- Skips a candidate key whose extracted value is blank — the LLM sometimes includes a still-unknown field in `extractedData` as an empty string instead of omitting the key; treating that as "nothing to write" avoids both a spurious blank value and a pointless `contact.updated` dispatch.
- Gap-filling only within what it does write: never overwrites an already-stored non-blank value.
- Calls `ContactDisplayNameSync.apply(contact)` after a change, so writing `firstName`/`lastName` keeps `displayName` in sync.

Called from `AiAgentInvocationService.runPipeline` with the values `ExtractedDataValidator` accepted, before any decision branching.

We need it so AI-extracted data flows onto the contact record the moment the AI captures it — not gated behind a human approving a draft — without ever clobbering a value someone already explicitly set, and without polluting the contact with keys the workspace never asked the agent to extract.

### `AgentWorkflowContext`

Source: [`AgentWorkflowContext.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/AgentWorkflowContext.java)

Package-private static builder in the `agent` package. `build(reply, confidence, extractedData, extractionFields)` returns the workflow variable map seeded when the AI agent triggers a workflow run — called with `accumulatedExtractedData` (merged across turns while a draft sits un-actioned; see `AiAgentInvocationService.mergeWithPendingDraft`), not just the triggering turn's own extraction.

Always includes `agent.reply` (empty string if null) and `agent.confidence` (omitted if null). For `extractedData`, only a key matching a configured `extractionFields` key becomes an `agent.data.<key>` variable — same "known keys only" filter as `ContactCustomFieldWriter`, applied independently since a workflow variable and a persisted contact field are separate concerns.

We need it to stop the LLM's free-form `extractedData` output from leaking an unconfigured or hallucinated key into a workflow's variable namespace.

### `AiAgentInvocationCleanupScheduler`

Source: [`AiAgentInvocationCleanupScheduler.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/AiAgentInvocationCleanupScheduler.java)

Hourly `@Scheduled` job that deletes invocation logs older than `relayflow.agent.invocation-log-retention-days` (default 90, configured via `AGENT_INVOCATION_LOG_RETENTION_DAYS`).

We need it to prevent the invocation log table from growing without bound.

### `PublishedWorkflowMappings`

Source: [`PublishedWorkflowMappings.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/PublishedWorkflowMappings.java)

`filter(workspaceId, workflowMappings)` keeps only the mappings whose workflow is published, with one query for the workspace's published workflow IDs and none when there are no mappings. Used by `AiAgentContextAssembler` (the routing block in the system prompt) and `AiAgentInvocationService` (checking suggested `trigger_workflow` actions).

We need it so the agent is never offered, and can never start, a workflow that isn't published.

### LLM Abstraction

#### `LlmClient`

Source: [`LlmClient.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/llm/LlmClient.java)

Wraps one installed `ChatModelProvider` plugin. `complete(AgentLlmRequest)` appends `LlmPrompts.buildFormatInstruction` to the system prompt, picks the model (the request's own, otherwise the workspace's model it was built with, otherwise Redis `modelKey(providerId)`, otherwise null, which the official plugins reject), sends a `ChatRequest`, and parses the reply with `AgentLlmResponseParser`. Any exception from the plugin becomes a failed `AgentLlmResponse`. `provider()` returns the plugin's ID, or null when no installed chat model plugin is chosen, in which case every call fails.

`modelKey(providerId)` is `platform:llm:<id>:model`, with the ID lowercased and `_` replaced by `-` — `platform:llm:anthropic:model`, `platform:llm:openai-compatible:model`.

#### `AgentLlmRequest`

Source: [`AgentLlmRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/llm/AgentLlmRequest.java)

Record: `systemPrompt`, `messages: List<LlmMessage>`, `model` (nullable — overrides Redis default when set).

#### `LlmMessage`

Source: [`LlmMessage.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/llm/LlmMessage.java)

Record: `role` (`"user"` / `"assistant"`), `content`. Factory methods: `LlmMessage.user(content)`, `LlmMessage.assistant(content)`.

#### `AgentLlmResponse`

Source: [`AgentLlmResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/llm/AgentLlmResponse.java)

Record: `reply`, `confidence` (`"high"`, `"low"`, or `null`), `suggestedActions`, `escalate`, `needsClarification`, `extractedData` (`Map<String, String>`, may be empty), `failed`.

`failed` distinguishes an LLM call that actually errored (network, auth, a non-2xx status, an unparseable body — `AgentLlmResponseParser.failure()`) from a normal response the model happened to leave empty. `AiAgentInvocationService.runPipeline` checks it first, before anything else, and escalates rather than drafting or sending — otherwise a failed call's empty `reply` would flow straight through to `sendOutbound` under `AUTO_SEND`, silently sending a blank message to the customer.

#### `LlmPrompts`

Source: [`LlmPrompts.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/llm/LlmPrompts.java)

Package-private class holding `buildFormatInstruction(extractionFields)`, which `LlmClient` appends to the assembled system prompt. Covers the required JSON response shape and guidance for `confidence`, `escalate` (the customer asks for a person, in any words or language, or the agent can't help — the reply is sent first, so it should say a team member will reply; a reply that says a person will take over must set it) and `needsClarification` (the reply asks the customer to explain), plus — when `extractionFields` is non-empty — a `# DATA EXTRACTION` section listing each field's key/description (a field with a `validationHook` is marked so the model always includes the customer's answer — converted to the expected format when the meaning is clear, such as words to digits, otherwise exactly as sent — and the hook decides whether it's valid; a field with `askIfMissing` false is marked "include it only if the customer mentions it — never ask for it, not even before triggering a workflow") and two directives: never repeat the literal text of a `<context>...</context>` block (see `AiAgentContextAssembler`) in the reply, and before finalizing, check the customer's latest message against the "Still missing" fields inside that block — a field the customer just answered must be included in `extractedData` even if the reply already treats it as resolved. When asking for a field, the model may only ask for one listed as "Still missing", one at a time.

#### `LlmPlatformConfigService`

Source: [`LlmPlatformConfigService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/llm/LlmPlatformConfigService.java)

`getActiveProvider()` reads the platform's chat model plugin ID from Redis `platform:llm:provider`, uppercased with `-` read as `_`, or empty when the key isn't set. `OPENAI`, `GROQ`, `OLLAMA`, and `OPENROUTER` are read as `OPENAI_COMPATIBLE`. `getConfigValue(key, default)` is a Redis read with a fallback, also used by `LlmClient` for model keys.

#### `LlmClientFactory`

Source: [`LlmClientFactory.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/llm/LlmClientFactory.java)

`getClient(settings, agentProvider)` returns an `LlmClient` for the first installed plugin of: the agent's own `llmProvider`, the workspace's `llmProvider`, then `instanceProvider()`, with the workspace's model for that plugin. A choice whose plugin isn't installed logs a warning and falls through. `instanceProvider()` is the plugin named in Redis when installed, otherwise none, so with nothing chosen the client has no provider and every call fails. Settings and Redis changes take effect on the next call.

### AI Agent Domain Records

Source:

- [`AiAgentInvocationStatus.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/domain/AiAgentInvocationStatus.java)
- [`AutonomyCeiling.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/domain/AutonomyCeiling.java)
- [`ExtractionField.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/domain/ExtractionField.java)
- [`ExtractionValidation.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/domain/ExtractionValidation.java)
- [`KnowledgeEntry.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/domain/KnowledgeEntry.java)
- [`RejectedExtraction.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/domain/RejectedExtraction.java)
- [`WorkflowMapping.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/domain/WorkflowMapping.java)
- [`AgentLlmResponseParser.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/llm/AgentLlmResponseParser.java)

- `AutonomyCeiling`: `DRAFT_ONLY` or `AUTO_SEND` — the most an agent may do on its own.
- `AiAgentInvocationStatus`: `RUNNING`, `CLARIFYING`, `ESCALATED`, `DRAFTED`, `SENT`, `FAILED` — the outcome stored on `AiAgentInvocationLog`.
- `KnowledgeEntry`: one `question`/`answer` pair in an agent's knowledge base.
- `WorkflowMapping`: `workflowId`, `name`, and the `triggerDescription` the LLM sees.
- `ExtractionField`: `key`, `description`, and an optional `validationHook`.
- `ExtractionValidation`: the result of `ExtractedDataValidator` — `acceptedData` plus `rejections`; `correctionInstruction(draftReply)` builds the prompt for the correction rewrite.
- `RejectedExtraction`: one rejected value (`key`, `value`, `reason`); `conversionRequest()` builds the prompt that asks the LLM to convert it, and `toSnapshot()` its invocation-log form.

`AgentLlmResponseParser` (package-private, in `agent.llm`) turns the LLM's raw JSON into an `AgentLlmResponse`: it strips Markdown code fences, reads `extractedData` as a string map (empty when absent or not an object), and returns a failed response on malformed JSON.

We need these as the typed shapes behind the agent's JSONB configuration and decision pipeline.

### AI Agent DTO Records

Source:

- [`AiAgentConfigurationResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/dto/AiAgentConfigurationResponse.java)
- [`ChannelAiAgentAssignmentResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/dto/ChannelAiAgentAssignmentResponse.java)
- [`ConversationAiDraftResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/dto/ConversationAiDraftResponse.java)
- [`SendAiDraftRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/dto/SendAiDraftRequest.java)
- [`SetChannelAiAgentConfigurationRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/dto/SetChannelAiAgentConfigurationRequest.java)
- [`UpdateAiAgentConfigurationRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/dto/UpdateAiAgentConfigurationRequest.java)

- `AiAgentConfigurationResponse`: full config including `isDefault`, `llmProvider`, `name`, and all JSONB fields. No `channelAccountId` — that relationship now lives on `ChannelAccount`, not the config.
- `UpdateAiAgentConfigurationRequest`: partial update record (`name`, `enabled`, `autonomyCeiling`, `llmProvider`, `instructions`, `handoffMessage`, and the JSONB list fields); compact constructor normalizes null lists to empty. A null `handoffMessage` keeps the current one; a blank one resets it to the default.
- `SetChannelAiAgentConfigurationRequest`: `{ configurationId }` — body for `PUT .../ai-agent-config`; null clears the channel's assignment.
- `ChannelAiAgentAssignmentResponse`: `{ configurationId }` — null means the channel has no explicit assignment.
- `ConversationAiDraftResponse`: draft fields including `proposedReply`, `suggestedActions`, and `extractedData`.
- `SendAiDraftRequest`: optional `{ text }` body for `POST /send` — when set, replaces the draft's `proposedReply` as the sent message text.

### AI Agent Repositories

Source:

- [`AiAgentConfigurationRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/repository/AiAgentConfigurationRepository.java)
- [`AiAgentInvocationLogRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/repository/AiAgentInvocationLogRepository.java)
- [`ConversationAiDraftRepository.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/agent/repository/ConversationAiDraftRepository.java)

- `AiAgentConfigurationRepository`: `findByWorkspace` (oldest first), `findInWorkspace`, `findDefault`, `clearDefault(workspaceId)` (`@Modifying` — unsets `is_default` for every config in the workspace, called before flagging a new default), `deleteByWorkspace`.
- `AiAgentInvocationLogRepository`: `findForConversationWithStatus`, `existsActiveForConversation`, `findLatestForConversationBetween` (the latest log started in a time range, for the previous turn), `deleteByStartedAtBefore` (`@Modifying` cleanup query), `deleteByWorkspace`.
- `ConversationAiDraftRepository`: `findByConversation`, `deleteByConversation`, `deleteByConversations`, `deleteByWorkspace`.
- A channel's own assignment is read directly off `ChannelAccount` via `ChannelAccountRepository.findAiAgentConfiguration(channelAccountId)`, not through `AiAgentConfigurationRepository`.

## Plugins

Chat model, transcription, and storage providers are plugins: JARs in the plugin directory, found with Java's `ServiceLoader`. The official plugins ship in the API image under `/app/plugins/official`; see [`docs/plugins.md`](plugins.md) for writing one.

### Plugin API

The `relayflow-plugin-api` module in `packages/plugin-api`. Plugins compile against it with `provided` scope; the API ships it.

#### `PluginProvider`

Source: [`PluginProvider.java`](../packages/plugin-api/src/main/java/io/odunlamizo/relayflow/plugin/PluginProvider.java)

Base interface: `id()` (stored in settings and Redis, unique per provider type), `displayName()`, `initialize(ProviderSettings)`, called once at startup, and `configurationProblem()`, what the provider is missing, such as an unset environment variable (empty by default).

#### `ProviderSettings`

Source: [`ProviderSettings.java`](../packages/plugin-api/src/main/java/io/odunlamizo/relayflow/plugin/ProviderSettings.java)

`get(name)` returns a setting, such as an environment variable, as an `Optional`.

#### `ProviderException`

Source: [`ProviderException.java`](../packages/plugin-api/src/main/java/io/odunlamizo/relayflow/plugin/ProviderException.java)

Unchecked exception a provider throws when a call fails.

#### `ChatModelProvider`

Source: [`ChatModelProvider.java`](../packages/plugin-api/src/main/java/io/odunlamizo/relayflow/plugin/ChatModelProvider.java)

`complete(ChatRequest)` returns the model's reply text. `LlmClient` adds RelayFlow's JSON format instruction to the system prompt and parses the reply.

#### `ChatRequest` And `ChatMessage`

Source:

- [`ChatRequest.java`](../packages/plugin-api/src/main/java/io/odunlamizo/relayflow/plugin/ChatRequest.java)
- [`ChatMessage.java`](../packages/plugin-api/src/main/java/io/odunlamizo/relayflow/plugin/ChatMessage.java)

`ChatRequest`: `systemPrompt`, `messages`, and `model` (null means the provider's default). `ChatMessage`: `role` (`user` or `assistant`) and `content`.

#### `TranscriptionProvider`

Source: [`TranscriptionProvider.java`](../packages/plugin-api/src/main/java/io/odunlamizo/relayflow/plugin/TranscriptionProvider.java)

`transcribe(TranscriptionRequest)` returns the audio's text.

#### `TranscriptionRequest`

Source: [`TranscriptionRequest.java`](../packages/plugin-api/src/main/java/io/odunlamizo/relayflow/plugin/TranscriptionRequest.java)

`audio` bytes, `mimeType`, and `model` (null means the provider's default).

#### `StorageProvider`

Source: [`StorageProvider.java`](../packages/plugin-api/src/main/java/io/odunlamizo/relayflow/plugin/StorageProvider.java)

`store(StorageRequest)` saves a file and returns its key; `load(key)` returns the file's bytes.

#### `StorageRequest`

Source: [`StorageRequest.java`](../packages/plugin-api/src/main/java/io/odunlamizo/relayflow/plugin/StorageRequest.java)

`workspaceId`, `contentType`, and `content`.

### Plugin Registry

#### `PluginRegistry`

Source: [`PluginRegistry.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/pluginregistry/PluginRegistry.java)

Loads every `ChatModelProvider`, `TranscriptionProvider`, and `StorageProvider` at startup from JARs anywhere under `relayflow.plugins.directory` (`RELAYFLOW_PLUGINS_DIRECTORY`, default `plugins`) and from the API's own classpath, then calls each provider's `initialize`. Each JAR found is logged as `Plugin JAR checksum` with its path under the plugins directory and its SHA-256. A provider that fails to load or initialize is logged and skipped, and one that loads with a configuration problem logs `Plugin provider isn't configured`; two providers of one type with the same ID stop startup. Exposes the providers sorted by display name and `find*Provider(id)` lookups. `configurationProblem(provider)` calls the provider's check and treats an exception from it as a problem too.

#### `EnvironmentProviderSettings`

Source: [`EnvironmentProviderSettings.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/pluginregistry/EnvironmentProviderSettings.java)

`ProviderSettings` backed by Spring's `Environment`, so providers read environment variables and application properties.

### Official Plugins

#### `AnthropicChatModelProvider`

Source: [`AnthropicChatModelProvider.java`](../plugins/anthropic/src/main/java/io/odunlamizo/relayflow/plugins/anthropic/AnthropicChatModelProvider.java)

ID `ANTHROPIC`. Calls Anthropic's Messages API (`/v1/messages`) with `ANTHROPIC_API_KEY`, the system prompt as the top-level `system` field, and `max_tokens: 4096`, and returns `content[0].text`. The model is required. A missing `ANTHROPIC_API_KEY` is its configuration problem, and a call without a key or model throws without sending anything. `ANTHROPIC_BASE_URL` overrides `https://api.anthropic.com`.

#### `OpenAiCompatibleChatModelProvider`

Source: [`OpenAiCompatibleChatModelProvider.java`](../plugins/openai-compatible/src/main/java/io/odunlamizo/relayflow/plugins/openaicompatible/OpenAiCompatibleChatModelProvider.java)

ID `OPENAI_COMPATIBLE`. POSTs to `{OPENAI_COMPATIBLE_BASE_URL}/chat/completions` (OpenAI, Groq, OpenRouter, Together, DeepSeek, Mistral, Ollama, vLLM, LM Studio) with `OPENAI_COMPATIBLE_API_KEY` as a bearer token when set, the system prompt as the first message, and `response_format: json_object`; returns `choices[0].message.content`. The model is required. A missing base URL is its configuration problem, and a call without a base URL or model throws without sending anything. When the base URL's host is `openrouter.ai`, it also sends `provider.require_parameters: true`, so OpenRouter routes only to hosts that honour `response_format`; other APIs reject that field.

#### `OpenAiCompatibleTranscriptionProvider`

Source: [`OpenAiCompatibleTranscriptionProvider.java`](../plugins/openai-compatible-transcription/src/main/java/io/odunlamizo/relayflow/plugins/openaicompatibletranscription/OpenAiCompatibleTranscriptionProvider.java)

ID `OPENAI_COMPATIBLE`. Uploads the audio as multipart form data to `{base URL}/audio/transcriptions` (OpenAI, Groq, and self-hosted Whisper servers) and returns the `text` field. Reads `OPENAI_COMPATIBLE_TRANSCRIPTION_BASE_URL` and `OPENAI_COMPATIBLE_TRANSCRIPTION_API_KEY`, falling back to `OPENAI_COMPATIBLE_BASE_URL` and `OPENAI_COMPATIBLE_API_KEY`. The model is required. A missing base URL is its configuration problem, and a call without a base URL or model throws without sending anything. `fileExtension(mimeType)` names the upload so the API can tell the format.

#### `LocalDiskStorageProvider`

Source: [`LocalDiskStorageProvider.java`](../plugins/local-disk-storage/src/main/java/io/odunlamizo/relayflow/plugins/localdiskstorage/LocalDiskStorageProvider.java)

ID `LOCAL_DISK`. Writes each file to `<RELAYFLOW_STORAGE_DIRECTORY>/<workspaceId>/<random UUID>` (default `data/storage`; the API image sets `/app/data/storage`) and returns that relative path as the key. A workspace ID that isn't letters, digits, and hyphens goes to a `shared` folder, and a key that resolves outside the directory is rejected.

#### Official Plugin Tests

Source:

- [`AnthropicChatModelProviderTest.java`](../plugins/anthropic/src/test/java/io/odunlamizo/relayflow/plugins/anthropic/AnthropicChatModelProviderTest.java)
- [`OpenAiCompatibleChatModelProviderTest.java`](../plugins/openai-compatible/src/test/java/io/odunlamizo/relayflow/plugins/openaicompatible/OpenAiCompatibleChatModelProviderTest.java)
- [`OpenAiCompatibleTranscriptionProviderTest.java`](../plugins/openai-compatible-transcription/src/test/java/io/odunlamizo/relayflow/plugins/openaicompatibletranscription/OpenAiCompatibleTranscriptionProviderTest.java)
- [`LocalDiskStorageProviderTest.java`](../plugins/local-disk-storage/src/test/java/io/odunlamizo/relayflow/plugins/localdiskstorage/LocalDiskStorageProviderTest.java)

- `AnthropicChatModelProviderTest`, `OpenAiCompatibleChatModelProviderTest`, `OpenAiCompatibleTranscriptionProviderTest`: each request's URL, headers, body, and model against a local JDK `HttpServer`, plus missing settings and error statuses.
- `LocalDiskStorageProviderTest`: stored files load back, unsafe workspace IDs, and keys outside the directory.

## Voice Messages

Voice notes and audio files from Telegram and WhatsApp. The adapter saves the message right away; `VoiceMessageProcessor` then downloads, stores, and transcribes it in the background. A transcribed voice note reaches workflows and AI agents as a text message; when an Ask Question hook rejects it, `VoiceReplyConverter` tries to turn it into the expected value. One without a transcript stays in the inbox for a human, with no automatic reply.

### `InboundAudio` And `InboundAudioReceivedEvent`

Source:

- [`InboundAudio.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/audio/InboundAudio.java)
- [`InboundAudioReceivedEvent.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/audio/InboundAudioReceivedEvent.java)

`InboundAudio`: the channel's `mediaReference` (Telegram `file_id`, WhatsApp media ID), `mimeType`, and `durationSeconds`. `InboundAudioReceivedEvent`: the saved message's ID, the media reference, and `opensConversation` — whether the message opened or reopened its conversation, which decides between `ConversationOpenedEvent` and `ConversationMessageReceivedEvent` once it's transcribed.

### `ChannelMediaDownloader`

Source: [`ChannelMediaDownloader.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/audio/ChannelMediaDownloader.java)

Per-channel interface: `provider()` and `download(channelAccount, mediaReference)`. Implemented by `TelegramMediaDownloader` and `WhatsAppMediaDownloader`.

### `AudioProviderResolver`

Source: [`AudioProviderResolver.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/audio/AudioProviderResolver.java)

Picks the storage and transcription plugins. `activeStorageProvider(settings)` and `activeTranscriptionProvider(settings)` use the workspace's choice when its plugin is installed, otherwise the instance's. `instanceStorageProvider()` and `instanceTranscriptionProvider()` are the plugin named in Redis `platform:storage:provider` or `platform:transcription:provider` (case-insensitive, `-` read as `_`) when it's installed, otherwise none. Nothing is used until it's chosen. `transcriptionModel(settings, providerId)` is the workspace's model, otherwise `instanceTranscriptionModel(providerId)`, which reads `platform:transcription:<id>:model`, for example `platform:transcription:openai-compatible:model`. `storageProvider(id)` looks up the plugin that holds a saved recording.

### `VoiceMessageProcessor`

Source: [`VoiceMessageProcessor.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/audio/VoiceMessageProcessor.java)

`@Async` listener for `InboundAudioReceivedEvent` after the inbound transaction commits. Downloads the audio through the channel's `ChannelMediaDownloader` (up to 25 MB, the upload limit of OpenAI's transcription API), stores it with the workspace's active storage plugin, and transcribes it with the workspace's active transcription plugin; each step's failure is logged and the rest continue. It then saves the transcript as the message's `text`, the storage key, and the `TranscriptionStatus`, publishes the workflow event when there's a transcript, and broadcasts `message.created` so the inbox refreshes.

### `MessageAudioController` And `MessageAudioService`

Source:

- [`MessageAudioController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/audio/MessageAudioController.java)
- [`MessageAudioService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/audio/MessageAudioService.java)

`GET /conversations/{conversationId}/messages/{messageId}/audio?workspaceId=` requires workspace membership and returns the stored recording with its MIME type and `Cache-Control: no-store`. 404 when the message has no stored audio or its storage plugin isn't installed.

## Provider Settings

Each workspace can choose its chat model, transcription, and storage plugins and their models. Anything it leaves unset uses the instance's choice from Redis, and then the installed plugins.

### `ProviderSettingsController`

Source: [`ProviderSettingsController.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/providersettings/ProviderSettingsController.java)

- `GET /workspaces/{workspaceId}/provider-settings`: any workspace member — `ProviderSettingsResponse`.
- `PUT /workspaces/{workspaceId}/provider-settings`: manager only — saves an `UpdateProviderSettingsRequest` and returns the new `ProviderSettingsResponse`.

### `ProviderSettingsService`

Source: [`ProviderSettingsService.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/providersettings/ProviderSettingsService.java)

`getSettings(workspace)` lists, for each provider type, the workspace's choice, the plugin the instance would use (`LlmClientFactory.instanceProvider()`, `AudioProviderResolver.instanceTranscriptionProvider()`, `instanceStorageProvider()`), and the installed plugins with the workspace's and the instance's model. `updateSettings(workspace, request)` replaces `Workspace.providerSettings`. A blank provider means the instance's, and blank models are dropped. A provider whose plugin isn't installed is a 400, unless it's the one already saved, so an administrator can still save other changes after a plugin is removed.

### Provider Settings DTO Records

Source:

- [`ProviderOptionResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/providersettings/dto/ProviderOptionResponse.java)
- [`ProviderSettingsResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/providersettings/dto/ProviderSettingsResponse.java)
- [`ProviderTypeSettingsResponse.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/providersettings/dto/ProviderTypeSettingsResponse.java)
- [`UpdateProviderSettingsRequest.java`](../apps/api/src/main/java/io/odunlamizo/relayflow/providersettings/dto/UpdateProviderSettingsRequest.java)

- `ProviderSettingsResponse`: `chatModel`, `transcription`, and `storage`, each a `ProviderTypeSettingsResponse`.
- `ProviderTypeSettingsResponse`: `selected` (the workspace's plugin ID, or null), `instanceDefault` (the plugin the instance would use, or null), and `providers`.
- `ProviderOptionResponse`: one installed plugin — `id`, `displayName`, `configurationProblem` (null when it's ready), `model` (the workspace's), and `instanceModel` (from Redis). Both models are null for storage, or when unset.
- `UpdateProviderSettingsRequest`: `llmProvider`, `llmModels`, `transcriptionProvider`, `transcriptionModels`, `storageProvider`. IDs are at most 40 characters, models at most 200, and each map holds at most 20 entries.

## AI Agent Frontend Components

### `AiAgentPanel`

Source: [`apps/web/src/components/settings/AiAgentPanel.tsx`](../apps/web/src/components/settings/AiAgentPanel.tsx)

Settings panel under `#ai-agent` in `SettingsShell`. Manages a flat list of named, reusable AI agent configs for the workspace (`useAiAgentConfigurations`) — not scoped to any one channel; a channel's *assignment* to one of these configs is configured separately, in `ChannelsList`.

A row of `AgentTab`s (one per config, showing a "Default" pill on the workspace's current default) sits above the form, plus a dashed "New agent" tab. Selecting a tab shows `ExistingAgentSection` for that config; selecting "New agent" (or having zero configs yet) shows `NewAgentSection`.

- `NewAgentSection` renders `AiAgentForm` against a blank config (`blankConfiguration`) and calls `useCreateAiAgentConfiguration` on save.
- `ExistingAgentSection` renders `AiAgentForm` against the selected config and calls `useUpdateAiAgentConfiguration`. Its `extraAction` slot holds "Set as default" (`useSetDefaultAiAgentConfiguration`, hidden once already default) and a "Delete" button with a `ConfirmModal` (`useDeleteAiAgentConfiguration`, hidden when it's the workspace's only config — `canDelete = configurations.length > 1`).

Both sections render the shared `AiAgentForm`, whose sections are:

- Enable toggle.
- Autonomy radio: `DRAFT_ONLY` (agent drafts for human review) / `AUTO_SEND` (agent sends directly when confident).
- LLM Provider: a row of pill buttons, one per installed chat model plugin from `useProviderSettings`, marked `(not configured)` when it reports a `configurationProblem`, plus a `(not installed)` pill when the agent's saved provider has no plugin. A note appears when no chat model plugin is installed, or when the agent follows the workspace and neither the workspace nor the instance has chosen one. There's no separate "Workspace default" pill. The workspace's chat model provider, or the instance's when the workspace hasn't chosen one, gets a `· Workspace default` suffix on its own pill; clicking that pill sets `llmProvider` to `null` (follow the workspace), clicking any other pill pins the agent to it explicitly. Models are chosen in `ProvidersPanel`, not here.
- Instructions textarea pre-filled with a skeleton template when empty.
- Knowledge base: list of `{question, answer}` pairs. An answer can include `{{sources.NAME.field}}` from a knowledge source; one that does shows `KnowledgeAnswerPreview`. The answer has a `KnowledgeSourcePicker` that inserts a source's field, such as `{{sources.rates.usd}}`, at the cursor.
- Escalation keywords: tag-style list.
- Handoff message: textarea for `handoffMessage`, with the default as its placeholder; saved blank, it resets to the default.
- Workflow mappings: workflow dropdown + trigger description rows.
- Data extraction: list of `{key, description, validationHook}` extraction fields. Only a key on this list is ever exposed as an `agent.data.<key>` workflow variable or considered for contact persistence — see `AgentWorkflowContext` and `ContactCustomFieldWriter`. Each field has a hook picker (built-in and custom hooks from `useBuiltInHooks` / `useHooks`, "Unavailable hook" if the saved one is gone), validated by `ExtractedDataValidator`.

`AiAgentForm` takes `onSave`/`isSaving`/`extraAction` as props rather than owning a mutation itself, so the same form works for both creating a new config and updating an existing one. Follows the `GeneralPanel` save-button pattern (disabled until the form differs from the loaded config).

We need it so managers can define multiple agent personas (e.g. a sales agent and a support agent), each with its own routing, escalation behavior, and LLM provider, then pick a default and assign specific channels to specific agents from `ChannelsList`.

### `AiDraftBanner`

Source: [`apps/web/src/components/inbox/AiDraftBanner.tsx`](../apps/web/src/components/inbox/AiDraftBanner.tsx)

Banner rendered above the `MessageComposer` in `MessageThread` when `useConversationAiDraft` returns data.

It detects whether the draft carries a `trigger_workflow:<id>` entry in `suggestedActions` and renders one of two modes:

**Draft mode** (no workflow action):
- **Send** — calls `useSendAiDraft` with no override text.
- **Edit** — calls `onEdit(draft.proposedReply)` to pre-fill the composer. Does *not* discard the draft — the draft stays alive so a subsequent send from the composer still routes through `sendDraft` (see `MessageComposer`) instead of the normal human-message send path.
- **Discard** — calls `useDiscardAiDraft`.

**Workflow suggestion mode** (`trigger_workflow:` present):
- Header reads "AI workflow suggestion".
- Body names the actual workflow(s) via `useWorkflows(workspaceId)`, resolving each `workflowId` to its `WorkflowDefinition.name` (falls back to "a workflow" if not found yet), e.g. "The AI suggests running Loan Workflow to handle this conversation."
- One **Run `<workflow name>`** button per suggested workflow ID — calls `useTriggerWorkflowFromDraft(workspaceId, conversationId)`'s mutation with the workflow ID.
- **Discard** — calls `useDiscardAiDraft`.

Button row uses `flex-wrap` for mobile responsiveness. All buttons disabled while any mutation is pending.

We need it so agents can send AI replies, trigger AI-suggested workflows, or discard — all from the inbox without leaving the conversation.

### `RunWorkflowMenu`

Source: [`apps/web/src/components/inbox/RunWorkflowMenu.tsx`](../apps/web/src/components/inbox/RunWorkflowMenu.tsx)

"Run workflow" button in the conversation header. Opens a `PopoverMenu` of the AI agent's published workflows, each with its trigger description, and runs the one picked. Renders nothing when there are none. A refused run shows the API's message next to the button.

We need it so a person can start the right workflow when the AI agent can't.

### `RunWorkflowMenu.test.tsx`

Source: [`apps/web/src/components/inbox/RunWorkflowMenu.test.tsx`](../apps/web/src/components/inbox/RunWorkflowMenu.test.tsx)

Covers rendering nothing without workflows and running the picked one.

## `apps/marketing`

Source:

- [`apps/marketing/src/app/layout.tsx`](../apps/marketing/src/app/layout.tsx)
- [`apps/marketing/src/app/page.tsx`](../apps/marketing/src/app/page.tsx)

A static marketing site — no server, no database, no backend of any kind. Built with Next.js's
static export (`output: "export"` in `next.config.mjs`) and deployed to GitHub Pages by
`.github/workflows/deploy-pages.yml` on every push to `main` that touches this app.

Four pages: `page.tsx` (the landing page, linking to the GitHub repo and to the self-hosting
docs), `app/docs/self-hosting/page.tsx` (the public setup guide), `app/docs/public-api/page.tsx`
(the public API reference), and `app/changelog/page.tsx` (release notes).

We need it so RelayFlow has a public-facing site describing the product and pointing visitors at
the repo and the self-hosting docs, with zero infrastructure of its own to operate.

### `deployment-artifacts.ts` And The Self-Hosting Docs Page

Source:

- [`apps/marketing/src/app/docs/self-hosting/page.tsx`](../apps/marketing/src/app/docs/self-hosting/page.tsx)
- [`apps/marketing/src/lib/deployment-artifacts.ts`](../apps/marketing/src/lib/deployment-artifacts.ts)

`app/docs/self-hosting/page.tsx` embeds the real `docker-compose.yml`, `.env.example`, and
Caddyfile from the repo root, read by `deployment-artifacts.ts` **at build time** (`readFileSync`
against `../../` from the app's working directory) rather than copy-pasted — so the docs page
can never drift from the actual deployment files. `docker-compose.yml`'s content is additionally
filtered down to just the `prod`-profile services before embedding, since the full file also has
local-dev-only services that aren't relevant to a self-hosted operator.

We need this because a setup guide that quietly drifts from the files it tells you to copy is
worse than no guide at all.

Exports: `dockerComposeYml` (prod-profile services only), `environmentExample`, and `caddyfile`.

### Changelog Page And `changelog.ts`

Source:

- [`apps/marketing/src/app/changelog/page.tsx`](../apps/marketing/src/app/changelog/page.tsx)
- [`apps/marketing/src/lib/changelog.test.ts`](../apps/marketing/src/lib/changelog.test.ts)
- [`apps/marketing/src/lib/changelog.ts`](../apps/marketing/src/lib/changelog.ts)

`app/changelog/page.tsx` (`ChangelogPage`) renders every release from `changelog.ts`, newest first.

- `CHANGELOG_RELEASES`: one entry per release — `version` (must match a git tag), `date` (the day the tag was cut), and `changes` grouped as `added`, `changed`, `fixed`, `removed`.
- `CHANGE_CATEGORY_ORDER`, `CHANGE_CATEGORY_LABELS`: the order and headings of those groups.
- `formatReleaseDate(date)`: formats an ISO date in UTC, so it never shifts a day.

`changelog.test.ts` checks semantic versions and ISO dates, newest-first order with no duplicates, at least one change per release, and the date formatting.

We need it so users can see what changed in each release they upgrade to.

### Public API Docs Page And `public-api.ts`

Source:

- [`apps/marketing/src/app/docs/public-api/page.tsx`](../apps/marketing/src/app/docs/public-api/page.tsx)
- [`apps/marketing/src/components/ApiEndpointCard.tsx`](../apps/marketing/src/components/ApiEndpointCard.tsx)
- [`apps/marketing/src/lib/public-api.test.ts`](../apps/marketing/src/lib/public-api.test.ts)
- [`apps/marketing/src/lib/public-api.ts`](../apps/marketing/src/lib/public-api.ts)

`app/docs/public-api/page.tsx` (`PublicApiDocsPage`) is the reference for `/public/v1`, built from `packages/contracts/openapi.yaml` **at build time**, so it lists exactly what the contract does. It has quick facts (base URL, `X-Api-Key`, rate limit), a sticky endpoint list on large screens, one card per endpoint, and an error table built from the `Problem` schema's `code` values, with each code's status and meaning in `ERROR_CODE_DETAILS`.

- `loadPublicApiReference()`: reads the contract from the repo root and calls `buildPublicApiReference(document)`, which keeps paths under `PUBLIC_API_PREFIX` and groups them as Conversations, Messages (paths with `/messages`), Contacts, and Broadcasts, in that order; any other first path segment becomes its own group after those.
- Each `ApiEndpoint` has an `id` from its `operationId` (`publicCreateBroadcast` → `public-create-broadcast`, used as the card's anchor), its parameters and request body fields as `ApiField`s from `fieldsFor` (nested fields as `recipients[].variables`, up to three levels, with length and item limits in the description), request and response examples from `exampleFor`, its error responses with the `code`s in their examples, and a `curl` command from `curlFor` against `EXAMPLE_API_BASE_URL`.
- `exampleFor` uses a schema's `example`, then the first `enum` value, then builds arrays and objects from their parts; `allOf` parts are merged. Leftover scalars are a fixed UUID or date-time, `0`, `false`, `null` for a nullable plain string, or `"string"`. Adding an `example` in the contract is how an example on the page is improved.
- `ApiEndpointCard` (`ApiEndpointCard.tsx`) renders one endpoint: `MethodBadge`, the path, the summary and description, parameter and body tables, errors, and the request and response in dark `CopyableCodeBlock`s. `InlineCode` turns `` `text` `` in descriptions into code.

`public-api.test.ts` checks grouping, endpoint details, nested fields, examples and the `curl` command against a small sample contract, and that the real contract loads with the broadcast endpoints.

`.github/workflows/deploy-pages.yml` also runs when `packages/contracts/openapi.yaml` changes, so the page follows the contract.

We need it so integrators can find every public endpoint with working examples, without the reference drifting from the API.

### Marketing Components

Source:

- [`apps/marketing/src/components/CopyableCodeBlock.tsx`](../apps/marketing/src/components/CopyableCodeBlock.tsx)
- [`apps/marketing/src/components/CtaButton.tsx`](../apps/marketing/src/components/CtaButton.tsx)
- [`apps/marketing/src/components/Footer.tsx`](../apps/marketing/src/components/Footer.tsx)
- [`apps/marketing/src/components/SiteHeader.tsx`](../apps/marketing/src/components/SiteHeader.tsx)

- `CtaButton`: a link styled as one of three button variants (`nav`, `hero`, `cta`).
- `CopyableCodeBlock`: a filename header, a copy button, and the file's contents; used for the embedded deployment files and, with `tone="dark"`, the API reference's requests and responses.
- `SiteHeader`: the sticky top navigation on every page — logo, API, Docs and Changelog links (the current page is highlighted, matched with `usePathname`), a GitHub icon (`GitHubMark`), and Get started. Below `md` the links move into a menu opened by a button and closed by a link tap or Escape. `wide` matches the API reference's wider layout.
- `Footer`: links to the API docs, the self-hosting docs, the changelog, and the GitHub repo.

We need them so the four pages share their navigation, buttons, code blocks, and footer.
