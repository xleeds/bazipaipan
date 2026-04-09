package com.example.bazipaipan.analysis

import com.example.bazipaipan.model.AnalysisSection
import com.example.bazipaipan.model.AnnualFortune
import com.example.bazipaipan.model.Element
import com.example.bazipaipan.model.ElementStat
import com.example.bazipaipan.model.FortunePeriod
import com.example.bazipaipan.model.PillarData
import com.example.bazipaipan.model.StrengthLevel

class BaziAnalyzer {

    private val stemTraits = mapOf(
        "甲" to "甲木像参天之木，重原则、讲担当，做事喜欢先立框架再推进。",
        "乙" to "乙木像藤萝花草，擅长协调关系与资源，适合以柔克刚、借势而行。",
        "丙" to "丙火外放明朗，表达欲和感染力强，容易在公众场合发光。",
        "丁" to "丁火细腻敏锐，审美与洞察力佳，适合做精细判断和长期打磨。",
        "戊" to "戊土厚重稳健，抗压能力强，适合做统筹、管理与守成事务。",
        "己" to "己土务实耐心，重视秩序与落地，适合处理需要细节与执行的工作。",
        "庚" to "庚金果断直接，标准感强，面对问题倾向快刀斩乱麻。",
        "辛" to "辛金精致审慎，讲究品质与分寸，适合走专业、审校、设计类路线。",
        "壬" to "壬水视野大、思路活，擅长跨界整合与信息流转。",
        "癸" to "癸水细致含蓄，感知力强，适合研究、策划、洞察型工作。",
    )

    private val tenGodThemes = mapOf(
        "比肩" to "比肩显著，做事自主心强，适合自己掌舵，但也要留意与同辈之间的资源竞争。",
        "劫财" to "劫财偏旺时，行动力和争取意识很足，合作中要先定边界再谈效率。",
        "食神" to "食神得力时，表达、创作、输出和享受生活的能力较强，适合稳定输出价值。",
        "伤官" to "伤官突出，思路活、反应快，适合创新突破，但要避免因直率而伤和气。",
        "偏财" to "偏财有力时，资源调度、商务、人脉与机会嗅觉较敏锐，宜重视现金流管理。",
        "正财" to "正财明显，重视秩序与积累，适合稳定经营、流程化项目与长期财务规划。",
        "七杀" to "七杀显时，执行力、决断力和压强都在，越在目标明确的场景越能出成绩。",
        "正官" to "正官得位，规则意识、职业形象与责任感较强，适合制度化、专业化路径。",
        "偏印" to "偏印旺时，学习快、转化快，适合研究、顾问、策略类工作，但要防想太多。",
        "正印" to "正印稳定，贵人与资源支持感较好，适合知识、教育、服务和品牌沉淀。",
    )

    fun buildSections(
        dayMaster: String,
        dayMasterElement: Element,
        season: String,
        strengthLevel: StrengthLevel,
        dominantTenGods: List<String>,
        favorableElements: List<Element>,
        cautionElements: List<Element>,
        fiveElements: List<ElementStat>,
        pillars: List<PillarData>,
        taiYuan: String,
        mingGong: String,
        shenGong: String,
        currentFortune: FortunePeriod?,
        annualFortunes: List<AnnualFortune>,
        currentYear: Int,
    ): List<AnalysisSection> {
        val strongest = fiveElements.maxByOrNull { it.score }?.element ?: dayMasterElement
        val weakest = fiveElements.minByOrNull { it.score }?.element ?: dayMasterElement
        val dominantTenGodText = dominantTenGods.joinToString("、")
        val favorableText = favorableElements.joinToString("、") { it.label }
        val cautionText = cautionElements.joinToString("、") { it.label }
        val xunKongSummary = pillars.joinToString("；") { "${it.label}${it.xunKong}" }
        val annualSummary = if (annualFortunes.isEmpty()) {
            "当前还未形成明确的年度流转列表，可等进入稳定大运后再结合流年细看。"
        } else {
            annualFortunes.joinToString("；") { "${it.year}年${it.ganZhi}：${it.hint}" }
        }

        return listOf(
            AnalysisSection(
                title = "命盘分析",
                paragraphs = listOf(
                    "日主为$dayMaster，五行属${dayMasterElement.label}，生于$season，整体格局偏${strengthLevel.label}。${stemTraits[dayMaster].orEmpty()}",
                    "五行分布中以${strongest.label}最显，${weakest.label}相对偏弱，喜用更偏向${favorableText}，平时需要节制${cautionText}的过度牵引。",
                    if (dominantTenGods.isEmpty()) {
                        "十神分布较均衡，说明命局没有单一信号过强，更适合走稳中求进的路线。"
                    } else {
                        "十神重点落在$dominantTenGodText，说明人生课题常围绕这几类能量展开。${dominantTenGods.joinToString(" ") { tenGodThemes[it].orEmpty() }}"
                    },
                ),
            ),
            AnalysisSection(
                title = "本命论断",
                paragraphs = listOf(
                    "个性上更适合在“先判断大方向，再分阶段推进”的节奏中发力。若环境允许独立决策，命局优势会更容易被放大。",
                    buildCareerLine(dayMasterElement, dominantTenGods, favorableElements),
                    buildRelationshipLine(strengthLevel, dominantTenGods),
                    buildHealthLine(strongest, weakest),
                ),
            ),
            AnalysisSection(
                title = "传统论断",
                paragraphs = listOf(
                    "胎元为$taiYuan，命宫为$mingGong，身宫为$shenGong。传统命理会把这三项视作先天气质、运势落点与后天行事风格的补充参考。",
                    "四柱旬空为$xunKongSummary。旬空出现在哪一柱，往往提示那一柱对应的人事主题容易出现延后、反复确认或先虚后实的情况。",
                    "命局若能在${favorableText}相关的环境中用力，通常更容易把原局优势化成可持续成果；若长期陷入${cautionText}过重的局面，则宜放慢节奏、先扶正核心状态。",
                ),
            ),
            AnalysisSection(
                title = "流运分析",
                paragraphs = listOf(
                    currentFortune?.let {
                        "${currentYear}年前后正在经历${it.label}（${it.ganZhi}），对应年龄段约为${it.startAge}-${it.endAge}岁。${it.brief}"
                    } ?: "当前未定位到明确的大运区间，可先以原局喜忌作为年度决策基准。",
                    "未来几年可优先关注与${favorableText}相关的机会窗口，例如学习进修、职业升级、资源整合或项目变现；遇到${cautionText}偏重的年份，则更适合做结构优化与风险控制。",
                    annualSummary,
                ),
            ),
        )
    }

