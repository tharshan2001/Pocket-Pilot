package com.example.pocketpilot

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class DatabaseHelper(private val ctx: Context) :
    SQLiteOpenHelper(ctx, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "pocketpilot.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_NAME = "transactions"
        const val COLUMN_ID = "id"
        const val COLUMN_DATE = "date"
        const val COLUMN_TYPE = "type"
        const val COLUMN_CATEGORY = "category"
        const val COLUMN_DESCRIPTION = "description"
        const val COLUMN_AMOUNT = "amount"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_DATE TEXT,
                $COLUMN_TYPE TEXT,
                $COLUMN_CATEGORY TEXT,
                $COLUMN_DESCRIPTION TEXT,
                $COLUMN_AMOUNT REAL
            )
        """
        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun addTransaction(
        date: String,
        type: String,
        category: String,
        description: String,
        amount: Double
    ): Boolean {
        val db = writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_DATE, date)
            put(COLUMN_TYPE, type)
            put(COLUMN_CATEGORY, category)
            put(COLUMN_DESCRIPTION, description)
            put(COLUMN_AMOUNT, amount)
        }

        val result = db.insert(TABLE_NAME, null, contentValues)
        db.close()
        return result != -1L
    }

    fun insertTransaction(transaction: Transaction): Boolean {
        return addTransaction(
            transaction.date,
            transaction.type,
            transaction.category,
            transaction.description,
            transaction.amount
        )
    }

    fun getAllTransactions(): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_NAME", null)
    }

    fun getRecentTransactions(): Cursor {
        val db = readableDatabase
        val query = """
            SELECT * FROM $TABLE_NAME 
            ORDER BY $COLUMN_ID DESC 
            LIMIT 5
        """
        return db.rawQuery(query, null)
    }

    fun deleteTransaction(id: Int): Boolean {
        val db = writableDatabase
        val result = db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
        return result > 0
    }

    fun clearAllTransactions() {
        val db = writableDatabase
        db.delete(TABLE_NAME, null, null)
        db.close()
    }

    fun updateTransaction(
        id: Int,
        date: String,
        type: String,
        category: String,
        description: String,
        amount: Double
    ): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_DATE, date)
            put(COLUMN_TYPE, type)
            put(COLUMN_CATEGORY, category)
            put(COLUMN_DESCRIPTION, description)
            put(COLUMN_AMOUNT, amount)
        }

        val result = db.update(TABLE_NAME, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
        return result > 0
    }

    fun getTransactionById(id: Int): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_NAME WHERE $COLUMN_ID = ?", arrayOf(id.toString()))
    }

    fun getTotalExpenses(): Double {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM($COLUMN_AMOUNT) AS total FROM $TABLE_NAME WHERE $COLUMN_TYPE = 'Expense'",
            null
        )
        var total = 0.0
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"))
        }
        cursor.close()
        db.close()
        return total
    }

    fun getTotalIncome(): Double {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM($COLUMN_AMOUNT) AS total FROM $TABLE_NAME WHERE $COLUMN_TYPE = 'Income'",
            null
        )
        var total = 0.0
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"))
        }
        cursor.close()
        db.close()
        return total
    }

    fun getTotalExpensesByCategory(): Map<String, Double> {
        val db = readableDatabase
        val result = mutableMapOf<String, Double>()
        val cursor = db.rawQuery(
            "SELECT $COLUMN_CATEGORY, SUM($COLUMN_AMOUNT) AS total FROM $TABLE_NAME WHERE $COLUMN_TYPE = 'Expense' GROUP BY $COLUMN_CATEGORY",
            null
        )
        if (cursor.moveToFirst()) {
            do {
                val category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY))
                val total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"))
                result[category] = total
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return result
    }

    fun getTotalIncomeByCategory(): Map<String, Double> {
        val db = readableDatabase
        val result = mutableMapOf<String, Double>()
        val cursor = db.rawQuery(
            "SELECT $COLUMN_CATEGORY, SUM($COLUMN_AMOUNT) AS total FROM $TABLE_NAME WHERE $COLUMN_TYPE = 'Income' GROUP BY $COLUMN_CATEGORY",
            null
        )
        if (cursor.moveToFirst()) {
            do {
                val category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY))
                val total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"))
                result[category] = total
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return result
    }

    fun getBalance(): Double {
        return getTotalIncome() - getTotalExpenses()
    }

    fun getDailyBudget(): Double {
        return 500.0 // Can be replaced with dynamic logic
    }

    fun backupDatabase(backupFileName: String = "pocketpilot_backup.db"): Boolean {
        return try {
            val currentDBPath = ctx.getDatabasePath(DATABASE_NAME).absolutePath
            val backupDBPath = File(ctx.filesDir, backupFileName).absolutePath

            FileInputStream(currentDBPath).use { fis ->
                FileOutputStream(backupDBPath).use { fos ->
                    fis.channel.transferTo(0, fis.channel.size(), fos.channel)
                }
            }

            Log.d("DatabaseHelper", "Backup successful: $backupDBPath")
            true
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Backup failed: ${e.message}")
            false
        }
    }

    fun restoreDatabase(backupFileName: String = "pocketpilot_backup.db"): Boolean {
        return try {
            val currentDBPath = ctx.getDatabasePath(DATABASE_NAME).absolutePath
            val backupDBPath = File(ctx.filesDir, backupFileName).absolutePath

            FileInputStream(backupDBPath).use { fis ->
                FileOutputStream(currentDBPath).use { fos ->
                    fis.channel.transferTo(0, fis.channel.size(), fos.channel)
                }
            }

            Log.d("DatabaseHelper", "Restore successful: $currentDBPath")
            true
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Restore failed: ${e.message}")
            false
        }
    }
}
