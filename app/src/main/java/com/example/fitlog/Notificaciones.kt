package com.example.fitlog

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object Notificaciones {

    private const val CANAL_ID = "fitlog_rutina"

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_ID,
                "Rutina diaria",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Recordatorios y logros de FitLog"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(canal)
        }
    }

    fun permitidas(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    @SuppressLint("MissingPermission")
    private fun publicar(context: Context, id: Int, titulo: String, mensaje: String) {
        if (!permitidas(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val abrirApp = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_stat_fitlog)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(abrirApp)
            .setAutoCancel(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        try {
            NotificationManagerCompat.from(context).notify(id, notificacion)
        } catch (e: SecurityException) {
            // Si el usuario quitó el permiso, simplemente no se muestra
        }
    }

    fun enviarRutinaDelDia(context: Context, tipo: String, total: Int) {
        publicar(
            context,
            201,
            "Hoy toca: $tipo",
            "Tienes $total ejercicios en tu rutina de hoy. ¡Tú puedes!"
        )
    }

    fun enviarDescanso(context: Context) {
        publicar(
            context,
            201,
            "Hoy es día de descanso",
            "Recupera energía. Mañana seguimos con tu rutina."
        )
    }

    fun enviarFelicitacion(context: Context, tipo: String) {
        publicar(
            context,
            202,
            "¡Rutina completa!",
            "Terminaste tu entrenamiento de $tipo. Buen trabajo: descansa e hidrátate."
        )
    }
}
