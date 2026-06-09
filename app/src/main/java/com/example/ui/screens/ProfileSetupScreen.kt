package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.ui.AuraViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.JewelryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(viewModel: AuraViewModel, onComplete: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var mtn by remember { mutableStateOf("") }
    var moov by remember { mutableStateOf("") }
    var celtiis by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Profil",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Configurez votre présence numérique avec le support multi-opérateurs.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 32.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom Complet") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                OutlinedTextField(
                    value = mtn,
                    onValueChange = { mtn = it },
                    label = { Text("Numéro Principal (MTN)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = moov,
                    onValueChange = { moov = it },
                    label = { Text("Numéro Secondaire (Moov)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = celtiis,
                    onValueChange = { celtiis = it },
                    label = { Text("Numéro Tertiaire (Celtiis)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = { Text("WhatsApp") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                JewelryButton(
                    text = "Générer",
                    onClick = {
                        if (name.isNotBlank()) {
                            viewModel.saveProfile(
                                UserProfile(
                                    name = name,
                                    mtnNumber = mtn,
                                    moovNumber = moov,
                                    celtiisNumber = celtiis,
                                    whatsapp = whatsapp,
                                    isConfigured = true
                                )
                            )
                            onComplete()
                        }
                    }
                )
            }
        }
    }
}
