package com.miempresa.apppromedio

import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private val listaPromedios = mutableListOf<Double>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etTeorias = listOf<EditText>(
            findViewById(R.id.etTeoria1),
            findViewById(R.id.etTeoria2),
            findViewById(R.id.etTeoria3),
            findViewById(R.id.etTeoria4)
        )

        val etLabs = listOf<EditText>(
            findViewById(R.id.etLab1),
            findViewById(R.id.etLab2),
            findViewById(R.id.etLab3),
            findViewById(R.id.etLab4),
            findViewById(R.id.etLab5),
            findViewById(R.id.etLab6),
            findViewById(R.id.etLab7),
            findViewById(R.id.etLab8)
        )

        val etSusti = findViewById<EditText>(R.id.etSusti)
        val btnCalcular = findViewById<Button>(R.id.btnCalcular)
        val btnRanking = findViewById<Button>(R.id.btnRanking)
        val tvResultado = findViewById<TextView>(R.id.tvResultado)
        val tvRanking = findViewById<TextView>(R.id.tvRanking)

        btnCalcular.setOnClickListener {
            try {
                val notasTeoria = etTeorias.map { it.text.toString().toDoubleOrNull() ?: 0.0 }
                if (notasTeoria.any { it < 0 || it > 20 }) {
                    Toast.makeText(this, "Notas de teoría fuera de rango (0-20)", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val promedioTeoria = notasTeoria.sortedDescending().take(3).average()

                val notasLab = etLabs.map { it.text.toString().toDoubleOrNull() ?: 0.0 }
                if (notasLab.any { it < 0 || it > 20 }) {
                    Toast.makeText(this, "Notas de laboratorio fuera de rango (0-20)", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val promedioLab = notasLab.average()

                // promedio final
                var promedioFinal = (promedioTeoria * 0.30) + (promedioLab * 0.70)

                // Validar examen sustitutorio
                val susti = etSusti.text.toString().toDoubleOrNull()
                if (promedioFinal < 10.5 && susti != null) {
                    // Buscar la nota más baja (de teoría o laboratorio)
                    val todasNotas = notasTeoria + notasLab
                    val notaMin = todasNotas.minOrNull() ?: 0.0

                    if (susti > notaMin) {
                        val nuevasNotas = todasNotas.toMutableList()
                        nuevasNotas[nuevasNotas.indexOf(notaMin)] = susti
                        val nuevoPromTeoria = nuevasNotas.take(4).sortedDescending().take(3).average()
                        val nuevoPromLab = nuevasNotas.drop(4).average()
                        promedioFinal = (nuevoPromTeoria * 0.30) + (nuevoPromLab * 0.70)
                    }
                }

                listaPromedios.add(promedioFinal)

                val estado = if (promedioFinal >= 10.5) "APROBADO" else "DESAPROBADO"
                tvResultado.text = "Promedio Final: %.2f - %s".format(promedioFinal, estado)

            } catch (e: Exception) {
                Toast.makeText(this, "Error: ingrese todas las notas correctamente", Toast.LENGTH_SHORT).show()
            }
        }

        btnRanking.setOnClickListener {
            if (listaPromedios.size < 3) {
                Toast.makeText(this, "Debe calcular mínimo 3 alumnos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val ranking = listaPromedios.sortedDescending()
                .mapIndexed { index, nota -> "${index + 1}. Promedio: %.2f".format(nota) }
                .joinToString("\n")

            tvRanking.text = "Ranking:\n$ranking"
        }
    }
}
