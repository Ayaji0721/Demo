package com.example.studyapp.presentation.ocean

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
import com.example.studyapp.databinding.FragmentOceanBinding
import com.example.studyapp.presentation.question.QuestionAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class OceanFragment : Fragment() {

    private var _binding: FragmentOceanBinding? = null
    private val binding get() = _binding!!
    private val viewModel: OceanViewModel by viewModels()
    private lateinit var adapter: QuestionAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOceanBinding.inflate(inflater, container, false)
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
        adapter = QuestionAdapter(
            onItemClick = { question -> showQuestionDetail(question) },
            onItemLongClick = { question -> showQuestionOptions(question) },
            onFavoriteClick = { viewModel.toggleFavorite(it) }
        )
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@OceanFragment.adapter
        }
    }

    private fun setupFilters() {
        binding.btnGrade.setOnClickListener { showGradeDialog() }
        binding.btnSubject.setOnClickListener { showSubjectDialog() }
        binding.btnDifficulty.setOnClickListener { showDifficultyDialog() }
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
            viewModel.questions.collect { questions ->
                adapter.submitList(questions)
                binding.tvCount.text = "共 ${questions.size} 道题目"
                binding.emptyView.isVisible = questions.isEmpty()
                binding.recyclerView.isVisible = questions.isNotEmpty()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedGrade.collect { grade ->
                val text = OceanViewModel.GRADES.find { it.first == grade }?.second ?: "年级"
                binding.btnGrade.text = text
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedSubject.collect { subject ->
                val text = OceanViewModel.SUBJECTS.find { it.first == subject }?.second ?: "学科"
                binding.btnSubject.text = text
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedDifficulty.collect { difficulty ->
                val text = OceanViewModel.DIFFICULTIES.find { it.first == difficulty }?.second ?: "难度"
                binding.btnDifficulty.text = text
            }
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.operationResult.collect { message ->
                com.google.android.material.snackbar.Snackbar.make(
                    binding.root,
                    message,
                    com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showGradeDialog() {
        val items = OceanViewModel.GRADES.map { it.second }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("选择年级")
            .setItems(items) { _, which ->
                viewModel.setGrade(OceanViewModel.GRADES[which].first)
            }
            .show()
    }

    private fun showSubjectDialog() {
        val items = OceanViewModel.SUBJECTS.map { it.second }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("选择学科")
            .setItems(items) { _, which ->
                viewModel.setSubject(OceanViewModel.SUBJECTS[which].first)
            }
            .show()
    }

    private fun showDifficultyDialog() {
        val items = OceanViewModel.DIFFICULTIES.map { it.second }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("选择难度")
            .setItems(items) { _, which ->
                viewModel.setDifficulty(OceanViewModel.DIFFICULTIES[which].first)
            }
            .show()
    }

    private fun showQuestionDetail(question: com.example.studyapp.data.local.entity.QuestionEntity) {
        val dialogView = layoutInflater.inflate(com.example.studyapp.R.layout.dialog_question_detail, null)
        
        dialogView.findViewById<android.widget.TextView>(com.example.studyapp.R.id.tv_content).text = question.content
        dialogView.findViewById<android.widget.TextView>(com.example.studyapp.R.id.tv_subject).text = question.subject
        dialogView.findViewById<android.widget.TextView>(com.example.studyapp.R.id.tv_type).text = question.type
        dialogView.findViewById<android.widget.TextView>(com.example.studyapp.R.id.tv_difficulty).text = "难度: ${question.difficulty}"
        dialogView.findViewById<android.widget.TextView>(com.example.studyapp.R.id.tv_answer).text = question.answer ?: "无"
        dialogView.findViewById<android.widget.TextView>(com.example.studyapp.R.id.tv_analysis).text = question.analysis ?: "无"
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("题目详情")
            .setView(dialogView)
            .setPositiveButton("关闭", null)
            .setNeutralButton("更多操作") { _, _ ->
                showQuestionOptions(question)
            }
            .show()
    }
    
    private fun showQuestionOptions(question: com.example.studyapp.data.local.entity.QuestionEntity) {
        val options = arrayOf("添加到试卷", "收藏")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("题目操作")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showSelectPaperDialog(question)
                    1 -> viewModel.toggleFavorite(question)
                }
            }
            .show()
    }
    
    private fun showSelectPaperDialog(question: com.example.studyapp.data.local.entity.QuestionEntity) {
        val papers = viewModel.bagPapers.value
        if (papers.isEmpty()) {
            com.google.android.material.snackbar.Snackbar.make(
                binding.root,
                "书包中暂无试卷，请先创建试卷",
                com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
            ).show()
            return
        }
        
        val paperNames = papers.map { it.name }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("选择试卷")
            .setItems(paperNames) { _, which ->
                viewModel.addQuestionToPaper(question, papers[which])
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
