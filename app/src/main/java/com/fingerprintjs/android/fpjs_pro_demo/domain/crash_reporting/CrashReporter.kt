package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

interface CrashReporter {

    fun recordException(throwable: Throwable)

    fun recordException(throwable: Throwable, keys: Map<String, String>)

    fun log(message: String)

    fun setKey(key: String, value: String)

    fun setKey(key: String, value: Boolean)

    fun setUserId(userId: String)
}
