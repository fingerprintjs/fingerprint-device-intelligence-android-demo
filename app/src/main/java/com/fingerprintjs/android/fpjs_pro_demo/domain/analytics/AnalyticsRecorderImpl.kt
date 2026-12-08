package com.fingerprintjs.android.fpjs_pro_demo.domain.analytics

import com.fingerprintjs.android.fpjs_pro_demo.di.AppScope
import com.fingerprintjs.android.fpjs_pro_demo.domain.custom_api_keys.CustomApiKeysState
import com.fingerprintjs.android.fpjs_pro_demo.domain.identification.FingerprintJSProResult
import com.fingerprintjs.android.fpjs_pro_demo.domain.identification.stableCode
import com.fingerprintjs.android.fpjs_pro_demo.domain.smart_signals.SmartSignalsResponse
import com.github.michaelbull.result.fold
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Named

@AppScope
class AnalyticsRecorderImpl @Inject constructor(
    private val analyticsReporter: AnalyticsReporter,
    @param:Named("defaultEndpointUrl") private val defaultEndpointUrl: Lazy<String>,
) : AnalyticsRecorder {

    private val lock = Any()
    private var eventsAwaitingDefaults: MutableList<AnalyticsEvent>? = mutableListOf()

    override fun recordScreen(screenName: String) {
        report(AnalyticsEvent.ScreenView(screenName))
    }

    override fun recordApiKeys(state: CustomApiKeysState) {
        synchronized(lock) {
            val pending = eventsAwaitingDefaults
            eventsAwaitingDefaults = null
            analyticsReporter.setDefaultParams(
                mapOf(
                    PARAM_REGION to state.effectiveRegionName(defaultEndpointUrl.get()),
                    PARAM_USING_CUSTOM_API_KEY to state.enabled.toString(),
                )
            )
            pending?.forEach(analyticsReporter::report)
        }
    }

    override fun recordApiKeysChanged(state: CustomApiKeysState) {
        if (state.enabled) {
            report(AnalyticsEvent.CustomApiKeySet)
        }
    }

    override fun recordIdentificationRequested() {
        report(AnalyticsEvent.IdentificationRequested)
    }

    override fun recordIdentification(result: FingerprintJSProResult) {
        val event = result.fold(
            success = { AnalyticsEvent.IdentificationSucceeded },
            failure = { AnalyticsEvent.IdentificationFailed(it.stableCode()) },
        )
        report(event)
    }

    override fun recordSmartSignals(result: SmartSignalsResponse) {
        if (result.isOk) {
            report(AnalyticsEvent.SmartSignalsViewed)
        }
    }

    private fun report(event: AnalyticsEvent) {
        synchronized(lock) {
            val pending = eventsAwaitingDefaults
            if (pending != null) {
                pending += event
            } else {
                analyticsReporter.report(event)
            }
        }
    }

    companion object {
        const val PARAM_REGION = "region"
        const val PARAM_USING_CUSTOM_API_KEY = "using_custom_api_key"
    }
}
