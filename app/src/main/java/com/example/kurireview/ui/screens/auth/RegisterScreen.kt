package com.example.kurireview.ui.screens.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kurireview.ui.components.KuriLogo
import com.example.kurireview.ui.theme.*
import com.example.kurireview.viewmodel.AuthUiState

@Composable
fun RegisterScreen(
    state: AuthUiState,
    onRegister: (String, String, String, String) -> Unit,
    onLogin: () -> Unit
) {

    var name by rememberSaveable {
        mutableStateOf("")
    }

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var confirmPassword by remember {
        mutableStateOf("")
    }

    BackHandler {
        if (!state.isLoading) {
            onLogin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        KuriSurfaceVariant,
                        KuriBackground,
                        KuriBackground
                    )
                )
            )
            .safeDrawingPadding()
            .imePadding()
    ) {

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 28.dp,
                    vertical = 24.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            KuriLogo(
                logoSize = 88.dp,
                showTitle = true,
                showTagline = false
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Join the universe!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = KuriTextPrimary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Discover anime and share your story.",
                style = MaterialTheme.typography.bodyMedium,
                color = KuriTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = KuriSurface
                )
            ) {

                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(14.dp)
                ) {

                    Text(
                        text = "Create account",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    RegisterField(
                        label = "Full name",
                        placeholder = "Enter your name",
                        value = name,
                        onValueChange = { name = it },
                        enabled = !state.isLoading
                    )

                    RegisterField(
                        label = "Email",
                        placeholder = "your@email.com",
                        value = email,
                        onValueChange = { email = it },
                        keyboardType = KeyboardType.Email,
                        enabled = !state.isLoading
                    )

                    RegisterField(
                        label = "Password",
                        placeholder = "At least 8 characters",
                        value = password,
                        onValueChange = { password = it },
                        keyboardType = KeyboardType.Password,
                        isPassword = true,
                        enabled = !state.isLoading
                    )

                    RegisterField(
                        label = "Confirm password",
                        placeholder = "Repeat your password",
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                        },
                        keyboardType = KeyboardType.Password,
                        isPassword = true,
                        imeAction = ImeAction.Done,
                        enabled = !state.isLoading
                    )

                    Text(
                        text = "Use at least 8 characters.",
                        style = MaterialTheme.typography.bodySmall,
                        color = KuriTextSecondary
                    )

                    state.error?.let { message ->

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = KuriError.copy(alpha = 0.10f)
                        ) {
                            Text(
                                text = message,
                                modifier = Modifier.padding(12.dp),
                                color = KuriError,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onRegister(
                                name,
                                email,
                                password,
                                confirmPassword
                            )
                        },
                        enabled = !state.isLoading &&
                            !state.registrationSuccess,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KuriPrimary,
                            contentColor = KuriTextPrimary
                        )
                    ) {

                        if (state.isLoading) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = KuriLavender
                            )

                        } else {

                            Text(
                                text = "Create account",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Already have an account?",
                    color = KuriTextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )

                TextButton(
                    onClick = onLogin,
                    enabled = !state.isLoading
                ) {
                    Text(
                        text = "Sign in",
                        color = KuriLavender,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Discover. Rate. Review.",
                color = KuriTextMuted,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun RegisterField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    imeAction: ImeAction = ImeAction.Next
) {

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    Column {

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = KuriTextSecondary
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(placeholder)
            },
            singleLine = true,
            enabled = enabled,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            visualTransformation =
                if (isPassword && !passwordVisible) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
            trailingIcon = {

                if (isPassword) {

                    TextButton(
                        onClick = {
                            passwordVisible = !passwordVisible
                        },
                        enabled = enabled
                    ) {
                        Text(
                            text = if (passwordVisible)
                                "Hide"
                            else
                                "Show",
                            color = KuriLavender
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = KuriPrimary,
                unfocusedBorderColor = KuriBorder,
                focusedContainerColor = KuriBackground,
                unfocusedContainerColor = KuriBackground
            )
        )
    }
}