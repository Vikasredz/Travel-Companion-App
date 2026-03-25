package com.example.travelcompanionapp

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var spCategory: Spinner
    private lateinit var spFrom: Spinner
    private lateinit var spTo: Spinner
    private lateinit var etInput: EditText
    private lateinit var btnConvert: Button
    private lateinit var tvResult: TextView
    private lateinit var ivCategoryImage: ImageView
    private lateinit var tvSubtitle: TextView

    private val categories = arrayOf("Currency", "Fuel & Distance", "Temperature")

    private val currencyUnits = arrayOf(
        "🇺🇸 USD",
        "🇦🇺 AUD",
        "🇪🇺 EUR",
        "🇯🇵 JPY",
        "🇬🇧 GBP"
    )

    private val fuelDistanceUnits = arrayOf(
        "⛽ mpg",
        "⛽ km/L",
        "🛢 Gallon (US)",
        "🧴 Liters",
        "🚢 Nautical Mile",
        "🛣 Kilometers"
    )

    private val temperatureUnits = arrayOf(
        "🌡 Celsius",
        "🔥 Fahrenheit",
        "❄ Kelvin"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        spCategory = findViewById(R.id.spCategory)
        spFrom = findViewById(R.id.spFrom)
        spTo = findViewById(R.id.spTo)
        etInput = findViewById(R.id.etInput)
        btnConvert = findViewById(R.id.btnConvert)
        tvResult = findViewById(R.id.tvResult)
        ivCategoryImage = findViewById(R.id.ivCategoryImage)
        tvSubtitle = findViewById(R.id.tvSubtitle)

        setupCategorySpinner()
        setupConvertButton()
    }

    private fun setupCategorySpinner() {
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spCategory.adapter = categoryAdapter

        spCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateUnitSpinners(categories[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }
    }

    private fun updateUnitSpinners(category: String) {
        val units = when (category) {
            "Currency" -> {
                ivCategoryImage.setImageResource(R.drawable.ic_currency)
                tvSubtitle.text = "Convert currencies for international travel"
                currencyUnits
            }

            "Fuel & Distance" -> {
                ivCategoryImage.setImageResource(R.drawable.ic_fuel)
                tvSubtitle.text = "Convert fuel efficiency and travel distance"
                fuelDistanceUnits
            }

            "Temperature" -> {
                ivCategoryImage.setImageResource(R.drawable.ic_temperature)
                tvSubtitle.text = "Check climate and temperature conversions easily"
                temperatureUnits
            }

            else -> emptyArray()
        }

        val unitAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, units)
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spFrom.adapter = unitAdapter
        spTo.adapter = unitAdapter
    }

    private fun setupConvertButton() {
        btnConvert.setOnClickListener {
            etInput.error = null

            val inputText = etInput.text.toString().trim()

            if (inputText.isEmpty()) {
                etInput.error = "Please enter a value"
                return@setOnClickListener
            }

            val inputValue = inputText.toDoubleOrNull()
            if (inputValue == null) {
                etInput.error = "Please enter a numeric value"
                return@setOnClickListener
            }

            val category = spCategory.selectedItem.toString()
            val fromUnit = extractUnit(spFrom.selectedItem.toString())
            val toUnit = extractUnit(spTo.selectedItem.toString())

            val result = convertValue(category, fromUnit, toUnit, inputValue)
            tvResult.text = result
        }
    }

    private fun extractUnit(unitText: String): String {
        return when {
            unitText.contains("USD") -> "USD"
            unitText.contains("AUD") -> "AUD"
            unitText.contains("EUR") -> "EUR"
            unitText.contains("JPY") -> "JPY"
            unitText.contains("GBP") -> "GBP"
            unitText.contains("mpg") -> "mpg"
            unitText.contains("km/L") -> "km/L"
            unitText.contains("Gallon") -> "Gallon (US)"
            unitText.contains("Liters") -> "Liters"
            unitText.contains("Nautical Mile") -> "Nautical Mile"
            unitText.contains("Kilometers") -> "Kilometers"
            unitText.contains("Celsius") -> "Celsius"
            unitText.contains("Fahrenheit") -> "Fahrenheit"
            unitText.contains("Kelvin") -> "Kelvin"
            else -> unitText
        }
    }

    private fun convertValue(category: String, from: String, to: String, value: Double): String {
        if (from == to) {
            return "Same unit selected. Result: ${formatResult(value)} $to"
        }

        return when (category) {
            "Currency" -> convertCurrency(from, to, value)
            "Fuel & Distance" -> convertFuelDistance(from, to, value)
            "Temperature" -> convertTemperature(from, to, value)
            else -> "Invalid category"
        }
    }

    private fun convertCurrency(from: String, to: String, value: Double): String {
        if (value < 0) return "Currency cannot be negative"

        val usdRates = mapOf(
            "USD" to 1.0,
            "AUD" to 1.55,
            "EUR" to 0.92,
            "JPY" to 148.50,
            "GBP" to 0.78
        )

        val fromRate = usdRates[from] ?: return "Invalid source currency"
        val toRate = usdRates[to] ?: return "Invalid destination currency"

        val usdValue = value / fromRate
        val convertedValue = usdValue * toRate

        return "Converted Value: ${formatResult(convertedValue)} $to"
    }

    private fun convertFuelDistance(from: String, to: String, value: Double): String {
        if (value < 0) return "Negative values are not allowed for fuel/distance"

        val result = when {
            from == "mpg" && to == "km/L" -> value * 0.425
            from == "km/L" && to == "mpg" -> value / 0.425
            from == "Gallon (US)" && to == "Liters" -> value * 3.785
            from == "Liters" && to == "Gallon (US)" -> value / 3.785
            from == "Nautical Mile" && to == "Kilometers" -> value * 1.852
            from == "Kilometers" && to == "Nautical Mile" -> value / 1.852
            else -> return "Invalid fuel/distance conversion"
        }

        return "Converted Value: ${formatResult(result)} $to"
    }

    private fun convertTemperature(from: String, to: String, value: Double): String {
        val result = when {
            from == "Celsius" && to == "Fahrenheit" -> (value * 1.8) + 32
            from == "Fahrenheit" && to == "Celsius" -> (value - 32) / 1.8
            from == "Celsius" && to == "Kelvin" -> value + 273.15
            from == "Kelvin" && to == "Celsius" -> value - 273.15
            from == "Fahrenheit" && to == "Kelvin" -> ((value - 32) / 1.8) + 273.15
            from == "Kelvin" && to == "Fahrenheit" -> ((value - 273.15) * 1.8) + 32
            else -> return "Invalid temperature conversion"
        }

        return "Converted Value: ${formatResult(result)} $to"
    }

    private fun formatResult(value: Double): String {
        return String.format("%.2f", value)
    }
}