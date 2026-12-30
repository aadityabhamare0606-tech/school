package com.shikhar.scholarship.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.drawArc
import androidx.compose.ui.graphics.drawscope.drawRoundRect
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.{StrokeCap, StrokeWidth}
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shikhar.scholarship.R
import com.shikhar.scholarship.data.Question
import com.shikhar.scholarship.data.Store

/** Press feedback: small scale-down + haptic tick. */
fun Modifier.press(onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) 0.96f else 1f, label = "press")
    val h = LocalHapticFeedback.current
    graphicsLayer { scaleX = s; scaleY = s }
        .clickable(interactionSource = source, indication = null) {
            h.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
        .semantics { contentDescription = ""; role = Role.Button }
}

/** Soft glass card — consistent elevation across app. */
fun Modifier.glass(shape: Shape = RoundedCornerShape(20.dp), elevation: Int = 2) =
    if (C.light)
        background(Color.White.copy(alpha = 0.92f), shape)
            .border(1.dp, C.Outline.copy(alpha = 0.6f), shape)
            .shadow(elevation)
    else
        background(C.SurfaceVariant, shape)
            .border(1.dp, C.Outline.copy(alpha = 0.4f), shape)
            .shadow(elevation)

private fun Modifier.shadow(elevation: Int): Modifier =
    drawBehind {
        val (dp, color) = C.shadow(elevation)
        val blur = dp.toPx() * 0.5f
        drawRoundRect(
            color = color,
            cornerRadius = RoundedCornerShape(20.dp),
            blurRadius = blur,
        )
    }

