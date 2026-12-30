package com.example.a211432_irfannaufal_drnorizal_project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a211432_irfannaufal_drnorizal_project1.ui.theme.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

// ==========================================
// DATA MODELS (EXTENDED FROM LAB 4)
// ==========================================
data class CommuteTrip(
    val id: Int = 0,
    val origin: String = "UKM Bangi Campus",
    val destination: String = "KTM Bangi Station",
    val transportMode: String = "E-scooters",
    val distanceKm: Double = 2.5,
    val estimatedCo2Saved: Double = 0.45
)

data class CommuteUiState(
    val activeTrip: CommuteTrip = CommuteTrip(),
    val loggedTrips: List<CommuteTrip> = listOf(
        CommuteTrip(
            id = 1,
            origin = "Kolej Keris Mas",
            destination = "FTSM UKM",
            transportMode = "Bikes",
            distanceKm = 3.0,
            estimatedCo2Saved = 0.60
        ),
        CommuteTrip(
            id = 2,
            origin = "KTM Bangi Station",
            destination = "Bangi Gateway",
            transportMode = "Public transport",
            distanceKm = 4.0,
            estimatedCo2Saved = 0.76
        )
    )
)

// ==========================================
// SHARED VIEWMODEL (STATEFLOW ONLY - NO DB)
// ==========================================
class CommuteViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CommuteUiState())
    val uiState: StateFlow<CommuteUiState> = _uiState.asStateFlow()

    private var nextId = 3

    fun updateTripDetails(
        origin: String,
        destination: String,
        mode: String,
        distanceKm: Double = 2.5
    ) {
        val validDist = if (distanceKm > 0.0) distanceKm else 1.0
        val ratePerKm = when (mode) {
            "E-scooters" -> 0.18
            "Bikes" -> 0.20
            "Public transport" -> 0.19
            "E-mopeds" -> 0.16
            "Car sharing" -> 0.10
            else -> 0.15
        }
        val co2 = String.format(Locale.US, "%.2f", validDist * ratePerKm).toDouble()

        _uiState.update { state ->
            state.copy(
                activeTrip = state.activeTrip.copy(
                    origin = origin.ifBlank { "UKM Bangi Campus" },
                    destination = destination.ifBlank { "KTM Bangi Station" },
                    transportMode = mode,
                    distanceKm = validDist,
                    estimatedCo2Saved = co2
                )
            )
        }
    }

    // Adds the confirmed trip to the shared list (Project 1 Requirement)
    fun saveConfirmedTrip() {
        val newTrip = _uiState.value.activeTrip.copy(id = nextId++)
        _uiState.update { state ->
            state.copy(loggedTrips = listOf(newTrip) + state.loggedTrips)
        }
    }

    // Deletes a trip from the Detail Screen (Project 1 Requirement)
    fun deleteTrip(tripId: Int) {
        _uiState.update { state ->
            state.copy(loggedTrips = state.loggedTrips.filterNot { it.id == tripId })
        }
    }
}

// ==========================================
// MAIN ACTIVITY
// ==========================================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CyberCommuteTheme {
                CyberCommuteApp()
            }
        }
    }
}

// ==========================================
// 5-SCREEN NAVIGATION HOST
// ==========================================
@Composable
fun CyberCommuteApp(commuteViewModel: CommuteViewModel = viewModel()) {
    val navController = rememberNavController()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            // Screen 1: Map Hub (Lab 1-4)
            composable("home") {
                HomeScreen(navController = navController, viewModel = commuteViewModel)
            }
            // Screen 2: Booking / Input Form (Lab 4)
            composable("book") {
                BookingScreen(navController = navController, viewModel = commuteViewModel)
            }
            // Screen 3: Calculation & Confirmation (Lab 4)
            composable("confirm") {
                ConfirmationScreen(navController = navController, viewModel = commuteViewModel)
            }
            // Screen 4: Summary List of Logged Trips (Project 1)
            composable("tickets") {
                TicketsHistoryScreen(navController = navController, viewModel = commuteViewModel)
            }
            // Screen 5: Item Detail & Delete (Project 1)
            composable(
                route = "detail/{tripId}",
                arguments = listOf(navArgument("tripId") { type = NavType.IntType })
            ) { backStackEntry ->
                val tripId = backStackEntry.arguments?.getInt("tripId") ?: -1
                TripDetailScreen(
                    tripId = tripId,
                    navController = navController,
                    viewModel = commuteViewModel
                )
            }
        }
    }
}

