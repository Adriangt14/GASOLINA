package com.example.rg_db

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.example.rg_db.ui.theme.RG_DBTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RG_DBTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { paddingInterior ->
                    PantallaFormularioUsuario(modifier = Modifier.padding(paddingInterior))
                }
            }
        }
    }
}

@Composable
fun PantallaFormularioUsuario(modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val baseDatos = remember { BaseDatos.obtenerBaseDatos(contexto) }
    val usuarioDao = baseDatos.usuarioDao()

    val listaUsuarios by usuarioDao.obtenerTodosLosUsuarios().collectAsState(initial = emptyList())
    val alcanceCorrutina = rememberCoroutineScope()

    var nombre by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = R.drawable.persona5),
            contentDescription = "Fondo",
            contentScale = ContentScale.Crop,
            alpha = 0.2f,
            modifier = Modifier.fillMaxSize()
        )

        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Registro de Usuarios", style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = direccion,
                onValueChange = { direccion = it },
                label = { Text("Direccion") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Text("Telefono") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (nombre.isNotBlank() && direccion.isNotBlank() && telefono.isNotBlank()) {
                        alcanceCorrutina.launch {
                            val nuevoUsuario = Usuarios(nombre = nombre, direccion = direccion, telefono = telefono)
                            usuarioDao.insertarUsuario(nuevoUsuario)

                            nombre = ""
                            direccion = ""
                            telefono = ""
                        }
                        Toast.makeText(contexto, "Usuario guardado exitosamente", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(contexto, "Por favor llena todos los campos tigre", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("Guardar Usuario")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Usuarios Guardados:", style = MaterialTheme.typography.titleMedium)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(listaUsuarios) { usuario ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(text = "ID: ${usuario.id}")
                            Text(text = "Nombre: ${usuario.nombre}")
                            Text(text = "Direccion: ${usuario.direccion}")
                            Text(text = "Telefono: ${usuario.telefono}")
                        }
                    }
                }
            }
        }
    }
}