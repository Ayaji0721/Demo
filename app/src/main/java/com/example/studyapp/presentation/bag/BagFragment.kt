package com.example.studyapp.presentation.bag

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studyapp.R
import com.example.studyapp.data.local.entity.PaperEntity
import com.example.studyapp.databinding.FragmentBagBinding
import com.example.studyapp.presentation.editor.EditorActivity
import com.example.studyapp.presentation.pdf.PdfViewerActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File

@AndroidEntryPoint
class BagFragment : Fragment() {

    private var _binding: FragmentBagBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BagViewModel by viewModels()
    private lateinit var paperAdapter: PaperAdapter
    private lateinit var pdfAdapter: PdfFileAdapter
    
    private var currentTab = 0 // 0: 试卷, 1: PDF文件

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBagBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupTabs()
        setupRecyclerView()
        observeData()
    }

    override fun onResume() {
        super.onResume()
        // 每次返回都刷新PDF列表
        loadPdfFiles()
    }

    private fun setupToolbar() {
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_new_paper -> {
                    showCreateDialog()
                    true
                }
                R.id.action_new_wrong_book -> {
                    // 改为刷新PDF列表
                    loadPdfFiles()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupTabs() {
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("试卷"))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("PDF文件"))
        
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTab = tab?.position ?: 0
                updateDisplay()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupRecyclerView() {
        paperAdapter = PaperAdapter(
            onItemClick = { paper -> navigateToEditorForEdit(paper.id) },
            onMoreClick = { paper -> showPaperOptions(paper) }
        )

        pdfAdapter = PdfFileAdapter(
            onItemClick = { pdfFile -> openPdfViewer(pdfFile) },
            onMoreClick = { pdfFile -> showPdfOptions(pdfFile) }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = paperAdapter
    }

    private var allPapers: List<PaperEntity> = emptyList()
    private var pdfFiles: List<PdfFile> = emptyList()

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.papers.collect { papers ->
                // 显示试卷和答案（排除错题本等其他类型）
                allPapers = papers.filter { 
                    it.type == PaperEntity.TYPE_EXAM || it.type == PaperEntity.TYPE_ANSWER 
                }
                updateStats()
                updateDisplay()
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
        
        // 观察生成进度
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.generatingProgress.collect { progress ->
                if (progress != null) {
                    // 显示进度提示
                    binding.tvEmptyTitle.text = progress
                    binding.tvEmptyHint.text = "请稍候..."
                    binding.emptyView.isVisible = true
                    binding.recyclerView.isVisible = false
                } else {
                    // 恢复正常显示
                    updateDisplay()
                }
            }
        }
        
        // 初始加载PDF文件
        loadPdfFiles()
    }

    private fun loadPdfFiles() {
        // 从应用私有目录读取PDF文件
        val documentsDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            ?: File(requireContext().filesDir, "Documents")

        pdfFiles = if (documentsDir.exists()) {
            documentsDir.listFiles()
                ?.filter { it.extension.lowercase() == "pdf" }
                ?.map { file ->
                    PdfFile(
                        file = file,
                        name = file.nameWithoutExtension,
                        size = file.length(),
                        lastModified = file.lastModified()
                    )
                }
                ?.sortedByDescending { it.lastModified }
                ?: emptyList()
        } else {
            emptyList()
        }

        updateStats()
        if (currentTab == 1) {
            updateDisplay()
        }
    }

    private fun updateStats() {
        binding.tvPaperCount.text = allPapers.size.toString()
        binding.tvWrongBookCount.text = pdfFiles.size.toString()
    }

    private fun updateDisplay() {
        when (currentTab) {
            0 -> {
                binding.recyclerView.adapter = paperAdapter
                paperAdapter.submitList(allPapers)
                binding.emptyView.isVisible = allPapers.isEmpty()
                binding.recyclerView.isVisible = allPapers.isNotEmpty()
                binding.tvEmptyTitle.text = "暂无试卷"
                binding.tvEmptyHint.text = "点击右上角菜单创建试卷"
            }
            1 -> {
                binding.recyclerView.adapter = pdfAdapter
                pdfAdapter.submitList(pdfFiles)
                binding.emptyView.isVisible = pdfFiles.isEmpty()
                binding.recyclerView.isVisible = pdfFiles.isNotEmpty()
                binding.tvEmptyTitle.text = "暂无PDF文件"
                binding.tvEmptyHint.text = "在试卷编辑器中导出PDF"
            }
        }
    }

    private fun showCreateDialog() {
        val input = android.widget.EditText(requireContext()).apply {
            hint = "请输入试卷名称"
            setPadding(48, 32, 48, 32)
        }
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("新建试卷")
            .setView(input)
            .setPositiveButton("创建") { _, _ ->
                val name = input.text.toString().ifBlank { "未命名试卷" }
                viewModel.createPaper(PaperEntity.TYPE_EXAM, name)
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun navigateToEditorForEdit(paperId: Long) {
        val intent = Intent(requireContext(), EditorActivity::class.java)
        intent.putExtra("PAPER_ID", paperId)
        startActivity(intent)
    }

    private fun openPdfViewer(pdfFile: PdfFile) {
        val intent = Intent(requireContext(), PdfViewerActivity::class.java)
        intent.putExtra("PDF_PATH", pdfFile.file.absolutePath)
        intent.putExtra("PDF_NAME", pdfFile.name)
        startActivity(intent)
    }

    private fun showPaperOptions(paper: PaperEntity) {
        // 答案试卷只显示删除选项
        if (paper.type == PaperEntity.TYPE_ANSWER) {
            val options = arrayOf("删除")
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(paper.name)
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> confirmDeletePaper(paper)
                    }
                }
                .show()
            return
        }
        
        // 普通试卷检查是否有对应的答案试卷
        viewLifecycleOwner.lifecycleScope.launch {
            val answerPaperId = viewModel.getAnswerPaperId(paper)
            val hasAnswer = answerPaperId != null
            
            val options = if (hasAnswer) {
                arrayOf("重命名", "查看答案", "重新生成答案", "删除")
            } else {
                arrayOf("重命名", "生成答案", "删除")
            }
            
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(paper.name)
                .setItems(options) { _, which ->
                    if (hasAnswer) {
                        when (which) {
                            0 -> showRenamePaperDialog(paper)
                            1 -> navigateToEditor(answerPaperId!!, readOnly = true)
                            2 -> generateAnswerSheet(paper)
                            3 -> confirmDeletePaper(paper)
                        }
                    } else {
                        when (which) {
                            0 -> showRenamePaperDialog(paper)
                            1 -> generateAnswerSheet(paper)
                            2 -> confirmDeletePaper(paper)
                        }
                    }
                }
                .show()
        }
    }
    
    private fun generateAnswerSheet(paper: PaperEntity) {
        // 直接开始生成答案，不再显示选择对话框
        viewModel.generateAnswerSheet(paper)
    }
    
    private fun navigateToEditor(paperId: Long, readOnly: Boolean = false) {
        val intent = Intent(requireContext(), EditorActivity::class.java)
        intent.putExtra("PAPER_ID", paperId)
        intent.putExtra("READ_ONLY", readOnly)
        startActivity(intent)
    }

    private fun showPdfOptions(pdfFile: PdfFile) {
        val options = arrayOf("分享", "删除")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(pdfFile.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> sharePdf(pdfFile)
                    1 -> confirmDeletePdf(pdfFile)
                }
            }
            .show()
    }

    private fun sharePdf(pdfFile: PdfFile) {
        val uri = androidx.core.content.FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            pdfFile.file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "分享PDF"))
    }

    private fun confirmDeletePdf(pdfFile: PdfFile) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("确认删除")
            .setMessage("确定要删除「${pdfFile.name}」吗？此操作不可恢复。")
            .setPositiveButton("删除") { _, _ ->
                if (pdfFile.file.delete()) {
                    loadPdfFiles()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun confirmDeletePaper(paper: PaperEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("确认删除")
            .setMessage("确定要删除「${paper.name}」吗？此操作不可恢复。")
            .setPositiveButton("删除") { _, _ ->
                viewModel.deletePaper(paper)
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showRenamePaperDialog(paper: PaperEntity) {
        val input = android.widget.EditText(requireContext()).apply {
            setText(paper.name)
            setPadding(48, 32, 48, 32)
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("重命名")
            .setView(input)
            .setPositiveButton("确定") { _, _ ->
                val newName = input.text.toString()
                if (newName.isNotBlank()) {
                    viewModel.renamePaper(paper, newName)
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
