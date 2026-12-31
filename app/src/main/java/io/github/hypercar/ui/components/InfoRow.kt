package io.github.hypercar.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import io.github.hypercar.ui.theme.HigMetric
import io.github.hypercar.ui.theme.HigType
import io.github.hypercar.ui.theme.TextPrimary
import io.github.hypercar.ui.theme.TextSecondary
import androidx.compose.ui.unit.dp

/**
 * 「标签 — 值」行（V3）：左侧 17pt 主色标签，右侧 15pt 次级灰值（可点时为强调色）。
 * 值过长时自动换到下一行左对齐，避免窄屏截断成省略号。
 */
@Composable
fun InfoRow(
    label: String,
    value: String,
    emphasizeClick: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .heightIn(min = HigMetric.minTouchTarget)
            .padding(vertical = 2.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        val stacked = value.length > 20
        if (stacked) {
            // 长值（仓库地址、抖音号）：标签一行、值另起一行，绝不截断
            Text(label, style = HigType.callout, color = TextPrimary, maxLines = 1)
            Text(
                text = value,
                style = HigType.subheadline,
                color = if (onClick != null && emphasizeClick) io.github.hypercar.ui.theme.ElectricCyan else TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    style = HigType.callout,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = value,
                    style = HigType.subheadline,
                    color = if (onClick != null && emphasizeClick) io.github.hypercar.ui.theme.ElectricCyan else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                )
            }
        }
    }
}
