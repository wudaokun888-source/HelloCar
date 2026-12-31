@file:Suppress("DEPRECATION")
package io.github.hypercar.ui.v4

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hypercar.R
import io.github.hypercar.core.LinkState
import io.github.hypercar.core.SessionSnapshot
import io.github.hypercar.headunit.HeadUnitProfiles
import io.github.hypercar.settings.SettingsRevision
import io.github.hypercar.settings.SettingsStore
import io.github.hypercar.ui.components.CarBrandBadge
import io.github.hypercar.ui.theme.HigMotion
import io.github.hypercar.ui.components.glassPanel
import io.github.hypercar.ui.theme.HigRadius
import io.github.hypercar.ui.theme.HigType
import io.github.hypercar.ui.theme.LocalAppPalette
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * V4「Pilot」首页 —— 仪表盘式单屏
 * ---------------------------------------------------------------------------
 * 与 V3（左对齐英雄卡 + 纵向长列表 + 彩色状态芯片）彻底不同的骨架：
 *
 *  · 中心是一枚**圆形指针盘**，它本身就是唯一主操作：空闲点按开始、连接中点按进入断开确认、
 *    长按立刻断开。V3 是一张矩形卡里放一颗横向大按钮，动线靠「往下找按钮」。
 *  · 盘下是**三枚裸读数**（帧率 / 码率 / 时长），不套卡片，留白更大。
 *  · 再下是 **2×2 直达瓦片**：车机档案 / 画面与码率 / 权限 / Shizuku。每枚都直接显示真实值，
 *    点一下就跳到设置抽屉里对应的那一页——V3 要先点「设置」再点二级入口再点页。
 *  · 底部只有一条提示带：正常时是「连接步骤」入口，异常时变琥珀警示条并可点开运行详情。
 *
 * 所有回调与 V3 完全一致，功能内核未变，只换了排布与操作方式。
 */
