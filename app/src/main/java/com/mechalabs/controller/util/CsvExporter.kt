package com.mechalabs.controller.util

import android.content.Context
import android.net.Uri
import android.os.Environment
import com.mechalabs.controller.domain.model.SensorData
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {

    fun exportToCsv(context: Context, data: List<SensorData>): File? {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "Mechalabs_Export_$timeStamp.csv"

        return try {
            val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            val file = File(directory, fileName)
            
            val writer = FileWriter(file)
            writer.append("Timestamp,Sensor ID,Value\n")

            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

            for (entry in data) {
                val dateString = dateFormat.format(Date(entry.timestamp))
                writer.append("$dateString,${entry.sensorId},${entry.value}\n")
            }

            writer.flush()
            writer.close()
            
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
