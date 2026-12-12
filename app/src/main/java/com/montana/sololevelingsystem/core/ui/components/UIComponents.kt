package com.montana.sololevelingsystem.core.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.montana.sololevelingsystem.core.ui.theme.PanelBackground
import com.montana.sololevelingsystem.core.ui.theme.SystemBlue

@Composable
fun HolographicPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    // ۱. افکت شناور بودن (حرکت آرام به بالا و پایین)
    val infiniteTransition = rememberInfiniteTransition(label = "PanelAnimations")
    
    val offsetY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "OffsetY"
    )

    // ۲. افکت چرخش خطوط نئونی دور پنل
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "Rotation"
    )

    // ۳. افکت خط اسکنر (از بالا به پایین)
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "ScanLine"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                // افکت سه بعدی عمیق تر (چرخش به سمت داخل)
                rotationX = 10f
                rotationY = -8f
                cameraDistance = 12f * density
                translationY = offsetY
            }
            // هاله نورانی شدید (Glow)
            .shadow(elevation = 30.dp, shape = RoundedCornerShape(12.dp), ambientColor = SystemBlue, spotColor = Color(0xFF9D00FF))
            .clip(RoundedCornerShape(12.dp))
            // پس‌زمینه شیشه‌ای تیره
            .background(PanelBackground.copy(alpha = 0.85f))
            // حاشیه با گرادیانت چرخان
            .border(
                width = 1.5.dp,
                brush = Brush.sweepGradient(
                    colors = listOf(SystemBlue, Color(0xFF9D00FF), Color.Transparent, SystemBlue)
                ),
                shape = RoundedCornerShape(12.dp)
            )
            // رسم لایه‌های داخلی (اسکنر و خطوط)
            .drawWithContent {
                drawContent() // محتوای داخل پنل (متن‌ها و دکمه‌ها)
                
                // رسم خط اسکنر متحرک
                val currentScanY = size.height * scanLineY
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, SystemBlue, Color.Transparent),
                        startY = currentScanY - 20f,
                        endY = currentScanY + 20f
                    ),
                    start = Offset(0f, currentScanY),
                    end = Offset(size.width, currentScanY),
                    strokeWidth = 4f
                )

                // رسم خطوط دیجیتالی گوشه‌ها
                val strokeWidth = 3f
                val lineLength = 30f
                drawLine(SystemBlue, Offset(size.width, 0f), Offset(size.width - lineLength, 0f), strokeWidth)
                drawLine(SystemBlue, Offset(size.width, 0f), Offset(size.width, lineLength), strokeWidth)
                drawLine(Color(0xFF9D00FF), Offset(0f, size.height), Offset(lineLength, size.height), strokeWidth)
                drawLine(Color(0xFF9D00FF), Offset(0f, size.height), Offset(0f, size.height - lineLength), strokeWidth)
            }
    ) {
        Column(modifier = Modifier.padding(20.dp).fillMaxWidth(), content = content)
    }
}

@Composable
fun HolographicButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, isPrimary: Boolean = true) {
    val color = if (isPrimary) SystemBlue else Color.Gray
    Box(
        modifier = modifier
            .border(1.dp, color, RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.1f))
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text, 
            color = color, 
            fontSize = 14.sp, 
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}
