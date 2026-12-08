package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

import android.content.ActivityNotFoundException
import com.fingerprint.android.ApiKeyNotFound
import com.fingerprint.android.ApiKeyRequired
import com.fingerprint.android.ClientTimeout
import com.fingerprint.android.EnvironmentRestricted
import com.fingerprint.android.Error
import com.fingerprint.android.FeatureNotEnabled
import com.fingerprint.android.InstallationMethodRestricted
import com.fingerprint.android.NetworkUnavailableError
import com.fingerprint.android.RequestTimeout
import com.fingerprint.android.SecretApiKeyNotFound
import com.fingerprint.android.SecretApiKeyRequired
import com.fingerprint.android.SubscriptionNotActive
import com.fingerprint.android.SubscriptionNotFound
import com.fingerprint.android.SubscriptionRestricted
import com.fingerprint.android.TooManyRequest
import com.fingerprint.android.WrongRegion
import com.fingerprintjs.android.fpjs_pro_demo.di.AppScope
import com.fingerprintjs.android.fpjs_pro_demo.domain.identification.stableCode
import com.fingerprintjs.android.fpjs_pro_demo.storage.StorageKey
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

@AppScope
class ErrorRecorderImpl @Inject constructor(
    private val crashReporter: CrashReporter,
    private val breadcrumbRecorder: BreadcrumbRecorder,
) : ErrorRecorder {

    private val reportedStorageFailures = ConcurrentHashMap.newKeySet<String>()

    override fun recordIdentificationFailure(error: Error, customKeysEnabled: Boolean) {
        if (error.isExpected() || (customKeysEnabled && error.isCustomKeysMistake())) return
        crashReporter.recordException(NonFatalError.Identification(error.stableCode()))
    }

    override fun recordNetworkFailure(throwable: Throwable) {
        if (OFFLINE_OR_TIMEOUT_EXCEPTIONS.any { it.isInstance(throwable) }) return
        crashReporter.recordException(NonFatalError.Network(throwable.typeName()))
    }

    override fun recordHttpFailure(statusCode: Int, customKeysEnabled: Boolean) {
        if (statusCode == TOO_MANY_REQUESTS || (customKeysEnabled && statusCode in CLIENT_ERROR_CODES)) return
        crashReporter.recordException(NonFatalError.Network("http_$statusCode"))
    }

    override fun recordSmartSignalsParseFailure() {
        crashReporter.recordException(NonFatalError.SmartSignalsParse())
    }

    override fun recordStorageFailure(
        operation: ErrorRecorder.StorageOperation,
        key: StorageKey?,
        throwable: Throwable,
    ) {
        val keyName = key?.representation ?: NO_KEY
        if (!reportedStorageFailures.add("${operation.name}:$keyName")) return
        crashReporter.recordException(
            throwable = NonFatalError.Storage(
                operation = operation,
                key = keyName,
                causeName = throwable.typeName(),
            )
        )
    }

    override fun recordInvalidRegion() {
        crashReporter.recordException(NonFatalError.InvalidRegion())
    }

    override fun recordIntentFailure(target: ErrorRecorder.IntentTarget, throwable: Throwable) {
        if (throwable is ActivityNotFoundException) {
            breadcrumbRecorder.intentUnavailable(target)
            return
        }
        crashReporter.recordException(NonFatalError.Intent(target, throwable.typeName()))
    }

    override fun recordUncaughtCoroutineException(coroutineName: String?, throwable: Throwable) {
        crashReporter.setKey(KEY_COROUTINE, coroutineName ?: APP_SCOPE_COROUTINE)
        crashReporter.recordException(throwable)
        crashReporter.setKey(KEY_COROUTINE, "")
    }

    private fun Error.isExpected(): Boolean = when (this) {
        is NetworkUnavailableError, is ClientTimeout, is RequestTimeout, is TooManyRequest -> true
        else -> false
    }

    private fun Error.isCustomKeysMistake(): Boolean = when (this) {
        is ApiKeyRequired, is ApiKeyNotFound, is SecretApiKeyRequired, is SecretApiKeyNotFound, is WrongRegion,
        is SubscriptionNotActive, is SubscriptionNotFound, is SubscriptionRestricted, is FeatureNotEnabled,
        is EnvironmentRestricted, is InstallationMethodRestricted -> true
        else -> false
    }

    companion object {
        const val KEY_COROUTINE = "coroutine"
        private const val APP_SCOPE_COROUTINE = "app_scope"
        private val CLIENT_ERROR_CODES = 400..499
        private const val TOO_MANY_REQUESTS = 429
        private val OFFLINE_OR_TIMEOUT_EXCEPTIONS = listOf(
            UnknownHostException::class,
            ConnectException::class,
            NoRouteToHostException::class,
            SocketTimeoutException::class,
        )
        private const val NO_KEY = "no key"
    }
}
