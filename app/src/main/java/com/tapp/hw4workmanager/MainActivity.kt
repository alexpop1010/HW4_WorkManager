package com.tapp.hw4workmanager

import android.Manifest.permission.POST_NOTIFICATIONS
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        val start = findViewById<Button>(R.id.start)
        val stop = findViewById<Button>(R.id.stop)
        val time = findViewById<EditText>(R.id.time)
        val status = findViewById<TextView>(R.id.state)

        askNotificationPermission()
        loadState(status)

        start.setOnClickListener {
            val minutes = time.text.toString().toLong()
            val min = workDataOf("minutes" to minutes)
            if (minutes.toString().isNotEmpty()){

                val constraints = Constraints.Builder()
                   .setRequiresCharging(true)
                    .setRequiresBatteryNotLow(true)
                    .build()

                val periodicWorkRequest = PeriodicWorkRequestBuilder<SimpleWorker>(
                    minutes, TimeUnit.MINUTES
                ).setConstraints(constraints).setInputData(min).addTag("tag").build()
                WorkManager.getInstance(this).enqueue(periodicWorkRequest)


            }

        }
        stop.setOnClickListener {
            val workManager = WorkManager.getInstance(this)
            workManager.cancelAllWorkByTag("tag")
        }

    }
    fun loadState(status: TextView){
        WorkManager.getInstance(this).getWorkInfosByTagLiveData("tag").observe(this) { workInfos ->
            val latestWork = workInfos.lastOrNull()

            if (latestWork !=null) {

                when(latestWork.state) {
                    WorkInfo.State.RUNNING -> status.text = "RUNNING"
                    WorkInfo.State.ENQUEUED -> status.text = "ENQUEUED"
                    WorkInfo.State.SUCCEEDED -> status.text = "SUCCEEDED"
                    WorkInfo.State.CANCELLED -> status.text = "CANCELED "
                    WorkInfo.State.FAILED -> status.text = "FAILED "
                    WorkInfo.State.BLOCKED -> status.text = "BLOCKED "
                }
            } else {
                status.text = "Нет активных работ"
            }
        }
    }
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission granted, you can now post notifications
            // (e.g., show a notification, enable features that rely on notifications)
        } else {
            // Permission denied. You might want to inform the user why notifications are needed
            // or disable features that require notifications.
        }
    }
    private fun askNotificationPermission() {
        // Check if the permission is already granted
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13 and higher
            if (ContextCompat.checkSelfPermission(
                    this,
                    POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                // Permission already granted
            } else if (shouldShowRequestPermissionRationale(POST_NOTIFICATIONS)) {
                // Explain to the user why the permission is needed (optional)
                // Then launch the permission request
                requestPermissionLauncher.launch(POST_NOTIFICATIONS)
            } else {
                // Request the permission directly
                requestPermissionLauncher.launch(POST_NOTIFICATIONS)
            }
        } else {
            // For devices below Android 13, notification permission is not a runtime permission
            // You can proceed with showing notifications directly.
        }
    }



}