package com.bootlabs.optimizer.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bootlabs.optimizer.model.FastFlagPreset
import com.bootlabs.optimizer.model.PingServer
import com.bootlabs.optimizer.model.RobloxOptimizationProfile
import com.bootlabs.optimizer.model.SettingActionLog
import com.bootlabs.optimizer.service.FloatingHudService
import com.bootlabs.optimizer.util.DeviceTelemetry
import com.bootlabs.optimizer.util.SystemTools
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class BootLabsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("bootlabs_v2_prefs", Context.MODE_PRIVATE)

    // Telemetry & Live FPS
    var telemetry by mutableStateOf(SystemTools.getDeviceTelemetry(application))
        private set
    var liveFps by mutableIntStateOf(60)
        private set
    val fpsHistory = mutableStateListOf<Int>()

    // Gaming Mode & Floating HUD
    var gamingModeActive by mutableStateOf(prefs.getBoolean("gaming_mode", false))
        private set
    var floatingHudActive by mutableStateOf(false)
        private set
    var lastCleanResult by mutableStateOf<String?>(null)
        private set

    // Phone Optimizer Toggles (with descriptions & undo support)
    var killBgAppsOnBoost by mutableStateOf(prefs.getBoolean("kill_bg", true))
    var thermalThrottleGuard by mutableStateOf(prefs.getBoolean("thermal_guard", true))
    var wifiLatencyLock by mutableStateOf(prefs.getBoolean("wifi_lock", true))
    var touchResponseBoost by mutableStateOf(prefs.getBoolean("touch_boost", true))
    var batterySaverOverride by mutableStateOf(prefs.getBoolean("battery_override", false))
    var autoRamThresholdPercent by mutableFloatStateOf(prefs.getFloat("ram_threshold", 78f))

    // Roblox Optimizer Customizations
    var selectedProfileId by mutableStateOf(prefs.getString("rb_profile", "competitive") ?: "competitive")
    var targetFpsCap by mutableIntStateOf(prefs.getInt("rb_fps_cap", 120))
    var renderQuality by mutableIntStateOf(prefs.getInt("rb_quality", 1))
    var disableShadows by mutableStateOf(prefs.getBoolean("rb_no_shadows", true))
    var disableTextures by mutableStateOf(prefs.getBoolean("rb_no_textures", false))
    var disablePostFx by mutableStateOf(prefs.getBoolean("rb_no_postfx", true))
    var disableParticles by mutableStateOf(prefs.getBoolean("rb_no_particles", true))
    var disableGrass by mutableStateOf(prefs.getBoolean("rb_no_grass", true))
    var lowPolyMeshMode by mutableStateOf(prefs.getBoolean("rb_low_poly", false))
    var useVulkanApi by mutableStateOf(prefs.getBoolean("rb_vulkan", true))
    var fastNetworkPackets by mutableStateOf(prefs.getBoolean("rb_net_opt", true))
    var customFovValue by mutableIntStateOf(prefs.getInt("rb_fov", 80))

    // UI & Theme Customizations ("Hayvan gibi customizations")
    var accentColorHex by mutableLongStateOf(prefs.getLong("ui_accent", 0xFF00FF88))
    var useMaterialYouDynamic by mutableStateOf(prefs.getBoolean("ui_dynamic", false))
    var cardCornerRadius by mutableIntStateOf(prefs.getInt("ui_corner", 20))
    var compactCardsMode by mutableStateOf(prefs.getBoolean("ui_compact", false))
    var showTechnicalBadges by mutableStateOf(prefs.getBoolean("ui_badges", true))

    // Undo History Stack (Her ayar için açıklama ve geri alma seçeneği)
    val undoHistory = mutableStateListOf<SettingActionLog>()

    // Active FastFlags Map
    val activeFastFlags = mutableStateMapOf<String, Any>(
        "DFIntTaskSchedulerTargetFps" to 120,
        "FFlagDebugDisableOTAM update" to false,
        "FIntRenderShadowIntensity" to 0,
        "FFlagDisablePostFx" to true
    )

    // Ping Servers List
    val pingServers = mutableStateListOf(
        PingServer("Roblox Ana Sunucu", "Global Edge", "www.roblox.com"),
        PingServer("Roblox API / Oyun Ağı", "Matchmaking", "apis.roblox.com"),
        PingServer("Avrupa (Frankfurt)", "EU-Central", "1.1.1.1"),
        PingServer("Cloudflare Gaming DNS", "Low-Latency", "1.0.0.1"),
        PingServer("Google Edge DNS", "Global", "8.8.8.8")
    )
    var isPinging by mutableStateOf(false)
        private set

    val profiles = listOf(
        RobloxOptimizationProfile(
            id = "potato_max_fps",
            title = "Ultra FPS (Potato Mode)",
            subtitle = "En düşük giriş gecikmesi, gölge ve doku kapalı",
            targetFps = 240,
            renderQualityLevel = 1,
            disableShadows = true,
            disableTextures = true,
            lowPolyMeshes = true,
            disablePostFx = true,
            disableParticles = true,
            vulkanRenderer = true,
            networkBufferOpt = true
        ),
        RobloxOptimizationProfile(
            id = "competitive",
            title = "Competitive PvP / Rivals",
            subtitle = "120 FPS kilidi, net görüş, düşük ping önceliği",
            targetFps = 120,
            renderQualityLevel = 2,
            disableShadows = true,
            disableTextures = false,
            lowPolyMeshes = false,
            disablePostFx = true,
            disableParticles = true,
            vulkanRenderer = true,
            networkBufferOpt = true
        ),
        RobloxOptimizationProfile(
            id = "balanced_cool",
            title = "Dengeli & Serin Batarya",
            subtitle = "Isınmayı önler, 60-90 FPS kararlı akış sağlar",
            targetFps = 90,
            renderQualityLevel = 3,
            disableShadows = true,
            disableTextures = false,
            lowPolyMeshes = false,
            disablePostFx = false,
            disableParticles = false,
            vulkanRenderer = true,
            networkBufferOpt = true
        ),
        RobloxOptimizationProfile(
            id = "quality_smooth",
            title = "Akıcı Görsel Kalite",
            subtitle = "Güçlü cihazlar için dokular açık, kare hızı optimize",
            targetFps = 120,
            renderQualityLevel = 5,
            disableShadows = false,
            disableTextures = false,
            lowPolyMeshes = false,
            disablePostFx = false,
            disableParticles = false,
            vulkanRenderer = true,
            networkBufferOpt = true
        )
    )

    val fastFlagCatalog = listOf(
        FastFlagPreset(
            id = "fps_unlock_120",
            name = "120 FPS Kilidini Aç",
            category = "FPS & Kare Hızı",
            description = "Roblox'un varsayılan 60 FPS sınırını kaldırarak 120 FPS'e kadar kare hızı sağlar.",
            impactBadge = "+60 FPS",
            jsonMap = mapOf("DFIntTaskSchedulerTargetFps" to 120)
        ),
        FastFlagPreset(
            id = "fps_unlock_240",
            name = "240 FPS Sınırsız Mod",
            category = "FPS & Kare Hızı",
            description = "Yüksek Hz ekranlı telefonlarda maksimum kare hızı hedefi tanımlar.",
            impactBadge = "MAX FPS",
            jsonMap = mapOf("DFIntTaskSchedulerTargetFps" to 240)
        ),
        FastFlagPreset(
            id = "disable_shadows",
            name = "Dinamik Gölgeleri Kapat",
            category = "GPU & Grafik",
            description = "Gerçek zamanlı gölge hesaplamalarını kapatarak GPU yükünü %25'e kadar düşürür.",
            impactBadge = "-25% GPU",
            jsonMap = mapOf("FIntRenderShadowIntensity" to 0, "FFlagRenderShadowMapEnabled" to false)
        ),
        FastFlagPreset(
            id = "disable_postfx",
            name = "PostFX & Bulanıklık Kapat",
            category = "GPU & Grafik",
            description = "Bloom, Blur ve güneş parlaması efektlerini devre dışı bırakır; PvP görüşünü netleştirir.",
            impactBadge = "Net Görüş",
            jsonMap = mapOf("FFlagDisablePostFx" to true)
        ),
        FastFlagPreset(
            id = "vulkan_render",
            name = "Vulkan Grafik Motorunu Zorla",
            category = "Render API",
            description = "OpenGL yerine modern Vulkan API kullanarak işlemci darboğazını azaltır.",
            impactBadge = "Vulkan API",
            jsonMap = mapOf("FFlagDebugGraphicsPreferVulkan" to true, "FFlagDebugGraphicsDisableOpenGL" to true)
        ),
        FastFlagPreset(
            id = "low_ping_net",
            name = "Düşük Ping & Paket Optimizasyonu",
            category = "Ağ & Ping",
            description = "Sunucu veri gönderim tamponunu küçülterek gecikme (ping) dalgalanmalarını azaltır.",
            impactBadge = "-15ms Ping",
            jsonMap = mapOf("DFIntConnectionMTUSize" to 1392, "DFIntMaxProcessPacketsStepsPerCyclic" to 16)
        ),
        FastFlagPreset(
            id = "potato_textures",
            name = "Düşük Doku Kalitesi (RAM Dostu)",
            category = "Bellek & RAM",
            description = "Yüksek çözünürlüklü kaplamaları sadeleştirerek RAM taşmasını ve ani FPS droplarını önler.",
            impactBadge = "-300MB RAM",
            jsonMap = mapOf("DFFlagTextureQualityOverrideEnabled" to true, "DFIntTextureQualityOverride" to 0)
        ),
        FastFlagPreset(
            id = "disable_grass",
            name = "3D Çimen Animasyonlarını Kapat",
            category = "GPU & Grafik",
            description = "Açık dünya oyunlarında (Blox Fruits, Rivals vb.) hareketli çimen yükünü kaldırır.",
            impactBadge = "+15 FPS",
            jsonMap = mapOf("FIntFRMMinGrassDistance" to 0, "FIntFRMMaxGrassDistance" to 0)
        )
    )

    init {
        rebuildFastFlagsFromState()
        startLiveMonitoring()
    }

    private fun startLiveMonitoring() {
        val ctx = getApplication<Application>()
        SystemTools.startFpsMonitor { fps ->
            liveFps = fps
            if (fpsHistory.size >= 30) {
                fpsHistory.removeAt(0)
            }
            fpsHistory.add(fps)
        }

        viewModelScope.launch {
            while (isActive) {
                telemetry = SystemTools.getDeviceTelemetry(ctx)
                delay(2000)
            }
        }
    }

    fun recordUndo(title: String, oldVal: String, newVal: String, undoBlock: () -> Unit) {
        if (undoHistory.size >= 25) {
            undoHistory.removeAt(undoHistory.lastIndex)
        }
        undoHistory.add(
            0,
            SettingActionLog(
                id = "${System.currentTimeMillis()}_${undoHistory.size}",
                title = title,
                previousValue = oldVal,
                newValue = newVal,
                undoAction = undoBlock
            )
        )
    }

    fun performUndo(log: SettingActionLog) {
        log.undoAction()
        undoHistory.remove(log)
        rebuildFastFlagsFromState()
    }

    fun undoLastAction() {
        undoHistory.firstOrNull()?.let { performUndo(it) }
    }

    fun toggleGamingMode(enable: Boolean) {
        val prev = gamingModeActive
        gamingModeActive = enable
        prefs.edit().putBoolean("gaming_mode", enable).apply()
        recordUndo(
            title = "Gaming Mode",
            oldVal = if (prev) "Açık" else "Kapalı",
            newVal = if (enable) "Açık" else "Kapalı"
        ) {
            gamingModeActive = prev
            prefs.edit().putBoolean("gaming_mode", prev).apply()
        }
        if (enable && killBgAppsOnBoost) {
            runRamBoost()
        }
    }

    fun runRamBoost() {
        val ctx = getApplication<Application>()
        val (killed, freedMb) = SystemTools.cleanBackgroundRam(ctx)
        telemetry = SystemTools.getDeviceTelemetry(ctx)
        lastCleanResult = "$killed arka plan işlemi durduruldu • +${freedMb} MB RAM açıldı"
    }

    fun toggleFloatingHud(context: Context, enable: Boolean) {
        if (enable) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
                SystemTools.openSystemSettings(context, Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
                return
            }
            val intent = Intent(context, FloatingHudService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            floatingHudActive = true
        } else {
            context.stopService(Intent(context, FloatingHudService::class.java))
            floatingHudActive = false
        }
    }

    fun applyProfile(profile: RobloxOptimizationProfile) {
        val oldProfile = selectedProfileId
        val oldFps = targetFpsCap
        val oldQuality = renderQuality
        val oldShadows = disableShadows
        val oldTextures = disableTextures
        val oldPostFx = disablePostFx
        val oldParticles = disableParticles
        val oldLowPoly = lowPolyMeshMode
        val oldVulkan = useVulkanApi
        val oldNet = fastNetworkPackets

        selectedProfileId = profile.id
        targetFpsCap = profile.targetFps
        renderQuality = profile.renderQualityLevel
        disableShadows = profile.disableShadows
        disableTextures = profile.disableTextures
        disablePostFx = profile.disablePostFx
        disableParticles = profile.disableParticles
        lowPolyMeshMode = profile.lowPolyMeshes
        useVulkanApi = profile.vulkanRenderer
        fastNetworkPackets = profile.networkBufferOpt
        saveRobloxPrefs()
        rebuildFastFlagsFromState()

        recordUndo(
            title = "Roblox Profili: ${profile.title}",
            oldVal = oldProfile,
            newVal = profile.title
        ) {
            selectedProfileId = oldProfile
            targetFpsCap = oldFps
            renderQuality = oldQuality
            disableShadows = oldShadows
            disableTextures = oldTextures
            disablePostFx = oldPostFx
            disableParticles = oldParticles
            lowPolyMeshMode = oldLowPoly
            useVulkanApi = oldVulkan
            fastNetworkPackets = oldNet
            saveRobloxPrefs()
            rebuildFastFlagsFromState()
        }
    }

    fun updateRobloxSetting(
        name: String,
        oldDesc: String,
        newDesc: String,
        applyChange: () -> Unit,
        revertChange: () -> Unit
    ) {
        applyChange()
        saveRobloxPrefs()
        rebuildFastFlagsFromState()
        recordUndo(name, oldDesc, newDesc, revertChange)
    }

    private fun saveRobloxPrefs() {
        prefs.edit()
            .putString("rb_profile", selectedProfileId)
            .putInt("rb_fps_cap", targetFpsCap)
            .putInt("rb_quality", renderQuality)
            .putBoolean("rb_no_shadows", disableShadows)
            .putBoolean("rb_no_textures", disableTextures)
            .putBoolean("rb_no_postfx", disablePostFx)
            .putBoolean("rb_no_particles", disableParticles)
            .putBoolean("rb_no_grass", disableGrass)
            .putBoolean("rb_low_poly", lowPolyMeshMode)
            .putBoolean("rb_vulkan", useVulkanApi)
            .putBoolean("rb_net_opt", fastNetworkPackets)
            .putInt("rb_fov", customFovValue)
            .apply()
    }

    fun rebuildFastFlagsFromState() {
        activeFastFlags.clear()
        activeFastFlags["DFIntTaskSchedulerTargetFps"] = targetFpsCap
        activeFastFlags["FIntRomarkStartWithGraphicQualityLevel"] = renderQuality
        if (disableShadows) {
            activeFastFlags["FIntRenderShadowIntensity"] = 0
            activeFastFlags["FFlagRenderShadowMapEnabled"] = false
        }
        if (disableTextures) {
            activeFastFlags["DFFlagTextureQualityOverrideEnabled"] = true
            activeFastFlags["DFIntTextureQualityOverride"] = 0
        }
        if (disablePostFx) {
            activeFastFlags["FFlagDisablePostFx"] = true
        }
        if (disableParticles) {
            activeFastFlags["FFlagDebugDisableParticleEmitters"] = true
        }
        if (disableGrass) {
            activeFastFlags["FIntFRMMinGrassDistance"] = 0
            activeFastFlags["FIntFRMMaxGrassDistance"] = 0
        }
        if (lowPolyMeshMode) {
            activeFastFlags["DFIntCSGLevelOfDetailSwitchingDistance"] = 0
            activeFastFlags["DFIntCSGLevelOfDetailSwitchingDistanceL12"] = 0
        }
        if (useVulkanApi) {
            activeFastFlags["FFlagDebugGraphicsPreferVulkan"] = true
            activeFastFlags["FFlagDebugGraphicsDisableOpenGL"] = true
        }
        if (fastNetworkPackets) {
            activeFastFlags["DFIntConnectionMTUSize"] = 1392
            activeFastFlags["DFIntMaxProcessPacketsStepsPerCyclic"] = 16
        }
    }

    fun toggleFastFlagPreset(preset: FastFlagPreset) {
        val isCurrentlyEnabled = preset.jsonMap.all { (k, v) -> activeFastFlags[k] == v }
        val snapshot = activeFastFlags.toMap()
        if (isCurrentlyEnabled) {
            preset.jsonMap.keys.forEach { activeFastFlags.remove(it) }
            recordUndo("FastFlag: ${preset.name}", "Aktif", "Devre Dışı") {
                activeFastFlags.clear()
                activeFastFlags.putAll(snapshot)
            }
        } else {
            activeFastFlags.putAll(preset.jsonMap)
            recordUndo("FastFlag: ${preset.name}", "Devre Dışı", "Aktif") {
                activeFastFlags.clear()
                activeFastFlags.putAll(snapshot)
            }
        }
    }

    fun generateFastFlagsJson(): String {
        val entries = activeFastFlags.entries.joinToString(",\n") { (k, v) ->
            val formattedVal = when (v) {
                is String -> "\"$v\""
                else -> v.toString()
            }
            "  \"$k\": $formattedVal"
        }
        return "{\n$entries\n}"
    }

    fun runAllPingTests() {
        if (isPinging) return
        viewModelScope.launch {
            isPinging = true
            for (i in pingServers.indices) {
                val server = pingServers[i]
                val ms = SystemTools.measurePingMs(server.host, server.port)
                pingServers[i] = server.copy(lastPingMs = ms)
            }
            isPinging = false
        }
    }

    fun setAccentColor(hex: Long) {
        val old = accentColorHex
        accentColorHex = hex
        prefs.edit().putLong("ui_accent", hex).apply()
        recordUndo("Tema Rengi", "#${old.toString(16)}", "#${hex.toString(16)}") {
            accentColorHex = old
            prefs.edit().putLong("ui_accent", old).apply()
        }
    }

    fun setCornerRadius(radius: Int) {
        val old = cardCornerRadius
        cardCornerRadius = radius
        prefs.edit().putInt("ui_corner", radius).apply()
        recordUndo("Kart Köşe Yuvarlaklığı", "${old}dp", "${radius}dp") {
            cardCornerRadius = old
            prefs.edit().putInt("ui_corner", old).apply()
        }
    }
}
