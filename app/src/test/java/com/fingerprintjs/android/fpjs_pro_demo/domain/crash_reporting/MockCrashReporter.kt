package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

class MockCrashReporter : CrashReporter {
    val keys = mutableMapOf<String, Any>()
    val exceptions = mutableListOf<Throwable>()
    val exceptionKeys = mutableMapOf<Throwable, Map<String, String>>()
    val logs = mutableListOf<String>()
    var recordedUserId: String? = null
        private set

    override fun recordException(throwable: Throwable) {
        exceptions += throwable
    }

    override fun recordException(throwable: Throwable, eventKeys: Map<String, String>) {
        exceptions += throwable
        exceptionKeys[throwable] = eventKeys
    }

    override fun log(message: String) {
        logs += message
    }

    override fun setKey(key: String, value: String) {
        keys[key] = value
    }

    override fun setKey(key: String, value: Boolean) {
        keys[key] = value
    }

    override fun setUserId(userId: String) {
        recordedUserId = userId
    }
}
