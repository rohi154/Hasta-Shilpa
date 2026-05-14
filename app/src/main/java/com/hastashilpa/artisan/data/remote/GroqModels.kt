package com.hastashilpa.artisan.data.remote

data class GroqRequest(
    val model: String = "llama3-8b-8192",
    val messages: List<Message>
)

data class Message(
    val role: String,
    val content: String
)

data class GroqResponse(
    val id: String,
    val choices: List<Choice>
)

data class Choice(
    val message: Message
)
