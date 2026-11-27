package com.example

import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.ui.components.PinLockOverlay
import com.example.ui.components.PinSetupDialog
import com.example.ui.theme.BloomCycleTheme
import com.example.util.DeviceAuthPlan
import com.example.util.DeviceAuthUnavailableReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class PinSetupAndRecoveryUiTest {

  @get:Rule
  val composeRule = createComposeRule()

  // ---------------------------------------------------------------------------
  // Sec-5: PinSetupDialog Step 2 Back navigation on empty confirmation DEL
  // ---------------------------------------------------------------------------

  @Test(timeout = 30_000)
  fun `sec5 pinSetupDialog pressing DEL with empty Step 2 confirmation returns to Step 1 and clears inputs without saving`() {
    val confirmedPins = mutableListOf<String>()

    composeRule.setContent {
      BloomCycleTheme {
        PinSetupDialog(
          title = "Set Local Privacy PIN",
          onDismiss = {},
          onPinConfirmed = { confirmedPins.add(it) }
        )
      }
    }
    composeRule.waitForIdle()

    // Step 1: Enter four digits -> advances automatically to Step 2
    composeRule.onNodeWithTag("pin_setup_title").assertTextEquals("Set Local Privacy PIN")
    for (digit in listOf("1", "2", "3", "4")) {
      composeRule.onNodeWithTag("pin_setup_key_$digit").performClick()
    }
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("pin_setup_title").assertTextEquals("Confirm your 4-digit PIN")
    composeRule.onNodeWithTag("pin_setup_confirm").assertIsNotEnabled()
    for (i in 0 until 4) {
      composeRule.onNodeWithTag("pin_setup_dot_$i").assertContentDescriptionEquals("Digit ${i + 1} empty")
    }
    assertTrue("No PIN may be saved before confirmation", confirmedPins.isEmpty())

    // Press DEL with empty confirmation field -> returns cleanly to Step 1 with inputs cleared
    composeRule.onNodeWithTag("pin_setup_backspace").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("pin_setup_title").assertTextEquals("Set Local Privacy PIN")
    composeRule.onNodeWithTag("pin_setup_confirm").assertIsNotEnabled()
    for (i in 0 until 4) {
      composeRule.onNodeWithTag("pin_setup_dot_$i").assertContentDescriptionEquals("Digit ${i + 1} empty")
    }
    assertTrue("Returning to Step 1 must not save PIN prematurely", confirmedPins.isEmpty())

    // User can now enter a corrected 4-digit PIN, confirm it, and save cleanly
    for (digit in listOf("5", "6", "7", "8")) {
      composeRule.onNodeWithTag("pin_setup_key_$digit").performClick()
    }
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("pin_setup_title").assertTextEquals("Confirm your 4-digit PIN")

    // Deleting a non-empty confirmation digit stays on Step 2; deleting again once empty returns to Step 1
    composeRule.onNodeWithTag("pin_setup_key_5").performClick()
    composeRule.onNodeWithTag("pin_setup_key_9").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("pin_setup_backspace").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("pin_setup_title").assertTextEquals("Confirm your 4-digit PIN")
    composeRule.onNodeWithTag("pin_setup_dot_0").assertContentDescriptionEquals("Digit 1 entered")
    composeRule.onNodeWithTag("pin_setup_dot_1").assertContentDescriptionEquals("Digit 2 empty")

    for (digit in listOf("6", "7", "8")) {
      composeRule.onNodeWithTag("pin_setup_key_$digit").performClick()
    }
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("pin_setup_confirm").assertIsEnabled().performClick()
    composeRule.waitForIdle()

    assertEquals(listOf("5678"), confirmedPins)
  }

  @Test(timeout = 30_000)
  fun `sec5 pinSetupDialog preserves mismatch validation after Step 2 wrong confirmation`() {
    val confirmedPins = mutableListOf<String>()

    composeRule.setContent {
      BloomCycleTheme {
        PinSetupDialog(
          title = "Set Local Privacy PIN",
          onDismiss = {},
          onPinConfirmed = { confirmedPins.add(it) }
        )
      }
    }
    composeRule.waitForIdle()

    for (digit in listOf("1", "2", "3", "4")) {
      composeRule.onNodeWithTag("pin_setup_key_$digit").performClick()
    }
    for (digit in listOf("9", "9", "9", "9")) {
      composeRule.onNodeWithTag("pin_setup_key_$digit").performClick()
    }
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("pin_setup_confirm").assertIsEnabled().performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("pin_setup_title").assertTextEquals("Set Local Privacy PIN")
    composeRule.onNodeWithTag("pin_setup_error").assertTextContains("PINs did not match", substring = true)
    assertTrue(confirmedPins.isEmpty())
  }

  // ---------------------------------------------------------------------------
  // Forgot PIN UI flow: available vs unavailable device authentication
  // ---------------------------------------------------------------------------

  @Test(timeout = 30_000)
  fun `forgotPin flow shows device-owner verification dialog, triggers recovery, and completes new PIN setup even during lockout`() {
    var recoveryStartedCount = 0
    var recoveryOpen by mutableStateOf(false)
    val newPins = mutableListOf<String>()

    composeRule.setContent {
      BloomCycleTheme {
        PinLockOverlay(
          userName = "Elena",
          errorMessage = "Too many incorrect attempts. Try again in 15s.",
          lockoutRemainingSeconds = 15,
          deviceAuthPlan = DeviceAuthPlan.UseBiometricPrompt(
            allowedAuthenticators = BIOMETRIC_STRONG or DEVICE_CREDENTIAL,
            supportsBiometric = true,
            supportsDeviceCredential = true
          ),
          isRecoverySetupOpen = recoveryOpen,
          onPinSubmitted = {},
          onClearError = {},
          onStartPinRecovery = { recoveryStartedCount++ },
          onPinRecoveryConfirmed = { newPins.add(it) },
          onCancelPinRecovery = { recoveryOpen = false }
        )
      }
    }
    composeRule.waitForIdle()

    // Forgot PIN remains actionable even while PIN keypad is in lockout
    composeRule.onNodeWithTag("forgot_pin_btn").assertIsEnabled().performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("forgot_pin_dialog_title").assertTextEquals("Reset BloomCycle PIN")
    composeRule.onNodeWithTag("forgot_pin_dialog_message")
      .assertTextContains("verify you are the device owner", substring = true)
    composeRule.onNodeWithTag("forgot_pin_continue_btn").assertIsDisplayed().performClick()
    composeRule.waitForIdle()

    assertEquals(1, recoveryStartedCount)

    // Simulate successful Android system authentication opening the new PIN setup dialog
    Snapshot.withMutableSnapshot { recoveryOpen = true }
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("pin_setup_title").assertTextEquals("Set New 4-Digit PIN")
    for (digit in listOf("4", "3", "2", "1")) {
      composeRule.onNodeWithTag("pin_setup_key_$digit").performClick()
    }
    for (digit in listOf("4", "3", "2", "1")) {
      composeRule.onNodeWithTag("pin_setup_key_$digit").performClick()
    }
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("pin_setup_confirm").assertIsEnabled().performClick()
    composeRule.waitForIdle()

    assertEquals(listOf("4321"), newPins)
  }

  @Test(timeout = 30_000)
  fun `forgotPin flow hides Continue action when device has no secure screen lock`() {
    var recoveryStartedCount = 0

    composeRule.setContent {
      BloomCycleTheme {
        PinLockOverlay(
          userName = "Elena",
          errorMessage = null,
          deviceAuthPlan = DeviceAuthPlan.Unavailable(DeviceAuthUnavailableReason.NO_SECURE_SCREEN_LOCK),
          onPinSubmitted = {},
          onClearError = {},
          onStartPinRecovery = { recoveryStartedCount++ }
        )
      }
    }
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("forgot_pin_btn").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("forgot_pin_dialog_title").assertTextEquals("Device Lock Required")
    composeRule.onNodeWithTag("forgot_pin_continue_btn").assertDoesNotExist()
    composeRule.onNodeWithTag("forgot_pin_ok_btn").assertIsDisplayed().performClick()
    composeRule.waitForIdle()

    assertEquals(0, recoveryStartedCount)
  }
}
