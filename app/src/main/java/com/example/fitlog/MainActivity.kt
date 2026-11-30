package com.example.fitlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fitlog.ui.theme.FitLogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitLogTheme {
                PantallaRutina()
            }
        }
    }
}

data class Ejercicio(val nombre: String, val detalle: String)

data class DiaRutina(val tipo: String, val ejercicios: List<Ejercicio>)

val rutinaSemanal = linkedMapOf(
    "Lun" to DiaRutina(
        "CrossFit",
        listOf(
            Ejercicio("Calentamiento", "10 min de cuerda y movilidad"),
            Ejercicio("Burpees", "4 series x 12"),
            Ejercicio("Kettlebell swings", "4 series x 15"),
            Ejercicio("Air squats", "4 series x 20")
        )
    ),
    "Mar" to DiaRutina(
        "Pesas: pecho y tríceps",
        listOf(
            Ejercicio("Press de banca", "4 series x 10"),
            Ejercicio("Press inclinado con mancuernas", "3 series x 12"),
            Ejercicio("Aperturas", "3 series x 12"),
            Ejercicio("Fondos", "3 series al máximo"),
            Ejercicio("Extensión de tríceps", "3 series x 12")
        )
    ),
    "Mié" to DiaRutina(
        "CrossFit",
        listOf(
            Ejercicio("Calentamiento", "10 min de cuerda y movilidad"),
            Ejercicio("Thrusters", "5 series x 10"),
            Ejercicio("Pull-ups", "5 series x 8"),
            Ejercicio("Box jumps", "5 series x 10"),
            Ejercicio("Plancha", "3 series x 45 s")
        )
    ),
    "Jue" to DiaRutina(
        "Pesas: espalda y bíceps",
        listOf(
            Ejercicio("Remo con barra", "4 series x 10"),
            Ejercicio("Jalón al pecho", "4 series x 12"),
            Ejercicio("Remo con mancuerna", "3 series x 12"),
            Ejercicio("Curl de bíceps", "3 series x 12"),
            Ejercicio("Curl martillo", "3 series x 12")
        )
    ),
    "Vie" to DiaRutina(
        "CrossFit",
        listOf(
            Ejercicio("Calentamiento", "10 min de cuerda y movilidad"),
            Ejercicio("Wall balls", "4 series x 15"),
            Ejercicio("Push-ups", "4 series x 15"),
            Ejercicio("Mountain climbers", "4 series x 30 s"),
            Ejercicio("Abdominales", "3 series x 20")
        )
    ),
    "Sáb" to DiaRutina(
        "Pesas: hombro y brazo",
        listOf(
            Ejercicio("Press militar", "4 series x 10"),
            Ejercicio("Elevaciones laterales", "3 series x 15"),
            Ejercicio("Pájaros", "3 series x 15"),
            Ejercicio("Curl con barra", "3 series x 10"),
            Ejercicio("Press francés", "3 series x 12")
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRutina() {
    var diaSeleccionado by remember { mutableStateOf("Lun") }
    val completados = remember { mutableStateMapOf<String, Boolean>() }

    val rutina = rutinaSemanal.getValue(diaSeleccionado)
    val hechos = rutina.ejercicios.count { completados["$diaSeleccionado-${it.nombre}"] == true }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FitLog", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rutinaSemanal.keys.forEach { dia ->
                    FilterChip(
                        selected = dia == diaSeleccionado,
                        onClick = { diaSeleccionado = dia },
                        label = { Text(dia) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = rutina.tipo,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$hechos de ${rutina.ejercicios.size} ejercicios completados",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(rutina.ejercicios) { ejercicio ->
                    val clave = "$diaSeleccionado-${ejercicio.nombre}"
                    val hecho = completados[clave] == true
                    TarjetaEjercicio(
                        ejercicio = ejercicio,
                        hecho = hecho,
                        onCambio = { completados[clave] = it }
                    )
                }
            }
        }
    }
}

@Composable
fun TarjetaEjercicio(
    ejercicio: Ejercicio,
    hecho: Boolean,
    onCambio: (Boolean) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = hecho, onCheckedChange = onCambio)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = ejercicio.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (hecho) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = ejercicio.detalle,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PantallaRutinaPreview() {
    FitLogTheme {
        PantallaRutina()
    }
}