---
name: sikap-development
description: Implement or review SIKAP native Android features when working on its Kotlin, Compose, Room, Supabase, the NVIDIA API, curriculum, reviewer content, synchronization, or security. Follow repository AGENTS.md and the approved blueprint; work one approved milestone at a time.
---
# Workflow
1. Read root AGENTS.md and the approved planning documents. Inspect existing code, migrations and tests before proposing changes.
2. Confirm milestone acceptance criteria and identify affected layers. If planning only, do not write application code.
3. Implement a vertical slice with domain rules independent of Android and network frameworks. Use Compose, ViewModel/StateFlow, repository interfaces, Room and Supabase; use Hilt for injection.
4. Keep published curriculum and question versions immutable. Never invent official examination weights, dates or coverage. Require source and effective date for each profile. Support Elementary and Secondary including applicable ECE and SNE profiles.
5. Route AI through authenticated Edge Functions. Validate quotas atomically, apply owner-scoped retrieval before constructing prompts, treat retrieved content as untrusted, validate citations and structured results. Keep NVIDIA API keys and Supabase service-role keys in backend secrets.
6. Keep unreviewed AI questions separate from verified content and verified mastery. Require human review before publishing. Never imply PRC endorsement or passing guarantees.
7. Use online-first server authority and Room cache. Queue allowed offline writes with idempotency keys; preserve tombstones and user isolation. Do not expose mock answer keys before submission.
8. Add unit, integration, authorization and UI tests as relevant; test loading, empty, failure and offline states. Run available Gradle and backend checks; report failures honestly.
9. Update documentation and milestone checklist; summarize changed files, tests actually run, assumptions and remaining risks. Do not deploy or publish without authorization.
