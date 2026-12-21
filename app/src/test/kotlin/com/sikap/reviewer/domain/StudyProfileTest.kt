package com.sikap.reviewer.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyProfileTest {
    @Test
    fun elementarySpecializationDependsOnDegree() {
        assertNull(ExamProfile.Beed.specialization)
        assertEquals(Specialization.EarlyChildhood, ExamProfile.Beced.specialization)
        assertEquals(Specialization.SpecialNeeds, ExamProfile.Bsned.specialization)
        assertTrue(ExamProfile.entries.filter { it.level == ExamLevel.Secondary }.all { it.specialization != null })
    }

    @Test
    fun catalogKeysAreUniqueAndStable() {
        val profiles = ExamProfile.entries
        assertEquals(profiles.size, profiles.map { it.key }.distinct().size)
        profiles.forEach { assertEquals(it, ExamProfile.fromKey(it.key)) }
    }

    @Test
    fun rejectsInvalidCalendarDates() {
        assertNull(parseStudyDate(""))
        assertNull(parseStudyDate("2027-02-29"))
        assertNull(parseStudyDate("0000-01-01"))
        assertEquals(LocalDate.of(2028, 2, 29), parseStudyDate("2028-02-29"))
    }
}
