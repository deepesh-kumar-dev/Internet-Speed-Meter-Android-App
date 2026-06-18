package com.example.internetspeedmeter

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.internetspeedmeter.ui.theme.InternetSpeedMeterTheme

class MainActivity : ComponentActivity() {
    private val repository = SpeedRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InternetSpeedMeterTheme {
                MainScreen(
                    repository = repository,
                    onStartService = { checkAndStartService() },
                    onStopService = { stopService() }
                )
            }
        }
    }

    private fun checkAndStartService() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            return
        }
        
        val intent = Intent(this, SpeedMonitorService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun stopService() {
        val intent = Intent(this, SpeedMonitorService::class.java)
        stopService(intent)
    }
}

@Composable
fun MainScreen(repository: SpeedRepository, onStartService: () -> Unit, onStopService: () -> Unit) {
    val speedInfo by repository.getSpeedFlow().collectAsState(initial = SpeedInfo("0.0 B/s", "0.0 B/s"))
    var isServiceEnabled by remember { mutableStateOf(false) } // You might want to persist this in SharedPreferences

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Current Speed", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(32.dp))
            
            SpeedDisplay(label = "Download", speed = speedInfo.downloadSpeed, icon = "↓")
            Spacer(modifier = Modifier.height(16.dp))
            SpeedDisplay(label = "Upload", speed = speedInfo.uploadSpeed, icon = "↑")
            
            Spacer(modifier = Modifier.height(48.dp))

            val launcher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                if (isGranted) {
                    isServiceEnabled = true
                    onStartService()
                } else {
                    isServiceEnabled = false
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(text = "Status Bar Speed Meter", fontSize = 18.sp)
                Switch(
                    checked = isServiceEnabled,
                    onCheckedChange = { checked ->
                        if (checked) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                isServiceEnabled = true
                                onStartService()
                            }
                        } else {
                            isServiceEnabled = false
                            onStopService()
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun SpeedDisplay(label: String, speed: String, icon: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "$icon $label", fontSize = 18.sp)
        Text(text = speed, fontSize = 20.sp, fontWeight = FontWeight.Medium)
    }
}
