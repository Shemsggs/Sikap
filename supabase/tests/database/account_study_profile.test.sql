begin;
create extension if not exists pgtap with schema extensions;
set local search_path = public, extensions;
select plan(7);

insert into auth.users (id, email) values
    ('00000000-0000-4000-8000-000000000101', 'study-a@example.test'),
    ('00000000-0000-4000-8000-000000000102', 'study-b@example.test');

set local role anon;
select throws_ok('select * from public.get_my_study_profile()', '42501', null, 'Guests cannot access this account endpoint');
reset role;

set local role authenticated;
set local request.jwt.claim.sub = '00000000-0000-4000-8000-000000000101';
select is((select count(*) from public.get_my_study_profile()), 0::bigint, 'New accounts start with no study profile');
select lives_ok(
    $$select public.save_my_study_profile('beced', 'prc-2053a-2025', '2027-09-01', 45::smallint)$$,
    'The account can save its own study profile'
);
select is((select profile_key from public.get_my_study_profile()), 'beced', 'Reading returns the saved exam profile');
select throws_ok(
    $$select public.save_my_study_profile('beced', 'unknown-version', null, 45::smallint)$$,
    '22023', null, 'Saving requires a known curriculum version'
);

set local request.jwt.claim.sub = '00000000-0000-4000-8000-000000000102';
select is((select count(*) from public.get_my_study_profile()), 0::bigint, 'A second account cannot read the first account profile');
select public.save_my_study_profile('bsed-math', 'prc-2053a-2025', null, 30::smallint);
set local request.jwt.claim.sub = '00000000-0000-4000-8000-000000000101';
select is((select daily_minutes from public.get_my_study_profile()), 45::smallint, 'A second account write leaves the first account untouched');
select * from finish();
rollback;
