package id.gurusobat.socraticmath.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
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
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.gurusobat.socraticmath.data.InferenceSourceType
import id.gurusobat.socraticmath.data.LocalAppStrings
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pipeline-mapped state machine for the Guru-Sobat tutor avatar.
 */
enum class TutorAvatarState {
    IDLE,
    LISTENING,
    THINKING_LOCAL,
    THINKING_CLOUD,
    CELEBRATING
}

/**
 * Tactile haptics paired intentionally with key educational micro-interactions.
 */
class GuruSobatHaptics(private val view: View) {
    /** Soft tick when streaming begins or tapping math symbols. */
    fun softTick() {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    /** Crisp confirmation tap when selecting a quick chip, sending a message, or toggling voice. */
    fun confirmTap() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.KEYBOARD_TAP
        }
        view.performHapticFeedback(code)
    }

    /** Double-pulse tactile reward when unlocking a mastery milestone. */
    suspend fun doublePulse() {
        confirmTap()
        delay(95L)
        val second = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(second)
    }

    /** Subtle reject nudge when an anti-cheat guardrail intercepts a shortcut attempt. */
    fun guardrailBuzz() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(code)
    }
}

@Composable
fun rememberGuruSobatHaptics(): GuruSobatHaptics {
    val view = LocalView.current
    return remember(view) { GuruSobatHaptics(view) }
}

/**
 * Spring-physics press scale micro-interaction for chips, keys, and action buttons.
 */
fun Modifier.springPressScale(
    enabled: Boolean = true,
    pressedScale: Float = 0.94f
): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "springPressScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            while (true) {
                awaitPointerEventScope {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    waitForUpOrCancellation()
                    isPressed = false
                }
            }
        }
}

/**
 * State-driven lightweight vector Tutor Avatar state machine rendered at 60fps via Canvas.
 *
 * States:
 * - IDLE: gentle breathing + subtle blinking eyes
 * - LISTENING: reactive pulsing audio halo + oscillating waveform bars
 * - THINKING_LOCAL: fast, crisp emerald orbital pulse (Gemini Nano on-device)
 * - THINKING_CLOUD: deeper, slower aurora swirl (Firebase AI Logic Cloud)
 * - CELEBRATING: joyful spring bounce + golden radiating sparkles
 */
