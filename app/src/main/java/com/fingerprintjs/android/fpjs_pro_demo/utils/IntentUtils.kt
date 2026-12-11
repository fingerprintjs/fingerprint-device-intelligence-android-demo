package com.fingerprintjs.android.fpjs_pro_demo.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.fingerprintjs.android.fpjs_pro_demo.constants.URLs
import com.fingerprintjs.android.fpjs_pro_demo.di.getAppComponent
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.BreadcrumbRecorder.UserAction
import com.fingerprintjs.android.fpjs_pro_demo.domain.crash_reporting.ErrorRecorder.IntentTarget
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.andThenRecover
import com.github.michaelbull.result.onFailure
import com.github.michaelbull.result.runCatching

object IntentUtils {
    fun openUrl(context: Context, url: String) {
        context.getAppComponent().breadcrumbRecorder.userAction(UserAction.OpenLink)
        openUrlInternal(context, url)
            .onFailure {
                context.getAppComponent().errorRecorder.recordIntentFailure(IntentTarget.Url, it)
                Toast.makeText(
                    context,
                    "Error opening URL",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    fun openAppInPlayStore(context: Context) {
        context.getAppComponent().breadcrumbRecorder.userAction(UserAction.OpenPlayStore)
        playStoreCurrentAppUrl(context)
            .andThen { url ->
                runCatching {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse(url)
                        setPackage("com.android.vending")
                    }
                    context.startActivity(intent)
                }
                    .andThenRecover { openUrlInternal(context, url) }
            }
            .onFailure {
                context.getAppComponent().errorRecorder.recordIntentFailure(IntentTarget.PlayStore, it)
                Toast.makeText(
                    context,
                    "Error opening Play Store page",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun openUrlInternal(context: Context, url: String): Result<*, Throwable> {
        return runCatching {
            val uri = Uri.parse(url)!!
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private fun playStoreCurrentAppUrl(context: Context): Result<String, Throwable> {
        return runCatching {
            Uri.parse(URLs.playStoreListing)
                .buildUpon()
                .appendQueryParameter("id", context.packageName)
                .toString()
        }
    }
}
