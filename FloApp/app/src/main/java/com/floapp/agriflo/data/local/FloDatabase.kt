package com.floapp.agriflo.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.floapp.agriflo.data.local.dao.*
import com.floapp.agriflo.data.local.entity.*
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

/**
 * Main Room database for Flo (Agri-Flo).
 *
 * Encrypted with SQLCipher using a key managed by Android Keystore via [KeystoreHelper].
 * The database is a singleton; Hilt manages the lifecycle via [DatabaseModule].
 *
 * Schema version history:
 * v1 - Initial schema: crops, crop_logs, weather_cache, fertilizer_receipts, harvest_forecasts
 */
@Database(
    entities = [
        CropEntity::class,
        CropLogEntity::class,
        WeatherCacheEntity::class,
        FertilizerReceiptEntity::class,
        HarvestForecastEntity::class
    ],
    version = 5,
    exportSchema = true
)
abstract class FloDatabase : RoomDatabase() {

    abstract fun cropDao(): CropDao
    abstract fun cropLogDao(): CropLogDao
    abstract fun weatherCacheDao(): WeatherCacheDao
    abstract fun fertilizerReceiptDao(): FertilizerReceiptDao
    abstract fun harvestForecastDao(): HarvestForecastDao

    companion object {
        private const val DATABASE_NAME = "flo_database.db"

        /**
         * Builds the encrypted [FloDatabase] instance.
         * Must be called on a background thread; SQLCipher initialization is blocking.
         *
         * @param context Application context
         * @param passphrase Raw AES passphrase bytes from [KeystoreHelper.getOrCreateDatabasePassphrase]
         */
        fun build(context: Context, passphrase: ByteArray): FloDatabase {
            System.loadLibrary("sqlcipher")
            val factory = SupportOpenHelperFactory(passphrase)
            return Room.databaseBuilder(
                context.applicationContext,
                FloDatabase::class.java,
                DATABASE_NAME
            )
                .openHelperFactory(factory)
                .fallbackToDestructiveMigrationOnDowngrade()
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                .build()
        }

        /**
         * v1 → v2: Added 4 nullable farm-input detail columns to crop_logs.
         * All columns default to NULL so existing rows are unaffected.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE crop_logs ADD COLUMN productName TEXT")
                database.execSQL("ALTER TABLE crop_logs ADD COLUMN unitCostPhp REAL")
                database.execSQL("ALTER TABLE crop_logs ADD COLUMN govtApproved INTEGER")
                database.execSQL("ALTER TABLE crop_logs ADD COLUMN remarks TEXT")
            }
        }

        /**
         * v2 → v3: Added nullable seed cost columns to crops table.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE crops ADD COLUMN seedAmount REAL")
                database.execSQL("ALTER TABLE crops ADD COLUMN seedUnit TEXT")
                database.execSQL("ALTER TABLE crops ADD COLUMN seedCostPerUnit REAL")
            }
        }

        /**
         * v3 → v4: Added harvest tracking columns to crops table.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE crops ADD COLUMN isHarvested INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE crops ADD COLUMN harvestedAt INTEGER")
            }
        }

        /**
         * v4 → v5: Added custom tasks arrays to crops table.
         */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE crops ADD COLUMN customTasksJson TEXT NOT NULL DEFAULT '[]'")
                database.execSQL("ALTER TABLE crops ADD COLUMN completedRecommendedTasksJson TEXT NOT NULL DEFAULT '[]'")
            }
        }
    }
}
