package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TaxEntry::class,
        InventoryItem::class,
        SalesInvoice::class,
        SalesInvoiceItem::class,
        Customer::class,
        CustomerPayment::class,
        Supplier::class,
        SupplierPurchase::class,
        SupplierPurchaseItem::class,
        Expense::class,
        MoneyTransfer::class
    ],
    version = 11,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taxDao(): TaxDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun salesDao(): SalesDao
    abstract fun customerDao(): CustomerDao
    abstract fun supplierDao(): SupplierDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun transferDao(): TransferDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE supplier_purchases ADD COLUMN transferNumber TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE supplier_purchases ADD COLUMN bankName TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE supplier_purchases ADD COLUMN demarSar REAL NOT NULL DEFAULT 0.0")
                database.execSQL("ALTER TABLE supplier_purchases ADD COLUMN demarYer REAL NOT NULL DEFAULT 0.0")
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE inventory_items ADD COLUMN itemNumber TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE inventory_items ADD COLUMN supplierId INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE inventory_items ADD COLUMN supplierName TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tofan_al_aqsa_qat_db"
                )
                .addMigrations(MIGRATION_9_10, MIGRATION_10_11)
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        fun closeDatabase() {
            INSTANCE?.close()
            INSTANCE = null
        }

        fun checkpoint() {
            try {
                INSTANCE?.openHelper?.writableDatabase?.execSQL("PRAGMA wal_checkpoint(FULL)")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
