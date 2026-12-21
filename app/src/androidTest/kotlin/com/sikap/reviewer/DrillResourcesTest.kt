package com.sikap.reviewer

import android.content.res.Configuration
import androidx.test.platform.app.InstrumentationRegistry
import com.sikap.reviewer.domain.DrillSet
import com.sikap.reviewer.ui.questionCopy
import java.io.File
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DrillResourcesTest {
    @Test
    fun rendersEveryQuestionInBothLanguages() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val export = InstrumentationRegistry.getArguments().getString("exportDrills") == "true"
        val rows = linkedMapOf<String, MutableList<String>>()
        for (language in listOf("en", "fil")) {
            val config = Configuration(context.resources.configuration).apply {
                setLocale(Locale.forLanguageTag(language))
            }
            val res = context.createConfigurationContext(config).resources
            val prompts = mutableSetOf<String>()
            DrillSet.entries.flatMap { it.questions() }.forEach { item ->
                val copy = res.questionCopy(item)
                assertTrue(item.key, prompts.add(copy.prompt))
                assertTrue(item.key, copy.explanation.isNotBlank())
                assertEquals(item.key, 4, copy.options.filter { it.isNotBlank() }.distinct().size)
                if (export) {
                    val row = rows.getOrPut(item.key) {
                        mutableListOf(item.key, item.set.id, item.set.level.name, "ABCD"[item.correctOption].toString())
                    }
                    row.add(copy.prompt)
                    row.addAll(copy.options)
                    row.add(copy.explanation)
                }
            }
            assertEquals(500, prompts.size)
        }
        if (export) {
            val header = listOf("id", "set", "difficulty_estimate", "answer") +
                listOf("en", "fil").flatMap { lang ->
                    listOf("question", "A", "B", "C", "D", "explanation").map { "${lang}_$it" }
                } + listOf("status", "review_notes")
            File(context.cacheDir, "drills-v1.csv").bufferedWriter().use { file ->
                file.write("\uFEFF" + header.joinToString(",") + "\r\n")
                rows.values.forEach { fields ->
                    val values = fields + listOf("pending", "")
                    assertEquals(header.size, values.size)
                    file.write(values.joinToString(",") { "\"" + it.replace("\"", "\"\"") + "\"" } + "\r\n")
                }
            }
        }
    }
}
