package com.fingerprintjs.android.fpjs_pro_demo.domain.analytics

import com.fingerprintjs.android.fpjs_pro_demo.domain.custom_api_keys.CustomApiKeysState
import com.fingerprintjs.android.fpjs_pro_demo.domain.identification.FingerprintJSProResult
import com.fingerprintjs.android.fpjs_pro_demo.domain.smart_signals.SmartSignalsResponse

interface AnalyticsRecorder {

    fun recordScreen(screenName: String)

    fun recordApiKeys(state: CustomApiKeysState)

    fun recordApiKeysChanged(state: CustomApiKeysState)

    fun recordIdentificationRequested()

    fun recordIdentification(result: FingerprintJSProResult)

    fun recordSmartSignals(result: SmartSignalsResponse)
}