@Composable
fun PilotHome(
    startup: io.github.hypercar.session.StartupReadiness,
    snapshot: SessionSnapshot,
    permissions: io.github.hypercar.perm.PermissionSummary,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onMakeDiscoverable: (() -> Unit)?,
    onOpenPage: (PilotPage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val revision = SettingsRevision.value
    val selection = remember(revision) { HeadUnitProfiles.selection() }
    val profileLabel = selection.displayLabel(context)
    val startEnabled = startup.manualReady && selection.profile != null
    val blockReason = selection.blockReason(context) ?: startup.manualIssues.firstOrNull()

    val pendingChecks = remember(permissions) {
        listOf(
            !permissions.nearby,
            permissions.locationRequired && !permissions.location,
            permissions.notificationRequired && !permissions.notification,
            !permissions.overlay,
            !permissions.batteryWhitelisted,
            !permissions.notificationAccess,
            permissions.autostart == false,
        ).count { it }
    }
    val bitrateLabel = stringResource(
        when (SettingsStore.videoBitratePreset) {
            2 -> R.string.phone_bitrate_ultra
            1 -> R.string.phone_bitrate_high
            else -> R.string.phone_bitrate_standard
        }
    )
    // 瓦片两行排版：分辨率一行、码率一行，避免在 token 中间被折断
    val qualityValue = "${SettingsStore.videoWidth}×${SettingsStore.videoHeight}\n$bitrateLabel"
    // 档案名去掉重复的英文厂牌，瓦片上不出现单字换行
    val tileProfile = remember(profileLabel) {
        val compact = profileLabel
            ?.replace(Regex("[A-Za-z][A-Za-z ]*"), " ")
            ?.replace(Regex("\\s{2,}"), " ")
            ?.trim()
        if (compact.isNullOrBlank()) profileLabel else compact
    }

    val issue = snapshot.homeStartIssue
    val recoveryPending = snapshot.receiverPairingRecovery?.let {
        it.attempt == snapshot.connectionAttemptId && snapshot.link !is LinkState.Connected
    } == true

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            // 顶部对齐：状态切换只换圆盘内部，整块版式不上移、圆盘与圆环位置恒定
            verticalArrangement = Arrangement.Top,
        ) {
            Spacer(Modifier.height(24.dp))

        PilotDial(
            link = snapshot.homeLink,
            startEnabled = startEnabled,
            profileLabel = profileLabel,
            onStart = onStart,
            onStop = onStop,
        )

        // 固定高度的「可发现」插槽：无论是否出现，圆盘与下方读数都不移动
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (snapshot.homeLink is LinkState.Negotiating && onMakeDiscoverable != null) {
                TextPillButton(
                    text = stringResource(R.string.phone_enable_discoverability),
                    onClick = onMakeDiscoverable,
                )
            }
        }
        PilotReadouts(snapshot)
        Spacer(Modifier.height(20.dp))

        val halfRow = Arrangement.spacedBy(10.dp)
        Column(verticalArrangement = halfRow) {
            Row(horizontalArrangement = halfRow) {
                DeckTile(
                    icon = Icons.Rounded.DirectionsCar,
                    tint = LocalAppPalette.current.accent,
                    title = stringResource(R.string.phone_my_head_unit),
                    value = tileProfile.orEmpty(),
                    tone = null,
                    onClick = { onOpenPage(PilotPage.Car) },
                    modifier = Modifier.weight(1f),
                )
                DeckTile(
                    icon = Icons.Rounded.AspectRatio,
                    tint = io.github.hypercar.ui.theme.MintGreen,
                    title = stringResource(R.string.phone_pilot_quality_title),
                    value = qualityValue,
                    tone = null,
                    onClick = { onOpenPage(PilotPage.Display) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = halfRow) {
                DeckTile(
                    icon = Icons.Rounded.Security,
                    tint = if (pendingChecks > 0) io.github.hypercar.ui.theme.AmberWarning
                    else io.github.hypercar.ui.theme.MintGreen,
                    title = stringResource(R.string.phone_permissions_and_background),
                    value = if (pendingChecks > 0) stringResource(R.string.phone_pilot_pending_count, pendingChecks)
                    else stringResource(R.string.phone_pilot_ready_all),
                    tone = if (pendingChecks > 0) Tone.Warn else Tone.Ok,
                    onClick = { onOpenPage(PilotPage.Permissions) },
                    modifier = Modifier.weight(1f),
                )
                DeckTile(
                    icon = Icons.Rounded.Bolt,
                    tint = io.github.hypercar.ui.theme.NebulaViolet,
                    title = "Shizuku",
                    value = stringResource(
                        if (snapshot.shizukuReady) R.string.phone_shizuku_ready else R.string.phone_shizuku_not_detected
                    ),
                    tone = if (snapshot.shizukuReady) Tone.Ok else Tone.Warn,
                    onClick = { onOpenPage(PilotPage.Permissions) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // 底部提示带：异常时变成可点的警示条，正常时是连接步骤入口
        val hintColor = when {
            issue != null || recoveryPending -> io.github.hypercar.ui.theme.AmberWarning
            blockReason != null -> io.github.hypercar.ui.theme.AmberWarning
            else -> LocalAppPalette.current.secondaryText
        }
        val hintText = when {
            issue != null -> stringResource(R.string.phone_home_unavailable)
            recoveryPending -> stringResource(R.string.phone_pairing_proof_failed)
            blockReason != null -> blockReason
            else -> stringResource(R.string.phone_pilot_guide_cta)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (hintColor == LocalAppPalette.current.secondaryText) Color.Transparent
                    else hintColor.copy(alpha = 0.12f)
                )
                .clickable { onOpenPage(if (issue != null || recoveryPending) PilotPage.Detail else PilotPage.Guide) }
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = hintText,
                style = HigType.footnote,
                color = hintColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = hintColor,
                modifier = Modifier.size(16.dp),
            )
        }
            Spacer(Modifier.height(16.dp))
        }
    }
}

/** 指针盘：整块是主操作，不用横向大按钮。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PilotDial(
    link: LinkState,
    startEnabled: Boolean,
    profileLabel: String?,
    onStart: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 228.dp,
) {
    val p = LocalAppPalette.current
    val haptic = LocalHapticFeedback.current
    var confirming by remember(link) { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val connected = link as? LinkState.Connected

    androidx.compose.runtime.LaunchedEffect(link) {
        while (link is LinkState.Connected) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val statusColor by animateColorAsState(
        targetValue = when (link) {
            is LinkState.Connected -> p.success
            is LinkState.Failed -> p.error
            is LinkState.Negotiating -> if (link.mfiRejected) p.error else p.accent
            is LinkState.Stopping -> p.warning
            is LinkState.Idle -> p.secondaryText
        },
        animationSpec = tween((HigMotion.stateSeconds * 1000).toInt()),
        label = "dial-accent",
    )

    val sweep = rememberInfiniteTransition(label = "dial-sweep").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing)),
        label = "dial-sweep-angle",
    )

    val actionLabel = when {
        confirming -> stringResource(R.string.phone_pilot_confirm_stop)
        connected != null -> stringResource(R.string.phone_pilot_tap_stop)
        link is LinkState.Negotiating -> stringResource(R.string.phone_negotiating)
        link is LinkState.Stopping -> stringResource(R.string.phone_stopping)
        else -> if (startEnabled) stringResource(R.string.phone_pilot_tap_start)
        else stringResource(R.string.phone_first_setup_title)
    }

    // 按下反馈用手感缩放代替水波纹：水波纹会被方形布局裁成方块，圆盘上很违和
    val pressSource = remember { MutableInteractionSource() }
    val pressed by pressSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        animationSpec = tween(120),
        label = "dial-press",
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(CircleShape)
            .combinedClickable(
                interactionSource = pressSource,
                indication = null,
                enabled = true,
                role = Role.Button,
                onClickLabel = actionLabel,
                onLongClickLabel = stringResource(R.string.phone_pilot_hold_hint),
                onLongClick = {
                    if (connected != null || link is LinkState.Negotiating) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        confirming = false
                        onStop()
                    }
                },
                onClick = {
                    when {
                        confirming -> Unit
                        connected != null || link is LinkState.Negotiating || link is LinkState.Stopping -> {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            confirming = true
                        }
                        link is LinkState.Failed -> onStart()
                        else -> if (startEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onStart()
                        }
                    }
                },
            )
            .padding(4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            val inset = stroke / 2 + 5.dp.toPx()
            val arcTopLeft = Offset(inset, inset)
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
            val radius = this.size.minDimension / 2 - inset
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(statusColor.copy(alpha = 0.16f), Color.Transparent),
                    center = center,
                    radius = radius + stroke,
                ),
                radius = radius,
                center = center,
            )
            // 盘面：纯底色实心圆，让指针盘在浅色底上也立得起来
            drawCircle(color = p.panel, radius = radius, center = center)
            drawCircle(
                color = statusColor.copy(alpha = 0.06f),
                radius = radius - 1.dp.toPx(),
                center = center,
            )
            // 玻璃缘：盘面外沿一圈极淡高光，半透明底上才立得住
            drawCircle(
                color = p.glassStroke,
                radius = radius,
                center = center,
                style = Stroke(width = 0.9.dp.toPx()),
            )
            // 镜面高光：贴着轨道内侧走一道顶部弧，玻璃质感的关键
            val hiInset = inset + stroke + 3.dp.toPx()
            drawArc(
                color = Color.White.copy(alpha = if (p.dark) 0.09f else 0.55f),
                startAngle = 202f,
                sweepAngle = 136f,
                useCenter = false,
                topLeft = Offset(hiInset, hiInset),
                size = Size(this.size.width - hiInset * 2, this.size.height - hiInset * 2),
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                color = p.secondaryText.copy(alpha = if (p.dark) 0.22f else 0.15f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            when {
                connected != null -> drawArc(
                    color = statusColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                link is LinkState.Negotiating || link is LinkState.Stopping -> drawArc(
                    color = statusColor,
                    startAngle = -90f + sweep.value,
                    sweepAngle = 92f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                link is LinkState.Failed -> drawArc(
                    color = statusColor.copy(alpha = 0.75f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 26.dp),
        ) {
            when {
                confirming -> {
                    Text(
                        text = stringResource(R.string.phone_pilot_confirm_stop),
                        style = HigType.headline,
                        color = p.text,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    StopPill(label = stringResource(R.string.phone_disconnect), color = p.error) {
                        confirming = false
                        onStop()
                    }
                    Spacer(Modifier.height(4.dp))
                    TextButton(onClick = { confirming = false }) {
                        Text(
                            text = stringResource(R.string.phone_cancel),
                            style = HigType.footnote,
                            color = p.secondaryText,
                        )
                    }
                }
                connected != null -> {
                    StateWord(text = stringResource(R.string.phone_connected), color = statusColor)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = connected.carName.ifBlank { stringResource(R.string.phone_connected) },
                        style = HigType.title2,
                        color = p.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatElapsed((nowMillis - connected.sinceMillis).coerceAtLeast(0L)),
                        style = io.github.hypercar.ui.theme.MonoDuration,
                        color = p.text,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.phone_pilot_tap_stop),
                        style = HigType.caption1,
                        color = p.secondaryText,
                    )
                }
                link is LinkState.Negotiating -> {
                    StateWord(
                        text = stringResource(if (link.mfiRejected) R.string.phone_mfi_failed else R.string.phone_negotiating),
                        color = statusColor,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = link.step.ifBlank { stringResource(R.string.phone_pilot_tap_start) },
                        style = HigType.footnote,
                        color = p.secondaryText,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
                link is LinkState.Failed -> {
                    StateWord(text = stringResource(R.string.phone_connection_failed), color = statusColor)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = link.reason.ifBlank { stringResource(R.string.phone_connection_retry_hint) },
                        style = HigType.footnote,
                        color = p.secondaryText,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
                else -> {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (startEnabled) p.accent else p.secondaryText,
                        modifier = Modifier.size(34.dp),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (startEnabled) stringResource(R.string.phone_pilot_tap_start)
                        else stringResource(R.string.phone_standby),
                        style = HigType.title3,
                        color = p.text,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                    if (!profileLabel.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = profileLabel,
                            style = HigType.caption1,
                            color = p.secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StateWord(text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(text = text, style = HigType.caption1, color = color, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun StopPill(label: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(HigRadius.capsule))
            .background(color)
            .clickable(onClick = onClick)
            .heightIn(min = 40.dp)
            .padding(horizontal = 22.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, style = HigType.headline, color = Color.White)
    }
}

@Composable
private fun TextPillButton(text: String, onClick: () -> Unit) {
    val p = LocalAppPalette.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(HigRadius.capsule))
            .background(p.inset)
            .clickable(onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = HigType.footnote, color = p.accent)
    }
}

/** 三枚裸读数：不套卡片，像仪表上的小表盘。 */
@Composable
private fun PilotReadouts(snapshot: SessionSnapshot) {
    val p = LocalAppPalette.current
    val connected = snapshot.link is LinkState.Connected
    val fps = if (connected && snapshot.video.fps > 0) "${snapshot.video.fps}" else "—"
    val bitrate = if (connected && snapshot.video.kbps > 0) {
        if (snapshot.video.kbps >= 1000) String.format(Locale.US, "%.1f", snapshot.video.kbps / 1000f) + "M"
        else "${snapshot.video.kbps}K"
    } else "—"
    val duration = (snapshot.link as? LinkState.Connected)?.let {
        formatElapsed((System.currentTimeMillis() - it.sinceMillis).coerceAtLeast(0L))
    } ?: "—"
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ReadoutCell(fps, stringResource(R.string.phone_pilot_fps), Modifier.weight(1f))
        ReadoutRule()
        ReadoutCell(bitrate, stringResource(R.string.phone_pilot_bitrate), Modifier.weight(1f))
        ReadoutRule()
        ReadoutCell(
            duration,
            stringResource(R.string.phone_pilot_duration),
            Modifier.weight(1f),
            color = if (connected) p.text else p.secondaryText,
        )
    }
}

@Composable
private fun ReadoutCell(value: String, label: String, modifier: Modifier = Modifier, color: Color = LocalAppPalette.current.text) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = io.github.hypercar.ui.theme.MonoValue, color = color)
        Spacer(Modifier.height(2.dp))
        Text(text = label, style = HigType.caption1, color = LocalAppPalette.current.secondaryText)
    }
}

