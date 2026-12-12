package com.montana.sololevelingsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
            onArise = { combatViewModel.extractShadow() }, // دکمه جدید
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
                        label = { Text("مأموریت") }, selected = selectedTab == 1, onClick = { selectedTab = 1 },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = SystemBlue, unselectedIconColor = TextSecondary)
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Warning, contentDescription = "سیاه‌چال") },
                        label = { Text("سیاه‌چال") }, selected = selectedTab == 2, onClick = { selectedTab = 2 },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = SystemRed, unselectedIconColor = TextSecondary)
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = "سایه‌ها") },
                        label = { Text("سایه‌ها") }, selected = selectedTab == 3, onClick = { selectedTab = 3 },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF9D00FF), unselectedIconColor = TextSecondary)
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Settings, contentDescription = "هسته") },
                        label = { Text("هسته") }, selected = selectedTab == 4, onClick = { selectedTab = 4 },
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
                    3 -> ShadowArmyScreen(combatViewModel)
                    4 -> {
                        val logs by coreViewModel.coreLogs.collectAsState()
                        CoreScreen(logs)
                    }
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
        Text("STATUS", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp, fontFamily = FontFamily.Monospace)
        Spacer(modifier = Modifier.height(24.dp))
        
        if (player != null) {
            HolographicPanel {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${player?.level}", color = SystemBlue, fontSize = 72.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace)
                    Text("LEVEL", color = TextSecondary, fontSize = 14.sp, letterSpacing = 2.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("JOB: ${player?.job}", color = TextSecondary, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    Text("TITLE: ${player?.title}", color = TextSecondary, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                }
                Spacer(modifier = Modifier.height(24.dp))
                StatusBar(label = "HP", current = 220, max = 220, icon = "❤️")
                Spacer(modifier = Modifier.height(12.dp))
                StatusBar(label = "MP", current = 22, max = 22, icon = "💧")
                Spacer(modifier = Modifier.height(12.dp))
                StatusBar(label = "FATIGUE", current = 3, max = 100, icon = "💀", isRed = true)
                Spacer(modifier = Modifier.height(32.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatItem(label = "STR", value = "${player?.statStr}")
                        StatItem(label = "AGI", value = "${player?.statAgi}")
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatItem(label = "VIT", value = "${player?.statVit}")
                        StatItem(label = "INT", value = "${player?.statInt}")
                    }
                }
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("${label}: ", color = SystemBlue, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun StatusBar(label: String, current: Int, max: Int, icon: String = "", isRed: Boolean = false) {
    val color = if (isRed) SystemRed else SystemBlue
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 14.sp, modifier = Modifier.padding(end = 8.dp))
        Text(label, color = TextSecondary, fontSize = 12.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.width(60.dp))
        Box(modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF1A2A3A))) {
            Box(modifier = Modifier.fillMaxWidth(current.toFloat()/max).fillMaxHeight().background(color))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text("$current/$max", color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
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
                    color = SystemRed, fontSize = 14.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold
                )
                Text(
                    text = timeString, color = SystemRed, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace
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

@Composable
fun DungeonScreen(viewModel: CombatViewModel) {
    val enemies by viewModel.enemies.collectAsState()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("DUNGEONS", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(enemies) { enemy ->
                HolographicPanel {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(enemy.name, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("[${enemy.rank}]", color = SystemRed, fontWeight = FontWeight.Bold)
                    }
                    Text(enemy.description, color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    HolographicButton(text = "ورود به نبرد", onClick = { viewModel.startCombat(enemy) }, isPrimary = false)
                }
            }
        }
    }
}

@Composable
fun ShadowArmyScreen(viewModel: CombatViewModel) {
    val shadows by viewModel.shadows.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("SHADOW ARMY", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(bottom = 16.dp))

        if (shadows.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("ارتش سایه‌ها خالی است. برای استخراج سایه، در سیاه‌چال‌ها بجنگید.", color = TextSecondary, fontFamily = FontFamily.Monospace)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(shadows) { shadow ->
                    HolographicPanel {
                        Text(shadow.name, color = Color(0xFF9D00FF), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        Text("Rank: ${shadow.rank}", color = SystemBlue, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        Text("From: ${shadow.extractedFrom}", color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        HolographicButton(
                            text = if (shadow.isSummoned) "برگرد" else "برخیز (Arise)",
                            onClick = { viewModel.toggleSummon(shadow) },
                            isPrimary = shadow.isSummoned
                        )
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
                .border(1.5.dp, Brush.linearGradient(listOf(SystemBlue, Color(0xFF9D00FF))), RoundedCornerShape(8.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "SYSTEM VERIFICATION", color = SystemBlue, fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 2.sp, fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = statusText, color = Color.White, fontSize = 16.sp, fontFamily = FontFamily.Monospace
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
                    text = "ماموریت: ${mission.title}", color = TextSecondary, fontSize = 12.sp, fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
