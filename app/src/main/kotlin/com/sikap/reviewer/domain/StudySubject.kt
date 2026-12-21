package com.sikap.reviewer.domain

enum class StudySubject(val elementaryProfEd: Boolean, vararg topics: DrillSet) {
    English(false, DrillSet.Clauses, DrillSet.English),
    Filipino(false, DrillSet.Purpose, DrillSet.Grammar),
    History(false, DrillSet.Evidence),
    Rizal(false, DrillSet.Rizal),
    World(false, DrillSet.Needs, DrillSet.Planet),
    Arts(false, DrillSet.Art),
    Science(false, DrillSet.Speed, DrillSet.Density),
    Math(false, DrillSet.Discount, DrillSet.Unitcost, DrillSet.Area, DrillSet.Fence, DrillSet.Equation),
    Ethics(false, DrillSet.Ethics),
    Self(false, DrillSet.Memory),
    Teaching(true, DrillSet.Profession),
    Curriculum(true, DrillSet.Planning),
    Learning(true, DrillSet.Learning),
    Assessment(true, DrillSet.Mean, DrillSet.Median, DrillSet.Target),
    Internship(true, DrillSet.Field);

    val lessons = topics.toList()
    val questionCount get() = lessons.size * DrillSet.size
    fun questions() = lessons.flatMap { it.questions() }
}

data class ReviewAnswer(val question: PracticeQuestion, val selected: Int) {
    val correct get() = question.isCorrect(selected)
}
