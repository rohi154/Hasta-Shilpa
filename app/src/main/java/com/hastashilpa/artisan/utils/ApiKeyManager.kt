package com.hastashilpa.artisan.utils

import com.hastashilpa.artisan.BuildConfig

object ApiKeyManager {
    fun getApiKey(): String {
        return BuildConfig.GROQ_API_KEY
    }
}