@Composable
fun TutorAvatarStateMachine(
    state: TutorAvatarState,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "tutorAvatarLoop")

    val breathPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )

    val blinkPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )

    val fastOrbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fastOrbit"
    )

    val slowAuroraAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "slowAurora"
    )

    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave"
    )

    val celebrateScale by animateFloatAsState(
        targetValue = if (state == TutorAvatarState.CELEBRATING) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = 0.45f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "celebrateScale"
    )

    val coreColor by animateColorAsState(
        targetValue = when (state) {
            TutorAvatarState.IDLE -> GuruSobatColors.BiruIndigoContainer
            TutorAvatarState.LISTENING -> Color(0xFFB91C1C)
            TutorAvatarState.THINKING_LOCAL -> GuruSobatColors.ZamrudNano
            TutorAvatarState.THINKING_CLOUD -> GuruSobatColors.BiruIndigo
            TutorAvatarState.CELEBRATING -> GuruSobatColors.KunyitNusantara
        },
        animationSpec = tween(320),
        label = "coreColor"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                val idleBreath = if (state == TutorAvatarState.IDLE) 1f + (breathPhase * 0.035f) else 1f
                scaleX = idleBreath * celebrateScale
                scaleY = idleBreath * celebrateScale
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val baseRadius = (minOf(w, h) / 2f) * 0.80f

            // Outer ambient ring per state
            when (state) {
                TutorAvatarState.IDLE -> {
                    drawCircle(
                        color = GuruSobatColors.BiruIndigo.copy(alpha = 0.10f + breathPhase * 0.06f),
                        radius = baseRadius * (1.12f + breathPhase * 0.05f),
                        center = Offset(cx, cy)
                    )
                }

                TutorAvatarState.LISTENING -> {
                    val pulse = 0.5f + 0.5f * sin(wavePhase)
                    drawCircle(
                        color = Color(0xFFEF4444).copy(alpha = 0.16f + pulse * 0.14f),
                        radius = baseRadius * (1.16f + pulse * 0.12f),
                        center = Offset(cx, cy)
                    )
                }

                TutorAvatarState.THINKING_LOCAL -> {
                    // Fast crisp emerald orbital pulse
                    val strokeW = (w * 0.085f).coerceAtLeast(2f)
                    drawCircle(
                        color = GuruSobatColors.ZamrudFixedDim.copy(alpha = 0.25f),
                        radius = baseRadius * 1.15f,
                        center = Offset(cx, cy),
                        style = Stroke(width = strokeW * 0.7f)
                    )
                    rotate(degrees = fastOrbitAngle, pivot = Offset(cx, cy)) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    GuruSobatColors.ZamrudFixedDim,
                                    GuruSobatColors.ZamrudSoft
                                ),
                                center = Offset(cx, cy)
                            ),
                            startAngle = 0f,
                            sweepAngle = 210f,
                            useCenter = false,
                            topLeft = Offset(cx - baseRadius * 1.15f, cy - baseRadius * 1.15f),
                            size = Size(baseRadius * 2.30f, baseRadius * 2.30f),
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    }
                }

                TutorAvatarState.THINKING_CLOUD -> {
                    // Deeper, slower multi-stop aurora swirl
                    val strokeW = (w * 0.095f).coerceAtLeast(2.2f)
                    rotate(degrees = slowAuroraAngle, pivot = Offset(cx, cy)) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    GuruSobatColors.BiruIndigo,
                                    GuruSobatColors.LangitFrontier,
                                    GuruSobatColors.ZamrudFixedDim,
                                    Color(0xFF90A8FF),
                                    GuruSobatColors.BiruIndigo
                                ),
                                center = Offset(cx, cy)
                            ),
                            radius = baseRadius * 1.16f,
                            center = Offset(cx, cy),
                            style = Stroke(width = strokeW)
                        )
                    }
                }

                TutorAvatarState.CELEBRATING -> {
                    // Golden celebration halo + radiating sparkles
                    drawCircle(
                        color = GuruSobatColors.KunyitBadge.copy(alpha = 0.24f),
                        radius = baseRadius * 1.24f,
                        center = Offset(cx, cy)
                    )
                    for (i in 0 until 6) {
                        val angleRad = ((i * 60f) + slowAuroraAngle * 0.5f) * (PI / 180.0)
                        val dist = baseRadius * (1.08f + 0.14f * sin(wavePhase + i))
                        val sx = cx + (cos(angleRad) * dist).toFloat()
                        val sy = cy + (sin(angleRad) * dist).toFloat()
                        drawCircle(
                            color = if (i % 2 == 0) GuruSobatColors.KunyitBadge else GuruSobatColors.ZamrudFixedDim,
                            radius = (w * 0.055f).coerceAtLeast(1.5f),
                            center = Offset(sx, sy)
                        )
                    }
                }
            }

            // Core avatar circle
            drawCircle(
                color = coreColor,
                radius = baseRadius,
                center = Offset(cx, cy)
            )

            // Inner expressive vector motif per state
            when (state) {
                TutorAvatarState.LISTENING -> {
                    // 3 reactive vertical waveform bars
                    val barWidth = w * 0.085f
                    val spacing = w * 0.14f
                    val heights = listOf(
                        0.26f + 0.20f * sin(wavePhase),
                        0.34f + 0.24f * sin(wavePhase + 1.3f),
                        0.26f + 0.20f * sin(wavePhase + 2.6f)
                    )
                    heights.forEachIndexed { i, frac ->
                        val bh = baseRadius * 1.45f * frac.coerceIn(0.18f, 0.72f)
                        val bx = cx + (i - 1) * spacing - barWidth / 2f
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(bx, cy - bh / 2f),
                            size = Size(barWidth, bh),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                        )
                    }
                }

                TutorAvatarState.THINKING_LOCAL, TutorAvatarState.THINKING_CLOUD -> {
                    // Subtle orbiting neural nodes inside core
                    val dotR = (w * 0.07f).coerceAtLeast(1.8f)
                    val angle = if (state == TutorAvatarState.THINKING_LOCAL) fastOrbitAngle else slowAuroraAngle
                    val accent = if (state == TutorAvatarState.THINKING_LOCAL) {
                        GuruSobatColors.ZamrudSoft
                    } else {
                        Color(0xFFBFDBFE)
                    }
                    for (i in 0 until 3) {
                        val rad = ((angle + i * 120f) * PI / 180.0)
                        val r = baseRadius * 0.42f
                        drawCircle(
                            color = if (i == 0) Color.White else accent,
                            radius = if (i == 0) dotR * 1.15f else dotR * 0.85f,
                            center = Offset(cx + (cos(rad) * r).toFloat(), cy + (sin(rad) * r).toFloat())
                        )
                    }
                }

                TutorAvatarState.CELEBRATING -> {
                    // Happy upward arc eyes + golden smile sparkle
                    val eyeOffsetX = baseRadius * 0.32f
                    val eyeY = cy - baseRadius * 0.10f
                    val eyeR = baseRadius * 0.17f
                    val strokeW = (w * 0.075f).coerceAtLeast(1.8f)
                    drawArc(
                        color = Color.White,
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(cx - eyeOffsetX - eyeR, eyeY - eyeR),
                        size = Size(eyeR * 2f, eyeR * 2f),
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White,
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(cx + eyeOffsetX - eyeR, eyeY - eyeR),
                        size = Size(eyeR * 2f, eyeR * 2f),
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    // Smile arc
                    drawArc(
                        color = GuruSobatColors.KunyitSoft,
                        startAngle = 20f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(cx - baseRadius * 0.34f, cy - baseRadius * 0.12f),
                        size = Size(baseRadius * 0.68f, baseRadius * 0.56f),
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }

                TutorAvatarState.IDLE -> {
                    // Friendly owl-inspired Socratic eyes with natural periodic blink
                    val isBlinking = blinkPhase > 0.93f
                    val eyeOffsetX = baseRadius * 0.30f
                    val eyeY = cy - baseRadius * 0.04f
                    val eyeRadius = (baseRadius * 0.14f).coerceAtLeast(1.8f)
                    val eyeColor = Color(0xFFDBE4FF)
                    if (isBlinking) {
                        val lineW = (w * 0.065f).coerceAtLeast(1.5f)
                        drawLine(
                            color = eyeColor,
                            start = Offset(cx - eyeOffsetX - eyeRadius, eyeY),
                            end = Offset(cx - eyeOffsetX + eyeRadius, eyeY),
                            strokeWidth = lineW,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = eyeColor,
                            start = Offset(cx + eyeOffsetX - eyeRadius, eyeY),
                            end = Offset(cx + eyeOffsetX + eyeRadius, eyeY),
                            strokeWidth = lineW,
                            cap = StrokeCap.Round
                        )
                    } else {
                        drawCircle(color = eyeColor, radius = eyeRadius, center = Offset(cx - eyeOffsetX, eyeY))
                        drawCircle(color = eyeColor, radius = eyeRadius, center = Offset(cx + eyeOffsetX, eyeY))
                    }
                    // Subtle warm smile
                    drawArc(
                        color = Color(0xFF90A8FF),
                        startAngle = 25f,
                        sweepAngle = 130f,
                        useCenter = false,
                        topLeft = Offset(cx - baseRadius * 0.28f, cy + baseRadius * 0.02f),
                        size = Size(baseRadius * 0.56f, baseRadius * 0.36f),
                        style = Stroke(width = (w * 0.06f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                    )
                }
            }
        }
    }
}

