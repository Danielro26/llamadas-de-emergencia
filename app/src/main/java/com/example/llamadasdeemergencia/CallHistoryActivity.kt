package com.example.llamadasdeemergencia

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.CallLog
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.collections.isNotEmpty
import kotlin.io.use

class CallHistoryActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CallHistoryAdapter
    private val callList = mutableListOf<CallItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_call_history)

        recyclerView = findViewById(R.id.rvCallHistory)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = CallHistoryAdapter(callList)
        recyclerView.adapter = adapter

        // Pedir permisos antes de leer llamadas
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_CALL_LOG), 100)
        } else {
            loadCallHistory()
        }
    }

    private fun loadCallHistory() {
        val cursor = contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            null,
            null,
            null,
            CallLog.Calls.DATE + " DESC"
        )

        cursor?.use {
            val numberCol = it.getColumnIndex(CallLog.Calls.NUMBER)
            val typeCol = it.getColumnIndex(CallLog.Calls.TYPE)
            val dateCol = it.getColumnIndex(CallLog.Calls.DATE)
            val durationCol = it.getColumnIndex(CallLog.Calls.DURATION)

            while (it.moveToNext()) {
                val number = it.getString(numberCol)
                val typeInt = it.getInt(typeCol)
                val date = it.getLong(dateCol)
                val duration = it.getInt(durationCol)

                val type = when (typeInt) {
                    CallLog.Calls.INCOMING_TYPE -> "Entrante"
                    CallLog.Calls.OUTGOING_TYPE -> "Saliente"
                    CallLog.Calls.MISSED_TYPE -> "Perdida"
                    else -> "Desconocido"
                }

                callList.add(CallItem(number, type, date, duration))
            }
        }

        adapter.notifyDataSetChanged()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            loadCallHistory()
        } else {
            Toast.makeText(this, "Permiso denegado para leer llamadas", Toast.LENGTH_SHORT).show()
        }
    }
}
