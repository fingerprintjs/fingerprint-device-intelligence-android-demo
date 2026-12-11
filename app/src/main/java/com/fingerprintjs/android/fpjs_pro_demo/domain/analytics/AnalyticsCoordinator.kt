package com.fingerprintjs.android.fpjs_pro_demo.domain.analytics

import com.fingerprintjs.android.fpjs_pro_demo.di.AppScope
import com.fingerprintjs.android.fpjs_pro_demo.domain.custom_api_keys.CustomApiKeysUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@AppScope
class AnalyticsCoordinator @Inject constructor(
    private val analyticsRecorder: AnalyticsRecorder,
    private val customApiKeysUseCase: CustomApiKeysUseCase,
    private val scope: CoroutineScope,
) {

    fun start() {
        customApiKeysUseCase.state
            .onEach(analyticsRecorder::recordApiKeys)
            .drop(1)
            .onEach(analyticsRecorder::recordApiKeysChanged)
            .launchIn(scope)
    }
}
