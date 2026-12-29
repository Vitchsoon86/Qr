package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        QrDesignEntity::class,
        QrHistoryEntity::class,
        UserAccountEntity::class,
        CatalogItemEntity::class,
        OrderEntity::class,
        PromoOfferEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun qrDesignDao(): QrDesignDao
    abstract fun qrHistoryDao(): QrHistoryDao
    abstract fun userAccountDao(): UserAccountDao
    abstract fun catalogDao(): CatalogDao
    abstract fun orderDao(): OrderDao
    abstract fun promoDao(): PromoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE qr_designs ADD COLUMN ownerUserId INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        fullName TEXT NOT NULL,
                        email TEXT NOT NULL,
                        phone TEXT NOT NULL,
                        passwordHash TEXT NOT NULL,
                        passwordSalt TEXT NOT NULL,
                        role TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_users_email ON users (email)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS catalog_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        titleAr TEXT NOT NULL,
                        descriptionAr TEXT NOT NULL,
                        itemType TEXT NOT NULL,
                        isPremium INTEGER NOT NULL,
                        oneTimePriceEgp REAL NOT NULL,
                        motifId TEXT NOT NULL,
                        integrationModeId TEXT NOT NULL,
                        paletteId TEXT NOT NULL,
                        moduleStyleId TEXT NOT NULL,
                        backgroundStyleId TEXT NOT NULL,
                        includedCount INTEGER NOT NULL,
                        isActive INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS orders (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        orderReference TEXT NOT NULL,
                        userId INTEGER NOT NULL,
                        customerName TEXT NOT NULL,
                        customerEmail TEXT NOT NULL,
                        catalogItemId INTEGER NOT NULL,
                        catalogItemTitle TEXT NOT NULL,
                        itemType TEXT NOT NULL,
                        originalPriceEgp REAL NOT NULL,
                        discountEgp REAL NOT NULL,
                        finalPriceEgp REAL NOT NULL,
                        promoCode TEXT,
                        paymentProvider TEXT NOT NULL,
                        status TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS promo_offers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        code TEXT NOT NULL,
                        titleAr TEXT NOT NULL,
                        discountPercent INTEGER NOT NULL,
                        isActive INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_promo_offers_code ON promo_offers (code)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS qr_history (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        direction TEXT NOT NULL,
                        contentType TEXT NOT NULL,
                        title TEXT NOT NULL,
                        payload TEXT NOT NULL,
                        source TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "qr_art_ai_db",
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
