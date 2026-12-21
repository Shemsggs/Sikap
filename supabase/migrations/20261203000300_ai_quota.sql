create table sikap_private.ai_requests (
    user_id uuid not null references auth.users (id) on delete cascade,
    request_id uuid not null,
    requested_at timestamptz not null default now(),
    primary key (user_id, request_id)
);

create index ai_requests_user_time_idx
    on sikap_private.ai_requests (user_id, requested_at);
alter table sikap_private.ai_requests enable row level security;
revoke all on sikap_private.ai_requests from public, anon, authenticated;

create function public.claim_ai_chat(
    p_user_id uuid,
    p_request_id uuid,
    p_daily_limit integer,
    p_monthly_limit integer
)
returns text
language plpgsql
security definer
set search_path = ''
as $$
declare
    day_start timestamptz := date_trunc('day', transaction_timestamp(), 'UTC');
    month_start timestamptz := date_trunc('month', transaction_timestamp(), 'UTC');
    used_today bigint;
    used_this_month bigint;
begin
    if p_user_id is null or p_request_id is null or
        p_daily_limit is null or p_monthly_limit is null or
        p_daily_limit < 1 or p_monthly_limit < p_daily_limit then
        raise exception 'Invalid quota configuration' using errcode = '22023';
    end if;

    perform pg_advisory_xact_lock(hashtextextended('ai-chat:' || p_user_id::text, 0));

    if exists (
        select 1 from sikap_private.ai_requests
        where user_id = p_user_id and request_id = p_request_id
    ) then
        return 'duplicate';
    end if;

    select count(*) filter (where requested_at >= day_start), count(*)
      into used_today, used_this_month
      from sikap_private.ai_requests
      where user_id = p_user_id and requested_at >= month_start;

    if used_today >= p_daily_limit or used_this_month >= p_monthly_limit then
        return 'limited';
    end if;

    insert into sikap_private.ai_requests (user_id, request_id) values (p_user_id, p_request_id);
    return 'accepted';
end;
$$;

revoke all on function public.claim_ai_chat(uuid, uuid, integer, integer)
    from public, anon, authenticated;
grant execute on function public.claim_ai_chat(uuid, uuid, integer, integer) to service_role;