/**
 * Spring-physics directional entrance wrapper for chat bubbles.
 * Uses dampingRatio = 0.8f so new messages settle smoothly without jitter.
 */
@Composable
fun SpringChatBubbleEntrance(
    isUser: Boolean,
    animateOnMount: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val progress = remember { Animatable(if (animateOnMount) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (animateOnMount) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.8f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = p.coerceIn(0f, 1f)
            val horizontalDir = if (isUser) 1f else -1f
            translationX = (1f - p) * 26f * horizontalDir
            translationY = (1f - p) * 18f
            val scale = 0.96f + 0.04f * p
            scaleX = scale
            scaleY = scale
        }
    ) {
        content()
    }
}

/**
 * Smooth token streaming text renderer:
 * - Shows a refined Local/Cloud Handoff Shimmer Micro-State while waiting for the first token.
 * - Reveals incoming paragraph/line chunks with a smooth 150ms vertical + opacity fade-in.
 * - Displays a gentle breathing cursor dot while streaming is active.
 */
@Composable
fun SmoothStreamingText(
    text: String,
    isStreaming: Boolean,
    isLocalInference: Boolean,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = GuruSobatColors.TintaSamudra,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current

    if (isStreaming && text.isBlank()) {
        HandoffShimmerMicroState(
            label = if (isLocalInference) strings.thinkingLocalShimmer else strings.thinkingCloudShimmer,
            isLocal = isLocalInference,
            modifier = modifier
        )
        return
    }

    val chunks = remember(text) {
        text.split("\n").ifEmpty { listOf(text) }
    }

    val cursorInfinite = rememberInfiniteTransition(label = "streamCursor")
    val cursorAlpha by cursorInfinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursorAlpha"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier.animateContentSize(
            animationSpec = spring(
                dampingRatio = 0.85f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    ) {
        chunks.forEachIndexed { idx, line ->
            val isLastLine = idx == chunks.lastIndex
            key(idx) {
                StreamingChunkLine(
                    line = line,
                    animateReveal = isStreaming,
                    showTrailingDot = isStreaming && isLastLine,
                    dotAlpha = cursorAlpha,
                    dotColor = if (isLocalInference) GuruSobatColors.ZamrudNano else GuruSobatColors.LangitFrontier,
                    style = style,
                    color = color
                )
            }
        }
    }
}

