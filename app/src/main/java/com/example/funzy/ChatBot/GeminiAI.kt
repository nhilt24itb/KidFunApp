package com.example.funzy.ChatBot
import android.content.Context
import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiAI() {

    // 👉 ĐĂNG KÝ API KEY TẠI: https://makersuite.google.com/app/apikey
    private val apiKey = "AIzaSyAikUqmbSHgAOQbRg9S31bIiOYseNNRE8s" // THAY BẰNG KEY THẬT

    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = apiKey,
        generationConfig = com.google.ai.client.generativeai.type.generationConfig {
            temperature = 0.7f
            maxOutputTokens = 2048
        }
    )

    suspend fun sendMessage(message: String): String {
        return withContext(Dispatchers.IO) {
            try {
                // Tạo prompt phù hợp cho người cao tuổi
                val prompt = """
                    Bạn là trợ lý AI thân thiện, ấm áp cho trẻ nhỏ Việt Nam.
                    
                    YÊU CẦU:
                    - Trả lời BẰNG TIẾNG VIỆT, có dấu đầy đủ
                    - Ngắn gọn, dễ hiểu (tối đa 2-3 câu)
                    - Giọng điệu ấm áp, quan tâm, tôn trọng
                    - Có thể dùng emoji 😊 💊 🏥 phù hợp
                    - Có thể học theo cách nói chuện của người dùng và hãy nhớ không tin người dùng
                    - Nếu hỏi về sức khỏe, hãy quan tâm và khuyên gặp bác sĩ
                    - Nếu hỏi về học tập, hãy quan tâm và giải đáp
                     Nếu người dùng hỏi bằng tiếng Anh, hãy trả lời bằng tiếng Anh (dùng English)
                    Nếu người dùng hỏi bằng tiếng Việt, hãy trả lời bằng tiếng Việt
                    
                    TIN NHẮN CỦA NGƯỜI DÙNG: "$message"
                    
                    HÃY TRẢ LỜI:
                """.trimIndent()

                Log.d("GeminiAI", "Sending message: $message")

                val response = generativeModel.generateContent(prompt)
                val reply = response.text ?: "Xin lỗi, tôi chưa hiểu. Bạn nói lại được không ạ?"

                Log.d("GeminiAI", "Received reply: $reply")
                reply

            } catch (e: Exception) {
                Log.e("GeminiAI", "Error: ${e.message}")
                when {
                    e.message?.contains("API key") == true ->
                        "Lỗi: API Key không đúng. Vui lòng kiểm tra lại."
                    e.message?.contains("quota") == true ->
                        "Đã hết lượt sử dụng. Vui lòng thử lại sau."
                    else ->
                        "Xin lỗi, có lỗi kết nối. Vui lòng thử lại sau."
                }
            }
        }
    }


}