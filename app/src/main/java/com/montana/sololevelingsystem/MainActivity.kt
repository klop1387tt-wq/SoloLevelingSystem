package com.montana.sololevelingsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.montana.sololevelingsystem.core.ui.components.HolographicButton
import com.montana.sololevelingsystem.core.ui.components.HolographicPanel
import com.montana.sololevelingsystem.core.ui.theme.DarkBackground
import com.montana.sololevelingsystem.core.ui.theme.SoloLevelingTheme
import com.montana.sololevelingsystem.core.ui.theme.SystemBlue
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SoloLevelingTheme {
                Box(
                    modifier = Modifier.fillMaxSize().background(DarkBackground),
                    contentAlignment = Alignment.Center
                ) {
                    HolographicPanel(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = "SYSTEM ONLINE",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Text(
                            text = "بازیکن، به میدان خوش آمدید.",
                            color = SystemBlue,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 24.dp)
                        )
                        HolographicButton(text = "ورود به سیستم", onClick = { /* بعدا کار می‌کنه */ })
                    }
                }
            }
        }
    }
}
