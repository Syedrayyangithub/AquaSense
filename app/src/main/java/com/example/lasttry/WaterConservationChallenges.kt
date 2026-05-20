package com.example.lasttry

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lasttry.ui.theme.AquaSenseTheme
import kotlin.collections.emptySet

data class Challenge(
    val title: String,
    val description: String,
    val points: Int,
    val category: ChallengeCategory,
    val frequency: ChallengeFrequency,
    val id: String = title
)

enum class ChallengeCategory {
    INDOOR,
    OUTDOOR
}

enum class ChallengeFrequency {
    DAILY,
    WEEKLY,
    MONTHLY
}

private val challenges = listOf(
    // Daily Indoor Challenges
    Challenge(
        title = "5-minute shower",
        description = "Take a 5-minute shower to save water",
        points = 10,
        category = ChallengeCategory.INDOOR,
        frequency = ChallengeFrequency.DAILY
    ),
    Challenge(
        title = "Turn off faucet while brushing",
        description = "Save water by turning off the faucet while brushing your teeth",
        points = 5,
        category = ChallengeCategory.INDOOR,
        frequency = ChallengeFrequency.DAILY
    ),
    Challenge(
        title = "Use a water bottle",
        description = "Use a reusable water bottle instead of disposable cups",
        points = 5,
        category = ChallengeCategory.INDOOR,
        frequency = ChallengeFrequency.DAILY
    ),
    Challenge(
        title = "Fix dripping faucet",
        description = "Repair any dripping faucets in your home",
        points = 15,
        category = ChallengeCategory.INDOOR,
        frequency = ChallengeFrequency.DAILY
    ),
    
    // Daily Outdoor Challenges
    Challenge(
        title = "Water plants efficiently",
        description = "Water plants early morning or late evening to reduce evaporation",
        points = 5,
        category = ChallengeCategory.OUTDOOR,
        frequency = ChallengeFrequency.DAILY
    ),
    Challenge(
        title = "Use mulch in garden",
        description = "Apply mulch to garden beds to retain moisture",
        points = 10,
        category = ChallengeCategory.OUTDOOR,
        frequency = ChallengeFrequency.DAILY
    ),
    
    // Weekly Indoor Challenges
    Challenge(
        title = "Run full loads only",
        description = "Only run dishwasher and washing machine with full loads",
        points = 15,
        category = ChallengeCategory.INDOOR,
        frequency = ChallengeFrequency.WEEKLY
    ),
    Challenge(
        title = "Check for leaks",
        description = "Inspect all faucets and toilets for leaks",
        points = 10,
        category = ChallengeCategory.INDOOR,
        frequency = ChallengeFrequency.WEEKLY
    ),
    Challenge(
        title = "Install water-saving devices",
        description = "Install low-flow showerheads or faucet aerators",
        points = 20,
        category = ChallengeCategory.INDOOR,
        frequency = ChallengeFrequency.WEEKLY
    ),
    
    // Weekly Outdoor Challenges
    Challenge(
        title = "Collect rainwater",
        description = "Set up and use a rain barrel for garden watering",
        points = 20,
        category = ChallengeCategory.OUTDOOR,
        frequency = ChallengeFrequency.WEEKLY
    ),
    Challenge(
        title = "Clean gutters",
        description = "Clean gutters to ensure proper rainwater flow",
        points = 15,
        category = ChallengeCategory.OUTDOOR,
        frequency = ChallengeFrequency.WEEKLY
    ),

    // Monthly Indoor Challenges
    Challenge(
        title = "Water Conservation Master",
        description = "Complete 20 challenges in a month",
        points = 500,
        category = ChallengeCategory.INDOOR,
        frequency = ChallengeFrequency.MONTHLY
    ),
    Challenge(
        title = "Perfect Streak",
        description = "Complete daily challenges for 30 days",
        points = 1000,
        category = ChallengeCategory.INDOOR,
        frequency = ChallengeFrequency.MONTHLY
    ),
    
    // Monthly Outdoor Challenges
    Challenge(
        title = "Category Expert",
        description = "Complete all challenges in one category",
        points = 300,
        category = ChallengeCategory.OUTDOOR,
        frequency = ChallengeFrequency.MONTHLY
    ),
    Challenge(
        title = "Community Leader",
        description = "Share 5 completed challenges with friends",
        points = 200,
        category = ChallengeCategory.OUTDOOR,
        frequency = ChallengeFrequency.MONTHLY
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterConservationChallenges() {
    val context = LocalContext.current
    val sharedPreferences = remember { context.getSharedPreferences("water_challenges", Context.MODE_PRIVATE) }
    
    // Load completed challenges from SharedPreferences
    val completedChallengesSet = remember {
        val completedIdsString = sharedPreferences.getString("completed_challenges", "") ?: ""
        val completedIds = if (completedIdsString.isNotEmpty()) {
            completedIdsString.split(",").toSet()
        } else {
            emptySet<String>()
        }
        mutableStateOf(completedIds)
    }
    
    var selectedCategory by remember { mutableStateOf<ChallengeCategory?>(null) }
    var selectedFrequency by remember { mutableStateOf<ChallengeFrequency?>(null) }
    
    val filteredChallenges = challenges.filter { 
        (selectedCategory == null || it.category == selectedCategory) &&
        (selectedFrequency == null || it.frequency == selectedFrequency)
    }
    
    val totalPoints = completedChallengesSet.value.sumOf { id ->
        challenges.find { it.id == id }?.points ?: 0
    }
    
    val completionPercentage = (completedChallengesSet.value.size.toFloat() / challenges.size.toFloat() * 100).toInt()
    
    val categoryProgress = ChallengeCategory.values().associateWith { category ->
        val categoryChallenges = challenges.filter { it.category == category }
        val completedCategoryChallenges = completedChallengesSet.value.count { id ->
            challenges.find { it.id == id }?.category == category
        }
        (completedCategoryChallenges.toFloat() / categoryChallenges.size.toFloat() * 100).toInt()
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
            // Enhanced Dashboard Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                                )
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Your Progress",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        
                        LinearProgressIndicator(
                            progress = completedChallengesSet.value.size.toFloat() / challenges.size.toFloat(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$completionPercentage%",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Complete",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$totalPoints",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Points",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        
                        // Category Progress with enhanced visuals
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            categoryProgress.forEach { (category, percentage) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$percentage%",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Text(
                                        text = category.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            // Enhanced Filter Chips
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Category Filters
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All Categories") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    ChallengeCategory.values().forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
                
                // Frequency Filters
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFrequency == null,
                        onClick = { selectedFrequency = null },
                        label = { Text("All Frequencies") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    ChallengeFrequency.values().forEach { frequency ->
                        FilterChip(
                            selected = selectedFrequency == frequency,
                            onClick = { selectedFrequency = frequency },
                            label = { Text(frequency.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
            
            // Challenges List
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (filteredChallenges.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No challenges found",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Try adjusting your filters",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(filteredChallenges) { challenge ->
                            ChallengeCard(
                                challenge = challenge,
                                isCompleted = completedChallengesSet.value.contains(challenge.id),
                                onToggleCompletion = { isCompleted ->
                                    val newCompletedChallenges = if (isCompleted) {
                                        completedChallengesSet.value + challenge.id
                                    } else {
                                        completedChallengesSet.value - challenge.id
                                    }
                                    completedChallengesSet.value = newCompletedChallenges
                                    // Save to SharedPreferences
                                    sharedPreferences.edit().apply {
                                        putString("completed_challenges", newCompletedChallenges.joinToString(","))
                                        apply()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeCard(
    challenge: Challenge,
    isCompleted: Boolean,
    onToggleCompletion: (Boolean) -> Unit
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = challenge.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = challenge.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { onToggleCompletion(!isCompleted) },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (isCompleted)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            else
                                MaterialTheme.colorScheme.surfaceVariant
                        )
                ) {
                    Icon(
                        imageVector = if (isCompleted) 
                            Icons.Default.CheckCircle 
                        else 
                            Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (isCompleted) "Completed" else "Not completed",
                        tint = if (isCompleted) 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${challenge.points} points",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = challenge.category.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = challenge.frequency.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WaterConservationChallengesPreview() {
    AquaSenseTheme {
        WaterConservationChallenges()
    }
} 