package com.example.rg_db

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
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
                    PantallaCombustible(modifier = Modifier.padding(paddingInterior))
                }
            }
        }
    }
}

@Composable
fun PantallaCombustible(modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val appDatabase = remember { AppDatabase.getDatabase(contexto) }
    val registroDao = appDatabase.registroDao()

    val listaRegistros by registroDao.obtenerTodos().collectAsState(initial = emptyList())
    val alcanceCorrutina = rememberCoroutineScope()

    var tipo by remember { mutableStateOf("") }
    var galones by remember { mutableStateOf("") }
    var precioPorGalon by remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.momo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.3f,
            modifier = Modifier.fillMaxSize()
        )

        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Registro de Combustible", style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = tipo,
                onValueChange = { tipo = it },
                label = { Text("Tipo de combustible") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = galones,
                onValueChange = { galones = it },
                label = { Text("Galones") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = precioPorGalon,
                onValueChange = { precioPorGalon = it },
                label = { Text("Precio por galon") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val g = galones.toDoubleOrNull()
                    val p = precioPorGalon.toDoubleOrNull()

                    if (tipo.isNotBlank() && g != null && p != null) {
                        alcanceCorrutina.launch {
                            val nuevo = RegistroCombustible(
                                tipo = tipo,
                                galones = g,
                                precioPorGalon = p,
                                montoTotal = g * p
                            )
                            registroDao.insertar(nuevo)

                            tipo = ""
                            galones = ""
                            precioPorGalon = ""
                        }
                        Toast.makeText(contexto, "Guardado exitosamente", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(contexto, "Datos invalidos tigre", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("Guardar Registro")
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listaRegistros) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = "Tipo: ${item.tipo}")
                            Text(text = "Total: Q${item.montoTotal}", color = Color.Red)
                        }
                    }
                }
            }
        }
    }
}