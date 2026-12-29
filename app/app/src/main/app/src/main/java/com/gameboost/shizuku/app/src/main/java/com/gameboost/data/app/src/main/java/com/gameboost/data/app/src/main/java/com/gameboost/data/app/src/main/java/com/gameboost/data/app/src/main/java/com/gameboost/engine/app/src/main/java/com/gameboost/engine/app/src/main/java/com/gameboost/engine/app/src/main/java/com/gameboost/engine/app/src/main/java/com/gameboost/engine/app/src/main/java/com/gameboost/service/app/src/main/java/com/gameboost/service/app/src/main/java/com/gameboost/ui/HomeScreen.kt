package com.gameboost.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gameboost.data.*
import com.gameboost.engine.*
import com.gameboost.service.CoolingService
import com.gameboost.service.SidebarService
import com.gameboost.shizuku.ShizukuManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(0) }
    var games by remember { mutableStateOf<List<GameProfile>>(emptyList()) }
    var shizukuReady by remember { mutableStateOf(false) }
    var temp by remember { mutableStateOf(30f) }
    var throttling by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = object : Shizuku.OnRequestPermissionResultListener {
            override fun onRequestPermissionResult(requestCode: Int, grantResult: Int) {
                shizukuReady = grantResult == android.content.pm.PackageManager.PERMISSION_GRANTED
            }
        }
        Shizuku.addRequestPermissionResultListener(listener)
        onDispose { Shizuku.removeRequestPermissionResultListener(listener) }
    }

    LaunchedEffect(Unit) {
        shizukuReady = ShizukuManager.isReady()
        games = GameRepository.scanGames(ctx)
        while (isActive) {
            temp = CoolingEngine.getBatteryTemp(ctx)
            throttling = CoolingEngine.isThrottling
            delay(2000L)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GameBoost", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Surface(
                color = if (shizukuReady) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth().clickable {
                    if (!shizukuReady) ShizukuManager.requestPermission()
                }
            ) {
                Text(
                    if (shizukuReady) "Shizuku ready · Temp ${"%.1f".format(temp)}°C"
                    else "Shizuku अनुमति दिनुहोस् (थिच्नुहोस्)",
                    Modifier.padding(12.dp), fontSize = 13.sp
                )
            }

            TabRow(selectedTabIndex = tab) {
                Tab(tab == 0, { tab = 0 }, text = { Text("Games") })
                Tab(tab == 1, { tab = 1 }, text = { Text("Tools") })
                Tab(tab == 2, { tab = 2 }, text = { Text("Voice") })
            }

            when (tab) {
                0 -> GamesTab(games) { g ->
                    ProfileStore.save(ctx, g)
                    PerformanceEngine.applyProfile(g)
                }
                1 -> ToolsTab(temp, throttling)
                2 -> VoiceTab()
            }
        }
    }
}

@Composable
private fun GamesTab(games: List<GameProfile>, onLaunch: (GameProfile) -> Unit) {
    if (games.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("कुनै गेम भेटिएन 🎮")
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize()) {
        items(games, key = { it.packageName }) { g ->
            ListItem(
                headlineContent = { Text(g.label, fontWeight = FontWeight.Medium) },
                supportingContent = { Text("${g.mode.name} · ${g.fpsCap}fps") },
                trailingContent = {
                    IconButton(onClick = { onLaunch(g) }) {
                        Icon(Icons.Default.PlayArrow, "Launch")
                    }
                }
            )
            HorizontalDivider()
        }
    }
}

