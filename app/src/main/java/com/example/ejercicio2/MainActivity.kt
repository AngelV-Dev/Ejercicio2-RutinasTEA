package com.example.ejercicio2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

val MintGreen = Color(0xFFE0F2F1)
val DarkMint = Color(0xFF4DB6AC)
val SoftPink = Color(0xFFFFEBEE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "rutinas-db"
        ).fallbackToDestructiveMigration().build()

        val rutinaDao = db.rutinaDao()

        setContent {
            MaterialTheme {
                RutinasTEAScreen(rutinaDao)
            }
        }
    }
}

@Composable
fun RutinasTEAScreen(rutinaDao: RutinaDao) {
    var modoTutor by remember { mutableStateOf(false) }
    val rutinas by rutinaDao.getAllRutinas().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().background(MintGreen)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkMint,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (modoTutor) "PANEL DE CONTROL" else "MIS ACTIVIDADES",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = if (modoTutor) "Configura la rutina" else "¡Vamos a empezar!",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (modoTutor) "🛠️" else "👶", fontSize = 20.sp)
                    Switch(
                        checked = modoTutor,
                        onCheckedChange = { modoTutor = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            uncheckedThumbColor = DarkMint,
                            uncheckedTrackColor = Color.White
                        )
                    )
                }
            }
        }

        if (modoTutor) {
            TutorView(rutinas, rutinaDao, scope)
        } else {
            ChildView(rutinas, onComplete = { rutina ->
                scope.launch {
                    rutinaDao.updateRutina(rutina.copy(completado = true))
                }
            })
        }
    }
}

@Composable
fun TutorView(rutinas: List<Rutina>, rutinaDao: RutinaDao, scope: CoroutineScope) {
    var showDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(rutinas) { rutina ->
                TutorItem(
                    rutina = rutina,
                    onDelete = { scope.launch { rutinaDao.deleteRutina(rutina) } },
                    onReset = { scope.launch { rutinaDao.updateRutina(rutina.copy(completado = false)) } }
                )
            }
        }

        FloatingActionButton(
            onClick = { showDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = DarkMint,
            contentColor = Color.White
        ) {
            Icon(Icons.Default.Add, contentDescription = "Añadir")
        }

        if (showDialog) {
            AgregarRutinaDialog(
                onDismiss = { showDialog = false },
                onConfirm = { nueva ->
                    scope.launch {
                        rutinaDao.insertRutina(nueva)
                        showDialog = false
                    }
                }
            )
        }
    }
}

@Composable
fun ChildView(rutinas: List<Rutina>, onComplete: (Rutina) -> Unit) {
    val pendientes = rutinas.filter { !it.completado }

    if (pendientes.isEmpty() && rutinas.isNotEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🏆", fontSize = 100.sp)
                Text("¡EXCELENTE!", fontWeight = FontWeight.Black, fontSize = 32.sp, color = DarkMint)
                Text("Has terminado todas tus tareas", color = Color.Gray)
            }
        }
    } else if (rutinas.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Pide a tu tutor que añada tareas 📝", color = Color.Gray)
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(20.dp)) {
            items(pendientes) { rutina ->
                Button(
                    onClick = { onComplete(rutina) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(32.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(90.dp),
                            color = SoftPink,
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(rutina.icono, fontSize = 50.sp)
                            }
                        }
                        Spacer(Modifier.width(20.dp))
                        Column {
                            Text(rutina.titulo, color = Color.Black, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                            Text("A las " + rutina.hora, color = DarkMint, fontSize = 18.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TutorItem(rutina: Rutina, onDelete: () -> Unit, onReset: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(rutina.icono, fontSize = 24.sp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(rutina.titulo, fontWeight = FontWeight.Bold)
                Text("${rutina.hora} - ${if(rutina.completado) "Completada" else "Pendiente"}", fontSize = 12.sp)
            }
            IconButton(onClick = onReset) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = if(rutina.completado) DarkMint else Color.LightGray)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun AgregarRutinaDialog(onDismiss: () -> Unit, onConfirm: (Rutina) -> Unit) {
    var titulo by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var icono by remember { mutableStateOf("⭐") }
    var descripcion by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva Tarea", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = titulo, onValueChange = { titulo = it }, label = { Text("Nombre de la actividad") })
                OutlinedTextField(value = hora, onValueChange = { hora = it }, label = { Text("Hora (ej: 10:30 AM)") })
                OutlinedTextField(value = icono, onValueChange = { icono = it }, label = { Text("Emoji (Icono)") })
                OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Notas adicionales") })
            }
        },
        confirmButton = {
            Button(
                onClick = { if(titulo.isNotBlank()) onConfirm(Rutina(titulo=titulo, hora=hora, icono=icono, descripcion=descripcion)) },
                colors = ButtonDefaults.buttonColors(containerColor = DarkMint)
            ) { Text("Guardar") }
        }
    )
}