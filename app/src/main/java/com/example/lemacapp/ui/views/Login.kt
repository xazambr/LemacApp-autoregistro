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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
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
    viewModel: LoginViewModel = viewModel(),
    onLoginSuccess: (String) -> Unit = {}
) {


    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess && uiState.userLoggedIn != null) {
            onLoginSuccess(uiState.userLoggedIn!!.alias)
        }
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

            // Título principal con estilo elegante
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

            // Card contenedora del formulario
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

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = uiState.consentimientoAceptado,
                            onCheckedChange = { viewModel.onConsentimientoChange(it) }
                        )

                        val annotatedText = buildAnnotatedString {
                            append("He leído y acepto el ")
                            withStyle(
                                style = SpanStyle(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline
                                )
                            ) {
                                append("Consentimiento Informado y Política de Privacidad")
                            }
                        }

                        Text(
                            text = annotatedText,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .clickable { viewModel.toggleDialogoConsentimiento(true) }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    // ---> HASTA AQUÍ <---

                    // Botón de Ingreso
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

@Composable
fun ConsentimientoDialog(
    onDismiss: () -> Unit,
    onAceptar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Consentimiento Informado",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 350.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "1. Propósito de la aplicación:\n" +
                            "LemacApp es una herramienta de autorregistro personal para el seguimiento de ánimo, hábitos y bienestar. No constituye un diagnóstico médico ni reemplaza la terapia profesional.\n\n" +
                            "2. Privacidad y Datos:\n" +
                            "Tus registros se almacenan de forma local en tu dispositivo. Eres responsable de la custodia de tu teléfono.\n\n" +
                            "3. Situaciones de Crisis:\n" +
                            "Si te encuentras en una emergencia médica o crisis emocional grave, contacta inmediatamente a los servicios de urgencia de tu localidad.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            Button(onClick = onAceptar) {
                Text("Aceptar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}



