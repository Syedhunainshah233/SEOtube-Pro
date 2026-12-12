package com.seotubepro.app.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.State
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seotubepro.app.seo.Platform
import com.seotubepro.app.seo.ScoreItem
import com.seotubepro.app.seo.Status
import com.seotubepro.app.ui.theme.Neon
import kotlinx.coroutines.delay

// ------------------------------------------------------------------ effects

/** A looping 0..1 value used for shimmer sweeps. Read it only inside draw lambdas. */
@Composable
fun rememberShimmer(durationMs: Int = 2600): State<Float> {
    val t = rememberInfiniteTransition(label = "shimmer")
    return t.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(tween(durationMs, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerX",
    )
}

/** Draws a soft diagonal light sweep over the content. */
fun Modifier.shimmerSweep(progress: State<Float>, strength: Float = 0.28f): Modifier = drawWithContent {
    drawContent()
    val x = progress.value * size.width
    val band = size.width * 0.35f
    drawRect(
        Brush.linearGradient(
            listOf(Color.Transparent, Color.White.copy(alpha = strength), Color.Transparent),
            start = Offset(x - band, 0f),
            end = Offset(x, size.height),
        ),
    )
}

/** Fades and slides content up when it first appears; [index] staggers a list. */
@Composable
fun Modifier.appear(index: Int = 0): Modifier {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 70L)
        a.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
    }
    return this.graphicsLayer {
        alpha = a.value
        translationY = (1f - a.value) * 36.dp.toPx()
    }
}

/** Soft, slightly red-tinted card shadow. */
fun Modifier.softShadow(radius: Dp = 18.dp, corner: Dp = 24.dp, tint: Color = Neon.Red): Modifier =
    shadow(
        elevation = radius,
        shape = RoundedCornerShape(corner),
        ambientColor = tint.copy(alpha = 0.10f),
        spotColor = tint.copy(alpha = 0.16f),
        clip = false,
    )

/** Light background with blurred brand-colour glows at the top. */
@Composable
fun AuroraBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier
            .fillMaxSize()
            .background(Neon.Bg)
            .drawBehind {
                drawCircle(
                    Brush.radialGradient(
                        listOf(Neon.Red.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.05f, size.height * 0.02f),
                        radius = size.width * 0.9f,
                    ),
                    radius = size.width * 0.9f,
                    center = Offset(size.width * 0.05f, size.height * 0.02f),
                )
                drawCircle(
                    Brush.radialGradient(
                        listOf(Neon.Orange.copy(alpha = 0.13f), Color.Transparent),
                        center = Offset(size.width * 0.95f, size.height * 0.12f),
                        radius = size.width * 0.8f,
                    ),
                    radius = size.width * 0.8f,
                    center = Offset(size.width * 0.95f, size.height * 0.12f),
                )
                drawCircle(
                    Brush.radialGradient(
                        listOf(Neon.Gold.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.75f),
                        radius = size.width,
                    ),
                    radius = size.width,
                    center = Offset(size.width * 0.5f, size.height * 0.75f),
                )
            },
        content = content,
    )
}

// ------------------------------------------------------------------ hero

/** Big gradient banner at the top of each screen, with floating shapes and a light sweep. */
@Composable
fun HeroCard(
    title: String,
    subtitle: String,
    badge: String,
    modifier: Modifier = Modifier,
    iconRes: Int? = null,
) {
    val shimmer = rememberShimmer(3200)
    val float = rememberInfiniteTransition(label = "heroFloat").animateFloat(
        initialValue = -6f, targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "heroFloatY",
    )
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier
            .fillMaxWidth()
            .softShadow(radius = 22.dp, corner = 28.dp)
            .clip(shape)
            .background(Neon.Hero, shape)
            .drawBehind {
                drawCircle(Color.White.copy(alpha = 0.12f), radius = size.height * 0.75f, center = Offset(size.width * 1.02f, -size.height * 0.05f))
                drawCircle(Color.White.copy(alpha = 0.08f), radius = size.height * 0.45f, center = Offset(size.width * 0.78f, size.height * 1.05f))
                drawCircle(Color.White.copy(alpha = 0.10f), radius = size.height * 0.12f, center = Offset(size.width * 0.08f, size.height * 0.15f))
            }
            .shimmerSweep(shimmer, 0.22f)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    badge.uppercase(),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.22f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
                Spacer(Modifier.height(10.dp))
                Text(title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
            }
            if (iconRes != null) {
                Spacer(Modifier.width(12.dp))
                Image(
                    painterResource(iconRes), contentDescription = null,
                    modifier = Modifier
                        .size(84.dp)
                        .graphicsLayer { translationY = float.value.dp.toPx(); rotationZ = float.value * 0.4f },
                )
            }
        }
    }
}

