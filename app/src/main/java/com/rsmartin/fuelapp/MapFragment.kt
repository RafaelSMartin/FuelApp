package com.rsmartin.fuelapp

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.rsmartin.fuelapp.model.OilStation
import com.rsmartin.fuelapp.model.OilStationResponse
import com.rsmartin.fuelapp.viewmodel.MapViewModel

private const val TAG = "MapFragment"

class MapFragment : Fragment(), OnMapReadyCallback, GoogleMap.OnMarkerClickListener {

    companion object {
        fun newInstance(arg: OilStationResponse) =
                MapFragment().apply {
                    arguments = Bundle().apply {
                        putSerializable(Constants.OILS_STATION_LIST_EXTRA, arg)
                    }
                }

        fun newInstance(): MapFragment {
            return MapFragment()
        }
    }

    private lateinit var viewModel: MapViewModel
    private lateinit var mGoogleMap: GoogleMap
    private var mMarker: Marker? = null
    private lateinit var mContext: Context
    private lateinit var oilListAux: List<OilStation>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //getExtras()
        viewModel = ViewModelProvider(this).get(MapViewModel::class.java)

        mContext = requireContext()

        initOilStationListObserver()
        initMarkerSelectedObserver()
    }

    private fun getExtras() {
        arguments?.let {
//            data = it.getSerializable(OILS_STATION_LIST_EXTRA) as OilStationResponse
        }
    }

    private fun initOilStationListObserver() {
        viewModel.getOilStationList().observe(this@MapFragment, {
            if (it != null) {
                drawMarkers(mGoogleMap, it)
            }
        })
    }

    private fun initMarkerSelectedObserver() {
        viewModel.getOilStationFromMarkerLatLng().observe(this@MapFragment, {
            if (it != null) {
                val oilStationSelected = viewModel.findMarkerByLatLng(it.position, oilListAux)
                //lanzar un detalle
            }
        })
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_map, container, false)
        val mapFragment = childFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment?
        mapFragment?.getMapAsync(this)

        return view
    }

    @SuppressLint("MissingPermission")
    override fun onMapReady(googleMap: GoogleMap) {
        Log.d(Constants.FUEL_APP_LOG, "Map ready")
        mGoogleMap = googleMap
        mGoogleMap.uiSettings.isCompassEnabled
        mGoogleMap.uiSettings.isZoomControlsEnabled = true
        //mGoogleMap.isMyLocationEnabled = true
        mGoogleMap.setOnMarkerClickListener(this)

        viewModel.getOilStationListFromDb(mContext)
    }

    private fun drawMarkers(googleMap: GoogleMap, oilList: List<OilStation>) {
        Log.d(Constants.FUEL_APP_LOG, "DrawingMarkers")

        for (item in oilList) {
            val mLatLng = LatLng(item.latitudeDouble, item.longitudeDouble)
            val resource = viewModel.mapperMarkerStations(item.brand)

            mMarker = googleMap.addMarker(MarkerOptions()
                    .position(mLatLng)
                    .title(item.brand)
                    .snippet("${item.address} - Gasolina 95: ${item.gasoline95 ?: "N/A"}€")
                    .icon(BitmapDescriptorFactory.fromResource(resource))
            )
        }
        if (oilList.isNotEmpty()) {
            val first = oilList[0]
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(first.latitudeDouble, first.longitudeDouble), 12f))
        }
        Log.d(Constants.FUEL_APP_LOG, "Markers has been draw")

    }

    override fun onMarkerClick(marker: Marker): Boolean {
        viewModel.updateMarkerSelected(marker)

        return false
    }

    fun moveCameraMap(map: GoogleMap, latLng: LatLng) {
        map.moveCamera(CameraUpdateFactory.newLatLng(latLng))
    }

    fun moveCameraMap(map: GoogleMap, lat: Double, lon: Double) {
        map.moveCamera(CameraUpdateFactory.newLatLng(LatLng(lat, lon)))
    }

}