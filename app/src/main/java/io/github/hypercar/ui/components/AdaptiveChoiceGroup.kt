package io.github.hypercar.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.hypercar.ui.theme.HigSegmented
import io.github.hypercar.ui.theme.TextPrimary
import io.github.hypercar.ui.theme.TextSecondary

/**
 * 选项组（V3）：2–4 项走 iOS 分段控件；超过 4 项就改成一列选项按钮，
 * 避免窄屏上文字被截断。选中态由主色文字 + 浮起滑块表达，不用勾选图标。
 */
@Composable
internal fun <T> AdaptiveChoiceGroup(
    options: List<Pair<T, String>>,
    selected: T?,
    onSelect: (T) -> Unit,
    enabled: (T) -> Boolean = { true },
    title: String? = null,
    hint: String? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (title != null) Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
        if (options.isNotEmpty() && options.size <= 4) {
            val index = options.indexOfFirst { it.first == selected }.coerceAtLeast(0)
            HigSegmented(
                options = options.map { it.second },
                selectedIndex = index,
                onSelect = { if (enabled(options[it].first)) onSelect(options[it].first) },
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                options.forEach { (value, label) ->
                    CapsuleButton(
                        text = label,
                        onClick = { onSelect(value) },
                        modifier = Modifier.fillMaxWidth(),
                        filled = selected == value,
                        enabled = enabled(value),
                    )
                }
            }
        }
        if (hint != null) Text(hint, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}
