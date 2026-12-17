package com.example.homework8

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class CarDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "UsedCars.db"
        private const val DATABASE_VERSION = 1
        const val TABLE_CARS = "cars"
        const val COL_BRAND = "brand"
        const val COL_MODEL = "model"
        const val COL_YEAR = "year"
        const val COL_PRICE = "price"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableSql = """
            CREATE TABLE $TABLE_CARS (
                $COL_BRAND TEXT PRIMARY KEY,
                $COL_MODEL TEXT,
                $COL_YEAR INTEGER,
                $COL_PRICE INTEGER
            )
        """.trimIndent()
        db.execSQL(createTableSql)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CARS")
        onCreate(db)
    }

    fun insertCar(brand: String, model: String, year: Int, price: Int): Boolean {
        val values = ContentValues().apply {
            put(COL_BRAND, brand)
            put(COL_MODEL, model)
            put(COL_YEAR, year)
            put(COL_PRICE, price)
        }
        return writableDatabase.insert(TABLE_CARS, null, values) != -1L
    }

    fun queryCars(brandFilter: String = ""): List<String> {
        val result = mutableListOf<String>()
        val cursor = if (brandFilter.isBlank()) {
            readableDatabase.rawQuery("SELECT * FROM $TABLE_CARS", null)
        } else {
            readableDatabase.rawQuery(
                "SELECT * FROM $TABLE_CARS WHERE $COL_BRAND = ?",
                arrayOf(brandFilter)
            )
        }
        cursor.use {
            while (it.moveToNext()) {
                val brand = it.getString(it.getColumnIndexOrThrow(COL_BRAND))
                val model = it.getString(it.getColumnIndexOrThrow(COL_MODEL))
                val year = it.getInt(it.getColumnIndexOrThrow(COL_YEAR))
                val price = it.getInt(it.getColumnIndexOrThrow(COL_PRICE))
                result.add("廠牌：$brand | 車型：$model | 年份：$year | 價格：$price")
            }
        }
        return result
    }

    fun updateCar(brand: String, model: String, year: Int, price: Int): Int {
        val values = ContentValues().apply {
            put(COL_MODEL, model)
            put(COL_YEAR, year)
            put(COL_PRICE, price)
        }
        return writableDatabase.update(
            TABLE_CARS,
            values,
            "$COL_BRAND = ?",
            arrayOf(brand)
        )
    }

    fun deleteCar(brand: String): Int {
        return writableDatabase.delete(TABLE_CARS, "$COL_BRAND = ?", arrayOf(brand))
    }
}