package com.example.homework8

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: CarDbHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = CarDbHelper(this)

        val etBrand = findViewById<EditText>(R.id.etBrand)
        val etModel = findViewById<EditText>(R.id.etModel)
        val etYear = findViewById<EditText>(R.id.etYear)
        val etPrice = findViewById<EditText>(R.id.etPrice)
        val tvResult = findViewById<TextView>(R.id.tvResult)

        findViewById<Button>(R.id.btnInsert).setOnClickListener {
            val brand = etBrand.text.toString().trim()
            val model = etModel.text.toString().trim()
            val year = etYear.text.toString().trim().toIntOrNull()
            val price = etPrice.text.toString().trim().toIntOrNull()

            if (brand.isEmpty() || model.isEmpty() || year == null || price == null) {
                Toast.makeText(this, "請完整輸入廠牌、車型、年份與價格", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (dbHelper.insertCar(brand, model, year, price)) {
                Toast.makeText(this, "新增成功", Toast.LENGTH_SHORT).show()
                tvResult.text = dbHelper.queryCars().joinToString("\n\n").ifEmpty { "無資料" }
            } else {
                Toast.makeText(this, "新增失敗（廠牌可能已存在）", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnQuery).setOnClickListener {
            val brand = etBrand.text.toString().trim()
            val list = dbHelper.queryCars(brand)
            tvResult.text = if (list.isEmpty()) "查無資料" else list.joinToString("\n\n")
        }

        findViewById<Button>(R.id.btnUpdate).setOnClickListener {
            val brand = etBrand.text.toString().trim()
            val model = etModel.text.toString().trim()
            val year = etYear.text.toString().trim().toIntOrNull()
            val price = etPrice.text.toString().trim().toIntOrNull()

            if (brand.isEmpty() || model.isEmpty() || year == null || price == null) {
                Toast.makeText(this, "請輸入要修改的廠牌與新的車型、年份、價格", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val rows = dbHelper.updateCar(brand, model, year, price)
            Toast.makeText(
                this,
                if (rows > 0) "修改成功" else "找不到該廠牌",
                Toast.LENGTH_SHORT
            ).show()
            tvResult.text = dbHelper.queryCars().joinToString("\n\n").ifEmpty { "無資料" }
        }

        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            val brand = etBrand.text.toString().trim()
            if (brand.isEmpty()) {
                Toast.makeText(this, "請輸入要刪除的廠牌", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val rows = dbHelper.deleteCar(brand)
            Toast.makeText(
                this,
                if (rows > 0) "刪除成功" else "找不到該廠牌",
                Toast.LENGTH_SHORT
            ).show()
            tvResult.text = dbHelper.queryCars().joinToString("\n\n").ifEmpty { "無資料" }
        }
    }
}