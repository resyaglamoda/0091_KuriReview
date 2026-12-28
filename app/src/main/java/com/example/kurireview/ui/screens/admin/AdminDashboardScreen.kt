package com.example.kurireview.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kurireview.data.model.User
import com.example.kurireview.ui.theme.*

private data class AdminMenu(
    val route: String,
    val title: String,
    val subtitle: String,
    val symbol: String
)

private val adminMenus = listOf(
    AdminMenu(
        "anime",
        "Manage Anime",
        "Add, edit, delete and update anime posters",
        "A"
    ),
    AdminMenu(
        "genres",
        "Manage Genres",
        "Organize anime categories",
        "G"
    ),
    AdminMenu(
        "studios",
        "Studios",
        "Browse available anime studios",
        "S"
    ),
    AdminMenu(
        "users",
        "Manage Users",
        "Manage registered user accounts",
        "U"
    ),
    AdminMenu(
        "reviews",
        "Moderate Reviews",
        "Review and moderate community feedback",
        "R"
    ),
    AdminMenu(
        "watchlists",
        "User Watchlists",
        "Monitor anime watchlists",
        "W"
    )
)

@Composable
fun AdminDashboardScreen(
    user: User,
    onOpenMenu: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KuriBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "KuriReview",
            color = KuriLavender,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Admin Dashboard",
            color = KuriTextPrimary,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Manage your anime community.",
            color = KuriTextSecondary,
            style = MaterialTheme.typography.bodyMedium
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = KuriSurface,
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Welcome back,",
                    color = KuriTextSecondary
                )

                Text(
                    text = user.name,
                    color = KuriTextPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = user.email,
                    color = KuriTextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "ADMIN",
                    color = KuriLavender,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Text(
            text = "Management",
            color = KuriTextPrimary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        adminMenus.forEach { menu ->
            Surface(
                color = KuriSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onOpenMenu(menu.route)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = KuriPrimary,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                menu.symbol,
                                color = KuriTextPrimary,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = menu.title,
                            color = KuriTextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = menu.subtitle,
                            color = KuriTextSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Text(
                        text = ">",
                        color = KuriLavender,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                "Logout",
                color = KuriLavender
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}