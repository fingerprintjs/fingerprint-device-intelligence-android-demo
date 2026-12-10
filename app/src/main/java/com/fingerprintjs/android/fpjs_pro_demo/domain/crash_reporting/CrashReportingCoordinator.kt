package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

import com.fingerprintjs.android.fpjs_pro_demo.di.AppScope
import com.fingerprintjs.android.fpjs_pro_demo.domain.custom_api_keys.CustomApiKeysUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@AppScope
class CrashReportingCoordinator @Inject constructor(
    private val crashContextRecorder: CrashContextRecorder,
    private val customApiKeysUseCase: CustomApiKeysUseCase,
    private val scope: CoroutineScope,
) {

    fun start() {
        crashContextRecorder.recordBuild()
        crashContextRecorder.recordDevice()
        customApiKeysUseCase.state
            .onEach(crashContextRecorder::recordApiKeys)
            .drop(1)
            .onEach { crashContextRecorder.clearIdentification() }
            .launchIn(scope)
    }
}
