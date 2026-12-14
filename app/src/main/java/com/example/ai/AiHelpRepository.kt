package com.example.ai

import kotlinx.coroutines.delay

enum class HelpRoutingType {
  APP_ISSUE_AUTO_RESOLVED,
  SPECIAL_ISSUE_ESCALATED,
}

data class AiHelpResponse(
  val reply: String,
  val routingType: HelpRoutingType,
  val suggestedCategory: String,
  val isPlaceholderFallback: Boolean = true,
)

interface AiHelpRepository {
  suspend fun generateHelpReply(userName: String, query: String): AiHelpResponse
}

/**
 * Sample / local placeholder implementation of [AiHelpRepository] used when
 * Firebase AI Logic is not enabled. Routes standard app-related issues with
 * automatic step-by-step help and flags special/urgent cases for the Human
 * Assistant queue.
 */
class SampleAiHelpRepository : AiHelpRepository {
  override suspend fun generateHelpReply(userName: String, query: String): AiHelpResponse {
    delay(280L)
    val q = query.trim().lowercase()
    val safeName = userName.trim().ifBlank { "Friend" }

    val specialKeywords = listOf(
      "harass", "bully", "threat", "unsafe", "emergency", "ragging",
      "hostel", "fee", "scholar", "grant", "thalassemia", "medical",
      "depression", "panic", "counsel", "urgent", "complaint", "report",
      "human", "assistant", "staff", "special", "refund", "account lock",
    )

    if (specialKeywords.any { it in q }) {
      return AiHelpResponse(
        reply = "[Sample AI Helper] Hi $safeName, this looks like a special or sensitive student support matter. " +
          "I have logged it for our Human Customer Support Assistant team so a real campus coordinator can review and reply directly in the Special Issues Queue.",
        routingType = HelpRoutingType.SPECIAL_ISSUE_ESCALATED,
        suggestedCategory = "Special Issue",
        isPlaceholderFallback = true,
      )
    }

    val autoReply = when {
      "password" in q || "login" in q || "sign in" in q || "username" in q || "email" in q || "account" in q ->
        "[Sample AI Helper] Auto-Response for Account & Login: You can sign in using either your registered Email or Username and password, or tap Continue with Google. " +
          "To protect campus safety, only one verified account is allowed per user. If your password fails, double-check spelling beneath the field."

      "theme" in q || "dark" in q || "light" in q || "font" in q ->
        "[Sample AI Helper] Auto-Response for Themes & Fonts: Open Profile > App Theme or tap the palette icon on Home to switch instantly between Light and Dark mode, or pick a bold font style."

      "post" in q || "private" in q || "public" in q || "approve" in q || "legal" in q || "photo" in q ->
        "[Sample AI Helper] Auto-Response for Posts & Legal Review: Private posts stay inside your personal Private Vault only. Public posts can go through the Legal Post Check queue in Profile before appearing in Community. Tap any user's name on a post to see their Public profile."

      "lost" in q || "found" in q || "bag" in q || "item" in q ->
        "[Sample AI Helper] Auto-Response for Lost & Found: Open Help Desk > Lost & Found, tap Report Lost Item or Report Found Item, add a clear photo and campus location, and mark it Returned once claimed."

      "note" in q || "book" in q || "study" in q || "poll" in q ->
        "[Sample AI Helper] Auto-Response for Notes & Polls: Go to Community > Notes to browse or share study material, or tap Community > Polls to vote and create new campus polls."

      "food" in q || "samosa" in q || "map" in q || "canteen" in q ->
        "[Sample AI Helper] Auto-Response for Campus Food & Map: Open Community > Food & Map to view verified student stalls, dishes, and live campus pins where 5% goes to student aid."

      "voice" in q || "welcome" in q || "audio" in q ->
        "[Sample AI Helper] Auto-Response for Welcome Voice: Open Profile > Voice Studio to switch between Urdu and English greetings or record your own real welcome voice."

      else ->
        "[Sample AI Helper] Auto-Response ($safeName): Welcome to AWAAZ Help Desk! I automatically solve app questions (login, Light/Dark theme, Public vs Private posts, Lost & Found, Notes, Food Map, Welcome Voice). " +
          "Need human help? Tap 'Escalate to Human Assistant' below to send your ticket directly to our support team."
    }

    return AiHelpResponse(
      reply = autoReply,
      routingType = HelpRoutingType.APP_ISSUE_AUTO_RESOLVED,
      suggestedCategory = "App Issue",
      isPlaceholderFallback = true,
    )
  }
}
