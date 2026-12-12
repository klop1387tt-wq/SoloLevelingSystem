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
import com.montana.sololevelingsystem.data.local.ShadowEntity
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
            onArise = { combatViewModel.extractShadow() },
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

// ... (توابع StatusScreen, StatItem, StatusBar, MissionScreen, DungeonScreen, VerificationDialog رو دقیقاً از پیام قبلی کپی کن) ...

// --- صفحه ارتش سایه‌ها ---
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
