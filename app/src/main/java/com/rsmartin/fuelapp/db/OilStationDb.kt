package com.rsmartin.fuelapp.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.rsmartin.fuelapp.model.OilStation

@Database(
        entities = [OilStation::class],
        version = 1
)
abstract class OilStationDb : RoomDatabase() {
    abstract fun oilStationDao(): OilStationDao

    companion object {
        private lateinit var context: Context

        private val database: OilStationDb by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
            Room.databaseBuilder(context, OilStationDb::class.java, "OilStation.db")
                    .build()
        }

        fun getDataBase(context: Context): OilStationDb {
            Companion.context = context.applicationContext
            return database
        }
    }
}