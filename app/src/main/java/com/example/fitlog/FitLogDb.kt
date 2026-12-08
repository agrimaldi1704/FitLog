package com.example.fitlog

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Base de datos local de FitLog: guarda qué ejercicios se completaron en cada fecha
class FitLogDb(context: Context) : SQLiteOpenHelper(context, "fitlog.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE avance (" +
                    "fecha TEXT NOT NULL, " +
                    "ejercicio TEXT NOT NULL, " +
                    "PRIMARY KEY (fecha, ejercicio))"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS avance")
        onCreate(db)
    }

    // Guarda o borra un ejercicio completado
    fun marcar(fecha: String, ejercicio: String, hecho: Boolean) {
        val db = writableDatabase
        if (hecho) {
            val valores = ContentValues().apply {
                put("fecha", fecha)
                put("ejercicio", ejercicio)
            }
            db.insertWithOnConflict("avance", null, valores, SQLiteDatabase.CONFLICT_IGNORE)
        } else {
            db.delete("avance", "fecha = ? AND ejercicio = ?", arrayOf(fecha, ejercicio))
        }
    }

    // Ejercicios completados en una fecha
    fun completados(fecha: String): Set<String> {
        val resultado = mutableSetOf<String>()
        readableDatabase.rawQuery(
            "SELECT ejercicio FROM avance WHERE fecha = ?",
            arrayOf(fecha)
        ).use { cursor ->
            while (cursor.moveToNext()) {
                resultado.add(cursor.getString(0))
            }
        }
        return resultado
    }

    // Cuántos ejercicios se completaron en una fecha
    fun contar(fecha: String): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM avance WHERE fecha = ?",
            arrayOf(fecha)
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    companion object {
        // Fecha (yyyy-MM-dd) del día indicado en la semana actual. 0 = lunes ... 6 = domingo
        fun fechaDelDia(indiceDia: Int): String {
            val cal = Calendar.getInstance()
            val desdeLunes = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
            cal.add(Calendar.DAY_OF_MONTH, indiceDia - desdeLunes)
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        }

        // Texto como "Del 7 al 12 de dic" para la semana actual (lunes a sábado)
        fun rangoSemana(): String {
            val formato = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val lunes = Calendar.getInstance().apply { time = formato.parse(fechaDelDia(0))!! }
            val sabado = Calendar.getInstance().apply { time = formato.parse(fechaDelDia(5))!! }
            val mes = SimpleDateFormat("MMM", Locale("es", "MX"))
            val diaL = lunes.get(Calendar.DAY_OF_MONTH)
            val diaS = sabado.get(Calendar.DAY_OF_MONTH)
            return if (lunes.get(Calendar.MONTH) == sabado.get(Calendar.MONTH)) {
                "Del $diaL al $diaS de ${mes.format(sabado.time).trimEnd('.')}"
            } else {
                "Del $diaL de ${mes.format(lunes.time).trimEnd('.')} al $diaS de ${mes.format(sabado.time).trimEnd('.')}"
            }
        }
    }
}
