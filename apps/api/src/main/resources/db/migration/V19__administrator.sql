alter table users add column administrator boolean not null default false;

update users
set administrator = true
where id = (
    select u.id
    from users u
    left join workspace_members m
        on m.user_id = u.id and m.role = 'OWNER' and m.deleted_at is null
    left join workspaces w on w.id = m.workspace_id and w.deleted_at is null
    where u.deleted_at is null
    order by w.created_at nulls last, u.created_at, u.id
    limit 1
);

create unique index users_administrator_key on users (administrator) where administrator;

update workspace_members m
set role = case when u.administrator then 'ADMINISTRATOR' else 'MANAGER' end
from users u
where u.id = m.user_id and m.role = 'OWNER';

alter table workspace_members alter column role drop default;

insert into workspace_members (workspace_id, user_id, role)
select w.id, u.id, 'ADMINISTRATOR'
from workspaces w
join users u on u.administrator
where w.deleted_at is null
on conflict (workspace_id, user_id) do update set role = 'ADMINISTRATOR', deleted_at = null;
