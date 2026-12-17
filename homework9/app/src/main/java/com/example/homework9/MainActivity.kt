package com.example.homework9

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    data class City(val name: String, val lat: Double, val lon: Double)

    private val cities = listOf(
        City("Taipei", 25.0330, 121.5654),
        City("New Taipei", 25.0169, 121.4628),
        City("Taoyuan", 24.9936, 121.3010),
        City("Hsinchu", 24.8138, 120.9675),
        City("Miaoli", 24.5602, 120.8214),
        City("Taichung", 24.1477, 120.6736),
        City("Changhua", 24.0518, 120.5161),
        City("Nantou", 23.9157, 120.6639),
        City("Yunlin", 23.7092, 120.4313),
        City("Chiayi", 23.4801, 120.4491),
        City("Tainan", 22.9999, 120.2269),
        City("Kaohsiung", 22.6273, 120.3014),
        City("Pingtung", 22.6690, 120.4862),
        City("Yilan", 24.7570, 121.7530),
        City("Hualien", 23.9872, 121.6015),
        City("Taitung", 22.7613, 121.1446),
        City("Keelung", 25.1276, 121.7392),
        City("Penghu", 23.5711, 119.5793),
        City("Kinmen", 24.4321, 118.3171),
        City("Lianjiang", 26.1505, 119.9499)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val spinnerCity = findViewById<Spinner>(R.id.spinnerCity)
        val btnGetWeather = findViewById<Button>(R.id.btnGetWeather)

        val cityNames = cities.map { it.name }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, cityNames)
        spinnerCity.adapter = adapter

        btnGetWeather.setOnClickListener {
            val selectedCity = cities[spinnerCity.selectedItemPosition]
            fetchWeather(selectedCity)
        }
    }

    private fun fetchWeather(city: City) {
        Thread {
            try {
                val urlString =
                    "https://api.open-meteo.com/v1/forecast?latitude=${city.lat}&longitude=${city.lon}&current=temperature_2m,relative_humidity_2m"
                val url = URL(urlString)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                connection.readTimeout = 5000

                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                val jsonObject = JSONObject(responseText)
                val current = jsonObject.getJSONObject("current")
                val temp = current.getDouble("temperature_2m")
                val humidity = current.getInt("relative_humidity_2m")

                runOnUiThread {
                    AlertDialog.Builder(this)
                        .setTitle("Current Weather")
                        .setMessage("City: ${city.name}\nTemperature: ${temp}°C\nHumidity: ${humidity}%")
                        .setPositiveButton("OK", null)
                        .show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "無法取得天氣資料：${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }
}