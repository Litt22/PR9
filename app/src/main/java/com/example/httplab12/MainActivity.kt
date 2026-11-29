package com.example.httplab12

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.io.IOException

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etId = findViewById<EditText>(R.id.etId)
        val btnLoad = findViewById<Button>(R.id.btnLoad)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val tvTime = findViewById<TextView>(R.id.tvTime)
        val tvResult = findViewById<TextView>(R.id.tvResult)

        btnLoad.setOnClickListener {
            val idText = etId.text.toString().trim()
            if (idText.isEmpty()) {
                etId.error = "Введите ID"
                return@setOnClickListener
            }

            val userId = idText.toIntOrNull()
            if (userId == null) {
                etId.error = "Некорректный ID"
                return@setOnClickListener
            }

            lifecycleScope.launch {
                tvStatus.setTextColor(Color.parseColor("#616161"))
                tvStatus.text = "Загрузка..."
                tvTime.text = ""
                tvResult.text = ""
                val start = System.currentTimeMillis()

                try {
                    val nestedResponse = RetrofitClient.api.getUserPostsNested(userId)
                    val queryResponse = RetrofitClient.api.getUserPostsByQuery(userId)
                    val time = System.currentTimeMillis() - start

                    if (nestedResponse.isSuccessful && queryResponse.isSuccessful) {
                        val nestedPosts = nestedResponse.body().orEmpty()
                        val queryPosts = queryResponse.body().orEmpty()

                        tvStatus.setTextColor(Color.parseColor("#2E7D32"))
                        tvStatus.text = "Код ответа: ${nestedResponse.code()} OK"
                        tvTime.text = "Время: $time мс"

                        val titles = nestedPosts.mapIndexed { index, post ->
                            "${index + 1}. ${post.title}"
                        }.joinToString("\n")

                        val comparison = "\n\nСравнение количества:\n" +
                                "• /users/$userId/posts: ${nestedPosts.size} шт.\n" +
                                "• /posts?userId=$userId: ${queryPosts.size} шт.\n" +
                                "Результат: ${if (nestedPosts.size == queryPosts.size) "Совпадает" else "Отличается"}"

                        tvResult.text = "Заголовки постов:\n$titles$comparison"
                    } else {
                        tvStatus.setTextColor(Color.RED)
                        tvStatus.text = "Ошибка HTTP: ${nestedResponse.code()}"
                    }
                } catch (e: IOException) {
                    tvStatus.setTextColor(Color.RED)
                    tvStatus.text = "Ошибка сети: ${e.message}"
                }
            }
        }
    }
}
