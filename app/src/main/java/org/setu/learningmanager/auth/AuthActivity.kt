package org.setu.learningmanager.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.setu.learningmanager.R
import org.setu.learningmanager.learn_list.MainActivity

class AuthActivity : AppCompatActivity() {

    private lateinit var authStore: AuthStore

    private lateinit var title: TextView
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var confirmPasswordInput: EditText
    private lateinit var message: TextView
    private lateinit var submitButton: Button
    private lateinit var toggleButton: Button

    private var signingUp = false
    private var busy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        supportActionBar?.hide()

        authStore = AuthStore(this)

        title = findViewById(R.id.authTitle)
        emailInput = findViewById(R.id.authEmail)
        passwordInput = findViewById(R.id.authPassword)
        confirmPasswordInput = findViewById(R.id.authConfirmPassword)
        message = findViewById(R.id.authMessage)
        submitButton = findViewById(R.id.authSubmit)
        toggleButton = findViewById(R.id.authToggle)

        toggleButton.setOnClickListener {
            signingUp = !signingUp

            passwordInput.text.clear()
            confirmPasswordInput.text.clear()
            message.text = ""

            updateScreen()
        }

        submitButton.setOnClickListener {
            submit()
        }
    }

    private fun updateScreen() {
        if (signingUp) {
            title.text = "Create account"
            submitButton.text = "Sign up"
            toggleButton.text = "Already have an account? Sign in"
            confirmPasswordInput.visibility = View.VISIBLE
        } else {
            title.text = "Sign in"
            submitButton.text = "Sign in"
            toggleButton.text = "New here? Create an account"
            confirmPasswordInput.visibility = View.GONE
        }
    }

    private fun submit() {
        if (busy) return

        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString()
        val confirmation = confirmPasswordInput.text.toString()

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            message.text = "Enter a valid email address."
            return
        }

        if (password.isEmpty()) {
            message.text = "Enter your password."
            return
        }

        if (signingUp && password.length < 8) {
            message.text = "Use at least 8 characters for your password."
            return
        }

        if (signingUp && password != confirmation) {
            message.text = "Passwords do not match."
            return
        }

        val creatingAccount = signingUp

        setBusy(true)
        message.text = "Please wait…"

        // Run password hashing separately so the screen stays responsive.
        Thread {
            val result = runCatching {
                if (creatingAccount) {
                    authStore.signUp(email, password)
                } else {
                    authStore.signIn(email, password)
                }
            }

            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread

                setBusy(false)

                result.fold(
                    onSuccess = { success ->
                        if (!success) {
                            message.text = if (creatingAccount) {
                                "An account with this email already exists."
                            } else {
                                "Email or password is incorrect."
                            }
                        } else if (creatingAccount) {
                            signingUp = false
                            passwordInput.text.clear()
                            confirmPasswordInput.text.clear()
                            updateScreen()
                            message.text = "Account created. Sign in to continue."
                        } else {
                            openHome()
                        }
                    },
                    onFailure = {
                        message.text = "Unable to access your account. Try again."
                    }
                )
            }
        }.start()
    }

    private fun setBusy(value: Boolean) {
        busy = value

        submitButton.isEnabled = !value
        toggleButton.isEnabled = !value
        emailInput.isEnabled = !value
        passwordInput.isEnabled = !value
        confirmPasswordInput.isEnabled = !value
    }

    private fun openHome() {
        val intent = Intent(this, MainActivity::class.java)

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}