// ==========================================
// SCREEN 1: HOME SCREEN (LAB 1-4 MAP HUB)
// ==========================================
@Composable
fun HomeScreen(navController: NavHostController, viewModel: CommuteViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var destinationInput by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    val totalCo2Saved = uiState.loggedTrips.sumOf { it.estimatedCo2Saved }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // LAYER 1: Vector/PNG Map Layer (res/drawable/map.png)
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.map),
                contentDescription = "Map View",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(24.dp)
                    .background(MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(MaterialTheme.colorScheme.background, shape = RoundedCornerShape(5.dp))
                )
            }
        }

        // LAYER 2: Overlay UI Content
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. TOP BAR: ElevatedCard
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CYBER-COMMUTE | A211432",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.tertiary, shape = RoundedCornerShape(8.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "LRT Alert • ${String.format(Locale.US, "%.2f", totalCo2Saved)} kg CO₂",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Target: ${uiState.activeTrip.destination}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = destinationInput,
                            onValueChange = {
                                destinationInput = it
                                if (isError && it.isNotBlank()) isError = false
                            },
                            isError = isError,
                            placeholder = {
                                Text("Where to?", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                            },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedContainerColor = MaterialTheme.colorScheme.background,
                                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )

                        Button(
                            onClick = {
                                if (destinationInput.isNotBlank()) {
                                    viewModel.updateTripDetails(
                                        origin = uiState.activeTrip.origin,
                                        destination = destinationInput,
                                        mode = uiState.activeTrip.transportMode
                                    )
                                    destinationInput = ""
                                    isError = false
                                    navController.navigate("book")
                                } else {
                                    isError = true
                                }
                            },
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .height(52.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(
                                text = "Set",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    if (isError) {
                        Text(
                            text = "Please enter a destination!",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                        )
                    }
                }
            }

            // 2. MIDDLE AREA: Floating Map Controls
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .clickable { navController.navigate("book") },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(text = "📷 ", fontSize = 16.sp)
                        Text(
                            text = "Scan",
                            color = MaterialTheme.colorScheme.onSecondary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(44.dp)
                        .clickable { navController.navigate("tickets") },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "🎯", fontSize = 18.sp)
                    }
                }
            }

            // 3. BOTTOM EXPANDABLE PANEL
            ExpandableBottomPanel(
                navController = navController,
                viewModel = viewModel,
                loggedCount = uiState.loggedTrips.size,
                totalCo2Saved = totalCo2Saved
            )
        }
    }
}

