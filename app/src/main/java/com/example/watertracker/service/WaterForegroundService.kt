package com.example.watertracker.service

import android.app.Notification
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.navigation.NavDeepLinkBuilder
import com.example.watertracker.MainActivity
import com.example.watertracker.R
import com.example.watertracker.data.repository.UserRepository
import com.example.watertracker.data.repository.WaterRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class WaterForegroundService : Service() {

    @Inject lateinit var waterRepository: WaterRepository
    @Inject lateinit var userRepository: UserRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val notifManager by lazy {
        getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    }

    // ── Lifecycle ──────────────────────────────────────────────────────

    override fun onCreate() {
        super.onCreate()
        startForegroundCompat(buildNotification(0, 2000))
        observeProgress()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    // ── Progress observer ──────────────────────────────────────────────

    private fun observeProgress() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        scope.launch {
            combine(
                waterRepository.getDailySummaryFlow(today),
                userRepository.userProfile
            ) { summary, profile ->
                val total = summary?.totalMl ?: 0
                val goal  = profile?.customGoalMl ?: profile?.calculatedGoalMl ?: 2000
                total to goal
            }.collect { (total, goal) ->
                notifManager.notify(NOTIF_ID, buildNotification(total, goal))
            }
        }
    }

    // ── Notification builder ───────────────────────────────────────────

    private fun buildNotification(totalMl: Int, goalMl: Int): Notification {
        val percent   = if (goalMl > 0) (totalMl * 100 / goalMl).coerceIn(0, 100) else 0
        val remaining = (goalMl - totalMl).coerceAtLeast(0)
        val progress  = totalMl.coerceIn(0, goalMl)

        val title = when {
            percent >= 100 -> "Goal reached! 🎉"
            percent >= 75  -> "Almost there! 💪"
            else           -> "Daily Water Intake"
        }

        // ── Tap body → Today screen ──
        val todayPi = NavDeepLinkBuilder(this)
            .setGraph(R.navigation.main_nav_graph)
            .setDestination(R.id.todayFragment)
            .setComponentName(MainActivity::class.java)
            .createPendingIntent()

        // ── [💧 Drink] action → DrinkFragment (back stack: Today → Drink) ──
        val drinkPi = NavDeepLinkBuilder(this)
            .setGraph(R.navigation.main_nav_graph)
            .setDestination(R.id.drinkFragment)
            .setComponentName(MainActivity::class.java)
            .createPendingIntent()

        // Expanded text shown when the notification is pulled down
        val bigText = buildString {
            append("💧 Consumed : $totalMl ml\n")
            append("🎯 Goal      : $goalMl ml  •  $percent%")
            if (percent < 100) append("\n⏳ Remaining : $remaining ml")
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.frame)
            .setContentTitle(title)
            .setContentText("💧 $totalMl ml / $goalMl ml  •  $percent%")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(bigText)
                    .setBigContentTitle(title)
            )
            .setProgress(goalMl, progress, false)
            // DRINK action button
            .addAction(
                R.drawable.ic_glass_outline,
                "💧 Drink",
                drinkPi
            )
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(todayPi)
            .build()
    }

    /** Calls the correct startForeground overload for the running API level. */
    private fun startForegroundCompat(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIF_ID, notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    // ── Companion ──────────────────────────────────────────────────────

    companion object {
        const val NOTIF_ID   = 2001
        const val CHANNEL_ID = "water_progress"

        fun start(context: Context) = ContextCompat.startForegroundService(
            context, Intent(context, WaterForegroundService::class.java)
        )

        fun stop(context: Context) =
            context.stopService(Intent(context, WaterForegroundService::class.java))
    }
}
