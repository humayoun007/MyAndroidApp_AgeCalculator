package com.example.myapplication

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.*
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.SimpleDateFormat

class MainActivity : AppCompatActivity() {

    private fun showMaterialDatePicker(onDateSelected: (year: Int, month: Int, day: Int) -> Unit) {
        val datePicker =
            MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Date of Birth")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            calendar.timeInMillis = selection

            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            onDateSelected(year, month, day)
        }

        datePicker.show(supportFragmentManager, "MATERIAL_DATE_PICKER")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnPickDate = findViewById<Button>(R.id.btnPickDate)
        val tvResult = findViewById<TextView>(R.id.tvResult)

        btnPickDate.setOnClickListener {
            showMaterialDatePicker { year, month, day ->
                val age = calculateAge(year, month, day)
                tvResult.text = "Your age is $age ."
            }
        }
    }

    private fun showDatePicker(onDateSelected: (year: Int, month: Int, day: Int) -> Unit) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                onDateSelected(selectedYear, selectedMonth, selectedDay)
            },
            year, month, day
        )
        datePickerDialog.show()
    }

    private fun calculateAge(year: Int, month: Int, day: Int): String {
        val dob = Calendar.getInstance()
        dob.set(year, month, day)

        val today = Calendar.getInstance()

        var ageYears = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR)
        var ageMonths = today.get(Calendar.MONTH) - dob.get(Calendar.MONTH)
        var ageDays = today.get(Calendar.DAY_OF_MONTH) - dob.get(Calendar.DAY_OF_MONTH)

        // Adjust if day difference is negative
        if (ageDays < 0) {
            ageMonths -= 1
            val prevMonth = (today.get(Calendar.MONTH) - 1 + 12) % 12
            val daysInPrevMonth = today.getActualMaximum(Calendar.DAY_OF_MONTH)
            ageDays += daysInPrevMonth
        }

        // Adjust if month difference is negative
        if (ageMonths < 0) {
            ageYears -= 1
            ageMonths += 12
        }

        return "$ageYears years, $ageMonths months, $ageDays days"
    }

}
