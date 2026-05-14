package com.hastashilpa.artisan.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

interface GroqApi {
    @POST("chat/completions")
    suspend fun getPriceSuggestion(@Body request: GroqRequest): GroqResponse
}
