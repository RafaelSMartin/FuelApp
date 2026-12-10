package com.rsmartin.fuelapp

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.rsmartin.fuelapp.model.OilStationResponse

class MainActivity : AppCompatActivity() {
    private val TAG = "MainActivity"

    //private lateinit var data: OilStationResponse

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_maps)

        configToolbar()

        //getExtras()

        initMap()
    }

    private fun configToolbar(){
        setSupportActionBar(findViewById(R.id.toolbarMain))
        supportActionBar?.setDisplayHomeAsUpEnabled(false)
        supportActionBar?.title = "mi titulo"
        supportActionBar?.subtitle = "subtitle"
        supportActionBar?.setIcon(R.drawable.ic_logo_fuelapp_white)
    }

    private fun getExtras() {
        //data = intent.getSerializableExtra(SplashActivity.OILS_STATION_LIST_EXTRA) as OilStationResponse
    }

    private fun initMap() {
        Log.d(Constants.FUEL_APP_LOG, "Launching-->MapFragment")
        supportFragmentManager
                .beginTransaction()
                .replace(R.id.frameMainActivity, MapFragment.newInstance())
                .commit()
    }

}