// ------------------------------------------------------------------ buttons

/**
 * Main button: brand gradient pill with a light sweep and coloured glow. Shrinks with a spring
 * while pressed, glows brighter on hover/focus, ripples on tap and dims when disabled.
 */
@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    secondary: Boolean = false,
    icon: ImageVector? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        if (pressed && enabled) 0.95f else if (hovered && enabled) 1.02f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "btnScale",
    )
    val glow by animateDpAsState(
        when {
            !enabled || secondary -> 0.dp
            pressed -> 4.dp
            hovered || focused -> 22.dp
            else -> 14.dp
        },
        label = "btnGlow",
    )
    val borderColor by animateColorAsState(
        when {
            !enabled -> Neon.Border
            secondary && (hovered || pressed || focused) -> Neon.Red
            secondary -> Neon.Border
            focused -> Neon.Gold
            else -> Color.Transparent
        },
        tween(160), label = "btnBorder",
    )
    val secondaryBg by animateColorAsState(
        if (hovered || pressed) Color(0xFFFFF0F2) else Neon.Surface, tween(160), label = "btnBg",
    )
    val shimmer = rememberShimmer()
    val shape = RoundedCornerShape(18.dp)
    val contentColor = when {
        !enabled -> Neon.Muted
        secondary -> Neon.Red
        else -> Color.White
    }
    Box(
        modifier = modifier
            .scale(scale)
            .shadow(glow, shape, ambientColor = Neon.Red.copy(alpha = 0.4f), spotColor = Neon.Red.copy(alpha = 0.55f), clip = false)
            .heightIn(min = 54.dp)
            .clip(shape)
            .then(
                when {
                    !enabled -> Modifier.background(Neon.SurfaceAlt, shape)
                    secondary -> Modifier.background(secondaryBg, shape)
                    else -> Modifier.background(Neon.BrandHorizontal, shape).shimmerSweep(shimmer, 0.25f)
                },
            )
            .border(1.5.dp, borderColor, shape)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = if (secondary) Neon.Red else Color.White),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 15.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = MaterialTheme.typography.labelLarge, color = contentColor, maxLines = 1)
        }
    }
}

// ------------------------------------------------------------------ cards

/** White rounded card with a soft tinted shadow. */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    icon: ImageVector? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .softShadow()
            .clip(shape)
            .background(Neon.Surface, shape)
            .border(1.dp, Neon.Border.copy(alpha = 0.7f), shape)
            .padding(18.dp),
    ) {
        if (title != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    IconBadge(icon)
                    Spacer(Modifier.width(12.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = Neon.Text)
                    if (subtitle != null) {
                        Spacer(Modifier.height(2.dp))
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Neon.Muted)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        content()
    }
}

/** Gradient rounded square holding an icon. */
@Composable
fun IconBadge(icon: ImageVector, size: Dp = 40.dp) {
    Box(
        Modifier
            .size(size)
            .shadow(8.dp, RoundedCornerShape(12.dp), spotColor = Neon.Red.copy(alpha = 0.5f), ambientColor = Neon.Red.copy(alpha = 0.3f))
            .clip(RoundedCornerShape(12.dp))
            .background(Neon.Brand),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(size * 0.5f)) }
}

// ------------------------------------------------------------------ inputs

