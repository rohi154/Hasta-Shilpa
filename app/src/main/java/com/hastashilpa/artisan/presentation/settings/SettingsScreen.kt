package com.hastashilpa.artisan.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Profile & Settings", style = MaterialTheme.typography.titleLarge)
        
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Artisan Name: Ravi Kumar", fontWeight = FontWeight.Bold)
                Text("Village: Sirsi")
                Text("District: Uttara Kannada")
            }
        }
        
        OutlinedTextField(
            value = "80",
            onValueChange = {},
            label = { Text("Default Labor Rate (₹/hr)") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Language")
            Text("English / ಕನ್ನಡ", color = MaterialTheme.colorScheme.primary)
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Text("About", fontWeight = FontWeight.Bold)
        Text("Hasta-Shilpa — Bridging Tradition & Modernity")
        Spacer(modifier = Modifier.height(16.dp))
    }
}
