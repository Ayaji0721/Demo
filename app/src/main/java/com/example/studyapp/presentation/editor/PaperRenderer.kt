package com.example.studyapp.presentation.editor

import android.content.Context
import android.graphics.Typeface
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import coil.load
import com.example.studyapp.databinding.ItemPaperPageBinding
import com.example.studyapp.databinding.ItemPaperQuestionBinding
import com.example.studyapp.util.PaperMarkdownGenerator.PaperConfig
import com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion
import com.example.studyapp.util.PaperMarkdownGenerator.TYPE_ANSWER
import com.example.studyapp.util.PaperMarkdownGenerator.TYPE_CHOICE
import com.example.studyapp.util.PaperMarkdownGenerator.TYPE_FILL

/**
 * 试卷渲染器 - 生成真实考试试卷样式的视图
 */
class PaperRenderer(
    private val context: Context,
    private val onQuestionClick: (PaperQuestion) -> Unit,
    private val onQuestionLongClick: (PaperQuestion, View) -> Unit,
    private val onDialogDismiss: (() -> Unit)? = null
) {

    private val inflater = LayoutInflater.from(context)

    // 页面高度限制（dp）
    private val pageHeightDp = 480

    // 每行高度估算（dp）
    private val lineHeightDp = 14

    // 选项长度阈值
    private val maxLengthForOneRow = 6    // 一行4个
    private val maxLengthForTwoRows = 15  // 两行各2个

    private var pageNumber = 0
    
    // 是否为导出模式（导出时不显示边框）
    private var isExportMode = false

    /**
     * 渲染完整试卷到容器
     * @param exportMode 导出模式下不显示题目边框
     */
    fun render(
        container: LinearLayout,
        config: PaperConfig,
        questions: List<PaperQuestion>,
        exportMode: Boolean = false
    ) {
        isExportMode = exportMode
        container.removeAllViews()
        pageNumber = 0

        val choiceQuestions = questions.filter { it.type == TYPE_CHOICE }
        val fillQuestions = questions.filter { it.type == TYPE_FILL }
        val answerQuestions = questions.filter { it.type == TYPE_ANSWER }

        // 创建第一页
        var currentPage = createNewPage(container)
        var currentHeight = 0

        // 添加试卷头部
        val headerHeight = addHeader(currentPage, config)
        currentHeight += headerHeight

        // 一、选择题
        if (choiceQuestions.isNotEmpty()) {
            val sectionHeight = addSectionTitle(currentPage, "一、选择题", choiceQuestions.size)
            currentHeight += sectionHeight

            var questionNum = 1
            for (question in choiceQuestions) {
                val estimatedHeight = estimateQuestionHeight(question)

                if (currentHeight + estimatedHeight > pageHeightDp) {
                    currentPage = createNewPage(container)
                    currentHeight = 0
                }

                addQuestion(currentPage, question, questionNum)
                currentHeight += estimatedHeight
                questionNum++
            }
        }

        // 二、填空题
        if (fillQuestions.isNotEmpty()) {
            val sectionHeight = 24
            if (currentHeight + sectionHeight > pageHeightDp) {
                currentPage = createNewPage(container)
                currentHeight = 0
            }

            addSectionTitle(currentPage, "二、填空题", fillQuestions.size)
            currentHeight += sectionHeight

            var questionNum = choiceQuestions.size + 1
            for (question in fillQuestions) {
                val estimatedHeight = estimateQuestionHeight(question)

                if (currentHeight + estimatedHeight > pageHeightDp) {
                    currentPage = createNewPage(container)
                    currentHeight = 0
                }

                addQuestion(currentPage, question, questionNum)
                currentHeight += estimatedHeight
                questionNum++
            }
        }

        // 三、解答题
        if (answerQuestions.isNotEmpty()) {
            val sectionHeight = 24
            if (currentHeight + sectionHeight > pageHeightDp) {
                currentPage = createNewPage(container)
                currentHeight = 0
            }

            addSectionTitle(currentPage, "三、解答题", answerQuestions.size)
            currentHeight += sectionHeight

            var questionNum = choiceQuestions.size + fillQuestions.size + 1
            for (question in answerQuestions) {
                val estimatedHeight = estimateQuestionHeight(question)

                if (currentHeight + estimatedHeight > pageHeightDp) {
                    currentPage = createNewPage(container)
                    currentHeight = 0
                }

                addQuestion(currentPage, question, questionNum)
                currentHeight += estimatedHeight
                questionNum++
            }
        }
    }

    private fun createNewPage(container: LinearLayout): LinearLayout {
        pageNumber++
        val pageBinding = ItemPaperPageBinding.inflate(inflater, container, false)
        pageBinding.tvPageNumber.text = "第 $pageNumber 页"
        // 只在导出模式显示页脚
        pageBinding.pageFooter.isVisible = isExportMode
        container.addView(pageBinding.root)
        return pageBinding.pageContent
    }

    private fun addHeader(page: LinearLayout, config: PaperConfig): Int {
        val titleView = TextView(context).apply {
            text = config.title
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setTextColor(0xFF333333.toInt())
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        page.addView(titleView)

        val subtitleView = TextView(context).apply {
            text = config.subtitle
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            setTextColor(0xFF666666.toInt())
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(4)
            }
        }
        page.addView(subtitleView)

        val divider = View(context).apply {
            setBackgroundColor(0xFF333333.toInt())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(1)
            ).apply {
                topMargin = dpToPx(12)
                bottomMargin = dpToPx(12)
            }
        }
        page.addView(divider)

        return 60
    }

    private fun addSectionTitle(page: LinearLayout, title: String, count: Int): Int {
        val sectionView = TextView(context).apply {
            text = "$title（共${count}题）"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            setTextColor(0xFF333333.toInt())
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(8)
                bottomMargin = dpToPx(6)
            }
        }
        page.addView(sectionView)
        return 24
    }

    private fun addQuestion(page: LinearLayout, question: PaperQuestion, num: Int) {
        val binding = ItemPaperQuestionBinding.inflate(inflater, page, false)

        // 显示题目内容
        binding.tvQuestion.text = "$num. ${question.content}"
        
        // 导出模式下隐藏边框
        if (isExportMode) {
            binding.contentLayout.background = null
        }

        // 显示题目图片
        if (!question.imageUrl.isNullOrEmpty()) {
            binding.ivQuestionImage.isVisible = true
            binding.ivQuestionImage.load(question.imageUrl) { crossfade(true) }
        } else {
            binding.ivQuestionImage.isVisible = false
        }

        // 选择题显示选项
        if (question.type == TYPE_CHOICE) {
            // 检查是否有选项图片
            if (!question.optionImages.isNullOrEmpty() && question.optionImages.size >= 4) {
                showImageOptions(binding, question.optionImages)
            } else if (!question.options.isNullOrEmpty()) {
                showTextOptions(binding, question.options)
            }
        }

        // 解答题预留答题空间
        if (question.type == TYPE_ANSWER) {
            binding.answerArea.isVisible = true
            val answerHeight = dpToPx(question.answerSpace * lineHeightDp)
            
            // 设置作答区高度
            binding.answerSpace.layoutParams = LinearLayout.LayoutParams(
                0,
                answerHeight,
                1f
            )
            
            // 显示示意图
            if (question.diagramResId != 0) {
                binding.diagramContainer.isVisible = true
                binding.ivDiagram.setImageResource(question.diagramResId)
            } else {
                binding.diagramContainer.isVisible = false
            }
        } else {
            binding.answerArea.isVisible = false
        }

        // 导出模式下不需要点击事件
        if (!isExportMode) {
            binding.contentLayout.setOnClickListener {
                binding.selectionBorder.isVisible = true
                onQuestionClick(question)
            }

            binding.contentLayout.setOnLongClickListener {
                binding.selectionBorder.isVisible = true
                onQuestionLongClick(question, binding.root)
                true
            }
        }

        page.addView(binding.root)
    }

    private fun showTextOptions(binding: ItemPaperQuestionBinding, options: List<String>) {
        val maxLen = options.maxOfOrNull { it.length } ?: 0
        val layout = getOptionsLayout(maxLen)

        binding.optionsOneRow.isVisible = false
        binding.optionsTwoRows.isVisible = false
        binding.optionsFourRows.isVisible = false
        binding.optionsImages.isVisible = false

        when (layout) {
            OptionsLayout.ONE_ROW -> {
                binding.optionsOneRow.isVisible = true
                binding.tv1rA.text = if (options.size > 0) "A.${options[0]}" else ""
                binding.tv1rB.text = if (options.size > 1) "B.${options[1]}" else ""
                binding.tv1rC.text = if (options.size > 2) "C.${options[2]}" else ""
                binding.tv1rD.text = if (options.size > 3) "D.${options[3]}" else ""
            }
            OptionsLayout.TWO_ROWS -> {
                binding.optionsTwoRows.isVisible = true
                binding.tv2rA.text = if (options.size > 0) "A.${options[0]}" else ""
                binding.tv2rB.text = if (options.size > 1) "B.${options[1]}" else ""
                binding.tv2rC.text = if (options.size > 2) "C.${options[2]}" else ""
                binding.tv2rD.text = if (options.size > 3) "D.${options[3]}" else ""
            }
            OptionsLayout.FOUR_ROWS -> {
                binding.optionsFourRows.isVisible = true
                binding.tv4rA.text = if (options.size > 0) "A. ${options[0]}" else ""
                binding.tv4rB.text = if (options.size > 1) "B. ${options[1]}" else ""
                binding.tv4rC.text = if (options.size > 2) "C. ${options[2]}" else ""
                binding.tv4rD.text = if (options.size > 3) "D. ${options[3]}" else ""
            }
        }
    }

    private fun showImageOptions(binding: ItemPaperQuestionBinding, imageUrls: List<String>) {
        binding.optionsOneRow.isVisible = false
        binding.optionsTwoRows.isVisible = false
        binding.optionsFourRows.isVisible = false
        binding.optionsImages.isVisible = true

        if (imageUrls.size > 0) binding.ivOptA.load(imageUrls[0]) { crossfade(true) }
        if (imageUrls.size > 1) binding.ivOptB.load(imageUrls[1]) { crossfade(true) }
        if (imageUrls.size > 2) binding.ivOptC.load(imageUrls[2]) { crossfade(true) }
        if (imageUrls.size > 3) binding.ivOptD.load(imageUrls[3]) { crossfade(true) }
    }

    private fun getOptionsLayout(maxOptionLength: Int): OptionsLayout {
        return when {
            maxOptionLength <= maxLengthForOneRow -> OptionsLayout.ONE_ROW
            maxOptionLength <= maxLengthForTwoRows -> OptionsLayout.TWO_ROWS
            else -> OptionsLayout.FOUR_ROWS
        }
    }

    private enum class OptionsLayout {
        ONE_ROW, TWO_ROWS, FOUR_ROWS
    }

    private fun estimateQuestionHeight(question: PaperQuestion): Int {
        var height = lineHeightDp * 2

        val contentLines = (question.content.length / 30) + 1
        height += contentLines * lineHeightDp

        if (!question.imageUrl.isNullOrEmpty()) {
            height += 70
        }

        if (question.type == TYPE_CHOICE) {
            if (!question.optionImages.isNullOrEmpty()) {
                height += 80
            } else if (!question.options.isNullOrEmpty()) {
                val maxLen = question.options.maxOfOrNull { it.length } ?: 0
                height += when (getOptionsLayout(maxLen)) {
                    OptionsLayout.ONE_ROW -> lineHeightDp
                    OptionsLayout.TWO_ROWS -> lineHeightDp * 2
                    OptionsLayout.FOUR_ROWS -> lineHeightDp * 4
                }
            }
        }

        if (question.type == TYPE_ANSWER) {
            height += question.answerSpace * lineHeightDp
        }

        return height
    }

    private fun dpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            context.resources.displayMetrics
        ).toInt()
    }
}
