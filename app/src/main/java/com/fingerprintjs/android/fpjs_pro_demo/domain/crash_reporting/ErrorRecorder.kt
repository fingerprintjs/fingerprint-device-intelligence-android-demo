package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

import com.fingerprint.android.Error
import com.fingerprintjs.android.fpjs_pro_demo.storage.StorageKey

interface ErrorRecorder {

    fun recordIdentificationFailure(error: Error, customKeysEnabled: Boolean)

    fun recordNetworkFailure(throwable: Throwable)

    fun recordHttpFailure(statusCode: Int, customKeysEnabled: Boolean)

    fun recordSmartSignalsParseFailure()

    fun recordStorageFailure(operation: StorageOperation, key: StorageKey?, throwable: Throwable)

    fun recordInvalidRegion()

    fun recordIntentFailure(target: IntentTarget, throwable: Throwable)

    fun recordUncaughtCoroutineException(coroutineName: String?, throwable: Throwable)

    enum class StorageOperation { Read, Write, Clear, Serialize, Deserialize }

    enum class IntentTarget { Url, PlayStore }
}
