package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

import com.fingerprintjs.android.fpjs_pro_demo.domain.custom_api_keys.CustomApiKeysState
import com.fingerprintjs.android.fpjs_pro_demo.domain.identification.FingerprintJSProResult

interface CrashContextRecorder {

    fun recordBuild()

    fun recordDevice()

    fun recordApiKeys(state: CustomApiKeysState)

    fun recordIdentification(result: FingerprintJSProResult)

    fun clearIdentification()
}
