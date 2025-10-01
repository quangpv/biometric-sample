package com.example.biometricsample.shared

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

abstract class BaseActivity(contentLayoutId: Int) : AppCompatActivity(contentLayoutId) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onCreate(owner: LifecycleOwner) {
                registerListenErrors()
            }

            override fun onDestroy(owner: LifecycleOwner) {
                owner.lifecycle.removeObserver(this)
            }
        })
    }

    @SuppressLint("RestrictedApi")
    private fun registerListenErrors() {
        this.viewModelStore.keys().forEach {
            val viewModel = this.viewModelStore[it]
            if (viewModel is BaseViewModel) viewModel.error.observe(this) { x ->
                showToast(x.message ?: x.cause?.message ?: "Unknown error")
            }
        }
    }

    fun showToast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

}