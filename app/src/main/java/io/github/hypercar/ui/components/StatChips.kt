package io.github.hypercar.ui.components

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.hypercar.R
import io.github.hypercar.core.AudioStats
import io.github.hypercar.core.PipelineDiagnostics
import io.github.hypercar.core.SessionSnapshot
import io.github.hypercar.core.VideoStats
import io.github.hypercar.ui.theme.HigMetricCell
import io.github.hypercar.ui.theme.HigType
import io.github.hypercar.ui.theme.LocalAppPalette
import java.util.Locale

/**
 * 首页仪表盘（V3 重绘）
 * ---------------------------------------------------------------------------
 * 旧版是三枚「标签 + 值」的横排芯片（值用等宽小字），信息密度低还挤。
 * 新版改成**三列读数**，像仪表盘的表盘：上面一个大数字、下面一行小标签、
 * 再下一行补充说明，三列之间用 0.5dp 竖发丝线分隔，一眼能扫完。
 *
 *  · 视频列：帧率大字（未投屏显示「—」），下面是分辨率，再下面是码率
 *  · 音频列：编码大字（未投屏显示「待机」），下面是码率或「导航闪避」
 *  · Shizuku 列：状态大字（已启用/未启用），未启用时整列可点进设置，并给一句降级说明
 */
@Composable
fun StatGrid(
    snapshot: SessionSnapshot,
    modifier: Modifier = Modifier,
    onOpenShizuku: (() -> Unit)? = null,
    degradedHint: String? = null,
) {
    val p = LocalAppPalette.current
    GlassPanel(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VideoCell(snapshot.video, Modifier.weight(1f))
            VerticalRule()
            AudioCell(snapshot.audio, snapshot.pipeline, Modifier.weight(1f))
            VerticalRule()
            ShizukuCell(
                ready = snapshot.shizukuReady,
                onClick = onOpenShizuku,
                modifier = Modifier.weight(1f),
            )
        }
        if (degradedHint != null && !snapshot.shizukuReady) {
            Text(
                text = degradedHint,
                style = HigType.caption1,
                color = p.secondaryText,
                maxLines = 2,
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 10.dp),
            )
        }
    }
}

@Composable
private fun VerticalRule() {
    val p = LocalAppPalette.current
    Box(
        Modifier
            .width(0.5.dp)
            .height(38.dp)
            .background(p.outline),
    )
}

@Composable
private fun VideoCell(video: VideoStats, modifier: Modifier = Modifier) {
    val p = LocalAppPalette.current
    val idle = video.fps <= 0
    Box(modifier.padding(horizontal = 12.dp)) {
        HigMetricCell(
            value = if (idle) "—" else "${video.fps}",
            label = stringResource(R.string.phone_video_fps_label),
            valueColor = if (idle) p.secondaryText else p.text,
            caption = when {
                idle -> stringResource(R.string.phone_no_stream)
                video.resolution.isNotEmpty() -> "${video.resolution} · ${formatBitrate(video.kbps)}"
                else -> formatBitrate(video.kbps)
            },
        )
    }
}

@Composable
private fun AudioCell(audio: AudioStats, pipeline: PipelineDiagnostics, modifier: Modifier = Modifier) {
    val p = LocalAppPalette.current
    val codec = pipeline.takeIf { it.active && it.audioReady }?.audioCodec.orEmpty()
    val ducking = audio.ducking
    val active = pipeline.active
    Box(
        modifier
            .padding(horizontal = 12.dp)
            .fillMaxHeight(),
    ) {
        HigMetricCell(
            value = when {
                ducking -> stringResource(R.string.phone_main_audio_ducking)
                !active -> "—"
                codec.isNotEmpty() -> codec
                audio.playing -> stringResource(R.string.phone_playing)
                else -> stringResource(R.string.phone_standby)
            },
            label = stringResource(R.string.phone_audio),
            valueColor = when {
                ducking -> p.warning
                active && (codec.isNotEmpty() || audio.playing) -> p.text
                else -> p.secondaryText
            },
            caption = pipeline.audioKbps?.let { formatBitrate(it) }
                ?: if (active) stringResource(R.string.phone_playing) else stringResource(R.string.phone_standby),
        )
    }
}

@Composable
private fun ShizukuCell(ready: Boolean, onClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    val p = LocalAppPalette.current
    Box(
        modifier
            .padding(horizontal = 12.dp)
            .then(if (!ready && onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        HigMetricCell(
            value = if (ready) stringResource(R.string.phone_main_status_on) else stringResource(R.string.phone_main_status_off),
            label = "Shizuku",
            valueColor = if (ready) p.success else p.secondaryText,
            caption = if (ready) stringResource(R.string.phone_main_enhanced_short)
            else stringResource(R.string.phone_main_tap_setup),
        )
    }
}

/* ---------- 工具 ---------- */

private fun formatBitrate(kbps: Long): String = when {
    kbps <= 0 -> ""
    kbps >= 1000L -> String.format(Locale.US, "%.1f Mbps", kbps / 1000.0)
    else -> "$kbps kbps"
}

/** 兼容旧调用点：部分页面仍引用这个最小宽度常量。 */
private val ChipMinWidth = 110.dp
