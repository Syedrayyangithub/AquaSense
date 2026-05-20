package com.example.lasttry

import androidx.compose.animation.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.lasttry.ui.theme.AquaSenseTheme
import java.time.LocalDate

data class WaterActivity(
    val type: ActivityType,
    val amount: Double, // in liters
    val timestamp: LocalDate
)

enum class ActivityType {
    SHOWER,
    TOILET,
    DISHES,
    LAUNDRY,
    GARDENING,
    OTHER
}

data class WaterUsageHistory(
    val date: LocalDate,
    val dailyWater: Double,
    val activities: List<WaterActivity>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterFootprintCalculator() {
    var showerDuration by remember { mutableStateOf("") }
    var toiletFlushes by remember { mutableStateOf("") }
    var dishwasherLoads by remember { mutableStateOf("") }
    var laundryLoads by remember { mutableStateOf("") }
    var gardenWatering by remember { mutableStateOf("") }
    var showResult by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showTips by remember { mutableStateOf(false) }
    
    // Sample history data - replace with actual data storage
    val usageHistory = remember { mutableStateListOf<WaterUsageHistory>() }
    
    val scrollState = rememberScrollState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Water Footprint Calculator") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { showHistory = true }) {
                        Icon(Icons.Default.History, "View History")
                    }
                    IconButton(onClick = { showTips = true }) {
                        Icon(Icons.Default.Lightbulb, "Water Saving Tips")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Calculate your daily water usage",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            
            // Shower Usage
            OutlinedTextField(
                value = showerDuration,
                onValueChange = { showerDuration = it },
                label = { Text("Shower Duration (minutes)") },
                leadingIcon = { Icon(Icons.Default.Shower, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                )
            )
            
            // Toilet Usage
            OutlinedTextField(
                value = toiletFlushes,
                onValueChange = { toiletFlushes = it },
                label = { Text("Number of Toilet Flushes") },
                leadingIcon = { Icon(Icons.Default.Wc, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                )
            )
            
            // Dishwasher Usage
            OutlinedTextField(
                value = dishwasherLoads,
                onValueChange = { dishwasherLoads = it },
                label = { Text("Dishwasher Loads") },
                leadingIcon = { Icon(Icons.Default.Restaurant, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                )
            )
            
            // Laundry Usage
            OutlinedTextField(
                value = laundryLoads,
                onValueChange = { laundryLoads = it },
                label = { Text("Laundry Loads") },
                leadingIcon = { Icon(Icons.Default.LocalLaundryService, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                )
            )
            
            // Garden Watering
            OutlinedTextField(
                value = gardenWatering,
                onValueChange = { gardenWatering = it },
                label = { Text("Garden Watering (minutes)") },
                leadingIcon = { Icon(Icons.Default.Park, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                )
            )
            
            Button(
                onClick = {
                    // Calculate water footprint
                    val totalWater = calculateTotalWater(
                        showerDuration.toDoubleOrNull() ?: 0.0,
                        toiletFlushes.toDoubleOrNull() ?: 0.0,
                        dishwasherLoads.toDoubleOrNull() ?: 0.0,
                        laundryLoads.toDoubleOrNull() ?: 0.0,
                        gardenWatering.toDoubleOrNull() ?: 0.0
                    )
                    
                    // Add to history
                    usageHistory.add(
                        WaterUsageHistory(
                            date = LocalDate.now(),
                            dailyWater = totalWater,
                            activities = listOf(
                                WaterActivity(ActivityType.SHOWER, showerDuration.toDoubleOrNull() ?: 0.0, LocalDate.now()),
                                WaterActivity(ActivityType.TOILET, toiletFlushes.toDoubleOrNull() ?: 0.0, LocalDate.now()),
                                WaterActivity(ActivityType.DISHES, dishwasherLoads.toDoubleOrNull() ?: 0.0, LocalDate.now()),
                                WaterActivity(ActivityType.LAUNDRY, laundryLoads.toDoubleOrNull() ?: 0.0, LocalDate.now()),
                                WaterActivity(ActivityType.GARDENING, gardenWatering.toDoubleOrNull() ?: 0.0, LocalDate.now())
                            )
                        )
                    )
                    
                    showResult = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Calculate Water Usage")
            }
            
            if (showResult) {
                showWaterFootprintResult(
                    dailyWater = usageHistory.last().dailyWater,
                    activities = usageHistory.last().activities,
                    onDismiss = { showResult = false }
                )
            }
        }
    }
    
    if (showHistory) {
        showUsageHistory(
            history = usageHistory,
            onDismiss = { showHistory = false }
        )
    }
    
    if (showTips) {
        showWaterSavingTips(
            dailyWater = usageHistory.lastOrNull()?.dailyWater ?: 0.0,
            onDismiss = { showTips = false }
        )
    }
}

private fun calculateTotalWater(
    showerDuration: Double,
    toiletFlushes: Double,
    dishwasherLoads: Double,
    laundryLoads: Double,
    gardenWatering: Double
): Double {
    // Average water usage per activity (in liters)
    val showerPerMinute = 10.0
    val toiletFlush = 6.0
    val dishwasherLoad = 15.0
    val laundryLoad = 100.0
    val gardenWateringPerMinute = 10.0
    
    return (showerDuration * showerPerMinute) +
           (toiletFlushes * toiletFlush) +
           (dishwasherLoads * dishwasherLoad) +
           (laundryLoads * laundryLoad) +
           (gardenWatering * gardenWateringPerMinute)
}

@Composable
fun showWaterFootprintResult(
    dailyWater: Double,
    activities: List<WaterActivity>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                text = "Your Water Footprint",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = String.format("%.1f L/day", dailyWater),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Daily Water Usage",
                    style = MaterialTheme.typography.bodyLarge
                )
                
                // Usage breakdown
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Usage Breakdown",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        activities.forEach { activity: WaterActivity ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(activity.type.name)
                                Text(String.format("%.1f L", activity.amount))
                            }
                        }
                    }
                }
                
                // Assessment
                Text(
                    text = when {
                        dailyWater < 100 -> "Excellent! You're using water very efficiently."
                        dailyWater < 200 -> "Good! Your water usage is reasonable."
                        dailyWater < 300 -> "Fair. Consider implementing some water-saving measures."
                        else -> "High. Look for ways to reduce your water consumption."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("OK")
            }
        }
    )
}

