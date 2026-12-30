alter table users add column system_owner boolean not null default false;

-- The owner of the oldest workspace, else the oldest account.
update users
set system_owner = true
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

create unique index users_system_owner_key on users (system_owner) where system_owner;

-- Other owners become admins of their workspaces.
update workspace_members m
set role = 'ADMIN'
from users u
where u.id = m.user_id and not u.system_owner and m.role = 'OWNER';

insert into workspace_members (workspace_id, user_id, role)
select w.id, u.id, 'OWNER'
from workspaces w
join users u on u.system_owner
where w.deleted_at is null
on conflict (workspace_id, user_id) do update set role = 'OWNER', deleted_at = null;
