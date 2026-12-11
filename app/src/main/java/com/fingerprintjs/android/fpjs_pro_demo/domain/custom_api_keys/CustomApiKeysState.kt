package com.fingerprintjs.android.fpjs_pro_demo.domain.custom_api_keys

import com.fingerprint.android.Configuration

data class CustomApiKeysState(
    val public: String,
    val secret: String,
    val region: Configuration.Region,
    val enabled: Boolean,
) {
    fun endpointUrl(defaultEndpointUrl: String): String =
        if (enabled) region.endpointUrl else defaultEndpointUrl

    fun effectiveRegionName(defaultEndpointUrl: String): String {
        val endpointUrl = endpointUrl(defaultEndpointUrl)
        return Configuration.Region.entries.firstOrNull { it.endpointUrl == endpointUrl }?.name ?: UNKNOWN_REGION
    }

    companion object {
        const val UNKNOWN_REGION = "unknown"

        val Default: CustomApiKeysState = CustomApiKeysState(
            public = "",
            secret = "",
            region = Configuration.Region.US,
            enabled = false,
        )
    }
}
