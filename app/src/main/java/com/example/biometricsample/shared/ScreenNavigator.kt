package com.example.biometricsample.shared

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.biometricsample.screen.home.HomeActivity
import com.example.biometricsample.screen.login.LoginActivity
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class ScreenNavigator(
    private val activityRetriever: ActivityRetriever,
) {
    fun navigateToHome() {
        activityRetriever.getOrNull()?.run {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
    }

    fun navigateToLogin() {
        activityRetriever.getOrNull()?.run {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    suspend fun awaitNavigateToBiometricSettings(): Unit? {
        var isWaiting = false
        return activityRetriever.getOrNull()?.run {
            suspendCancellableCoroutine { con ->
                val observer = object : DefaultLifecycleObserver {

                    override fun onStart(owner: LifecycleOwner) {
                        super.onStart(owner)
                        if (isWaiting) {
                            isWaiting = false
                            owner.lifecycle.removeObserver(this)
                            con.resume(Unit)
                        }
                    }

                    override fun onDestroy(owner: LifecycleOwner) {
                        owner.lifecycle.removeObserver(this)
                        con.resume(null)
                    }
                }
                lifecycle.addObserver(observer)
                val intent = when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                        Intent(Settings.ACTION_BIOMETRIC_ENROLL)
                    }

                    else -> {
                        Intent(Settings.ACTION_SECURITY_SETTINGS)
                    }
                }
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                isWaiting = true
                con.invokeOnCancellation {
                    lifecycle.removeObserver(observer)
                }
            }
        }
    }

}