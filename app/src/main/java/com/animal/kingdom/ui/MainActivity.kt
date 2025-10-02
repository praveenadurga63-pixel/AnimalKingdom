package com.animal.kingdom.ui

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.animal.kingdom.data.APIResponse
import com.animal.kingdom.model.AnimalCategory
import com.animal.kingdom.model.AnimalItem
import com.animal.kingdom.viewmodel.AnimalsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val view = LocalView.current
            SideEffect {
                val windowInsetsController = WindowInsetsControllerCompat(window, view)
                windowInsetsController.isAppearanceLightStatusBars = true
            }

            AnimalTheme {
                val vm: AnimalsViewModel = viewModel()
                val state by vm.animalsState.observeAsState(APIResponse.Progress)
                var query by remember { mutableStateOf(TextFieldValue("")) }

                Scaffold(
                    topBar = { AnimalAppBar() },
                    containerColor = MaterialTheme.colorScheme.background
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .padding(padding)
                            .fillMaxSize()
                    ) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            label = { Text("Search by name or common name") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        )

                        when (val current = state) {
                            is APIResponse.Progress -> {
                                LinearProgressIndicator(Modifier.fillMaxWidth())
                            }
                            is APIResponse.Error -> {
                                Text(
                                    text = "Error: ${current.message}",
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(16.dp)
                                )
                                Button(onClick = { vm.fetchAnimals() }, modifier = Modifier.padding(16.dp)) {
                                    Text("Retry")
                                }
                            }
                            is APIResponse.Success -> {
                                val filtered = remember(query.text, current.data) {
                                    if (query.text.isBlank()) current.data
                                    else {
                                        val q = query.text.trim().lowercase()
                                        current.data.filter { item ->
                                            val name = item.raw.name?.lowercase() ?: ""
                                            val common = item.raw.characteristics?.commonName?.lowercase() ?: ""
                                            name.contains(q) || common.contains(q)
                                        }
                                    }
                                }
                                AnimalList(filtered)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimalList(filtered: List<AnimalItem>) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        LazyRow(
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered) { animal ->
                AnimalCard(animal)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered) { animal ->
                AnimalCard(animal)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalAppBar() {
    TopAppBar(
        title = { Text("Animal Browser",color = MaterialTheme.colorScheme.onPrimary,modifier = Modifier.testTag("titleBar"))

        },
        modifier = Modifier.statusBarsPadding(),
        scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
        )
    )
}

@Composable
fun AnimalCard(item: AnimalItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            val name = item.raw.name ?: item.raw.characteristics?.commonName ?: "Unknown"
            Text(text = name, style = MaterialTheme.typography.titleMedium)

            Text("Phylum: ${item.raw.taxonomy?.phylum ?: "Unknown"}", style = MaterialTheme.typography.bodyMedium)
            Text("Scientific: ${item.raw.taxonomy?.scientificName ?: "Unknown"}", style = MaterialTheme.typography.bodyMedium)

            when (item.category) {
                AnimalCategory.DOG -> {
                    item.raw.characteristics?.slogan?.let { Text("Slogan: $it", style = MaterialTheme.typography.bodyMedium) }
                    item.raw.characteristics?.lifespan?.let { Text("Lifespan: $it", style = MaterialTheme.typography.bodyMedium) }
                }
                AnimalCategory.BIRD -> {
                    item.raw.characteristics?.wingspan?.let { Text("Wingspan: $it", style = MaterialTheme.typography.bodyMedium) }
                    item.raw.characteristics?.habitat?.let { Text("Habitat: $it", style = MaterialTheme.typography.bodyMedium) }
                }
                AnimalCategory.BUG -> {
                    item.raw.characteristics?.prey?.let { Text("Prey: $it", style = MaterialTheme.typography.bodyMedium) }
                    item.raw.characteristics?.predators?.let { Text("Predators: $it", style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
    }
}