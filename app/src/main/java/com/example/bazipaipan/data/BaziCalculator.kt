package com.example.bazipaipan.data

import com.example.bazipaipan.analysis.BaziAnalyzer
import com.example.bazipaipan.model.AnalysisSection
import com.example.bazipaipan.model.AnnualFortune
import com.example.bazipaipan.model.BaziReport
import com.example.bazipaipan.model.BirthInput
import com.example.bazipaipan.model.CalendarMode
import com.example.bazipaipan.model.Element
import com.example.bazipaipan.model.ElementStat
import com.example.bazipaipan.model.FortunePeriod
import com.example.bazipaipan.model.PillarData
import com.example.bazipaipan.model.StrengthLevel
import com.nlf.calendar.Lunar
import com.nlf.calendar.Solar
import com.nlf.calendar.eightchar.DaYun
import com.nlf.calendar.eightchar.LiuNian
import java.time.LocalDate
import kotlin.math.round

class BaziCalculator(
    private val analyzer: BaziAnalyzer = BaziAnalyzer(),
) {

    fun calculate(
        input: BirthInput,
        today: LocalDate = LocalDate.now(),
    ): BaziReport {
        val lunar = buildLunar(input)
        val solar = lunar.getSolar()
        val eightChar = lunar.getEightChar()
        eightChar.setSect(input.dayPillarSect.code)

        val pillars = listOf(
            PillarData(
                label = "年柱",
                ganZhi = eightChar.getYear(),
                stem = eightChar.getYearGan(),
                branch = eightChar.getYearZhi(),
                hiddenStems = eightChar.getYearHideGan(),
                naYin = eightChar.getYearNaYin(),
                wuXing = eightChar.getYearWuXing(),
                stemTenGod = eightChar.getYearShiShenGan(),
                branchTenGods = eightChar.getYearShiShenZhi(),
                stage = eightChar.getYearDiShi(),
                xunKong = eightChar.getYearXunKong(),
            ),
            PillarData(
                label = "月柱",
                ganZhi = eightChar.getMonth(),
                stem = eightChar.getMonthGan(),
                branch = eightChar.getMonthZhi(),
                hiddenStems = eightChar.getMonthHideGan(),
                naYin = eightChar.getMonthNaYin(),
                wuXing = eightChar.getMonthWuXing(),
                stemTenGod = eightChar.getMonthShiShenGan(),
                branchTenGods = eightChar.getMonthShiShenZhi(),
                stage = eightChar.getMonthDiShi(),
                xunKong = eightChar.getMonthXunKong(),
            ),
            PillarData(
                label = "日柱",
                ganZhi = eightChar.getDay(),
                stem = eightChar.getDayGan(),
                branch = eightChar.getDayZhi(),
                hiddenStems = eightChar.getDayHideGan(),
                naYin = eightChar.getDayNaYin(),
                wuXing = eightChar.getDayWuXing(),
                stemTenGod = "日主",
                branchTenGods = eightChar.getDayShiShenZhi(),
                stage = eightChar.getDayDiShi(),
                xunKong = eightChar.getDayXunKong(),
            ),
            PillarData(
                label = "时柱",
                ganZhi = eightChar.getTime(),
                stem = eightChar.getTimeGan(),
                branch = eightChar.getTimeZhi(),
                hiddenStems = eightChar.getTimeHideGan(),
                naYin = eightChar.getTimeNaYin(),
                wuXing = eightChar.getTimeWuXing(),
                stemTenGod = eightChar.getTimeShiShenGan(),
                branchTenGods = eightChar.getTimeShiShenZhi(),
                stage = eightChar.getTimeDiShi(),
                xunKong = eightChar.getTimeXunKong(),
            ),
        )

        val dayMaster = eightChar.getDayGan()
        val dayMasterElement = Element.fromGan(dayMaster)
        val fiveElements = buildFiveElementStats(pillars)
        val strengthLevel = judgeStrengthLevel(
            dayMasterElement = dayMasterElement,
            monthBranchElement = Element.fromZhi(eightChar.getMonthZhi()),
            elementStats = fiveElements,
        )
        val dominantTenGods = collectDominantTenGods(pillars)
        val favorableElements = when (strengthLevel) {
            StrengthLevel.STRONG -> listOf(
                dayMasterElement.generates(),
                dayMasterElement.controls(),
                dayMasterElement.controlledBy(),
            )

            StrengthLevel.BALANCED -> listOf(
                dayMasterElement.generatedBy(),
                dayMasterElement.generates(),
                dayMasterElement.controls(),
            )

            StrengthLevel.WEAK -> listOf(
                dayMasterElement,
                dayMasterElement.generatedBy(),
                dayMasterElement.controlledBy(),
            )
        }.distinct()
        val cautionElements = when (strengthLevel) {
            StrengthLevel.STRONG -> listOf(dayMasterElement, dayMasterElement.generatedBy())
            StrengthLevel.BALANCED -> listOf(dayMasterElement.controlledBy(), dayMasterElement.generatedBy())
            StrengthLevel.WEAK -> listOf(dayMasterElement.generates(), dayMasterElement.controls())
        }.distinct()

        val yun = eightChar.getYun(input.gender.code, input.yunCalculationSect.code)
        val daYunList = yun.getDaYun().take(8)
        val currentYear = today.year
        val majorFortunes = daYunList.map { daYun ->
            val daYunGanZhi = daYun.getGanZhi()
            val highlight = currentYear in daYun.getStartYear()..daYun.getEndYear()
            FortunePeriod(
                label = if (daYun.getIndex() == 0) "幼运" else "${daYun.getStartAge()}-${daYun.getEndAge()}岁",
                index = daYun.getIndex(),
                ganZhi = daYunGanZhi.ifBlank { "起运前" },
                startYear = daYun.getStartYear(),
                endYear = daYun.getEndYear(),
                startAge = daYun.getStartAge(),
                endAge = daYun.getEndAge(),
                xunKong = safeDaYunXunKong(daYunGanZhi, daYun),
                brief = buildFortuneBrief(
                    ganZhi = daYunGanZhi,
                    dayMasterElement = dayMasterElement,
                    favorableElements = favorableElements,
                    cautionElements = cautionElements,
                ),
                highlight = highlight,
            )
        }

        val currentDaYun = daYunList.firstOrNull { currentYear in it.getStartYear()..it.getEndYear() }
            ?: daYunList.lastOrNull { it.getStartYear() <= currentYear }
            ?: daYunList.firstOrNull()

        val currentFortune = majorFortunes.firstOrNull { it.highlight }
            ?: majorFortunes.lastOrNull { it.startYear <= currentYear }
            ?: majorFortunes.firstOrNull()

        val annualFortunes = buildAnnualFortunes(
            currentDaYun = currentDaYun,
            currentYear = currentYear,
            dayMasterElement = dayMasterElement,
            favorableElements = favorableElements,
            cautionElements = cautionElements,
        )

        val sections: List<AnalysisSection> = analyzer.buildSections(
            dayMaster = dayMaster,
            dayMasterElement = dayMasterElement,
            season = lunar.getSeason(),
            strengthLevel = strengthLevel,
            dominantTenGods = dominantTenGods,
            favorableElements = favorableElements,
            cautionElements = cautionElements,
            fiveElements = fiveElements,
            pillars = pillars,
            taiYuan = eightChar.getTaiYuan(),
            mingGong = eightChar.getMingGong(),
            shenGong = eightChar.getShenGong(),
            currentFortune = currentFortune,
            annualFortunes = annualFortunes,
            currentYear = currentYear,
        )

        return BaziReport(
            solarSummary = "公历：${solar.toYmdHms()}",
            lunarSummary = "农历：${lunar} ${input.timeSlot.label}",
            timeSummary = "时辰：${input.timeSlot.label}，代表时刻 ${input.timeSlot.representativeTime(input.minute)}，${input.dayPillarSect.label}、${input.yunCalculationSect.label}",
            fourPillars = pillars.joinToString(" ") { it.ganZhi },
            dayMaster = dayMaster,
            dayMasterElement = dayMasterElement,
            season = lunar.getSeason(),
            strengthLevel = strengthLevel,
            favorableElements = favorableElements,
            cautionElements = cautionElements,
            dominantTenGods = dominantTenGods,
            pillars = pillars,
            fiveElements = fiveElements,
            taiYuan = eightChar.getTaiYuan(),
            taiYuanNaYin = eightChar.getTaiYuanNaYin(),
            taiXi = eightChar.getTaiXi(),
            taiXiNaYin = eightChar.getTaiXiNaYin(),
            mingGong = eightChar.getMingGong(),
            mingGongNaYin = eightChar.getMingGongNaYin(),
            shenGong = eightChar.getShenGong(),
            shenGongNaYin = eightChar.getShenGongNaYin(),
            yunStartSummary = "起运时间：${yun.getStartSolar().toYmd()}，约${yun.getStartYear()}年${yun.getStartMonth()}个月${yun.getStartDay()}天后起运",
            majorFortunes = majorFortunes,
            currentFortune = currentFortune,
            annualFortunes = annualFortunes,
            sections = sections,
        )
    }

    private fun buildLunar(input: BirthInput): Lunar {
        val minute = input.minute.coerceIn(0, 59)
        val hour = input.timeSlot.representativeHour
        return when (input.calendarMode) {
            CalendarMode.SOLAR -> Solar.fromYmdHms(
                input.year,
                input.month,
                input.day,
                hour,
                minute,
                0,
            ).getLunar()

            CalendarMode.LUNAR -> Lunar.fromYmdHms(
                input.year,
                if (input.isLeapMonth) -input.month else input.month,
                input.day,
                hour,
                minute,
                0,
            )
        }
    }

    private fun buildFiveElementStats(pillars: List<PillarData>): List<ElementStat> {
        val scores = Element.entries.associateWith { 0.0 }.toMutableMap()

        pillars.forEach { pillar ->
            addElementScore(scores, Element.fromGan(pillar.stem), 1.0)
            addElementScore(scores, Element.fromZhi(pillar.branch), 0.6)
            pillar.hiddenStems.forEachIndexed { index, hidden ->
                val weight = when (index) {
                    0 -> 0.8
                    1 -> 0.4
                    else -> 0.2
                }
                addElementScore(scores, Element.fromGan(hidden), weight)
            }
        }

        return Element.entries.map { element ->
            ElementStat(
                element = element,
                score = round(scores.getValue(element) * 10.0) / 10.0,
            )
        }
    }

    private fun addElementScore(
        scores: MutableMap<Element, Double>,
        element: Element,
        amount: Double,
    ) {
        scores[element] = scores.getValue(element) + amount
    }

    private fun judgeStrengthLevel(
        dayMasterElement: Element,
        monthBranchElement: Element,
        elementStats: List<ElementStat>,
    ): StrengthLevel {
        val scoreMap = elementStats.associate { it.element to it.score }
        val support = scoreMap.getValue(dayMasterElement) + scoreMap.getValue(dayMasterElement.generatedBy())
        val drain = scoreMap.getValue(dayMasterElement.generates()) +
            scoreMap.getValue(dayMasterElement.controls()) +
            scoreMap.getValue(dayMasterElement.controlledBy())

        val seasonalBonus = when (monthBranchElement) {
            dayMasterElement -> 1.2
            dayMasterElement.generatedBy() -> 0.8
            dayMasterElement.generates() -> -0.4
            dayMasterElement.controls() -> -0.6
            dayMasterElement.controlledBy() -> -0.8
            else -> 0.0
        }

        val index = support - (drain * 0.55) + seasonalBonus
        return when {
            index >= 3.2 -> StrengthLevel.STRONG
            index <= 1.6 -> StrengthLevel.WEAK
            else -> StrengthLevel.BALANCED
        }
    }

    private fun collectDominantTenGods(pillars: List<PillarData>): List<String> {
        val scores = linkedMapOf<String, Double>()

        pillars.forEach { pillar ->
            pillar.stemTenGod.takeIf { it.isNotBlank() && it != "日主" }?.let {
                scores[it] = (scores[it] ?: 0.0) + 1.0
            }
            pillar.branchTenGods
                .filter { it.isNotBlank() && it != "日主" }
                .forEachIndexed { index, tenGod ->
                    val weight = when (index) {
                        0 -> 0.8
                        1 -> 0.4
                        else -> 0.2
                    }
                    scores[tenGod] = (scores[tenGod] ?: 0.0) + weight
                }
        }

        return scores.entries
            .sortedByDescending { it.value }
            .take(2)
            .map { it.key }
    }

    private fun safeDaYunXunKong(
        ganZhi: String,
        daYun: DaYun,
    ): String {
        if (ganZhi.isBlank()) {
            return ""
        }
        return runCatching { daYun.getXunKong() }.getOrDefault("")
    }

    private fun buildFortuneBrief(
        ganZhi: String,
        dayMasterElement: Element,
        favorableElements: List<Element>,
        cautionElements: List<Element>,
    ): String {
        if (ganZhi.isBlank()) {
            return "这一阶段以原局蓄势为主，重在打基础和调整节奏。"
        }
        val leadElement = Element.fromGan(ganZhi.take(1))
        val relation = relationFor(dayMasterElement, leadElement)
        val tendency = when {
            leadElement in favorableElements -> "与命局喜用相符，通常更适合主动布局。"
            leadElement in cautionElements -> "与命局忌神接近，宜稳中求进，避免过度冒进。"
            else -> "与命局互动力度中等，适合边走边校准节奏。"
        }
        return "${relation}阶段感较明显，${tendency}"
    }

    private fun buildAnnualFortunes(
        currentDaYun: DaYun?,
        currentYear: Int,
        dayMasterElement: Element,
        favorableElements: List<Element>,
        cautionElements: List<Element>,
    ): List<AnnualFortune> {
        val annuals: List<LiuNian> = currentDaYun?.getLiuNian().orEmpty().toList()
        val preview = annuals
            .filter { it.getYear() >= currentYear }
            .take(4)

        return preview.map { liuNian ->
            val leadElement = Element.fromGan(liuNian.getGanZhi().take(1))
            val relation = relationFor(dayMasterElement, leadElement)
            val tendency = when {
                leadElement in favorableElements -> "与喜用贴近，适合主动争取与落地。"
                leadElement in cautionElements -> "忌神味更重，宜控制节奏和风险暴露。"
                else -> "力量中性，宜先谋定后动。"
            }
            AnnualFortune(
                year = liuNian.getYear(),
                age = liuNian.getAge(),
                ganZhi = liuNian.getGanZhi(),
                relation = relation,
                hint = "$relation，$tendency",
                highlight = liuNian.getYear() == currentYear,
            )
        }
    }

    private fun relationFor(
        dayMasterElement: Element,
        otherElement: Element,
    ): String {
        return when (otherElement) {
            dayMasterElement -> "比劫发力"
            dayMasterElement.generatedBy() -> "印星助身"
            dayMasterElement.generates() -> "食伤输出"
            dayMasterElement.controls() -> "财星主题"
            dayMasterElement.controlledBy() -> "官杀压力"
            else -> "五行互动"
        }
    }
}
