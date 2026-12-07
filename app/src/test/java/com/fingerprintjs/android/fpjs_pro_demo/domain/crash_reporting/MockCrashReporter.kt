package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

class MockCrashReporter : CrashReporter {
    val keys = mutableMapOf<String, Any>()
    val exceptions = mutableListOf<Throwable>()
    val logs = mutableListOf<String>()
    var recordedUserId: String? = null
        private set

    override fun recordException(throwable: Throwable) {
        exceptions += throwable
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
