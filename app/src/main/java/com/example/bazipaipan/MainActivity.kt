package com.example.bazipaipan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bazipaipan.model.AnalysisSection
import com.example.bazipaipan.model.BaziReport
import com.example.bazipaipan.model.BaziUiState
import com.example.bazipaipan.model.CalendarMode
import com.example.bazipaipan.model.Gender
import com.example.bazipaipan.model.PillarData
import com.example.bazipaipan.ui.components.AccentDivider
import com.example.bazipaipan.ui.components.ChoiceChipGroup
import com.example.bazipaipan.ui.components.FortuneHighlight
import com.example.bazipaipan.ui.components.NumericInputField
import com.example.bazipaipan.ui.components.SectionSurface
import com.example.bazipaipan.ui.components.TimeSlotField
import com.example.bazipaipan.ui.theme.BaziPaipanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BaziPaipanTheme {
                val viewModel: MainViewModel = viewModel()
                BaziScreen(
                    uiState = viewModel.uiState,
                    onModeChange = viewModel::setCalendarMode,
                    onGenderChange = viewModel::setGender,
                    onYearChange = viewModel::setYear,
                    onMonthChange = viewModel::setMonth,
                    onDayChange = viewModel::setDay,
                    onMinuteChange = viewModel::setMinute,
                    onLeapMonthChange = viewModel::setLeapMonth,
                    onTimeSlotChange = viewModel::setTimeSlot,
                    onCalculate = viewModel::calculate,
                )
            }
        }
    }
}

@Composable
private fun BaziScreen(
    uiState: BaziUiState,
    onModeChange: (CalendarMode) -> Unit,
    onGenderChange: (Gender) -> Unit,
    onYearChange: (String) -> Unit,
    onMonthChange: (String) -> Unit,
    onDayChange: (String) -> Unit,
    onMinuteChange: (String) -> Unit,
    onLeapMonthChange: (Boolean) -> Unit,
    onTimeSlotChange: (com.example.bazipaipan.model.BirthTimeSlot) -> Unit,
    onCalculate: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f),
                    ),
                ),
            ),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = 18.dp,
                vertical = 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                HeroBanner(report = uiState.report)
            }
            item {
                InputSection(
                    uiState = uiState,
                    onModeChange = onModeChange,
                    onGenderChange = onGenderChange,
                    onYearChange = onYearChange,
                    onMonthChange = onMonthChange,
                    onDayChange = onDayChange,
                    onMinuteChange = onMinuteChange,
                    onLeapMonthChange = onLeapMonthChange,
                    onTimeSlotChange = onTimeSlotChange,
                    onCalculate = onCalculate,
                )
            }
            uiState.report?.let { report ->
                item { SummarySection(report) }
                item { ElementSection(report) }
                item { PillarSection(report) }
                item { FortuneSection(report) }
                items(report.sections) { section ->
                    AnalysisSectionCard(section)
                }
            }
        }
    }
}

@Composable
private fun HeroBanner(report: BaziReport?) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.96f),
        tonalElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "八字排盘",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Text(
                        text = "公历 / 农历输入，四柱排盘，大运与命盘分析",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.84f),
                    )
                }
            }

            Text(
                text = report?.let {
                    "当前命盘：${it.fourPillars}  日主 ${it.dayMaster}${it.dayMasterElement.label}  喜用 ${it.favorableElements.joinToString("、") { element -> element.label }}"
                } ?: "采用成熟历法引擎进行年柱、月柱、日柱、时柱与大运流年计算，结果页拆分为命盘分析、本命论断、传统论断和流运分析。",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
private fun InputSection(
    uiState: BaziUiState,
    onModeChange: (CalendarMode) -> Unit,
    onGenderChange: (Gender) -> Unit,
    onYearChange: (String) -> Unit,
    onMonthChange: (String) -> Unit,
    onDayChange: (String) -> Unit,
    onMinuteChange: (String) -> Unit,
    onLeapMonthChange: (Boolean) -> Unit,
    onTimeSlotChange: (com.example.bazipaipan.model.BirthTimeSlot) -> Unit,
    onCalculate: () -> Unit,
) {
    SectionSurface(
        title = "排盘输入",
        subtitle = "支持公历或农历输入，默认使用晚子时按当日、按分钟起运。",
    ) {
        ChoiceChipGroup(
            label = "历法",
            options = CalendarMode.entries.toList(),
            selected = uiState.form.calendarMode,
            labelOf = { it.label },
            onSelect = onModeChange,
        )
        ChoiceChipGroup(
            label = "性别",
            options = Gender.entries.toList(),
            selected = uiState.form.gender,
            labelOf = { it.label },
            onSelect = onGenderChange,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NumericInputField(
                label = "年",
                value = uiState.form.yearText,
                onValueChange = onYearChange,
                modifier = Modifier.weight(1f),
            )
            NumericInputField(
                label = "月",
                value = uiState.form.monthText,
                onValueChange = onMonthChange,
                modifier = Modifier.weight(1f),
            )
            NumericInputField(
                label = "日",
                value = uiState.form.dayText,
                onValueChange = onDayChange,
                modifier = Modifier.weight(1f),
            )
        }
        if (uiState.form.calendarMode == CalendarMode.LUNAR) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "闰月输入",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = "若出生在农历闰月，请打开此项",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = uiState.form.isLeapMonth,
                    onCheckedChange = onLeapMonthChange,
                )
            }
        }
        TimeSlotField(
            value = uiState.form.timeSlot,
            onValueChange = onTimeSlotChange,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NumericInputField(
                label = "分钟",
                value = uiState.form.minuteText,
                onValueChange = onMinuteChange,
                modifier = Modifier.weight(1f),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "计算说明",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "当前按所选时辰的代表时刻换算；如果后续要提升精度，可以继续扩展真太阳时与经度修正。",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        FortuneHighlight(text = "参考结构包含：四柱、藏干、纳音、十神、命宫、身宫、大运、流年与分区论断。")
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onCalculate,
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Text("开始排盘")
            }
        }
        uiState.error?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun SummarySection(report: BaziReport) {
    SectionSurface(
        title = "排盘结果",
        subtitle = "${report.solarSummary}\n${report.lunarSummary}\n${report.timeSummary}",
    ) {
        Text(
            text = "四柱：${report.fourPillars}",
            style = MaterialTheme.typography.headlineMedium,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            report.pillars.forEach { pillar ->
                PillarOverviewCard(pillar)
            }
        }
        FortuneHighlight(
            text = "日主 ${report.dayMaster}${report.dayMasterElement.label}  ·  ${report.strengthLevel.label}  ·  喜用 ${report.favorableElements.joinToString("、") { it.label }}",
        )
    }
}

