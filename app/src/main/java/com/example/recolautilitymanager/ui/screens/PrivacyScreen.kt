package com.example.recolautilitymanager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyScreen(navController: NavHostController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Privacy Policy") },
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
            PolicySectionTitle("1. What data is stored?")
            PolicyParagraph(
                "The app may store property details, tenant contact details, utility bills, " +
                        "notes, reminder dates, photos and GPS coordinates that you choose to save."
            )
            PolicyParagraph(
                "All of this information is stored only on your device. The app does not send " +
                        "your data to any external server by default."
            )

            PolicySectionTitle("2. How is the data used?")
            PolicyBullet("To show and edit properties, tenants and bills.")
            PolicyBullet("To sort properties by distance when you enable location.")
            PolicyBullet("To prepare bill reminder emails that you can send yourself.")

            PolicySectionTitle("3. Location data")
            PolicyParagraph(
                "Location access is optional. When enabled, it is used to drop an approximate " +
                        "pin on the map and to sort properties by proximity. Location " +
                        "information is not tracked or shared outside the app."
            )

            PolicySectionTitle("4. Photos and documents")
            PolicyParagraph(
                "Any photos you add (for example property photos or bill screenshots) stay " +
                        "on your device and are only used inside the app for display and reference."
            )

            PolicySectionTitle("5. Permissions")
            PolicyParagraph(
                "You can choose to deny optional permissions such as location or photo access. " +
                        "Some features may be limited, but the rest of the app will still work."
            )

            PolicySectionTitle("6. Data removal")
            PolicyParagraph(
                "Uninstalling the app will remove the locally stored data from your device. " +
                        "The app does not keep separate backups."
            )

            PolicySectionTitle("7. Contact")
            PolicyParagraph(
                "This Privacy Policy is part of a university coursework project. For any " +
                        "questions, please contact your course tutor or the project developer."
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}