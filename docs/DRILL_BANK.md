# Offline practice bank v1

Study → Lessons by subject offers 25 short lessons with 20 questions each. The original 12 samples remain separate. General Education has 18 sets across ten areas. Elementary Professional Education has seven across five areas. Set sizes and difficulty labels are editorial estimates. This selection does not reproduce exam allocations or represent complete coverage of the outcomes. Secondary Professional Education and specializations remain open.

Each lesson uses the background reading listed for its set below. Include the English and Filipino lesson text in educator review alongside the item CSV. Review my answers reads the latest locally recorded choice per item. Its subject filter uses the same lesson membership as whole-subject practice. Reading an answer does not write to Room. A repeated set has a new run ID.

## Draft mapping

The learning outcome numbers use PDF pages 4–5 and 7–9 of the [2025 TOS](https://www.prc.gov.ph/sites/default/files/2025-11%20published%20PROFESSIONAL%20TEACHERS.pdf). These are proposed associations. For instance, the Rizal dates support background knowledge before analysis of his influence. The field journal categories are teaching examples. PPST provides context for reflection. The cited institutions have not assessed the drills.

| Set ID | Focus | Suggested outcome | Background reading |
| --- | --- | --- | --- |
| clauses | English • Sentence structure | GenEd 1.1 | [Purdue OWL](https://owl.purdue.edu/owl/graduate_writing/introduction_to_writing/documents/revising-and-editing/sentence-structure-activity.pdf) |
| english | English • Sentence purpose | GenEd 1.1 | [DepEd • Mga Uri ng Teksto](https://lrmds.deped.gov.ph/detail/26043) |
| purpose | Filipino • Uri ng teksto | GenEd 2.2 | [DepEd • Mga Uri ng Teksto](https://lrmds.deped.gov.ph/detail/26043) |
| grammar | Filipino • Bahagi ng pananalita | GenEd 2.1 | [DepEd • Bahagi ng Pananalita](https://lrmds.deped.gov.ph/detail/2129) |
| evidence | Philippine history • Reading records | GenEd 3.1 | [Library of Congress](https://lcweb2.loc.gov/static/programs/teachers/getting-started-with-primary-sources/documents/Analyzing_Manuscripts.pdf) |
| rizal | Rizal • Life and works | GenEd 4.1 | [NHCP • José Rizal](https://philhistoricsites.nhcp.gov.ph/registry_database/jose-rizal-1861-1896-7/) |
| needs | Global issues • Basic needs | GenEd 5.1 | [UN • Sustainable Development Goals](https://sdgs.un.org/goals) |
| planet | Global issues • Environment | GenEd 5.2 | [UN • Sustainable Development Goals](https://sdgs.un.org/goals) |
| art | Art appreciation • Visual elements | GenEd 6.1 | [National Gallery of Art](https://www.nga.gov/educational-resources/elements-art) |
| speed | Science • Average speed | GenEd 7.1 | [OpenStax • Physics §2](https://openstax.org/books/physics/pages/2-key-equations) |
| density | Science • Density | GenEd 7.1 | [OpenStax • Chemistry §1.4](https://openstax.org/books/chemistry-2e/pages/1-4-measurements) |
| discount | Math • Discounts | GenEd 8.2 | [OpenStax • Elementary Algebra §3](https://openstax.org/books/elementary-algebra/pages/3-key-concepts) |
| unitcost | Math • Unit rates | GenEd 8.2 | [OpenStax • Elementary Algebra §3](https://openstax.org/books/elementary-algebra/pages/3-key-concepts) |
| area | Math • Area | GenEd 8.1 | [OpenStax • Elementary Algebra §3](https://openstax.org/books/elementary-algebra/pages/3-key-concepts) |
| fence | Math • Perimeter | GenEd 8.2 | [OpenStax • Elementary Algebra §3](https://openstax.org/books/elementary-algebra/pages/3-key-concepts) |
| equation | Math • Linear equations | GenEd 8.1 | [OpenStax • Elementary Algebra §3](https://openstax.org/books/elementary-algebra/pages/3-key-concepts) |
| ethics | Ethics • Moral reasoning | GenEd 9.2 | [OpenStax • Ethics §9.4](https://openstax.org/books/introduction-philosophy/pages/9-4-virtue-ethics) and [care ethics](https://openstax.org/books/introduction-philosophy/pages/9-6-feminist-theories-of-ethics) |
| memory | Understanding the self • Memory | GenEd 10.1 | [OpenStax • Psychology §8.1](https://openstax.org/books/psychology-2e/pages/8-1-how-memory-functions) |
| profession | Teaching profession • PPST | Elementary ProfEd A 2.1 | [DepEd • PPST](https://tec.deped.gov.ph/wp-content/uploads/2020/09/Philippine-Professional-Standards-for-Teachers.pdf) |
| planning | Curriculum • Lesson design | Elementary ProfEd B 2.2 | [DepEd • DO 42, s. 2016](https://www.deped.gov.ph/wp-content/uploads/2016/06/DO_s2016_042.pdf) |
| learning | Learners • Behavior and consequences | Elementary ProfEd C 1.1 | [OpenStax • Psychology §6.3](https://openstax.org/books/psychology-2e/pages/6-3-operant-conditioning) |
| mean | Assessment • Mean | Elementary ProfEd D 1.5 | [OpenStax • Statistics §2.5](https://openstax.org/books/introductory-statistics-2e/pages/2-5-measures-of-the-center-of-the-data) |
| median | Assessment • Median | Elementary ProfEd D 1.5 | [OpenStax • Statistics §2.5](https://openstax.org/books/introductory-statistics-2e/pages/2-5-measures-of-the-center-of-the-data) |
| target | Assessment • Missing score | Elementary ProfEd D 1.5 | [OpenStax • Statistics §2.5](https://openstax.org/books/introductory-statistics-2e/pages/2-5-measures-of-the-center-of-the-data) |
| field | Field study • Observation journal | Elementary ProfEd E 1.1 | [DepEd • PPST](https://tec.deped.gov.ph/wp-content/uploads/2020/09/Philippine-Professional-Standards-for-Teachers.pdf) |

## Editorial workflow

The 15 classification sets contain 20 clues each, grouped by four possible concepts with five clues per concept. They share one explanation per concept. Ten calculation sets use 20 input combinations per formula. They include worked substitutions. Some prompts test the same fact from several angles. English and Filipino interfaces retain the target language in language exercises.

1. Generate a fresh review copy with the debug instrumentation runner using `-e exportDrills true -e class com.sikap.reviewer.DrillResourcesTest`. The CSV in the debug app cache is named `drills-v1.csv`. Save the review copy separately before editing. The runner overwrites the cache copy.
2. Match the set ID with the reading above. Check the stem, answer, distractors, rationale, translation and difficulty. Flag ambiguous items, near duplicates, unsupported claims and unsuitable mappings in review_notes. Record approval through the server’s version-bound editorial workflow before any verified use. CSV status alone never publishes an item.
3. The keys include set, version and case index. Preserve v1 case order, category order, calculation rules and choice permutation after release. Version any changes affecting scoring. The unit tests check the numerical answers by substitution. They cannot validate educational quality.

The offline drills use existing sample history and are excluded from verified mastery. No migrations, server writes or mock answer keys are involved. To withdraw the bank, remove the bank entry point and keep support for existing session keys until sessions end. Preserve Room attempts.
