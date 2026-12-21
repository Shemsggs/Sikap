create table public.curriculum_versions (
    id uuid primary key default gen_random_uuid(),
    version_key text not null unique,
    source_url text not null check (source_url like 'https://%'),
    first_exam_session date not null,
    created_at timestamptz not null default now()
);

create table public.exam_profiles (
    id uuid primary key default gen_random_uuid(),
    curriculum_version_id uuid not null references public.curriculum_versions (id),
    profile_key text not null,
    exam_level text not null check (exam_level in ('elementary', 'secondary')),
    degree_code text not null,
    specialization_code text,
    unique (curriculum_version_id, profile_key)
);

create table public.profiles (
    id uuid primary key references auth.users (id) on delete cascade,
    display_name text check (length(btrim(display_name)) between 1 and 80),
    created_at timestamptz not null default now()
);

create table public.study_preferences (
    user_id uuid primary key references auth.users (id) on delete cascade,
    active_profile_id uuid not null references public.exam_profiles (id),
    target_date date,
    daily_minutes smallint not null check (daily_minutes between 5 and 240)
);

alter table public.curriculum_versions enable row level security;
alter table public.exam_profiles enable row level security;
alter table public.profiles enable row level security;
alter table public.study_preferences enable row level security;

revoke all on public.curriculum_versions, public.exam_profiles, public.profiles,
    public.study_preferences from anon, authenticated;
grant select on public.curriculum_versions, public.exam_profiles to anon, authenticated;
grant select, insert, update on public.profiles, public.study_preferences to authenticated;

create policy curriculum_catalog on public.curriculum_versions
    for select to anon, authenticated using (true);
create policy exam_profile_catalog on public.exam_profiles
    for select to anon, authenticated using (true);

create policy profiles_read on public.profiles
    for select to authenticated using (id = (select auth.uid()));
create policy profiles_insert on public.profiles
    for insert to authenticated with check (id = (select auth.uid()));
create policy profiles_update on public.profiles
    for update to authenticated using (id = (select auth.uid()))
    with check (id = (select auth.uid()));

create policy study_preferences_read on public.study_preferences
    for select to authenticated using (user_id = (select auth.uid()));
create policy study_preferences_insert on public.study_preferences
    for insert to authenticated with check (user_id = (select auth.uid()));
create policy study_preferences_update on public.study_preferences
    for update to authenticated using (user_id = (select auth.uid()))
    with check (user_id = (select auth.uid()));

insert into public.curriculum_versions (version_key, source_url, first_exam_session)
values (
    'prc-2053a-2025',
    'https://www.prc.gov.ph/prc-resolution-no-2053a-s-2025',
    date '2025-09-21'
);

insert into public.exam_profiles (
    curriculum_version_id, profile_key, exam_level, degree_code, specialization_code
)
select version.id, profile.*
from public.curriculum_versions as version
cross join (values
    ('beed', 'elementary', 'BEEd', null),
    ('beced', 'elementary', 'BECEd', 'ece'),
    ('bsned', 'elementary', 'BSNEd', 'sne'),
    ('beed-legacy-ece', 'elementary', 'BEEd (legacy)', 'ece'),
    ('beed-legacy-sne', 'elementary', 'BEEd (legacy)', 'sne'),
    ('bsed-english', 'secondary', 'BSEd', 'english'),
    ('bsed-filipino', 'secondary', 'BSEd', 'filipino'),
    ('bsed-math', 'secondary', 'BSEd', 'mathematics'),
    ('bsed-science', 'secondary', 'BSEd', 'science'),
    ('bsed-social-studies', 'secondary', 'BSEd', 'social-studies'),
    ('bsed-values', 'secondary', 'BSEd', 'values-education'),
    ('bped', 'secondary', 'BPEd', 'physical-education'),
    ('bcaed', 'secondary', 'BCAEd', 'culture-and-arts'),
    ('mapeh-legacy-pe', 'secondary', 'BSEd MAPEH (legacy)', 'physical-education'),
    ('mapeh-legacy-cae', 'secondary', 'BSEd MAPEH (legacy)', 'culture-and-arts'),
    ('btled-afa', 'secondary', 'BTLEd', 'agriculture-and-fishery'),
    ('btled-he', 'secondary', 'BTLEd', 'home-economics'),
    ('btled-ict', 'secondary', 'BTLEd', 'ict'),
    ('btled-ia', 'secondary', 'BTLEd', 'industrial-arts'),
    ('btvted', 'secondary', 'BTVTEd', 'tvted')
) as profile (profile_key, exam_level, degree_code, specialization_code)
where version.version_key = 'prc-2053a-2025';
