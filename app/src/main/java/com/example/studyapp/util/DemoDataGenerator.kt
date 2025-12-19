package com.example.studyapp.util

import com.example.studyapp.data.local.entity.PaperEntity
import com.example.studyapp.data.local.entity.QuestionEntity
import com.google.gson.Gson

/**
 * 演示数据生成器
 * 生成初三数学试卷和题目数据
 */
object DemoDataGenerator {

    private val gson = Gson()

    /**
     * 生成示例试卷列表（书包中的试卷）
     */
    fun generateDemoPapers(): List<PaperEntity> {
        return listOf(
            // 空白试卷 - 书包中
            PaperEntity(
                name = "数学周测",
                type = PaperEntity.TYPE_EXAM,
                description = "（初三年级）",
                questionIds = "[]",
                questionCount = 0,
                totalScore = 100,
                subject = "MATH",
                grade = 9,
                duration = 90,
                status = PaperEntity.STATUS_DRAFT,
                isInBag = true
            ),
            // 我的练习 - 书包中
            PaperEntity(
                name = "我的练习",
                type = PaperEntity.TYPE_PRACTICE,
                description = "（自定义练习）",
                questionIds = "[]",
                questionCount = 0,
                totalScore = 50,
                subject = "MATH",
                grade = 9,
                duration = 30,
                status = PaperEntity.STATUS_DRAFT,
                isInBag = true
            )
        )
    }
    
    /**
     * 生成试卷库中的试卷
     */
    fun generateLibraryPapers(): List<PaperEntity> {
        val mathQuestions = SampleQuestionGenerator.generateMathPaper()
        val mathQuestionsJson = gson.toJson(mathQuestions)

        // 二次函数专题题目
        val quadraticQuestions = generateQuadraticQuestions()
        val quadraticJson = gson.toJson(quadraticQuestions)

        // 几何证明专题题目
        val geometryQuestions = generateGeometryQuestions()
        val geometryJson = gson.toJson(geometryQuestions)

        return listOf(
            // 数学期中试卷 - 试卷库
            PaperEntity(
                name = "初三数学期中考试",
                type = PaperEntity.TYPE_EXAM,
                description = "（初三年级）",
                questionIds = mathQuestionsJson,
                questionCount = mathQuestions.size,
                totalScore = 120,
                subject = "MATH",
                grade = 9,
                duration = 120,
                status = PaperEntity.STATUS_PUBLISHED,
                isInBag = false
            ),
            // 二次函数专题 - 试卷库
            PaperEntity(
                name = "二次函数专题训练",
                type = PaperEntity.TYPE_EXAM,
                description = "（第22章）",
                questionIds = quadraticJson,
                questionCount = quadraticQuestions.size,
                totalScore = 80,
                subject = "MATH",
                grade = 9,
                duration = 60,
                status = PaperEntity.STATUS_PUBLISHED,
                isInBag = false
            ),
            // 几何证明专题 - 试卷库
            PaperEntity(
                name = "几何证明综合",
                type = PaperEntity.TYPE_EXAM,
                description = "（全等与相似）",
                questionIds = geometryJson,
                questionCount = geometryQuestions.size,
                totalScore = 60,
                subject = "MATH",
                grade = 9,
                duration = 45,
                status = PaperEntity.STATUS_PUBLISHED,
                isInBag = false
            ),
            // 一元二次方程 - 试卷库
            PaperEntity(
                name = "一元二次方程测试",
                type = PaperEntity.TYPE_TEST,
                description = "（第21章）",
                questionIds = "[]",
                questionCount = 0,
                totalScore = 100,
                subject = "MATH",
                grade = 9,
                duration = 60,
                status = PaperEntity.STATUS_PUBLISHED,
                isInBag = false
            ),
            // 圆的性质 - 试卷库
            PaperEntity(
                name = "圆的性质专题",
                type = PaperEntity.TYPE_EXAM,
                description = "（第24章）",
                questionIds = "[]",
                questionCount = 0,
                totalScore = 80,
                subject = "MATH",
                grade = 9,
                duration = 50,
                status = PaperEntity.STATUS_PUBLISHED,
                isInBag = false
            )
        )
    }

