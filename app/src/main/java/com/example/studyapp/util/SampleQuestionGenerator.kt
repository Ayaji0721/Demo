package com.example.studyapp.util

import com.example.studyapp.R
import com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion
import com.example.studyapp.util.PaperMarkdownGenerator.TYPE_ANSWER
import com.example.studyapp.util.PaperMarkdownGenerator.TYPE_CHOICE
import com.example.studyapp.util.PaperMarkdownGenerator.TYPE_FILL

/**
 * 示例题目生成器 - 初三数学
 */
object SampleQuestionGenerator {

    /**
     * 生成完整的初三数学试卷题目
     */
    fun generateMathPaper(): List<PaperQuestion> {
        val questions = mutableListOf<PaperQuestion>()
        var id = 1L

        // 选择题（10道）
        questions.addAll(listOf(
            PaperQuestion(
                id = id++,
                type = TYPE_CHOICE,
                content = "下列各数中，是无理数的是（  ）",
                options = listOf("0", "√2", "1/3", "-5"),
                score = 3
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_CHOICE,
                content = "若 x² = 9，则 x 的值为（  ）",
                options = listOf("3", "-3", "±3", "9"),
                score = 3
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_CHOICE,
                content = "下列计算正确的是（  ）",
                options = listOf("a²·a³=a⁶", "(a²)³=a⁵", "a⁶÷a²=a³", "a²+a³=a⁵"),
                score = 3
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_CHOICE,
                content = "一元二次方程 x²-2x-3=0 的解是（  ）",
                options = listOf("x=1", "x=-1或x=3", "x=1或x=-3", "x=-1或x=-3"),
                score = 3
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_CHOICE,
                content = "抛物线 y=x²-4x+3 的顶点坐标是（  ）",
                options = listOf("(2,-1)", "(-2,-1)", "(2,1)", "(-2,1)"),
                score = 3
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_CHOICE,
                content = "在△ABC中，若∠A=60°，∠B=40°，则∠C=（  ）",
                options = listOf("60°", "70°", "80°", "100°"),
                score = 3
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_CHOICE,
                content = "圆的半径为3，则圆的面积为（  ）",
                options = listOf("3π", "6π", "9π", "12π"),
                score = 3
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_CHOICE,
                content = "下列图形中，既是轴对称图形又是中心对称图形的是（  ）",
                options = listOf("等边三角形", "平行四边形", "正方形", "等腰梯形"),
                score = 3
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_CHOICE,
                content = "若关于x的方程 x²+2x+k=0 有两个不相等的实数根，则k的取值范围是（  ）",
                options = listOf("k<1", "k≤1", "k>1", "k≥1"),
                score = 3
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_CHOICE,
                content = "函数 y=√(x-2) 的自变量x的取值范围是（  ）",
                options = listOf("x>2", "x≥2", "x<2", "x≤2"),
                score = 3
            )
        ))

        // 填空题（6道）
        questions.addAll(listOf(
            PaperQuestion(
                id = id++,
                type = TYPE_FILL,
                content = "计算：√8 + √2 = ______",
                score = 3
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_FILL,
                content = "分解因式：x² - 4 = ______",
                score = 3
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_FILL,
                content = "若 a + b = 5，ab = 6，则 a² + b² = ______",
                score = 3
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_FILL,
                content = "已知正比例函数 y = kx 的图象经过点(2, 6)，则 k = ______",
                score = 3
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_FILL,
                content = "在直角三角形中，两直角边分别为3和4，则斜边长为______",
                score = 3
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_FILL,
                content = "若圆锥的底面半径为3，母线长为5，则圆锥的侧面积为______",
                score = 3
            )
        ))

        // 解答题（6道，带示意图）
        questions.addAll(listOf(
            PaperQuestion(
                id = id++,
                type = TYPE_ANSWER,
                content = "计算：(√3 + √2)(√3 - √2) + (√5)²",
                score = 8,
                answerSpace = 4
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_ANSWER,
                content = "解方程：x² - 5x + 6 = 0",
                score = 8,
                answerSpace = 5
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_ANSWER,
                content = "已知二次函数 y = x² - 2x - 3，求：\n(1) 该函数图象的顶点坐标；\n(2) 该函数图象与x轴的交点坐标。",
                score = 10,
                answerSpace = 6,
                diagramResId = R.drawable.diagram_parabola
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_ANSWER,
                content = "如图，在△ABC中，AB=AC，D是BC的中点，求证：AD⊥BC。",
                score = 10,
                answerSpace = 6,
                diagramResId = R.drawable.diagram_triangle
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_ANSWER,
                content = "如图，在△ABC中，∠ACB=90°，CD⊥AB于D，求证：CD²=AD·DB",
                score = 12,
                answerSpace = 7,
                diagramResId = R.drawable.diagram_right_triangle
            ),
            PaperQuestion(
                id = id++,
                type = TYPE_ANSWER,
                content = "如图，在平行四边形ABCD中，E、F分别是AD、BC的中点，连接BE、DF。\n求证：四边形BFDE是平行四边形。",
                score = 14,
                answerSpace = 8,
                diagramResId = R.drawable.diagram_parallelogram
            )
        ))

        return questions
    }

    /**
     * 生成简单的示例题目（用于快速测试）
     */
    fun generateSimpleSample(): List<PaperQuestion> {
        return listOf(
            PaperQuestion(
                id = 1,
                type = TYPE_CHOICE,
                content = "1 + 1 = ?",
                options = listOf("1", "2", "3", "4"),
                score = 3
            ),
            PaperQuestion(
                id = 2,
                type = TYPE_CHOICE,
                content = "下列哪个是质数？",
                options = listOf("4", "6", "7", "9"),
                score = 3
            ),
            PaperQuestion(
                id = 3,
                type = TYPE_FILL,
                content = "2 × 3 = ______",
                score = 3
            ),
            PaperQuestion(
                id = 4,
                type = TYPE_ANSWER,
                content = "计算：12 ÷ 4 + 5 × 2",
                score = 10,
                answerSpace = 4
            )
        )
    }
}
