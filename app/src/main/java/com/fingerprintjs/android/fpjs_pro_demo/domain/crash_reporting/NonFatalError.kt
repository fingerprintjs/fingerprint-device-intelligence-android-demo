package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

sealed class NonFatalError(message: String) : Exception(message) {

    class Identification(code: String) : NonFatalError("Identification failed: $code")

    class Network(reason: String) : NonFatalError("Smart Signals request failed: $reason")

    class SmartSignalsParse : NonFatalError("Smart Signals response could not be parsed")

    class Storage(operation: ErrorRecorder.StorageOperation, key: String, causeName: String) :
        NonFatalError("Storage ${operation.name.lowercase()} failed for $key: $causeName")

    class InvalidRegion : NonFatalError("Stored region is not a known region")

    class Intent(target: ErrorRecorder.IntentTarget, causeName: String) :
        NonFatalError("Opening ${target.name.lowercase()} failed: $causeName")
}