    /**
     * 生成题库题目
     */
    fun generateDemoQuestions(): List<QuestionEntity> {
        val questions = mutableListOf<QuestionEntity>()
        
        // 选择题
        questions.addAll(listOf(
            QuestionEntity(
                content = "下列各数中，是无理数的是（  ）\nA. 0  B. √2  C. 1/3  D. -5",
                type = QuestionEntity.TYPE_CHOICE,
                subject = QuestionEntity.SUBJECT_MATH,
                grade = 9,
                difficulty = QuestionEntity.DIFFICULTY_EASY,
                answer = "B",
                analysis = "无理数是无限不循环小数，√2是无理数",
                options = gson.toJson(listOf("0", "√2", "1/3", "-5")),
                knowledgePoints = gson.toJson(listOf("实数", "无理数")),
                images = "[]",
                source = "MANUAL"
            ),
            QuestionEntity(
                content = "若 x² = 9，则 x 的值为（  ）\nA. 3  B. -3  C. ±3  D. 9",
                type = QuestionEntity.TYPE_CHOICE,
                subject = QuestionEntity.SUBJECT_MATH,
                grade = 9,
                difficulty = QuestionEntity.DIFFICULTY_EASY,
                answer = "C",
                analysis = "x² = 9，则 x = ±3",
                options = gson.toJson(listOf("3", "-3", "±3", "9")),
                knowledgePoints = gson.toJson(listOf("二次根式", "平方根")),
                images = "[]",
                source = "MANUAL"
            ),
            QuestionEntity(
                content = "一元二次方程 x²-2x-3=0 的解是（  ）\nA. x=1  B. x=-1或x=3  C. x=1或x=-3  D. x=-1或x=-3",
                type = QuestionEntity.TYPE_CHOICE,
                subject = QuestionEntity.SUBJECT_MATH,
                grade = 9,
                difficulty = QuestionEntity.DIFFICULTY_MEDIUM,
                answer = "B",
                analysis = "因式分解：(x+1)(x-3)=0，所以x=-1或x=3",
                options = gson.toJson(listOf("x=1", "x=-1或x=3", "x=1或x=-3", "x=-1或x=-3")),
                knowledgePoints = gson.toJson(listOf("一元二次方程", "因式分解")),
                images = "[]",
                source = "MANUAL"
            ),
            QuestionEntity(
                content = "抛物线 y=x²-4x+3 的顶点坐标是（  ）\nA. (2,-1)  B. (-2,-1)  C. (2,1)  D. (-2,1)",
                type = QuestionEntity.TYPE_CHOICE,
                subject = QuestionEntity.SUBJECT_MATH,
                grade = 9,
                difficulty = QuestionEntity.DIFFICULTY_MEDIUM,
                answer = "A",
                analysis = "配方：y=(x-2)²-1，顶点坐标为(2,-1)",
                options = gson.toJson(listOf("(2,-1)", "(-2,-1)", "(2,1)", "(-2,1)")),
                knowledgePoints = gson.toJson(listOf("二次函数", "顶点式")),
                images = "[]",
                source = "MANUAL"
            ),
            QuestionEntity(
                content = "若关于x的方程 x²+2x+k=0 有两个不相等的实数根，则k的取值范围是（  ）\nA. k<1  B. k≤1  C. k>1  D. k≥1",
                type = QuestionEntity.TYPE_CHOICE,
                subject = QuestionEntity.SUBJECT_MATH,
                grade = 9,
                difficulty = QuestionEntity.DIFFICULTY_MEDIUM,
                answer = "A",
                analysis = "Δ=4-4k>0，解得k<1",
                options = gson.toJson(listOf("k<1", "k≤1", "k>1", "k≥1")),
                knowledgePoints = gson.toJson(listOf("一元二次方程", "判别式")),
                images = "[]",
                source = "MANUAL"
            )
        ))
        
        // 填空题
        questions.addAll(listOf(
            QuestionEntity(
                content = "计算：√8 + √2 = ______",
                type = QuestionEntity.TYPE_FILL,
                subject = QuestionEntity.SUBJECT_MATH,
                grade = 9,
                difficulty = QuestionEntity.DIFFICULTY_EASY,
                answer = "3√2",
                analysis = "√8 = 2√2，所以 √8 + √2 = 2√2 + √2 = 3√2",
                options = null,
                knowledgePoints = gson.toJson(listOf("二次根式", "根式运算")),
                images = "[]",
                source = "MANUAL"
            ),
            QuestionEntity(
                content = "分解因式：x² - 4 = ______",
                type = QuestionEntity.TYPE_FILL,
                subject = QuestionEntity.SUBJECT_MATH,
                grade = 9,
                difficulty = QuestionEntity.DIFFICULTY_EASY,
                answer = "(x+2)(x-2)",
                analysis = "平方差公式：a²-b²=(a+b)(a-b)",
                options = null,
                knowledgePoints = gson.toJson(listOf("因式分解", "平方差公式")),
                images = "[]",
                source = "MANUAL"
            ),
            QuestionEntity(
                content = "若 a + b = 5，ab = 6，则 a² + b² = ______",
                type = QuestionEntity.TYPE_FILL,
                subject = QuestionEntity.SUBJECT_MATH,
                grade = 9,
                difficulty = QuestionEntity.DIFFICULTY_MEDIUM,
                answer = "13",
                analysis = "a² + b² = (a+b)² - 2ab = 25 - 12 = 13",
                options = null,
                knowledgePoints = gson.toJson(listOf("完全平方公式", "代数恒等式")),
                images = "[]",
                source = "MANUAL"
            ),
            QuestionEntity(
                content = "在直角三角形中，两直角边分别为3和4，则斜边长为______",
                type = QuestionEntity.TYPE_FILL,
                subject = QuestionEntity.SUBJECT_MATH,
                grade = 9,
                difficulty = QuestionEntity.DIFFICULTY_EASY,
                answer = "5",
                analysis = "勾股定理：c² = a² + b² = 9 + 16 = 25，c = 5",
                options = null,
                knowledgePoints = gson.toJson(listOf("勾股定理", "直角三角形")),
                images = "[]",
                source = "MANUAL"
            )
        ))
        
        // 解答题
        questions.addAll(listOf(
            QuestionEntity(
                content = "解方程：x² - 5x + 6 = 0",
                type = QuestionEntity.TYPE_ANSWER,
                subject = QuestionEntity.SUBJECT_MATH,
                grade = 9,
                difficulty = QuestionEntity.DIFFICULTY_EASY,
                answer = "x₁ = 2, x₂ = 3",
                analysis = "因式分解：(x-2)(x-3)=0\n所以 x-2=0 或 x-3=0\n解得 x₁=2, x₂=3",
                options = null,
                knowledgePoints = gson.toJson(listOf("一元二次方程", "因式分解法")),
                images = "[]",
                source = "MANUAL"
            ),
            QuestionEntity(
                content = "已知二次函数 y = x² - 2x - 3，求：\n(1) 该函数图象的顶点坐标；\n(2) 该函数图象与x轴的交点坐标。",
                type = QuestionEntity.TYPE_ANSWER,
                subject = QuestionEntity.SUBJECT_MATH,
                grade = 9,
                difficulty = QuestionEntity.DIFFICULTY_MEDIUM,
                answer = "(1) 顶点坐标为(1, -4)\n(2) 与x轴交点为(-1, 0)和(3, 0)",
                analysis = "(1) 配方：y = (x-1)² - 4，顶点为(1, -4)\n(2) 令y=0，x²-2x-3=0，(x+1)(x-3)=0，x=-1或x=3",
                options = null,
                knowledgePoints = gson.toJson(listOf("二次函数", "顶点式", "与坐标轴交点")),
                images = "[]",
                source = "MANUAL"
            ),
            QuestionEntity(
                content = "在△ABC中，AB=AC，D是BC的中点，求证：AD⊥BC。",
                type = QuestionEntity.TYPE_ANSWER,
                subject = QuestionEntity.SUBJECT_MATH,
                grade = 9,
                difficulty = QuestionEntity.DIFFICULTY_MEDIUM,
                answer = "AD⊥BC",
                analysis = "证明：在△ABD和△ACD中\nAB = AC（已知）\nBD = CD（D是BC中点）\nAD = AD（公共边）\n∴ △ABD ≌ △ACD（SSS）\n∴ ∠ADB = ∠ADC\n又 ∠ADB + ∠ADC = 180°\n∴ ∠ADB = ∠ADC = 90°\n∴ AD⊥BC",
                options = null,
                knowledgePoints = gson.toJson(listOf("等腰三角形", "全等三角形", "垂直")),
                images = "[]",
                source = "MANUAL"
            )
        ))
        
        return questions
    }

