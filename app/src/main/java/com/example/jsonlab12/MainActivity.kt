package com.example.jsonlab12

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private val flightsList = mutableListOf<Flight>()
    private lateinit var adapter: FlightAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rvFlights = findViewById<RecyclerView>(R.id.rvFlights)
        val tvStats = findViewById<TextView>(R.id.tvStats)
        val etMinPrice = findViewById<EditText>(R.id.etMinPrice)
        val btnFilter = findViewById<Button>(R.id.btnFilter)
        val btnSort = findViewById<Button>(R.id.btnSort)

        val etCode = findViewById<EditText>(R.id.etCode)
        val etPrice = findViewById<EditText>(R.id.etPrice)
        val etFrom = findViewById<EditText>(R.id.etFrom)
        val etTo = findViewById<EditText>(R.id.etTo)
        val btnAdd = findViewById<Button>(R.id.btnAdd)

        adapter = FlightAdapter(flightsList)
        rvFlights.layoutManager = LinearLayoutManager(this)
        rvFlights.adapter = adapter

        try {
            val jsonText = resources.openRawResource(R.raw.data)
                .bufferedReader()
                .use { it.readText() }
            val parsed = FlightJsonParser.parse(jsonText)
            if (parsed != null) {
                flightsList.addAll(parsed.flights)
                adapter.updateList(flightsList)
                updateCalculations(tvStats)
            }
        } catch (e: Exception) {
            tvStats.text = "Ошибка чтения JSON: ${e.message}"
        }

        btnFilter.setOnClickListener {
            val minPrice = etMinPrice.text.toString().toIntOrNull()
            if (minPrice == null) {
                etMinPrice.error = "Введите число"
                return@setOnClickListener
            }
            val filtered = flightsList.filter { it.price > minPrice }
            adapter.updateList(filtered)
        }

        btnSort.setOnClickListener {
            val sorted = flightsList.sortedByDescending { it.price }
            adapter.updateList(sorted)
        }

        btnAdd.setOnClickListener {
            val code = etCode.text.toString().trim()
            val price = etPrice.text.toString().toIntOrNull()
            val from = etFrom.text.toString().trim()
            val to = etTo.text.toString().trim()

            if (code.isEmpty() || price == null || from.isEmpty() || to.isEmpty()) {
                tvStats.text = "Заполните все поля для добавления рейса"
                return@setOnClickListener
            }

            val newFlight = Flight(
                id = (flightsList.maxOfOrNull { it.id } ?: 0) + 1,
                code = code,
                price = price,
                direct = true,
                route = Route(from, to),
                services = listOf("багаж")
            )
            flightsList.add(newFlight)
            adapter.updateList(flightsList)

            val updatedJson = FlightJsonParser.toJson(flightsList)
            Log.d("JSON_LAB", updatedJson)
            updateCalculations(tvStats, updatedJson)
        }
    }

    private fun updateCalculations(tvStats: TextView, jsonOutput: String = "") {
        val minFlight = flightsList.minByOrNull { it.price }
        val minInfo = if (minFlight != null) {
            "Мин. цена: ${minFlight.price} ₽ (${minFlight.code})"
        } else "Список пуст"

        val grouped = flightsList.groupBy { it.direct }
        val directCount = grouped[true]?.size ?: 0
        val transitCount = grouped[false]?.size ?: 0
        val groupInfo = "Прямых: $directCount, с пересадкой: $transitCount"

        tvStats.text = buildString {
            appendLine(minInfo)
            appendLine(groupInfo)
            if (jsonOutput.isNotEmpty()) {
                appendLine("\nJSON:\n$jsonOutput")
            }
        }
    }
}
