package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

import com.fingerprint.android.ClientTimeout
import com.fingerprint.android.Configuration
import com.fingerprint.android.Error
import com.fingerprint.android.NetworkError
import com.fingerprint.android.NetworkUnavailableError
import com.fingerprint.android.ResponseCannotBeParsed
import com.fingerprintjs.android.fpjs_pro_demo.BuildConfig
import com.fingerprintjs.android.fpjs_pro_demo.domain.custom_api_keys.CustomApiKeysState
import com.fingerprintjs.android.fpjs_pro_demo.domain.identification.FingerprintJSProResult
import com.github.michaelbull.result.onFailure
import com.github.michaelbull.result.onSuccess
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Named

class CrashContextRecorderImpl @Inject constructor(
    private val crashReporter: CrashReporter,
    @param:Named("defaultEndpointUrl") private val defaultEndpointUrl: Lazy<String>,
    @param:Named("androidId") private val androidId: String,
) : CrashContextRecorder {

    override fun recordBuild() {
        crashReporter.setKey(KEY_BUILD_TYPE, BuildConfig.BUILD_TYPE)
        crashReporter.setKey(KEY_ALLOW_MOCKS, BuildConfig.ALLOW_MOCKS)
        crashReporter.setKey(KEY_SDK_VERSION, BuildConfig.SDK_VERSION_NAME)
    }

    override fun recordDevice() {
        crashReporter.setKey(KEY_ANDROID_ID, androidId)
    }

    override fun recordApiKeys(state: CustomApiKeysState) {
        val defaultUrl = defaultEndpointUrl.get()
        val endpointUrl = state.endpointUrl(defaultUrl)
        val region = Configuration.Region.entries.firstOrNull { it.endpointUrl == endpointUrl }
        crashReporter.setKey(KEY_REGION, region?.name ?: UNKNOWN_REGION)
        crashReporter.setKey(KEY_USING_CUSTOM_API_KEY, state.enabled)
        crashReporter.setKey(KEY_USING_CUSTOM_ENDPOINT, endpointUrl != defaultUrl)
        crashReporter.setKey(KEY_ENDPOINT_URL, endpointUrl)
    }

    override fun recordIdentification(result: FingerprintJSProResult) {
        result
            .onSuccess { response ->
                crashReporter.setUserId(response.visitorId)
                crashReporter.setKey(KEY_LAST_REQUEST_ID, response.eventId)
                crashReporter.setKey(KEY_LAST_ERROR_CODE, "")
            }
            .onFailure { error ->
                crashReporter.setKey(KEY_LAST_REQUEST_ID, error.eventId)
                crashReporter.setKey(KEY_LAST_ERROR_CODE, error.stableCode())
            }
    }

    override fun clearIdentification() {
        crashReporter.setUserId("")
        crashReporter.setKey(KEY_LAST_REQUEST_ID, "")
        crashReporter.setKey(KEY_LAST_ERROR_CODE, "")
    }

    private fun Error.stableCode(): String = code ?: when (this) {
        is NetworkError -> "network_error"
        is NetworkUnavailableError -> "network_unavailable"
        is ClientTimeout -> "client_timeout"
        is ResponseCannotBeParsed -> "response_cannot_be_parsed"
        else -> httpStatusCode?.let { "http_$it" } ?: "unknown_error"
    }

    companion object {
        const val KEY_BUILD_TYPE = "build_type"
        const val KEY_ALLOW_MOCKS = "allow_mocks"
        const val KEY_SDK_VERSION = "sdk_version"
        const val KEY_ANDROID_ID = "android_id"
        const val KEY_REGION = "region"
        const val KEY_USING_CUSTOM_API_KEY = "using_custom_api_key"
        const val KEY_USING_CUSTOM_ENDPOINT = "using_custom_endpoint"
        const val KEY_ENDPOINT_URL = "endpoint_url"
        const val KEY_LAST_REQUEST_ID = "last_request_id"
        const val KEY_LAST_ERROR_CODE = "last_error_code"
        private const val UNKNOWN_REGION = "unknown"
    }
}
