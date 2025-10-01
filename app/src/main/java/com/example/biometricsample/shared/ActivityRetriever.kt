package com.example.biometricsample.shared

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicReference

class ActivityRetriever(
    context: Context,
) {

    private val currentActivityRef = AtomicReference<WeakReference<AppCompatActivity>?>(null)

    init {
        val app = context.applicationContext as Application
        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                updateCurrent(activity)
            }

            override fun onActivityStarted(activity: Activity) {
                updateCurrent(activity)
            }

            override fun onActivityResumed(activity: Activity) {
                updateCurrent(activity)
            }

            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

            override fun onActivityDestroyed(activity: Activity) {
                if (currentActivityRef.get()?.get() == activity) {
                    currentActivityRef.set(null)
                }
            }

            private fun updateCurrent(activity: Activity) {
                if (activity is AppCompatActivity) {
                    currentActivityRef.set(WeakReference(activity))
                }
            }
        })
    }

    fun getOrNull(): AppCompatActivity? {
        val activity = currentActivityRef.get()?.get()
        return if (activity?.isFinishing == true || activity?.isDestroyed == true) {
            null
        } else {
            activity
        }
    }
}
