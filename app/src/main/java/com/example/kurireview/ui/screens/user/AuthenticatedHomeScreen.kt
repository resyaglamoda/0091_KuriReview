package com.example.kurireview.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kurireview.data.model.User
import com.example.kurireview.ui.components.KuriLogo
import com.example.kurireview.ui.theme.*

@Composable
fun AuthenticatedHomeScreen(
    user: User,
    isLoading: Boolean,
    onLogout: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KuriBackground)
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            KuriLogo(
                logoSize = 110.dp,
                showTitle = true,
                showTagline = true
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Welcome, ${user.name}!",
                color = KuriTextPrimary,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Surface(
                color = KuriPrimary.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50.dp)
            ) {
                Text(
                    text = if (user.isAdmin) "ADMIN" else "USER",
                    color = KuriLavender,
                    modifier = Modifier.padding(
                        horizontal = 20.dp,
                        vertical = 8.dp
                    )
                )
            }

            Text(
                text = if (user.isAdmin) {
                    "Admin session is active."
                } else {
                    "Your anime universe is ready."
                },
                color = KuriTextSecondary,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Dashboard features will be added next.",
                color = KuriTextMuted,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onLogout,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KuriPrimary
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = KuriTextPrimary
                    )
                } else {
                    Text("Logout")
                }
            }
        }
    }
}