    /**
     * 生成二次函数专题题目
     */
    private fun generateQuadraticQuestions(): List<PaperMarkdownGenerator.PaperQuestion> {
        var id = 100L
        return listOf(
            PaperMarkdownGenerator.PaperQuestion(
                id = id++,
                type = PaperMarkdownGenerator.TYPE_CHOICE,
                content = "抛物线 y = 2x² 的开口方向和对称轴分别是（  ）",
                options = listOf("向上，x轴", "向上，y轴", "向下，x轴", "向下，y轴"),
                score = 3
            ),
            PaperMarkdownGenerator.PaperQuestion(
                id = id++,
                type = PaperMarkdownGenerator.TYPE_CHOICE,
                content = "将抛物线 y = x² 向右平移2个单位，再向上平移3个单位，得到的抛物线是（  ）",
                options = listOf("y = (x-2)² + 3", "y = (x+2)² + 3", "y = (x-2)² - 3", "y = (x+2)² - 3"),
                score = 3
            ),
            PaperMarkdownGenerator.PaperQuestion(
                id = id++,
                type = PaperMarkdownGenerator.TYPE_CHOICE,
                content = "二次函数 y = ax² + bx + c 的图象如图所示，则下列结论正确的是（  ）",
                options = listOf("a > 0", "c < 0", "b² - 4ac < 0", "a + b + c > 0"),
                score = 3
            ),
            PaperMarkdownGenerator.PaperQuestion(
                id = id++,
                type = PaperMarkdownGenerator.TYPE_FILL,
                content = "抛物线 y = x² - 6x + 5 的顶点坐标是______",
                score = 4
            ),
            PaperMarkdownGenerator.PaperQuestion(
                id = id++,
                type = PaperMarkdownGenerator.TYPE_FILL,
                content = "若抛物线 y = x² + bx + c 经过点(1, 0)和(3, 0)，则 b = ______, c = ______",
                score = 4
            ),
            PaperMarkdownGenerator.PaperQuestion(
                id = id++,
                type = PaperMarkdownGenerator.TYPE_ANSWER,
                content = "已知二次函数 y = x² - 4x + 3\n(1) 将其化为顶点式；\n(2) 写出顶点坐标、对称轴和开口方向；\n(3) 画出该函数的图象。",
                score = 10,
                answerSpace = 8
            ),
            PaperMarkdownGenerator.PaperQuestion(
                id = id++,
                type = PaperMarkdownGenerator.TYPE_ANSWER,
                content = "已知抛物线 y = ax² + bx + c 经过A(-1, 0)、B(3, 0)、C(0, -3)三点。\n(1) 求抛物线的解析式；\n(2) 求抛物线的顶点坐标。",
                score = 12,
                answerSpace = 8
            ),
            PaperMarkdownGenerator.PaperQuestion(
                id = id++,
                type = PaperMarkdownGenerator.TYPE_ANSWER,
                content = "某商品的进价为每件40元，售价为每件50元，每天可售出100件。现在采取降价促销的方式，每降价1元，每天可多售出10件。设每件降价x元。\n(1) 用含x的代数式表示每天的销售量和每件的利润；\n(2) 每件降价多少元时，每天的利润最大？最大利润是多少？",
                score = 14,
                answerSpace = 10
            )
        )
    }