/** Primary filled button — big touch target (56dp min), accessible. */
@Composable
fun BigButton(
    text: String,
    accent: Color = C.Brand,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    val pressed by remember { mutableIntStateOf(0) }
    Box(
        modifier
            .height(56.dp)
            .fillMaxWidth()
            .graphicsLayer { alpha = if (enabled) 1f else 0.5f }
            .then(if (filled) Modifier.background(accent, shape) else Modifier.glass(shape))
            .border(1.dp, if (filled) Color.Transparent else accent.copy(alpha = 0.3f), shape)
            .then(if (enabled) Modifier.press(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = if (filled) C.OnBrand else C.OnSurface,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

/** Outlined secondary button. */
@Composable
fun OutlineButton(
    text: String,
    accent: Color = C.Brand,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    BigButton(
        text = text,
        accent = accent,
        modifier = modifier,
        filled = false,
        enabled = enabled,
        onClick = onClick,
    )
}

/** Subject chip — color-coded by subject, accessible touch target. */
@Composable
fun SubjectChip(
    subject: String,
    selected: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val accent = C.subjectColor(subject)
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier
            .height(44.dp)
            .background(if (selected) accent else if (C.light) Color.White else C.SurfaceVariant, shape)
            .border(1.dp, if (selected) accent else C.Outline, shape)
            .then(if (onClick != null) Modifier.press(onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (lang == "mr") subject.subjectNameMr else subject.subjectName,
            color = if (selected) C.OnBrand else C.OnSurface,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

/** Answer option button — big, with correct/wrong feedback. */
@Composable
fun OptionButton(
    letter: String,
    text: String,
    selected: Boolean,
    correct: Boolean = false,
    wrong: Boolean = false,
    accent: Color,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    val bg = when {
        correct -> C.Success
        wrong -> C.Error
        selected -> accent.copy(alpha = 0.12f)
        else -> SurfaceColor()
    }
    val borderColor = when {
        correct -> C.Success
        wrong -> C.Error
        selected -> accent
        else -> C.Outline
    }
    Box(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(bg, shape)
            .border(1.5.dp, borderColor, shape)
            .press(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        contentAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(36.dp).background(if (selected || correct || wrong) accent else C.SurfaceVariant, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    letter,
                    color = if (selected || correct || wrong) Color.White else C.OnSurfaceVariant,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.width(14.dp))
            Text(
                text,
                color = if (correct) C.Success else if (wrong) C.Error else C.OnSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SurfaceColor(): Color = if (C.light) Color.White else C.SurfaceVariant

/** Stat tile for report screen — with icon and trend arrow. */
@Composable
fun StatTile(
    value: String,
    label: String,
    accent: Color = C.Brand,
    modifier: Modifier = Modifier,
    subtext: String? = null,
) {
    Column(
        modifier = modifier
            .glass(RoundedCornerShape(18.dp))
            .padding(16.dp)
            .fillMaxWidth(),
    ) {
        Text(value, color = accent, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(label, color = C.OnSurfaceVariant, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        subtext?.let {
            Spacer(Modifier.height(4.dp))
            Text(it, color = C.OnSurfaceVariant.copy(alpha = 0.7f), fontSize = 11.sp)
        }
    }
}

/** Divider line. */
@Composable
fun Divider(modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Row(
        modifier.fillMaxWidth().height(1.dp).background(C.Outline)
    )
}

/** Section header with accent underline. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    accent: Color = C.Brand,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(4.dp).background(accent, RoundedCornerShape(2.dp)),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            title,
            color = C.OnSurface,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** Bottom navigation bar — 4 tabs with active indicator. */
@Composable
fun BottomBar(tab: Int, onTab: (Int) -> Unit) {
    val labels = listOf(
        tx("आजचे सराव", "Practice"),
        tx("डेटा", "Data"),
        tx("अहवाल", "Report"),
        tx("सेटिंग्ज", "Me"),
    )
    val icons = listOf("📘", "📈", "📊", "⚙️")
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(C.Surface.copy(alpha = 0.98f))
            .navigationBarsPadding()
            .padding(vertical = 8.dp)
            .border(top = 1.dp, brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                listOf(C.Outline.copy(alpha = 0.3f), C.Outline.copy(alpha = 0.1f))
            ), shape = RoundedCornerShape(0.dp)),
    ) {
        icons.forEachIndexed { i, ic ->
            val selected = i == tab
            Column(
                Modifier
                    .weight(1f)
                    .press { onTab(i) }
                    .semantics { contentDescription = labels[i]; role = Role.Tab }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    ic,
                    fontSize = 24.sp,
                    modifier = Modifier
                        .alpha(if (selected) 1f else 0.6f)
                        .animateContentSize(tween(durationMillis = 200)),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    labels[i],
                    color = if (selected) C.OnSurface else C.OnSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                )
                if (selected) {
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier.size(6.dp).background(C.Brand, CircleShape),
                    )
                }
            }
        }
    }
}

/** Language toggle chip. */
@Composable
fun LangChip(current: String, code: String, label: String, onClick: () -> Unit) {
    val selected = current == code
    val shape = RoundedCornerShape(16.dp)
    Box(
        Modifier
            .height(44.dp)
            .width(88.dp)
            .background(if (selected) C.Brand else if (C.light) Color.White else C.SurfaceVariant, shape)
            .border(1.dp, if (selected) C.Brand else C.Outline, shape)
            .press(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = if (selected) C.OnBrand else C.OnSurface,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
    }
}

/** Empty state with emoji and message. */
@Composable
fun EmptyState(
    emoji: String,
    title: String,
    sub: String,
    accent: Color = C.Brand,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp)
            .verticalArrangement(androidx.compose.foundation.layout.Arrangement.Center),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(emoji, fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            title,
            color = C.OnSurface,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            sub,
            color = C.OnSurfaceVariant,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
        )
    }
}

/** Circular progress indicator for stats. */
@Composable
fun CircularProgress(
    progress: Float,   // 0..1
    accent: Color = C.Brand,
    size: Dp = 60.dp,
    strokeWidth: Dp = 6.dp,
) {
    val angle = progress * 360f
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val center = size.center
            val radius = (size.minDimension / 2f) - strokeWidth.toPx() / 2f
            val startAngle = -90f
            val sweepAngle = angle.coerceIn(0f, 360f)
            drawArc(
                color = C.Outline.copy(alpha = 0.2f),
                startAngle = startAngle,
                sweepAngle = 360f,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
                useCenter = false,
                style = androidx.compose.ui.graphics.DrawStyle(StrokeCap.Round, StrokeWidth(strokeWidth)),
            )
            drawArc(
                color = accent,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
                useCenter = false,
                style = androidx.compose.ui.graphics.DrawStyle(StrokeCap.Round, StrokeWidth(strokeWidth)),
            )
        }
    }
}

/** Celebration burst — shows when user gets answer right or completes paper. */
@Composable
fun Celebration(
    visible: Boolean,
    onFinished: () -> Unit,
) {
    if (!visible) return
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("🎉", fontSize = 64.sp)
            Spacer(Modifier.height(8.dp))
            Text(tx("शाबास!", "Well done!"), color = C.OnSurface, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
    // Auto-dismiss after animation
    // (caller controls visibility via state)
}

/** Payment dialog — shows UPI pay details. Shared by HomeScreen and MeScreen. */
@Composable
fun PayDialog(
    store: Store,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(C.InverseSurface.copy(alpha = 0.7f))
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glass(RoundedCornerShape(24.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("💳", fontSize = 48.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                tx("UPI द्वारे पेमेंट करा", "Pay via UPI"),
                color = C.OnSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                tx("किंमत : ₹${store.price}", "Amount: ₹${store.price}"),
                color = C.Warning,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(20.dp))
            Text(
                tx("आपला UPI आयडी:", "Your UPI ID:"),
                color = C.OnSurfaceVariant,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                store.upiId.value.ifEmpty { "not_set@upi" },
                color = C.OnSurface,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BigButton(
                    tx("पेमेंट झाले आहे", "Payment Done"),
                    accent = C.Success,
                    Modifier.weight(1f),
                ) { onSuccess() }
                BigButton(
                    tx("रद्द करा", "Cancel"),
                    accent = C.OnSurfaceVariant,
                    Modifier.weight(1f),
                    filled = false,
                ) { onDismiss() }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                tx("पैसे येण्यावर त्वरीत अनलॉक करेल.", "Unlocks instantly after payment is received."),
                color = C.OnSurfaceVariant,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Premium info dialog — what you get. */
@Composable
fun PremiumInfoDialog(
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(C.InverseSurface.copy(alpha = 0.7f))
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glass(RoundedCornerShape(24.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("💎", fontSize = 48.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                tx("प्रीमियम अनलॉक", "Premium Unlock"),
                color = C.OnSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val features = listOf(
                    tx("सर्व ३० पेपर उपलब्ध", "All 30 practice papers"),
                    tx("मागील वर्षाचे पेपर", "Previous year papers"),
                    tx("विस्तृत प्रगती अहवाल", "Detailed progress reports"),
                    tx("कमजोर घटकांचा अंदाज", "Weak topic analysis"),
                )
                features.forEach { f ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("✓", color = C.Success, fontSize = 16.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(f, color = C.OnSurfaceVariant, fontSize = 14.sp)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            BigButton(
                tx("समजलं", "Got it"),
                accent = C.Brand,
                Modifier.fillMaxWidth(),
            ) { onDismiss() }
        }
    }
}