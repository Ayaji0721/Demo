package com.example.studyapp.presentation.editor

import android.content.Intent
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.studyapp.R
import com.example.studyapp.databinding.ActivityEditorBinding
import com.example.studyapp.databinding.DialogAddQuestionBinding
import com.example.studyapp.databinding.DialogPaperSettingsBinding
import com.example.studyapp.presentation.pdf.PdfViewerActivity
import com.example.studyapp.util.PaperMarkdownGenerator
import com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@AndroidEntryPoint
class EditorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditorBinding
    private val viewModel: EditorViewModel by viewModels()
    private lateinit var paperRenderer: PaperRenderer
    private var selectedQuestion: PaperQuestion? = null
    private var isReadOnly: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val paperId = intent.getLongExtra("PAPER_ID", -1)
        isReadOnly = intent.getBooleanExtra("READ_ONLY", false)
        
        if (paperId == -1L) {
            finish()
            return
        }

        setupRenderer()
        setupToolbar()
        setupButtons()
        observeData()
        viewModel.loadPaper(paperId)
        
        // 只读模式下隐藏编辑按钮
        if (isReadOnly) {
            binding.btnAddChoice.visibility = View.GONE
            binding.btnAddFill.visibility = View.GONE
            binding.btnAddAnswer.visibility = View.GONE
            binding.btnSettings.visibility = View.GONE
        }
    }

    private fun setupRenderer() {
        paperRenderer = PaperRenderer(
            context = this,
            onQuestionClick = { question ->
                selectedQuestion = question
                if (isReadOnly) {
                    showQuestionDetailDialog(question)
                } else {
                    showEditQuestionDialog(question)
                }
            },
            onQuestionLongClick = { question, view ->
                selectedQuestion = question
                if (!isReadOnly) {
                    showQuestionOptionsDialog(question)
                }
            }
        )
    }
    
    private fun clearQuestionSelection() {
        // 重新渲染以清除选中状态
        renderPaper()
    }
    
    private fun showQuestionDetailDialog(question: PaperQuestion) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_question_detail, null)
        
        val tvContent = dialogView.findViewById<android.widget.TextView>(R.id.tv_content)
        val tvAnswer = dialogView.findViewById<android.widget.TextView>(R.id.tv_answer)
        val tvAnalysis = dialogView.findViewById<android.widget.TextView>(R.id.tv_analysis)
        val tvSubject = dialogView.findViewById<android.widget.TextView>(R.id.tv_subject)
        val tvType = dialogView.findViewById<android.widget.TextView>(R.id.tv_type)
        val tvDifficulty = dialogView.findViewById<android.widget.TextView>(R.id.tv_difficulty)
        val tvAnswerLabel = dialogView.findViewById<android.widget.TextView>(R.id.tv_answer_label)
        val tvAnalysisLabel = dialogView.findViewById<android.widget.TextView>(R.id.tv_analysis_label)
        
        // 构建题目内容（不包含答案解析部分）
        val contentBuilder = StringBuilder()
        val cleanContent = question.content
            .replace("【答案】[\\s\\S]*?(?=【解析】|$)".toRegex(), "")
            .replace("【解析】[\\s\\S]*".toRegex(), "")
            .trim()
        contentBuilder.append(cleanContent)
        if (!question.options.isNullOrEmpty()) {
            contentBuilder.append("\n\n")
            question.options.forEachIndexed { index, option ->
                contentBuilder.append("${('A' + index)}. $option\n")
            }
        }
        
        tvContent.text = contentBuilder.toString()
        
        // 设置标签
        tvSubject.text = "数学"
        tvType.text = when (question.type) {
            PaperMarkdownGenerator.TYPE_CHOICE -> "选择题"
            PaperMarkdownGenerator.TYPE_FILL -> "填空题"
            else -> "解答题"
        }
        tvDifficulty.text = when (question.difficulty) {
            1 -> "简单"
            3 -> "困难"
            else -> "中等"
        }
        
        // 优先使用PaperQuestion的answer和analysis字段
        var answer = question.answer ?: ""
        var analysis = question.analysis ?: ""
        
        // 如果字段为空，尝试从content中提取
        if (answer.isEmpty()) {
            val answerPattern = "【答案】([\\s\\S]*?)(?=【解析】|$)".toRegex()
            answer = answerPattern.find(question.content)?.groupValues?.getOrNull(1)?.trim() ?: ""
        }
        if (analysis.isEmpty()) {
            val analysisPattern = "【解析】([\\s\\S]*)".toRegex()
            analysis = analysisPattern.find(question.content)?.groupValues?.getOrNull(1)?.trim() ?: ""
        }
        
        if (answer.isNotEmpty()) {
            tvAnswer.text = answer
            tvAnswer.visibility = View.VISIBLE
            tvAnswerLabel.visibility = View.VISIBLE
        } else {
            tvAnswer.visibility = View.GONE
            tvAnswerLabel.visibility = View.GONE
        }
        
        if (analysis.isNotEmpty()) {
            tvAnalysis.text = analysis
            tvAnalysis.visibility = View.VISIBLE
            tvAnalysisLabel.visibility = View.VISIBLE
        } else {
            tvAnalysis.visibility = View.GONE
            tvAnalysisLabel.visibility = View.GONE
        }
        
        MaterialAlertDialogBuilder(this)
            .setTitle("题目详情")
            .setView(dialogView)
            .setPositiveButton("关闭") { _, _ ->
                clearQuestionSelection()
            }
            .setNeutralButton("添加") { _, _ ->
                showAddQuestionOptionsDialog(question)
            }
            .setOnDismissListener {
                clearQuestionSelection()
            }
            .show()
    }

    private fun showAddQuestionOptionsDialog(question: PaperQuestion) {
        val options = arrayOf("添加到题库", "添加到书包中的试卷")
        MaterialAlertDialogBuilder(this)
            .setTitle("添加题目")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> addQuestionToBank(question)
                    1 -> showSelectPaperDialog(question)
                }
            }
            .setOnDismissListener {
                clearQuestionSelection()
            }
            .show()
    }
    
    private fun addQuestionToBank(question: PaperQuestion) {
        viewModel.addQuestionToBank(question)
    }
    
    private fun showSelectPaperDialog(question: PaperQuestion) {
        lifecycleScope.launch {
            val papers = viewModel.getBagPapers()
            if (papers.isEmpty()) {
                Toast.makeText(this@EditorActivity, "书包中暂无试卷，请先创建试卷", Toast.LENGTH_SHORT).show()
                return@launch
            }
            
            val paperNames = papers.map { it.name }.toTypedArray()
            MaterialAlertDialogBuilder(this@EditorActivity)
                .setTitle("选择试卷")
                .setItems(paperNames) { _, which ->
                    viewModel.addQuestionToPaper(question, papers[which])
                }
                .setNegativeButton("取消", null)
                .setOnDismissListener {
                    clearQuestionSelection()
                }
                .show()
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            if (!isReadOnly) {
                savePaper()
            }
            finish()
        }

        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_save -> {
                    if (!isReadOnly) {
                        savePaper()
                    } else {
                        Toast.makeText(this, "只读模式，无法保存", Toast.LENGTH_SHORT).show()
                    }
                    true
                }
                R.id.action_load_sample -> {
                    if (!isReadOnly) {
                        loadSampleQuestions()
                    } else {
                        Toast.makeText(this, "只读模式，无法加载示例", Toast.LENGTH_SHORT).show()
                    }
                    true
                }
                R.id.action_preview -> {
                    showPreview()
                    true
                }
                R.id.action_export -> {
                    exportToPdf()
                    true
                }
                R.id.action_share -> {
                    shareMarkdown()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupButtons() {
        binding.btnAddChoice.setOnClickListener {
            showAddQuestionDialog(PaperMarkdownGenerator.TYPE_CHOICE)
        }

        binding.btnAddFill.setOnClickListener {
            showAddQuestionDialog(PaperMarkdownGenerator.TYPE_FILL)
        }

        binding.btnAddAnswer.setOnClickListener {
            showAddQuestionDialog(PaperMarkdownGenerator.TYPE_ANSWER)
        }

        binding.btnSettings.setOnClickListener {
            showSettingsDialog()
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            viewModel.paper.collect { paper ->
                paper?.let {
                    binding.toolbar.title = if (isReadOnly) "${it.name} (只读)" else it.name
                }
            }
        }

        lifecycleScope.launch {
            viewModel.questions.collect { questions ->
                renderPaper()
            }
        }

        lifecycleScope.launch {
            viewModel.config.collect { config ->
                renderPaper()
            }
        }
        
        lifecycleScope.launch {
            viewModel.operationResult.collect { message ->
                Toast.makeText(this@EditorActivity, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun renderPaper() {
        paperRenderer.render(
            container = binding.paperContainer,
            config = viewModel.config.value,
            questions = viewModel.questions.value
        )
    }

    private fun showAddQuestionDialog(type: String) {
        val dialogBinding = DialogAddQuestionBinding.inflate(LayoutInflater.from(this))
        
        val title = when (type) {
            PaperMarkdownGenerator.TYPE_CHOICE -> "添加选择题"
            PaperMarkdownGenerator.TYPE_FILL -> "添加填空题"
            else -> "添加解答题"
        }

        when (type) {
            PaperMarkdownGenerator.TYPE_CHOICE -> {
                dialogBinding.optionsContainer.visibility = View.VISIBLE
                dialogBinding.scoreContainer.visibility = View.GONE
                dialogBinding.spaceContainer.visibility = View.GONE
                dialogBinding.tvContentHint.visibility = View.VISIBLE
                dialogBinding.tvContentHint.text = "示例：下列各式中，正确的是（  ）"
            }
            PaperMarkdownGenerator.TYPE_FILL -> {
                dialogBinding.optionsContainer.visibility = View.GONE
                dialogBinding.scoreContainer.visibility = View.GONE
                dialogBinding.spaceContainer.visibility = View.GONE
                dialogBinding.tvContentHint.visibility = View.VISIBLE
                dialogBinding.tvContentHint.text = "示例：若 x² = 4，则 x = ______"
            }
            else -> {
                dialogBinding.optionsContainer.visibility = View.GONE
                dialogBinding.scoreContainer.visibility = View.VISIBLE
                dialogBinding.spaceContainer.visibility = View.VISIBLE
                dialogBinding.tvContentHint.visibility = View.VISIBLE
                dialogBinding.tvContentHint.text = "示例：已知二次函数 y = x² - 2x - 3，求该函数的顶点坐标。"
            }
        }

        dialogBinding.sliderSpace.addOnChangeListener { _, value, _ ->
            dialogBinding.tvSpaceValue.text = "${value.toInt()}行"
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setView(dialogBinding.root)
            .setPositiveButton("添加") { _, _ ->
                val content = dialogBinding.etContent.text.toString()
                if (content.isBlank()) {
                    Toast.makeText(this, "请输入题目内容", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                when (type) {
                    PaperMarkdownGenerator.TYPE_CHOICE -> {
                        val options = listOf(
                            dialogBinding.etOptionA.text.toString(),
                            dialogBinding.etOptionB.text.toString(),
                            dialogBinding.etOptionC.text.toString(),
                            dialogBinding.etOptionD.text.toString()
                        ).filter { it.isNotBlank() }
                        
                        if (options.size < 2) {
                            Toast.makeText(this, "请至少输入2个选项", Toast.LENGTH_SHORT).show()
                            return@setPositiveButton
                        }
                        viewModel.addQuestion(type, content, options)
                    }
                    PaperMarkdownGenerator.TYPE_FILL -> {
                        viewModel.addQuestion(type, content)
                    }
                    else -> {
                        val score = dialogBinding.etScore.text.toString().toIntOrNull() ?: 10
                        val answerSpace = dialogBinding.sliderSpace.value.toInt()
                        viewModel.addQuestion(type, content, score = score, answerSpace = answerSpace)
                    }
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }


    private fun showEditQuestionDialog(question: PaperQuestion) {
        val dialogBinding = DialogAddQuestionBinding.inflate(LayoutInflater.from(this))
        
        dialogBinding.etContent.setText(question.content)
        
        when (question.type) {
            PaperMarkdownGenerator.TYPE_CHOICE -> {
                dialogBinding.optionsContainer.visibility = View.VISIBLE
                dialogBinding.scoreContainer.visibility = View.GONE
                dialogBinding.spaceContainer.visibility = View.GONE
                question.options?.let { options ->
                    if (options.size > 0) dialogBinding.etOptionA.setText(options[0])
                    if (options.size > 1) dialogBinding.etOptionB.setText(options[1])
                    if (options.size > 2) dialogBinding.etOptionC.setText(options[2])
                    if (options.size > 3) dialogBinding.etOptionD.setText(options[3])
                }
            }
            PaperMarkdownGenerator.TYPE_FILL -> {
                dialogBinding.optionsContainer.visibility = View.GONE
                dialogBinding.scoreContainer.visibility = View.GONE
                dialogBinding.spaceContainer.visibility = View.GONE
            }
            else -> {
                dialogBinding.optionsContainer.visibility = View.GONE
                dialogBinding.scoreContainer.visibility = View.VISIBLE
                dialogBinding.spaceContainer.visibility = View.VISIBLE
                dialogBinding.etScore.setText(question.score.toString())
                dialogBinding.sliderSpace.value = question.answerSpace.toFloat()
                dialogBinding.tvSpaceValue.text = "${question.answerSpace}行"
            }
        }

        dialogBinding.sliderSpace.addOnChangeListener { _, value, _ ->
            dialogBinding.tvSpaceValue.text = "${value.toInt()}行"
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("编辑题目")
            .setView(dialogBinding.root)
            .setPositiveButton("保存") { _, _ ->
                val content = dialogBinding.etContent.text.toString()
                if (content.isBlank()) {
                    Toast.makeText(this, "请输入题目内容", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val options = if (question.type == PaperMarkdownGenerator.TYPE_CHOICE) {
                    listOf(
                        dialogBinding.etOptionA.text.toString(),
                        dialogBinding.etOptionB.text.toString(),
                        dialogBinding.etOptionC.text.toString(),
                        dialogBinding.etOptionD.text.toString()
                    ).filter { it.isNotBlank() }
                } else null

                val score = dialogBinding.etScore.text.toString().toIntOrNull() ?: question.score
                val answerSpace = dialogBinding.sliderSpace.value.toInt()

                viewModel.updateQuestion(question.id, content, options, score, answerSpace)
            }
            .setNegativeButton("取消", null)
            .setOnDismissListener {
                clearQuestionSelection()
            }
            .show()
    }

    private fun showQuestionOptionsDialog(question: PaperQuestion) {
        val options = arrayOf("编辑", "上移", "下移", "删除")
        MaterialAlertDialogBuilder(this)
            .setTitle("题目操作")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showEditQuestionDialog(question)
                    1 -> {
                        viewModel.moveQuestionUp(question.id)
                        clearQuestionSelection()
                    }
                    2 -> {
                        viewModel.moveQuestionDown(question.id)
                        clearQuestionSelection()
                    }
                    3 -> confirmDeleteQuestion(question)
                }
            }
            .setOnDismissListener {
                clearQuestionSelection()
            }
            .show()
    }

    private fun confirmDeleteQuestion(question: PaperQuestion) {
        MaterialAlertDialogBuilder(this)
            .setTitle("删除题目")
            .setMessage("确定要删除这道题目吗？")
            .setPositiveButton("删除") { _, _ ->
                viewModel.removeQuestion(question.id)
            }
            .setNegativeButton("取消", null)
            .setOnDismissListener {
                clearQuestionSelection()
            }
            .show()
    }

    private fun showSettingsDialog() {
        val dialogBinding = DialogPaperSettingsBinding.inflate(LayoutInflater.from(this))
        val currentConfig = viewModel.config.value

        dialogBinding.apply {
            etTitle.setText(currentConfig.title)
            etSubtitle.setText(currentConfig.subtitle)
            etTotalScore.setText(currentConfig.totalScore.toString())
            etDuration.setText(currentConfig.duration.toString())
            etChoiceScore.setText(currentConfig.choiceScore.toString())
            etFillScore.setText(currentConfig.fillScore.toString())
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("试卷设置")
            .setView(dialogBinding.root)
            .setPositiveButton("保存") { _, _ ->
                val newConfig = PaperMarkdownGenerator.PaperConfig(
                    title = dialogBinding.etTitle.text.toString().ifBlank { "数学试卷" },
                    subtitle = dialogBinding.etSubtitle.text.toString().ifBlank { "（初三年级）" },
                    totalScore = dialogBinding.etTotalScore.text.toString().toIntOrNull() ?: 120,
                    duration = dialogBinding.etDuration.text.toString().toIntOrNull() ?: 120,
                    choiceScore = dialogBinding.etChoiceScore.text.toString().toIntOrNull() ?: 3,
                    fillScore = dialogBinding.etFillScore.text.toString().toIntOrNull() ?: 3
                )
                viewModel.updateConfig(newConfig)
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showPreview() {
        val markdown = viewModel.getMarkdownContent()
        MaterialAlertDialogBuilder(this)
            .setTitle("Markdown预览")
            .setMessage(markdown)
            .setPositiveButton("关闭", null)
            .show()
    }

    private fun shareMarkdown() {
        val markdown = viewModel.getMarkdownContent()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, markdown)
        }
        startActivity(Intent.createChooser(intent, "分享试卷"))
    }

    private fun savePaper() {
        viewModel.savePaper()
        Toast.makeText(this, "保存成功", Toast.LENGTH_SHORT).show()
    }

    private fun loadSampleQuestions() {
        MaterialAlertDialogBuilder(this)
            .setTitle("加载示例题目")
            .setMessage("将加载一套完整的初三数学试卷示例题目（10道选择题、6道填空题、6道解答题），当前题目将被替换。确定继续？")
            .setPositiveButton("确定") { _, _ ->
                viewModel.loadSampleQuestions()
                Toast.makeText(this, "已加载示例题目", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onBackPressed() {
        if (!isReadOnly) {
            savePaper()
        }
        super.onBackPressed()
    }


    private fun exportToPdf() {
        val dialogBinding = com.example.studyapp.databinding.DialogExportPdfBinding.inflate(LayoutInflater.from(this))
        
        val defaultName = viewModel.paper.value?.name ?: "试卷"
        dialogBinding.etFileName.setText(defaultName)
        
        MaterialAlertDialogBuilder(this)
            .setTitle("导出PDF")
            .setView(dialogBinding.root)
            .setPositiveButton("导出") { _, _ ->
                val fileName = dialogBinding.etFileName.text.toString().ifBlank { defaultName }
                val saveToDownloads = dialogBinding.rbDownloads.isChecked
                doExportPdf(fileName, saveToDownloads)
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun doExportPdf(fileName: String, saveToDownloads: Boolean) {
        lifecycleScope.launch {
            try {
                Toast.makeText(this@EditorActivity, "正在生成PDF...", Toast.LENGTH_SHORT).show()
                
                // 创建一个临时容器用于导出
                val exportContainer = android.widget.LinearLayout(this@EditorActivity).apply {
                    orientation = android.widget.LinearLayout.VERTICAL
                    layoutParams = android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                }
                
                // 使用导出模式渲染
                paperRenderer.render(
                    container = exportContainer,
                    config = viewModel.config.value,
                    questions = viewModel.questions.value,
                    exportMode = true
                )
                
                // 测量和布局
                val widthSpec = View.MeasureSpec.makeMeasureSpec(595, View.MeasureSpec.EXACTLY)
                val heightSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                exportContainer.measure(widthSpec, heightSpec)
                exportContainer.layout(0, 0, exportContainer.measuredWidth, exportContainer.measuredHeight)
                
                val pdfDocument = PdfDocument()
                val pageHeight = 842
                val pageWidth = 595
                val contentHeight = exportContainer.measuredHeight
                
                // 创建单页PDF
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas
                
                // 缩放以适应页面
                val scale = minOf(1f, pageHeight.toFloat() / contentHeight)
                canvas.scale(scale, scale)
                exportContainer.draw(canvas)
                
                pdfDocument.finishPage(page)
                
                // 保存PDF文件
                val fullFileName = "$fileName.pdf"
                
                val savedFile = withContext(Dispatchers.IO) {
                    val targetDir = if (saveToDownloads) {
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    } else {
                        getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                            ?: File(filesDir, "Documents")
                    }
                    if (!targetDir.exists()) targetDir.mkdirs()
                    
                    val file = File(targetDir, fullFileName)
                    FileOutputStream(file).use { outputStream ->
                        pdfDocument.writeTo(outputStream)
                    }
                    pdfDocument.close()
                    file
                }
                
                val locationText = if (saveToDownloads) "下载目录" else "应用文档目录"
                
                MaterialAlertDialogBuilder(this@EditorActivity)
                    .setTitle("导出成功")
                    .setMessage("已保存到${locationText}:\n${savedFile.name}")
                    .setPositiveButton("预览") { _, _ ->
                        val intent = Intent(this@EditorActivity, PdfViewerActivity::class.java)
                        intent.putExtra("PDF_PATH", savedFile.absolutePath)
                        intent.putExtra("PDF_NAME", fileName)
                        startActivity(intent)
                    }
                    .setNegativeButton("关闭", null)
                    .show()
                
            } catch (e: Exception) {
                Toast.makeText(this@EditorActivity, "导出失败: ${e.message}", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }
    }
}
