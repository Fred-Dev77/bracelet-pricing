package com.bracelet.pricing.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.bracelet.pricing.data.local.dao.BraceletHistoryDao
import com.bracelet.pricing.data.local.dao.StockDao
import com.bracelet.pricing.data.local.entity.BeadItemEntity
import com.bracelet.pricing.data.local.entity.BraceletEntity
import com.bracelet.pricing.data.local.entity.CharmItemEntity
import com.bracelet.pricing.data.local.entity.StockItemEntity

/**
 * Main Room database instance for the Bracelet Pricing application.
 *
 * Persists historical bracelet calculations and inventory stock items across app launches.
 */
@Database(
    entities = [
        BraceletEntity::class,
        BeadItemEntity::class,
        CharmItemEntity::class,
        StockItemEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Retrieves the Data Access Object for historical bracelet calculations.
     */
    abstract fun braceletHistoryDao(): BraceletHistoryDao

    /**
     * Retrieves the Data Access Object for inventory stock items.
     */
    abstract fun stockDao(): StockDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Preserves existing user data when upgrading from schema v4 to v5 by adding
         * the nullable `packagingStockItemId` column to `bracelets`.
         */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bracelets ADD COLUMN packagingStockItemId INTEGER DEFAULT NULL")
            }
        }

        /**
         * Returns the thread-safe singleton instance of [AppDatabase].
         *
         * @param context Application Context.
         * @return The initialized [AppDatabase] instance.
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bracelet_pricing_v4_db"
                )
                    .addMigrations(MIGRATION_4_5)
                    .fallbackToDestructiveMigrationOnDowngrade()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
