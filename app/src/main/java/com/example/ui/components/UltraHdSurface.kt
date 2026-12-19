package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidatePlacement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BorderDark
import com.example.ui.theme.ChromePlatinum
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBackgroundElevated
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceDarkElevated
import com.example.ui.theme.SurfaceVariantDark
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

fun Modifier.uhdAmbientBackdrop(
    primaryGlow: Color = ChromePlatinum,
    secondaryGlow: Color = ChromeSilver,
    tertiaryGlow: Color = Color.Transparent
): Modifier = this
    .background(DarkBackground)
    .drawWithCache {
        val maxDim = maxOf(size.width, size.height).coerceAtLeast(1f)
        val topRadial = Brush.radialGradient(
            colors = listOf(primaryGlow.copy(alpha = 0.055f), Color.Transparent),
            center = Offset(size.width * 0.20f, size.height * 0.04f),
            radius = maxDim * 0.62f
        )
        val lowerRadial = Brush.radialGradient(
            colors = listOf(secondaryGlow.copy(alpha = 0.032f), Color.Transparent),
            center = Offset(size.width * 0.85f, size.height * 0.88f),
            radius = maxDim * 0.56f
        )
        onDrawBehind {
            drawRect(brush = topRadial)
            drawRect(brush = lowerRadial)
        }
    }

fun Modifier.uhdGlassSurface(
    shape: Shape = RoundedCornerShape(16.dp),
    accentColor: Color? = null,
    highlighted: Boolean = false,
    borderWidth: Dp = 1.dp
): Modifier {
    val topColor = if (highlighted) SurfaceDarkElevated else SurfaceVariantDark
    val bottomColor = if (highlighted) SurfaceDark else DarkBackgroundElevated
    val borderColor = when {
        highlighted && accentColor != null -> accentColor.copy(alpha = 0.85f)
        highlighted -> ChromePlatinum.copy(alpha = 0.88f)
        accentColor != null -> accentColor.copy(alpha = 0.56f)
        else -> BorderDark
    }
    val specularColor = (accentColor ?: ChromePlatinum).copy(alpha = if (highlighted) 0.34f else 0.18f)
    return this
        .clip(shape)
        .drawWithCache {
            val surfaceBrush = Brush.verticalGradient(colors = listOf(topColor, bottomColor))
            val specularBrush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, specularColor, Color.Transparent)
            )
            onDrawBehind {
                drawRect(brush = surfaceBrush)
                drawLine(
                    brush = specularBrush,
                    start = Offset(0f, 0.75f),
                    end = Offset(size.width, 0.75f),
                    strokeWidth = 1.25f
                )
            }
        }
        .border(borderWidth, borderColor, shape)
}

fun Modifier.tactilePressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.96f
): Modifier = this then TactilePressScaleElement(
    interactionSource = interactionSource,
    pressedScale = pressedScale
)

private data class TactilePressScaleElement(
    val interactionSource: InteractionSource,
    val pressedScale: Float
) : ModifierNodeElement<TactilePressScaleNode>() {
    override fun create(): TactilePressScaleNode = TactilePressScaleNode(interactionSource, pressedScale)

    override fun update(node: TactilePressScaleNode) {
        node.updateParams(interactionSource, pressedScale)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "tactilePressScale"
        properties["pressedScale"] = pressedScale
    }
}

private class TactilePressScaleNode(
    private var interactionSource: InteractionSource,
    private var pressedScale: Float
) : Modifier.Node(), LayoutModifierNode {
    private val scaleAnim = Animatable(1f)
    private var collectJob: Job? = null
    private val pressSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 850f
    )

    override fun onAttach() {
        startCollecting()
    }

    override fun onDetach() {
        collectJob?.cancel()
        collectJob = null
    }

    fun updateParams(newSource: InteractionSource, newPressedScale: Float) {
        val sourceChanged = interactionSource !== newSource
        interactionSource = newSource
        pressedScale = newPressedScale
        if (sourceChanged && isAttached) {
            startCollecting()
        }
    }

    private fun startCollecting() {
        collectJob?.cancel()
        collectJob = coroutineScope.launch {
            var activePressCount = 0
            interactionSource.interactions.collectLatest { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        activePressCount++
                        scaleAnim.animateTo(pressedScale, pressSpring) {
                            invalidatePlacement()
                        }
                    }
                    is PressInteraction.Release, is PressInteraction.Cancel -> {
                        activePressCount = (activePressCount - 1).coerceAtLeast(0)
                        if (activePressCount == 0) {
                            scaleAnim.animateTo(1f, pressSpring) {
                                invalidatePlacement()
                            }
                        }
                    }
                }
            }
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            val scale = scaleAnim.value
            if (scale == 1f) {
                placeable.place(0, 0)
            } else {
                placeable.placeWithLayer(0, 0) {
                    scaleX = scale
                    scaleY = scale
                }
            }
        }
    }
}

@Composable
fun UhdTelemetryPill(
    label: String,
    accentColor: Color = ChromeSilver,
    modifier: Modifier = Modifier,
    showDot: Boolean = true
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(accentColor.copy(alpha = 0.16f))
            .border(1.dp, accentColor.copy(alpha = 0.58f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (showDot) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(accentColor, CircleShape)
            )
        }
        Text(
            text = label,
            color = TextPrimary,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