@Composable
private fun ToolsTab(temp: Float, throttling: Boolean) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var coolingOn by remember { mutableStateOf(AppSettings.isCooling(ctx)) }
    var bypassOn by remember { mutableStateOf(AppSettings.isBypass(ctx)) }
    var dnsOn by remember { mutableStateOf(AppSettings.isDnsFast(ctx)) }
    var ping by remember { mutableStateOf(-1) }
    var status by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AcUnit, null, tint = Color(0xFF00BCD4))
                    Spacer(Modifier.width(8.dp))
                    Text("AI Cooling", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Temp: ${"%.1f".format(temp)}°C · ${if (throttling) "Throttling 🔥" else "Normal ❄"}",
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    coolingOn = !coolingOn
                    AppSettings.setCooling(ctx, coolingOn)
                    val i = Intent(ctx, CoolingService::class.java)
                    if (coolingOn) ctx.startForegroundService(i) else ctx.stopService(i)
                }) {
                    Text(if (coolingOn) "Stop Cooling" else "Start Cooling")
                }
            }
        }

        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BatteryChargingFull, null, tint = Color(0xFF4CAF50))
                    Spacer(Modifier.width(8.dp))
                    Text("Bypass Charging", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Text("गेम खेल्दा ब्याट्री बचाउने (vendor-specific)",
                    fontSize = 12.sp, color = Color.Gray)
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    bypassOn = !bypassOn
                    AppSettings.setBypass(ctx, bypassOn)
                    status = if (bypassOn) ChargingEngine.enable() else ChargingEngine.disable()
                }) {
                    Text(if (bypassOn) "Disable" else "Enable")
                }
            }
        }

        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Wifi, null, tint = Color(0xFF2196F3))
                    Spacer(Modifier.width(8.dp))
                    Text("Network", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(Modifier.height(8.dp))
                Row {
                    Button(onClick = {
                        dnsOn = !dnsOn
                        AppSettings.setDnsFast(ctx, dnsOn)
                        status = if (dnsOn) NetworkEngine.enableFastDns()
                                 else NetworkEngine.disableFastDns()
                    }) {
                        Text(if (dnsOn) "DNS: Fast" else "DNS: Off")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = {
                        scope.launch { ping = NetworkEngine.pingShell() }
                    }) { Text("Ping Test") }
                }
                if (ping > 0) Text("Ping: $ping ms", fontSize = 13.sp,
                    modifier = Modifier.padding(top = 6.dp))
            }
        }

        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Menu, null, tint = Color(0xFFFF9800))
                    Spacer(Modifier.width(8.dp))
                    Text("Floating Sidebar", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Text("Overlay permission आवश्यक", fontSize = 12.sp, color = Color.Gray)
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    if (!Settings.canDrawOverlays(ctx)) {
                        val i = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${ctx.packageName}"))
                        ctx.startActivity(i)
                    } else {
                        ctx.startForegroundService(Intent(ctx, SidebarService::class.java))
                    }
                }) { Text("Show Sidebar") }
            }
        }

        Button(
            onClick = { status = PerformanceEngine.resetAll().joinToString("\n") },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) { Text("🔄 Reset All Settings") }

        if (status.isNotEmpty()) {
            Text(status, fontSize = 11.sp, modifier = Modifier.padding(8.dp),
                color = Color.DarkGray)
        }
    }
}

@Composable
private fun VoiceTab() {
    var pitch by remember { mutableStateOf(1.0f) }
    var active by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Mic, null, tint = Color(0xFFE91E63))
                    Spacer(Modifier.width(8.dp))
                    Text("Voice Changer", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(Modifier.height(6.dp))
                Text("⚠️ स्टान्डअलोन demo — mic → pitch shift → speaker। गेमभित्र प्रयोग गर्न root चाहिन्छ।",
                    fontSize = 12.sp, color = Color.DarkGray)
                Spacer(Modifier.height(16.dp))
                Text("Pitch: ${"%.2f".format(pitch)}x", fontSize = 14.sp)
                Slider(
                    value = pitch,
                    onValueChange = { pitch = it; VoiceChangerEngine.pitch = it },
                    valueRange = 0.5f..2.0f
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (pitch < 0.8f) "🔊 Deep (गम्भीर)"
                    else if (pitch > 1.3f) "🐿️ High (चिपमंक)"
                    else "🎤 Normal",
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (active) {
                            VoiceChangerEngine.stop()
                            active = false
                        } else {
                            VoiceChangerEngine.pitch = pitch
                            active = VoiceChangerEngine.start()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (active) "⏹ Stop" else "▶ Start Test")
                }
            }
        }
    }
}
