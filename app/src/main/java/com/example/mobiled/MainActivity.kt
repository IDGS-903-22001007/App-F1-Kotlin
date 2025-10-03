@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mobiled

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mobiled.ui.theme.MobileDTheme

data class F1Team(
    val id: Int,
    val name: String,
    val drivers: List<F1Driver>,
    val color: Color,
    val countryFlag: String,
    val teamPrincipal: String,
    val championships: Int,
    val points2024: Int
)

data class F1Driver(
    val id: Int,
    val name: String,
    val flag: String,
    val age: Int,
    val number: Int,
    val points2024: Int,
    val championships: Int,
    val podiums: Int,
    val wins: Int,
    val position: Int
)

val f1Teams = listOf(
    F1Team(
        1, "Red Bull Racing",
        listOf(
            F1Driver(1, "Max Verstappen", "🇳🇱", 27, 1, 393, 3, 103, 61, 1),
            F1Driver(2, "Sergio Pérez", "🇲🇽", 34, 11, 151, 0, 39, 6, 8)
        ),
        Color(0xFF1E41FF), "🇦🇹", "Christian Horner", 6, 544
    ),
    F1Team(
        2, "Ferrari",
        listOf(
            F1Driver(3, "Charles Leclerc", "🇲🇨", 27, 16, 307, 0, 40, 7, 2),
            F1Driver(4, "Carlos Sainz", "🇪🇸", 30, 55, 244, 0, 23, 4, 5)
        ),
        Color(0xFFFF2800), "🇮🇹", "Frédéric Vasseur", 16, 551
    ),
    F1Team(
        3, "McLaren",
        listOf(
            F1Driver(5, "Lando Norris", "🇬🇧", 25, 4, 331, 0, 21, 1, 3),
            F1Driver(6, "Oscar Piastri", "🇦🇺", 23, 81, 246, 0, 7, 2, 4)
        ),
        Color(0xFFFF8700), "🇬🇧", "Andrea Stella", 8, 577
    ),
    F1Team(
        4, "Mercedes",
        listOf(
            F1Driver(7, "Lewis Hamilton", "🇬🇧", 39, 44, 190, 7, 197, 105, 6),
            F1Driver(8, "George Russell", "🇬🇧", 26, 63, 177, 0, 13, 3, 7)
        ),
        Color(0xFF00D2BE), "🇩🇪", "Toto Wolff", 8, 367
    ),
    F1Team(
        5, "Aston Martin",
        listOf(
            F1Driver(9, "Fernando Alonso", "🇪🇸", 43, 14, 62, 2, 106, 32, 9),
            F1Driver(10, "Lance Stroll", "🇨🇦", 26, 18, 24, 0, 3, 0, 11)
        ),
        Color(0xFF229971), "🇬🇧", "Mike Krack", 0, 86
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileDTheme {
                F1App()
            }
        }
    }
}

@Composable
fun F1App() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "teams"
    ) {
        composable("teams") {
            TeamsScreen(navController)
        }
        composable("driver/{driverId}") { backStackEntry ->
            val driverId = backStackEntry.arguments?.getString("driverId")?.toIntOrNull() ?: 0
            DriverDetailScreen(driverId, navController)
        }
        composable("standings") {
            StandingsScreen(navController)
        }
    }
}

@Composable
fun TeamsScreen(navController: NavController) {
    var sortBy by remember { mutableStateOf("points") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "🏎️ F1 2024",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                },
                actions = {
                    IconButton(onClick = { navController.navigate("standings") }) {
                        Icon(Icons.Default.EmojiEvents, "Clasificación")
                    }
                }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            // Filtros
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = sortBy == "points",
                    onClick = { sortBy = "points" },
                    label = { Text("Por Puntos") }
                )
                FilterChip(
                    selected = sortBy == "championships",
                    onClick = { sortBy = "championships" },
                    label = { Text("Por Títulos") }
                )
            }

            F1TeamsList(
                teams = when (sortBy) {
                    "points" -> f1Teams.sortedByDescending { it.points2024 }
                    "championships" -> f1Teams.sortedByDescending { it.championships }
                    else -> f1Teams
                },
                navController = navController,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun F1TeamsList(teams: List<F1Team>, navController: NavController, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(teams) { team ->
            F1TeamCard(team, navController)
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun F1TeamCard(team: F1Team, navController: NavController) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .background(team.color.copy(alpha = 0.05f))
                .padding(16.dp)
        ) {
            // Header del equipo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(team.color)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${team.countryFlag} ${team.name}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${team.points2024} puntos • ${team.championships} títulos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pilotos
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                team.drivers.forEach { driver ->
                    AssistChip(
                        onClick = { navController.navigate("driver/${driver.id}") },
                        label = {
                            Text(
                                "${driver.flag} ${driver.name}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(team.color)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Info expandida
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = tween(300)),
                exit = shrinkVertically(animationSpec = tween(300))
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(
                        color = team.color.copy(alpha = 0.3f),
                        thickness = 1.dp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Jefe de equipo: ${team.teamPrincipal}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun DriverDetailScreen(driverId: Int, navController: NavController) {
    val driver = f1Teams.flatMap { it.drivers }.find { it.id == driverId }
    val team = f1Teams.find { it.drivers.any { driver -> driver.id == driverId } }

    if (driver == null || team == null) {
        LaunchedEffect(Unit) { navController.popBackStack() }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${driver.flag} ${driver.name}") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Card principal del piloto
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = team.color.copy(alpha = 0.1f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(team.color),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "#${driver.number}",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = driver.name,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${team.name} • ${driver.age} años",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "P${driver.position} en el campeonato",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = team.color
                        )
                    }
                }
            }

            item {
                // Estadísticas
                Text(
                    text = "📊 Estadísticas 2024",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            item {
                StatCard("Puntos", driver.points2024.toString(), Icons.Default.Star, team.color)
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("Victorias", driver.wins.toString(), Icons.Default.EmojiEvents, team.color, Modifier.weight(1f))
                    StatCard("Podios", driver.podiums.toString(), Icons.Default.WorkspacePremium, team.color, Modifier.weight(1f))
                }
            }

            item {
                StatCard("Campeonatos", driver.championships.toString(), Icons.Default.MilitaryTech, team.color)
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
fun StandingsScreen(navController: NavController) {
    val sortedDrivers = f1Teams.flatMap { team ->
        team.drivers.map { driver -> driver to team }
    }.sortedBy { it.first.position }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🏆 Clasificación de Pilotos") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sortedDrivers) { (driver, team) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate("driver/${driver.id}") }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Posición
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    when (driver.position) {
                                        1 -> Color(0xFFFFD700) // Oro
                                        2 -> Color(0xFFC0C0C0) // Plata
                                        3 -> Color(0xFFCD7F32) // Bronce
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = driver.position.toString(),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (driver.position <= 3) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${driver.flag} ${driver.name}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium)
                            )
                            Text(
                                text = team.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = team.color
                            )
                        }

                        Text(
                            text = "${driver.points2024} pts",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun F1TeamsPreview() {
    MobileDTheme {
        F1App()
    }
}
