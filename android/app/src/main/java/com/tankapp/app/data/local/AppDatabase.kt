package com.tankapp.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FillupEntity::class, PriceHistoryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fillupDao(): FillupDao
    abstract fun priceHistoryDao(): PriceHistoryDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tankapp.db",
                )
                    .addCallback(SeedCallback)
                    .build()
                    .also { instance = it }
            }

        /**
         * Seeds the same 8 demo fill-ups the prototype ships with
         * (`Component.SEED` in TankApp Prototype.dc.html), so the Home stats,
         * Statistik charts and Letzte Tankungen look like the design on first
         * launch. Runs only when the database file is first created.
         */
        private val SeedCallback = object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                val rows = listOf(
                    // date, stationId, brand, liters, price, odo
                    arrayOf("2026-07-05", 5, "STAR", 41.2, 1.719, 48210),
                    arrayOf("2026-06-20", 1, "JET", 39.8, 1.699, 47590),
                    arrayOf("2026-06-04", 2, "ARAL", 42.5, 1.739, 46980),
                    arrayOf("2026-05-18", 1, "JET", 40.1, 1.689, 46330),
                    arrayOf("2026-04-30", 3, "Shell", 43.0, 1.749, 45700),
                    arrayOf("2026-04-12", 6, "HEM", 38.6, 1.709, 45080),
                    arrayOf("2026-03-28", 1, "JET", 41.9, 1.679, 44450),
                    arrayOf("2026-03-10", 4, "ESSO", 40.4, 1.699, 43820),
                )
                rows.forEach { r ->
                    db.execSQL(
                        "INSERT INTO fillups (date, stationId, brand, fuel, liters, pricePerLiter, odometer, isFull) " +
                            "VALUES (?, ?, ?, 'e10', ?, ?, ?, 1)",
                        arrayOf(r[0], r[1], r[2], r[3], r[4], r[5]),
                    )
                }
            }
        }
    }
}
