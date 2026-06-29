package com.sp.transitescape

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.sp.transitescape.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMainBinding
    private lateinit var mMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    
    private val LOCATION_PERMISSION_REQUEST_CODE = 1001
    
    // Coordenadas padrão de São Paulo
    private val saoPauloCoords = LatLng(-23.5505, -46.6333)
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Configurar o mapa
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // Botão para encontrar rota alternativa
        binding.btnFindRoute.setOnClickListener {
            findAlternativeRoute()
        }

        // Botão para usar localização atual
        binding.btnCurrentLocation.setOnClickListener {
            getCurrentLocation()
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        
        // Configurar tipo de mapa
        mMap.mapType = GoogleMap.MAP_TYPE_NORMAL
        
        // Mover câmera para São Paulo
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(saoPauloCoords, 12f))
        
        // Habilitar botão de localização
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
            == PackageManager.PERMISSION_GRANTED) {
            mMap.isMyLocationEnabled = true
        } else {
            requestLocationPermission()
        }
        
        // Configurar clique no mapa para definir destino
        mMap.setOnMapLongClickListener { latLng ->
            addMarker(latLng, "Destino")
            binding.etDestination.setText("${latLng.latitude}, ${latLng.longitude}")
        }
    }

    private fun requestLocationPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
            LOCATION_PERMISSION_REQUEST_CODE
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                    == PackageManager.PERMISSION_GRANTED) {
                    mMap.isMyLocationEnabled = true
                }
            } else {
                Toast.makeText(this, "Permissão de localização necessária", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) {
            requestLocationPermission()
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                location?.let {
                    val currentLatLng = LatLng(it.latitude, it.longitude)
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
                    addMarker(currentLatLng, "Sua Localização")
                }
            }
    }

    private fun findAlternativeRoute() {
        val destinationText = binding.etDestination.text.toString()
        
        if (destinationText.isEmpty()) {
            Snackbar.make(binding.root, "Digite um destino ou toque no mapa", Snackbar.LENGTH_LONG).show()
            return
        }

        lifecycleScope.launch {
            try {
                // Simular busca de rota (em produção, use Google Directions API)
                showLoading(true)
                
                // Aqui você integraria com a API do Google Directions
                // Para demonstração, vamos desenhar uma rota simulada
                drawSimulatedRoute()
                
                showLoading(false)
                Snackbar.make(binding.root, "Rota alternativa encontrada!", Snackbar.LENGTH_LONG).show()
            } catch (e: Exception) {
                showLoading(false)
                Snackbar.make(binding.root, "Erro ao buscar rota: ${e.message}", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun drawSimulatedRoute() {
        // Rota simulada evitando trânsito em São Paulo
        // Em produção, use Directions API para obter rotas reais
        
        val routePoints = listOf(
            LatLng(-23.5505, -46.6333), // Centro SP
            LatLng(-23.5615, -46.6570), // Av. Rebouças
            LatLng(-23.5745, -46.6890), // Av. Francisco Morato
            LatLng(-23.5850, -46.7100),  // Zona Oeste
            LatLng(-23.5920, -46.7250)   // Destino final
        )

        // Desenhar polyline no mapa
        val polylineOptions = PolylineOptions()
            .addAll(routePoints)
            .width(12f)
            .color(ContextCompat.getColor(this, R.color.route_color))
            .jointType(PolylineOptions.JOINT_ROUND)

        mMap.addPolyline(polylineOptions)

        // Adicionar marcadores
        routePoints.firstOrNull()?.let { start ->
            addMarker(start, "Início")
        }
        routePoints.lastOrNull()?.let { end ->
            addMarker(end, "Destino")
        }

        // Ajustar zoom para mostrar toda a rota
        if (routePoints.size >= 2) {
            val builder = com.google.android.gms.maps.model.LatLngBounds.Builder()
            routePoints.forEach { builder.include(it) }
            val bounds = builder.build()
            val padding = 100 // pixels
            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
        }
    }

    private fun addMarker(latLng: LatLng, title: String) {
        mMap.addMarker(
            MarkerOptions()
                .position(latLng)
                .title(title)
        )
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnFindRoute.isEnabled = !show
    }
}
