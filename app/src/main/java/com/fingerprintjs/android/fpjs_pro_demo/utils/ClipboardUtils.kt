package com.fingerprintjs.android.fpjs_pro_demo.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.fingerprintjs.android.fpjs_pro_demo.di.getAppComponent
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.BreadcrumbRecorder.UserAction

object ClipboardUtils {
    fun copyToClipboardAndNotifyUser(context: Context, payload: String) {
        context.getAppComponent().breadcrumbRecorder.userAction(UserAction.Copy)
        try {
            val clipboardManager = ContextCompat.getSystemService(context, ClipboardManager::class.java)!!
            clipboardManager.setPrimaryClip(ClipData.newPlainText("", payload))
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
                Toast.makeText(context, "Copied: $payload", Toast.LENGTH_SHORT).show()
            }
        } catch (_: Throwable) {
            Toast.makeText(context, "Copying failed", Toast.LENGTH_SHORT).show()
        }
    }
}
