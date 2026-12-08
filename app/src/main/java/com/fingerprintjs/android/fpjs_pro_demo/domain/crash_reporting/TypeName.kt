package com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting

internal fun Throwable.typeName(): String =
    generateSequence<Class<*>>(javaClass) { it.superclass }
        .first { type -> listOf("java.", "javax.", "android.").any { type.name.startsWith(it) } }
        .simpleName
