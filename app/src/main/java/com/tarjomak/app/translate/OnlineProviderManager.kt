package com.tarjomak.app.translate

enum class OnlineProviderId(val storageKey: String) {
    DEEPL("deepl"),
    GOOGLE("google"),
    AZURE("azure"),
    AMAZON("amazon"),
    LIBRETRANSLATE("libretranslate"),
    CUSTOM("custom"),
}

data class OnlineProviderSpec(
    val id: OnlineProviderId,
    val displayName: String,
    val privacyNoteRes: Int,
    val costNoteRes: Int,
    val requiresKey: Boolean,
    val endpointHint: String,
)

object OnlineProviderManager {
    val providers: List<OnlineProviderSpec> = listOf(
        OnlineProviderSpec(
            OnlineProviderId.DEEPL, "DeepL",
            com.tarjomak.app.R.string.online_deepl_privacy,
            com.tarjomak.app.R.string.online_deepl_cost,
            requiresKey = true,
            endpointHint = "https://api-free.deepl.com/v2/translate",
        ),
        OnlineProviderSpec(
            OnlineProviderId.GOOGLE, "Google Cloud Translation",
            com.tarjomak.app.R.string.online_google_privacy,
            com.tarjomak.app.R.string.online_google_cost,
            requiresKey = true,
            endpointHint = "https://translation.googleapis.com/language/translate/v2",
        ),
        OnlineProviderSpec(
            OnlineProviderId.AZURE, "Azure Translator",
            com.tarjomak.app.R.string.online_azure_privacy,
            com.tarjomak.app.R.string.online_azure_cost,
            requiresKey = true,
            endpointHint = "https://api.cognitive.microsofttranslator.com/translate",
        ),
        OnlineProviderSpec(
            OnlineProviderId.AMAZON, "Amazon Translate",
            com.tarjomak.app.R.string.online_amazon_privacy,
            com.tarjomak.app.R.string.online_amazon_cost,
            requiresKey = true,
            endpointHint = "https://translate.us-east-1.amazonaws.com",
        ),
        OnlineProviderSpec(
            OnlineProviderId.LIBRETRANSLATE, "LibreTranslate",
            com.tarjomak.app.R.string.online_libre_privacy,
            com.tarjomak.app.R.string.online_libre_cost,
            requiresKey = false,
            endpointHint = "http://127.0.0.1:5000/translate",
        ),
        OnlineProviderSpec(
            OnlineProviderId.CUSTOM, "Custom endpoint",
            com.tarjomak.app.R.string.online_custom_privacy,
            com.tarjomak.app.R.string.online_custom_cost,
            requiresKey = true,
            endpointHint = "https://translate.example.org/v1/translate",
        ),
    )

    fun spec(id: OnlineProviderId): OnlineProviderSpec = providers.first { it.id == id }
}

data class RetryDecision(val retry: Boolean, val delayMs: Long)

object RetryPolicy {
    fun decide(
        attempt: Int,
        maxAttempts: Int = 2,
        retryAfterSeconds: Int? = null,
        baseDelayMs: Long = 500L,
        maxDelayMs: Long = 4000L,
    ): RetryDecision {
        if (attempt >= maxAttempts) return RetryDecision(false, 0L)
        val backoff = (baseDelayMs shl attempt.coerceIn(0, 5)).coerceAtMost(maxDelayMs)
        val fromHeader = retryAfterSeconds?.let { (it.toLong() * 1000L).coerceIn(1L, maxDelayMs) }
        return RetryDecision(true, fromHeader ?: backoff)
    }
}
