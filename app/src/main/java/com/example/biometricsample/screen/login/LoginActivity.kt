package com.example.biometricsample.screen.login

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.example.biometricsample.R
import com.example.biometricsample.shared.BaseActivity
import org.koin.androidx.viewmodel.ext.android.viewModel

class LoginActivity : BaseActivity(R.layout.activity_login) {

    private val viewModel by viewModel<LoginViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val edtUser = findViewById<EditText>(R.id.edtUsername)
        val edtPass = findViewById<EditText>(R.id.edtPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnFingerprint = findViewById<Button>(R.id.btnFingerprint)

        viewModel.isPending.observe(this) {
            btnLogin.isEnabled = !it
            btnFingerprint.isEnabled = !it
        }
        viewModel.error.observe(this) {
            Toast.makeText(
                this@LoginActivity,
                it.message ?: "Unknown error",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnFingerprint.setOnClickListener {
            viewModel.loginByFingerprint()
        }

        btnLogin.setOnClickListener {
            val username = edtUser.text.toString()
            val password = edtPass.text.toString()
            viewModel.loginByAccount(username, password)
        }
    }
}
