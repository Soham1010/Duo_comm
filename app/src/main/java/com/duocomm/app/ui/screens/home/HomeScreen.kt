package com.duocomm.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.MaterialTheme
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
import com.duocomm.app.domain.model.PracticeType
import com.duocomm.app.ui.components.DuoButton
import com.duocomm.app.ui.components.PracticeTypeCard
import com.duocomm.app.ui.components.ProgressCard
import com.duocomm.app.ui.components.StreakCard
import com.duocomm.app.ui.components.XpBar
import com.duocomm.app.ui.theme.Background
import com.duocomm.app.ui.theme.Primary
import com.duocomm.app.ui.theme.Secondary

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToPractice: (PracticeType) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Ready to practice?",
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = Primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            StreakCard(streak = uiState.userProgress.currentStreak)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            XpBar(
                currentXp = uiState.userProgress.totalXp,
                level = uiState.userProgress.level
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Today's Goal",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.Gray
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            ProgressCard(
                label = "Sessions",
                value = uiState.dailyGoal.completedSessions,
                max = uiState.dailyGoal.targetSessions,
                color = Secondary,
                icon = Icons.Default.Star
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Choose Practice Type",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.Gray
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            PracticeTypeCard(
                type = PracticeType.SPEECH,
                onClick = { onNavigateToPractice(PracticeType.SPEECH) }
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            PracticeTypeCard(
                type = PracticeType.CONVERSATION,
                onClick = { onNavigateToPractice(PracticeType.CONVERSATION) }
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            PracticeTypeCard(
                type = PracticeType.INTERVIEW,
                onClick = { onNavigateToPractice(PracticeType.INTERVIEW) }
            )
            
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}