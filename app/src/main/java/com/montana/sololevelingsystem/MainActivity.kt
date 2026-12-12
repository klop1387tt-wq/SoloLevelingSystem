package com.montana.sololevelingsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.montana.sololevelingsystem.core.ui.components.HolographicButton
import com.montana.sololevelingsystem.core.ui.components.HolographicPanel
import com.montana.sololevelingsystem.core.ui.theme.*
import com.montana.sololevelingsystem.domain.model.MissionStatus
import com.montana.sololevelingsystem.presentation.CoreViewModel
import com.montana.sololevelingsystem.presentation.SystemViewModel
import com.montana.sololevelingsystem.presentation.screens.CoreScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SoloLevelingTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen(
    systemViewModel: SystemViewModel = hiltViewModel(),
    coreViewModel: CoreViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = PanelBackground) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.AccountBox, contentDescription = "وضعیت") },
                    label = { Text("وضعیت") }, selected = selectedTab == 0, onClick = { selectedTab = 0 },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = SystemBlue, unselectedIconColor = TextSecondary)
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "مأموریت‌ها") },
                    label = { Text("مأموریت‌ها") }, selected = selectedTab == 1, onClick = { selectedTab = 1 },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = SystemBlue, unselectedIconColor = TextSecondary)
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "هسته") },
                    label = { Text("هسته") }, selected = selectedTab == 2, onClick = { selectedTab = 2 },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = SystemBlue, unselectedIconColor = TextSecondary)
                )
            }
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (selectedTab) {
                0 -> StatusScreen(systemViewModel)
                1 -> MissionScreen(systemViewModel)
                2 -> {
                    val logs by coreViewModel.coreLogs.collectAsState()
                    CoreScreen(logs)
                }
            }
        }
    }
}

@Composable
fun StatusScreen(viewModel: SystemViewModel) {
    val player by viewModel.playerState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(16.dp))
        Text("STATUS", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(modifier = Modifier.height(16.dp))
        
        if (player != null) {
            HolographicPanel {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${player?.level}", color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.ExtraBold)
                    Text("LEVEL", color = SystemBlue, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("JOB: ${player?.job}", color = TextSecondary, fontSize = 12.sp)
                    Text("TITLE: ${player?.title}", color = TextSecondary, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(24.dp))
                StatusBar(label = "HP", current = 220, max = 220)
                Spacer(modifier = Modifier.height(8.dp))
                StatusBar(label = "MP", current = 22, max = 22)
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("STR: ${player?.statStr}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("AGI: ${player?.statAgi}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text("VIT: ${player?.statVit}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("INT: ${player?.statInt}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBar(label: String, current: Int, max: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = SystemBlue, fontSize = 12.sp, modifier = Modifier.width(50.dp))
        Box(modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFF1A2A3A))) {
            Box(modifier = Modifier.fillMaxWidth(current.toFloat()/max).fillMaxHeight().background(SystemBlue))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text("$current/$max", color = TextSecondary, fontSize = 10.sp)
    }
}

@Composable
fun MissionScreen(viewModel: SystemViewModel) {
    val missions by viewModel.missionsState.collectAsState()
    val timeLeft by viewModel.timeLeft.collectAsState()
    var missionToVerify by remember { mutableStateOf<com.montana.sololevelingsystem.data.local.MissionEntity?>(null) }

    if (missionToVerify != null) {
        VerificationDialog(
            mission = missionToVerify!!,
            onVerified = {
                viewModel.completeMission(missionToVerify!!)
                missionToVerify = null
            },
            onCancel = { missionToVerify = null }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // نوار بالای صفحه: تایمر قرمز سمت چپ، دکمه درخواست سمت راست
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // تایمر قرمز
            val hours = TimeUnit.SECONDS.toHours(timeLeft)
            val minutes = TimeUnit.SECONDS.toMinutes(timeLeft) % 60
            val seconds = timeLeft % 60
            val timeString = String.format("%02d:%02d:%02d", hours, minutes, seconds)
            
            Text(
                text = timeString,
                color = SystemRed,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .border(1.dp, SystemRed, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )

            HolographicButton(text = "درخواست از سیستم", onClick = { viewModel.requestNewMissions() })
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(missions) { mission ->
                HolographicPanel {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(mission.title, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("[${mission.difficulty}]", color = SystemBlue)
                    }
                    Text(mission.description, color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        when (mission.status) {
                            MissionStatus.PENDING -> HolographicButton("پذیرش", { viewModel.acceptMission(mission.id) })
                            MissionStatus.ACTIVE -> HolographicButton("تکمیل", { missionToVerify = mission })
                            MissionStatus.COMPLETED -> Text("تکمیل شده", color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VerificationDialog(
    mission: com.montana.sololevelingsystem.data.local.MissionEntity,
    onVerified: () -> Unit,
    onCancel: () -> Unit
) {
    var progress by remember { mutableFloatStateOf(1f) }
    var statusText by remember { mutableStateOf("در حال اسکن تلاش بازیکن...") }

    LaunchedEffect(Unit) {
        for (i in 1..50) {
            delay(100)
            progress = 1f - (i / 50f)
        }
        statusText = "تایید شد! پاداش در حال پردازش است..."
        delay(500)
        onVerified()
    }

    androidx.compose.ui.window.Dialog(onDismissRequest = { onCancel() }) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(PanelBackground)
                .border(1.dp, Brush.linearGradient(listOf(SystemBlue, Color(0xFF9D00FF))), RoundedCornerShape(8.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "SYSTEM VERIFICATION",
                    color = SystemBlue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = statusText,
                    color = Color.White,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                
                LinearProgressIndicator(
                    progress = { 1f - progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = SystemBlue,
                    trackColor = Color(0xFF1A2A3A)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "ماموریت: ${mission.title}",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}
