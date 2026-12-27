package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.firebase.onGoogleSignInClicked
import com.example.ui.theme.CoralError
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightBgBottom
import com.example.ui.theme.TextSecondary
import com.google.firebase.auth.FirebaseAuth

private val FrameEmeraldBodyTop = Color(0xFF009B1F)
private val FrameEmeraldBodyBottom = Color(0xFF007D15)
private val FramePillFill = Color(0xFF063E2F)
private val FramePillBorder = Color(0xFF2FE869)

/**
 * Exact Sign Up Dialog rendered directly on top of the user's supplied 7-567 frame artwork
 * (`bg_signup_frame.webp`, 1024×1536).
 * - Keeps exactly 4 input boxes: Name, Mobile Number, Gmail, Password (Confirm Password removed).
 * - Slot 5 cleanly masks the unused eye slot with a Login switch pill.
 * - No separate "Continue with Google" button; tapping ">> Sign Up <<" completes Firebase auth directly.
 */
@Composable
fun SignUpFrameDialog(
    onSignUp: (name: String, mobile: String, email: String, password: String) -> String?,
    onGoogleSignInSuccess: () -> Unit,
    onSwitchToLogin: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isPreview = LocalInspectionMode.current
    val credentialManager = remember(context, isPreview) {
        if (isPreview) null else CredentialManager.create(context)
    }

    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val previewPainter = if (isPreview) painterResource(R.drawable.bg_signup_frame) else null

    Dialog(
        onDismissRequest = { /* Mandatory auth dialog until signed up or logged in */ },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MidnightBgBottom.copy(alpha = 0.84f))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1024f / 1536f),
            ) {
                val frameW = maxWidth
                val frameH = maxHeight

                // User's supplied 7-567 Rewards background frame artwork
                AsyncImage(
                    model = R.drawable.bg_signup_frame,
                    contentDescription = "Sign Up Rewards Frame",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize(),
                )

                // Slot 1: Name
                FramePillInput(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    placeholder = "Name",
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                    testTag = "signup_name_input",
                    modifier = Modifier
                        .offset(x = frameW * 0.258f, y = frameH * 0.388f)
                        .width(frameW * 0.600f)
                        .height(frameH * 0.060f),
                )

                // Slot 2: Mobile Number
                FramePillInput(
                    value = mobile,
                    onValueChange = { raw ->
                        mobile = raw.filter { it.isDigit() }.take(10)
                        errorMessage = null
                    },
                    placeholder = "Mobile Number",
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next,
                    testTag = "signup_mobile_input",
                    modifier = Modifier
                        .offset(x = frameW * 0.258f, y = frameH * 0.474f)
                        .width(frameW * 0.600f)
                        .height(frameH * 0.059f),
                )

                // Slot 3: Gmail
                FramePillInput(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = null
                    },
                    placeholder = "Gmail",
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                    testTag = "signup_email_input",
                    modifier = Modifier
                        .offset(x = frameW * 0.258f, y = frameH * 0.556f)
                        .width(frameW * 0.600f)
                        .height(frameH * 0.059f),
                )

                // Slot 4: Password
                FramePillInput(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    placeholder = "Password",
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    isPassword = !passwordVisible,
                    testTag = "signup_password_input",
                    modifier = Modifier
                        .offset(x = frameW * 0.258f, y = frameH * 0.638f)
                        .width(frameW * 0.500f)
                        .height(frameH * 0.059f),
                )

                // Eye toggle inside Slot 4
                IconButton(
                    onClick = { passwordVisible = !passwordVisible },
                    modifier = Modifier
                        .offset(x = frameW * 0.768f, y = frameH * 0.625f)
                        .size(48.dp)
                        .testTag("signup_password_toggle"),
                ) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }

                // Cover Slot 5 completely (Confirm Password removed) with a clean Login switch button
                Box(
                    modifier = Modifier
                        .offset(x = frameW * 0.112f, y = frameH * 0.708f)
                        .width(frameW * 0.776f)
                        .height(frameH * 0.080f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(FrameEmeraldBodyBottom),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = FramePillFill.copy(alpha = 0.88f),
                        border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("switch_to_login_button")
                            .clickable(onClick = onSwitchToLogin),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Already have an account?",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                            )
                            Text(
                                text = "Login",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    textDecoration = TextDecoration.Underline,
                                ),
                                color = GoldBright,
                            )
                        }
                    }
                }

                // Glossy green ">> Sign Up <<" button hotspot
                Box(
                    modifier = Modifier
                        .offset(x = frameW * 0.13f, y = frameH * 0.805f)
                        .width(frameW * 0.74f)
                        .height(frameH * 0.105f)
                        .clip(RoundedCornerShape(999.dp))
                        .testTag("signup_submit_button")
                        .clickable(enabled = !isSubmitting) {
                            val validationError = onSignUp(name, mobile, email, password)
                            if (validationError != null) {
                                errorMessage = validationError
                                return@clickable
                            }
                            if (FirebaseAuth.getInstance().currentUser != null) {
                                onGoogleSignInSuccess()
                                return@clickable
                            }
                            val cm = credentialManager ?: return@clickable
                            errorMessage = null
                            isSubmitting = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = cm,
                                onAuthSuccess = {
                                    isSubmitting = false
                                    onGoogleSignInSuccess()
                                },
                                onAuthError = { msg ->
                                    isSubmitting = false
                                    errorMessage = msg
                                },
                                onAuthCancelled = {
                                    isSubmitting = false
                                },
                                scope = scope,
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSubmitting) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MidnightBgBottom.copy(alpha = 0.78f),
                            border = BorderStroke(1.2.dp, GoldBright),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.5.dp,
                                    color = GoldBright,
                                )
                                Text(
                                    text = "Signing Up...",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    color = GoldBright,
                                )
                            }
                        }
                    }
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CoralError.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, CoralError),
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }
            }
        }
    }
}

