package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

internal fun Throwable.typeName(): String = this::class.java.simpleName
