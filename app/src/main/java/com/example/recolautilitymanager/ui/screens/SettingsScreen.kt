package com.example.recolautilitymanager.ui.screens

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.recolautilitymanager.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavHostController,
    isDarkTheme: Boolean,
    onThemeToggle: (Boolean) -> Unit
) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
        ) {

            SettingsHeader(userName = "Rohan Singamsetty")

            Spacer(modifier = Modifier.height(16.dp))

            PersonalInfoCard(
                name = "Rohan Singamsetty",
                phone = "07123 456789",
                email = "rohan.singamsetty@gmail.com"
            )

            Spacer(modifier = Modifier.height(16.dp))

            AppSettingsCard(
                darkModeEnabled = isDarkTheme,
                onDarkModeToggle = onThemeToggle,
                onNavigate = { screen -> navController.navigate(screen) },
                onFeedbackClick = {
                    Toast.makeText(
                        navController.context,
                        "Feedback coming soon",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onLogoutClick = {
                    Toast.makeText(
                        navController.context,
                        "Logout coming soon",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }
}

/* -------------------------------------------------------------
 * Header
 * ------------------------------------------------------------ */
@Composable
private fun SettingsHeader(userName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Hello, $userName",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Profile",
                tint = Color.White
            )
        }
    }
}

@Composable
private fun PersonalInfoCard(
    name: String,
    phone: String,
    email: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        ),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Personal Info",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            InfoRow(icon = Icons.Default.Person, label = "Name", value = name)
            InfoRow(icon = Icons.Default.Phone, label = "Phone", value = phone)
            InfoRow(icon = Icons.Default.Email, label = "Email", value = email)
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconChip(icon = icon)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
@Composable
private fun AppSettingsCard(
    darkModeEnabled: Boolean,
    onDarkModeToggle: (Boolean) -> Unit,
    onNavigate: (String) -> Unit,
    onFeedbackClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        ),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "App Settings",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            SettingsOptionRow(
                icon = Icons.Default.DarkMode,
                title = "Theme",
                subtitle = if (darkModeEnabled) "Dark mode" else "Light mode",
                trailing = {
                    Switch(
                        checked = darkModeEnabled,
                        onCheckedChange = onDarkModeToggle
                    )
                }
            )

            SettingsOptionRow(
                icon = Icons.Default.Archive,
                title = "Archived properties",
                subtitle = "View and restore archived properties",
                onClick = { onNavigate(Screen.ArchivedProperties.route) }
            )

            SettingsOptionRow(
                icon = Icons.Default.Description,
                title = "Terms and Conditions",
                onClick = { onNavigate(Screen.Terms.route) }
            )

            SettingsOptionRow(
                icon = Icons.Default.Lock,
                title = "Privacy Policy",
                onClick = { onNavigate(Screen.Privacy.route) }
            )

            SettingsOptionRow(
                icon = Icons.Default.Cookie,
                title = "Cookies Policy",
                onClick = { onNavigate(Screen.Cookies.route) }
            )

            SettingsOptionRow(
                icon = Icons.Default.ChatBubbleOutline,
                title = "Feedback",
                onClick = onFeedbackClick
            )

            SettingsOptionRow(
                icon = Icons.AutoMirrored.Filled.Logout,
                title = "Logout",
                titleColor = MaterialTheme.colorScheme.error,
                iconTint = MaterialTheme.colorScheme.error,
                onClick = onLogoutClick
            )
        }
    }
}
@Composable
private fun IconChip(
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            tint = tint,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconChip(icon = icon, tint = iconTint)
        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = titleColor
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (trailing != null) trailing()
    }
}
