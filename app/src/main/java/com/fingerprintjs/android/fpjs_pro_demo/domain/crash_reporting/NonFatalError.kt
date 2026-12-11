package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

import androidx.annotation.Keep

sealed class NonFatalError(message: String) : Exception(message) {

    @Keep
    class Identification(code: String) : NonFatalError("Identification failed: $code")

    @Keep
    class Network(reason: String) : NonFatalError("Smart Signals request failed: $reason")

    @Keep
    class SmartSignalsParse : NonFatalError("Smart Signals response could not be parsed")

    @Keep
    class Storage(operation: ErrorRecorder.StorageOperation, key: String, causeName: String) :
        NonFatalError("Storage ${operation.name.lowercase()} failed for $key: $causeName")

    @Keep
    class InvalidRegion : NonFatalError("Stored region is not a known region")

    @Keep
    class Intent(target: ErrorRecorder.IntentTarget, causeName: String) :
        NonFatalError("Opening ${target.name.lowercase()} failed: $causeName")
}