    private fun buildCareerLine(
        dayMasterElement: Element,
        dominantTenGods: List<String>,
        favorableElements: List<Element>,
    ): String {
        val direction = when (dayMasterElement) {
            Element.WOOD -> "教育培训、策划咨询、产品设计、组织发展"
            Element.FIRE -> "品牌传播、内容表达、市场公关、培训演讲"
            Element.EARTH -> "项目管理、地产家居、供应链、财务行政"
            Element.METAL -> "法务审计、品质管理、技术研发、结构设计"
            Element.WATER -> "咨询顾问、传媒流通、跨境贸易、数据研究"
        }
        val strategy = when {
            dominantTenGods.any { it.contains("官") || it.contains("杀") } -> "适合进入标准清晰、晋升路径明确的体系，先建立专业权威。"
            dominantTenGods.any { it.contains("财") } -> "适合把资源、人脉与交易能力变成成果，项目制和商务型场景更容易见效。"
            dominantTenGods.any { it.contains("食") || it.contains("伤") } -> "适合做输出驱动型岗位，把表达、创意和方法论沉淀成产品。"
            else -> "适合从长期积累中建立壁垒，先把专业深度做出来，再扩大外部影响。"
        }
        return "事业上宜重点关注$direction。喜用偏${favorableElements.joinToString("、") { it.label }}时，$strategy"
    }

    private fun buildRelationshipLine(
        strengthLevel: StrengthLevel,
        dominantTenGods: List<String>,
    ): String {
        val base = when (strengthLevel) {
            StrengthLevel.STRONG -> "原局主观能量较足，关系里要学会留白与倾听，避免凡事都自己扛。"
            StrengthLevel.BALANCED -> "命局张弛较匀，关系经营更适合走稳定、循序渐进的方式。"
            StrengthLevel.WEAK -> "原局对外界反馈较敏感，关系里越是边界清晰、节奏稳定，越能发挥长处。"
        }
        val extra = when {
            dominantTenGods.any { it == "比肩" || it == "劫财" } -> "同辈影响力较强，合作或亲密关系中要提前谈好权责与财务边界。"
            dominantTenGods.any { it == "正官" || it == "七杀" } -> "容易被责任感或标准感牵动，择偶与合作对象往往重视靠谱与执行力。"
            dominantTenGods.any { it == "食神" || it == "伤官" } -> "沟通表达是优势，也是磨合重点，情绪上来时宜先降速再谈结论。"
            else -> "关系质量与日常节奏息息相关，越稳定的生活结构，越能托住感情表现。"
        }
        return "$base$extra"
    }

    private fun buildHealthLine(strongest: Element, weakest: Element): String {
        val strongestHint = when (strongest) {
            Element.WOOD -> "木气偏旺时，情绪起伏与筋骨劳损要多留意。"
            Element.FIRE -> "火气偏旺时，睡眠、心火和节律管理要格外注意。"
            Element.EARTH -> "土气偏旺时，饮食负担、脾胃和久坐问题更值得关注。"
            Element.METAL -> "金气偏旺时，呼吸系统、皮肤与压力型紧绷感要及时疏解。"
            Element.WATER -> "水气偏旺时，作息、代谢与精力波动更需要规律管理。"
        }
        val weakestHint = when (weakest) {
            Element.WOOD -> "木偏弱时，多做拉伸、步行和舒展活动，少长期郁滞。"
            Element.FIRE -> "火偏弱时，建议维持晨光、运动与社交热度，不要长期冷耗。"
            Element.EARTH -> "土偏弱时，饮食作息要稳，避免过饥过饱与过度思虑。"
            Element.METAL -> "金偏弱时，呼吸训练、力量训练和节奏感会更有帮助。"
            Element.WATER -> "水偏弱时，休息、补水和耐力恢复要放在优先级前面。"
        }
        return "健康建议以平衡五行为主。$strongestHint$weakestHint"
    }
}
