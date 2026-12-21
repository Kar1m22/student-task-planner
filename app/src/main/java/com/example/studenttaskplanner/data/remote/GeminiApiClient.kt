package com.example.studenttaskplanner.data.remote

import com.example.studenttaskplanner.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class GeminiApiClient(
    private val client: OkHttpClient = OkHttpClient(),
    private val apiKey: String = BuildConfig.GEMINI_API_KEY
) {
    companion object {
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/interactions"

        const val MODEL = "gemini-3.5-flash-lite"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    }

    suspend fun createInteraction(
        requestBody: JSONObject
    ): JSONObject = withContext(Dispatchers.IO) {

        if (apiKey.isBlank()) {
            throw IllegalStateException(
                "Gemini API key is missing. Check local.properties."
            )
        }

        val request = Request.Builder()
            .url(BASE_URL)
            .addHeader("x-goog-api-key", apiKey)
            .addHeader("Content-Type", "application/json")
            .post(
                requestBody.toString()
                    .toRequestBody(JSON_MEDIA_TYPE)
            )
            .build()

        client.newCall(request).execute().use { response ->

            val responseBody = response.body?.string()
                ?: throw IOException("Empty response from Gemini")

            if (!response.isSuccessful) {
                throw IOException(
                    "Gemini API error (${response.code}): " +
                            responseBody.take(500)
                )
            }

            JSONObject(responseBody)
        }
    }
}