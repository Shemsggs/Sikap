create function public.get_my_study_profile()
returns table (profile_key text, version_key text, target_date date, daily_minutes smallint)
language sql stable security invoker set search_path = ''
as $$
    select exam.profile_key, version.version_key, prefs.target_date, prefs.daily_minutes
    from public.study_preferences as prefs
    join public.exam_profiles as exam on exam.id = prefs.active_profile_id
    join public.curriculum_versions as version on version.id = exam.curriculum_version_id
    where prefs.user_id = (select auth.uid())
$$;

create function public.save_my_study_profile(
    p_profile_key text, p_version_key text, p_target_date date, p_daily_minutes smallint
)
returns void language plpgsql security invoker set search_path = ''
as $$
declare
    actor uuid := (select auth.uid());
    exam_id uuid;
begin
    if actor is null then raise exception 'Sign-in required' using errcode = '42501'; end if;
    select exam.id into exam_id
    from public.exam_profiles as exam
    join public.curriculum_versions as version on version.id = exam.curriculum_version_id
    where exam.profile_key = p_profile_key and version.version_key = p_version_key;
    if exam_id is null then raise exception 'Unknown study profile' using errcode = '22023'; end if;
    insert into public.study_preferences (user_id, active_profile_id, target_date, daily_minutes)
    values (actor, exam_id, p_target_date, p_daily_minutes)
    on conflict (user_id) do update set
        active_profile_id = excluded.active_profile_id,
        target_date = excluded.target_date,
        daily_minutes = excluded.daily_minutes;
end;
$$;

revoke all on function public.get_my_study_profile(), public.save_my_study_profile(text, text, date, smallint)
    from public, anon, authenticated;
grant execute on function public.get_my_study_profile(), public.save_my_study_profile(text, text, date, smallint)
    to authenticated;
