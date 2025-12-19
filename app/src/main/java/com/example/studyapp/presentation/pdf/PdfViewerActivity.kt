package com.example.studyapp.presentation.pdf

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studyapp.databinding.ActivityPdfViewerBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class PdfViewerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPdfViewerBinding
    private var pdfRenderer: PdfRenderer? = null
    private var fileDescriptor: ParcelFileDescriptor? = null
    private lateinit var adapter: PdfPageAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPdfViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val filePath = intent.getStringExtra("PDF_PATH")
        val fileName = intent.getStringExtra("PDF_NAME") ?: "PDF预览"

        binding.toolbar.title = fileName
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupRecyclerView()

        if (filePath != null) {
            loadPdf(filePath)
        } else {
            Toast.makeText(this, "无法打开PDF文件", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = PdfPageAdapter()
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun loadPdf(filePath: String) {
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val pages = withContext(Dispatchers.IO) {
                    val file = File(filePath)
                    if (!file.exists()) {
                        throw Exception("文件不存在")
                    }

                    fileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                    pdfRenderer = PdfRenderer(fileDescriptor!!)

                    val pageCount = pdfRenderer!!.pageCount
                    val bitmaps = mutableListOf<Bitmap>()

                    for (i in 0 until pageCount) {
                        val page = pdfRenderer!!.openPage(i)
                        val bitmap = Bitmap.createBitmap(
                            page.width * 2,
                            page.height * 2,
                            Bitmap.Config.ARGB_8888
                        )
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        page.close()
                        bitmaps.add(bitmap)
                    }
                    bitmaps
                }

                adapter.submitList(pages)
                binding.progressBar.visibility = View.GONE
                binding.tvPageInfo.text = "共 ${pages.size} 页"

            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@PdfViewerActivity, "加载失败: ${e.message}", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        pdfRenderer?.close()
        fileDescriptor?.close()
    }
}
