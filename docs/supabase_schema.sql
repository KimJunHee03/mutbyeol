create table if not exists members (
    member_id bigserial primary key,
    email varchar(255) not null unique,
    username varchar(50) not null unique,
    password_hash varchar(255) not null,
    display_name varchar(50) not null,
    profile_message varchar(120),
    profile_image_url text,
    account_status varchar(20) not null default 'ACTIVE',
    admin_role varchar(20) not null default 'USER',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint members_account_status_check check (account_status in ('ACTIVE', 'SUSPENDED', 'BLOCKED')),
    constraint members_admin_role_check check (admin_role in ('USER', 'OPERATOR', 'ADMIN'))
);

create table if not exists rooms (
    room_id bigserial primary key,
    room_code varchar(12) not null unique,
    owner_member_id bigint not null references members(member_id) on delete cascade,
    title varchar(100) not null,
    description text,
    place_name varchar(120),
    place_address varchar(255),
    status varchar(20) not null default 'COORDINATING',
    confirmed_at timestamptz,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint rooms_status_check check (status in ('COORDINATING', 'CONFIRMED', 'COMPLETED', 'CANCELLED'))
);

create table if not exists room_participants (
    participant_id bigserial primary key,
    room_id bigint not null references rooms(room_id) on delete cascade,
    member_id bigint references members(member_id) on delete set null,
    guest_name varchar(50),
    role varchar(20) not null default 'MEMBER',
    joined_at timestamptz not null default now(),
    constraint room_participants_role_check check (role in ('OWNER', 'MEMBER', 'GUEST')),
    constraint room_participants_member_or_guest_check check (member_id is not null or guest_name is not null)
);

create table if not exists schedule_candidates (
    candidate_id bigserial primary key,
    room_id bigint not null references rooms(room_id) on delete cascade,
    start_at timestamptz not null,
    end_at timestamptz not null,
    created_by bigint references members(member_id) on delete set null,
    created_at timestamptz not null default now(),
    constraint schedule_candidates_time_check check (end_at > start_at)
);

create table if not exists participant_available_times (
    available_id bigserial primary key,
    candidate_id bigint not null references schedule_candidates(candidate_id) on delete cascade,
    participant_id bigint not null references room_participants(participant_id) on delete cascade,
    is_available boolean not null default true,
    created_at timestamptz not null default now(),
    unique (candidate_id, participant_id)
);

create table if not exists memory_records (
    record_id bigserial primary key,
    room_id bigint not null references rooms(room_id) on delete cascade,
    writer_member_id bigint references members(member_id) on delete set null,
    emotion varchar(30),
    memo text,
    image_url text,
    video_url text,
    recorded_at timestamptz not null default now()
);

create table if not exists room_delete_votes (
    vote_id bigserial primary key,
    room_id bigint not null references rooms(room_id) on delete cascade,
    member_id bigint not null references members(member_id) on delete cascade,
    vote varchar(10) not null,
    voted_at timestamptz not null default now(),
    constraint room_delete_votes_vote_check check (vote in ('AGREE', 'DISAGREE')),
    unique (room_id, member_id)
);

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

create index if not exists idx_rooms_owner_member_id on rooms(owner_member_id);
create index if not exists idx_room_participants_room_id on room_participants(room_id);
create index if not exists idx_room_participants_member_id on room_participants(member_id);
create index if not exists idx_schedule_candidates_room_id on schedule_candidates(room_id);
create index if not exists idx_memory_records_room_id on memory_records(room_id);
create index if not exists idx_room_delete_votes_room_id on room_delete_votes(room_id);
create index if not exists idx_login_logs_member_id on login_logs(member_id);
create index if not exists idx_login_logs_created_at on login_logs(created_at desc);
create index if not exists idx_login_logs_ip_address on login_logs(ip_address);

alter table login_logs enable row level security;

alter table members add column if not exists profile_image_url text;
alter table members add column if not exists account_status varchar(20) not null default 'ACTIVE';
alter table members add column if not exists admin_role varchar(20) not null default 'USER';
update members set account_status = 'ACTIVE' where account_status is null;
update members set admin_role = 'USER' where admin_role is null;