@Composable
private fun StreamingChunkLine(
    line: String,
    animateReveal: Boolean,
    showTrailingDot: Boolean,
    dotAlpha: Float,
    dotColor: Color,
    style: TextStyle,
    color: Color
) {
    val reveal = remember { Animatable(if (animateReveal) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (animateReveal) {
            reveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
            )
        }
    }

    if (line.isEmpty()) {
        Spacer(modifier = Modifier.height(6.dp))
    } else {
        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.graphicsLayer {
                alpha = reveal.value
                translationY = (1f - reveal.value) * 8f
            }
        ) {
            Text(
                text = line,
                style = style,
                color = color,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (showTrailingDot) {
                Spacer(modifier = Modifier.width(5.dp))
                Box(
                    modifier = Modifier
                        .padding(bottom = 5.dp)
                        .size(6.dp)
                        .alpha(dotAlpha)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }
    }
}

/**
 * Smooth Handoff Shimmer Micro-State shown between prompt submission and first token.
 * Differentiates instant on-device Nano (emerald) from deep Cloud reasoning (aurora).
 */
@Composable
fun HandoffShimmerMicroState(
    label: String,
    isLocal: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "handoffShimmer")
    val shimmerOffset by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isLocal) 950 else 1450, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )

    val baseTint = if (isLocal) GuruSobatColors.ZamrudSoft else GuruSobatColors.LangitSoft
    val highlightTint = if (isLocal) GuruSobatColors.ZamrudFixedDim else Color(0xFF93C5FD)

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            baseTint.copy(alpha = 0.35f),
            highlightTint.copy(alpha = 0.70f),
            baseTint.copy(alpha = 0.35f)
        ),
        start = Offset(shimmerOffset * 260f, 0f),
        end = Offset(shimmerOffset * 260f + 180f, 60f)
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(7.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (isLocal) GuruSobatColors.ZamrudNano else GuruSobatColors.LangitFrontier
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(shimmerBrush)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.68f)
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(shimmerBrush)
        )
    }
}

