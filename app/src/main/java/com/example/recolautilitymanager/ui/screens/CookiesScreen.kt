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
fun CookiesScreen(navController: NavHostController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cookies Policy") },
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
            PolicySectionTitle("1. Do we use cookies?")
            PolicyParagraph(
                "No. ReCoLA Utility Manager does not use cookies or online tracking " +
                        "technologies. The app is designed to run fully offline."
            )

            PolicySectionTitle("2. Why is there a cookies policy?")
            PolicyParagraph(
                "Some platforms and documentation expect a cookies statement even when no " +
                        "cookies are used. This page exists to make that clear and to " +
                        "demonstrate good practice for your coursework."
            )

            PolicySectionTitle("3. Third-party services")
            PolicyParagraph(
                "The current version of the app does not load external web pages that would " +
                        "store cookies on your device. If future versions introduce such " +
                        "features, this policy will be updated."
            )

            PolicySectionTitle("4. Changes to this policy")
            PolicyParagraph(
                "Any change to how cookies or similar technologies are used will be " +
                        "described in an updated version of this page."
            )

            PolicySectionTitle("5. Contact")
            PolicyParagraph(
                "If you have questions about this Cookies Policy, please speak to your " +
                        "course team or the project developer."
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}