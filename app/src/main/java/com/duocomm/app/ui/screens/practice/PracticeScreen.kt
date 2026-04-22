package com.duocomm.app.ui.screens.practice

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.duocomm.app.domain.model.PracticeType
import com.duocomm.app.ui.components.DuoButton
import com.duocomm.app.ui.theme.Background
import com.duocomm.app.ui.theme.CardConversation
import com.duocomm.app.ui.theme.CardInterview
import com.duocomm.app.ui.theme.CardSpeech
import com.duocomm.app.ui.theme.Error
import com.duocomm.app.ui.theme.Primary
import com.duocomm.app.ui.theme.Secondary
import com.duocomm.app.ui.theme.StreakFire
import com.duocomm.app.ui.theme.Success

@Composable
fun PracticeScreen(
    practiceType: PracticeType,
    onBack: () -> Unit = {},
    onSessionComplete: () -> Unit = {},
    viewModel: PracticeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(practiceType) {
        viewModel.setPracticeType(practiceType)
    }
    
    LaunchedEffect(uiState.isComplete) {
        if (uiState.isComplete) {
            onSessionComplete()
        }
    }

    val cardColor = when (practiceType) {
        PracticeType.SPEECH -> CardSpeech
        PracticeType.CONVERSATION -> CardConversation
        PracticeType.INTERVIEW -> CardInterview
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = practiceType.name.lowercase().replaceFirstChar { it.uppercase() },
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = "Streak",
                        tint = StreakFire,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${uiState.streak}",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val progress by animateFloatAsState(
                targetValue = uiState.currentQuestion.toFloat() / uiState.totalQuestions,
                animationSpec = spring(),
                label = "progress"
            )
            
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = cardColor,
                trackColor = cardColor.copy(alpha = 0.2f)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "${uiState.currentQuestion} / ${uiState.totalQuestions}",
                color = Color.Gray,
                fontSize = 14.sp
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            when (uiState.sessionState) {
                is PracticeSessionState.Question -> {
                    QuestionCard(
                        prompt = (uiState.sessionState as PracticeSessionState.Question).prompt,
                        onComplete = { viewModel.completeQuestion(true) },
                        onSkip = { viewModel.completeQuestion(false) },
                        hapticManager = viewModel.hapticManager
                    )
                }
                is PracticeSessionState.Result -> {
                    ResultCard(
                        isCorrect = (uiState.sessionState as PracticeSessionState.Result).isCorrect,
                        xpEarned = (uiState.sessionState as PracticeSessionState.Result).xpEarned,
                        onContinue = { viewModel.nextQuestion() },
                        hapticManager = viewModel.hapticManager
                    )
                }
                is PracticeSessionState.Finished -> {
                    FinishedCard(
                        totalXp = (uiState.sessionState as PracticeSessionState.Finished).totalXp,
                        onFinish = { viewModel.finishSession() },
                        hapticManager = viewModel.hapticManager
                    )
                }
            }
        }
    }
}

@Composable
private fun QuestionCard(
    prompt: String,
    onComplete: () -> Unit,
    onSkip: () -> Unit,
    hapticManager: com.duocomm.app.ui.components.HapticManager
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "Practice Prompt",
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            fontSize = 14.sp
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Text(
                text = prompt,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        DuoButton(
            text = "I've practiced this!",
            onClick = onComplete,
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        DuoButton(
            text = "Skip",
            onClick = onSkip,
            modifier = Modifier.fillMaxWidth(),
            isPrimary = false
        )
    }
}

@Composable
private fun ResultCard(
    isCorrect: Boolean,
    xpEarned: Int,
    onContinue: () -> Unit,
    hapticManager: com.duocomm.app.ui.components.HapticManager
) {
    LaunchedEffect(isCorrect) {
        if (isCorrect) {
            hapticManager.vibrateSuccess()
        } else {
            hapticManager.vibrateError()
        }
    }
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        
        AnimatedVisibility(
            visible = true,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = if (isCorrect) Icons.Default.Check else Icons.Default.Close,
                    contentDescription = if (isCorrect) "Correct" else "Wrong",
                    tint = if (isCorrect) Success else Error,
                    modifier = Modifier.size(80.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = if (isCorrect) "Great job!" else "Keep practicing!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = if (isCorrect) Success else Error
                )
                
                if (isCorrect && xpEarned > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "+$xpEarned XP",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Primary
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        DuoButton(
            text = "Continue",
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun FinishedCard(
    totalXp: Int,
    onFinish: () -> Unit,
    hapticManager: com.duocomm.app.ui.components.HapticManager
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "Session Complete!",
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = Primary
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Complete",
                    tint = Success,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "+$totalXp XP",
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    color = Primary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        DuoButton(
            text = "Finish",
            onClick = {
                hapticManager.vibrateSuccess()
                onFinish()
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}