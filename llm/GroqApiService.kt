package com.example.scamego.llm

import android.util.Log
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

object GroqApiService {

    private const val GROQ_API_KEY = "YOUR_GROQ_API_KEY_HERE" // DO NOT commit this to public GitHub!
    private const val API_URL = "https://api.groq.com/openai/v1/chat/completions"
    
    private val client = OkHttpClient()

    /**
     * Replaces `analyzeOfflineHack()` with a cloud-based LLM call.
     * Note: This must be run on a background thread (e.g. Kotlin Coroutines `Dispatchers.IO`).
     */
    fun analyzeTextWithGroq(text: String, callback: (Int, String) -> Unit) {
        
        val jsonPayload = JSONObject().apply {
            put("model", "llama3-8b-8192")
            put("temperature", 0.2)
            put("response_format", JSONObject().put("type", "json_object"))
            
            val messagesArray = org.json.JSONArray()
            
            // System Prompt
            messagesArray.put(JSONObject().apply {
                put("role", "system")
                put("content", "You are the ScameGo AI. Output JSON only with keys 'risk_score' (int 0-100) and 'risk_level' (CRITICAL, HIGH, LOW). Assess this message for scam markers.")
            })
            
            // User Prompt
            messagesArray.put(JSONObject().apply {
                put("role", "user")
                put("content", text)
            })
            
            put("messages", messagesArray)
        }

        val requestBody = jsonPayload.toString().toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())

        val request = Request.Builder()
            .url(API_URL)
            .addHeader("Authorization", "Bearer $GROQ_API_KEY")
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("GroqAPI", "Failed to call Groq", e)
                callback(0, "LOW") // Fallback to safe if offline
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val responseData = response.body?.string()
                    try {
                        val jsonResponse = JSONObject(responseData)
                        val contentString = jsonResponse.getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content")
                            
                        val resultJson = JSONObject(contentString)
                        val score = resultJson.getInt("risk_score")
                        val level = resultJson.getString("risk_level")
                        
                        callback(score, level)
                        
                    } catch (e: Exception) {
                        Log.e("GroqAPI", "Failed to parse JSON", e)
                        callback(0, "LOW")
                    }
                } else {
                    Log.e("GroqAPI", "Error: ${response.code}")
                    callback(0, "LOW")
                }
            }
        })
    }
}
