begin;
create extension if not exists pgtap with schema extensions;
set local search_path = public, extensions;
select plan(17);

insert into auth.users (id, email) values
    ('00000000-0000-4000-9000-000000000001', 'reviewer@example.test'),
    ('00000000-0000-4000-9000-000000000002', 'admin@example.test');

insert into sikap_private.user_roles (user_id, role_name) values
    ('00000000-0000-4000-9000-000000000001', 'reviewer'),
    ('00000000-0000-4000-9000-000000000002', 'admin');

insert into public.documents (id, owner_id, title, page_count)
values ('00000000-0000-4000-9000-000000000003', '00000000-0000-4000-9000-000000000001', 'Test document', 1);

insert into sikap_private.document_chunks (document_id, owner_id, page_number, chunk_index, content)
values ('00000000-0000-4000-9000-000000000003', '00000000-0000-4000-9000-000000000001', 1, 0, 'Formative assessment.');

insert into public.verified_questions (
    id, question_key, version, curriculum_version_id, subject_code, competency_code,
    language, stem, options, source_url, source_reference
)
select '00000000-0000-4000-9000-000000000004', '00000000-0000-4000-9000-000000000005',
    1, id, 'general-education', 'fixture', 'en', 'Fixture stem',
    array['A', 'B', 'C', 'D'], 'https://example.test/source', 'Page 1'
from public.curriculum_versions where version_key = 'prc-2053a-2025';

insert into sikap_private.answer_keys (question_version_id, correct_option, option_rationales)
values ('00000000-0000-4000-9000-000000000004', 0, array['A rationale', 'B rationale', 'C rationale', 'D rationale']);

set local role anon;
select is((select count(*) from public.verified_questions), 0::bigint, 'Guest cannot see a draft');
select throws_ok(
    $$select * from public.search_document_chunks('00000000-0000-4000-9000-000000000003', 'formative')$$,
    '42501', null, 'Guest cannot search private documents'
);
reset role;

set local role authenticated;
set local request.jwt.claim.sub = '00000000-0000-4000-9000-000000000002';
select is(
    (select count(*) from public.search_document_chunks('00000000-0000-4000-9000-000000000003', 'formative')),
    0::bigint, 'Another account cannot search this document'
);
select throws_ok(
    $$select public.publish_question('00000000-0000-4000-9000-000000000004')$$,
    '42501', null, 'Admin cannot publish without a review'
);
select throws_ok(
    $$select public.claim_ai_chat('00000000-0000-4000-9000-000000000001', gen_random_uuid(), 1, 2)$$,
    '42501', null, 'User cannot bypass Edge Function quota enforcement'
);

set local request.jwt.claim.sub = '00000000-0000-4000-9000-000000000001';
select is(
    (select page_number from public.search_document_chunks('00000000-0000-4000-9000-000000000003', 'formative')),
    1, 'Owner can retrieve a passage with its page number'
);
select lives_ok(
    $$select public.approve_question('00000000-0000-4000-9000-000000000004')$$,
    'Reviewer can approve a draft'
);
select throws_ok(
    $$select public.publish_question('00000000-0000-4000-9000-000000000004')$$,
    '42501', null, 'Reviewer cannot publish'
);
reset role;

update public.verified_questions set stem = 'Revised fixture stem'
where id = '00000000-0000-4000-9000-000000000004';
set local role authenticated;
set local request.jwt.claim.sub = '00000000-0000-4000-9000-000000000002';
select throws_ok(
    $$select public.publish_question('00000000-0000-4000-9000-000000000004')$$,
    '42501', null, 'Changing draft content invalidates approval'
);
set local request.jwt.claim.sub = '00000000-0000-4000-9000-000000000001';
select public.approve_question('00000000-0000-4000-9000-000000000004');
set local request.jwt.claim.sub = '00000000-0000-4000-9000-000000000002';
select lives_ok(
    $$select public.publish_question('00000000-0000-4000-9000-000000000004')$$,
    'Admin can publish independently approved content'
);

select public.apply_bookmark('00000000-0000-4000-9000-000000000006', '00000000-0000-4000-9000-000000000005', true);
select is(
    public.apply_bookmark('00000000-0000-4000-9000-000000000006', '00000000-0000-4000-9000-000000000005', true),
    (select change_sequence from public.bookmark_states),
    'Retried bookmark returns original sequence'
);
select throws_ok(
    $$select public.apply_bookmark('00000000-0000-4000-9000-000000000006', '00000000-0000-4000-9000-000000000005', false)$$,
    '23505', null, 'Retry cannot change its payload'
);
select public.apply_bookmark('00000000-0000-4000-9000-000000000007', '00000000-0000-4000-9000-000000000005', false);
select is((select active from public.bookmark_states), false, 'Bookmark deletion is a tombstone');
set local request.jwt.claim.sub = '00000000-0000-4000-9000-000000000001';
select is((select count(*) from public.bookmark_states), 0::bigint, 'Another account cannot read bookmarks');
reset role;

set local role service_role;
select is(
    public.claim_ai_chat('00000000-0000-4000-9000-000000000001', '00000000-0000-4000-9000-000000000008', 1, 2),
    'accepted', 'First AI request uses one quota slot'
);
select is(
    public.claim_ai_chat('00000000-0000-4000-9000-000000000001', '00000000-0000-4000-9000-000000000008', 1, 2),
    'duplicate', 'Same AI request cannot spend another slot'
);
select is(
    public.claim_ai_chat('00000000-0000-4000-9000-000000000001', '00000000-0000-4000-9000-000000000009', 1, 2),
    'limited', 'Different AI request cannot exceed the daily limit'
);
reset role;

select * from finish();
rollback;
