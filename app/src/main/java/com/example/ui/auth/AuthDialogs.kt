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
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPanelBottom
import com.example.ui.theme.EmeraldPanelTop
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightBgBottom
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Exact Sign Up Dialog rendered directly on top of the user-supplied blank 7-567 frame artwork
 * (`bg_signup_frame.png`, 1024×1536). Every input field aligns precisely inside its dark emerald pill slot.
 */
@Composable
fun SignUpFrameDialog(
    onSignUp: (name: String, mobile: String, email: String, password: String, confirmPassword: String) -> String?,
    onGoogleSignInSuccess: () -> Unit,
    onSwitchToLogin: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.bg_signup_frame)
    } else {
        null
    }

    Dialog(
        onDismissRequest = { /* Mandatory auth dialog for new users until signed up or logged in */ },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MidnightBgBottom.copy(alpha = 0.80f))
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

                // Exact blank frame artwork background
                AsyncImage(
                    model = R.drawable.bg_signup_frame,
                    contentDescription = "Sign Up Rewards Frame",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize(),
                )

                // Exact measured pill row slots (y fractions from 1024x1536 PNG scan)
                // Slot 1: Name (y = 0.3861..0.4499)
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

                // Slot 2: Mobile Number (y = 0.4733..0.5345)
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

                // Slot 3: Gmail (y = 0.5547..0.6165)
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

                // Slot 4: Password (y = 0.6361..0.6979)
                FramePillInput(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    placeholder = "Password",
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next,
                    isPassword = !passwordVisible,
                    testTag = "signup_password_input",
                    modifier = Modifier
                        .offset(x = frameW * 0.258f, y = frameH * 0.638f)
                        .width(frameW * 0.520f)
                        .height(frameH * 0.059f),
                )

                // Right-side eye toggle inside Password pill
                IconButton(
                    onClick = { passwordVisible = !passwordVisible },
                    modifier = Modifier
                        .offset(x = frameW * 0.770f, y = frameH * 0.625f)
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

                // Slot 5: Confirm Password aligned next to the built-in Eye icon (y = 0.7181..0.7786)
                FramePillInput(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorMessage = null
                    },
                    placeholder = "Confirm Password",
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    isPassword = !passwordVisible,
                    testTag = "signup_confirm_password_input",
                    modifier = Modifier
                        .offset(x = frameW * 0.258f, y = frameH * 0.719f)
                        .width(frameW * 0.600f)
                        .height(frameH * 0.059f),
                )

                // Tap hotspot on the built-in eye icon of Slot 5
                Box(
                    modifier = Modifier
                        .offset(x = frameW * 0.125f, y = frameH * 0.708f)
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { passwordVisible = !passwordVisible },
                )

                // Clickable hotspot directly over the glossy green ">> Sign Up <<" button
                Box(
                    modifier = Modifier
                        .offset(x = frameW * 0.13f, y = frameH * 0.805f)
                        .width(frameW * 0.74f)
                        .height(frameH * 0.105f)
                        .clip(RoundedCornerShape(999.dp))
                        .testTag("signup_submit_button")
                        .clickable {
                            errorMessage = onSignUp(name, mobile, email, password, confirmPassword)
                        },
                )
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CoralError.copy(alpha = 0.22f),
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

            Spacer(modifier = Modifier.height(10.dp))

            GoogleSignInActionButton(
                onSuccess = onGoogleSignInSuccess,
                onError = { msg -> errorMessage = msg },
                testTag = "signup_google_signin_button",
            )

            Spacer(modifier = Modifier.height(8.dp))

            // "Already have an account? Login" switch button
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .testTag("switch_to_login_button")
                    .clickable(onClick = onSwitchToLogin),
                shape = RoundedCornerShape(999.dp),
                color = SurfaceCard.copy(alpha = 0.92f),
                border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.75f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Already have an account?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    Text(
                        text = "Login",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Black,
                            textDecoration = TextDecoration.Underline,
                        ),
                        color = GoldBright,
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

/**
 * Matching Emerald-Gold Login Dialog for existing users.
 */
@Composable
fun LoginDialog(
    onLogin: (identifier: String, password: String) -> String?,
    onGoogleSignInSuccess: () -> Unit,
    onSwitchToSignUp: () -> Unit,
) {
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = { /* Keep modal until authenticated or switched to Sign Up */ },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MidnightBgBottom.copy(alpha = 0.82f))
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    width = 2.5.dp,
                    brush = Brush.verticalGradient(listOf(GoldBright, GoldPrimary, GoldDeep)),
                ),
                shadowElevation = 16.dp,
            ) {
                Column(
                    modifier = Modifier
                        .background(Brush.verticalGradient(listOf(EmeraldPanelTop, SurfaceCard, EmeraldPanelBottom)))
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = EmeraldDeep,
                        border = BorderStroke(1.5.dp, GoldBright),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                            Text(
                                text = "SPIN 567 LOGIN",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp,
                                ),
                                color = GoldBright,
                            )
                        }
                    }

                    Text(
                        text = "Welcome back! Sign in to continue.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )

                    OutlinedTextField(
                        value = identifier,
                        onValueChange = {
                            identifier = it
                            errorMessage = null
                        },
                        label = { Text("Mobile Number or Gmail") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = CyanGlow) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldBright,
                            unfocusedBorderColor = SurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = GoldBright,
                            unfocusedLabelColor = TextMuted,
                            focusedContainerColor = MidnightBgBottom.copy(alpha = 0.65f),
                            unfocusedContainerColor = MidnightBgBottom.copy(alpha = 0.65f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_identifier_input"),
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorMessage = null
                        },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = GoldPrimary) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                    tint = TextPrimary,
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldBright,
                            unfocusedBorderColor = SurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = GoldBright,
                            unfocusedLabelColor = TextMuted,
                            focusedContainerColor = MidnightBgBottom.copy(alpha = 0.65f),
                            unfocusedContainerColor = MidnightBgBottom.copy(alpha = 0.65f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input"),
                    )

                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CoralError.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, CoralError),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }

                    Button(
                        onClick = {
                            errorMessage = onLogin(identifier, password)
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldAccent,
                            contentColor = MidnightBgBottom,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_submit_button"),
                    ) {
                        Text(
                            text = ">>  Login  <<",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        )
                    }

                    GoogleSignInActionButton(
                        onSuccess = onGoogleSignInSuccess,
                        onError = { msg -> errorMessage = msg },
                        testTag = "login_google_signin_button",
                    )

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("switch_to_signup_button")
                            .clickable(onClick = onSwitchToSignUp),
                        color = Color.Transparent,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("New user?", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text(
                                text = "Sign Up",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    textDecoration = TextDecoration.Underline,
                                ),
                                color = GoldBright,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoogleSignInActionButton(
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isPreview = LocalInspectionMode.current
    val credentialManager = remember(context, isPreview) {
        if (isPreview) null else CredentialManager.create(context)
    }
    var isLoading by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = {
            if (isLoading || credentialManager == null) return@OutlinedButton
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isLoading = false
                    onSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    onError(msg)
                },
                onAuthCancelled = {
                    isLoading = false
                },
                scope = scope,
            )
        },
        enabled = !isLoading,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.8f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MidnightBgBottom.copy(alpha = 0.72f),
            contentColor = TextPrimary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag(testTag),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = GoldBright,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Signing in...",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = GoldBright,
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = null,
                tint = GoldBright,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Continue with Google",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
            )
        }
    }
}

