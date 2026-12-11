package com.example.stepcounterdistance

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity2 : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main2)

        val listViewHistory = findViewById<ListView>(R.id.listViewHistory)

        // Data load karna
        val sharedPreferences = getSharedPreferences("DistanceHistoryPrefs", Context.MODE_PRIVATE)
        val allEntries = sharedPreferences.all

        val historyList = mutableListOf<String>()
        val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

        // Naya data sabse oopar dikhane k liye sorting
        val sortedEntries = allEntries.toSortedMap(compareByDescending { it })

        for ((key, value) in sortedEntries) {
            try {
                val date = dateFormat.format(Date(key.toLong()))
                val savedData = value as String

                // Data ko "|" separator ki madad se alag karna
                val parts = savedData.split("|")

                if (parts.size >= 2) {
                    val distance = parts[0].toFloat()
                    val locationName = parts[1]

                    // Design k sath list item
                    val entryText = "📍 $locationName\n📏 Distance: ${String.format(Locale.US, "%.2f", distance)} m\n🕒 $date"
                    historyList.add(entryText)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (historyList.isEmpty()) {
            historyList.add("No distances saved yet.")
        }

        // List ko update karna
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, historyList)
        listViewHistory.adapter = adapter
    }
}