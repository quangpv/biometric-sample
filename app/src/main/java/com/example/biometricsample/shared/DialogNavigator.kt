package com.example.biometricsample.shared

import androidx.appcompat.app.AlertDialog
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class DialogNavigator(
    private val activityRetriever: ActivityRetriever,
) {
    fun showRequireLoginWithAccount() {
        AlertDialog.Builder(activityRetriever.getOrNull() ?: return)
            .setTitle("Login Required")
            .setMessage("Please login with your account to continue")
            .show()
    }

    fun showRequireEnabledFingerprintFirst() {
        AlertDialog.Builder(activityRetriever.getOrNull() ?: return)
            .setTitle("Fingerprint required")
            .setMessage("Please enable fingerprint feature to continue")
            .show()
    }

    fun showRequireLoginAfterFingerprintChanged() {
        AlertDialog.Builder(activityRetriever.getOrNull() ?: return)
            .setTitle("Fingerprint changes")
            .setMessage("The fingerprint has been changed, please re-login with account to continue")
            .show()
    }

    suspend fun confirmReLoginAfterFingerprintChanged(): Boolean {
        val context = activityRetriever.getOrNull() ?: return false
        return suspendCancellableCoroutine {
            val dialog = AlertDialog.Builder(context)
                .setTitle("Fingerprint changes")
                .setMessage("The fingerprint has been changed, please re-login with account to continue")
                .setCancelable(false)
                .setPositiveButton("Ok") { _, _ ->
                    it.resume(true)
                }
                .show()
            it.invokeOnCancellation {
                dialog.dismiss()
            }
        }
    }

    suspend fun confirmOpenSettingsEnrollFingerprint(): Boolean? {
        val context = activityRetriever.getOrNull() ?: return false
        return suspendCancellableCoroutine {
            val dialog = AlertDialog.Builder(context)
                .setTitle("Enroll Fingerprint")
                .setMessage("To enable fingerprint feature, please go to settings and enroll fingerprint")
                .setCancelable(true)
                .setPositiveButton("Ok") { _, _ ->
                    it.resume(true)
                }
                .show()
            it.invokeOnCancellation {
                dialog.dismiss()
            }
        }
    }

}