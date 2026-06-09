package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.ScannedContact
import com.example.ui.AuraViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.JewelryButton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun ContactDetailScreen(viewModel: AuraViewModel, contactId: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var contact by remember { mutableStateOf<ScannedContact?>(null) }

    LaunchedEffect(contactId) {
        val all = viewModel.history.first()
        contact = all.find { it.id == contactId }
    }

    if (contact == null) return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = contact!!.name,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "CONTACT AURA",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        val mtn = contact!!.mtnNumber
        if (mtn.isNotBlank()) {
            ContactActionCard("MTN DIRECT", mtn) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$mtn"))
                context.startActivity(intent)
            }
        }

        val moov = contact!!.moovNumber
        if (moov.isNotBlank()) {
            ContactActionCard("BUREAU MOOV", moov) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$moov"))
                context.startActivity(intent)
            }
        }

        val celtiis = contact!!.celtiisNumber
        if (celtiis.isNotBlank()) {
            ContactActionCard("LIGNE CELTIIS", celtiis) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$celtiis"))
                context.startActivity(intent)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        JewelryButton(
            text = "Enregistrer le contact",
            onClick = {
                val intent = Intent(Intent.ACTION_INSERT).apply {
                    type = ContactsContract.RawContacts.CONTENT_TYPE
                    putExtra(ContactsContract.Intents.Insert.NAME, contact!!.name)
                    if (mtn.isNotBlank()) putExtra(ContactsContract.Intents.Insert.PHONE, mtn)
                    // Unfortunately can only easily put one number via basic insert without complex multiple data rows, 
                    // or we put it in secondary
                    if (moov.isNotBlank()) putExtra(ContactsContract.Intents.Insert.SECONDARY_PHONE, moov)
                }
                context.startActivity(intent)
            }
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun ContactActionCard(title: String, number: String, onCall: () -> Unit) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = number,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Button(
                onClick = onCall,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text("Appeler", color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
