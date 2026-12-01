package com.example.moviewatchlist.model

// Result of a user action that can be rejected by a business rule (status change, rating, undo).
sealed class ActionResult {
    data class Done(val message: String = "") : ActionResult()
    data class Rejected(val reason: String) : ActionResult()
}

// Text for the snackbar (null = nothing to show).
fun ActionResult.messageOrNull(): String? = when (this) {
    is ActionResult.Done -> message.ifEmpty { null }
    is ActionResult.Rejected -> reason
}
