create table public.documents (
    id uuid primary key default gen_random_uuid(),
    owner_id uuid not null references auth.users (id) on delete cascade,
    title text not null check (length(btrim(title)) between 1 and 160),
    page_count integer not null check (page_count between 1 and 100),
    created_at timestamptz not null default now(),
    unique (id, owner_id)
);

create table sikap_private.document_chunks (
    id uuid primary key default gen_random_uuid(),
    document_id uuid not null,
    owner_id uuid not null,
    page_number integer not null check (page_number between 1 and 100),
    chunk_index integer not null check (chunk_index >= 0),
    content text not null check (length(btrim(content)) between 1 and 4000),
    search_vector tsvector generated always as (to_tsvector('simple'::regconfig, content)) stored,
    foreign key (document_id, owner_id) references public.documents (id, owner_id) on delete cascade,
    unique (document_id, chunk_index)
);

create index documents_owner_idx on public.documents (owner_id);
create index document_chunks_search_idx on sikap_private.document_chunks using gin (search_vector);
alter table public.documents enable row level security;
alter table sikap_private.document_chunks enable row level security;
revoke all on public.documents, sikap_private.document_chunks from public, anon, authenticated;
grant select, delete on public.documents to authenticated;

create policy documents_read on public.documents
    for select to authenticated using (owner_id = (select auth.uid()));
create policy documents_delete on public.documents
    for delete to authenticated using (owner_id = (select auth.uid()));

create function public.search_document_chunks(p_document_id uuid, p_query text)
returns table (chunk_id uuid, page_number integer, content text)
language sql
stable
security definer
set search_path = ''
as $$
    select chunk.id, chunk.page_number, chunk.content
    from sikap_private.document_chunks as chunk
    join public.documents as document on document.id = chunk.document_id and document.owner_id = chunk.owner_id
    cross join lateral (
        select websearch_to_tsquery('simple'::regconfig, left(p_query, 400)) as query
    ) as search
    where document.id = p_document_id
      and document.owner_id = (select auth.uid())
      and length(btrim(p_query)) between 1 and 400
      and chunk.page_number <= document.page_count
      and chunk.search_vector @@ search.query
    order by ts_rank_cd(chunk.search_vector, search.query) desc, chunk.chunk_index, chunk.id
    limit 8
$$;

revoke all on function public.search_document_chunks(uuid, text) from public, anon, authenticated;
grant execute on function public.search_document_chunks(uuid, text) to authenticated;
