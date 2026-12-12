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
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.montana.sololevelingsystem.core.ui.components.HolographicButton
import com.montana.sololevelingsystem.core.ui.components.HolographicPanel
import com.montana.sololevelingsystem.core.ui.theme.*
import com.montana.sololevelingsystem.domain.model.MissionStatus
import com.montana.sololevelingsystem.presentation.CombatViewModel
import com.montana.sololevelingsystem.presentation.CoreViewModel
import com.montana.sololevelingsystem.presentation.SystemViewModel
import com.montana.sololevelingsystem.presentation.screens.CombatScreen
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
    coreViewModel: CoreViewModel = hiltViewModel(),
    combatViewModel: CombatViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableStateOf(0) }
    val combatState by combatViewModel.combatState.collectAsState()

    if (combatState.activeEnemy != null) {
        CombatScreen(
            state = combatState,
            onAttack = { combatViewModel.attack() },
            onClose = { combatViewModel.endCombat() }
        )
    } else {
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
                        icon = { Icon(Icons.Default.Warning, contentDescription = "سیاه‌چال") },
                        label = { Text("سیاه‌چال") }, selected = selectedTab == 2, onClick = { selectedTab = 2 },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = SystemRed, unselectedIconColor = TextSecondary)
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Settings, contentDescription = "هسته") },
                        label = { Text("هسته") }, selected = selectedTab == 3, onClick = { selectedTab = 3 },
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
                    2 -> DungeonScreen(combatViewModel)
                    3 -> {
                        val logs by coreViewModel.coreLogs.collectAsState()
                        CoreScreen(logs)
                    }
                }
            }
        }
    }
}

@Composable
fun MissionScreen(viewModel: SystemViewModel) {
    val missions by viewModel.missionsState.collectAsState()
    val timeLeft by viewModel.timeLeft.collectAsState()
    val isPenalty by viewModel.penaltyActive.collectAsState()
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
        // تایمر قرمز و دکمه
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val hours = TimeUnit.SECONDS.toHours(timeLeft)
            val minutes = TimeUnit.SECONDS.toMinutes(timeLeft) % 60
            val seconds = timeLeft % 60
            val timeString = String.format("%02d:%02d:%02d", hours, minutes, seconds)
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isPenalty) "PENALTY: " else "TIME: ", 
                    color = SystemRed, 
                    fontSize = 14.sp, 
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = timeString,
                    color = SystemRed,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            HolographicButton(text = "درخواست از سیستم", onClick = { viewModel.requestNewMissions() })
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(missions) { mission ->
                HolographicPanel {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(mission.title, color = if(mission.title.contains("مجازات")) SystemRed else Color.White, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        Text("[${mission.difficulty}]", color = SystemBlue, fontFamily = FontFamily.Monospace)
                    }
                    Text(mission.description, color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp), fontFamily = FontFamily.Monospace)
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        when (mission.status) {
                            MissionStatus.PENDING -> HolographicButton("پذیرش", { viewModel.acceptMission(mission.id) })
                            MissionStatus.ACTIVE -> HolographicButton("تکمیل", { missionToVerify = mission })
                            MissionStatus.COMPLETED -> Text("تکمیل شده", color = Color.Gray, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}

// ... (بقیه توابع StatusScreen, DungeonScreen, VerificationDialog, StatusBar, StatItem, CoreScreen همون‌طور که در پیام‌های قبلی بود، بدون تغییر بذار) ...
