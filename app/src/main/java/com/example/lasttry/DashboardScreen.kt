package com.example.lasttry

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.example.lasttry.ui.theme.AquaSenseTheme
import kotlin.collections.emptySet

data class QuizProgress(
    val dailyQuizzesCompleted: Int,
    val weeklyQuizzesCompleted: Int,
    val monthlyQuizzesCompleted: Int,
    val totalPoints: Int,
    val streak: Int
)

data class ChallengeProgress(
    val dailyChallengesCompleted: Int,
    val weeklyChallengesCompleted: Int,
    val monthlyChallengesCompleted: Int,
    val totalPoints: Int,
    val streak: Int
)

data class Activity(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val title: String,
    val description: String,
    val timestamp: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToTips: () -> Unit,
    onNavigateToQuiz: () -> Unit,
    onNavigateToChallenges: () -> Unit
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    
    // Use remember with a key to prevent unnecessary reloading
    val quizSharedPreferences = remember(context) { 
        context.getSharedPreferences("water_quiz", Context.MODE_PRIVATE) 
    }
    val challengesSharedPreferences = remember(context) { 
        context.getSharedPreferences("water_challenges", Context.MODE_PRIVATE) 
    }
    
    // Load quiz progress once and store in state
    val completedQuizzes = remember {
        val completedIdsString = quizSharedPreferences.getString("completed_quizzes", "") ?: ""
        val completedIds = if (completedIdsString.isNotEmpty()) {
            completedIdsString.split(",").toSet()
        } else {
            emptySet<String>()
        }
        mutableStateOf(completedIds)
    }
    
    // Load challenge progress once and store in state
    val completedChallenges = remember {
        val completedIdsString = challengesSharedPreferences.getString("completed_challenges", "") ?: ""
        val completedIds = if (completedIdsString.isNotEmpty()) {
            completedIdsString.split(",").toSet()
        } else {
            emptySet<String>()
        }
        mutableStateOf(completedIds)
    }
    
    // Calculate quiz progress once and store in state
    val quizProgress = remember(completedQuizzes.value) {
        val totalQuizzes = 4 // Total number of quizzes
        val completedCount = completedQuizzes.value.size
        
        // Calculate total points more efficiently
        val totalPoints = completedQuizzes.value.sumOf { quizTitle ->
            quizSharedPreferences.getInt("quiz_score_$quizTitle", 0)
        }
        
        QuizProgress(
            dailyQuizzesCompleted = 0, // Not implemented yet
            weeklyQuizzesCompleted = completedCount,
            monthlyQuizzesCompleted = completedCount,
            totalPoints = totalPoints,
            streak = 0 // Not implemented yet
        )
    }
    
    // Calculate challenge progress once and store in state
    val challengeProgress = remember(completedChallenges.value) {
        val totalChallenges = 20 // Total number of challenges
        val completedCount = completedChallenges.value.size
        
        ChallengeProgress(
            dailyChallengesCompleted = 0, // Not implemented yet
            weeklyChallengesCompleted = completedCount,
            monthlyChallengesCompleted = completedCount,
            totalPoints = completedCount * 10, // Assuming 10 points per challenge
            streak = 0 // Not implemented yet
        )
    }
    
    // Calculate overall progress once and store in state
    val overallProgress = remember(quizProgress, challengeProgress) {
        val totalTasks = 24 // 4 quizzes + 20 challenges
        val completedTasks = quizProgress.weeklyQuizzesCompleted + challengeProgress.weeklyChallengesCompleted
        (completedTasks.toFloat() / totalTasks.toFloat()).coerceIn(0f, 1f)
    }
    
    // Recent activities state - use remember with a key to prevent unnecessary updates
    val recentActivities = remember { mutableStateOf<List<Activity>>(emptyList()) }
    
    // Reset dialog state
    val showResetDialog = remember { mutableStateOf(false) }
    
    // Load activities from SharedPreferences
    LaunchedEffect(Unit) {
        loadActivitiesFromSharedPreferences(context, recentActivities)
    }
    
    // Reset function
    fun resetProgress() {
        // Clear quiz progress
        quizSharedPreferences.edit().clear().apply()
        completedQuizzes.value = emptySet()
        
        // Clear challenge progress
        challengesSharedPreferences.edit().clear().apply()
        completedChallenges.value = emptySet()
        
        // Clear recent activities
        recentActivities.value = emptyList()
        
        // Clear activities from SharedPreferences
        context.getSharedPreferences("recent_activities", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
        
        // Hide dialog
        showResetDialog.value = false
    }

    // Use a key to prevent unnecessary recompositions
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Card - use a key to prevent unnecessary recompositions
        key("welcome_card") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Welcome to AquaSense",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Your Water Conservation Journey",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                    
                    // Reset button
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = { showResetDialog.value = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reset Progress")
                    }
                }
            }
        }

        // Quick Stats - use a key to prevent unnecessary recompositions
        key("quick_stats") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatCard(
                    title = "Quizzes Completed",
                    value = "${quizProgress.weeklyQuizzesCompleted}/${4}",
                    icon = Icons.Default.Quiz,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Challenges Completed",
                    value = "${challengeProgress.weeklyChallengesCompleted}/${20}",
                    icon = Icons.Default.EmojiEvents,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Progress Section - use a key to prevent unnecessary recompositions
        key("progress_section") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Your Progress",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    LinearProgressIndicator(
                        progress = overallProgress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${(overallProgress * 100).toInt()}% of all tasks completed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "Completed: ${quizProgress.weeklyQuizzesCompleted + challengeProgress.weeklyChallengesCompleted} / Total: 24",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    
                    // Quiz Progress
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Quiz Progress",
                        style = MaterialTheme.typography.titleMedium
                    )
                    LinearProgressIndicator(
                        progress = (quizProgress.weeklyQuizzesCompleted.toFloat() / 4f).coerceIn(0f, 1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp),
                        color = MaterialTheme.colorScheme.tertiary,
                        trackColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
                    )
                    Text(
                        text = "Quiz Score: ${quizProgress.totalPoints} points",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    
                    // Challenge Progress
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Challenge Progress",
                        style = MaterialTheme.typography.titleMedium
                    )
                    LinearProgressIndicator(
                        progress = (challengeProgress.weeklyChallengesCompleted.toFloat() / 20f).coerceIn(0f, 1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp),
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                    )
                    Text(
                        text = "Challenge Points: ${challengeProgress.totalPoints} points",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }

        // Recent Activities - use a key to prevent unnecessary recompositions
        key("recent_activities") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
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
                            text = "Recent Activities",
                            style = MaterialTheme.typography.titleLarge
                        )
                        
                        // Refresh button
                        IconButton(
                            onClick = { loadActivitiesFromSharedPreferences(context, recentActivities) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh activities"
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (recentActivities.value.isEmpty()) {
                        Text(
                            text = "No recent activities",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    } else {
                        // Use a regular Column instead of LazyColumn for stability
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            recentActivities.value.forEachIndexed { index, activity ->
                                ActivityItem(
                                    icon = activity.icon,
                                    title = activity.title,
                                    description = activity.description,
                                    timestamp = activity.timestamp
                                )
                                if (index < recentActivities.value.size - 1) {
                                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // Navigation Buttons - use a key to prevent unnecessary recompositions
        key("navigation_buttons") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onNavigateToTips,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tips")
                }
                
                Button(
                    onClick = onNavigateToQuiz,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Quiz,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Quiz")
                }
                
                Button(
                    onClick = onNavigateToChallenges,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Challenges")
                }
            }
        }
    }
    
    // Reset confirmation dialog
    if (showResetDialog.value) {
        AlertDialog(
            onDismissRequest = { showResetDialog.value = false },
            title = { Text("Reset Progress") },
            text = { Text("Are you sure you want to reset all your progress and activities? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = { resetProgress() }
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog.value = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Function to load activities from SharedPreferences
fun loadActivitiesFromSharedPreferences(context: Context, activitiesState: MutableState<List<Activity>>) {
    val sharedPreferences = context.getSharedPreferences("recent_activities", Context.MODE_PRIVATE)
    val activitiesJson = sharedPreferences.getString("activities", null)
    
    if (activitiesJson != null) {
        try {
            // Parse the JSON string to a list of activities
            val activities = mutableListOf<Activity>()
            val jsonArray = org.json.JSONArray(activitiesJson)
            
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val iconName = jsonObject.getString("icon")
                val title = jsonObject.getString("title")
                val description = jsonObject.getString("description")
                val timestamp = jsonObject.getLong("timestamp")
                
                // Convert icon name to ImageVector
                val icon = when (iconName) {
                    "CheckCircle" -> Icons.Default.CheckCircle
                    "Star" -> Icons.Default.Star
                    "TrendingUp" -> Icons.Default.TrendingUp
                    "Quiz" -> Icons.Default.Quiz
                    "EmojiEvents" -> Icons.Default.EmojiEvents
                    else -> Icons.Default.Info
                }
                
                activities.add(
                    Activity(
                        icon = icon,
                        title = title,
                        description = description,
                        timestamp = timestamp
                    )
                )
            }
            
            // Sort by timestamp (most recent first)
            activitiesState.value = activities.sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            // If there's an error parsing the JSON, use empty list
            activitiesState.value = emptyList()
        }
    } else {
        // If no activities are stored, use empty list
        activitiesState.value = emptyList()
    }
}

// Function to add a new activity (to be called from other screens)
fun addActivity(context: Context, activity: Activity) {
    val sharedPreferences = context.getSharedPreferences("recent_activities", Context.MODE_PRIVATE)
    val activitiesJson = sharedPreferences.getString("activities", null)
    
    val activities = mutableListOf<Activity>()
    
    // Load existing activities
    if (activitiesJson != null) {
        try {
            val jsonArray = org.json.JSONArray(activitiesJson)
            
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val iconName = jsonObject.getString("icon")
                val title = jsonObject.getString("title")
                val description = jsonObject.getString("description")
                val timestamp = jsonObject.getLong("timestamp")
                
                // Convert icon name to ImageVector
                val icon = when (iconName) {
                    "CheckCircle" -> Icons.Default.CheckCircle
                    "Star" -> Icons.Default.Star
                    "TrendingUp" -> Icons.Default.TrendingUp
                    "Quiz" -> Icons.Default.Quiz
                    "EmojiEvents" -> Icons.Default.EmojiEvents
                    else -> Icons.Default.Info
                }
                
                activities.add(
                    Activity(
                        icon = icon,
                        title = title,
                        description = description,
                        timestamp = timestamp
                    )
                )
            }
        } catch (e: Exception) {
            // If there's an error parsing the JSON, start with empty list
        }
    }
    
    // Add the new activity
    activities.add(activity)
    
    // Keep only the 10 most recent activities
    val recentActivities = activities.sortedByDescending { it.timestamp }.take(10)
    
    // Convert to JSON
    val jsonArray = org.json.JSONArray()
    for (activity in recentActivities) {
        val jsonObject = org.json.JSONObject()
        
        // Convert ImageVector to string name
        val iconName = when (activity.icon) {
            Icons.Default.CheckCircle -> "CheckCircle"
            Icons.Default.Star -> "Star"
            Icons.Default.TrendingUp -> "TrendingUp"
            Icons.Default.Quiz -> "Quiz"
            Icons.Default.EmojiEvents -> "EmojiEvents"
            else -> "Info"
        }
        
        jsonObject.put("icon", iconName)
        jsonObject.put("title", activity.title)
        jsonObject.put("description", activity.description)
        jsonObject.put("timestamp", activity.timestamp)
        
        jsonArray.put(jsonObject)
    }
    
    // Save to SharedPreferences
    sharedPreferences.edit().putString("activities", jsonArray.toString()).apply()
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondary
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSecondary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun ActivityItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    timestamp: Long
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Text(
                text = formatTimestamp(timestamp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}

fun formatTimestamp(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < 60 * 1000 -> "Just now"
        diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)} minutes ago"
        diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)} hours ago"
        else -> "${diff / (24 * 60 * 60 * 1000)} days ago"
    }
}

@Composable
fun QuizProgressCard(
    progress: QuizProgress,
    onNavigateToQuiz: () -> Unit
) {
    val totalQuizzes = 2
    val completedQuizzes = progress.weeklyQuizzesCompleted
    val quizProgress = if (totalQuizzes > 0) completedQuizzes.toFloat() / totalQuizzes.toFloat() else 0f
    val percentage = (quizProgress * 100).toInt()
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        onClick = onNavigateToQuiz
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quiz Progress",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.Quiz,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            
            LinearProgressIndicator(
                progress = quizProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Completed: $completedQuizzes/$totalQuizzes Quizzes",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            if (progress.totalPoints > 0) {
                Text(
                    text = "Total Points: ${progress.totalPoints}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun ChallengeProgressCard(
    progress: ChallengeProgress,
    onNavigateToChallenges: () -> Unit
) {
    val totalChallenges = 20
    val completedChallenges = progress.weeklyChallengesCompleted
    val challengeProgress = if (totalChallenges > 0) completedChallenges.toFloat() / totalChallenges.toFloat() else 0f
    val percentage = (challengeProgress * 100).toInt()
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        onClick = onNavigateToChallenges
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Challenge Progress",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            
            LinearProgressIndicator(
                progress = challengeProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.tertiary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Completed: $completedChallenges/$totalChallenges Challenges",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            if (progress.totalPoints > 0) {
                Text(
                    text = "Total Points: ${progress.totalPoints}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

enum class TimeFrame(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    AquaSenseTheme {
        DashboardScreen(
            onNavigateToTips = {},
            onNavigateToQuiz = {},
            onNavigateToChallenges = {}
        )
    }
} 