package com.sp.transitescape

import android.Manifest
import android.content.Context
import android.location.Location
import android.util.Log
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Serviço para integração com APIs de trânsito e rotas
 * Para produção, obtenha uma API Key do Google Cloud Platform
 */
class TrafficRouteService {

    companion object {
        private const val TAG = "TrafficRouteService"
        // Substitua pela sua API Key do Google Cloud
        private const val GOOGLE_DIRECTIONS_API_KEY = "SUA_API_KEY_AQUI"
        private const val BASE_URL = "https://maps.googleapis.com/"
    }

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val googleDirectionsApi: GoogleDirectionsApi = retrofit.create(GoogleDirectionsApi::class.java)

    /**
     * Interface para a API do Google Directions
     */
    interface GoogleDirectionsApi {
        @GET("maps/api/directions/json")
        suspend fun getDirections(
            @Query("origin") origin: String,
            @Query("destination") destination: String,
            @Query("mode") mode: String = "driving",
            @Query("alternatives") alternatives: Boolean = true,
            @Query("avoid") avoid: String = "tolls",
            @Query("key") apiKey: String = GOOGLE_DIRECTIONS_API_KEY
        ): DirectionsResponse
    }

    /**
     * Obter rotas alternativas evitando trânsito
     */
    suspend fun getAlternativeRoutes(
        origin: LatLng,
        destination: LatLng
    ): Result<List<LatLng>> = withContext(Dispatchers.IO) {
        try {
            val response = googleDirectionsApi.getDirections(
                origin = "${origin.latitude},${origin.longitude}",
                destination = "${destination.latitude},${destination.longitude}",
                alternatives = true,
                avoid = "tolls|highways" // Evita pedágios e rodovias congestionadas
            )

            if (response.status == "OK" && response.routes.isNotEmpty()) {
                // Pega a primeira rota alternativa
                val route = response.routes[0]
                val steps = route.legs.flatMap { it.steps }
                val polyLine = steps.mapNotNull { step ->
                    decodePolyline(step.polyline.points)
                }.flatten()

                Result.success(polyLine)
            } else {
                Result.failure(Exception("Não foi possível obter rotas: ${response.status}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao buscar rotas", e)
            Result.failure(e)
        }
    }

    /**
     * Decodificar polyline codificado do Google Maps
     */
    private fun decodePolyline(encoded: String): List<LatLng> {
        val poly = ArrayList<LatLng>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0

        while (index < len) {
            var b: Int
            var shift = 0
            var result = 0
            do {
                b = encoded[index++].code - 63
                result = result or (b and 0x1f shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlat = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lat += dlat

            shift = 0
            result = 0
            do {
                b = encoded[index++].code - 63
                result = result or (b and 0x1f shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlng = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lng += dlng

            poly.add(LatLng(lat / 1E5, lng / 1E5))
        }

        return poly
    }

    /**
     * Verificar nível de trânsito em uma região
     * Em produção, use Google Traffic Layer ou APIs de trânsito em tempo real
     */
    fun getTrafficLevel(context: Context, location: LatLng): TrafficLevel {
        // Simulação - em produção, integre com API de trânsito em tempo real
        // Como Waze API, TomTom Traffic API, ou HERE Traffic API
        return TrafficLevel.MODERATE
    }

    enum class TrafficLevel {
        LOW,      // Trânsito livre
        MODERATE, // Trânsito moderado
        HEAVY,    // Trânsito intenso
        STATIONARY // Trânsito parado
    }
}

/**
 * Classes de resposta da API do Google Directions
 */
data class DirectionsResponse(
    val status: String,
    val routes: List<Route>
)

data class Route(
    val legs: List<Leg>,
    val overview_polyline: Polyline
)

data class Leg(
    val steps: List<Step>,
    val distance: Distance,
    val duration: Duration
)

data class Step(
    val polyline: Polyline,
    val distance: Distance,
    val duration: Duration,
    val html_instructions: String
)

data class Polyline(
    val points: String
)

data class Distance(
    val text: String,
    val value: Int
)

data class Duration(
    val text: String,
    val value: Int
)
