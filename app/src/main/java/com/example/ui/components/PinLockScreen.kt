package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BloomTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.util.DeviceAuthPlan
import com.example.util.DeviceAuthUnavailableReason
import com.example.util.PinSecurity

/**
 * Screen 06: Soft Sakura Floral PIN Lock Gate.
 * Preserves 100% of PBKDF2 verification, persistent throttling lockout, offline device-owner
 * biometric/screen-lock recovery, and all automated security test tags.
 */
@Composable
fun PinLockOverlay(
  userName: String?,
  errorMessage: String?,
  recoveryErrorMessage: String? = null,
  lockoutRemainingSeconds: Int = 0,
  isVerifyingPin: Boolean = false,
  hasPendingBackupAction: Boolean = false,
  deviceAuthPlan: DeviceAuthPlan = DeviceAuthPlan.Unavailable(DeviceAuthUnavailableReason.NO_SECURE_SCREEN_LOCK),
  resolveDeviceAuthPlan: () -> DeviceAuthPlan = { deviceAuthPlan },
  isRecoverySetupOpen: Boolean = false,
  onPinSubmitted: (String) -> Unit,
  onClearError: () -> Unit,
  onStartPinRecovery: () -> Unit = {},
  onPinRecoveryConfirmed: (String) -> Unit = {},
  onCancelPinRecovery: () -> Unit = {}
) {
  var pin by remember { mutableStateOf("") }
  var showForgotPinDialog by remember { mutableStateOf(false) }
  var activeDialogAuthPlan by remember { mutableStateOf(deviceAuthPlan) }
  val inputLocked = isVerifyingPin || lockoutRemainingSeconds > 0
  val displayedError = recoveryErrorMessage ?: errorMessage
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.rootBackground)
      .testTag("pin_lock_screen")
  ) {
    BotanicalDecorativeLayer(
      placements = BotanicalPresets.PinLockCorners,
      includeBottomWave = true,
      bottomWaveHeight = 82.dp
    )

    Box(
      modifier = Modifier
        .fillMaxSize()
        .systemBarsPadding(),
      contentAlignment = Alignment.Center
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
          .widthIn(max = 460.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp, vertical = 18.dp)
      ) {
        // Brand identity matching Screen 06 reference
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          BloomFlowerMark(size = 44.dp, contentDescription = "BloomCycle sakura mark")
          BloomWordmark(
            showSubtitle = true,
            showSubtitleRules = true,
            compact = true,
            alignment = Alignment.CenterHorizontally
          )
        }

        // Blush circular lock emblem
        Surface(
          shape = CircleShape,
          color = colors.surfaceCardTint,
          border = BorderStroke(1.dp, colors.borderSubtle),
          modifier = Modifier.size(56.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.Lock,
              contentDescription = "App locked",
              tint = colors.primaryAction,
              modifier = Modifier.size(26.dp)
            )
          }
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Text(
            text = "Enter your PIN",
            style = typography.headlineLarge.copy(fontFamily = PlayfairDisplayFontFamily),
            color = colors.textHeadline,
            textAlign = TextAlign.Center
          )
          Text(
            text = when {
              hasPendingBackupAction -> "Unlock to continue your local Excel backup action"
              !userName.isNullOrBlank() -> "Welcome back, $userName — unlock BloomCycle"
              else -> "Unlock BloomCycle to continue"
            },
            style = typography.bodyMedium,
            color = colors.textMuted,
            textAlign = TextAlign.Center
          )
        }

        // Blush rounded 4-dot PIN tray
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = colors.surfaceCardTint,
          border = BorderStroke(1.dp, colors.borderSubtle)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            for (i in 0 until 4) {
              val filled = i < pin.length
              Box(
                modifier = Modifier
                  .size(16.dp)
                  .clip(CircleShape)
                  .background(if (filled) colors.primaryAccent else colors.surfaceCard)
                  .border(
                    width = 1.5.dp,
                    color = if (filled) colors.primaryAccent else colors.borderHover,
                    shape = CircleShape
                  )
              )
            }
          }
        }

        if (displayedError != null) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.error.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, colors.error.copy(alpha = 0.35f))
          ) {
            Text(
              text = displayedError,
              style = typography.bodySmall,
              color = colors.error,
              textAlign = TextAlign.Center,
              modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .testTag("pin_error_text")
            )
          }
        } else {
          Spacer(modifier = Modifier.height(6.dp))
        }

        val keys = listOf(
          listOf("1", "2", "3"),
          listOf("4", "5", "6"),
          listOf("7", "8", "9"),
          listOf("BIO", "0", "DEL")
        )

        Column(
          verticalArrangement = Arrangement.spacedBy(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.alpha(if (inputLocked) 0.52f else 1f)
        ) {
          keys.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
              row.forEach { key ->
                when (key) {
                  "BIO" -> {
                    Surface(
                      modifier = Modifier
                        .size(width = 88.dp, height = 56.dp)
                        .shadow(2.dp, BloomTheme.shapes.pill, ambientColor = colors.shadowAmbient, spotColor = colors.shadowAmbient)
                        .clip(BloomTheme.shapes.pill)
                        .clickable {
                          activeDialogAuthPlan = resolveDeviceAuthPlan()
                          showForgotPinDialog = true
                        }
                        .testTag("pin_biometric_btn"),
                      shape = BloomTheme.shapes.pill,
                      color = colors.surfaceCardTint,
                      border = BorderStroke(1.dp, colors.borderSubtle)
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(
                          imageVector = Icons.Filled.Fingerprint,
                          contentDescription = "Verify with device biometrics or screen lock",
                          tint = colors.primaryAction,
                          modifier = Modifier.size(26.dp)
                        )
                      }
                    }
                  }
                  "DEL" -> {
                    Surface(
                      modifier = Modifier
                        .size(width = 88.dp, height = 56.dp)
                        .shadow(2.dp, BloomTheme.shapes.pill, ambientColor = colors.shadowAmbient, spotColor = colors.shadowAmbient)
                        .clip(BloomTheme.shapes.pill)
                        .clickable(enabled = !inputLocked) {
                          if (pin.isNotEmpty()) {
                            pin = pin.dropLast(1)
                            onClearError()
                          }
                        }
                        .testTag("pin_backspace"),
                      shape = BloomTheme.shapes.pill,
                      color = colors.surfaceCardTint,
                      border = BorderStroke(1.dp, colors.borderSubtle)
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(
                          imageVector = Icons.AutoMirrored.Filled.Backspace,
                          contentDescription = "Delete digit",
                          tint = colors.secondaryBrand,
                          modifier = Modifier.size(22.dp)
                        )
                      }
                    }
                  }
                  else -> {
                    Surface(
                      modifier = Modifier
                        .size(width = 88.dp, height = 56.dp)
                        .shadow(3.dp, BloomTheme.shapes.pill, ambientColor = colors.shadowAmbient, spotColor = colors.shadowAmbient)
                        .clip(BloomTheme.shapes.pill)
                        .clickable(enabled = !inputLocked) {
                          if (pin.length < 4) {
                            onClearError()
                            val next = pin + key
                            pin = next
                            if (next.length == 4) {
                              onPinSubmitted(next)
                              pin = ""
                            }
                          }
                        }
                        .testTag("pin_key_$key"),
                      shape = BloomTheme.shapes.pill,
                      color = colors.surfaceCard,
                      border = BorderStroke(1.dp, colors.borderSubtle)
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Text(
                          text = key,
                          style = typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                          color = colors.textHeadline
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        TextButton(
          onClick = {
            activeDialogAuthPlan = resolveDeviceAuthPlan()
            showForgotPinDialog = true
          },
          modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .testTag("forgot_pin_btn")
        ) {
          Text(
            text = "Forgot PIN?",
            style = typography.labelLarge.copy(textDecoration = TextDecoration.Underline),
            color = colors.secondaryBrand
          )
        }
      }
    }
  }

  if (showForgotPinDialog) {
    if (activeDialogAuthPlan.isAvailable) {
      val usesBiometrics = activeDialogAuthPlan is DeviceAuthPlan.UseBiometricPrompt &&
        (activeDialogAuthPlan as DeviceAuthPlan.UseBiometricPrompt).supportsBiometric
      AlertDialog(
        onDismissRequest = { showForgotPinDialog = false },
        containerColor = colors.surfaceCard,
        title = {
          Text(
            text = "Reset BloomCycle PIN",
            style = typography.headlineSmall,
            color = colors.textHeadline,
            modifier = Modifier.testTag("forgot_pin_dialog_title")
          )
        },
        text = {
          Text(
            text = if (usesBiometrics) {
              "BloomCycle will use your phone's biometrics or screen lock (PIN, pattern, or password) to verify you are the device owner. Once verified, you can set a new 4-digit PIN while keeping all your local data intact."
            } else {
              "BloomCycle will use your phone's screen lock (PIN, pattern, or password) to verify you are the device owner. Once verified, you can set a new 4-digit PIN while keeping all your local data intact."
            },
            style = typography.bodyMedium,
            color = colors.textBody,
            modifier = Modifier.testTag("forgot_pin_dialog_message")
          )
        },
        confirmButton = {
          Button(
            onClick = {
              showForgotPinDialog = false
              onStartPinRecovery()
            },
            colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent, contentColor = Color.White),
            modifier = Modifier.testTag("forgot_pin_continue_btn")
          ) {
            Text("Continue")
          }
        },
        dismissButton = {
          OutlinedButton(
            onClick = { showForgotPinDialog = false },
            border = BorderStroke(1.dp, colors.borderHover),
            modifier = Modifier.testTag("forgot_pin_cancel_btn")
          ) {
            Text("Cancel", color = colors.secondaryBrand)
          }
        }
      )
    } else {
      val unavailableMessage = when ((activeDialogAuthPlan as? DeviceAuthPlan.Unavailable)?.reason) {
        DeviceAuthUnavailableReason.NO_SECURE_SCREEN_LOCK ->
          "Offline PIN reset uses your phone's screen lock (PIN, pattern, password, or biometrics) to verify device ownership. " +
            "Set up a secure screen lock in Android Settings first, then return here to reset your BloomCycle PIN without losing your local data."
        else ->
          "Android device verification is currently unavailable on this device. Ensure a secure phone screen lock is active in Android Settings, then try again."
      }
      AlertDialog(
        onDismissRequest = { showForgotPinDialog = false },
        containerColor = colors.surfaceCard,
        title = {
          Text(
            text = "Device Lock Required",
            style = typography.headlineSmall,
            color = colors.textHeadline,
            modifier = Modifier.testTag("forgot_pin_dialog_title")
          )
        },
        text = {
          Text(
            text = unavailableMessage,
            style = typography.bodyMedium,
            color = colors.textBody,
            modifier = Modifier.testTag("forgot_pin_dialog_message")
          )
        },
        confirmButton = {
          Button(
            onClick = { showForgotPinDialog = false },
            colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent, contentColor = Color.White),
            modifier = Modifier.testTag("forgot_pin_ok_btn")
          ) {
            Text("OK")
          }
        }
      )
    }
  }

  if (isRecoverySetupOpen) {
    PinSetupDialog(
      title = "Set New 4-Digit PIN",
      onDismiss = onCancelPinRecovery,
      onPinConfirmed = onPinRecoveryConfirmed
    )
  }
}

