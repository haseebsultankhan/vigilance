package com.nadra.vigilance.ui.login

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.nadra.vigilance.R
import com.nadra.vigilance.utils.*

class LoginFragment : Fragment() {

    private var isPasswordVisible = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ─── Bind Input Fields ────────────────────────────────
        val citizenInput = view.findViewById<View>(R.id.inputCitizenNumber)
        val citizenFields = ViewBindingHelper.bindInputField(
            root = citizenInput,
            labelText = getString(R.string.label_citizen_number),
            hintText = getString(R.string.hint_cnic),
            inputType = InputType.TYPE_CLASS_NUMBER
        )

        val passwordInput = view.findViewById<View>(R.id.inputPassword)
        val passwordLabel = passwordInput.findViewById<TextView>(R.id.tvLabel)
        val passwordEt = passwordInput.findViewById<EditText>(R.id.etInput)
        val passwordToggle = passwordInput.findViewById<ImageView>(R.id.btnTogglePassword)
        val passwordError = passwordInput.findViewById<TextView>(R.id.tvError)

        passwordLabel.text = getString(R.string.label_password)
        passwordEt.hint = getString(R.string.hint_password)
        passwordEt.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD

        // ─── Password Visibility Toggle ───────────────────────
        passwordToggle.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                passwordEt.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                passwordToggle.setImageResource(R.drawable.ic_visibility)
            } else {
                passwordEt.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                passwordToggle.setImageResource(R.drawable.ic_visibility_off)
            }
            passwordEt.setSelection(passwordEt.text.length)
        }

        // ─── Login Button ─────────────────────────────────────
        val btnLogin = view.findViewById<View>(R.id.btnLogin)
        btnLogin.setOnClickListener {
            val cnic = citizenFields.input.text.toString().trim()
            val password = passwordEt.text.toString().trim()

            // Reset errors
            citizenFields.error.gone()
            passwordError.gone()

            var isValid = true

            if (cnic.isEmpty()) {
                citizenFields.error.text = getString(R.string.error_field_required)
                citizenFields.error.visible()
                isValid = false
            } else if (!cnic.isValidCnic()) {
                citizenFields.error.text = getString(R.string.error_invalid_cnic)
                citizenFields.error.visible()
                isValid = false
            }

            if (password.isEmpty()) {
                passwordError.text = getString(R.string.error_field_required)
                passwordError.visible()
                isValid = false
            }

            if (isValid) {
                // TODO: Call authentication API
                findNavController().navigate(R.id.action_login_to_home)
            }
        }

        // ─── Continue Offline ─────────────────────────────────
        val btnOffline = view.findViewById<View>(R.id.btnContinueOffline)
        btnOffline.setOnClickListener {
            // TODO: Set offline mode flag in SharedPreferences
            findNavController().navigate(R.id.action_login_to_home)
        }

        // ─── Forgot Password ──────────────────────────────────
        val tvForgot = view.findViewById<TextView>(R.id.tvForgotPassword)
        tvForgot.setOnClickListener {
            // TODO: Navigate to forgot password flow
            requireContext().showToast("Forgot password flow coming soon")
        }
    }
}
