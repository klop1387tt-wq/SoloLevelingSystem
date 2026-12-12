package com.montana.sololevelingsystem.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.montana.sololevelingsystem.core.ui.components.HolographicButton
import com.montana.sololevelingsystem.core.ui.components.HolographicPanel
import com.montana.sololevelingsystem.core.ui.theme.*
import com.montana.sololevelingsystem.presentation.CombatState

@Composable
fun CombatScreen(
    state: CombatState,
    onAttack: () -> Unit,
    onArise: () -> Unit,
    onClose: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(DarkBackground).padding(16.dp), contentAlignment = Alignment.Center) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            
            Text("BATTLE", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(24.dp))

            HolographicPanel {
                // نوار دشمن
                Text(state.activeEnemy?.name ?: "دشمن", color = SystemRed, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("HP", color = SystemRed, fontSize = 12.sp, modifier = Modifier.width(40.dp))
                    Box(modifier = Modifier.weight(1f).height(8.dp).background(Color.DarkGray)) {
                        Box(modifier = Modifier.fillMaxWidth(state.enemyCurrentHp.toFloat() / (state.activeEnemy?.maxHp ?: 1)).fillMaxHeight().background(SystemRed))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${state.enemyCurrentHp}/${state.activeEnemy?.maxHp}", color = SystemRed, fontSize = 10.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // نوار بازیکن
                Text("PLAYER", color = SystemBlue, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("HP", color = SystemBlue, fontSize = 12.sp, modifier = Modifier.width(40.dp))
                    Box(modifier = Modifier.weight(1f).height(8.dp).background(Color.DarkGray)) {
                        Box(modifier = Modifier.fillMaxWidth(state.playerCurrentHp.toFloat() / 220f).fillMaxHeight().background(SystemBlue))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${state.playerCurrentHp}/220", color = SystemBlue, fontSize = 10.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // لاگ نبرد
                Text("COMBAT LOG", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                state.combatLog.takeLast(4).forEach { log ->
                    Text(log, color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(vertical = 2.dp))
                }

                Spacer(modifier = Modifier.height(32.dp))

                // دکمه‌ها
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    if (!state.isVictory && !state.isDefeat) {
                        HolographicButton(text = "حمله (Attack)", onClick = onAttack)
                    } else if (state.isVictory) {
                        if (state.canExtract) {
                            HolographicButton(text = "برخیز (Arise)", onClick = onArise, isPrimary = true)
                        } else {
                            HolographicButton(text = "بازگشت", onClick = onClose, isPrimary = false)
                        }
                    } else {
                        HolographicButton(text = "فرار", onClick = onClose, isPrimary = false)
                    }
                }
            }
        }
    }
}
