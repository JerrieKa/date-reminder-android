package com.datereminder

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.datereminder.data.local.AppDatabase
import com.datereminder.data.remote.RetrofitClient
import com.datereminder.data.repository.AuthRepository
import com.datereminder.data.repository.DateRepository
import com.datereminder.data.repository.PreferencesManager
import com.datereminder.notification.ReminderWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DateReminderApp : Application() {

    lateinit var database: AppDatabase
        private set
    lateinit var preferences: PreferencesManager
        private set
    lateinit var authRepository: AuthRepository
        private set
    lateinit var dateRepository: DateRepository
        private set

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        preferences = PreferencesManager(this)
        authRepository = AuthRepository(database, preferences)
        dateRepository = DateRepository(database)

        createNotificationChannel()
        ReminderWorker.schedule(this)

        scope.launch {
            val token = preferences.getToken()
            val url = preferences.getServerUrl()
            RetrofitClient.setToken(token)
            RetrofitClient.setBaseUrl(url)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "reminders", "Date Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Upcoming date reminders" }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}