    /**
     * 生成几何证明专题题目
     */
    private fun generateGeometryQuestions(): List<PaperMarkdownGenerator.PaperQuestion> {
        var id = 200L
        return listOf(
            PaperMarkdownGenerator.PaperQuestion(
                id = id++,
                type = PaperMarkdownGenerator.TYPE_CHOICE,
                content = "下列条件中，能判定两个三角形全等的是（  ）",
                options = listOf("两边和一角对应相等", "两角和一边对应相等", "三个角对应相等", "两边和其中一边的对角对应相等"),
                score = 3
            ),
            PaperMarkdownGenerator.PaperQuestion(
                id = id++,
                type = PaperMarkdownGenerator.TYPE_CHOICE,
                content = "如图，在△ABC中，D、E分别是AB、AC的中点，若DE = 3，则BC = （  ）",
                options = listOf("3", "4", "5", "6"),
                score = 3
            ),
            PaperMarkdownGenerator.PaperQuestion(
                id = id++,
                type = PaperMarkdownGenerator.TYPE_FILL,
                content = "在△ABC和△DEF中，若AB = DE，BC = EF，∠B = ∠E，则△ABC ≌ △DEF，理由是______",
                score = 4
            ),
            PaperMarkdownGenerator.PaperQuestion(
                id = id++,
                type = PaperMarkdownGenerator.TYPE_FILL,
                content = "相似三角形的对应边之比为2:3，则它们的面积之比为______",
                score = 4
            ),
            PaperMarkdownGenerator.PaperQuestion(
                id = id++,
                type = PaperMarkdownGenerator.TYPE_ANSWER,
                content = "如图，在△ABC中，∠ACB = 90°，CD⊥AB于D，求证：CD² = AD·DB",
                score = 10,
                answerSpace = 8
            ),
            PaperMarkdownGenerator.PaperQuestion(
                id = id++,
                type = PaperMarkdownGenerator.TYPE_ANSWER,
                content = "如图，在平行四边形ABCD中，E、F分别是AD、BC的中点，连接BE、DF。\n求证：四边形BFDE是平行四边形。",
                score = 10,
                answerSpace = 8
            )
        )
    }
}
