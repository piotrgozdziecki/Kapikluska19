package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BorderDark
import com.example.ui.theme.ChromePlatinum
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceDarkElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Suppress("UNUSED_PARAMETER")
fun Modifier.shimmerLoading(
    isLoading: Boolean = true,
    shimmerColors: List<Color> = listOf(
        Color.Transparent,
        ChromePlatinum.copy(alpha = 0.14f),
        Color.Transparent
    ),
    durationMillis: Int = 1350
): Modifier = this

@Suppress("UNUSED_PARAMETER")
fun Modifier.opticalSweepSheen(
    enabled: Boolean = true,
    accentColor: Color = ChromePlatinum,
    cycleDurationMillis: Int = 5200
): Modifier = this

@Suppress("UNUSED_PARAMETER")
fun Modifier.pulseLoading(
    isPulsing: Boolean = true,
    minScale: Float = 0.94f,
    maxScale: Float = 1.06f,
    minAlpha: Float = 0.72f,
    maxAlpha: Float = 1.0f,
    durationMillis: Int = 1100
): Modifier = this

@Suppress("UNUSED_PARAMETER")
fun Modifier.pulseGlowBorder(
    isPulsing: Boolean = true,
    glowColor: Color = ChromePlatinum,
    minWidth: Dp = 1.dp,
    maxWidth: Dp = 2.4.dp,
    shape: Shape = RoundedCornerShape(16.dp),
    durationMillis: Int = 1200
): Modifier {
    if (!isPulsing) return this
    val steadyWidth = ((minWidth.value + maxWidth.value) * 0.5f).dp
    return this.border(steadyWidth, glowColor.copy(alpha = 0.72f), shape)
}

@Composable
fun ShimmerSkeletonBar(
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    shape: Shape = RoundedCornerShape(8.dp),
    baseColor: Color = SurfaceDarkElevated
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(baseColor.copy(alpha = 0.65f))
            .shimmerLoading(isLoading = true)
    )
}

@Composable
fun ShimmerSkeletonCard(
    modifier: Modifier = Modifier,
    height: Dp = 96.dp,
    shape: Shape = RoundedCornerShape(14.dp)
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(SurfaceDarkElevated.copy(alpha = 0.55f))
            .border(1.dp, BorderDark, shape)
            .shimmerLoading(isLoading = true)
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ShimmerSkeletonBar(modifier = Modifier.fillMaxWidth(0.55f), height = 12.dp)
            ShimmerSkeletonBar(modifier = Modifier.fillMaxWidth(0.85f), height = 10.dp)
        }
    }
}

@Composable
fun ProcessingHUDIndicator(
    text: String,
    detail: String = "",
    accentColor: Color = ChromePlatinum,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(accentColor.copy(alpha = 0.10f))
            .border(1.dp, accentColor.copy(alpha = 0.40f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                color = accentColor,
                strokeWidth = 2.2.dp,
                modifier = Modifier.size(22.dp)
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(accentColor, CircleShape)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = text,
                color = TextPrimary,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold
            )
            if (detail.isNotBlank()) {
                Text(
                    text = detail,
                    color = TextSecondary,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp
                )
            }
        }
    }
}
