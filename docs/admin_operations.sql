alter table members
    add column if not exists account_status varchar(20) not null default 'ACTIVE';

alter table members
    add column if not exists admin_role varchar(20) not null default 'USER';

update members set account_status = 'ACTIVE' where account_status is null;
update members set admin_role = 'USER' where admin_role is null;

create table if not exists login_logs (
    login_log_id bigserial primary key,
    member_id bigint references members(member_id) on delete set null,
    login_identifier varchar(255),
    success boolean not null,
    failure_reason varchar(50),
    ip_address varchar(64),
    user_agent varchar(512),
    created_at timestamptz not null default now()
);

create index if not exists idx_login_logs_member_id on login_logs(member_id);
create index if not exists idx_login_logs_created_at on login_logs(created_at desc);
create index if not exists idx_login_logs_ip_address on login_logs(ip_address);

create table if not exists admin_action_logs (
    admin_action_log_id bigserial primary key,
    actor_member_id bigint references members(member_id) on delete set null,
    action varchar(80) not null,
    target_type varchar(40),
    target_id varchar(80),
    result varchar(20),
    ip_address varchar(64),
    user_agent varchar(512),
    created_at timestamptz not null default now()
);

create index if not exists idx_admin_action_logs_actor on admin_action_logs(actor_member_id);
create index if not exists idx_admin_action_logs_created_at on admin_action_logs(created_at desc);
