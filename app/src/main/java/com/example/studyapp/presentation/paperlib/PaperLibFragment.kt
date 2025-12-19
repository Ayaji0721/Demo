package com.example.studyapp.presentation.paperlib

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studyapp.data.local.entity.PaperEntity
import com.example.studyapp.databinding.FragmentPaperLibBinding
import com.example.studyapp.presentation.bag.PaperAdapter
import com.example.studyapp.presentation.editor.EditorActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PaperLibFragment : Fragment() {

    private var _binding: FragmentPaperLibBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PaperLibViewModel by viewModels()
    private lateinit var adapter: PaperAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPaperLibBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupFilters()
        setupSearch()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = PaperAdapter(
            onItemClick = { paper -> openPaperViewer(paper) },
            onMoreClick = { paper -> showPaperOptions(paper) }
        )
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@PaperLibFragment.adapter
        }
    }
    
    private fun openPaperViewer(paper: PaperEntity) {
        // 以只读模式打开试卷
        val intent = Intent(requireContext(), EditorActivity::class.java)
        intent.putExtra("PAPER_ID", paper.id)
        intent.putExtra("READ_ONLY", true) // 只读模式
        startActivity(intent)
    }
    
    private fun showPaperOptions(paper: PaperEntity) {
        val options = arrayOf("浏览试卷", "保存到书包", "查看题目")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(paper.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openPaperViewer(paper)
                    1 -> {
                        viewModel.saveToBag(paper)
                    }
                    2 -> showPaperQuestions(paper)
                }
            }
            .show()
    }
    
    private fun showPaperQuestions(paper: PaperEntity) {
        val questions = parseQuestions(paper.questionIds)
        if (questions.isEmpty()) {
            Snackbar.make(binding.root, "该试卷暂无题目", Snackbar.LENGTH_SHORT).show()
            return
        }
        
        // 构建题目列表
        val questionItems = questions.mapIndexed { index, q ->
            val typeStr = when (q.type) {
                com.example.studyapp.util.PaperMarkdownGenerator.TYPE_CHOICE -> "选择题"
                com.example.studyapp.util.PaperMarkdownGenerator.TYPE_FILL -> "填空题"
                else -> "解答题"
            }
            "${index + 1}. [$typeStr] ${q.content.take(30)}${if (q.content.length > 30) "..." else ""}"
        }.toTypedArray()
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("${paper.name} - 题目列表")
            .setItems(questionItems) { _, which ->
                showQuestionOperations(questions[which])
            }
            .setNegativeButton("关闭", null)
            .show()
    }
    
    private fun showQuestionOperations(question: com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion) {
        val options = arrayOf("查看详情", "添加到题库", "添加到试卷")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("题目操作")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showQuestionDetail(question)
                    1 -> viewModel.addPaperQuestionToBank(question)
                    2 -> showSelectPaperDialog(question)
                }
            }
            .show()
    }
    
    private fun showQuestionDetail(question: com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion) {
        val message = buildString {
            append("题型: ")
            append(when (question.type) {
                com.example.studyapp.util.PaperMarkdownGenerator.TYPE_CHOICE -> "选择题"
                com.example.studyapp.util.PaperMarkdownGenerator.TYPE_FILL -> "填空题"
                else -> "解答题"
            })
            append("\n\n")
            append("题目内容:\n")
            append(question.content)
            if (!question.options.isNullOrEmpty()) {
                append("\n\n选项:\n")
                question.options.forEachIndexed { index, option ->
                    append("${('A' + index)}. $option\n")
                }
            }
            if (question.type == com.example.studyapp.util.PaperMarkdownGenerator.TYPE_ANSWER) {
                append("\n分值: ${question.score}分")
            }
        }
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("题目详情")
            .setMessage(message)
            .setPositiveButton("关闭", null)
            .setNeutralButton("添加") { _, _ ->
                showAddQuestionOptions(question)
            }
            .show()
    }
    
    private fun showAddQuestionOptions(question: com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion) {
        val options = arrayOf("添加到题库", "添加到书包中的试卷")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("添加题目")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> viewModel.addPaperQuestionToBank(question)
                    1 -> showSelectPaperDialog(question)
                }
            }
            .show()
    }
    
    private fun showSelectPaperDialog(question: com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion) {
        val papers = viewModel.bagPapers.value
        if (papers.isEmpty()) {
            Snackbar.make(binding.root, "书包中暂无试卷，请先创建试卷", Snackbar.LENGTH_SHORT).show()
            return
        }
        
        val paperNames = papers.map { it.name }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("选择试卷")
            .setItems(paperNames) { _, which ->
                viewModel.addPaperQuestionToPaper(question, papers[which])
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun parseQuestions(json: String): List<com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion> {
        return try {
            val type = object : com.google.gson.reflect.TypeToken<List<com.example.studyapp.util.PaperMarkdownGenerator.PaperQuestion>>() {}.type
            com.google.gson.Gson().fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun setupFilters() {
        binding.btnGrade.setOnClickListener { showGradeDialog() }
        binding.btnSubject.setOnClickListener { showSubjectDialog() }
        binding.btnType.setOnClickListener { showTypeDialog() }
    }

    private fun setupSearch() {
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.search(binding.etSearch.text.toString())
                true
            } else false
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.papers.collect { papers ->
                adapter.submitList(papers)
                binding.tvCount.text = "共 ${papers.size} 份试卷"
                binding.emptyView.isVisible = papers.isEmpty()
                binding.recyclerView.isVisible = papers.isNotEmpty()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedGrade.collect { grade ->
                val text = PaperLibViewModel.GRADES.find { it.first == grade }?.second ?: "年级"
                binding.btnGrade.text = text
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedSubject.collect { subject ->
                val text = PaperLibViewModel.SUBJECTS.find { it.first == subject }?.second ?: "学科"
                binding.btnSubject.text = text
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedType.collect { type ->
                val text = PaperLibViewModel.TYPES.find { it.first == type }?.second ?: "类型"
                binding.btnType.text = text
            }
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.operationResult.collect { message ->
                Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun showGradeDialog() {
        val items = PaperLibViewModel.GRADES.map { it.second }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("选择年级")
            .setItems(items) { _, which ->
                viewModel.setGrade(PaperLibViewModel.GRADES[which].first)
            }
            .show()
    }

    private fun showSubjectDialog() {
        val items = PaperLibViewModel.SUBJECTS.map { it.second }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("选择学科")
            .setItems(items) { _, which ->
                viewModel.setSubject(PaperLibViewModel.SUBJECTS[which].first)
            }
            .show()
    }

    private fun showTypeDialog() {
        val items = PaperLibViewModel.TYPES.map { it.second }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("选择类型")
            .setItems(items) { _, which ->
                viewModel.setType(PaperLibViewModel.TYPES[which].first)
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
