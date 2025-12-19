package com.example.studyapp.presentation.question

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studyapp.R
import com.example.studyapp.databinding.FragmentQuestionBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class QuestionFragment : Fragment() {

    private var _binding: FragmentQuestionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: QuestionViewModel by viewModels()
    private lateinit var adapter: QuestionAdapter

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            navigateToCamera()
        }
    }

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            // TODO: 处理选择的图片
            com.google.android.material.snackbar.Snackbar.make(
                binding.root,
                "图片选择功能开发中",
                com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuestionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupFab()
        setupSearch()
        setupEmptyView()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = QuestionAdapter(
            onItemClick = { question ->
                showQuestionDetail(question)
            },
            onItemLongClick = { question ->
                showQuestionOptions(question)
            },
            onFavoriteClick = { question ->
                viewModel.toggleFavorite(question)
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@QuestionFragment.adapter
        }
    }

    private fun setupSearch() {
        binding.searchCard.setOnClickListener {
            showSearchDialog()
        }
    }

    private fun setupEmptyView() {
        binding.btnCamera.setOnClickListener {
            checkCameraPermission()
        }
        binding.btnAlbum.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
    }

    private fun showSearchDialog() {
        val input = android.widget.EditText(requireContext()).apply {
            hint = "输入关键词搜索"
            setPadding(48, 32, 48, 32)
        }
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("搜索题目")
            .setView(input)
            .setPositiveButton("搜索") { _, _ ->
                val keyword = input.text.toString()
                if (keyword.isNotBlank()) {
                    viewModel.searchQuestions(keyword)
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun setupFab() {
        binding.fab.setOnClickListener {
            showImportOptions()
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.questions.collect { questions ->
                adapter.submitList(questions)
                binding.emptyView.visibility = if (questions.isEmpty()) View.VISIBLE else View.GONE
                binding.recyclerView.visibility = if (questions.isEmpty()) View.GONE else View.VISIBLE
                binding.tvCount.text = "共 ${questions.size} 道题目"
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

    private fun showImportOptions() {
        val options = arrayOf("创建收藏夹", "拍照导入", "相册导入")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("选择操作")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showCreateFolderDialog()
                    1 -> checkCameraPermission()
                    2 -> pickImageLauncher.launch("image/*")
                }
            }
            .show()
    }

    private fun showCreateFolderDialog() {
        val input = android.widget.EditText(requireContext())
        input.hint = "收藏夹名称"
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("创建收藏夹")
            .setView(input)
            .setPositiveButton("创建") { _, _ ->
                val name = input.text.toString()
                if (name.isNotBlank()) {
                    viewModel.createFolder(name)
                    com.google.android.material.snackbar.Snackbar.make(
                        binding.root,
                        "收藏夹已创建",
                        com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                navigateToCamera()
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun navigateToCamera() {
        findNavController().navigate(R.id.action_question_to_camera)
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
        val options = arrayOf("添加到试卷", "删除", "收藏")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("题目操作")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showSelectPaperDialog(question)
                    1 -> viewModel.deleteQuestion(question)
                    2 -> viewModel.toggleFavorite(question)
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
