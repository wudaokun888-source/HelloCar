package io.github.hypercar.settings

enum class VideoCodec(val wireId: Int, val mime: String) {
    H264(0, "video/avc"), HEVC(1, "video/hevc")
}

object VideoCodecPolicy {
    /**
     * 默认走 H.264：车机 CarWith 侧以 H.264 为主，手机发 H.264 可直接透传；
     * 若默认发 HEVC，CarWith 需要软/硬转码成 H.264，会额外损失画质并大量丢帧
     * （实测 592 帧源只写出 325 帧、码率被压到 800kbps 级）。用户显式选 HEVC 时仍按 HEVC 走。
     */
    fun storedPreference(value: String?): String = if (value == "hevc") "hevc" else "h264"
    fun forHardware(preference: String, hardwareHevc: Boolean): String =
        if (preference == "hevc" && hardwareHevc) "hevc" else "h264"
    fun preferred(preference: String, receiverHevcAllowed: Boolean): VideoCodec =
        if (preference == "hevc" && receiverHevcAllowed) VideoCodec.HEVC else VideoCodec.H264

    internal fun candidates(preferred: VideoCodec): List<VideoCodec> =
        if (preferred == VideoCodec.HEVC) listOf(VideoCodec.HEVC, VideoCodec.H264) else listOf(VideoCodec.H264)

    fun start(preferred: VideoCodec, startEncoder: (VideoCodec) -> Unit): VideoCodec {
        try { startEncoder(preferred); return preferred }
        catch (error: Exception) {
            if (preferred != VideoCodec.HEVC) throw error
            startEncoder(VideoCodec.H264)
            return VideoCodec.H264
        }
    }

    internal fun startFirstAvailable(names: List<String>, startEncoder: (String) -> Unit) {
        var lastError: Exception? = null
        for (name in names) {
            try {
                startEncoder(name)
                return
            } catch (error: Exception) {
                lastError = error
            }
        }
        throw lastError ?: IllegalStateException("no matching encoder")
    }
}

/** Receiver permission belongs to exactly one connection attempt, never preferences. */
class VideoSessionCapabilities {
    private var attempt: Long? = null
    @Volatile var hevcAllowed: Boolean = false
        private set
    @Synchronized fun begin(id: Long) { attempt = id; hevcAllowed = false }
    @Synchronized fun accept(id: Long, allowed: Boolean): Boolean {
        if (attempt != id) return false
        hevcAllowed = allowed
        return true
    }
    @Synchronized fun clear() { attempt = null; hevcAllowed = false }
}
