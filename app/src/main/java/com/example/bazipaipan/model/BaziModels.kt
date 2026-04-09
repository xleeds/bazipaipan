package com.example.bazipaipan.model

import java.util.Locale

enum class CalendarMode(val label: String) {
    SOLAR("公历"),
    LUNAR("农历"),
}

enum class Gender(val label: String, val code: Int) {
    MALE("男", 1),
    FEMALE("女", 0),
}

enum class DayPillarSect(val label: String, val code: Int) {
    LATE_ZI_AS_CURRENT_DAY("晚子时按当日", 2),
    LATE_ZI_AS_NEXT_DAY("晚子时按次日", 1),
}

enum class YunCalculationSect(val label: String, val code: Int) {
    BY_DAY("按天数起运", 1),
    BY_MINUTE("按分钟起运", 2),
}

enum class Element(val label: String) {
    WOOD("木"),
    FIRE("火"),
    EARTH("土"),
    METAL("金"),
    WATER("水");

    fun generates(): Element = when (this) {
        WOOD -> FIRE
        FIRE -> EARTH
        EARTH -> METAL
        METAL -> WATER
        WATER -> WOOD
    }

    fun generatedBy(): Element = when (this) {
        WOOD -> WATER
        FIRE -> WOOD
        EARTH -> FIRE
        METAL -> EARTH
        WATER -> METAL
    }

    fun controls(): Element = when (this) {
        WOOD -> EARTH
        FIRE -> METAL
        EARTH -> WATER
        METAL -> WOOD
        WATER -> FIRE
    }

    fun controlledBy(): Element = when (this) {
        WOOD -> METAL
        FIRE -> WATER
        EARTH -> WOOD
        METAL -> FIRE
        WATER -> EARTH
    }

    companion object {
        fun fromGan(gan: String): Element = when (gan) {
            "甲", "乙" -> WOOD
            "丙", "丁" -> FIRE
            "戊", "己" -> EARTH
            "庚", "辛" -> METAL
            "壬", "癸" -> WATER
            else -> EARTH
        }

        fun fromZhi(zhi: String): Element = when (zhi) {
            "寅", "卯" -> WOOD
            "巳", "午" -> FIRE
            "申", "酉" -> METAL
            "亥", "子" -> WATER
            else -> EARTH
        }
    }
}

enum class StrengthLevel(val label: String) {
    STRONG("身强"),
    BALANCED("中和"),
    WEAK("身弱"),
}

enum class BirthTimeSlot(
    val label: String,
    val rangeLabel: String,
    val representativeHour: Int,
) {
    EARLY_ZI("早子时", "00:00-00:59", 0),
    CHOU("丑时", "01:00-02:59", 2),
    YIN("寅时", "03:00-04:59", 4),
    MAO("卯时", "05:00-06:59", 6),
    CHEN("辰时", "07:00-08:59", 8),
    SI("巳时", "09:00-10:59", 10),
    WU("午时", "11:00-12:59", 12),
    WEI("未时", "13:00-14:59", 14),
    SHEN("申时", "15:00-16:59", 16),
    YOU("酉时", "17:00-18:59", 18),
    XU("戌时", "19:00-20:59", 20),
    HAI("亥时", "21:00-22:59", 22),
    LATE_ZI("晚子时", "23:00-23:59", 23);

    fun displayLabel(): String = "$label（$rangeLabel）"

    fun representativeTime(minute: Int): String {
        return String.format(Locale.CHINA, "%02d:%02d", representativeHour, minute.coerceIn(0, 59))
    }
}

data class BirthInput(
    val calendarMode: CalendarMode,
    val gender: Gender,
    val year: Int,
    val month: Int,
    val day: Int,
    val isLeapMonth: Boolean,
    val timeSlot: BirthTimeSlot,
    val minute: Int,
    val dayPillarSect: DayPillarSect = DayPillarSect.LATE_ZI_AS_CURRENT_DAY,
    val yunCalculationSect: YunCalculationSect = YunCalculationSect.BY_MINUTE,
)

data class PillarData(
    val label: String,
    val ganZhi: String,
    val stem: String,
    val branch: String,
    val hiddenStems: List<String>,
    val naYin: String,
    val wuXing: String,
    val stemTenGod: String,
    val branchTenGods: List<String>,
    val stage: String,
    val xunKong: String,
)

data class ElementStat(
    val element: Element,
    val score: Double,
)

data class AnalysisSection(
    val title: String,
    val paragraphs: List<String>,
)

data class FortunePeriod(
    val label: String,
    val index: Int,
    val ganZhi: String,
    val startYear: Int,
    val endYear: Int,
    val startAge: Int,
    val endAge: Int,
    val xunKong: String,
    val brief: String,
    val highlight: Boolean,
)

data class AnnualFortune(
    val year: Int,
    val age: Int,
    val ganZhi: String,
    val relation: String,
    val hint: String,
    val highlight: Boolean,
)

data class BaziReport(
    val solarSummary: String,
    val lunarSummary: String,
    val timeSummary: String,
    val fourPillars: String,
    val dayMaster: String,
    val dayMasterElement: Element,
    val season: String,
    val strengthLevel: StrengthLevel,
    val favorableElements: List<Element>,
    val cautionElements: List<Element>,
    val dominantTenGods: List<String>,
    val pillars: List<PillarData>,
    val fiveElements: List<ElementStat>,
    val taiYuan: String,
    val taiYuanNaYin: String,
    val taiXi: String,
    val taiXiNaYin: String,
    val mingGong: String,
    val mingGongNaYin: String,
    val shenGong: String,
    val shenGongNaYin: String,
    val yunStartSummary: String,
    val majorFortunes: List<FortunePeriod>,
    val currentFortune: FortunePeriod?,
    val annualFortunes: List<AnnualFortune>,
    val sections: List<AnalysisSection>,
)
