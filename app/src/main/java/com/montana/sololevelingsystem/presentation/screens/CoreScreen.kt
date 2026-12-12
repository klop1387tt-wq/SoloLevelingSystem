package com.montana.sololevelingsystem.presentation.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.montana.sololevelingsystem.core.ui.components.HolographicPanel
import com.montana.sololevelingsystem.core.ui.theme.DarkBackground
import com.montana.sololevelingsystem.core.ui.theme.SystemBlue
import com.montana.sololevelingsystem.core.ui.theme.SystemRed
import com.montana.sololevelingsystem.core.ui.theme.TextSecondary
import com.montana.sololevelingsystem.data.local.CoreLogEntity

@Composable
fun CoreScreen(logs: List<CoreLogEntity>) {
    Column(
        modifier = Modifier.fillMaxSize().background(DarkBackground).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "CENTRAL CORE", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        
        Spacer(modifier = Modifier.height(24.dp))

        // نمایش بصری هسته
        Box(modifier = Modifier.size(100.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(color = SystemBlue.copy(alpha = 0.2f), radius = size.minDimension / 2)
                drawCircle(color = SystemBlue, radius = size.minDimension / 3, style = Stroke(width = 4f))
            }
            Text(text = "AI", color = SystemBlue, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // لاگ‌های سیستم
        HolographicPanel(modifier = Modifier.weight(1f)) {
            Text(text = "SYSTEM LOGS", color = SystemBlue, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(logs) { log ->
                    val color = when(log.level) {
                        "SYSTEM" -> SystemBlue
                        "WARNING" -> Color.Yellow
                        "CRITICAL" -> SystemRed
                        else -> TextSecondary
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(text = "> ", color = color, fontSize = 12.sp)
                        Text(text = log.message, color = color, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
