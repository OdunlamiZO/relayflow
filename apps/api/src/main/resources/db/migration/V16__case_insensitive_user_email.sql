update users set email = lower(trim(email)) where email <> lower(trim(email));

update user_identities
set provider_subject = lower(trim(provider_subject))
where provider = 'EMAIL' and provider_subject <> lower(trim(provider_subject));

alter table users drop constraint if exists users_email_key;

create unique index users_email_lower_key on users (lower(email));