@Composable
fun PinSetupDialog(
  title: String = "Set Local Privacy PIN",
  onDismiss: () -> Unit,
  onPinConfirmed: (String) -> Unit
) {
  var firstPin by remember { mutableStateOf("") }
  var confirmPin by remember { mutableStateOf("") }
  var step by remember { mutableStateOf(1) }
  var error by remember { mutableStateOf<String?>(null) }

  val activePin = if (step == 1) firstPin else confirmPin
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = colors.surfaceCard,
    title = {
      Text(
        text = if (step == 1) title else "Confirm your 4-digit PIN",
        style = typography.headlineSmall,
        color = colors.textHeadline,
        modifier = Modifier.testTag("pin_setup_title")
      )
    },
    text = {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = if (step == 1) {
            "Choose a 4-digit PIN stored securely as a salted PBKDF2 hash on your device."
          } else {
            "Re-enter the same 4 digits to confirm, or press backspace when empty to go back."
          },
          style = typography.bodyMedium,
          color = colors.textMuted,
          textAlign = TextAlign.Center,
          modifier = Modifier.testTag("pin_setup_subtitle")
        )

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = colors.surfaceCardTint,
          border = BorderStroke(1.dp, colors.borderSubtle)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            for (i in 0 until 4) {
              val filled = i < activePin.length
              Surface(
                modifier = Modifier
                  .size(16.dp)
                  .testTag("pin_setup_dot_$i")
                  .semantics {
                    contentDescription = if (filled) "Digit ${i + 1} entered" else "Digit ${i + 1} empty"
                  },
                shape = CircleShape,
                color = if (filled) colors.primaryAccent else colors.surfaceCard,
                border = BorderStroke(1.dp, if (filled) colors.primaryAccent else colors.borderHover)
              ) {}
            }
          }
        }

        if (error != null) {
          Text(
            text = error!!,
            style = typography.bodySmall,
            color = colors.error,
            modifier = Modifier.testTag("pin_setup_error")
          )
        }

        val keys = listOf(
          listOf("1", "2", "3"),
          listOf("4", "5", "6"),
          listOf("7", "8", "9"),
          listOf("", "0", "DEL")
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          keys.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              row.forEach { key ->
                when (key) {
                  "" -> Spacer(modifier = Modifier.size(width = 62.dp, height = 48.dp))
                  "DEL" -> {
                    Surface(
                      modifier = Modifier
                        .size(width = 62.dp, height = 48.dp)
                        .clip(BloomTheme.shapes.pill)
                        .clickable {
                          error = null
                          if (step == 1) {
                            if (firstPin.isNotEmpty()) {
                              firstPin = firstPin.dropLast(1)
                            }
                          } else {
                            if (confirmPin.isNotEmpty()) {
                              confirmPin = confirmPin.dropLast(1)
                            } else {
                              // Sec-5: Backspace on empty confirmation clears inputs and returns to Step 1
                              confirmPin = ""
                              firstPin = ""
                              step = 1
                            }
                          }
                        }
                        .testTag("pin_setup_backspace"),
                      shape = BloomTheme.shapes.pill,
                      color = colors.surfaceCardTint,
                      border = BorderStroke(1.dp, colors.borderSubtle)
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(
                          Icons.AutoMirrored.Filled.Backspace,
                          contentDescription = if (step == 2 && confirmPin.isEmpty()) "Back to Step 1" else "Delete",
                          tint = colors.secondaryBrand,
                          modifier = Modifier.size(18.dp)
                        )
                      }
                    }
                  }
                  else -> {
                    Surface(
                      modifier = Modifier
                        .size(width = 62.dp, height = 48.dp)
                        .clip(BloomTheme.shapes.pill)
                        .clickable {
                          error = null
                          if (step == 1 && firstPin.length < 4) {
                            firstPin += key
                            if (firstPin.length == 4) step = 2
                          } else if (step == 2 && confirmPin.length < 4) {
                            confirmPin += key
                          }
                        }
                        .testTag("pin_setup_key_$key"),
                      shape = BloomTheme.shapes.pill,
                      color = colors.surfaceCard,
                      border = BorderStroke(1.dp, colors.borderSubtle)
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Text(key, style = typography.titleMedium, color = colors.textHeadline)
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (PinSecurity.isValidPinFormat(firstPin) && confirmPin == firstPin) {
            onPinConfirmed(firstPin)
          } else {
            error = "PINs did not match. Please try again."
            firstPin = ""
            confirmPin = ""
            step = 1
          }
        },
        enabled = confirmPin.length == 4,
        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent, contentColor = Color.White),
        modifier = Modifier.testTag("pin_setup_confirm")
      ) {
        Text("Save PIN")
      }
    },
    dismissButton = {
      OutlinedButton(
        onClick = onDismiss,
        border = BorderStroke(1.dp, colors.borderHover),
        modifier = Modifier.testTag("pin_setup_cancel")
      ) {
        Text("Cancel", color = colors.secondaryBrand)
      }
    }
  )
}
