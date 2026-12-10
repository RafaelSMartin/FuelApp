package com.rsmartin.fuelapp.db

import android.util.Log
import android.util.SparseIntArray
import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rsmartin.fuelapp.model.OilStation
import java.util.*

@Dao
interface OilStationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(vararg oilStation: OilStation)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOilStations(oilStation: List<OilStation>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun createOilStationIfNoExist(oilStation: OilStation): Long

    fun loadOrderedById(ids: List<Int>): LiveData<List<OilStation>> {
        Log.d("MVVM", "loadOrderedById")

        val order = SparseIntArray()
        ids.withIndex().forEach {
            order.put(it.value, it.index)
        }
        return loadById(ids).map { oilStations ->
            Collections.sort(oilStations) { r1, r2 ->
                val pos1 = order.get(r1.id)
                val pos2 = order.get(r2.id)
                pos1 - pos2
            }
            oilStations
        }
    }

    @Query("SELECT * FROM oilstation WHERE id in(:id)")
    fun loadById(id: List<Int>): LiveData<List<OilStation>>

    @Query("SELECT * FROM oilstation WHERE id in(:id)")
    fun loadByIdNormal(id: List<Int>): List<OilStation>

    @Query("SELECT * FROM oilstation WHERE id = :id")
    fun findById(id: Int): LiveData<OilStation>

    @Query("SELECT * FROM oilstation")
    fun load(): List<OilStation>

}