@Composable
fun showUsageHistory(
    history: List<WaterUsageHistory>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Usage History") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                history.forEach { usage ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = usage.date.toString(),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = String.format("%.1f L/day", usage.dailyWater),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun showWaterSavingTips(
    dailyWater: Double,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Water Saving Tips") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when {
                    dailyWater < 100 -> {
                        Text("Keep up the great work! Here are some tips to maintain your efficient water usage:")
                        Text("• Continue taking shorter showers")
                        Text("• Keep using water-efficient appliances")
                        Text("• Maintain your leak-free plumbing")
                    }
                    dailyWater < 200 -> {
                        Text("Good job! Here are some tips to further reduce your water usage:")
                        Text("• Consider installing water-saving showerheads")
                        Text("• Fix any dripping faucets")
                        Text("• Run full loads in your washing machine")
                    }
                    dailyWater < 300 -> {
                        Text("Here are some tips to improve your water efficiency:")
                        Text("• Take shorter showers (aim for 5 minutes)")
                        Text("• Install water-saving toilet flush systems")
                        Text("• Use a dishwasher instead of hand washing")
                    }
                    else -> {
                        Text("Here are urgent tips to reduce your water consumption:")
                        Text("• Check for and fix all leaks immediately")
                        Text("• Consider upgrading to water-efficient appliances")
                        Text("• Implement water-saving habits in your daily routine")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun WaterFootprintCalculatorPreview() {
    AquaSenseTheme {
        WaterFootprintCalculator()
    }
} 