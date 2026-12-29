package com.socialx.ai.chat

enum class Sender { ME, THEM, UNKNOWN }
data class ChatMessage(val sender: Sender, val text: String, val isQuote: Boolean = false)