@Composable
private fun PillarOverviewCard(pillar: PillarData) {
    Surface(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.56f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = pillar.label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = pillar.ganZhi,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = pillar.naYin,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun ElementSection(report: BaziReport) {
    val maxScore = report.fiveElements.maxOfOrNull { it.score }?.coerceAtLeast(1.0) ?: 1.0
    SectionSurface(
        title = "五行平衡",
        subtitle = "以天干、地支与藏干做加权统计，帮助快速看命局偏向。",
    ) {
        report.fiveElements.forEach { stat ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stat.element.label, style = MaterialTheme.typography.bodyLarge)
                    Text(stat.score.toString(), style = MaterialTheme.typography.bodyMedium)
                }
                LinearProgressIndicator(
                    progress = (stat.score / maxScore).toFloat(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        FortuneHighlight(
            text = "忌重 ${report.cautionElements.joinToString("、") { it.label }}  ·  十神重点 ${report.dominantTenGods.ifEmpty { listOf("分布均衡") }.joinToString("、")}",
        )
    }
}

@Composable
private fun PillarSection(report: BaziReport) {
    SectionSurface(
        title = "四柱细项",
        subtitle = "展示每一柱的藏干、纳音、十神、地势与旬空。",
    ) {
        report.pillars.forEachIndexed { index, pillar ->
            PillarDetailRow(pillar)
            if (index != report.pillars.lastIndex) {
                AccentDivider()
            }
        }
        FortuneHighlight(
            text = "胎元 ${report.taiYuan}（${report.taiYuanNaYin}） · 命宫 ${report.mingGong}（${report.mingGongNaYin}） · 身宫 ${report.shenGong}（${report.shenGongNaYin}）",
        )
    }
}

@Composable
private fun PillarDetailRow(pillar: PillarData) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "${pillar.label} ${pillar.ganZhi}",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = "五行 ${pillar.wuXing}  ·  纳音 ${pillar.naYin}  ·  地势 ${pillar.stage}  ·  旬空 ${pillar.xunKong}",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = "藏干 ${pillar.hiddenStems.joinToString("、")}  ·  天干十神 ${pillar.stemTenGod}  ·  地支十神 ${pillar.branchTenGods.joinToString("、")}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FortuneSection(report: BaziReport) {
    SectionSurface(
        title = "大运与流年",
        subtitle = report.yunStartSummary,
    ) {
        report.currentFortune?.let {
            FortuneHighlight(text = "当前大运：${it.label} ${it.ganZhi}（${it.startYear}-${it.endYear}）")
        }
        report.majorFortunes.take(6).forEach { fortune ->
            Surface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                color = if (fortune.highlight) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                },
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "${fortune.label} · ${fortune.ganZhi}",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "${fortune.startYear}-${fortune.endYear} / ${fortune.startAge}-${fortune.endAge}岁 / 旬空 ${fortune.xunKong}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = fortune.brief,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (report.annualFortunes.isNotEmpty()) {
            Text(
                text = "流年预览",
                style = MaterialTheme.typography.titleLarge,
            )
            report.annualFortunes.forEach { annual ->
                Text(
                    text = "${annual.year}年 ${annual.ganZhi} · ${annual.relation} · ${annual.hint}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (annual.highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun AnalysisSectionCard(section: AnalysisSection) {
    SectionSurface(title = section.title) {
        section.paragraphs.forEach { paragraph ->
            Text(
                text = paragraph,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Start,
            )
        }
    }
}
