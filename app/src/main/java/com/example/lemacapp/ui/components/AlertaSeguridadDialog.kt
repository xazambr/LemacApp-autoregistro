package com.example.lemacapp.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AlertaSeguridadDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Aviso de Apoyo y Contención",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Hemos detectado una intensidad alta en tu registro.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Recuerda que esta aplicación no es un servicio de urgencias ni supervisa registros en tiempo real.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Te sugerimos practicar una habilidad protectora (DBT) o contactar a las siguientes líneas telefónicas de apoyo de disponibilidad gratuita:",
                    style = MaterialTheme.typography.bodySmall
                )

                // Botones directos al marcador telefónico (Punto 3.3)
                BotonTelefono(context, "📞 Prevención del Suicidio (*4141)", "tel:*4141")
                BotonTelefono(context, "📞 Salud Responde (600 360 7777)", "tel:6003607777")
                BotonTelefono(context, "🚑 SAMU (131)", "tel:131")
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Entendido y Continuar")
            }
        }
    )
}

@Composable
private fun BotonTelefono(context: Context, texto: String, numeroUri: String) {
    TextButton(
        onClick = {
            try {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse(numeroUri))
                context.startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = texto, fontWeight = FontWeight.Bold)
    }
}