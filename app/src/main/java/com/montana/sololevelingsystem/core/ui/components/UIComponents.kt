package com.montana.sololevelingsystem.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.montana.sololevelingsystem.core.ui.theme.PanelBackground
import com.montana.sololevelingsystem.core.ui.theme.SystemBlue

@Composable
fun HolographicPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(PanelBackground)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(colors = listOf(SystemBlue, SystemBlue.copy(alpha = 0.1f), SystemBlue)),
                shape = RoundedCornerShape(4.dp)
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokeWidth = 2f
            val lineLength = 30f
            drawLine(SystemBlue, Offset(size.width, 0f), Offset(size.width - lineLength, 0f), strokeWidth)
            drawLine(SystemBlue, Offset(size.width, 0f), Offset(size.width, lineLength), strokeWidth)
            drawLine(SystemBlue, Offset(0f, size.height), Offset(lineLength, size.height), strokeWidth)
            drawLine(SystemBlue, Offset(0f, size.height), Offset(0f, size.height - lineLength), strokeWidth)
        }
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), content = content)
    }
}

@Composable
fun HolographicButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, isPrimary: Boolean = true) {
    val color = if (isPrimary) SystemBlue else Color.Gray
    Box(
        modifier = modifier
            .border(1.dp, color, RoundedCornerShape(4.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}
