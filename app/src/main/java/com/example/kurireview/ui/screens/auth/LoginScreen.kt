package com.example.kurireview.ui.screens.auth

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
fun LoginScreen(
    state: AuthUiState,
    onLogin: (String, String) -> Unit,
    onRegister: () -> Unit
) {

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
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
                logoSize = 112.dp,
                showTitle = true,
                showTagline = true
            )

            Spacer(Modifier.height(32.dp))

            Text(
                text = "Welcome back!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = KuriTextPrimary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Your next anime adventure awaits.",
                style = MaterialTheme.typography.bodyMedium,
                color = KuriTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = KuriSurface
                )
            ) {

                Column(
                    modifier = Modifier.padding(22.dp)
                ) {

                    Text(
                        text = "Sign in",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        text = "Email",
                        style = MaterialTheme.typography.labelLarge,
                        color = KuriTextSecondary
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("your@email.com")
                        },
                        singleLine = true,
                        enabled = !state.isLoading,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KuriPrimary,
                            unfocusedBorderColor = KuriBorder,
                            focusedContainerColor = KuriBackground,
                            unfocusedContainerColor = KuriBackground
                        )
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = "Password",
                        style = MaterialTheme.typography.labelLarge,
                        color = KuriTextSecondary
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Enter your password")
                        },
                        singleLine = true,
                        enabled = !state.isLoading,
                        shape = RoundedCornerShape(14.dp),
                        visualTransformation =
                            if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        trailingIcon = {
                            TextButton(
                                onClick = {
                                    passwordVisible = !passwordVisible
                                }
                            ) {
                                Text(
                                    if (passwordVisible)
                                        "Hide"
                                    else
                                        "Show",
                                    color = KuriLavender
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KuriPrimary,
                            unfocusedBorderColor = KuriBorder,
                            focusedContainerColor = KuriBackground,
                            unfocusedContainerColor = KuriBackground
                        )
                    )

                    state.error?.let { message ->

                        Spacer(Modifier.height(16.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = KuriError.copy(alpha = 0.10f)
                        ) {
                            Text(
                                text = message,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                color = KuriError,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    state.successMessage?.let { message ->

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = message,
                            color = KuriSuccess,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = {
                            onLogin(email, password)
                        },
                        enabled = !state.isLoading,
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
                                text = "Sign in",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "New to KuriReview?",
                    color = KuriTextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )

                TextButton(
                    onClick = onRegister,
                    enabled = !state.isLoading
                ) {
                    Text(
                        text = "Create account",
                        color = KuriLavender,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Discover. Rate. Review.",
                color = KuriTextMuted,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}