@Composable
fun ExpandableBottomPanel(
    navController: NavHostController,
    viewModel: CommuteViewModel,
    loggedCount: Int,
    totalCo2Saved: Double
) {
    val uiState by viewModel.uiState.collectAsState()
    var isExpanded by remember { mutableStateOf(false) }

    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "ArrowRotation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, start = 16.dp, end = 16.dp, bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.size(24.dp))
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant, shape = RoundedCornerShape(2.dp))
                )
                IconButton(
                    onClick = { isExpanded = !isExpanded },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = "Expand Services",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.rotate(arrowRotation)
                    )
                }
            }

            // ROW 1: Public transport, Car sharing, Taxis
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                ServiceItem("🚌", "Public\ntransport", MaterialTheme.colorScheme.background) {
                    viewModel.updateTripDetails(uiState.activeTrip.origin, uiState.activeTrip.destination, "Public transport")
                    navController.navigate("book")
                }
                ServiceItem("🚗", "Car sharing", MaterialTheme.colorScheme.background) {
                    viewModel.updateTripDetails(uiState.activeTrip.origin, uiState.activeTrip.destination, "Car sharing")
                    navController.navigate("book")
                }
                ServiceItem("🚕", "Taxis", MaterialTheme.colorScheme.background) {
                    viewModel.updateTripDetails(uiState.activeTrip.origin, uiState.activeTrip.destination, "Taxis")
                    navController.navigate("book")
                }
            }

            // ROW 2: E-scooters, Bikes, E-mopeds
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                ServiceItem("🛴", "E-scooters", MaterialTheme.colorScheme.secondary) {
                    viewModel.updateTripDetails(uiState.activeTrip.origin, uiState.activeTrip.destination, "E-scooters")
                    navController.navigate("book")
                }
                ServiceItem("🚲", "Bikes", MaterialTheme.colorScheme.background) {
                    viewModel.updateTripDetails(uiState.activeTrip.origin, uiState.activeTrip.destination, "Bikes")
                    navController.navigate("book")
                }
                ServiceItem("🛵", "E-mopeds", MaterialTheme.colorScheme.background) {
                    viewModel.updateTripDetails(uiState.activeTrip.origin, uiState.activeTrip.destination, "E-mopeds")
                    navController.navigate("book")
                }
            }

            if (isExpanded) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "🌱 SDG 11 Live Eco-Metrics",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "• Active Scooters: 8 nearby (Avg 85% battery)\n• Logged Eco-Trips: $loggedCount trips\n• Total Carbon Offset: ${String.format(Locale.US, "%.2f", totalCo2Saved)} kg CO₂ saved",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // BOTTOM NAVIGATION BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavItem(iconEmoji = "🔍", label = "Discover", isSelected = true) { }
                NavItem(iconEmoji = "🎟️", label = "Tickets ($loggedCount)", isSelected = false) {
                    navController.navigate("tickets")
                }
                NavItem(iconEmoji = "👤", label = "Account", isSelected = false) {
                    val latestId = uiState.loggedTrips.firstOrNull()?.id ?: 1
                    navController.navigate("detail/$latestId")
                }
            }
        }
    }
}

