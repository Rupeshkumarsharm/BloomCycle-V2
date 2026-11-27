package com.example.util

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

enum class DeviceAuthUnavailableReason {
  NO_SECURE_SCREEN_LOCK,
  AUTHENTICATOR_UNAVAILABLE
}

sealed interface DeviceAuthPlan {
  val isAvailable: Boolean

  data class UseBiometricPrompt(
    val allowedAuthenticators: Int,
    val supportsBiometric: Boolean,
    val supportsDeviceCredential: Boolean
  ) : DeviceAuthPlan {
    override val isAvailable: Boolean = true
  }

  data object UseConfirmDeviceCredentialIntent : DeviceAuthPlan {
    override val isAvailable: Boolean = true
  }

  data class Unavailable(val reason: DeviceAuthUnavailableReason) : DeviceAuthPlan {
    override val isAvailable: Boolean = false
  }
}

data class DeviceAuthCapabilities(
  val isDeviceSecure: Boolean,
  val canAuthStrongBiometric: Int = BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
  val canAuthWeakBiometric: Int = BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
  val canAuthStrongOrDeviceCredential: Int = BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED,
  val canAuthWeakOrDeviceCredential: Int = BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED,
  val canAuthDeviceCredentialOnly: Int = BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED
)

/**
 * Pure API-level authenticator selection policy for offline PIN recovery across API 24+.
 *
 * Compatibility constraints enforced by AndroidX Biometric 1.1.0:
 * - API 28–29: BIOMETRIC_STRONG | DEVICE_CREDENTIAL is unsupported and throws IllegalArgumentException.
 * - API 24–29: DEVICE_CREDENTIAL alone is unsupported in BiometricPrompt; use BIOMETRIC_WEAK | DEVICE_CREDENTIAL
 *   when biometrics are enrolled, or KeyguardManager.createConfirmDeviceCredentialIntent when only a
 *   screen-lock credential is present (e.g. no biometric hardware or no biometrics enrolled).
 * - API 30+: BIOMETRIC_STRONG | DEVICE_CREDENTIAL, BIOMETRIC_WEAK | DEVICE_CREDENTIAL, and
 *   DEVICE_CREDENTIAL alone are natively supported by BiometricPrompt.
 */
object DeviceAuthPolicy {
  fun resolvePlan(sdkInt: Int, capabilities: DeviceAuthCapabilities): DeviceAuthPlan {
    if (!capabilities.isDeviceSecure) {
      return DeviceAuthPlan.Unavailable(DeviceAuthUnavailableReason.NO_SECURE_SCREEN_LOCK)
    }

    if (sdkInt >= Build.VERSION_CODES.R) {
      if (
        capabilities.canAuthStrongBiometric == BiometricManager.BIOMETRIC_SUCCESS &&
        capabilities.canAuthStrongOrDeviceCredential == BiometricManager.BIOMETRIC_SUCCESS
      ) {
        return DeviceAuthPlan.UseBiometricPrompt(
          allowedAuthenticators = BIOMETRIC_STRONG or DEVICE_CREDENTIAL,
          supportsBiometric = true,
          supportsDeviceCredential = true
        )
      }

      if (
        capabilities.canAuthWeakBiometric == BiometricManager.BIOMETRIC_SUCCESS &&
        capabilities.canAuthWeakOrDeviceCredential == BiometricManager.BIOMETRIC_SUCCESS
      ) {
        return DeviceAuthPlan.UseBiometricPrompt(
          allowedAuthenticators = BIOMETRIC_WEAK or DEVICE_CREDENTIAL,
          supportsBiometric = true,
          supportsDeviceCredential = true
        )
      }

      if (capabilities.canAuthDeviceCredentialOnly == BiometricManager.BIOMETRIC_SUCCESS) {
        return DeviceAuthPlan.UseBiometricPrompt(
          allowedAuthenticators = DEVICE_CREDENTIAL,
          supportsBiometric = false,
          supportsDeviceCredential = true
        )
      }

      if (capabilities.canAuthStrongOrDeviceCredential == BiometricManager.BIOMETRIC_SUCCESS) {
        return DeviceAuthPlan.UseBiometricPrompt(
          allowedAuthenticators = BIOMETRIC_STRONG or DEVICE_CREDENTIAL,
          supportsBiometric = false,
          supportsDeviceCredential = true
        )
      }

      if (capabilities.canAuthWeakOrDeviceCredential == BiometricManager.BIOMETRIC_SUCCESS) {
        return DeviceAuthPlan.UseBiometricPrompt(
          allowedAuthenticators = BIOMETRIC_WEAK or DEVICE_CREDENTIAL,
          supportsBiometric = false,
          supportsDeviceCredential = true
        )
      }

      return DeviceAuthPlan.Unavailable(DeviceAuthUnavailableReason.AUTHENTICATOR_UNAVAILABLE)
    }

    // API 24–29: Never request BIOMETRIC_STRONG | DEVICE_CREDENTIAL or standalone DEVICE_CREDENTIAL
    // on BiometricPrompt. Use BIOMETRIC_WEAK | DEVICE_CREDENTIAL only when biometrics are enrolled;
    // otherwise launch the system Keyguard confirm-device-credential screen directly.
    if (
      capabilities.canAuthWeakBiometric == BiometricManager.BIOMETRIC_SUCCESS &&
      capabilities.canAuthWeakOrDeviceCredential == BiometricManager.BIOMETRIC_SUCCESS
    ) {
      return DeviceAuthPlan.UseBiometricPrompt(
        allowedAuthenticators = BIOMETRIC_WEAK or DEVICE_CREDENTIAL,
        supportsBiometric = true,
        supportsDeviceCredential = true
      )
    }

    return DeviceAuthPlan.UseConfirmDeviceCredentialIntent
  }
}

