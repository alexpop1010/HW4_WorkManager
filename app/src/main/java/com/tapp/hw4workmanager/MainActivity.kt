package com.tapp.hw4workmanager

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {
    private lateinit var workRequest: OneTimeWorkRequest



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val plan = findViewById<Button>(R.id.plan)
        val cancel = findViewById<Button>(R.id.cancel)

        plan.setOnClickListener {
            val InputData = findViewById<EditText>(R.id.nap)
            val time = findViewById<EditText>(R.id.time)
            val minutes = time.text.toString().toLong()

            val inputData = Data.Builder()
                .putString("TEXT", InputData.text?.toString())
                .build()

            workRequest = OneTimeWorkRequestBuilder<SimpleWorker>()
                .setInputData(inputData)
                .setInitialDelay(minutes, TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(this).enqueue(workRequest)
            Toast.makeText(this, "Напоминание активировано",Toast.LENGTH_LONG).show()
        }
        cancel.setOnClickListener {
            val workManager = WorkManager.getInstance(this)
            workManager.cancelWorkById(workRequest.id)
            Toast.makeText(this, "Напоминание отменено",Toast.LENGTH_LONG).show()
        }





    }


}