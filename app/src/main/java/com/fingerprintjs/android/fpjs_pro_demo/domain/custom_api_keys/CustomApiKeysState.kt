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

    companion object {
        val Default: CustomApiKeysState = CustomApiKeysState(
            public = "",
            secret = "",
            region = Configuration.Region.US,
            enabled = false,
        )
    }
}