@Composable
fun NeonTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    counterMax: Int? = null,
    leadingIcon: ImageVector? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, color = Neon.Muted.copy(alpha = 0.6f)) } },
        leadingIcon = leadingIcon?.let { { Icon(it, null, tint = Neon.Muted) } },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        supportingText = counterMax?.let {
            {
                Text(
                    "${value.length} / $it",
                    color = if (value.length > it) Neon.Bad else Neon.Muted,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Neon.Red,
            unfocusedBorderColor = Color.Transparent,
            focusedLabelColor = Neon.Red,
            unfocusedLabelColor = Neon.Muted,
            cursorColor = Neon.Red,
            focusedContainerColor = Neon.Surface,
            unfocusedContainerColor = Neon.SurfaceAlt,
            focusedTextColor = Neon.Text,
            unfocusedTextColor = Neon.Text,
            focusedLeadingIconColor = Neon.Red,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/** Horizontal platform picker. */
@Composable
fun PlatformSelector(selected: Platform, onSelect: (Platform) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Platform.entries.forEach { p ->
            PillChip(text = p.label, selected = p == selected, onClick = { onSelect(p) })
        }
    }
}

@Composable
fun PillChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val scale by animateFloatAsState(if (pressed) 0.93f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "chipScale")
    val selAlpha by animateFloatAsState(if (selected) 1f else 0f, tween(220), label = "chipSel")
    val textColor by animateColorAsState(if (selected) Color.White else Neon.Text, tween(220), label = "chipText")
    val border by animateColorAsState(
        if (selected) Color.Transparent else if (hovered) Neon.Red.copy(alpha = 0.5f) else Neon.Border,
        label = "chipBorder",
    )
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .scale(scale)
            .shadow(if (selected) 10.dp else 0.dp, shape, spotColor = Neon.Red.copy(alpha = 0.5f), ambientColor = Neon.Red.copy(alpha = 0.3f), clip = false)
            .clip(shape)
            .background(if (hovered && !selected) Color(0xFFFFF0F2) else Neon.Surface, shape)
            .background(Neon.BrandHorizontal, shape, alpha = selAlpha)
            .border(1.dp, border, shape)
            .clickable(interactionSource = interaction, indication = ripple(), role = Role.Tab, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = textColor, fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val bg by animateColorAsState(if (checked) Color(0xFFFFF0F2) else Color.Transparent, label = "checkBg")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(role = Role.Checkbox) { onChange(!checked) }
            .padding(end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onChange,
            colors = CheckboxDefaults.colors(checkedColor = Neon.Red, uncheckedColor = Neon.Muted, checkmarkColor = Color.White),
        )
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Neon.Text)
    }
}

@Composable
fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Switch) { onChange(!checked) }
            .padding(vertical = 6.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Neon.Text, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Neon.Red,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Neon.Border,
                uncheckedBorderColor = Neon.Border,
            ),
        )
    }
}

/** Small tinted notice box. */
@Composable
fun Notice(text: String, color: Color = Neon.Gold, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(color.copy(alpha = 0.10f), shape)
            .border(1.dp, color.copy(alpha = 0.35f), shape)
            .padding(14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(Icons.Filled.Info, null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = Neon.Text)
    }
}

// ------------------------------------------------------------------ score

/** Animated circular gauge with a gradient arc and counting number. */
@Composable
fun ScoreRing(score: Int, modifier: Modifier = Modifier, size: Int = 170) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(score) { anim.animateTo(score / 100f, tween(1100, easing = FastOutSlowInEasing)) }
    val color = scoreColor(score)
    Box(modifier = modifier.size(size.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size.dp)) {
            val stroke = 16.dp.toPx()
            val d = this.size.minDimension - stroke
            val tl = Offset(stroke / 2, stroke / 2)
            drawCircle(color.copy(alpha = 0.08f), radius = this.size.minDimension / 2 - stroke)
            drawArc(Neon.SurfaceAlt, -90f, 360f, false, tl, Size(d, d), style = Stroke(stroke, cap = StrokeCap.Round))
            drawArc(
                Brush.sweepGradient(listOf(color.copy(alpha = 0.55f), color, color)),
                -90f, 360f * anim.value, false, tl, Size(d, d),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${(anim.value * 100).toInt()}", fontSize = 46.sp, fontWeight = FontWeight.ExtraBold, color = Neon.Text)
            Text("out of 100", fontSize = 12.sp, color = Neon.Muted)
        }
    }
}

fun scoreColor(score: Int): Color = when {
    score >= 85 -> Neon.Good
    score >= 70 -> Color(0xFF65A30D)
    score >= 50 -> Neon.Ok
    else -> Neon.Bad
}

