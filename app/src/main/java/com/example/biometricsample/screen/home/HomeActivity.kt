package com.example.biometricsample.screen.home

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.Switch
import androidx.annotation.RequiresApi
import com.example.biometricsample.R
import com.example.biometricsample.shared.BaseActivity
import org.koin.androidx.viewmodel.ext.android.viewModel

class HomeActivity : BaseActivity(R.layout.activity_home) {
    private val viewModel by viewModel<HomeViewModel>()

    @SuppressLint("UseSwitchCompatOrMaterialCode")
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val btnPayment = findViewById<Button>(R.id.btnPayment)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val btnBackToLogin = findViewById<Button>(R.id.btnBackToLogin)
        val switchFingerprint = findViewById<Switch>(R.id.switchFingerprint)

        viewModel.successMessage.observe(this) {
            showToast(it)
        }
        viewModel.errorMessage.observe(this) {
            showToast(it)
        }

        viewModel.fingerprintEnabled.observe(this) {
            switchFingerprint.isChecked = it
        }

        switchFingerprint.setOnClickListener {
            viewModel.setFingerprintEnabled(switchFingerprint.isChecked)
        }
        btnPayment.setOnClickListener {
            viewModel.performPayment()
        }

        btnLogout.setOnClickListener {
            viewModel.logout()
        }

        btnBackToLogin.setOnClickListener {
            viewModel.backToLogin()
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.load()
    }
}
