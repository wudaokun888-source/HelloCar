package io.github.hypercar.settings

/**
 * 手机机型适配档案。
 *
 * **为什么需要一张表**：同一套编码参数在不同手机上表现差别很大——面板尺寸决定
 * 码率该给多少（3120×1440 的 6.9 寸屏若只按 1080p 的 bpp 给码率，地图文字会糊），
 * 面板刷新率决定目标帧率能不能提，而个别机型（三星 One UI、华为、ColorOS）的后台
 * 策略又会直接掐掉投屏前台服务。把这些已知事实集中成一份可测试的档案，避免每遇到
 * 一台新机就在代码里散落地 `if (manufacturer == ...)`。
 *
 * 只有**型号前缀能确证**的机型才进 OPTIMIZED 档；同品牌其它机型退到 SERIES 档，
 * 未知机型走 GENERIC 档。这样既给了新机最优预设，也不会把错误的参数当成"已适配"。
 */
internal enum class PhoneSupportTier {
    /** 型号已单独核对过面板参数，推荐档位可直接套用。 */
    OPTIMIZED,

    /** 同品牌（如三星 One UI）已知后台策略与编码器表现，面板参数未知。 */
    SERIES,

    /** 未收录机型，沿用通用档位。 */
    GENERIC,
}

internal data class PhonePanel(
    val width: Int,
    val height: Int,
    val densityDpi: Int,
    val maxFps: Int,
) {
    val aspectLabel: String
        get() = if (height == 0) "?" else String.format("%.2f:1", width.toDouble() / height)

    override fun toString(): String = "${width}x${height}@${maxFps} ${densityDpi}dpi"
}

internal data class PhoneModelProfile(
    val id: String,
    /** 与 `Build.MANUFACTURER` 比较，空串表示不限品牌。 */
    val manufacturer: String,
    /** `Build.MODEL` 前缀，覆盖各区域版本（SM-S9480 / SM-S948B / SM-S948U …）。 */
    val modelPrefixes: List<String>,
    val panel: PhonePanel?,
    /** 0 标准 / 1 高清 / 2 极致，与 [SettingsStore.videoBitratePreset] 同口径。 */
    val recommendedBitratePreset: Int,
    val recommendedFps: Int,
    val tier: PhoneSupportTier,
) {
    /** 供诊断日志用的一行，不含任何用户隐私。 */
    val logSummary: String
        get() = "profile=$id tier=${tier.name} panel=${panel ?: "unknown"} rec=fps$recommendedFps/bitrate$recommendedBitratePreset"

    fun matches(manufacturerName: String, modelName: String): Boolean {
        if (manufacturer.isNotEmpty() &&
            !manufacturerName.equals(manufacturer, ignoreCase = true)
        ) return false
        if (modelPrefixes.isEmpty()) return manufacturer.isNotEmpty()
        val model = modelName.uppercase().trim()
        return modelPrefixes.any { prefix -> model.startsWith(prefix.uppercase()) }
    }
}

internal object PhoneModelSupport {

    /**
     * 已核对机型。数据来自官方规格页（三星中国/香港/台湾商城参数表、用户手册机型代号）：
     * - Galaxy S26 Ultra（SM-S9480/SM-S948B/SM-S948U/SM-S948N…）：6.9" 3120×1440 120Hz ≈498ppi
     * - Galaxy S26+（SM-S9470/SM-S947B…）：6.7" 3120×1440 120Hz ≈513ppi
     * - Galaxy S26（SM-S9420/SM-S942B…）：6.3" 2340×1080 120Hz ≈411ppi
     * 三款均为第五代骁龙 8 至尊版（for Galaxy）+ Android 16 / One UI 8.5。
     * 另收录 Xiaomi 14（23127PN0CC/CG…）：6.36" 1200×2670 120Hz 460ppi（小米官网规格页 / DXOMARK）。
     */
    private val PROFILES: List<PhoneModelProfile> = listOf(
        PhoneModelProfile(
            id = "galaxy_s26_ultra",
            manufacturer = "samsung",
            modelPrefixes = listOf("SM-S948"),
            panel = PhonePanel(3120, 1440, 498, 120),
            recommendedBitratePreset = 1,
            recommendedFps = 60,
            tier = PhoneSupportTier.OPTIMIZED,
        ),
        PhoneModelProfile(
            id = "galaxy_s26_plus",
            manufacturer = "samsung",
            modelPrefixes = listOf("SM-S947"),
            panel = PhonePanel(3120, 1440, 513, 120),
            recommendedBitratePreset = 1,
            recommendedFps = 60,
            tier = PhoneSupportTier.OPTIMIZED,
        ),
        PhoneModelProfile(
            id = "galaxy_s26",
            manufacturer = "samsung",
            modelPrefixes = listOf("SM-S942"),
            panel = PhonePanel(2340, 1080, 411, 120),
            recommendedBitratePreset = 1,
            recommendedFps = 60,
            tier = PhoneSupportTier.OPTIMIZED,
        ),
        PhoneModelProfile(
            id = "xiaomi_14",
            manufacturer = "Xiaomi",
            modelPrefixes = listOf("23127PN0"),
            panel = PhonePanel(1200, 2670, 460, 120),
            recommendedBitratePreset = 1,
            recommendedFps = 60,
            tier = PhoneSupportTier.OPTIMIZED,
        ),
        PhoneModelProfile(
            id = "samsung_one_ui",
            manufacturer = "samsung",
            modelPrefixes = emptyList(),
            panel = null,
            recommendedBitratePreset = 1,
            recommendedFps = 30,
            tier = PhoneSupportTier.SERIES,
        ),
        PhoneModelProfile(
            id = "generic",
            manufacturer = "",
            modelPrefixes = emptyList(),
            panel = null,
            recommendedBitratePreset = 0,
            recommendedFps = 30,
            tier = PhoneSupportTier.GENERIC,
        ),
    )

    /** 按型号解析；型号前缀优先于品牌兜底，未知机型返回 generic。 */
    fun resolve(manufacturer: String, model: String): PhoneModelProfile {
        val named = PROFILES.filter { it.modelPrefixes.isNotEmpty() }
        named.firstOrNull { it.matches(manufacturer, model) }?.let { return it }
        return PROFILES.firstOrNull { it.matches(manufacturer, model) && it.tier == PhoneSupportTier.SERIES }
            ?: PROFILES.last()
    }

    /** 供测试与设置页枚举已收录机型的型号前缀。 */
    internal val optimizedModels: List<String>
        get() = PROFILES.filter { it.tier == PhoneSupportTier.OPTIMIZED }.flatMap { it.modelPrefixes }
}