/**
 * Live telemetry badge with pulsing status dot during inference and smooth latency reveal.
 */
@Composable
fun AnimatedTelemetryBadge(
    sourceType: InferenceSourceType,
    latencyMs: Long?,
    isStreaming: Boolean,
    modifier: Modifier = Modifier
) {
    val isNano = sourceType == InferenceSourceType.ON_DEVICE ||
        sourceType == InferenceSourceType.LOCAL_SIMULATION
    val isGuardrail = sourceType == InferenceSourceType.GUARDRAIL

    val infinite = rememberInfiniteTransition(label = "telemetryPulse")
    val dotAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isNano) 550 else 900, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )

    val bgColor by animateColorAsState(
        targetValue = when {
            isGuardrail -> GuruSobatColors.KunyitSoft
            isNano -> GuruSobatColors.ZamrudSoft.copy(alpha = 0.65f)
            else -> GuruSobatColors.SurfaceContainerHigh
        },
        animationSpec = tween(250),
        label = "badgeBg"
    )
    val dotColor by animateColorAsState(
        targetValue = when {
            isGuardrail -> GuruSobatColors.KunyitNusantara
            isNano -> GuruSobatColors.ZamrudNano
            else -> GuruSobatColors.LangitFrontier
        },
        animationSpec = tween(250),
        label = "badgeDot"
    )
    val textColor by animateColorAsState(
        targetValue = when {
            isGuardrail -> GuruSobatColors.OnSecondaryFixed
            isNano -> GuruSobatColors.OnTertiaryFixed
            else -> GuruSobatColors.BiruIndigo
        },
        animationSpec = tween(250),
        label = "badgeText"
    )

    val badgeText = buildString {
        append(
            when {
                isGuardrail -> "Socratic Guard"
                isNano -> "Nano"
                else -> "Cloud"
            }
        )
        if (latencyMs != null && !isStreaming) {
            append(" • ${latencyMs}ms")
        }
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bgColor,
        modifier = modifier.animateContentSize(spring(dampingRatio = 0.8f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .alpha(if (isStreaming) dotAlpha else 1f)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = badgeText,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

/**
 * Morph-to-Waveform voice input button:
 * Smoothly expands from a 38.dp mic icon into an animated live waveform pill while listening.
 */
@Composable
fun MorphingVoiceButton(
    isListening: Boolean,
    enabled: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillWidth by animateDpAsState(
        targetValue = if (isListening) 64.dp else 38.dp,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "voicePillWidth"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isListening) Color(0xFFDC2626).copy(alpha = 0.14f) else Color.Transparent,
        animationSpec = tween(220),
        label = "voiceBg"
    )

    val waveInfinite = rememberInfiniteTransition(label = "voiceWave")
    val phase by waveInfinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(680, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "voiceWavePhase"
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = if (isListening) BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.35f)) else null,
        modifier = modifier
            .height(38.dp)
            .width(pillWidth)
            .springPressScale(enabled = enabled)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = isListening,
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.85f, animationSpec = tween(180)))
                        .togetherWith(fadeOut(tween(140)) + scaleOut(targetScale = 0.85f, animationSpec = tween(140)))
                },
                label = "voiceIconMorph"
            ) { listening ->
                if (listening) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        // 3 live reactive waveform bars
                        listOf(0f, 1.4f, 2.8f).forEach { offset ->
                            val barH = (7f + 8f * (0.5f + 0.5f * sin(phase + offset))).dp
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(barH)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(0xFFDC2626))
                            )
                        }
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = contentDescription,
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = contentDescription,
                        tint = if (enabled) GuruSobatColors.BiruIndigo else GuruSobatColors.Outline,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private data class ConfettiParticle(
    val xFraction: Float,
    val vx: Float,
    val vy: Float,
    val sizeDp: Float,
    val rotationSpeed: Float,
    val color: Color,
    val isCircle: Boolean
)

