package vn.edu.hust.currencyconverter

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var spinnerFrom: Spinner
    private lateinit var spinnerTo: Spinner
    private lateinit var editFrom: EditText
    private lateinit var editTo: EditText
    private var isUpdating = false

    private val rates = mapOf(
        "USD" to 1.0,
        "EUR" to 0.947,
        "GBP" to 0.802,
        "JPY" to 157.82,
        "VND" to 25_785.0,
        "AUD" to 1.56,
        "CAD" to 1.42,
        "CNY" to 7.31,
        "KRW" to 1_420.0,
        "THB" to 36.8,
        "SGD" to 1.35,
        "INR" to 85.6
    )

    private val currencyNames = mapOf(
        "USD" to "US Dollar",
        "EUR" to "Euro",
        "GBP" to "British Pound",
        "JPY" to "Japanese Yen",
        "VND" to "Việt Nam đồng",
        "AUD" to "Australian Dollar",
        "CAD" to "Canadian Dollar",
        "CNY" to "Chinese Yuan",
        "KRW" to "Korean Won",
        "THB" to "Thai Baht",
        "SGD" to "Singapore Dollar",
        "INR" to "Indian Rupee"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        spinnerFrom = findViewById(R.id.spinnerFrom)
        spinnerTo = findViewById(R.id.spinnerTo)
        editFrom = findViewById(R.id.editFrom)
        editTo = findViewById(R.id.editTo)

        val currencyList = rates.keys.sorted().map { code ->
            "$code - ${currencyNames[code] ?: code}"
        }.toTypedArray()

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencyList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter

        spinnerFrom.setSelection(currencyList.indexOf("USD - US Dollar"))
        spinnerTo.setSelection(currencyList.indexOf("VND - Việt Nam đồng"))

        val spinnerListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (isUpdating) return
                convertCurrency(editFrom.hasFocus() || editFrom.text.isNotEmpty())
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        spinnerFrom.onItemSelectedListener = spinnerListener
        spinnerTo.onItemSelectedListener = spinnerListener

        editFrom.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (isUpdating) return
                convertCurrency(true)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        editTo.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (isUpdating || !editTo.hasFocus()) return
                convertCurrency(false)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun convertCurrency(fromTop: Boolean) {
        if (isUpdating) return
        isUpdating = true

        try {
            val fromText = spinnerFrom.selectedItem.toString()
            val toText = spinnerTo.selectedItem.toString()
            val fromCurrency = fromText.substringBefore(" -")
            val toCurrency = toText.substringBefore(" -")
            val fromRate = rates[fromCurrency] ?: 1.0
            val toRate = rates[toCurrency] ?: 1.0

            if (fromTop) {
                val input = editFrom.text.toString().replace(",", "")
                if (input.isBlank()) {
                    editTo.setText("")
                } else {
                    val amount = input.toDoubleOrNull() ?: 0.0
                    val result = amount * (toRate / fromRate)
                    editTo.setText(formatNumber(result))
                }
            } else {
                val input = editTo.text.toString().replace(",", "")
                if (input.isBlank()) {
                    editFrom.setText("")
                } else {
                    val amount = input.toDoubleOrNull() ?: 0.0
                    val result = amount * (fromRate / toRate)
                    editFrom.setText(formatNumber(result))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isUpdating = false
        }
    }

    private fun formatNumber(number: Double): String {
        return NumberFormat.getNumberInstance(Locale.US).format(number)
    }
}