@Composable
private fun ReadoutRule() {
    Box(
        Modifier
            .height(28.dp)
            .width(0.5.dp)
            .background(LocalAppPalette.current.outline.copy(alpha = 0.6f)),
    )
}

enum class Tone { Ok, Warn }

/** 直达瓦片：标题灰字在上，真实值在下，右下角状态点。 */
@Composable
private fun DeckTile(
    icon: ImageVector,
    tint: Color,
    title: String,
    value: String,
    tone: Tone?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LocalAppPalette.current
    Column(
        modifier = modifier
            .heightIn(min = 96.dp)
            .clip(RoundedCornerShape(22.dp))
            .glassPanel(cornerRadius = 22.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
            }
            Spacer(Modifier.weight(1f))
            if (tone != null) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (tone == Tone.Ok) p.success else p.warning),
                )
            }
        }
        Column {
            Text(
                text = title,
                style = HigType.caption1,
                color = p.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = value,
                style = HigType.callout.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                ),
                color = p.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 顶部紧凑栏：左车标（换车机）、中档案名 + 状态词、右齿轮（设置抽屉）。 */
@Composable
fun PilotTopBar(
    profileLabel: String?,
    badgeKey: String,
    statusWord: String,
    statusColor: Color,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LocalAppPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(13.dp))
                .clickable(onClick = onOpenProfile),
            contentAlignment = Alignment.Center,
        ) {
            CarBrandBadge(
                badgeKey = badgeKey.ifBlank { "generic" },
                label = profileLabel.orEmpty(),
                size = 30.dp,
                framed = true,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = profileLabel?.takeIf { it.isNotBlank() } ?: stringResource(R.string.app_name),
                style = HigType.headline,
                color = p.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(statusColor))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = statusWord,
                    style = HigType.caption1,
                    color = p.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(p.inset)
                .clickable(onClick = onOpenSettings),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = stringResource(R.string.phone_settings),
                tint = p.text,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

internal fun formatElapsed(millis: Long): String {
    val total = millis / 1000
    val minutes = total / 60
    val seconds = total % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
