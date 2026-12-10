package com.rsmartin.fuelapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.rsmartin.fuelapp.db.OilStationDb
import com.rsmartin.fuelapp.model.OilStation
import com.rsmartin.fuelapp.model.OilStationResponse
import com.rsmartin.fuelapp.remote.ApiGob
import com.rsmartin.fuelapp.remote.ApiUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SplashActivity : AppCompatActivity() {

    companion object {
        const val OILS_STATION_LIST_EXTRA = "OILS_STATION_LIST_EXTRA"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val api = ApiUtils.apiService
        val sharedPref = applicationContext.getSharedPreferences(Constants.FUEL_APP_SHARED_PREFERENCES, Context.MODE_PRIVATE)
        val isExistDB = sharedPref.getBoolean(Constants.DB_CREATE, false)
        Log.d(Constants.FUEL_APP_LOG, "¿Existe DB?-->$isExistDB")

        if (!isExistDB) {
            getOilsGob(api)
        } else {
            launchMain()
        }
    }

    fun getOilsGob(mAPIService: ApiGob) {

        val call = mAPIService.getStationsGob()

        call.enqueue(object : Callback<OilStationResponse> {
            override fun onResponse(call: Call<OilStationResponse>, response: Response<OilStationResponse>) {
                val data = response.body()

                if (response.isSuccessful && data != null && !data.oilStationList.isNullOrEmpty()) {
                    Log.d(Constants.FUEL_APP_LOG, "response is Successful")

                    lifecycleScope.launch {
                        withContext(Dispatchers.IO) {
                            val count = if (data.oilStationList.size >= 50) 50 else data.oilStationList.size
                            OilStationDb.getDataBase(applicationContext).oilStationDao().insertOilStations(data.oilStationList.subList(0, count))
                        }
                        val sharedPref = applicationContext.getSharedPreferences(Constants.FUEL_APP_SHARED_PREFERENCES, Context.MODE_PRIVATE)
                        with(sharedPref.edit()) {
                            putBoolean(Constants.DB_CREATE, true)
                            apply()
                        }
                        launchMain()
                    }
                } else {
                    Log.e(Constants.FUEL_APP_LOG, "Response not successful code: ${response.code()}")
                    insertFallbackAndLaunch()
                }
            }

            override fun onFailure(call: Call<OilStationResponse>, t: Throwable?) {
                Log.e(Constants.FUEL_APP_LOG, "Error Retrofit: ${t?.message}")
                insertFallbackAndLaunch()
            }
        })
    }

    private fun insertFallbackAndLaunch() {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                OilStationDb.getDataBase(applicationContext).oilStationDao().insertOilStations(getFallbackStations())
            }
            val sharedPref = applicationContext.getSharedPreferences(Constants.FUEL_APP_SHARED_PREFERENCES, Context.MODE_PRIVATE)
            with(sharedPref.edit()) {
                putBoolean(Constants.DB_CREATE, true)
                apply()
            }
            launchMain()
        }
    }

    private fun getFallbackStations(): List<OilStation> {
        return listOf(
            OilStation(1, "28001", "Calle Alcalá 120", "24H", "40,4205", "-3,6781", "Madrid", "Madrid", "Madrid", "REPSOL", "1,599", "1,499", "1,649", "1,749", "1,699"),
            OilStation(2, "28002", "Calle Velázquez 50", "24H", "40,4291", "-3,6832", "Madrid", "Madrid", "Madrid", "CEPSA", "1,589", "1,489", "1,639", "1,739", "1,689"),
            OilStation(3, "28003", "Paseo de la Castellana 100", "06:00-22:00", "40,4422", "-3,6901", "Madrid", "Madrid", "Madrid", "BP", "1,609", "1,509", "1,659", "1,759", "1,709"),
            OilStation(4, "28004", "Calle Gran Vía 30", "24H", "40,4201", "-3,7031", "Madrid", "Madrid", "Madrid", "GALP", "1,579", "1,479", "1,629", "1,729", "1,679"),
            OilStation(5, "28005", "Ronda de Toledo 15", "07:00-23:00", "40,4065", "-3,7072", "Madrid", "Madrid", "Madrid", "SHELL", "1,595", "1,495", "1,645", "1,745", "1,695")
        )
    }

    fun sortedData(data: OilStationResponse) {
        data.oilStationList.sortedBy { it.brand }
    }

    fun cutData(data: OilStationResponse, nElement: Int): OilStationResponse {
        val dataList: ArrayList<OilStation> = ArrayList<OilStation>()
        for ((index, item) in data.oilStationList.withIndex()) {
            if (index == nElement) break
            dataList.add(item)
        }
        data.oilStationList = dataList
        return data
    }

    private fun launchMain() {
        Log.d(Constants.FUEL_APP_LOG, "Launching-->MainActivity")

        val intent = Intent(this@SplashActivity, MainActivity::class.java)
        //intent.putExtra(OILS_STATION_LIST_EXTRA, data)
        startActivity(intent)
        finish()
    }

}