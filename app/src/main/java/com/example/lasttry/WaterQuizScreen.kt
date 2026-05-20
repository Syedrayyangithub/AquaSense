package com.example.lasttry

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.lasttry.ui.theme.AquaSenseTheme
import androidx.compose.foundation.BorderStroke

data class Quiz(
    val title: String,
    val description: String,
    val questions: List<Question>,
    val totalMarks: Int = questions.size * 10
)

data class Question(
    val text: String,
    val options: List<String>,
    val correctOptionIndex: Int
)

private val waterQuizzes = listOf(
    Quiz(
        title = "Water Conservation Basics",
        description = "Test your knowledge about basic water conservation practices",
        questions = listOf(
            Question(
                text = "How much water can a dripping faucet waste per day?",
                options = listOf("1 gallon", "5 gallons", "20 gallons", "50 gallons"),
                correctOptionIndex = 2
            ),
            Question(
                text = "Which of these is NOT a water-saving tip?",
                options = listOf(
                    "Take shorter showers",
                    "Run full loads of laundry",
                    "Leave the tap running while brushing teeth",
                    "Fix leaks promptly"
                ),
                correctOptionIndex = 2
            ),
            Question(
                text = "What percentage of Earth's water is freshwater?",
                options = listOf("2.5%", "10%", "25%", "50%"),
                correctOptionIndex = 0
            ),
            Question(
                text = "Which appliance typically uses the most water in a household?",
                options = listOf("Toilet", "Shower", "Dishwasher", "Washing machine"),
                correctOptionIndex = 0
            ),
            Question(
                text = "What is the recommended duration for a water-efficient shower?",
                options = listOf("2-3 minutes", "5 minutes", "10 minutes", "15 minutes"),
                correctOptionIndex = 1
            )
        )
    ),
    Quiz(
        title = "Water Footprint",
        description = "Learn about your water footprint and how to reduce it",
        questions = listOf(
            Question(
                text = "What is a water footprint?",
                options = listOf(
                    "The amount of water you use directly",
                    "The total volume of freshwater used to produce goods and services",
                    "The amount of water you drink daily",
                    "The size of your water tank"
                ),
                correctOptionIndex = 1
            ),
            Question(
                text = "Which food has the highest water footprint?",
                options = listOf("Beef", "Rice", "Chicken", "Vegetables"),
                correctOptionIndex = 0
            ),
            Question(
                text = "How much water is typically used to produce one cotton t-shirt?",
                options = listOf("10 gallons", "100 gallons", "700 gallons", "2000 gallons"),
                correctOptionIndex = 2
            ),
            Question(
                text = "Which of these reduces your water footprint the most?",
                options = listOf(
                    "Taking shorter showers",
                    "Eating less meat",
                    "Using a low-flow toilet",
                    "Turning off the tap while brushing teeth"
                ),
                correctOptionIndex = 1
            ),
            Question(
                text = "What percentage of global water use is for agriculture?",
                options = listOf("30%", "50%", "70%", "90%"),
                correctOptionIndex = 2
            )
        )
    ),
    Quiz(
        title = "Water Quality & Health",
        description = "Test your knowledge about water quality and its impact on health",
        questions = listOf(
            Question(
                text = "What is the primary cause of waterborne diseases?",
                options = listOf(
                    "Chlorine in water",
                    "Bacteria and parasites",
                    "Hard water minerals",
                    "Fluoride in water"
                ),
                correctOptionIndex = 1
            ),
            Question(
                text = "Which of these is NOT a common water contaminant?",
                options = listOf(
                    "Lead",
                    "Mercury",
                    "Vitamin C",
                    "Nitrates"
                ),
                correctOptionIndex = 2
            ),
            Question(
                text = "What is the recommended pH level for drinking water?",
                options = listOf("4.0-5.0", "6.5-8.5", "9.0-10.0", "3.0-4.0"),
                correctOptionIndex = 1
            ),
            Question(
                text = "How often should you replace a water filter?",
                options = listOf(
                    "Every 6 months",
                    "Every year",
                    "Every 3-6 months",
                    "Only when it breaks"
                ),
                correctOptionIndex = 2
            ),
            Question(
                text = "Which of these is a sign of hard water?",
                options = listOf(
                    "Blue tint",
                    "White scale buildup",
                    "Cloudy appearance",
                    "Bitter taste"
                ),
                correctOptionIndex = 1
            )
        )
    ),
    Quiz(
        title = "Global Water Issues",
        description = "Learn about global water challenges and solutions",
        questions = listOf(
            Question(
                text = "How many people worldwide lack access to clean water?",
                options = listOf(
                    "100 million",
                    "500 million",
                    "1 billion",
                    "2 billion"
                ),
                correctOptionIndex = 3
            ),
            Question(
                text = "Which continent faces the most severe water scarcity?",
                options = listOf("North America", "Europe", "Africa", "Asia"),
                correctOptionIndex = 2
            ),
            Question(
                text = "What percentage of wastewater is treated globally?",
                options = listOf("20%", "40%", "60%", "80%"),
                correctOptionIndex = 1
            ),
            Question(
                text = "Which of these is NOT a consequence of water scarcity?",
                options = listOf(
                    "Food insecurity",
                    "Increased rainfall",
                    "Migration and conflict",
                    "Economic losses"
                ),
                correctOptionIndex = 1
            ),
            Question(
                text = "What is desalination?",
                options = listOf(
                    "Removing salt from seawater",
                    "Adding salt to freshwater",
                    "Filtering water through sand",
                    "Boiling water to purify it"
                ),
                correctOptionIndex = 0
            )
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterQuizScreen() {
    val context = LocalContext.current
    val sharedPreferences = remember { context.getSharedPreferences("water_quiz", Context.MODE_PRIVATE) }
    
    // Load completed quizzes from SharedPreferences
    val completedQuizzes = remember {
        val completedIdsString = sharedPreferences.getString("completed_quizzes", "") ?: ""
        val completedIds = if (completedIdsString.isNotEmpty()) {
            completedIdsString.split(",").toSet()
        } else {
            emptySet<String>()
        }
        mutableStateOf(completedIds)
    }
    
    var currentQuiz by remember { mutableStateOf<Quiz?>(null) }
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<Int?>(null) }
    var showResult by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }
    var showCompletionDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    
    // Reset state when quiz changes
    if (currentQuiz == null) {
        currentQuestionIndex = 0
        selectedAnswer = null
        showResult = false
        score = 0
        showCompletionDialog = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (currentQuiz == null) {
                // Quiz Selection Screen
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Water Management Quizzes",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    
                    IconButton(onClick = { showResetDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Quizzes"
                        )
                    }
                }
                
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(waterQuizzes) { quiz ->
                        QuizCard(
                            quiz = quiz,
                            isCompleted = completedQuizzes.value.contains(quiz.title),
                            onClick = {
                                currentQuiz = quiz
                            }
                        )
                    }
                }
            } else {
                // Quiz Taking Screen
                QuizHeader(
                    quiz = currentQuiz!!,
                    currentQuestionIndex = currentQuestionIndex,
                    totalQuestions = currentQuiz!!.questions.size,
                    onBackClick = {
                        if (showCompletionDialog) {
                            showCompletionDialog = false
                        } else {
                            currentQuiz = null
                        }
                    }
                )
                
                if (showCompletionDialog) {
                    // Quiz Completion Dialog
                    QuizCompletionDialog(
                        score = score,
                        totalMarks = currentQuiz!!.totalMarks,
                        onDismiss = {
                            showCompletionDialog = false
                            currentQuiz = null
                        }
                    )
                } else if (showResult) {
                    // Question Result Screen
                    QuestionResult(
                        isCorrect = selectedAnswer == currentQuiz!!.questions[currentQuestionIndex].correctOptionIndex,
                        correctAnswer = currentQuiz!!.questions[currentQuestionIndex].options[currentQuiz!!.questions[currentQuestionIndex].correctOptionIndex],
                        onNext = {
                            if (currentQuestionIndex < currentQuiz!!.questions.size - 1) {
                                currentQuestionIndex++
                                selectedAnswer = null
                                showResult = false
                            } else {
                                // Quiz completed
                                showCompletionDialog = true
                                
                                // Save completion status
                                val newCompletedQuizzes = completedQuizzes.value + currentQuiz!!.title
                                completedQuizzes.value = newCompletedQuizzes
                                sharedPreferences.edit().apply {
                                    putString("completed_quizzes", newCompletedQuizzes.joinToString(","))
                                    apply()
                                }
                                
                                // Save score
                                sharedPreferences.edit().apply {
                                    putInt("quiz_score_${currentQuiz!!.title}", score)
                                    apply()
                                }
                            }
                        }
                    )
                } else {
                    // Question Screen
                    val question = currentQuiz!!.questions[currentQuestionIndex]
                    
                    Text(
                        text = question.text,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        question.options.forEachIndexed { index, option ->
                            OutlinedButton(
                                onClick = {
                                    selectedAnswer = index
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (selectedAnswer == index)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else
                                        MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selectedAnswer == index)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (selectedAnswer == index)
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    else
                                        MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.weight(1f))
                    
                    Button(
                        onClick = {
                            if (selectedAnswer != null) {
                                if (selectedAnswer == question.correctOptionIndex) {
                                    score += 10
                                }
                                showResult = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = selectedAnswer != null
                    ) {
                        Text("Check Answer")
                    }
                }
            }
        }
    }
    
    // Reset Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Quizzes") },
            text = { Text("Are you sure you want to reset all quiz progress? This will allow you to retake all quizzes.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Clear completed quizzes
                        completedQuizzes.value = emptySet()
                        sharedPreferences.edit().apply {
                            putString("completed_quizzes", "")
                            apply()
                        }
                        showResetDialog = false
                    }
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun QuizCard(
    quiz: Quiz,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
            else
                MaterialTheme.colorScheme.surface
        ),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = quiz.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (isCompleted)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onSurface
                )
                
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = quiz.description,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isCompleted)
                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                else
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${quiz.questions.size} questions",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCompleted)
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Text(
                    text = "${quiz.totalMarks} points",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun QuizHeader(
    quiz: Quiz,
    currentQuestionIndex: Int,
    totalQuestions: Int,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back"
            )
        }
        
        Text(
            text = quiz.title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold
            )
        )
        
        Text(
            text = "${currentQuestionIndex + 1}/$totalQuestions",
            style = MaterialTheme.typography.bodyMedium
        )
    }
    
    LinearProgressIndicator(
        progress = (currentQuestionIndex + 1).toFloat() / totalQuestions.toFloat(),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    )
}

@Composable
fun QuestionResult(
    isCorrect: Boolean,
    correctAnswer: String,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
            contentDescription = if (isCorrect) "Correct" else "Incorrect",
            modifier = Modifier.size(64.dp),
            tint = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )
        
        Text(
            text = if (isCorrect) "Correct!" else "Incorrect",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )
        
        if (!isCorrect) {
            Text(
                text = "The correct answer is:",
                style = MaterialTheme.typography.bodyMedium
            )
            
            Text(
                text = correctAnswer,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }
        
        Button(
            onClick = onNext,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Next Question")
        }
    }
}

@Composable
fun QuizCompletionDialog(
    score: Int,
    totalMarks: Int,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "Quiz completed",
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                
                Text(
                    text = "Quiz Completed!",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                
                Text(
                    text = "Your Score",
                    style = MaterialTheme.typography.titleMedium
                )
                
                Text(
                    text = "$score/$totalMarks",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                
                val percentage = (score.toFloat() / totalMarks.toFloat() * 100).toInt()
                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.titleLarge
                )
                
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Done")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WaterQuizScreenPreview() {
    AquaSenseTheme {
        WaterQuizScreen()
    }
} 