/**
 * Earned Micro-Celebration Overlay:
 * Fires ONLY on earned comprehension moments (completing Stage 4 Refleksi without shortcuts).
 * Renders a lightweight Nusantara confetti burst + a spring-animated Mastery Toast with numeric roll-up.
 */
@Composable
fun MasteryCelebrationOverlay(
    celebrationEventId: Int,
    masteryCount: Int,
    streakCount: Int,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var visible by remember { mutableStateOf(false) }
    val animProgress = remember { Animatable(0f) }

    val particles = remember(celebrationEventId) {
        val colors = listOf(
            GuruSobatColors.KunyitBadge,
            GuruSobatColors.ZamrudFixedDim,
            GuruSobatColors.BiruIndigo,
            GuruSobatColors.LangitFrontier,
            GuruSobatColors.ZamrudNano,
            Color(0xFFF59E0B)
        )
        val rng = Random(celebrationEventId * 31 + 7)
        List(28) { idx ->
            ConfettiParticle(
                xFraction = 0.15f + rng.nextFloat() * 0.70f,
                vx = (rng.nextFloat() - 0.5f) * 320f,
                vy = -(260f + rng.nextFloat() * 280f),
                sizeDp = 5f + rng.nextFloat() * 4.5f,
                rotationSpeed = (rng.nextFloat() - 0.5f) * 540f,
                color = colors[idx % colors.size],
                isCircle = idx % 3 == 0
            )
        }
    }

    LaunchedEffect(celebrationEventId) {
        if (celebrationEventId > 0) {
            visible = true
            animProgress.snapTo(0f)
            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1900, easing = LinearEasing)
            )
            delay(500L)
            visible = false
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Confetti burst canvas (non-interactive, pointer-transparent)
        if (visible && animProgress.value < 0.99f) {
            val t = animProgress.value
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gravity = 760f
                val originY = size.height * 0.18f
                val fadeAlpha = if (t > 0.72f) ((1f - t) / 0.28f).coerceIn(0f, 1f) else 1f

                particles.forEach { p ->
                    val px = size.width * p.xFraction + p.vx * t
                    val py = originY + p.vy * t + 0.5f * gravity * t * t
                    val radius = p.sizeDp.dp.toPx()
                    if (py in -40f..(size.height + 40f)) {
                        rotate(degrees = p.rotationSpeed * t, pivot = Offset(px, py)) {
                            if (p.isCircle) {
                                drawCircle(
                                    color = p.color.copy(alpha = fadeAlpha),
                                    radius = radius * 0.55f,
                                    center = Offset(px, py)
                                )
                            } else {
                                drawRoundRect(
                                    color = p.color.copy(alpha = fadeAlpha),
                                    topLeft = Offset(px - radius * 0.6f, py - radius * 0.35f),
                                    size = Size(radius * 1.2f, radius * 0.7f),
                                    cornerRadius = CornerRadius(2f, 2f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Spring-animated Mastery Toast Pill with XP/Mastery numeric roll-up
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { -it - 32 },
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
            ) + fadeIn(tween(220)),
            exit = slideOutVertically(
                targetOffsetY = { -it - 24 },
                animationSpec = tween(260)
            ) + fadeOut(tween(220)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp, start = 16.dp, end = 16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = GuruSobatColors.BiruIndigo,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, GuruSobatColors.KunyitBadge.copy(alpha = 0.65f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = GuruSobatColors.KunyitBadge,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.masteryEarnedTitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GuruSobatColors.ZamrudSoft
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = GuruSobatColors.KunyitNusantara,
                                modifier = Modifier.size(12.dp)
                            )
                            AnimatedContent(
                                targetState = masteryCount,
                                transitionSpec = {
                                    (slideInVertically { it } + fadeIn())
                                        .togetherWith(slideOutVertically { -it } + fadeOut())
                                },
                                label = "masteryRollUp"
                            ) { count ->
                                Text(
                                    text = "$count • ${streakCount}x",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = GuruSobatColors.OnTertiaryFixed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
