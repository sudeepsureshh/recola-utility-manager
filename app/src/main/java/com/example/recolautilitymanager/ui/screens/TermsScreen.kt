package com.example.recolautilitymanager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsScreen(navController: NavHostController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Terms and Conditions") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PolicySectionTitle("1. Purpose of this app")
            PolicyParagraph(
                "ReCoLA Utility Manager helps landlords keep track of properties, " +
                        "tenants and utility bills. It is a university coursework project " +
                        "and is not a financial service, payment provider or legal system."
            )

            PolicySectionTitle("2. Your responsibilities")
            PolicyBullet("Keep property, tenant and bill information accurate and up to date.")
            PolicyBullet("Use contact details and email features responsibly and with consent.")
            PolicyBullet("Only upload photos that you are allowed to use and share.")

            PolicySectionTitle("3. Local-only data")
            PolicyParagraph(
                "All information you enter is stored locally on your device. The app does not " +
                        "automatically upload or share your data with any external server."
            )

            PolicySectionTitle("4. No payment processing")
            PolicyParagraph(
                "The app does not handle real payments. Any amounts shown are for reference " +
                        "only. You remain responsible for collecting and confirming payments " +
                        "outside the app."
            )

            PolicySectionTitle("5. Limitation of liability")
            PolicyParagraph(
                "This app is provided \"as is\" for educational purposes. The developers and " +
                        "the university cannot be held responsible for data loss, " +
                        "miscalculations, missed reminders or any decisions made using the app."
            )

            PolicySectionTitle("6. Changes to these terms")
            PolicyParagraph(
                "The terms may be updated if the app changes. Continuing to use the app after " +
                        "any update means you accept the new version of the terms."
            )

            PolicySectionTitle("7. Contact")
            PolicyParagraph(
                "If you have questions about these terms, please contact the course team or " +
                        "the student developer responsible for this project."
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun PolicySectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
fun PolicyParagraph(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun PolicyBullet(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•  ",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}