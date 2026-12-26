package com.example.lr

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity2 : AppCompatActivity() {

    private lateinit var tvQuestionCount: TextView
    private lateinit var tvQuestionText: TextView
    private lateinit var btnOptions: List<Button>

    private val questionList = mutableListOf<Question>()
    private var currentQuestionIndex = 0
    private var score = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main2)

        tvQuestionCount = findViewById(R.id.tvQuestionProgress)
        tvQuestionText = findViewById(R.id.tvQuestionText)
        btnOptions = listOf(
            findViewById(R.id.btnAnswer1),
            findViewById(R.id.btnAnswer2),
            findViewById(R.id.btnAnswer3),
            findViewById(R.id.btnAnswer4)
        )

        loadQuestionsFromAssets()
        showNextQuestion()

        btnOptions.forEachIndexed { index, button ->
            button.setOnClickListener {
                checkAnswer(index)
            }
        }
    }

    private fun loadQuestionsFromAssets() {
        try {
            val reader = BufferedReader(InputStreamReader(assets.open("questions.txt")))
            var line: String? = reader.readLine()
            while (line != null) {
                if (line.isNotBlank()) {
                    val parts = line.split("|")
                    if (parts.size >= 6) {
                        questionList.add(
                            Question(
                                parts[0].trim(),
                                listOf(
                                    parts[1].trim(),
                                    parts[2].trim(),
                                    parts[3].trim(),
                                    parts[4].trim()
                                ),
                                parts[5].trim().toInt()
                            )
                        )
                    }
                }
                line = reader.readLine()
            }
            reader.close()
        } catch (e: Exception) {
            Log.e("Quiz", "Ошибка чтения: ${e.message}")
        }
    }

    private fun showNextQuestion() {
        if (currentQuestionIndex >= questionList.size) {
            val intent = Intent(this, ResultActivity::class.java)
            intent.putExtra("SCORE", score)
            intent.putExtra("TOTAL", questionList.size)
            startActivity(intent)
            finish()
            return
        }

        val currentQuestion = questionList[currentQuestionIndex]
        tvQuestionCount.text = "Вопрос ${currentQuestionIndex + 1} из ${questionList.size}"
        tvQuestionText.text = currentQuestion.questionText

        btnOptions.forEachIndexed { index, button ->
            button.text = currentQuestion.options[index]
        }
    }

    private fun checkAnswer(selectedIndex: Int) {
        val currentQuestion = questionList[currentQuestionIndex]
        if (selectedIndex == currentQuestion.correctIndex) {
            score++
        }
        currentQuestionIndex++
        showNextQuestion()
    }
}