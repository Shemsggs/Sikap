package com.sikap.reviewer.domain

import java.time.LocalDate
import java.time.format.DateTimeParseException
import kotlinx.coroutines.flow.Flow

enum class ExamLevel { Elementary, Secondary }

enum class Specialization {
    EarlyChildhood, SpecialNeeds, English, Filipino, Mathematics, Science, SocialStudies,
    ValuesEducation, PhysicalEducation, CultureAndArts, AgricultureAndFishery, HomeEconomics,
    Ict, IndustrialArts, TechnicalVocational,
}

enum class ExamProfile(
    val key: String,
    val level: ExamLevel,
    val degree: String,
    val specialization: Specialization? = null,
) {
    Beed("beed", ExamLevel.Elementary, "BEEd"),
    Beced("beced", ExamLevel.Elementary, "BECEd", Specialization.EarlyChildhood),
    Bsned("bsned", ExamLevel.Elementary, "BSNEd", Specialization.SpecialNeeds),
    BeedLegacyEce("beed-legacy-ece", ExamLevel.Elementary, "BEEd", Specialization.EarlyChildhood),
    BeedLegacySne("beed-legacy-sne", ExamLevel.Elementary, "BEEd", Specialization.SpecialNeeds),
    BsedEnglish("bsed-english", ExamLevel.Secondary, "BSEd", Specialization.English),
    BsedFilipino("bsed-filipino", ExamLevel.Secondary, "BSEd", Specialization.Filipino),
    BsedMath("bsed-math", ExamLevel.Secondary, "BSEd", Specialization.Mathematics),
    BsedScience("bsed-science", ExamLevel.Secondary, "BSEd", Specialization.Science),
    BsedSocial("bsed-social-studies", ExamLevel.Secondary, "BSEd", Specialization.SocialStudies),
    BsedValues("bsed-values", ExamLevel.Secondary, "BSEd", Specialization.ValuesEducation),
    Bped("bped", ExamLevel.Secondary, "BPEd", Specialization.PhysicalEducation),
    Bcaed("bcaed", ExamLevel.Secondary, "BCAEd", Specialization.CultureAndArts),
    MapehPe("mapeh-legacy-pe", ExamLevel.Secondary, "BSEd MAPEH", Specialization.PhysicalEducation),
    MapehCae("mapeh-legacy-cae", ExamLevel.Secondary, "BSEd MAPEH", Specialization.CultureAndArts),
    BtledAfa("btled-afa", ExamLevel.Secondary, "BTLEd", Specialization.AgricultureAndFishery),
    BtledHe("btled-he", ExamLevel.Secondary, "BTLEd", Specialization.HomeEconomics),
    BtledIct("btled-ict", ExamLevel.Secondary, "BTLEd", Specialization.Ict),
    BtledIa("btled-ia", ExamLevel.Secondary, "BTLEd", Specialization.IndustrialArts),
    Btvted("btvted", ExamLevel.Secondary, "BTVTEd", Specialization.TechnicalVocational);

    companion object {
        const val VERSION_KEY = "prc-2053a-2025"
        fun fromKey(key: String?): ExamProfile? = entries.firstOrNull { it.key == key }
    }
}

data class StudyProfile(val exam: ExamProfile, val targetDate: LocalDate?, val dailyMinutes: Int) {
    init {
        require(dailyMinutes in 5..240)
    }
}

internal fun parseStudyDate(value: String): LocalDate? = try {
    LocalDate.parse(value).takeIf { it.year in 1..9999 }
} catch (_: DateTimeParseException) {
    null
}

interface GuestStudyProfiles {
    val profile: Flow<StudyProfile?>
    suspend fun save(profile: StudyProfile)
}