@Composable
fun ServiceItem(
    iconEmoji: String,
    label: String,
    circleColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .size(width = 90.dp, height = 95.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(circleColor, shape = RoundedCornerShape(30.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = iconEmoji, fontSize = 28.sp)
        }
        Text(
            text = label,
            fontSize = 12.sp,
            color = if (circleColor == VividLime) VividLime else TextWhite,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
fun NavItem(iconEmoji: String, label: String, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(text = iconEmoji, fontSize = 20.sp)
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) NeonCyan else TextMuted,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

// ==========================================
// SCREEN 2: BOOKING / FORM INPUT SCREEN
// ==========================================
@Composable
fun BookingScreen(navController: NavHostController, viewModel: CommuteViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    var origin by remember { mutableStateOf(uiState.activeTrip.origin) }
    var destination by remember { mutableStateOf(uiState.activeTrip.destination) }
    var distanceText by remember { mutableStateOf(uiState.activeTrip.distanceKm.toString()) }
    var selectedMode by remember { mutableStateOf(uiState.activeTrip.transportMode) }

    val modes = listOf("E-scooters", "Bikes", "Public transport", "E-mopeds")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                text = "Plan Your Eco-Commute",
                color = NeonCyan,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = origin,
                onValueChange = { origin = it },
                label = { Text("Starting Point", color = TextMuted) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = TextMuted,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = destination,
                onValueChange = { destination = it },
                label = { Text("Destination", color = TextMuted) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = TextMuted,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = distanceText,
                onValueChange = { distanceText = it },
                label = { Text("Distance (km)", color = TextMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = TextMuted,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text(text = "Select Micro-Mobility Option:", color = TextWhite, fontSize = 14.sp)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                modes.chunked(2).forEach { rowModes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowModes.forEach { mode ->
                            val isSelected = mode == selectedMode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (isSelected) VividLime else DeepCharcoal,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedMode = mode }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode,
                                    color = if (isSelected) ObsidianDark else TextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { navController.popBackStack() },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Back", color = TextWhite)
            }

            Button(
                onClick = {
                    val dist = distanceText.toDoubleOrNull() ?: 2.5
                    viewModel.updateTripDetails(origin, destination, selectedMode, dist)
                    navController.navigate("confirm")
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Calculate CO₂", color = ObsidianDark, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
// SCREEN 3: CALCULATION & CONFIRMATION SCREEN
// ==========================================
@Composable
fun ConfirmationScreen(navController: NavHostController, viewModel: CommuteViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val trip = uiState.activeTrip

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Confirm Green Commute",
                color = VividLime,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = DeepCharcoal),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Origin: ${trip.origin}", color = TextWhite, fontSize = 15.sp)
                    Text("Destination: ${trip.destination}", color = TextWhite, fontSize = 15.sp)
                    Text("Mode: ${trip.transportMode}", color = TextWhite, fontSize = 15.sp)
                    Text("Distance: ${trip.distanceKm} km", color = TextWhite, fontSize = 15.sp)

                    HorizontalDivider(color = TextMuted.copy(alpha = 0.2f))

                    Text(
                        text = "Estimated CO₂ Saved: ${trip.estimatedCo2Saved} kg",
                        color = VividLime,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { navController.popBackStack() },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Edit", color = TextWhite)
            }

            Button(
                onClick = {
                    viewModel.saveConfirmedTrip()
                    navController.navigate("tickets") {
                        popUpTo("home") { inclusive = false }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Confirm & Add Ticket", color = ObsidianDark, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
// SCREEN 4: SUMMARY LIST (TICKETS / HISTORY)
// ==========================================
@Composable
fun TicketsHistoryScreen(navController: NavHostController, viewModel: CommuteViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "My Eco-Tickets & Trips",
                    color = TextWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap any trip to inspect or delete",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
            TextButton(onClick = { navController.navigate("book") }) {
                Text("+ Add Trip", color = VividLime, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(uiState.loggedTrips, key = { it.id }) { trip ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepCharcoal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate("detail/${trip.id}") }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${trip.origin} → ${trip.destination}",
                                color = TextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "${trip.transportMode} • ${trip.distanceKm} km",
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            text = "+${trip.estimatedCo2Saved} kg CO₂",
                            color = VividLime,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { navController.popBackStack("home", inclusive = false) },
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Back to Map Hub", color = ObsidianDark, fontWeight = FontWeight.Bold)
        }
    }
}

// ==========================================
// SCREEN 5: TRIP DETAIL & DELETE SCREEN
// ==========================================
@Composable
fun TripDetailScreen(
    tripId: Int,
    navController: NavHostController,
    viewModel: CommuteViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val trip = uiState.loggedTrips.find { it.id == tripId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        if (trip != null) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Eco-Ticket #${trip.id} Details",
                    color = NeonCyan,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepCharcoal),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Rider Matric: A211432", color = NeonCyan, fontWeight = FontWeight.Bold)
                        Text("Origin: ${trip.origin}", color = TextWhite, fontSize = 15.sp)
                        Text("Destination: ${trip.destination}", color = TextWhite, fontSize = 15.sp)
                        Text("Transport Mode: ${trip.transportMode}", color = TextWhite, fontSize = 15.sp)
                        Text("Distance: ${trip.distanceKm} km", color = TextWhite, fontSize = 15.sp)
                        Text(
                            text = "Carbon Offset: ${trip.estimatedCo2Saved} kg CO₂",
                            color = VividLime,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        viewModel.deleteTrip(trip.id)
                        navController.popBackStack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Cancel / Delete Ticket", color = ObsidianDark, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Back to Tickets", color = TextWhite)
                }
            }
        } else {
            Text("Ticket not found or already deleted.", color = TextMuted)
            Button(onClick = { navController.popBackStack("home", inclusive = false) }) {
                Text("Back to Map Hub")
            }
        }
    }
}