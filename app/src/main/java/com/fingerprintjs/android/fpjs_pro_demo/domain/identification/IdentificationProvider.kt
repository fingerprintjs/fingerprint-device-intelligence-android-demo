package com.fingerprintjs.android.fpjs_pro_demo.domain.identification

import com.fingerprint.android.Configuration
import com.fingerprint.android.FingerprintException
import com.fingerprint.android.FingerprintFactory
import com.fingerprintjs.android.fpjs_pro_demo.App
import com.fingerprintjs.android.fpjs_pro_demo.constants.Credentials
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.CrashContextRecorder
import com.fingerprintjs.android.fpjs_pro_demo.domain.custom_api_keys.CustomApiKeysUseCase
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import dagger.Lazy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Named

data class VisitorIdResponse(
    val result: FingerprintJSProResult,
    val secret: String,
)

class IdentificationProvider @Inject constructor(
    customApiKeysUseCase: CustomApiKeysUseCase,
    @param:Named("networkTimeoutMillis") private val networkTimeoutMillis: Int,
    @Named("defaultEndpointUrl") defaultEndpointUrl: Lazy<String>,
    private val app: App,
    private val scope: CoroutineScope,
    private val crashContextRecorder: CrashContextRecorder,
) {
    private val secureRandom = SecureRandom()

    private val fingerprintJs = customApiKeysUseCase.state
        .map {
            FingerprintFactory(app).createInstance(
                Configuration(
                    apiKey = if (it.enabled) it.public else Credentials.apiKey,
                    endpointUrl = it.endpointUrl(defaultEndpointUrl.get()),
                    allowUseOfLocationData = true,
                )
            )
        }
        .shareIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            replay = 1
        )

    suspend fun getVisitorId(): VisitorIdResponse {
        val secret = "%08x".format(secureRandom.nextInt())
        val result = withContext(Dispatchers.IO) {
            try {
                Ok(fingerprintJs.first().getVisitorId(networkTimeoutMillis, mapOf<String, Any>("secret" to secret)))
            } catch (e: FingerprintException) {
                Err(e.error)
            }
        }
        crashContextRecorder.recordIdentification(result)
        return VisitorIdResponse(result, secret)
    }
}
