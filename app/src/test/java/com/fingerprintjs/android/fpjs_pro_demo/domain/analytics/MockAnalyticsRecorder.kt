package com.fingerprintjs.android.fpjs_pro_demo.domain.analytics

import com.fingerprintjs.android.fpjs_pro_demo.domain.custom_api_keys.CustomApiKeysState
import com.fingerprintjs.android.fpjs_pro_demo.domain.identification.FingerprintJSProResult
import com.fingerprintjs.android.fpjs_pro_demo.domain.smart_signals.SmartSignalsResponse

class MockAnalyticsRecorder : AnalyticsRecorder {
    var identificationRequestedCount = 0
        private set
    val identificationResults = mutableListOf<FingerprintJSProResult>()

    override fun recordScreen(screenName: String) = Unit

    override fun recordApiKeys(state: CustomApiKeysState) = Unit

    override fun recordApiKeysChanged(state: CustomApiKeysState) = Unit

    override fun recordIdentificationRequested() {
        identificationRequestedCount++
    }

    override fun recordIdentification(result: FingerprintJSProResult) {
        identificationResults += result
    }

    override fun recordSmartSignals(result: SmartSignalsResponse) = Unit
}
