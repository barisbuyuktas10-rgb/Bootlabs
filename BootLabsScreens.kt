package com.bootlabs.optimizer.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bootlabs.optimizer.ui.components.*
import com.bootlabs.optimizer.ui.theme.DangerRed
import com.bootlabs.optimizer.ui.theme.NeonCyan
import com.bootlabs.optimizer.ui.theme.WarningAmber
import com.bootlabs.optimizer.util.SystemTools
import com.bootlabs.optimizer.viewmodel.BootLabsViewModel

// ==========================================
// 1. DASHBOARD / GAMING MODE & LIVE MONITOR
// ==========================================
@Composable
fun DashboardScreen(vm: BootLabsViewModel) {
    val context = LocalContext.current
    val primary = MaterialTheme.colorScheme.primary
    val t = vm.telemetry

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp)
    ) {
        // Hero Gaming Mode Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(vm.cardCornerRadius.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    width = if (vm.gamingModeActive) 2.dp else 1.dp,
                    color = if (vm.gamingModeActive) primary else MaterialTheme.colorScheme.outline
                )
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    primary.copy(alpha = if (vm.gamingModeActive) 0.18f else 0.05f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(primary.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SportsEsports,
                                        contentDescription = null,
                                        tint = primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Gaming Mode",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = if (vm.gamingModeActive) "AKTİF • Maksimum Performans" else "Dokun ve oyun modunu başlat",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (vm.gamingModeActive) primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = vm.gamingModeActive,
                                onCheckedChange = { vm.toggleGamingMode(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF002110),
                                    checkedTrackColor = primary
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val launched = SystemTools.launchRoblox(context)
                                    if (!launched) {
                                        Toast.makeText(context, "Roblox cihazda yüklü değil! Önce Play Store'dan kur.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = primary, contentColor = Color(0xFF002110))
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Roblox'u Başlat", fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = { vm.runRamBoost() },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, primary.copy(alpha = 0.6f))
                            ) {
                                Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = primary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("RAM Temizle", color = primary, fontWeight = FontWeight.Bold)
                            }
                        }

                        vm.lastCleanResult?.let { msg ->
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = primary.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "✓ $msg",
                                    color = primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live FPS Monitor & Sparkline
        item {
            BootCardContainer(cornerRadius = vm.cardCornerRadius) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Canlı FPS Takip Ekranı", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Ekran Yenileme: ${t.refreshRateHz} Hz • ${t.deviceModel}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = primary.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "${vm.liveFps} FPS",
                            color = primary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                FpsSparklineGraph(
                    fpsHistory = vm.fpsHistory,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Oyun İçi Yüzen FPS/Ping Göstergesi (Overlay)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Switch(
                        checked = vm.floatingHudActive,
                        onCheckedChange = { vm.toggleFloatingHud(context, it) }
                    )
                }
            }
        }

        // Hardware Telemetry Grid (RAM, Sıcaklık, Pil, Depolama)
        item {
            BootCardContainer(cornerRadius = vm.cardCornerRadius) {
                Text("Gerçek Zamanlı Cihaz Telemetrisi", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TelemetryPill(
                        label = "RAM Kullanımı",
                        value = "${t.usedRamPercent}% (${t.availRamMb} MB Boş)",
                        progress = t.usedRamPercent / 100f,
                        accentColor = if (t.usedRamPercent > 82) DangerRed else primary,
                        modifier = Modifier.weight(1f)
                    )
                    val tempColor = when {
                        t.batteryTempC >= 42f -> DangerRed
                        t.batteryTempC >= 38f -> WarningAmber
                        else -> NeonCyan
                    }
                    TelemetryPill(
                        label = "Batarya Sıcaklığı",
                        value = "${t.batteryTempC}°C (${t.batteryPercent}%)",
                        progress = (t.batteryTempC / 55f),
                        accentColor = tempColor,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TelemetryPill(
                        label = "Boş Depolama",
                        value = String.format("%.1f / %.0f GB", t.freeStorageGb, t.totalStorageGb),
                        progress = 1f - (t.freeStorageGb / t.totalStorageGb.coerceAtLeast(1f)),
                        accentColor = primary,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryPill(
                        label = "Ağ Bağlantısı",
                        value = "${t.networkType} (${t.wifiSignalDbm} dBm)",
                        progress = ((t.wifiSignalDbm + 100) / 60f),
                        accentColor = NeonCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// ==========================================
// 2. ROBLOX OPTIMIZER (PROFILES + GRANULAR SETTINGS)
// ==========================================
@Composable
fun RobloxOptimizerScreen(vm: BootLabsViewModel) {
    val context = LocalContext.current
    val primary = MaterialTheme.colorScheme.primary

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp)
    ) {
        item {
            Text("Roblox Hazır Performans Profilleri", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(vm.profiles) { profile ->
                    val selected = vm.selectedProfileId == profile.id
                    Surface(
                        modifier = Modifier
                            .width(220.dp)
                            .clickable { vm.applyProfile(profile) },
                        shape = RoundedCornerShape(vm.cardCornerRadius.dp),
                        color = if (selected) primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = if (selected) 1.8.dp else 1.dp,
                            color = if (selected) primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${profile.targetFps} FPS",
                                    color = primary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                                if (selected) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = primary, modifier = Modifier.size(18.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(profile.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(profile.subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        }
                    }
                }
            }
        }

        // FPS Cap & Render Quality Sliders
        item {
            BootCardContainer(cornerRadius = vm.cardCornerRadius) {
                Text("Hedef Kare Hızı (FPS Cap): ${vm.targetFpsCap} FPS", fontWeight = FontWeight.Bold)
                Text(
                    "Telefon ekranının Hz değerine göre maksimum kare hızı hedefini ayarlar.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = vm.targetFpsCap.toFloat(),
                    onValueChange = { newVal ->
                        val old = vm.targetFpsCap
                        val rounded = (newVal.toInt() / 15) * 15
                        vm.updateRobloxSetting("FPS Limiti", "$old FPS", "$rounded FPS",
                            { vm.targetFpsCap = rounded },
                            { vm.targetFpsCap = old }
                        )
                    },
                    valueRange = 30f..240f,
                    steps = 13
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Grafik İşleme Seviyesi (Render Quality): Seviye ${vm.renderQuality}/10", fontWeight = FontWeight.Bold)
                Text(
                    "Seviye 1-2 en düşük gecikme ve maksimum FPS için önerilir.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = vm.renderQuality.toFloat(),
                    onValueChange = { newVal ->
                        val old = vm.renderQuality
                        val q = newVal.toInt().coerceIn(1, 10)
                        vm.updateRobloxSetting("Grafik Kalitesi", "Seviye $old", "Seviye $q",
                            { vm.renderQuality = q },
                            { vm.renderQuality = old }
                        )
                    },
                    valueRange = 1f..10f,
                    steps = 8
                )
            }
        }

        // Granular Roblox Switches
        item {
            SettingSwitchCard(
                title = "Gölgeleri Tamamen Kapat",
                description = "Harita ve karakter gölgelerini kapatarak GPU yükünü ciddi oranda azaltır.",
                badge = "+20 FPS",
                icon = Icons.Rounded.Contrast,
                checked = vm.disableShadows,
                cornerRadius = vm.cardCornerRadius,
                showBadges = vm.showTechnicalBadges,
                onCheckedChange = { v ->
                    val old = vm.disableShadows
                    vm.updateRobloxSetting("Gölgeler", if (old) "Kapalı" else "Açık", if (v) "Kapalı" else "Açık",
                        { vm.disableShadows = v }, { vm.disableShadows = old })
                },
                onUndoClick = {
                    vm.updateRobloxSetting("Gölgeler Sıfırla", "", "Varsayılan", { vm.disableShadows = true }, {})
                }
            )
        }

        item {
            SettingSwitchCard(
                title = "PostFX & Bulanıklık Efektlerini Kapat",
                description = "Güneş parlaması, bloom ve derinlik bulanıklığını kapatarak Rivals/FPS oyunlarında net görüş sağlar.",
                badge = "Net Görüş",
                icon = Icons.Rounded.Visibility,
                checked = vm.disablePostFx,
                cornerRadius = vm.cardCornerRadius,
                showBadges = vm.showTechnicalBadges,
                onCheckedChange = { v ->
                    val old = vm.disablePostFx
                    vm.updateRobloxSetting("PostFX", if (old) "Kapalı" else "Açık", if (v) "Kapalı" else "Açık",
                        { vm.disablePostFx = v }, { vm.disablePostFx = old })
                }
            )
        }

        item {
            SettingSwitchCard(
                title = "Vulkan Render Motorunu Kullan",
                description = "Modern Android GPU sürücüleriyle uyumlu Vulkan API üzerinden daha akıcı kare süresi sunar.",
                badge = "Vulkan",
                icon = Icons.Rounded.Memory,
                checked = vm.useVulkanApi,
                cornerRadius = vm.cardCornerRadius,
                showBadges = vm.showTechnicalBadges,
                onCheckedChange = { v ->
                    val old = vm.useVulkanApi
                    vm.updateRobloxSetting("Vulkan API", if (old) "Açık" else "Kapalı", if (v) "Açık" else "Kapalı",
                        { vm.useVulkanApi = v }, { vm.useVulkanApi = old })
                }
            )
        }

        item {
            SettingSwitchCard(
                title = "Düşük Doku Modu (Potato Textures)",
                description = "Yüksek boyutlu kaplamaları devre dışı bırakarak 3-4 GB RAM'li cihazlarda kasmayı önler.",
                badge = "RAM Dostu",
                icon = Icons.Rounded.Texture,
                checked = vm.disableTextures,
                cornerRadius = vm.cardCornerRadius,
                showBadges = vm.showTechnicalBadges,
                onCheckedChange = { v ->
                    val old = vm.disableTextures
                    vm.updateRobloxSetting("Düşük Doku", if (old) "Açık" else "Kapalı", if (v) "Açık" else "Kapalı",
                        { vm.disableTextures = v }, { vm.disableTextures = old })
                }
            )
        }

        item {
            SettingSwitchCard(
                title = "Parçacık & 3D Çimen Optimizasyonu",
                description = "Patlama kıvılcımlarını ve hareketli çimenleri sadeleştirerek ani FPS düşüşlerini (drop) engeller.",
                badge = "Anti-Drop",
                icon = Icons.Rounded.Grass,
                checked = vm.disableParticles && vm.disableGrass,
                cornerRadius = vm.cardCornerRadius,
                showBadges = vm.showTechnicalBadges,
                onCheckedChange = { v ->
                    val oldP = vm.disableParticles
                    val oldG = vm.disableGrass
                    vm.updateRobloxSetting("Parçacık & Çimen", "", if (v) "Optimize" else "Varsayılan",
                        { vm.disableParticles = v; vm.disableGrass = v },
                        { vm.disableParticles = oldP; vm.disableGrass = oldG })
                }
            )
        }

        item {
            OutlinedButton(
                onClick = { SystemTools.openRobloxAppSettings(context) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.SettingsApplications, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Android Roblox Uygulama Önbellek / Pil Ayarlarını Aç")
            }
        }
    }
}

// ==========================================
// 3. FASTFLAGS REHBERİ & JSON STUDIO
// ==========================================
@Composable
fun FastFlagsScreen(vm: BootLabsViewModel) {
    val context = LocalContext.current
    val primary = MaterialTheme.colorScheme.primary
    val jsonOutput = vm.generateFastFlagsJson()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp)
    ) {
        // Live Generated ClientAppSettings.json Box
        item {
            BootCardContainer(cornerRadius = vm.cardCornerRadius, highlightBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Canlı ClientAppSettings.json", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("${vm.activeFastFlags.size} aktif FastFlag yapılandırıldı", fontSize = 11.sp, color = primary)
                    }
                    Button(
                        onClick = {
                            SystemTools.copyToClipboard(context, "BootLabs FastFlags", jsonOutput)
                            Toast.makeText(context, "FastFlags JSON panoya kopyalandı!", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primary, contentColor = Color(0xFF002110))
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("JSON Kopyala", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF080B0A),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = jsonOutput,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = primary,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Rehber: Bu JSON çıktısını kopyalayıp desteklenen Android Roblox başlatıcılarının (ClientSettings/ClientAppSettings.json) yapılandırma alanına yapıştırabilirsin. Tamamen güvenli performans bayrakları içerir.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Text("Tek Dokunuşla FastFlag Paketleri", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        items(vm.fastFlagCatalog) { preset ->
            val isEnabled = preset.jsonMap.all { (k, v) -> vm.activeFastFlags[k] == v }
            SettingSwitchCard(
                title = preset.name,
                description = "${preset.description} (${preset.jsonMap.keys.joinToString()})",
                badge = preset.impactBadge,
                icon = Icons.Rounded.Code,
                checked = isEnabled,
                cornerRadius = vm.cardCornerRadius,
                showBadges = vm.showTechnicalBadges,
                onCheckedChange = { vm.toggleFastFlagPreset(preset) }
            )
        }
    }
}

// ==========================================
// 4. PHONE OPTIMIZER & PING KONTROLÜ
// ==========================================
@Composable
fun PhoneAndNetworkScreen(vm: BootLabsViewModel) {
    val context = LocalContext.current
    val primary = MaterialTheme.colorScheme.primary

    LaunchedEffect(Unit) {
        if (vm.pingServers.all { it.lastPingMs == null }) {
            vm.runAllPingTests()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp)
    ) {
        // Real Ping & Latency Analyzer
        item {
            BootCardContainer(cornerRadius = vm.cardCornerRadius) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Canlı Ping & Sunucu Gecikme Testi", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Gerçek TCP/TLS el sıkışma süresi ölçülür", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { vm.runAllPingTests() }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Yenile",
                            tint = primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                vm.pingServers.forEach { server ->
                    val ping = server.lastPingMs
                    val pingColor = when {
                        ping == null -> MaterialTheme.colorScheme.onSurfaceVariant
                        ping < 0 -> DangerRed
                        ping < 65 -> primary
                        ping < 120 -> WarningAmber
                        else -> DangerRed
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(server.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("${server.region} • ${server.host}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = pingColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = when {
                                    ping == null -> "Ölçülüyor..."
                                    ping < 0 -> "Hata"
                                    else -> "$ping ms"
                                },
                                color = pingColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Phone Optimization Controls
        item {
            Text("Telefon Performans & Sistem Optimizasyonu", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        item {
            SettingSwitchCard(
                title = "Oyun Başlarken Arka Plan Uygulamalarını Temizle",
                description = "Gereksiz arka plan servislerini durdurarak Roblox için maksimum boş RAM ayırır.",
                badge = "RAM Boost",
                icon = Icons.Rounded.Speed,
                checked = vm.killBgAppsOnBoost,
                cornerRadius = vm.cardCornerRadius,
                onCheckedChange = { v ->
                    val old = vm.killBgAppsOnBoost
                    vm.killBgAppsOnBoost = v
                    vm.recordUndo("Otomatik RAM Temizleme", if (old) "Açık" else "Kapalı", if (v) "Açık" else "Kapalı") {
                        vm.killBgAppsOnBoost = old
                    }
                }
            )
        }

        item {
            SettingSwitchCard(
                title = "Termal Isınma Uyarısı & Koruma",
                description = "Batarya sıcaklığı 41°C üzerine çıktığında FPS düşüşünü önlemek için uyarı verir.",
                badge = "Termal",
                icon = Icons.Rounded.Thermostat,
                checked = vm.thermalThrottleGuard,
                cornerRadius = vm.cardCornerRadius,
                onCheckedChange = { v ->
                    val old = vm.thermalThrottleGuard
                    vm.thermalThrottleGuard = v
                    vm.recordUndo("Termal Koruma", if (old) "Açık" else "Kapalı", if (v) "Açık" else "Kapalı") {
                        vm.thermalThrottleGuard = old
                    }
                }
            )
        }

        // Quick Android System Shortcuts
        item {
            BootCardContainer(cornerRadius = vm.cardCornerRadius) {
                Text("Hızlı Android Sistem Erişimi", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { SystemTools.openSystemSettings(context, android.provider.Settings.ACTION_WIFI_SETTINGS) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("5GHz Wi-Fi", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { SystemTools.openSystemSettings(context, android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Pil Kısıtlama", fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { SystemTools.openSystemSettings(context, android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Geliştirici Seç.", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { SystemTools.openSystemSettings(context, android.provider.Settings.ACTION_INTERNAL_STORAGE_SETTINGS) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Depolama", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. CUSTOMIZATION STUDIO & UNDO HISTORY
// ==========================================
@Composable
fun CustomizationAndUndoScreen(vm: BootLabsViewModel) {
    val primary = MaterialTheme.colorScheme.primary
    val accentChoices = listOf(
        "Neon Yeşil" to 0xFF00FF88,
        "Siber Camgöbeği" to 0xFF00E5FF,
        "Elektrik Mor" to 0xFFBB86FC,
        "Turuncu Nitro" to 0xFFFF9100,
        "Kırmızı Turbo" to 0xFFFF3D57
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp)
    ) {
        // Theme & UI Customization Card
        item {
            BootCardContainer(cornerRadius = vm.cardCornerRadius) {
                Text("Arayüz & Material Design 3 Özelleştirme", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("BootLabs görünümünü tamamen kendi zevkine göre şekillendir.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Spacer(modifier = Modifier.height(14.dp))
                Text("Vurgu Rengi (Accent Color)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    accentChoices.forEach { (_, hex) ->
                        val c = Color(hex)
                        val selected = vm.accentColorHex == hex && !vm.useMaterialYouDynamic
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = if (selected) 3.dp else 0.dp,
                                    color = Color.White,
                                    shape = CircleShape
                                )
                                .clickable {
                                    vm.useMaterialYouDynamic = false
                                    vm.setAccentColor(hex)
                                }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Android Material You Dinamik Renkler", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("Telefon duvar kağıdındaki renk paletini otomatik uygular.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = vm.useMaterialYouDynamic,
                        onCheckedChange = { vm.useMaterialYouDynamic = it }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("Kart Köşe Yuvarlaklığı: ${vm.cardCornerRadius}dp", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Slider(
                    value = vm.cardCornerRadius.toFloat(),
                    onValueChange = { vm.setCornerRadius(it.toInt()) },
                    valueRange = 8f..32f
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Teknik Etiketleri (Rozetleri) Göster", fontSize = 13.sp)
                    Switch(
                        checked = vm.showTechnicalBadges,
                        onCheckedChange = { vm.showTechnicalBadges = it }
                    )
                }
            }
        }

        // Undo History Log
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Değişiklik Geçmişi & Geri Alma (Undo)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                if (vm.undoHistory.isNotEmpty()) {
                    TextButton(onClick = { vm.undoLastAction() }) {
                        Icon(Icons.Rounded.Undo, contentDescription = null, tint = primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Son İşlemi Geri Al", color = primary, fontSize = 12.sp)
                    }
                }
            }
        }

        if (vm.undoHistory.isEmpty()) {
            item {
                BootCardContainer(cornerRadius = vm.cardCornerRadius) {
                    Text(
                        text = "Henüz kaydedilmiş bir değişiklik yok. Yaptığın her ayar değişikliği burada listelenir ve tek dokunuşla geri alınabilir.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(vm.undoHistory, key = { it.id }) { log ->
                BootCardContainer(cornerRadius = vm.cardCornerRadius) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                text = "${log.previousValue}  →  ${log.newValue}",
                                fontSize = 11.sp,
                                color = primary
                            )
                        }
                        FilledTonalButton(
                            onClick = { vm.performUndo(log) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Geri Al", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