/**
 * Login Dialog rendered directly inside the SAME user-supplied 7-567 frame artwork (`bg_signup_frame.webp`).
 * Covers the 5 Sign Up rows with matching emerald body containing Mobile/Gmail + Password inputs,
 * switches the bottom glossy green button label to ">> Login <<", and removes the separate Google button.
 */
@Composable
fun LoginDialog(
    onLogin: (identifier: String, password: String) -> String?,
    onGoogleSignInSuccess: () -> Unit,
    onSwitchToSignUp: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isPreview = LocalInspectionMode.current
    val credentialManager = remember(context, isPreview) {
        if (isPreview) null else CredentialManager.create(context)
    }

    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val previewPainter = if (isPreview) painterResource(R.drawable.bg_signup_frame) else null

    Dialog(
        onDismissRequest = { /* Keep modal until authenticated or switched to Sign Up */ },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MidnightBgBottom.copy(alpha = 0.84f))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1024f / 1536f),
            ) {
                val frameW = maxWidth
                val frameH = maxHeight

                // Same exact user-supplied 7-567 Rewards background frame artwork
                AsyncImage(
                    model = R.drawable.bg_signup_frame,
                    contentDescription = "Login Rewards Frame",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize(),
                )

                // Match the emerald frame body to host the Login inputs cleanly
                Column(
                    modifier = Modifier
                        .offset(x = frameW * 0.112f, y = frameH * 0.376f)
                        .width(frameW * 0.776f)
                        .height(frameH * 0.410f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(FrameEmeraldBodyTop, FrameEmeraldBodyBottom),
                            ),
                        )
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Text(
                        text = "WELCOME BACK",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                        ),
                        color = GoldBright,
                    )

                    // Login Field 1: Mobile Number or Gmail
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = FramePillFill,
                        border = BorderStroke(1.5.dp, FramePillBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                            FramePillInput(
                                value = identifier,
                                onValueChange = {
                                    identifier = it
                                    errorMessage = null
                                },
                                placeholder = "Mobile Number or Gmail",
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next,
                                testTag = "login_identifier_input",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    // Login Field 2: Password
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = FramePillFill,
                        border = BorderStroke(1.5.dp, FramePillBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 14.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                            FramePillInput(
                                value = password,
                                onValueChange = {
                                    password = it
                                    errorMessage = null
                                },
                                placeholder = "Password",
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                                isPassword = !passwordVisible,
                                testTag = "login_password_input",
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    // Switch back to Sign Up
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = FramePillFill.copy(alpha = 0.88f),
                        border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("switch_to_signup_button")
                            .clickable(onClick = onSwitchToSignUp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "New user?",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                            )
                            Text(
                                text = "Sign Up",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    textDecoration = TextDecoration.Underline,
                                ),
                                color = GoldBright,
                            )
                        }
                    }
                }

                // Bottom glossy green button relabeled to ">> Login <<"
                Box(
                    modifier = Modifier
                        .offset(x = frameW * 0.165f, y = frameH * 0.812f)
                        .width(frameW * 0.670f)
                        .height(frameH * 0.088f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF4BFF3A), Color(0xFF06BA18), Color(0xFF008F10)),
                            ),
                        )
                        .testTag("login_submit_button")
                        .clickable(enabled = !isSubmitting) {
                            val validationError = onLogin(identifier, password)
                            if (validationError != null) {
                                errorMessage = validationError
                                return@clickable
                            }
                            if (FirebaseAuth.getInstance().currentUser != null) {
                                onGoogleSignInSuccess()
                                return@clickable
                            }
                            val cm = credentialManager ?: return@clickable
                            errorMessage = null
                            isSubmitting = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = cm,
                                onAuthSuccess = {
                                    isSubmitting = false
                                    onGoogleSignInSuccess()
                                },
                                onAuthError = { msg ->
                                    isSubmitting = false
                                    errorMessage = msg
                                },
                                onAuthCancelled = {
                                    isSubmitting = false
                                },
                                scope = scope,
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSubmitting) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp,
                                color = Color.White,
                            )
                            Text(
                                text = "Logging in...",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = Color.White,
                            )
                        }
                    } else {
                        Text(
                            text = ">>  Login  <<",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 24.sp,
                            ),
                            color = Color.White,
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CoralError.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, CoralError),
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun FramePillInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    testTag: String,
    isPassword: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.testTag(testTag),
        contentAlignment = Alignment.CenterStart,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.titleMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
            ),
            cursorBrush = SolidColor(GoldBright),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction,
            ),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                            ),
                            color = Color.White.copy(alpha = 0.72f),
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}
