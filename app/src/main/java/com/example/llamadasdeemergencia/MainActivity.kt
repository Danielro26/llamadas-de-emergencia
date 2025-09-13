package com.example.llamadasdeemergencia

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONArray

class MainActivity : AppCompatActivity() {

    private val REQ_CALL = 100
    private val REQ_LOG = 200
    private var currentNumber: String? = null
    private val prefs by lazy { getSharedPreferences("grid_prefs", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Cargar o inicializar números de emergencia
        val numbers = loadNumbers().ifEmpty {
            listOf(
                "3011111111", "3022222222", "3033333333", "3044444444",
                "3055555555", "3066666666", "3077777777", "3088888888",
                "3099999999", "3100000000", "3111111111", "3122222222"
            ).also { saveNumbers(it) }
        }

        // IDs de todos los ImageButtons de emergencia
        val emergencyButtonIds = listOf(
            R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8,
            R.id.btn9, R.id.btn10, R.id.btn11, R.id.btn12
        )

        // Configurar todos los ImageButtons
        emergencyButtonIds.forEachIndexed { index, btnId ->
            findViewById<ImageButton>(btnId).apply {
                contentDescription = "Llamar al ${numbers[index]}"
                setOnClickListener {
                    Toast.makeText(this@MainActivity, "Llamando al ${numbers[index]}", Toast.LENGTH_SHORT).show()
                    callNumber(numbers[index])
                }
            }
        }

        // Botón historial (Button)
        findViewById<Button>(R.id.btnHistorial).setOnClickListener {
            startActivity(Intent(this, HistorialActivity::class.java))
        }

        // Solicitar permisos de lectura de llamadas si no están otorgados
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_CALL_LOG),
                REQ_LOG
            )
        }
    }

    private fun saveNumbers(nums: List<String>) {
        val json = JSONArray(nums).toString()
        prefs.edit().putString("numbers", json).apply()
    }

    private fun loadNumbers(): List<String> {
        val json = prefs.getString("numbers", "[]") ?: "[]"
        val arr = JSONArray(json)
        return List(arr.length()) { i -> arr.getString(i) }
    }

    private fun callNumber(number: String) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            currentNumber = number
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CALL_PHONE),
                REQ_CALL
            )
        } else {
            try {
                startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:$number")))
            } catch (e: Exception) {
                Toast.makeText(this, "Error al intentar llamar", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
