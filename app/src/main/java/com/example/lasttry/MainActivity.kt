package com.example.lasttry

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lasttry.ui.theme.AquaSenseTheme
import androidx.compose.ui.graphics.vector.ImageVector
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {
    private lateinit var notificationManager: WaterNotificationManager
    
    // Create a permission launcher
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission granted, schedule notifications
            notificationManager.scheduleNotifications()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize notification manager
        notificationManager = WaterNotificationManager(this)
        notificationManager.createNotificationChannel()
        
        // Request notification permission for Android 13+
        requestNotificationPermission()
        
        // Schedule notifications
        notificationManager.scheduleNotifications()

        setContent {
            AquaSenseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
    
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // Use the launcher to request permission
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
    
    companion object {
        private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 100
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun MainScreen() {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf(
        TabItem("Dashboard", Icons.Default.Dashboard),
        TabItem("Calculator", Icons.Default.Calculate),
        TabItem("Challenges", Icons.Default.EmojiEvents),
        TabItem("Quiz", Icons.Default.Quiz),
        TabItem("Tips", Icons.Default.Lightbulb)
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "AquaSense",
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title) },
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                            unselectedIconColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                            unselectedTextColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn() + slideInHorizontally() with fadeOut() + slideOutHorizontally()
                }
            ) { tab ->
                when (tab) {
                    0 -> DashboardScreen(
                        onNavigateToTips = { selectedTab = 4 },
                        onNavigateToQuiz = { selectedTab = 3 },
                        onNavigateToChallenges = { selectedTab = 2 }
                    )
                    1 -> WaterFootprintCalculator()
                    2 -> WaterConservationChallenges()
                    3 -> WaterQuizScreen()
                    4 -> WaterTipsScreen()
                }
            }
        }
    }
}

data class TabItem(val title: String, val icon: ImageVector)

@Composable
fun WaterTipsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Water Conservation Tips",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(waterTips) { tip ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = tip.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = tip.description,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        
                        if (tip.additionalInfo != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = tip.additionalInfo,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
            // Add some padding at the bottom for better scrolling experience
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

data class WaterTip(
    val title: String,
    val description: String,
    val additionalInfo: String? = null
)

val waterTips = listOf(
    WaterTip(
        "Fix Leaks",
        "Check and repair leaks in faucets, pipes, and toilets regularly.",
        "A dripping faucet can waste up to 20 gallons of water per day!"
    ),
    WaterTip(
        "Save Water While Brushing",
        "Turn off the faucet while brushing your teeth or shaving.",
        "This simple habit can save up to 8 gallons of water per day."
    ),
    WaterTip(
        "Full Loads Only",
        "Run your dishwasher and washing machine only when they're full.",
        "This can save up to 1,000 gallons of water per month."
    ),
    WaterTip(
        "Smart Showering",
        "Take shorter showers and install water-saving showerheads.",
        "A 5-minute shower with a water-saving showerhead uses about 10 gallons of water."
    ),
    WaterTip(
        "Harvest Rainwater",
        "Install rain barrels to collect rainwater for garden watering.",
        "This can save hundreds of gallons during rainy seasons."
    ),
    WaterTip(
        "Smart Irrigation",
        "Water your garden early morning or late evening to reduce evaporation.",
        "Use drip irrigation systems for more efficient watering."
    ),
    WaterTip(
        "Reuse Water",
        "Collect water from washing vegetables or waiting for hot water.",
        "Use this water for plants or cleaning."
    ),
    WaterTip(
        "Check Water Pressure",
        "High water pressure can cause leaks and waste water.",
        "Consider installing a pressure regulator if pressure is above 60 psi."
    ),
    WaterTip(
        "Dual-Flush Toilets",
        "Install dual-flush toilets or use the half-flush option when possible.",
        "This can save up to 5 gallons per flush compared to older toilets."
    ),
    WaterTip(
        "Clean Efficiently",
        "Use a bucket instead of a hose for washing cars and outdoor surfaces.",
        "A running hose can waste up to 150 gallons of water in just 10 minutes."
    ),
    WaterTip(
        "Monitor Usage",
        "Install water meters or smart water monitors to track consumption.",
        "Being aware of your usage is the first step to reducing it."
    ),
    WaterTip(
        "Choose Water-Efficient Appliances",
        "Look for WaterSense labeled products when replacing fixtures.",
        "These products are 20% more water-efficient than standard models."
    ),
    WaterTip(
        "Garden Smart",
        "Choose native plants that require less water and mulch your garden.",
        "Mulch can reduce evaporation by up to 70%."
    ),
    WaterTip(
        "Check for Hidden Leaks",
        "Monitor your water meter during a period of no water use.",
        "If the meter moves, you might have a hidden leak."
    ),
    WaterTip(
        "Educate Family",
        "Teach children about water conservation from an early age.",
        "Good habits formed early can last a lifetime."
    ),
    WaterTip(
        "Insulate Water Pipes",
        "Insulate hot water pipes to get hot water faster and avoid wasting water.",
        "You can save 2-3 gallons of water per shower waiting for hot water."
    ),
    WaterTip(
        "Use Water-Efficient Nozzles",
        "Install high-pressure, low-flow nozzles on all your hoses.",
        "These can reduce water usage by up to 40% while maintaining cleaning power."
    ),
    WaterTip(
        "Collect AC Condensation",
        "Collect water from your air conditioner's condensation for plants.",
        "An average AC unit can produce 5-20 gallons of water per day."
    ),
    WaterTip(
        "Xeriscaping",
        "Consider xeriscaping - landscaping that reduces or eliminates the need for irrigation.",
        "Can reduce outdoor water use by 50-75%."
    ),
    WaterTip(
        "Cover Swimming Pools",
        "Use a pool cover when the pool is not in use.",
        "This can reduce water evaporation by up to 95%."
    ),
    WaterTip(
        "Steam Instead of Boil",
        "Steam vegetables instead of boiling them.",
        "Uses less water and retains more nutrients."
    ),
    WaterTip(
        "Sweep, Don't Spray",
        "Use a broom instead of a hose to clean driveways and sidewalks.",
        "This can save up to 150 gallons of water each time."
    ),
    WaterTip(
        "Upgrade Sprinkler Systems",
        "Install smart sprinkler controllers and rain sensors.",
        "Smart irrigation controllers can reduce outdoor water use by 15-30%."
    ),
    WaterTip(
        "Composting",
        "Use composting instead of garbage disposal units.",
        "Garbage disposals can use up to 4 gallons of water per minute."
    ),
    WaterTip(
        "Water Quality Maintenance",
        "Regularly maintain water filters and softeners.",
        "Efficient systems use less water for regeneration cycles."
    )
)

@Preview(showBackground = true)
@Composable
fun WaterTipsScreenPreview() {
    AquaSenseTheme {
        WaterTipsScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    AquaSenseTheme {
        MainScreen()
    }
}