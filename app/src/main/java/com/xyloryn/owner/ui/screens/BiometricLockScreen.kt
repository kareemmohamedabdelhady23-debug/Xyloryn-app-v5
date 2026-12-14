package com.xyloryn.owner.ui.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.ui.components.XylorynCompanyLogo
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.data.preferences.SecurePreferencesStore
import com.xyloryn.owner.ui.theme.LocalXylorynColors

@Composable
fun BiometricLockScreen(
    language: AppLanguage,
    appPasscode: String,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalXylorynColors.current
    val s = LocalStrings.current
    val isAr = language == AppLanguage.AR

    val secureStore = remember { SecurePreferencesStore(context) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showPasswordField by remember { mutableStateOf(false) }
    var enteredPassword by remember { mutableStateOf("") }
    var failedAttempts by remember { mutableStateOf(0) }
    var lockUntilMs by remember { mutableStateOf(0L) }

    fun verifyAppPassword() {
        val now = System.currentTimeMillis()
        if (now < lockUntilMs) {
            val sec = ((lockUntilMs - now) / 1000L) + 1
            errorText = if (isAr) "محاولات كثيرة — انتظر ${sec}ث" else "Too many attempts — wait ${sec}s"
            return
        }
        val clean = enteredPassword.trim()
        if (!secureStore.hasConfiguredPasscode()) {
            if (clean.length < 4) {
                errorText = if (isAr) "أدخل رمز PIN جديد (4 أرقام على الأقل)" else "Set a new PIN (4+ characters)"
                return
            }
            secureStore.saveAppPasscode(clean)
            errorText = null
            onUnlocked()
            return
        }
        if (secureStore.verifyPasscode(clean)) {
            failedAttempts = 0
            errorText = null
            onUnlocked()
        } else {
            failedAttempts++
            if (failedAttempts >= 5) {
                lockUntilMs = now + 30_000L
                failedAttempts = 0
            }
            errorText = if (isAr) "كلمة مرور التطبيق غير صحيحة" else "Incorrect app password"
        }
    }

    fun triggerBiometricOnly() {
        val activity = context as? FragmentActivity ?: run {
            showPasswordField = true
            return
        }
        val manager = BiometricManager.from(context)
        // Strict biometric-only (Face / Fingerprint) — never falls back to device PIN/Pattern
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        if (manager.canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
            showPasswordField = true
            errorText = if (isAr) {
                "البصمة غير مفعلة على الجهاز — استخدم كلمة مرور التطبيق"
            } else {
                "Biometrics unavailable — use your XYLORYN app password"
            }
            return
        }
        val executor = ContextCompat.getMainExecutor(context)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onUnlocked()
                }

                override fun onAuthenticationFailed() {
                    errorText = s.biometricErrFailed
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    showPasswordField = true
                    if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                        errorCode != BiometricPrompt.ERROR_USER_CANCELED
                    ) {
                        errorText = s.biometricErrCanceled
                    }
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(s.biometricTitle)
            .setSubtitle(s.biometricSubtitle)
            .setAllowedAuthenticators(authenticators)
            .setNegativeButtonText(if (isAr) "كلمة مرور التطبيق" else "App Password")
            .build()
        prompt.authenticate(info)
    }

    LaunchedEffect(Unit) { triggerBiometricOnly() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                XylorynCompanyLogo(modifier = Modifier.size(110.dp))
                Spacer(modifier = Modifier.height(14.dp))
                Icon(
                    imageVector = Icons.Rounded.Fingerprint,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = s.biometricTitle,
                    color = colors.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isAr) "افتح ببصمة الوجه/الإصبع أو كلمة مرور XYLORYN الخاصة" else "Unlock with Face/Fingerprint or your separate XYLORYN password",
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                if (errorText != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = errorText!!,
                        color = colors.accent,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }

                if (showPasswordField) {
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = enteredPassword,
                        onValueChange = {
                            enteredPassword = it
                            errorText = null
                        },
                        label = {
                            Text(
                                text = if (isAr) "كلمة مرور التطبيق (الافتراضي 2026)" else "XYLORYN Password (default 2026)",
                                fontSize = 12.sp
                            )
                        },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.glassBorder,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { verifyAppPassword() }),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { verifyAppPassword() },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isAr) "دخول بكلمة المرور" else "Unlock with Password",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { triggerBiometricOnly() },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isAr) "فتح بالبصمة / الوجه" else "Unlock with Biometrics",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (!showPasswordField) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showPasswordField = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isAr) "استخدام كلمة مرور التطبيق" else "Use App Password",
                            color = colors.textPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
