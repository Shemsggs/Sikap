create schema if not exists sikap_private;
revoke all on schema sikap_private from public, anon, authenticated;

create table public.verified_questions (
    id uuid primary key default gen_random_uuid(),
    question_key uuid not null,
    version integer not null check (version > 0),
    curriculum_version_id uuid not null references public.curriculum_versions (id),
    subject_code text not null check (subject_code in ('general-education', 'professional-education')),
    competency_code text not null check (length(btrim(competency_code)) between 1 and 120),
    language text not null check (language in ('en', 'fil')),
    stem text not null check (length(btrim(stem)) between 1 and 2000),
    options text[] not null check (array_ndims(options) = 1 and cardinality(options) = 4),
    source_url text not null check (source_url like 'https://%'),
    source_reference text not null check (length(btrim(source_reference)) between 1 and 240),
    published_at timestamptz,
    unique (question_key, version)
);

create table sikap_private.answer_keys (
    question_version_id uuid primary key references public.verified_questions (id),
    correct_option integer not null check (correct_option between 0 and 3),
    option_rationales text[] not null check (
        array_ndims(option_rationales) = 1 and cardinality(option_rationales) = 4
    )
);

alter table public.verified_questions enable row level security;
alter table sikap_private.answer_keys enable row level security;
revoke all on public.verified_questions, sikap_private.answer_keys from public, anon, authenticated;
grant select on public.verified_questions to anon, authenticated;
create policy verified_content_read on public.verified_questions
    for select to anon, authenticated using (published_at is not null and published_at <= now());

create index verified_questions_catalog_idx
    on public.verified_questions (curriculum_version_id, subject_code, language)
    where published_at is not null;

create function sikap_private.prevent_published_question_changes()
returns trigger
language plpgsql
set search_path = ''
as $$
begin
    if old.published_at is not null then
        raise exception 'Published question versions are immutable';
    end if;
    if tg_op = 'DELETE' then return old; end if;
    return new;
end;
$$;

create trigger immutable_published_questions before update or delete
on public.verified_questions for each row
execute function sikap_private.prevent_published_question_changes();
