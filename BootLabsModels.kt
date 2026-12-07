package com.bootlabs.optimizer.model

data class SettingActionLog(
    val id: String,
    val title: String,
    val previousValue: String,
    val newValue: String,
    val undoAction: () -> Unit
)

data class FastFlagPreset(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val impactBadge: String,
    val jsonMap: Map<String, Any>
)

data class PingServer(
    val name: String,
    val region: String,
    val host: String,
    val port: Int = 443,
    val lastPingMs: Int? = null
)

data class RobloxOptimizationProfile(
    val id: String,
    val title: String,
    val subtitle: String,
    val targetFps: Int,
    val renderQualityLevel: Int,
    val disableShadows: Boolean,
    val disableTextures: Boolean,
    val lowPolyMeshes: Boolean,
    val disablePostFx: Boolean,
    val disableParticles: Boolean,
    val vulkanRenderer: Boolean,
    val networkBufferOpt: Boolean
)
