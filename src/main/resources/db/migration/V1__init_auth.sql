create table users
(
    id bigint generated always as identity primary key,
    email          varchar(255) unique not null,
    name           varchar(100)        not null,
    phone          varchar(30),
    password_hash  varchar(255),
    role           varchar(30)         not null,
    status         varchar(30)         not null default 'ACTIVE',
    enabled        boolean                      default false,
    last_login_at  timestamp,
    deleted_at     timestamp,
    deleted_by     bigint,
    deleted_reason varchar(255),
    created_at     timestamp           not null default now(),
    updated_at     timestamp           not null default now()
);

create table whitelist_invite
(
    id bigint generated always as identity primary key,
    email      varchar(255)        not null,
    name       varchar(100)        not null,
    phone      varchar(30),
    role       varchar(30)         not null,
    token      varchar(120) unique not null,
    expires_at timestamp           not null,
    used_at    timestamp,
    created_at timestamp           not null default now()
);

create table user_blacklist
(
    id bigint generated always as identity primary key,
    user_id    bigint references users (id),
    email      varchar(255),
    reason     varchar(255) not null,
    created_by bigint       not null,
    created_at timestamp    not null default now(),
    expires_at timestamp,
    revoked_at timestamp,
    revoked_by bigint
);
create index idx_user_blacklist_email on user_blacklist (email);
