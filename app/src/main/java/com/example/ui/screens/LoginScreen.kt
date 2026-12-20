package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.attemptAutoSignIn
import com.example.data.formatDisplayPhone
import com.example.data.onGoogleSignInClicked
import com.example.data.sendPhoneOtp
import com.example.data.verifyPhoneOtp
import com.example.ui.theme.BeeTeal
import com.example.ui.theme.BeeTealSoft
import com.example.ui.theme.BeeYellow
import com.example.ui.theme.BeeYellowBorder
import com.example.ui.theme.BeeYellowDeep
import com.example.ui.theme.BeeYellowSoft
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.SimpleCanvas
import com.example.ui.theme.SurfaceWhite
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.delay

@Composable
fun LoginScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val keyboard = LocalSoftwareKeyboardController.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isCheckingSession by remember { mutableStateOf(true) }
    var isGoogleSigningIn by remember { mutableStateOf(false) }

    var phoneInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var resendCountdown by remember { mutableIntStateOf(0) }
    var isSendingOtp by remember { mutableStateOf(false) }
    var isVerifyingOtp by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isBusy = isCheckingSession || isGoogleSigningIn || isSendingOtp || isVerifyingOtp
    val isOtpStep = verificationId != null

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingSession = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isCheckingSession = false
            },
            scope = scope
        )
    }

    LaunchedEffect(verificationId, resendCountdown) {
        if (verificationId != null && resendCountdown > 0) {
            delay(1000L)
            resendCountdown -= 1
        }
    }

    fun triggerSendOtp(token: PhoneAuthProvider.ForceResendingToken? = null) {
        keyboard?.hide()
        errorMessage = null
        isSendingOtp = true
        sendPhoneOtp(
            context = context,
            phoneInput = phoneInput,
            resendToken = token,
            scope = scope,
            onCodeSent = { vId, newToken ->
                isSendingOtp = false
                verificationId = vId
                resendToken = newToken
                resendCountdown = 60
                otpInput = ""
                errorMessage = null
            },
            onAutoVerified = {
                isSendingOtp = false
                isVerifyingOtp = false
                onAuthSuccess()
            },
            onError = { msg ->
                isSendingOtp = false
                errorMessage = msg
            }
        )
    }

    fun triggerVerifyOtp() {
        val currentId = verificationId ?: return
        keyboard?.hide()
        errorMessage = null
        isVerifyingOtp = true
        verifyPhoneOtp(
            verificationId = currentId,
            otpInput = otpInput,
            scope = scope,
            onSuccess = {
                isVerifyingOtp = false
                onAuthSuccess()
            },
            onError = { msg ->
                isVerifyingOtp = false
                errorMessage = msg
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SimpleCanvas)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Brand Emblem
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(2.dp, BeeYellowBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(84.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.teen_patti_icon_fg_1797761513784),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(5.dp)
                            .clip(RoundedCornerShape(19.dp))
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Royal Teen Patti",
                    style = MaterialTheme.typography.headlineLarge,
                    color = com.example.ui.theme.RoyalGoldBright,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Free virtual-chips card game • Classic, Joker, AK47 & Muflis",
                    style = MaterialTheme.typography.bodyMedium,
                    color = com.example.ui.theme.TextOnFeltMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Main White Login Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, OutlineMist),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Step indicator pill
                        Surface(
                            color = if (isOtpStep) BeeTealSoft else BeeYellowSoft,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(
                                1.dp,
                                if (isOtpStep) BeeTeal.copy(alpha = 0.35f) else BeeYellowBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isOtpStep) Icons.Default.Sms else Icons.Default.PhoneAndroid,
                                    contentDescription = null,
                                    tint = if (isOtpStep) BeeTeal else BeeYellowDeep,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isOtpStep) "Step 2 of 2 • Verify OTP" else "Step 1 of 2 • Mobile Login",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isOtpStep) BeeTeal else InkPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (isOtpStep) "Enter OTP" else "Login with Mobile Number",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isOtpStep) {
                                "Enter 6-digit OTP sent to ${formatDisplayPhone(phoneInput)}"
                            } else {
                                "Enter your mobile number to get OTP"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            textAlign = TextAlign.Center
                        )

                        if (isOtpStep) {
                            TextButton(
                                onClick = {
                                    verificationId = null
                                    otpInput = ""
                                    errorMessage = null
                                    resendCountdown = 0
                                },
                                enabled = !isBusy,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("change_number_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = BeeTeal,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Change number",
                                    color = BeeTeal,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        if (!isOtpStep) {
                            // Step 1: Mobile number input (+91)
                            OutlinedTextField(
                                value = phoneInput,
                                onValueChange = { raw ->
                                    val digits = raw.filter { it.isDigit() }.take(10)
                                    phoneInput = digits
                                    if (errorMessage != null) errorMessage = null
                                },
                                label = { Text("Mobile number") },
                                placeholder = { Text("10-digit number") },
                                prefix = {
                                    Text(
                                        text = "+91  ",
                                        color = InkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                singleLine = true,
                                enabled = !isBusy,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (phoneInput.length == 10 && !isBusy) {
                                            triggerSendOtp()
                                        }
                                    }
                                ),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BeeYellowBorder,
                                    unfocusedBorderColor = OutlineMist,
                                    focusedLabelColor = BeeYellowDeep,
                                    cursorColor = InkPrimary,
                                    focusedContainerColor = SurfaceWhite,
                                    unfocusedContainerColor = SimpleCanvas
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("phone_number_input")
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            if (errorMessage != null) {
                                LoginErrorBanner(message = errorMessage ?: "")
                                Spacer(modifier = Modifier.height(14.dp))
                            }

                            Button(
                                onClick = { triggerSendOtp() },
                                enabled = phoneInput.length == 10 && !isBusy,
                                shape = RoundedCornerShape(28.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BeeYellow,
                                    contentColor = InkPrimary,
                                    disabledContainerColor = BeeYellowSoft,
                                    disabledContentColor = InkMuted
                                ),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 0.dp,
                                    pressedElevation = 1.dp
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("send_otp_button")
                            ) {
                                if (isSendingOtp) {
                                    CircularProgressIndicator(
                                        color = InkPrimary,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Sending OTP...",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Text(
                                        text = "Get OTP",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        } else {
                            // Step 2: 6-digit OTP input
                            OutlinedTextField(
                                value = otpInput,
                                onValueChange = { raw ->
                                    otpInput = raw.filter { it.isDigit() }.take(6)
                                    if (errorMessage != null) errorMessage = null
                                },
                                label = { Text("6-digit OTP") },
                                placeholder = {
                                    Text(
                                        text = "• • • • • •",
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                textStyle = MaterialTheme.typography.headlineSmall.copy(
                                    textAlign = TextAlign.Center,
                                    letterSpacing = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                ),
                                singleLine = true,
                                enabled = !isBusy,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.NumberPassword,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (otpInput.length == 6 && !isBusy) {
                                            triggerVerifyOtp()
                                        }
                                    }
                                ),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BeeYellowBorder,
                                    unfocusedBorderColor = OutlineMist,
                                    focusedLabelColor = BeeYellowDeep,
                                    cursorColor = InkPrimary,
                                    focusedContainerColor = SurfaceWhite,
                                    unfocusedContainerColor = SimpleCanvas
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("otp_code_input")
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Live 60s countdown + Resend OTP
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (resendCountdown > 0) {
                                    Text(
                                        text = "Resend OTP in ${resendCountdown}s",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    )
                                } else {
                                    TextButton(
                                        onClick = { triggerSendOtp(resendToken) },
                                        enabled = !isBusy,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("resend_otp_button")
                                    ) {
                                        Text(
                                            text = "Resend OTP",
                                            color = BeeTeal,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            if (errorMessage != null) {
                                LoginErrorBanner(message = errorMessage ?: "")
                                Spacer(modifier = Modifier.height(14.dp))
                            }

                            Button(
                                onClick = { triggerVerifyOtp() },
                                enabled = otpInput.length == 6 && !isBusy,
                                shape = RoundedCornerShape(28.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BeeYellow,
                                    contentColor = InkPrimary,
                                    disabledContainerColor = BeeYellowSoft,
                                    disabledContentColor = InkMuted
                                ),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 0.dp,
                                    pressedElevation = 1.dp
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("verify_otp_button")
                            ) {
                                if (isVerifyingOtp) {
                                    CircularProgressIndicator(
                                        color = InkPrimary,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Verifying...",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Text(
                                        text = "Verify & Login",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // OR divider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = OutlineMist
                            )
                            Text(
                                text = "OR",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = OutlineMist
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Google Sign-In fallback & Admin login
                        OutlinedButton(
                            onClick = {
                                errorMessage = null
                                isGoogleSigningIn = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isGoogleSigningIn = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isGoogleSigningIn = false
                                        errorMessage = msg
                                    },
                                    onAuthCancelled = {
                                        isGoogleSigningIn = false
                                    },
                                    scope = scope
                                )
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(28.dp),
                            border = BorderStroke(1.5.dp, OutlineMist),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SurfaceWhite,
                                contentColor = InkPrimary,
                                disabledContainerColor = SimpleCanvas,
                                disabledContentColor = InkMuted
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("google_sign_in_button")
                        ) {
                            if (isGoogleSigningIn || isCheckingSession) {
                                CircularProgressIndicator(
                                    color = BeeYellowDeep,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isCheckingSession) "Checking session..." else "Signing in...",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(BeeYellowSoft, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = BeeYellowDeep,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Continue with Google",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Subtle bottom notice
            Surface(
                color = BeeYellowSoft,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BeeYellowBorder.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = BeeYellowDeep,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.virtual_chips_notice),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginErrorBanner(message: String) {
    Surface(
        color = DangerRedSoft,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("login_error_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = DangerRed,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = DangerRed,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
