package com.seotubepro.app.ui.components

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seotubepro.app.seo.Platform
import com.seotubepro.app.seo.ScoreItem
import com.seotubepro.app.seo.Status
import com.seotubepro.app.ui.theme.Neon

/**
 * Main button: neon red gradient, shrinks while pressed, glows on hover (mouse / stylus),
 * ripple on tap, dimmed when disabled.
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
    val scale by animateFloatAsState(
        if (pressed && enabled) 0.96f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "btnScale",
    )
    val borderColor by animateColorAsState(
        when {
            !enabled -> Neon.Border
            hovered || pressed -> Neon.Gold
            secondary -> Neon.Red.copy(alpha = 0.7f)
            else -> Color.Transparent
        },
        tween(150), label = "btnBorder",
    )
    val shape = RoundedCornerShape(14.dp)
    val bg: Brush = when {
        !enabled -> Brush.horizontalGradient(listOf(Neon.SurfaceHigh, Neon.SurfaceHigh))
        secondary -> Brush.horizontalGradient(
            listOf(if (hovered || pressed) Neon.SurfaceHigh else Neon.Surface, Neon.Surface),
        )
        else -> Neon.RedGradient
    }
    Box(
        modifier = modifier
            .scale(scale)
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(bg, shape)
            .border(BorderStroke(1.5.dp, borderColor), shape)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = Color.White),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = if (enabled) Color.White else Neon.Muted, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) Color.White else Neon.Muted,
            )
        }
    }
}

/** Rounded card with a subtle border. */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Neon.Surface, shape)
            .border(1.dp, Neon.Border, shape)
            .padding(16.dp),
    ) {
        if (title != null) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Neon.Text)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Neon.Muted)
            }
            Spacer(Modifier.height(12.dp))
        }
        content()
    }
}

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
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, color = Neon.Muted.copy(alpha = 0.6f)) } },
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
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Neon.Red,
            unfocusedBorderColor = Neon.Border,
            focusedLabelColor = Neon.Red,
            unfocusedLabelColor = Neon.Muted,
            cursorColor = Neon.Red,
            focusedContainerColor = Neon.Bg,
            unfocusedContainerColor = Neon.Bg,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/** Horizontal platform picker with animated selection. */
@Composable
fun PlatformSelector(selected: Platform, onSelect: (Platform) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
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
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f, label = "chipScale")
    val bg by animateColorAsState(
        when {
            selected -> Neon.Red
            hovered -> Neon.SurfaceHigh
            else -> Neon.Surface
        },
        tween(180), label = "chipBg",
    )
    val border by animateColorAsState(if (selected) Neon.Red else if (hovered) Neon.Muted else Neon.Border, label = "chipBorder")
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .scale(scale)
            .clip(shape)
            .background(bg, shape)
            .border(1.dp, border, shape)
            .clickable(interactionSource = interaction, indication = ripple(), role = Role.Tab, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = if (selected) Color.White else Neon.Text,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 14.sp,
        )
    }
}

/** Animated circular score gauge. */
@Composable
fun ScoreRing(score: Int, modifier: Modifier = Modifier, size: Int = 150) {
    var target by remember { mutableStateOf(0f) }
    LaunchedEffect(score) { target = score / 100f }
    val progress by animateFloatAsState(target, tween(900), label = "ring")
    val color = scoreColor(score)
    Box(modifier = modifier.size(size.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size.dp)) {
            val stroke = 14.dp.toPx()
            val d = this.size.minDimension - stroke
            val tl = Offset(stroke / 2, stroke / 2)
            drawArc(Neon.SurfaceHigh, -90f, 360f, false, tl, Size(d, d), style = Stroke(stroke, cap = StrokeCap.Round))
            drawArc(
                Brush.sweepGradient(listOf(color.copy(alpha = 0.7f), color, color.copy(alpha = 0.7f))),
                -90f, 360f * progress, false, tl, Size(d, d),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${(progress * 100).toInt()}", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = Neon.Text)
            Text("/ 100", fontSize = 12.sp, color = Neon.Muted)
        }
    }
}

fun scoreColor(score: Int): Color = when {
    score >= 85 -> Neon.Good
    score >= 70 -> Color(0xFF84CC16)
    score >= 50 -> Neon.Ok
    else -> Neon.Bad
}

/** One row of the score breakdown. */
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
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(26.dp).clip(CircleShape).background(color.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) { Icon(icon, null, tint = color, modifier = Modifier.size(16.dp)) }
            Spacer(Modifier.width(10.dp))
            Text(item.name, style = MaterialTheme.typography.titleSmall, color = Neon.Text, modifier = Modifier.weight(1f))
            Text(
                "${formatPts(item.earned)} / ${item.max}",
                style = MaterialTheme.typography.titleSmall,
                color = color,
            )
        }
        Spacer(Modifier.height(6.dp))
        // progress bar
        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Neon.SurfaceHigh)) {
            Box(
                Modifier.fillMaxWidth(item.ratio.toFloat().coerceIn(0f, 1f)).height(6.dp)
                    .clip(RoundedCornerShape(3.dp)).background(color),
            )
        }
        item.tips.forEach { tip ->
            Text(
                "• $tip",
                style = MaterialTheme.typography.bodySmall,
                color = Neon.Muted,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            )
        }
    }
}

private fun formatPts(v: Double): String =
    if (v == Math.floor(v)) v.toInt().toString() else "%.1f".format(v)

/** A block of generated text with copy and share actions. */
@Composable
fun CopyBlock(title: String, text: String, modifier: Modifier = Modifier) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    SectionCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Neon.Text, modifier = Modifier.weight(1f))
            SmallAction("Copy", Icons.Filled.Check) {
                clipboard.setText(AnnotatedString(text))
                Toast.makeText(context, "$title copied", Toast.LENGTH_SHORT).show()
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
        Spacer(Modifier.height(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Neon.Text.copy(alpha = 0.92f))
    }
}

@Composable
fun SmallAction(label: String, icon: ImageVector, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val scale by animateFloatAsState(if (pressed) 0.92f else 1f, label = "smallScale")
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .scale(scale)
            .clip(shape)
            .background(if (hovered || pressed) Neon.Red.copy(alpha = 0.25f) else Neon.SurfaceHigh, shape)
            .border(1.dp, if (hovered) Neon.Red else Neon.Border, shape)
            .clickable(interactionSource = interaction, indication = ripple(), role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = Neon.Text, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 12.sp, color = Neon.Text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Checkbox) { onChange(!checked) }
            .padding(vertical = 2.dp),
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
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Switch) { onChange(!checked) }
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Neon.Text, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Neon.Red,
                uncheckedThumbColor = Neon.Muted,
                uncheckedTrackColor = Neon.SurfaceHigh,
                uncheckedBorderColor = Neon.Border,
            ),
        )
    }
}

/** Small coloured notice box. */
@Composable
fun Notice(text: String, color: Color = Neon.Gold, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = Neon.Text,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(color.copy(alpha = 0.12f), shape)
            .border(1.dp, color.copy(alpha = 0.5f), shape)
            .padding(12.dp),
    )
}
