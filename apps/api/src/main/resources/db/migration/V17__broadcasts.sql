create table broadcasts (
    id            uuid primary key default gen_random_uuid(),
    workspace_id  uuid not null references workspaces(id),
    message       text not null,
    reference     varchar(200),
    status        varchar(20) not null,
    created_at    timestamptz not null default now(),
    completed_at  timestamptz,
    constraint uq_broadcast_reference unique (workspace_id, reference)
);

create index idx_broadcasts_workspace_id on broadcasts(workspace_id, created_at desc);

create table broadcast_recipients (
    id               uuid primary key default gen_random_uuid(),
    broadcast_id     uuid not null references broadcasts(id) on delete cascade,
    position         integer not null,
    conversation_id  uuid,
    contact_id       uuid,
    text             text,
    status           varchar(20) not null,
    error            text,
    message_id       uuid,
    sent_at          timestamptz
);

create index idx_broadcast_recipients_broadcast_id on broadcast_recipients(broadcast_id, position);

create index idx_broadcast_recipients_pending on broadcast_recipients(broadcast_id, position)
    where status = 'PENDING';
