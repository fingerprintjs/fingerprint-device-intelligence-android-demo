package com.fingerprintjs.android.fpjs_pro_demo.domain.analytics

import com.fingerprintjs.android.fpjs_pro_demo.domain.custom_api_keys.CustomApiKeysState
import com.fingerprintjs.android.fpjs_pro_demo.domain.identification.FingerprintJSProResult
import com.fingerprintjs.android.fpjs_pro_demo.domain.identification.stableCode
import com.fingerprintjs.android.fpjs_pro_demo.domain.smart_signals.SmartSignalsResponse
import com.github.michaelbull.result.fold
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Named

class AnalyticsRecorderImpl @Inject constructor(
    private val analyticsReporter: AnalyticsReporter,
    @param:Named("defaultEndpointUrl") private val defaultEndpointUrl: Lazy<String>,
) : AnalyticsRecorder {

    override fun recordScreen(screenName: String) {
        analyticsReporter.report(AnalyticsEvent.ScreenView(screenName))
    }

    override fun recordApiKeys(state: CustomApiKeysState) {
        analyticsReporter.setDefaultParams(
            mapOf(
                PARAM_REGION to state.effectiveRegionName(defaultEndpointUrl.get()),
                PARAM_USING_CUSTOM_API_KEY to state.enabled.toString(),
            )
        )
    }

    override fun recordApiKeysChanged(state: CustomApiKeysState) {
        if (state.enabled) {
            analyticsReporter.report(AnalyticsEvent.CustomApiKeySet)
        }
    }

    override fun recordIdentificationRequested() {
        analyticsReporter.report(AnalyticsEvent.IdentificationRequested)
    }

    override fun recordIdentification(result: FingerprintJSProResult) {
        val event = result.fold(
            success = { AnalyticsEvent.IdentificationSucceeded },
            failure = { AnalyticsEvent.IdentificationFailed(it.stableCode()) },
        )
        analyticsReporter.report(event)
    }

    override fun recordSmartSignals(result: SmartSignalsResponse) {
        if (result.isOk) {
            analyticsReporter.report(AnalyticsEvent.SmartSignalsViewed)
        }
    }

    companion object {
        const val PARAM_REGION = "region"
        const val PARAM_USING_CUSTOM_API_KEY = "using_custom_api_key"
    }
}
