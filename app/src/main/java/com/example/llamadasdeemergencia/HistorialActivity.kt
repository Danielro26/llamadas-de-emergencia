package com.example.llamadasdeemergencia

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.CallLog
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.text.DateFormat
import java.util.*
import kotlin.collections.isNotEmpty
import kotlin.io.use

class HistorialActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var btnVolver: Button
    private val REQ_LOG = 200

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial)

        listView = findViewById(R.id.listView)
        btnVolver = findViewById(R.id.btnVolver)

        // Botón para volver a la pantalla anterior
        btnVolver.setOnClickListener { finish() }

        // Pedir permiso si no está concedido
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_CALL_LOG),
                REQ_LOG
            )
        } else {
            mostrarHistorial()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_LOG && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            mostrarHistorial()
        }
    }

    private fun mostrarHistorial() {
        val historial = mutableListOf<String>()
        val cursor = contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            null, null, null,
            CallLog.Calls.DATE + " DESC"
        )

        cursor?.use {
            val numberIndex = it.getColumnIndex(CallLog.Calls.NUMBER)
            val typeIndex = it.getColumnIndex(CallLog.Calls.TYPE)
            val dateIndex = it.getColumnIndex(CallLog.Calls.DATE)
            val durationIndex = it.getColumnIndex(CallLog.Calls.DURATION)

            var count = 0
            while (it.moveToNext() && count < 50) { // mostrar hasta 50
                val number = it.getString(numberIndex) ?: "Desconocido"
                val type = it.getInt(typeIndex)
                val date = DateFormat.getDateTimeInstance().format(Date(it.getLong(dateIndex)))
                val duration = it.getString(durationIndex) ?: "0"

                val tipo = when (type) {
                    CallLog.Calls.OUTGOING_TYPE -> "📤 Saliente"
                    CallLog.Calls.INCOMING_TYPE -> "📥 Entrante"
                    CallLog.Calls.MISSED_TYPE -> "❌ Perdida"
                    else -> "❓ Otro"
                }

                historial.add("📞 $number\n$tipo | $date | ⏱ ${duration}s")
                count++
            }
        }

        if (historial.isEmpty()) {
            historial.add("No hay historial de llamadas 📭")
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, historial)
        listView.adapter = adapter
    }
}
