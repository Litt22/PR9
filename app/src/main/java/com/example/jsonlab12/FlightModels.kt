package com.example.jsonlab12

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class Route(
    val from: String,
    val to: String
)

data class Flight(
    val id: Int,
    val code: String,
    val price: Int,
    val direct: Boolean,
    val route: Route,
    val services: List<String>
)

data class FlightResponse(
    val flights: List<Flight>,
    val total: Int
)

object FlightJsonParser {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(FlightResponse::class.java).indent("  ")

    fun parse(jsonText: String): FlightResponse? {
        return adapter.fromJson(jsonText)
    }

    fun toJson(flights: List<Flight>): String {
        val response = FlightResponse(flights = flights, total = flights.size)
        return adapter.toJson(response)
    }
}
