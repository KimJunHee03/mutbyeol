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

alter table login_logs enable row level security;
