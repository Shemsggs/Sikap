package com.sikap.reviewer.domain

enum class CaseKind { Concept, Principle, Action }
enum class CaseSource { Assessment, Standards }

enum class ClassroomRound(val prefix: String) {
    Assessment("profed-assessment-v1:"),
    Inclusion("profed-inclusion-v1:");

    val questions get() = ClassroomCase.entries.filter { it.round == this }
}

enum class ClassroomCase(
    override val key: String,
    val round: ClassroomRound,
    val kind: CaseKind,
    override val correctOption: Int,
    val source: CaseSource,
    val subject: StudySubject,
) : PracticeQuestion {
    Use("case-use-v1", ClassroomRound.Assessment, CaseKind.Concept, 1, CaseSource.Assessment, StudySubject.Assessment),
    Scale("case-scale-v1", ClassroomRound.Assessment, CaseKind.Principle, 3, CaseSource.Standards, StudySubject.Assessment),
    Decimals("case-decimals-v1", ClassroomRound.Assessment, CaseKind.Action, 0, CaseSource.Assessment, StudySubject.Assessment),
    Criteria("case-criteria-v1", ClassroomRound.Assessment, CaseKind.Concept, 2, CaseSource.Assessment, StudySubject.Assessment),
    Writing("case-writing-v1", ClassroomRound.Assessment, CaseKind.Action, 1, CaseSource.Standards, StudySubject.Assessment),
    Journal("case-journal-v1", ClassroomRound.Assessment, CaseKind.Principle, 0, CaseSource.Assessment, StudySubject.Assessment),
    Units("case-units-v1", ClassroomRound.Assessment, CaseKind.Action, 3, CaseSource.Assessment, StudySubject.Assessment),
    Rubric("case-rubric-v1", ClassroomRound.Assessment, CaseKind.Concept, 2, CaseSource.Assessment, StudySubject.Assessment),
    Portfolio("case-portfolio-v1", ClassroomRound.Assessment, CaseKind.Principle, 1, CaseSource.Standards, StudySubject.Assessment),
    Transfer("case-transfer-v1", ClassroomRound.Assessment, CaseKind.Action, 3, CaseSource.Assessment, StudySubject.Assessment),
    Alignment("case-alignment-v1", ClassroomRound.Inclusion, CaseKind.Concept, 2, CaseSource.Standards, StudySubject.Curriculum),
    Voices("case-voices-v1", ClassroomRound.Inclusion, CaseKind.Principle, 0, CaseSource.Standards, StudySubject.Learning),
    Map("case-map-v1", ClassroomRound.Inclusion, CaseKind.Action, 3, CaseSource.Standards, StudySubject.Learning),
    Support("case-support-v1", ClassroomRound.Inclusion, CaseKind.Concept, 1, CaseSource.Standards, StudySubject.Learning),
    Group("case-group-v1", ClassroomRound.Inclusion, CaseKind.Action, 2, CaseSource.Standards, StudySubject.Learning),
    Context("case-context-v1", ClassroomRound.Inclusion, CaseKind.Principle, 3, CaseSource.Standards, StudySubject.Curriculum),
    Language("case-language-v1", ClassroomRound.Inclusion, CaseKind.Action, 0, CaseSource.Standards, StudySubject.Learning),
    Readiness("case-readiness-v1", ClassroomRound.Inclusion, CaseKind.Concept, 1, CaseSource.Standards, StudySubject.Learning),
    Sequence("case-sequence-v1", ClassroomRound.Inclusion, CaseKind.Principle, 2, CaseSource.Standards, StudySubject.Curriculum),
    Access("case-access-v1", ClassroomRound.Inclusion, CaseKind.Action, 0, CaseSource.Standards, StudySubject.Curriculum);

    // Offline drafts have no verified publication path.
    val reviewStatus get() = ReviewStatus.Pending
    enum class ReviewStatus { Pending }
}

data class RoundProgress(val round: ClassroomRound, val runId: String? = null, val answers: List<Int> = emptyList()) {
    val complete get() = answers.size == round.questions.size
    val correct get() = round.questions.zip(answers).count { (question, answer) -> question.isCorrect(answer) }
}
