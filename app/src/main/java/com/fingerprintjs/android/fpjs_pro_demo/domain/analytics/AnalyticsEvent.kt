package com.fingerprintjs.android.fpjs_pro_demo.domain.analytics

sealed class AnalyticsEvent(
    val name: String,
    val params: Map<String, String> = emptyMap(),
) {

    data class ScreenView(val screenName: String) : AnalyticsEvent(
        name = "screen_view",
        params = mapOf(PARAM_SCREEN_NAME to screenName),
    )

    data object IdentificationRequested : AnalyticsEvent(name = "identification_requested")

    data object IdentificationSucceeded : AnalyticsEvent(name = "identification_succeeded")

    data class IdentificationFailed(val errorCode: String) : AnalyticsEvent(
        name = "identification_failed",
        params = mapOf(PARAM_ERROR_CODE to errorCode),
    )

    data object CustomApiKeySet : AnalyticsEvent(name = "custom_api_key_set")

    data object SmartSignalsViewed : AnalyticsEvent(name = "smart_signals_viewed")

    companion object {
        const val PARAM_SCREEN_NAME = "screen_name"
        const val PARAM_ERROR_CODE = "error_code"
    }
}
