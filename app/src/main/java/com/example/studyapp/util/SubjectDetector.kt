package com.example.studyapp.util

import com.example.studyapp.data.local.entity.QuestionEntity

/**
 * 学科自动识别工具
 * 根据题目内容自动判断学科
 */
object SubjectDetector {

    private val subjectKeywords = mapOf(
        QuestionEntity.SUBJECT_CHINESE to listOf(
            "词语", "成语", "拼音", "阅读", "作文", "文言文", "诗词", "古诗",
            "修辞", "句子", "段落", "标点", "字音", "字形", "近义词", "反义词",
            "课文", "朗读", "默写", "造句", "仿写"
        ),
        QuestionEntity.SUBJECT_MATH to listOf(
            "计算", "方程", "函数", "几何", "三角", "概率", "向量", "矩阵",
            "求值", "证明", "解", "图形", "面积", "体积", "周长", "角度",
            "分数", "小数", "整数", "因数", "倍数", "比例", "百分比"
        ),
        QuestionEntity.SUBJECT_ENGLISH to listOf(
            "translate", "english", "grammar", "vocabulary", "reading",
            "word", "sentence", "passage", "dialogue", "listening",
            "翻译", "英语", "单词", "语法", "时态"
        ),
        QuestionEntity.SUBJECT_PHYSICS to listOf(
            "力", "速度", "加速度", "电流", "电压", "能量", "牛顿", "功率",
            "质量", "密度", "压强", "浮力", "摩擦力", "重力", "弹力",
            "电阻", "电路", "磁场", "光", "声音", "热量", "温度"
        ),
        QuestionEntity.SUBJECT_CHEMISTRY to listOf(
            "化学", "元素", "反应", "分子", "原子", "酸碱", "氧化", "还原",
            "化合物", "离子", "溶液", "沉淀", "气体", "金属", "非金属",
            "化学式", "方程式", "摩尔", "浓度"
        ),
        QuestionEntity.SUBJECT_BIOLOGY to listOf(
            "细胞", "基因", "遗传", "生物", "蛋白质", "DNA", "RNA",
            "光合作用", "呼吸作用", "新陈代谢", "生态", "进化",
            "植物", "动物", "微生物", "器官", "组织"
        ),
        QuestionEntity.SUBJECT_HISTORY to listOf(
            "历史", "朝代", "战争", "革命", "改革", "事件", "人物",
            "古代", "近代", "现代", "世界史", "中国史",
            "秦", "汉", "唐", "宋", "明", "清"
        ),
        QuestionEntity.SUBJECT_GEOGRAPHY to listOf(
            "地理", "气候", "地形", "河流", "经纬度", "地图", "区域",
            "大陆", "海洋", "山脉", "平原", "高原", "盆地",
            "人口", "城市", "资源", "环境"
        ),
        QuestionEntity.SUBJECT_POLITICS to listOf(
            "政治", "法律", "公民", "权利", "义务", "宪法", "民主",
            "经济", "社会", "国家", "政府", "制度", "思想"
        )
    )

    /**
     * 检测学科
     * @param text 题目文本
     * @return 学科常量
     */
    fun detect(text: String): String {
        val lowerText = text.lowercase()
        var maxScore = 0
        var detectedSubject = QuestionEntity.SUBJECT_CHINESE // 默认语文

        for ((subject, keywords) in subjectKeywords) {
            var score = 0
            for (keyword in keywords) {
                if (lowerText.contains(keyword.lowercase())) {
                    score++
                }
            }
            if (score > maxScore) {
                maxScore = score
                detectedSubject = subject
            }
        }

        return detectedSubject
    }

    /**
     * 获取学科的中文名称
     */
    fun getSubjectName(subject: String): String {
        return when (subject) {
            QuestionEntity.SUBJECT_CHINESE -> "语文"
            QuestionEntity.SUBJECT_MATH -> "数学"
            QuestionEntity.SUBJECT_ENGLISH -> "英语"
            QuestionEntity.SUBJECT_PHYSICS -> "物理"
            QuestionEntity.SUBJECT_CHEMISTRY -> "化学"
            QuestionEntity.SUBJECT_BIOLOGY -> "生物"
            QuestionEntity.SUBJECT_POLITICS -> "政治"
            QuestionEntity.SUBJECT_HISTORY -> "历史"
            QuestionEntity.SUBJECT_GEOGRAPHY -> "地理"
            else -> "其他"
        }
    }

    /**
     * 获取所有学科列表
     */
    fun getAllSubjects(): List<Pair<String, String>> {
        return listOf(
            QuestionEntity.SUBJECT_CHINESE to "语文",
            QuestionEntity.SUBJECT_MATH to "数学",
            QuestionEntity.SUBJECT_ENGLISH to "英语",
            QuestionEntity.SUBJECT_PHYSICS to "物理",
            QuestionEntity.SUBJECT_CHEMISTRY to "化学",
            QuestionEntity.SUBJECT_BIOLOGY to "生物",
            QuestionEntity.SUBJECT_POLITICS to "政治",
            QuestionEntity.SUBJECT_HISTORY to "历史",
            QuestionEntity.SUBJECT_GEOGRAPHY to "地理"
        )
    }
}
