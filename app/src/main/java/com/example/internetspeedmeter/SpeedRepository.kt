package com.example.internetspeedmeter

import android.net.TrafficStats
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import java.util.Locale

data class SpeedInfo(
    val downloadSpeed: String,
    val uploadSpeed: String
)

class SpeedRepository {
    private var lastRxBytes: Long = TrafficStats.getTotalRxBytes()
    private var lastTxBytes: Long = TrafficStats.getTotalTxBytes()
    private var lastTime: Long = System.currentTimeMillis()

    fun getSpeedFlow() = flow {
        while (true) {
            val currentRxBytes = TrafficStats.getTotalRxBytes()
            val currentTxBytes = TrafficStats.getTotalTxBytes()
            val currentTime = System.currentTimeMillis()

            val timeDiff = (currentTime - lastTime) / 1000.0
            if (timeDiff >= 1.0) {
                val rxDiff = currentRxBytes - lastRxBytes
                val txDiff = currentTxBytes - lastTxBytes

                val rxSpeed = formatSpeed(rxDiff / timeDiff)
                val txSpeed = formatSpeed(txDiff / timeDiff)

                emit(SpeedInfo(rxSpeed, txSpeed))

                lastRxBytes = currentRxBytes
                lastTxBytes = currentTxBytes
                lastTime = currentTime
            }
            delay(1000)
        }
    }

    private fun formatSpeed(bytesPerSecond: Double): String {
        return when {
            bytesPerSecond >= 1024 * 1024 * 1024 -> String.format(Locale.US, "%.1f GB/s", bytesPerSecond / (1024 * 1024 * 1024))
            bytesPerSecond >= 1024 * 1024 -> String.format(Locale.US, "%.1f MB/s", bytesPerSecond / (1024 * 1024))
            bytesPerSecond >= 1024 -> String.format(Locale.US, "%.1f KB/s", bytesPerSecond / 1024)
            else -> String.format(Locale.US, "%d B/s", bytesPerSecond.toLong())
        }
    }
}
