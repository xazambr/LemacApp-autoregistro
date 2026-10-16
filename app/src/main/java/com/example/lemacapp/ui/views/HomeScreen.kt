package com.example.lemacapp.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lemacapp.ui.theme.AnimoBg
import com.example.lemacapp.ui.theme.DbtBg
import com.example.lemacapp.ui.theme.ImpulsosBg
import com.example.lemacapp.ui.theme.NeurodesarrolloBg
import com.example.lemacapp.ui.theme.PrimaryAccent
import com.example.lemacapp.ui.theme.SecondaryText
import com.example.lemacapp.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    userName: String,
    viewModel: HomeViewModel = viewModel(),
    onCategoryClick: (String) -> Unit = {}
) {
    LaunchedEffect(userName) {
        viewModel.initUser(userName)
    }

    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        bottomBar = { BottomNavigationBar() },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // ENCABEZADO: Fecha, Nombre de Usuario e Inicial Avatar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = uiState.formattedDate,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Hola, ${uiState.userName} ✦",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "¿Cómo estás hoy? Aquí tienes tu espacio.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                // Avatar circular con la inicial
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PrimaryAccent.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.userName.take(1).uppercase(),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // SECCIÓN: Accesos Rápidos
            Text(
                text = "ACCESOS RÁPIDOS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Neurodesarrollo
            CategoryCard(
                title = "Neurodesarrollo",
                subtitle = "Rutinas y Tareas",
                emoji = "🧠",
                iconBgColor = NeurodesarrolloBg,
                onClick = { onCategoryClick("NEURODESARROLLO") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Habilidades DBT
            CategoryCard(
                title = "Habilidades DBT",
                subtitle = "Práctica y Cuestionarios",
                emoji = "💬",
                iconBgColor = DbtBg,
                onClick = { onCategoryClick("DBT") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Estado de Ánimo
            CategoryCard(
                title = "Estado de Ánimo",
                subtitle = "Check-in rápido",
                emoji = "😊",
                iconBgColor = AnimoBg,
                onClick = { onCategoryClick("ANIMO") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Adicciones / Impulsos
            CategoryCard(
                title = "Adicciones / Impulsos",
                subtitle = "Registro de craving y metas",
                emoji = "🛡️",
                iconBgColor = ImpulsosBg,
                onClick = { onCategoryClick("ADICCIONES") }
            )
        }
    }
}

// Composable reutilizable para cada tarjeta de ámbito
@Composable
fun CategoryCard(
    title: String,
    subtitle: String,
    emoji: String,
    iconBgColor: Color,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Icono circular con emoji
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 24.sp)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Ir a $title",
                tint = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

// Barra de navegación inferior
@Composable
fun BottomNavigationBar() {
    var selectedItem by remember { mutableIntStateOf(0) }
    val items = listOf(
        NavigationItem("Inicio", Icons.Default.Home),
        NavigationItem("Historial", Icons.Default.DateRange),
        NavigationItem("Registro", Icons.Default.Edit),
        NavigationItem("Ajustes", Icons.Default.Settings)
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedItem == index,
                onClick = { selectedItem = index },
                label = { Text(text = item.label, fontSize = 11.sp) },
                icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryAccent,
                    selectedTextColor = PrimaryAccent,
                    indicatorColor = PrimaryAccent.copy(alpha = 0.15f),
                    unselectedIconColor = SecondaryText,
                    unselectedTextColor = SecondaryText
                )
            )
        }
    }
}

data class NavigationItem(val label: String, val icon: ImageVector)