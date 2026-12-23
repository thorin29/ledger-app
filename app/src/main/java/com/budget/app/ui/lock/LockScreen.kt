package com.budget.app.ui.lock

import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.budget.app.ui.theme.Budget
import com.budget.app.ui.theme.Ph
import com.budget.app.ui.theme.PhIcon

/** Fingerprint (or face) first; the phone's PIN, pattern or password when that doesn't work. */
object Unlock {
    // Strong biometrics with the screen lock as backup needs Android 11; before that, any biometric.
    private val allowed: Int
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) BIOMETRIC_STRONG or DEVICE_CREDENTIAL else BIOMETRIC_WEAK or DEVICE_CREDENTIAL

    /** Whether this phone can lock Ledger: it needs a screen lock (and ideally a fingerprint). */
    fun available(activity: FragmentActivity): Boolean =
        BiometricManager.from(activity).canAuthenticate(allowed) == BiometricManager.BIOMETRIC_SUCCESS

    /** Shows Android's unlock prompt; [onDone] gets true when it unlocked. */
    fun prompt(activity: FragmentActivity, title: String, onDone: (Boolean) -> Unit): BiometricPrompt {
        val prompt = BiometricPrompt(activity, ContextCompat.getMainExecutor(activity), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onDone(true)
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) = onDone(false)
        })
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle("Use your fingerprint or your phone's PIN")
            .setAllowedAuthenticators(allowed)
            .build()
        prompt.authenticate(info)
        return prompt
    }
}

/** Covers the app until it's unlocked; asks right away and again on Unlock. */
@Composable
fun LockScreen(onUnlocked: () -> Unit) {
    val c = Budget.colors
    val activity = LocalContext.current as? FragmentActivity
    var showing by remember { mutableStateOf<BiometricPrompt?>(null) }
    val ask = {
        activity?.let { a -> showing = Unlock.prompt(a, "Unlock Ledger") { ok -> if (ok) onUnlocked() } }
        Unit
    }
    LaunchedEffect(Unit) { ask() }
    // Gone without unlocking (the loyalty cards opened): Android's prompt goes too.
    DisposableEffect(Unit) { onDispose { showing?.cancelAuthentication() } }
    Box(
        Modifier
            .fillMaxSize()
            .background(c.background)
            // Nothing under the lock can be touched.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            PhIcon(Ph.SHIELD, null, c.accent, size = 48.dp)
            Text("Ledger is locked", color = c.ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                "Unlock",
                color = c.onAccent,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(c.accent, RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button) { ask() }
                    .padding(horizontal = 28.dp, vertical = 12.dp),
            )
        }
    }
}
