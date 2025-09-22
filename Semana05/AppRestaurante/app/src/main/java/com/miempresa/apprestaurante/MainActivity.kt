package com.miempresa.apprestaurante

import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etMonto = findViewById<EditText>(R.id.etMonto)
        val etPersonas = findViewById<EditText>(R.id.etPersonas)
        val rgPropina = findViewById<RadioGroup>(R.id.rgPropina)
        val btnCalcular = findViewById<Button>(R.id.btnCalcular)
        val tvResultado = findViewById<TextView>(R.id.tvResultado)

        btnCalcular.setOnClickListener {
            try {
                val monto = etMonto.text.toString().toDouble()
                val personas = etPersonas.text.toString().toInt()

                val selectedId = rgPropina.checkedRadioButtonId
                if (selectedId == -1) {
                    Toast.makeText(this, "Selecciona un porcentaje de propina", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val rbSeleccionado = findViewById<RadioButton>(selectedId)
                val porcentajeTexto = rbSeleccionado.text.toString().replace("%", "")
                val porcentaje = porcentajeTexto.toInt()

                val propina = monto * porcentaje / 100.0
                val total = monto + propina
                val porPersona = total / personas

                val resultado = """
                    Propina: S/. ${"%.2f".format(propina)}
                    Total a pagar: S/. ${"%.2f".format(total)}
                    Por persona: S/. ${"%.2f".format(porPersona)}
                """.trimIndent()

                tvResultado.text = resultado

            } catch (e: Exception) {
                Toast.makeText(this, "Por favor ingresa valores válidos", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
