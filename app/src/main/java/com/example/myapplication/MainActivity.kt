package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Gọi file XML giao diện
        setContentView(R.layout.activity_main)

        // Ánh xạ View từ XML
        val etWord = findViewById<EditText>(R.id.etWord)
        val etWordType = findViewById<EditText>(R.id.etWordType)
        val btnGenerate = findViewById<Button>(R.id.btnGenerate)
        val tvResult = findViewById<TextView>(R.id.tvResult)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        // Khởi tạo Gemini Model
        val generativeModel = GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = "AIzaSyCQf9napPLpVPT3VFCjVMR4Xxt0fdXfrZs" // Nhớ thay API Key của bạn nhé
        )

        // Xử lý sự kiện bấm nút
        btnGenerate.setOnClickListener {
            val word = etWord.text.toString()
            val wordType = etWordType.text.toString()

            if (word.isNotBlank() && wordType.isNotBlank()) {
                // Hiển thị trạng thái loading, vô hiệu hóa nút bấm
                progressBar.visibility = View.VISIBLE
                tvResult.text = ""
                btnGenerate.isEnabled = false

                // Gọi API trong Coroutine (lifecycleScope giúp tự động quản lý vòng đời)
                lifecycleScope.launch {
                    try {
                        val prompt = "Hãy viết 1 câu ví dụ tiếng Anh sử dụng từ '$word' (loại từ: $wordType). Sau đó, cung cấp bản dịch tiếng Việt của câu đó. Trình bày ngắn gọn."

                        val response = generativeModel.generateContent(prompt)
                        tvResult.text = response.text ?: "Không có phản hồi."

                    } catch (e: Exception) {
                        tvResult.text = "Lỗi: ${e.localizedMessage}"
                    } finally {
                        // Tắt loading, mở lại nút bấm
                        progressBar.visibility = View.GONE
                        btnGenerate.isEnabled = true
                    }
                }
            } else {
                tvResult.text = "Vui lòng nhập đủ từ và loại từ."
            }
        }
    }
}