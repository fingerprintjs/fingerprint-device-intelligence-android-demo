package com.fingerprintjs.android.fpjs_pro_demo.domain.identification

import com.fingerprint.android.ResponseCannotBeParsed
import junit.framework.TestCase
import org.junit.Test

class ErrorStableCodeUnitTests {

    @Test
    fun givenResponseCannotBeParsed_whenStableCode_thenReturnsResponseCannotBeParsed() {
        val error = ResponseCannotBeParsed("event-1", "error description")

        TestCase.assertEquals("response_cannot_be_parsed", error.stableCode())
    }
}
