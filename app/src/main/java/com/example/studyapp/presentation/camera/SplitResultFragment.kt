package com.example.studyapp.presentation.camera

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studyapp.databinding.FragmentSplitResultBinding
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SplitResultFragment : Fragment() {

    private var _binding: FragmentSplitResultBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CameraViewModel by viewModels()
    private lateinit var adapter: SplitResultAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplitResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupButtons()
        setupToolbar()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = SplitResultAdapter(
            onItemClick = { position ->
                viewModel.toggleSelection(position)
            },
            onEditClick = { position ->
                // TODO: 打开编辑对话框
            }
        )
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@SplitResultFragment.adapter
        }
    }

    private fun setupButtons() {
        binding.btnConfirm.setOnClickListener {
            importQuestions()
        }

        binding.btnRetake.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.splitResults.collect { results ->
                adapter.submitList(results)
                val selectedCount = results.count { it.isSelected }
                binding.tvTotalCount.text = results.size.toString()
                binding.tvSelectedCount.text = selectedCount.toString()
                binding.btnConfirm.text = "导入选中 ($selectedCount)"
            }
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
        
        binding.btnImport.setOnClickListener {
            viewModel.selectAll()
        }
    }

    private fun importQuestions() {
        viewModel.importSelectedQuestions()
        Snackbar.make(binding.root, "导入成功", Snackbar.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
