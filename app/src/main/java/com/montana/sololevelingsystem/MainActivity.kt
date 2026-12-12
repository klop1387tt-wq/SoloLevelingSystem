package com.montana.sololevelingsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.montana.sololevelingsystem.core.ui.components.HolographicButton
import com.montana.sololevelingsystem.core.ui.components.HolographicPanel
import com.montana.sololevelingsystem.core.ui.theme.DarkBackground
import com.montana.sololevelingsystem.core.ui.theme.SoloLevelingTheme
import com.montana.sololevelingsystem.core.ui.theme.SystemBlue
import com.montana.sololevelingsystem.core.ui.theme.TextSecondary
import com.montana.sololevelingsystem.presentation.SystemViewModel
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
                    StatusScreen()
                }
            }
        }
    }
}

@Composable
fun StatusScreen(viewModel: SystemViewModel = hiltViewModel()) {
    val player by viewModel.playerState.collectAsState()

    if (player == null) {
        Text(text = "در حال دریافت اطلاعات از سیستم...", color = SystemBlue)
        return
    }

    HolographicPanel(modifier = Modifier.padding(24.dp)) {
        Text(
            text = "STATUS",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = "LEVEL", color = SystemBlue, fontSize = 14.sp)
            Text(text = player?.level.toString(), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = "RANK", color = SystemBlue, fontSize = 14.sp)
            Text(text = player?.rank ?: "E", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = "GOLD", color = SystemBlue, fontSize = 14.sp)
            Text(text = "${player?.gold ?: 0} G", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(text = "بازیکن، اطلاعات با موفقیت از دیتابیس بارگذاری شد.", color = TextSecondary, fontSize = 12.sp)
    }
}
