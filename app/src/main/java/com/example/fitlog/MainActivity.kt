package com.example.fitlog

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fitlog.ui.theme.FitLogTheme
import java.util.Calendar
import kotlinx.coroutines.delay

// Aumenta cada vez que la app vuelve al frente, para revisar otra vez el permiso
object EstadoApp {
    var reanudaciones by mutableStateOf(0)
}

class MainActivity : ComponentActivity() {
    override fun onResume() {
        super.onResume()
        EstadoApp.reanudaciones++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitLogTheme {
                FitLogApp()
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

// 0 = lunes ... 5 = sábado, 6 = domingo
fun indiceHoy(): Int {
    val diaSemana = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
    return (diaSemana + 5) % 7
}

// Muestra la pantalla de inicio y luego cambia a la rutina con un fundido
@Composable
fun FitLogApp() {
    var mostrarInicio by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1800)
        mostrarInicio = false
    }

    Crossfade(
        targetState = mostrarInicio,
        animationSpec = tween(durationMillis = 600),
        label = "inicio"
    ) { inicio ->
        if (inicio) PantallaInicio() else PantallaRutina()
    }
}

// Pantalla de inicio (splash) con el nombre de la app que aparece y crece
@Composable
fun PantallaInicio() {
    var iniciar by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { iniciar = true }

    val escala by animateFloatAsState(
        targetValue = if (iniciar) 1f else 0.6f,
        animationSpec = tween(durationMillis = 900),
        label = "escala"
    )
    val opacidad by animateFloatAsState(
        targetValue = if (iniciar) 1f else 0f,
        animationSpec = tween(durationMillis = 900),
        label = "opacidad"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.graphicsLayer {
                scaleX = escala
                scaleY = escala
                alpha = opacidad
            },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "FitLog",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tu rutina de la semana, en un toque",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRutina() {
    val context = LocalContext.current
    val db = remember { FitLogDb(context) }
    val prefs = remember { context.getSharedPreferences("fitlog_prefs", Context.MODE_PRIVATE) }
    val dias = rutinaSemanal.keys.toList()

    // rememberSaveable: el día elegido se conserva al girar la pantalla (H6)
    var diaSeleccionado by rememberSaveable {
        mutableStateOf(if (indiceHoy() < 6) dias[indiceHoy()] else dias.first())
    }
    var cambios by remember { mutableStateOf(0) }
    var avisosActivos by remember { mutableStateOf(prefs.getBoolean("avisos", true)) }
    var mostrarNota by remember { mutableStateOf(!prefs.getBoolean("nota_salud", false)) }

    // Se vuelve a revisar cada vez que la app regresa al frente (H1)
    val reanudaciones = EstadoApp.reanudaciones
    val permisoActivo = remember(reanudaciones, cambios) { Notificaciones.permitidas(context) }

    val indiceDia = dias.indexOf(diaSeleccionado)
    val fecha = FitLogDb.fechaDelDia(indiceDia)
    val rutina = rutinaSemanal.getValue(diaSeleccionado)
    val total = rutina.ejercicios.size

    // Datos leídos de SQLite (se vuelven a leer cada vez que algo cambia)
    val completados = remember(fecha, cambios) { db.completados(fecha) }
    val hechos = rutina.ejercicios.count { it.nombre in completados }
    val semana = remember(cambios) {
        dias.mapIndexed { i, dia -> dia to db.contar(FitLogDb.fechaDelDia(i)) }
    }

    // Notificación con la rutina de HOY, una vez al día (o al prender los avisos)
    fun avisarRutinaDeHoy(forzar: Boolean) {
        val hoy = FitLogDb.fechaDelDia(indiceHoy())
        if (!forzar && prefs.getString("ultimo_aviso", "") == hoy) return
        val i = indiceHoy()
        if (i == 6) {
            Notificaciones.enviarDescanso(context)
        } else {
            val rutinaHoy = rutinaSemanal.getValue(dias[i])
            Notificaciones.enviarRutinaDelDia(context, rutinaHoy.tipo, rutinaHoy.ejercicios.size)
        }
        if (Notificaciones.permitidas(context)) {
            prefs.edit().putString("ultimo_aviso", hoy).apply()
        }
    }

    fun abrirAjustesNotificaciones() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.parse("package:" + context.packageName))
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido && avisosActivos) avisarRutinaDeHoy(forzar = false)
    }

    LaunchedEffect(Unit) {
        Notificaciones.crearCanal(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !Notificaciones.permitidas(context)
        ) {
            permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else if (avisosActivos) {
            avisarRutinaDeHoy(forzar = false)
        }
    }

    // Animaciones de la barra de progreso
    val progreso by animateFloatAsState(
        targetValue = if (total > 0) hechos.toFloat() / total else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "progreso"
    )
    val colorBarra by animateColorAsState(
        targetValue = if (hechos == total) Color(0xFF2DC75C) else MaterialTheme.colorScheme.primary,
        animationSpec = tween(durationMillis = 600),
        label = "colorBarra"
    )

    // Nota de salud: solo la primera vez que se abre la app
    if (mostrarNota) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Antes de empezar") },
            text = {
                Text(
                    "FitLog te ayuda a organizar tu rutina, pero no sustituye la opinión " +
                            "de un médico o entrenador. Si tienes alguna condición de salud, " +
                            "consulta a un profesional antes de iniciar un programa de ejercicio."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    prefs.edit().putBoolean("nota_salud", true).apply()
                    mostrarNota = false
                }) {
                    Text("Entendido")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FitLog", fontWeight = FontWeight.Bold) },
                actions = {
                    Text("Avisos", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = avisosActivos,
                        onCheckedChange = { activo ->
                            avisosActivos = activo
                            prefs.edit().putBoolean("avisos", activo).apply()
                            if (activo) avisarRutinaDeHoy(forzar = true)
                        }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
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
                dias.forEachIndexed { i, dia ->
                    FilterChip(
                        selected = dia == diaSeleccionado,
                        onClick = { diaSeleccionado = dia },
                        // Marca cuál es el día de hoy (H2)
                        label = { Text(if (i == indiceHoy()) "$dia · Hoy" else dia) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Aviso cuando los avisos están encendidos pero Android no da permiso (H1)
            if (avisosActivos && !permisoActivo) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3C4),
                        contentColor = Color(0xFF5C4300)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Las notificaciones de FitLog están desactivadas",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Actívalas para recibir el aviso de tu rutina y tus logros.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        TextButton(onClick = { abrirAjustesNotificaciones() }) {
                            Text("Activar notificaciones")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Aviso de descanso los domingos (H4)
            if (indiceHoy() == 6) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Text(
                        text = "Hoy es domingo: día de descanso. Puedes revisar tu semana o la rutina de mañana.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(
                text = rutina.tipo,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$hechos de $total ejercicios completados",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Barra de progreso animada
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progreso)
                        .background(colorBarra)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Historial semanal (datos guardados en SQLite)
            Text(
                text = "Tu semana",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            // Fechas de la semana: se reinicia cada lunes (H3)
            Text(
                text = FitLogDb.rangoSemana() + " · se reinicia cada lunes",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                semana.forEachIndexed { i, (dia, cuenta) ->
                    val totalDia = rutinaSemanal.getValue(dia).ejercicios.size
                    val completo = cuenta == totalDia
                    val colorTexto =
                        if (completo) Color(0xFF14532D) else MaterialTheme.colorScheme.onSurfaceVariant
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (completo) Color(0xFFC8F2D4)
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                width = if (i == indiceHoy()) 2.dp else 0.dp,
                                color = if (i == indiceHoy()) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = dia,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorTexto
                        )
                        Text(
                            text = "$cuenta/$totalDia",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorTexto
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(rutina.ejercicios) { ejercicio ->
                    val hecho = ejercicio.nombre in completados
                    TarjetaEjercicio(
                        ejercicio = ejercicio,
                        hecho = hecho,
                        onCambio = { marcado ->
                            db.marcar(fecha, ejercicio.nombre, marcado)
                            cambios++
                            if (marcado && db.contar(fecha) == total && avisosActivos) {
                                Notificaciones.enviarFelicitacion(context, rutina.tipo)
                            }
                        }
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
    // Animación: la tarjeta cambia de color poco a poco al completarse
    val colorTarjeta by animateColorAsState(
        targetValue = if (hecho) Color(0xFFC8F2D4) else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(durationMillis = 500),
        label = "colorTarjeta"
    )
    val colorTexto by animateColorAsState(
        targetValue = if (hecho) Color(0xFF14532D) else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 500),
        label = "colorTexto"
    )

    Card(
        // Toda la tarjeta marca o desmarca el ejercicio (H5)
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCambio(!hecho) },
        colors = CardDefaults.cardColors(
            containerColor = colorTarjeta,
            contentColor = colorTexto
        )
    ) {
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
fun PantallaInicioPreview() {
    FitLogTheme {
        PantallaInicio()
    }
}
