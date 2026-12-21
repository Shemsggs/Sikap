package com.sikap.reviewer.domain

sealed interface PracticeQuestion {
    val key: String
    val correctOption: Int

    fun isCorrect(option: Int): Boolean {
        require(option in 0..3)
        return option == correctOption
    }
}

enum class Level { Easy, Moderate, Difficult }

enum class DrillSet(val id: String, val level: Level) {
    Clauses("clauses", Level.Difficult),
    English("english", Level.Moderate),
    Purpose("purpose", Level.Easy),
    Grammar("grammar", Level.Easy),
    Evidence("evidence", Level.Moderate),
    Rizal("rizal", Level.Easy),
    Needs("needs", Level.Easy),
    Planet("planet", Level.Easy),
    Art("art", Level.Easy),
    Speed("speed", Level.Easy),
    Density("density", Level.Moderate),
    Discount("discount", Level.Moderate),
    Unitcost("unitcost", Level.Moderate),
    Area("area", Level.Easy),
    Fence("fence", Level.Difficult),
    Equation("equation", Level.Moderate),
    Ethics("ethics", Level.Difficult),
    Memory("memory", Level.Moderate),
    Profession("profession", Level.Easy),
    Planning("planning", Level.Moderate),
    Learning("learning", Level.Difficult),
    Mean("mean", Level.Moderate),
    Median("median", Level.Moderate),
    Target("target", Level.Difficult),
    Field("field", Level.Moderate);

    fun questions(): List<Drill> = presentation.map { Drill(this, it) }

    companion object {
        val size get() = presentation.size
        // Keep v1 cases interleaved so adjacent questions do not share a category.
        private val presentation = listOf(0, 12, 6, 18, 3, 15, 9, 11, 17, 5, 13, 2, 7, 19, 4, 10, 1, 14, 16, 8)
        private val byKey by lazy { entries.flatMap { it.questions() }.associateBy { it.key } }
        fun find(key: String) = byKey[key]
    }
}

data class Drill(val set: DrillSet, val index: Int) : PracticeQuestion {
    init { require(index in 0..19) }
    override val key = "drill-${set.id}-v1-$index"
    val calculation = set.calculate(index)
    val category = index / 5
    // Use a stable permutation per item, including across changes of locale.
    val order = listOf(0, 1, 2, 3).sortedBy { slot ->
        var value = (key.hashCode() * 31 + slot) * 0x45d9f3b
        value = (value xor (value ushr 16)) * 0x45d9f3b
        value xor (value ushr 16)
    }
    override val correctOption = order.indexOf(if (calculation == null) category else 0)
}

data class Calculation(val inputs: List<Int>, val work: String, val options: List<Int>)

private fun DrillSet.calculate(i: Int): Calculation? {
    val a = 6 + i
    val b = 3 + i % 5
    val score = 50 + i * 2
    fun problem(inputs: List<Int>, work: String, answer: Int, vararg mistakes: Int): Calculation {
        val options = (listOf(answer) + mistakes.toList() + listOf(answer - 1, answer + 1, answer + 2))
            .filter { it >= 0 }.distinct().take(4)
        return Calculation(inputs, "$work = $answer", options)
    }
    return when (this) {
        DrillSet.Discount -> {
            val price = 20 * a
            val rate = 5 * b
            val cut = a * b
            problem(listOf(price, rate), "$price − ($price × $rate ÷ 100)", price - cut, cut, price - rate, price + cut)
        }
        DrillSet.Unitcost -> {
            val total = a * b
            val count = b + 2 + i % 3
            problem(listOf(b, total, count), "$total ÷ $b × $count", a * count, total, a * (count - 1), total + count - b)
        }
        DrillSet.Area -> problem(listOf(a, 2 * b), "$a × ${2 * b} ÷ 2", a * b, a * b * 2, a + 2 * b, 2 * (a + 2 * b))
        DrillSet.Fence -> {
            val gate = 1 + i % 3
            val full = 2 * (a + b)
            problem(listOf(a, b, gate), "2 × ($a + $b) − $gate", full - gate, full, full - 2 * gate, a + b - gate)
        }
        DrillSet.Equation -> {
            val c = 4 + i % 7
            val total = a * b + c
            problem(listOf(b, c, total), "($total − $c) ÷ $b", a, total - c, a + c, a - 1)
        }
        DrillSet.Speed, DrillSet.Density -> {
            val unit = if (this == DrillSet.Speed) a else 1 + i % 10
            val size = if (this == DrillSet.Speed) b else 5 + i
            val total = unit * size
            problem(listOf(total, size), "$total ÷ $size", unit, size, total - size, unit + 1)
        }
        DrillSet.Mean -> {
            val marks = listOf(score - b, score + 2, score + b, score - 2)
            problem(marks, "(${marks.joinToString(" + ")}) ÷ 4", score, score - b, score + 1, score + b)
        }
        DrillSet.Median -> {
            val marks = listOf(score + 1, score - b, score + b, score, score - 2)
            problem(marks, marks.sorted().joinToString(" < ") + " → x₃", score, score - 2, score + b, score + 1)
        }
        DrillSet.Target -> {
            val marks = listOf(score - b, score - 2, score + 1)
            problem(marks + score, "4 × $score − (${marks.joinToString(" + ")})", score + b + 1, score, score + b, score - b)
        }
        else -> null
    }
}
