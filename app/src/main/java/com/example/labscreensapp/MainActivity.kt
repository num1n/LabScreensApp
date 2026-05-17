package com.example.labscreensapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import com.example.labscreensapp.ui.theme.LabScreensTheme

// -------------------- DATA --------------------

data class Item(
    val id: Int,
    val title: String,
    val description: String
)

val sampleItems = List(20) { i ->
    Item(i, "Елемент $i", "Це опис для елемента $i")
}

// -------------------- MAIN ACTIVITY --------------------

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LabScreensTheme {
                AppNavigation()
            }
        }
    }
}

// -------------------- APP BAR --------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTopAppBar() {
    CenterAlignedTopAppBar(
        title = { Text("LabScreensApp") },
        navigationIcon = {
            IconButton(onClick = { }) {
                Icon(Icons.Default.Menu, contentDescription = "Меню")
            }
        }
    )
}

// -------------------- LIST SCREEN --------------------

@Composable
fun ItemList(onItemClick: (Item) -> Unit) {

    var searchText by remember { mutableStateOf("") }

    val filteredItems = sampleItems.filter {
        it.title.contains(searchText, ignoreCase = true)
    }

    Column {

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text("Пошук") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )

        LazyColumn {
            items(filteredItems) { item ->

                ListItem(
                    headlineContent = { Text(item.title) },
                    supportingContent = { Text(item.description) },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onItemClick(item) }
                )

                HorizontalDivider()
            }
        }
    }
}

// -------------------- DETAILS SCREEN --------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailsScreen(
    item: Item,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Деталі") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Share, contentDescription = "Поділитися")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

// -------------------- NAVIGATION --------------------

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "list"
    ) {

        composable("list") {

            Scaffold(
                topBar = { MainTopAppBar() }
            ) { padding ->

                Box(modifier = Modifier.padding(padding)) {
                    ItemList { item ->
                        navController.navigate("details/${item.id}")
                    }
                }
            }
        }

        composable("details/{itemId}") { backStackEntry ->

            val itemId = backStackEntry.arguments
                ?.getString("itemId")
                ?.toIntOrNull()

            val item = sampleItems.find { it.id == itemId }

            if (item != null) {
                ItemDetailsScreen(
                    item = item,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}