/** One row of the score breakdown, with an animated bar. */
@Composable
fun ScoreItemRow(item: ScoreItem) {
    val color = when (item.status) {
        Status.GOOD -> Neon.Good
        Status.OK -> Neon.Ok
        Status.BAD -> Neon.Bad
    }
    val icon = when (item.status) {
        Status.GOOD -> Icons.Filled.Check
        Status.OK -> Icons.Filled.Info
        Status.BAD -> Icons.Filled.Close
    }
    val bar = remember { Animatable(0f) }
    LaunchedEffect(item) { bar.animateTo(item.ratio.toFloat().coerceIn(0f, 1f), tween(900, delayMillis = 200, easing = FastOutSlowInEasing)) }
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(28.dp).clip(CircleShape).background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) { Icon(icon, null, tint = color, modifier = Modifier.size(16.dp)) }
            Spacer(Modifier.width(10.dp))
            Text(item.name, style = MaterialTheme.typography.titleSmall, color = Neon.Text, modifier = Modifier.weight(1f))
            Text(
                "${formatPts(item.earned)} / ${item.max}",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = color,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(color.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 3.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Neon.SurfaceAlt)) {
            Box(
                Modifier.fillMaxWidth(bar.value).height(8.dp).clip(RoundedCornerShape(4.dp))
                    .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.6f), color))),
            )
        }
        item.tips.forEach { tip ->
            Row(Modifier.padding(start = 2.dp, top = 6.dp)) {
                Box(Modifier.padding(top = 7.dp).size(5.dp).clip(CircleShape).background(color.copy(alpha = 0.7f)))
                Spacer(Modifier.width(8.dp))
                Text(tip, style = MaterialTheme.typography.bodySmall, color = Neon.Muted)
            }
        }
    }
}

private fun formatPts(v: Double): String =
    if (v == Math.floor(v)) v.toInt().toString() else "%.1f".format(v)

// ------------------------------------------------------------------ copy

/** A block of generated text with animated copy and share actions. */
@Composable
fun CopyBlock(title: String, text: String, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) { if (copied) { delay(1600); copied = false } }
    SectionCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) { IconBadge(icon, 34.dp); Spacer(Modifier.width(10.dp)) }
            Text(title, style = MaterialTheme.typography.titleMedium, color = Neon.Text, modifier = Modifier.weight(1f))
            AnimatedContent(
                targetState = copied,
                transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.7f)) togetherWith fadeOut() },
                label = "copied",
            ) { isCopied ->
                if (isCopied) {
                    SmallAction("Copied", Icons.Filled.Done, filled = true) {}
                } else {
                    SmallAction("Copy", Icons.Filled.Check) {
                        clipboard.setText(AnnotatedString(text))
                        copied = true
                        Toast.makeText(context, "$title copied", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            SmallAction("Share", Icons.Filled.Share) {
                val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(android.content.Intent.EXTRA_TEXT, text)
                }
                context.startActivity(android.content.Intent.createChooser(send, title))
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = Neon.Text,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Neon.SurfaceAlt)
                .padding(14.dp),
        )
    }
}

@Composable
fun SmallAction(label: String, icon: ImageVector, filled: Boolean = false, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "smallScale")
    val shape = RoundedCornerShape(12.dp)
    val active = filled || hovered || pressed
    Row(
        modifier = Modifier
            .scale(scale)
            .clip(shape)
            .then(if (filled) Modifier.background(Neon.Good, shape) else Modifier.background(if (active) Color(0xFFFFE8EC) else Neon.SurfaceAlt, shape))
            .clickable(interactionSource = interaction, indication = ripple(), role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val tint = if (filled) Color.White else Neon.Red
        Icon(icon, null, tint = tint, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, fontSize = 12.sp, color = if (filled) Color.White else Neon.Text, fontWeight = FontWeight.Bold)
    }
}

/** Little numbered dot used in lists. */
@Composable
fun NumberDot(n: Int) {
    Box(
        Modifier.size(28.dp).clip(CircleShape).background(Neon.Brand).offset(),
        contentAlignment = Alignment.Center,
    ) { Text("$n", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
}
