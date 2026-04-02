package com.example.proyectofinal // <-- Verifica que este sea tu nombre de paquete

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MainAppContainer()
            }
        }
    }
}

@Composable
fun MainAppContainer() {
    var currentScreen by remember { mutableStateOf("login") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (currentScreen != "login" && currentScreen != "recuperar") {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(selected = currentScreen == "dashboard", onClick = { currentScreen = "dashboard" }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Inicio") })
                    NavigationBarItem(selected = currentScreen == "nuevo_pedido", onClick = { currentScreen = "nuevo_pedido" }, icon = { Icon(Icons.Default.ShoppingCart, null) }, label = { Text("Pedido") })
                    NavigationBarItem(selected = currentScreen == "historial", onClick = { currentScreen = "historial" }, icon = { Icon(Icons.Default.List, null) }, label = { Text("Historial") })
                    NavigationBarItem(selected = currentScreen == "perfil", onClick = { currentScreen = "perfil" }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Perfil") })
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (currentScreen) {
                "login" -> LoginRegistroScreen(onLoginSuccess = { currentScreen = "dashboard" }, onGoToRecuperar = { currentScreen = "recuperar" })
                "recuperar" -> RecuperacionScreen(onBack = { currentScreen = "login" })
                "dashboard" -> DashboardScreen(onNavigateToCatalog = { currentScreen = "nuevo_pedido" })
                "nuevo_pedido" -> NuevoPedidoScreen(onOrderPlaced = {
                    currentScreen = "seguimiento"
                    scope.launch { snackbarHostState.showSnackbar("¡Pedido de El Económico enviado con éxito!") }
                })
                "seguimiento" -> SeguimientoScreen(onFinish = { currentScreen = "calificacion" })
                "perfil" -> PerfilUsuarioScreen()
                "historial" -> HistorialPedidosScreen()
                "calificacion" -> CalificacionScreen(onDone = { currentScreen = "dashboard" })
            }
        }
    }
}

// --- PANTALLA: HISTORIAL DE PEDIDOS ---
@Composable
fun HistorialPedidosScreen() {
    val pedidos = listOf(
        Pair("01 Abr - Leche y Chuleta", "Lps. 830.00"),
        Pair("28 Mar - Six Pack Corona", "Lps. 800.00"),
        Pair("15 Mar - Pañales Bebé", "Lps. 750.00")
    )
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Historial de Compras", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(pedidos) { pedido ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(4.dp)) {
                    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(pedido.first, fontWeight = FontWeight.Bold)
                            Text("Entregado", color = Color(0xFF4CAF50), fontSize = 12.sp)
                        }
                        Text(pedido.second, color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// --- DASHBOARD (DISEÑO MEJORADO) ---
@Composable
fun DashboardScreen(onNavigateToCatalog: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).background(Color(0xFFF7F7F7))) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocationOn, null, tint = Color.Red)
            Text(" UTH Campus SPS", fontWeight = FontWeight.Bold)
        }
        Card(modifier = Modifier.fillMaxWidth().height(160.dp).padding(16.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE91E63))) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("OFERTAS ESPECIALES", color = Color.White, fontSize = 12.sp)
                    Text("30% OFF LÁCTEOS", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                }
            }
        }
        Text("Categorías", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CategoryCard("Súper", Icons.Default.ShoppingCart, Modifier.weight(1f), onClick = onNavigateToCatalog)
            CategoryCard("Bebidas", Icons.Default.Star, Modifier.weight(1f), onClick = onNavigateToCatalog)
        }
    }
}

@Composable
fun CategoryCard(name: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.height(100.dp).clickable { onClick() }, shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = Color.Red, modifier = Modifier.size(30.dp))
            Text(name, fontWeight = FontWeight.Medium)
        }
    }
}

// --- LOGIN Y REGISTRO ---
@Composable
fun LoginRegistroScreen(onLoginSuccess: () -> Unit, onGoToRecuperar: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.ShoppingCart, null, modifier = Modifier.size(80.dp), tint = Color(0xFFE91E63))
        Text("El Económico", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE91E63))
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Correo @uth.hn") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Contraseña") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
        Button(onClick = onLoginSuccess, modifier = Modifier.fillMaxWidth().padding(top = 24.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))) { Text("Ingresar") }
        TextButton(onClick = onGoToRecuperar) { Text("¿Olvidaste tu contraseña?") }
    }
}

// --- NUEVO PEDIDO ---
@Composable
fun NuevoPedidoScreen(onOrderPlaced: () -> Unit) {
    val items = listOf("Leche Ceteco", "Six Pack Corona", "10 Lbs Chuleta", "Pañales Bebe")
    val prices = listOf("Lps. 450", "Lps. 800", "Lps. 380", "Lps. 750")
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Catálogo", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f).padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items.size) { i ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Box(modifier = Modifier.fillMaxWidth().height(80.dp).background(Color.LightGray, RoundedCornerShape(8.dp)))
                        Text(items[i], fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(prices[i], color = Color.Gray)
                        Button(onClick = onOrderPlaced, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text("Pedir") }
                    }
                }
            }
        }
    }
}

// --- SEGUIMIENTO Y CALIFICACIÓN ---
@Composable
fun SeguimientoScreen(onFinish: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Rastreo GPS", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 16.dp).background(Color(0xFFEEEEEE), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) { Text("Mapa cargando...") }
        Button(onClick = onFinish, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))) { Text("Confirmar Entrega") }
    }
}

@Composable
fun PerfilUsuarioScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.AccountCircle, null, modifier = Modifier.size(100.dp), tint = Color.Gray)
        Text("Mi Perfil", fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.padding(16.dp))
        Button(onClick = {}, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color.Black)) { Text("Cerrar Sesión") }
    }
}

@Composable
fun CalificacionScreen(onDone: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("¿Cómo estuvo tu pedido?", fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.padding(16.dp)) { repeat(5) { Icon(Icons.Default.Star, null, tint = Color(0xFFFFB300)) } }
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Finalizar") }
    }
}

@Composable
fun RecuperacionScreen(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Recuperar Cuenta", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Correo") }, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Enviar Código") }
    }
}