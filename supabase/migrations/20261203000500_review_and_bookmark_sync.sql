create table sikap_private.user_roles (
    user_id uuid not null references auth.users (id) on delete cascade,
    role_name text not null check (role_name in ('reviewer', 'admin')),
    primary key (user_id, role_name)
);

create table sikap_private.question_approvals (
    question_id uuid not null references public.verified_questions (id) on delete cascade,
    reviewer_id uuid not null references auth.users (id) on delete cascade,
    digest bytea not null,
    reviewed_at timestamptz not null default now(),
    primary key (question_id, reviewer_id, digest)
);

alter table sikap_private.user_roles enable row level security;
alter table sikap_private.question_approvals enable row level security;
revoke all on sikap_private.user_roles, sikap_private.question_approvals from public, anon, authenticated;

create function sikap_private.question_digest(p_question_id uuid)
returns bytea
language sql
stable
set search_path = ''
as $$
    select sha256(convert_to((to_jsonb(question) - 'published_at' || to_jsonb(answer))::text, 'UTF8'))
    from public.verified_questions as question
    join sikap_private.answer_keys as answer on answer.question_version_id = question.id
    where question.id = p_question_id
$$;

create function sikap_private.guard_answer_key()
returns trigger
language plpgsql
set search_path = ''
as $$
declare
    target_id uuid := case when tg_op = 'INSERT' then new.question_version_id else old.question_version_id end;
    publication timestamptz;
begin
    if tg_op = 'UPDATE' and old.question_version_id <> new.question_version_id then
        raise exception 'Cannot reassign an answer key';
    end if;
    select published_at into publication from public.verified_questions
        where id = target_id for update;
    if publication is not null then
        raise exception 'Published answer keys are immutable';
    end if;
    if tg_op = 'DELETE' then return old; end if;
    return new;
end;
$$;

create trigger immutable_published_answer_keys before insert or update or delete
on sikap_private.answer_keys for each row execute function sikap_private.guard_answer_key();

create function public.approve_question(p_question_id uuid)
returns void
language plpgsql
security definer
set search_path = ''
as $$
declare
    actor uuid := (select auth.uid());
    snapshot bytea;
begin
    if not exists (select 1 from sikap_private.user_roles where user_id = actor and role_name = 'reviewer') then
        raise exception 'Reviewer role required' using errcode = '42501';
    end if;
    perform 1 from public.verified_questions
        where id = p_question_id and published_at is null for update;
    if not found then raise exception 'Draft question not found' using errcode = '22023'; end if;
    snapshot := sikap_private.question_digest(p_question_id);
    if snapshot is null then raise exception 'Draft answer key required' using errcode = '22023'; end if;
    insert into sikap_private.question_approvals (question_id, reviewer_id, digest)
        values (p_question_id, actor, snapshot) on conflict do nothing;
end;
$$;

create function public.publish_question(p_question_id uuid)
returns void
language plpgsql
security definer
set search_path = ''
as $$
declare
    actor uuid := (select auth.uid());
    candidate public.verified_questions;
    answer sikap_private.answer_keys;
begin
    if not exists (select 1 from sikap_private.user_roles where user_id = actor and role_name = 'admin') then
        raise exception 'Admin role required' using errcode = '42501';
    end if;
    select * into candidate from public.verified_questions
        where id = p_question_id and published_at is null for update;
    if not found then raise exception 'Draft question not found' using errcode = '22023'; end if;
    select * into answer from sikap_private.answer_keys where question_version_id = p_question_id;
    if answer.question_version_id is null
      or (select count(distinct lower(btrim(option_text))) from unnest(candidate.options) option_text
          where length(btrim(option_text)) between 1 and 500) <> 4
      or (select count(*) from unnest(answer.option_rationales) rationale
          where length(btrim(rationale)) between 1 and 2000) <> 4 then
        raise exception 'Four distinct options and four rationales are required' using errcode = '22023';
    end if;
    if not exists (
        select 1 from sikap_private.question_approvals as approval
        where approval.question_id = p_question_id and approval.reviewer_id <> actor
          and approval.digest = sikap_private.question_digest(p_question_id)
    ) then
        raise exception 'Independent approval of this draft version is required' using errcode = '42501';
    end if;
    update public.verified_questions set published_at = transaction_timestamp() where id = p_question_id;
end;
$$;

revoke all on function public.approve_question(uuid), public.publish_question(uuid) from public, anon, authenticated;
grant execute on function public.approve_question(uuid), public.publish_question(uuid) to authenticated;

create sequence sikap_private.bookmark_change_sequence;
create table public.bookmark_states (
    user_id uuid not null references auth.users (id) on delete cascade,
    question_key uuid not null,
    active boolean not null,
    change_sequence bigint not null,
    primary key (user_id, question_key)
);
create index bookmark_pull_idx on public.bookmark_states (user_id, change_sequence);
alter table public.bookmark_states enable row level security;
revoke all on public.bookmark_states from public, anon, authenticated;
grant select on public.bookmark_states to authenticated;
create policy bookmark_read on public.bookmark_states
    for select to authenticated using (user_id = (select auth.uid()));

create table sikap_private.bookmark_operations (
    user_id uuid not null references auth.users (id) on delete cascade,
    operation_id uuid not null,
    question_key uuid not null,
    active boolean not null,
    change_sequence bigint not null,
    primary key (user_id, operation_id)
);
alter table sikap_private.bookmark_operations enable row level security;
revoke all on sikap_private.bookmark_operations from public, anon, authenticated;

create function public.apply_bookmark(p_operation_id uuid, p_question_key uuid, p_active boolean)
returns bigint
language plpgsql
security definer
set search_path = ''
as $$
declare
    actor uuid := (select auth.uid());
    saved sikap_private.bookmark_operations;
    next_change bigint;
begin
    if actor is null then raise exception 'Authentication required' using errcode = '42501'; end if;
    if p_operation_id is null or p_question_key is null or p_active is null then
        raise exception 'Invalid bookmark operation' using errcode = '22023';
    end if;
    perform pg_advisory_xact_lock(hashtextextended('bookmarks:' || actor::text, 0));

    select * into saved from sikap_private.bookmark_operations
      where user_id = actor and operation_id = p_operation_id;
    if found then
        if saved.question_key <> p_question_key or saved.active <> p_active then
            raise exception 'Operation ID has a different payload' using errcode = '23505';
        end if;
        return saved.change_sequence;
    end if;

    if not exists (
        select 1 from public.verified_questions
        where question_key = p_question_key and published_at <= transaction_timestamp()
    ) then raise exception 'Published question not found' using errcode = '22023'; end if;

    next_change := nextval('sikap_private.bookmark_change_sequence'::regclass);
    insert into public.bookmark_states (user_id, question_key, active, change_sequence)
        values (actor, p_question_key, p_active, next_change)
        on conflict (user_id, question_key) do update
            set active = excluded.active, change_sequence = excluded.change_sequence;
    insert into sikap_private.bookmark_operations (user_id, operation_id, question_key, active, change_sequence)
        values (actor, p_operation_id, p_question_key, p_active, next_change);
    return next_change;
end;
$$;

revoke all on function public.apply_bookmark(uuid, uuid, boolean) from public, anon, authenticated;
grant execute on function public.apply_bookmark(uuid, uuid, boolean) to authenticated;
