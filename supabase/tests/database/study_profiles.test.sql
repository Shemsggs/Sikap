begin;
create extension if not exists pgtap with schema extensions;
set local search_path = public, extensions;
select plan(7);

insert into auth.users (id, email) values
    ('00000000-0000-4000-8000-000000000001', 'alice@example.test'),
    ('00000000-0000-4000-8000-000000000002', 'bob@example.test');

insert into public.profiles (id, display_name) values
    ('00000000-0000-4000-8000-000000000001', 'Alice'),
    ('00000000-0000-4000-8000-000000000002', 'Bob');

insert into public.study_preferences (user_id, active_profile_id, daily_minutes)
select id, (select id from public.exam_profiles where profile_key = 'beed'), 30
from auth.users where email in ('alice@example.test', 'bob@example.test');

set local role anon;
select ok(exists(select from public.exam_profiles where specialization_code = 'sne'),
    'Guests can read the published curriculum catalog');
select throws_ok('select * from public.study_preferences', '42501', null,
    'Guests cannot read personal study preferences');

reset role;
set local role authenticated;
set local request.jwt.claim.sub = '00000000-0000-4000-8000-000000000001';
select is((select display_name from public.profiles), 'Alice', 'Account sees only its own profile');
select is((select count(*) from public.study_preferences), 1::bigint,
    'Account sees only its own study preferences');
with attempted as (
    update public.study_preferences set daily_minutes = 60
    where user_id = '00000000-0000-4000-8000-000000000002' returning user_id
)
select is(
    (select count(*) from attempted),
    0::bigint,
    'Account cannot update another account'
);
select throws_ok(
    $$insert into public.profiles (id, display_name)
      values ('00000000-0000-4000-8000-000000000002', 'Impersonated')
      on conflict (id) do update set display_name = excluded.display_name$$,
    '42501', null, 'Account cannot upsert another account'
);
select throws_ok(
    $q$update public.exam_profiles set degree_code = 'altered'$q$,
    '42501', null, 'Account cannot change published curriculum'
);

select * from finish();
rollback;
