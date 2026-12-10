package com.rsmartin.fuelapp.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.rsmartin.fuelapp.Constants
import com.rsmartin.fuelapp.R
import com.rsmartin.fuelapp.db.OilStationDb
import com.rsmartin.fuelapp.model.OilStation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "MapViewModel"

class MapViewModel : ViewModel() {

    var oilStationLiveData: MutableLiveData<List<OilStation>> = MutableLiveData()
    var markerSelected: MutableLiveData<Marker> = MutableLiveData()

    fun updateOilStationList(oilStationList: List<OilStation>) {
        Log.d(Constants.FUEL_APP_LOG, "Update oilStationList")
        oilStationLiveData.postValue(oilStationList)
    }

    fun updateMarkerSelected(marker: Marker) {
        Log.d(Constants.FUEL_APP_LOG, "update marker selected")
        markerSelected.postValue(marker)
    }

    fun findMarkerByLatLng(latLng: LatLng, oilList: List<OilStation>): OilStation? {
        Log.d(Constants.FUEL_APP_LOG, "finding marker")
        for (item in oilList) {
            if (item.latitudeDouble == latLng.latitude && item.longitudeDouble == latLng.longitude) {
                Log.d(Constants.FUEL_APP_LOG, "Marker has been find")
                return item
            }
        }

        return null
    }

    fun mapperMarkerStations(name: String): Int {
        Log.d(Constants.FUEL_APP_LOG, "Mapping marker")
        return when {
            name.toUpperCase().contains("GALP") -> R.drawable.marker_galp
            name.toUpperCase().contains("BP") -> R.drawable.marker_bp
            name.toUpperCase().contains("CEPSA") -> R.drawable.marker_cepsa
            name.toUpperCase().contains("PLENOIL") -> R.drawable.marker_plenoil
            name.toUpperCase().contains("CAMPSA") -> R.drawable.marker_campsa
            name.toUpperCase().contains("PETRONOR") -> R.drawable.marker_petronor
            name.toUpperCase().contains("REPSOL") -> R.drawable.marker_repsol
            name.toUpperCase().contains("CARREFOUR") -> R.drawable.marker_carrefour
            name.toUpperCase().contains("SHELL") -> R.drawable.marker_shell
            name.toUpperCase().contains("EROSKI") -> R.drawable.marker_eroski
            name.toUpperCase().contains("ANDAMUR") -> R.drawable.marker_andamur
            name.toUpperCase().contains("BALLENOIL") -> R.drawable.marker_ballenoil
            name.toUpperCase().contains("ALCAMPO") -> R.drawable.marker_alcampo
            name.toUpperCase().contains("EUROCAM") -> R.drawable.marker_eurocam
            name.toUpperCase().contains("AVIA") -> R.drawable.marker_avia
            name.toUpperCase().contains("EASYGAS") -> R.drawable.marker_easygas
            name.toUpperCase().contains("SARAS") -> R.drawable.marker_saras
            else -> R.drawable.ic_marker
        }
    }

    fun getOilStationList(): LiveData<List<OilStation>> {
        return oilStationLiveData
    }

    fun getOilStationFromMarkerLatLng(): LiveData<Marker> {
        return markerSelected
    }

    fun getOilStationListFromDb(mContext: Context) {
        viewModelScope.launch {
            var datas: List<OilStation> = ArrayList<OilStation>()
            val result = withContext(Dispatchers.IO) {
                datas = OilStationDb.getDataBase(mContext).oilStationDao().load()
            }
            Log.d(Constants.FUEL_APP_LOG, "getOilList from DB-->${result.toString()}")
            updateOilStationList(datas)
        }
    }
}
