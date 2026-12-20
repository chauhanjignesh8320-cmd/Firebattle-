package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

private const val TAG_PHONE_AUTH = "PhoneAuth"

fun formatIndianE164(input: String): String? {
    val digits = input.filter { it.isDigit() }.let {
        when {
            it.length == 12 && it.startsWith("91") -> it.drop(2)
            it.length == 11 && it.startsWith("0") -> it.drop(1)
            else -> it
        }
    }
    return if (digits.length == 10) "+91$digits" else null
}

fun formatDisplayPhone(e164OrDigits: String): String {
    val digits = e164OrDigits.filter { it.isDigit() }.takeLast(10)
    return if (digits.length == 10) "+91 ${digits.take(5)} ${digits.takeLast(5)}" else e164OrDigits
}

fun sendPhoneOtp(
    context: Context,
    phoneInput: String,
    resendToken: PhoneAuthProvider.ForceResendingToken?,
    scope: CoroutineScope,
    onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken) -> Unit,
    onAutoVerified: () -> Unit,
    onError: (String) -> Unit
) {
    val activity = context.findActivity() ?: run {
        onError("Unable to start phone verification without an Activity context.")
        return
    }
    val e164 = formatIndianE164(phoneInput) ?: run {
        onError("Please enter a valid 10-digit mobile number.")
        return
    }

    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            scope.launch {
                try {
                    Firebase.auth.signInWithCredential(credential).await()
                    onAutoVerified()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG_PHONE_AUTH, "Auto sign-in with phone credential failed", e)
                    onError(mapPhoneAuthError(e))
                }
            }
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Log.w(TAG_PHONE_AUTH, "Phone OTP verification failed", e)
            onError(mapPhoneAuthError(e))
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            onCodeSent(verificationId, token)
        }
    }

    try {
        val builder = PhoneAuthOptions.newBuilder(Firebase.auth)
            .setPhoneNumber(e164)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)

        if (resendToken != null) {
            builder.setForceResendingToken(resendToken)
        }

        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    } catch (e: Exception) {
        Log.e(TAG_PHONE_AUTH, "Failed to invoke verifyPhoneNumber", e)
        onError(mapPhoneAuthError(e))
    }
}

fun verifyPhoneOtp(
    verificationId: String,
    otpInput: String,
    scope: CoroutineScope,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val cleanOtp = otpInput.filter { it.isDigit() }
    if (cleanOtp.length != 6) {
        onError("Please enter the 6-digit OTP.")
        return
    }

    scope.launch {
        try {
            val credential = PhoneAuthProvider.getCredential(verificationId, cleanOtp)
            Firebase.auth.signInWithCredential(credential).await()
            onSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Log.w(TAG_PHONE_AUTH, "Invalid OTP entered", e)
            onError("Wrong OTP. Please check the SMS code and try again.")
        } catch (e: Exception) {
            Log.e(TAG_PHONE_AUTH, "Phone OTP sign-in failed", e)
            onError(mapPhoneAuthError(e))
        }
    }
}

private fun mapPhoneAuthError(e: Exception): String {
    if (e is FirebaseTooManyRequestsException) {
        return "Too many OTP requests for this number. Please try again later."
    }
    if (e is FirebaseAuthInvalidCredentialsException) {
        return "Invalid phone number or verification code."
    }
    val code = (e as? FirebaseAuthException)?.errorCode.orEmpty()
    val rawMsg = e.localizedMessage.orEmpty()
    val isConfigError = code in setOf(
        "ERROR_OPERATION_NOT_ALLOWED",
        "ERROR_APP_NOT_AUTHORIZED",
        "ERROR_MISSING_CLIENT_IDENTIFIER",
        "ERROR_CAPTCHA_CHECK_FAILED"
    ) || rawMsg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ||
        rawMsg.contains("BILLING_NOT_ENABLED", ignoreCase = true) ||
        rawMsg.contains("not authorized", ignoreCase = true) ||
        rawMsg.contains("provider is disabled", ignoreCase = true)

    return if (isConfigError) {
        "Phone OTP sign-in is not enabled in Firebase Console yet (Authentication → Sign-in method → Phone). Enable it with your SHA-1/SHA-256, or tap Continue with Google below."
    } else {
        rawMsg.ifBlank { "Unable to send OTP right now. Please try again or use Continue with Google." }
    }
}
