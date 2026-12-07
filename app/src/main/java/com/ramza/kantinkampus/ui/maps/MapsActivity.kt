package com.ramza.kantinkampus.ui.maps

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.adapter.OutletAdapter
import com.ramza.kantinkampus.data.model.Outlet
import com.ramza.kantinkampus.databinding.ActivityMapsBinding
import com.ramza.kantinkampus.utils.InsetUtils
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.utils.SeedData
import com.ramza.kantinkampus.viewmodel.OutletViewModel

class MapsActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMapsBinding
    private val outletViewModel: OutletViewModel by viewModels()

    private var googleMap: GoogleMap? = null
    private var outletsList: List<Outlet> = SeedData.outlets

    private val requestLocationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
            val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

            if (fineLocationGranted || coarseLocationGranted) {
                enableMyLocation()
            } else {
                Toast.makeText(this, "Izin lokasi dilewati. Peta tetap menampilkan stan kantin.", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetUtils.applySystemBarsPadding(binding.root, applyTop = true, applyBottom = true)

        setupToolbar()
        setupRecyclerView()
        initializeMap()
        observeViewModel()

        outletViewModel.loadOutlets()
    }

    private fun setupToolbar() {
        binding.btnBackMaps.setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        binding.rvMapOutlets.adapter = OutletAdapter(outletsList) { outlet ->
            openDirections(outlet)
        }
    }

    private fun initializeMap() {
        try {
            val mapFragment = supportFragmentManager
                .findFragmentById(R.id.mapFragment) as? SupportMapFragment
            mapFragment?.getMapAsync(this)
        } catch (e: Exception) {
            binding.layoutMapFallback.visibility = View.VISIBLE
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap?.uiSettings?.isZoomControlsEnabled = true
        googleMap?.uiSettings?.isCompassEnabled = true

        checkLocationPermission()
        displayCanteenMarkers()
    }

    private fun checkLocationPermission() {
        val fineLocation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarseLocation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)

        if (fineLocation == PackageManager.PERMISSION_GRANTED || coarseLocation == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation()
        } else {
            requestLocationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun enableMyLocation() {
        try {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                googleMap?.isMyLocationEnabled = true
            }
        } catch (_: SecurityException) {}
    }

    private fun displayCanteenMarkers() {
        googleMap?.let { map ->
            map.clear()
            if (outletsList.isNotEmpty()) {
                for (outlet in outletsList) {
                    val pos = LatLng(outlet.latitude, outlet.longitude)
                    map.addMarker(
                        MarkerOptions()
                            .position(pos)
                            .title(outlet.name)
                            .snippet("${outlet.openingHours} - ${outlet.address}")
                            .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
                    )
                }

                val firstPos = LatLng(outletsList[0].latitude, outletsList[0].longitude)
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(firstPos, 16f))
            }
        }
    }

    private fun openDirections(outlet: Outlet) {
        try {
            // Open Navigation Intent
            val uri = Uri.parse("geo:${outlet.latitude},${outlet.longitude}?q=${outlet.latitude},${outlet.longitude}(${Uri.encode(outlet.name)})")
            val mapIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage("com.google.android.apps.maps")
            }

            if (mapIntent.resolveActivity(packageManager) != null) {
                startActivity(mapIntent)
            } else {
                // General browser map fallback
                val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${outlet.latitude},${outlet.longitude}")
                startActivity(Intent(Intent.ACTION_VIEW, webUri))
            }
        } catch (_: Exception) {
            Toast.makeText(this, getString(R.string.error_open_maps_failed), Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        outletViewModel.outletsState.observe(this) { res ->
            when (res) {
                is Resource.Success -> {
                    if (!res.data.isNullOrEmpty()) {
                        outletsList = res.data
                        binding.rvMapOutlets.adapter = OutletAdapter(outletsList) { outlet ->
                            openDirections(outlet)
                        }
                        displayCanteenMarkers()
                    }
                }
                is Resource.Error -> {
                    Toast.makeText(
                        this,
                        res.message ?: getString(R.string.error_load_outlets_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                }
                else -> {}
            }
        }
    }
}