object DeviceAuthRecoveryHelper {
  const val PROMPT_TITLE = "Verify device owner"
  const val PROMPT_SUBTITLE_BIOMETRIC_OR_CREDENTIAL =
    "Use your fingerprint, face, or phone screen lock to reset your BloomCycle PIN."
  const val PROMPT_SUBTITLE_CREDENTIAL_ONLY =
    "Use your phone PIN, pattern, or password to reset your BloomCycle PIN."

  fun inspectCapabilities(
    context: Context,
    sdkInt: Int = Build.VERSION.SDK_INT
  ): DeviceAuthCapabilities {
    val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
    val isDeviceSecure = runCatching { keyguardManager?.isDeviceSecure == true }.getOrDefault(false)
    val biometricManager = BiometricManager.from(context)

    val strongBiometric = safeCanAuthenticate(biometricManager, BIOMETRIC_STRONG)
    val weakBiometric = safeCanAuthenticate(biometricManager, BIOMETRIC_WEAK)
    val weakOrCredential = safeCanAuthenticate(biometricManager, BIOMETRIC_WEAK or DEVICE_CREDENTIAL)

    val strongOrCredential = if (sdkInt >= Build.VERSION_CODES.R) {
      safeCanAuthenticate(biometricManager, BIOMETRIC_STRONG or DEVICE_CREDENTIAL)
    } else {
      BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED
    }

    val credentialOnly = if (sdkInt >= Build.VERSION_CODES.R) {
      safeCanAuthenticate(biometricManager, DEVICE_CREDENTIAL)
    } else {
      BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED
    }

    return DeviceAuthCapabilities(
      isDeviceSecure = isDeviceSecure,
      canAuthStrongBiometric = strongBiometric,
      canAuthWeakBiometric = weakBiometric,
      canAuthStrongOrDeviceCredential = strongOrCredential,
      canAuthWeakOrDeviceCredential = weakOrCredential,
      canAuthDeviceCredentialOnly = credentialOnly
    )
  }

  fun inspectAvailability(
    context: Context,
    sdkInt: Int = Build.VERSION.SDK_INT
  ): DeviceAuthPlan {
    return DeviceAuthPolicy.resolvePlan(sdkInt, inspectCapabilities(context, sdkInt))
  }

  fun createConfirmDeviceCredentialIntent(context: Context): Intent? {
    val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
      ?: return null
    if (!runCatching { keyguardManager.isDeviceSecure }.getOrDefault(false)) {
      return null
    }
    @Suppress("DEPRECATION")
    return runCatching {
      keyguardManager.createConfirmDeviceCredentialIntent(
        PROMPT_TITLE,
        PROMPT_SUBTITLE_CREDENTIAL_ONLY
      )
    }.getOrNull()
  }

  fun authenticateWithBiometricPrompt(
    activity: FragmentActivity,
    plan: DeviceAuthPlan.UseBiometricPrompt,
    onSucceeded: () -> Unit,
    onCancelled: () -> Unit,
    onError: (String) -> Unit
  ) {
    val executor = ContextCompat.getMainExecutor(activity)
    val callback = object : BiometricPrompt.AuthenticationCallback() {
      override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
        onSucceeded()
      }

      override fun onAuthenticationFailed() {
        // Android manages biometric retry limits internally; do not increment BloomCycle's
        // PIN attempt counter and do not authorize recovery.
      }

      override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
        when (errorCode) {
          BiometricPrompt.ERROR_USER_CANCELED,
          BiometricPrompt.ERROR_NEGATIVE_BUTTON,
          BiometricPrompt.ERROR_CANCELED -> onCancelled()

          BiometricPrompt.ERROR_LOCKOUT,
          BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> onError(
            "Too many device verification attempts. Wait a moment or unlock your phone first, then try again."
          )

          BiometricPrompt.ERROR_NO_DEVICE_CREDENTIAL -> onError(
            "Set up a phone PIN, pattern, or password in Android Settings to use offline PIN recovery."
          )

          BiometricPrompt.ERROR_NO_BIOMETRICS,
          BiometricPrompt.ERROR_HW_NOT_PRESENT,
          BiometricPrompt.ERROR_HW_UNAVAILABLE -> onError(
            "Device authentication is currently unavailable."
          )

          else -> onError("Device verification could not be completed. Please try again.")
        }
      }
    }

    val subtitle = if (plan.supportsBiometric) {
      PROMPT_SUBTITLE_BIOMETRIC_OR_CREDENTIAL
    } else {
      PROMPT_SUBTITLE_CREDENTIAL_ONLY
    }

    val launched = runCatching {
      val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle(PROMPT_TITLE)
        .setSubtitle(subtitle)
        .setAllowedAuthenticators(plan.allowedAuthenticators)
        .build()
      val prompt = BiometricPrompt(activity, executor, callback)
      prompt.authenticate(promptInfo)
    }

    if (launched.isFailure) {
      onError("Unable to open Android device verification. Please try again.")
    }
  }

  private fun safeCanAuthenticate(
    biometricManager: BiometricManager,
    authenticators: Int
  ): Int {
    return runCatching { biometricManager.canAuthenticate(authenticators) }
      .getOrDefault(BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED)
  }
}
