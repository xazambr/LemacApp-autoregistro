package com.example.lemacapp.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lemacapp.ui.theme.CardBackground
import com.example.lemacapp.ui.theme.PrimaryAccent
import com.example.lemacapp.ui.theme.PrimaryText
import com.example.lemacapp.ui.theme.SecondaryText
import com.example.lemacapp.ui.theme.SoftBackground
import com.example.lemacapp.viewmodel.LoginViewModel
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: (String) -> Unit = {}
) {


    val uiState by viewModel.uiState.collectAsState()
    val usuarioLogueado = uiState.userLoggedIn

    // Navega al Home solo cuando el login fue exitoso Y el consentimiento está aceptado
    LaunchedEffect(uiState.isSuccess, usuarioLogueado?.consentimientoAceptado) {
        if (uiState.isSuccess && usuarioLogueado != null && usuarioLogueado.consentimientoAceptado) {
            onLoginSuccess(usuarioLogueado.alias)
        }
    }

    // Diálogo obligatorio de Consentimiento Informado (Regla 2.1) si aún no lo acepta
    if (uiState.isSuccess && usuarioLogueado != null && !usuarioLogueado.consentimientoAceptado) {
        AlertDialog(
            onDismissRequest = { /* No permite cerrar sin aceptar */ },
            title = {
                Text(
                    text = "Consentimiento Informado (v1.0)",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Esta aplicación es una herramienta personal de autorregistro y apoyo emocional.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "No reemplaza atención médica ni psicológica profesional, ni constituye un servicio de urgencias con supervisión en tiempo real.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Al continuar, aceptas el almacenamiento local y sincronizado de tus registros personales.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.aceptarConsentimiento(usuarioLogueado) },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Aceptar y Continuar", color = Color.White)
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Bienvenido/a",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = PrimaryText
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Ingresa tu alias y contraseña para acceder a tu espacio de autorregistro.",
                fontSize = 14.sp,
                color = SecondaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.alias,
                        onValueChange = { viewModel.onAliasChanged(it) },
                        placeholder = { Text("Ej. Alex", color = Color.Gray) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryAccent,
                            unfocusedBorderColor = Color(0xFFE0E0E0),
                            focusedContainerColor = SoftBackground,
                            unfocusedContainerColor = SoftBackground
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = uiState.password,
                        onValueChange = { viewModel.onPasswordChanged(it) },
                        placeholder = { Text("Contraseña", color = Color.Gray) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryAccent,
                            unfocusedBorderColor = Color(0xFFE0E0E0),
                            focusedContainerColor = SoftBackground,
                            unfocusedContainerColor = SoftBackground
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (uiState.errorMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(

                        onClick = { viewModel.login() },
                        enabled = !uiState.isLoading && uiState.consentimientoAceptado,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryAccent,
                            disabledContainerColor = PrimaryAccent.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Ingresar",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }


                    }


                }
            }
        }
        if (uiState.mostrarDialogoConsentimiento) {
            ConsentimientoDialog(
                onDismiss = { viewModel.toggleDialogoConsentimiento(false) },
                onAceptar = {
                    viewModel.onConsentimientoChange(true)
                    viewModel.toggleDialogoConsentimiento(false)


                }
            )
        }
    }
}
