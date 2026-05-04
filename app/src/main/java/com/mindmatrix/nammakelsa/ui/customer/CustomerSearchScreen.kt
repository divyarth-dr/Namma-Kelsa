package com.mindmatrix.nammakelsa.ui.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindmatrix.nammakelsa.model.CustomerSearchWorker
import com.mindmatrix.nammakelsa.ui.theme.NammaKelsaTheme
import com.mindmatrix.nammakelsa.viewmodel.CustomerSearchViewModel
import kotlin.math.roundToInt



/**
 * Homeowner **search** experience: trade chips, max-distance slider, [LazyColumn] of [WorkerCard]s.
 * Backed by in-memory dummy data in [CustomerSearchViewModel] (no Firestore yet).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomerSearchScreen(
    modifier: Modifier = Modifier,
    viewModel: CustomerSearchViewModel = viewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToWorkerDetail: (String) -> Unit = {}
) {
    val selectedSkill by viewModel.selectedSkillFilter.collectAsStateWithLifecycle()
    val maxDist by viewModel.maxDistance.collectAsStateWithLifecycle()
    val workers by viewModel.filteredWorkers.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                            )
                            Text(
                                text = "Find workers",
                                modifier = Modifier.padding(start = 8.dp),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
            ) {
                SearchFilterHeader(
                    skillOptions = viewModel.skillFilterOptions,
                    selectedSkillFilter = selectedSkill,
                    onSkillSelected = viewModel::onSkillFilterSelected,
                    onAllTradesClick = viewModel::onClearSkillFilter,
                    maxDistanceKm = maxDist,
                    onMaxDistanceChange = viewModel::onMaxDistanceChange,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                        androidx.compose.material3.CircularProgressIndicator()
                    }
                } else if (errorMessage != null) {
                    Column(
                        modifier = Modifier.fillMaxSize().weight(1f).padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(16.dp))
                        androidx.compose.material3.Button(onClick = { /* Retry logic could be added to ViewModel */ }) {
                            Text("Retry")
                        }
                    }
                } else if (workers.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize().weight(1f).padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = "No workers found", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    Text(
                        text = "${workers.size} nearby",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(items = workers, key = { it.id }) { worker ->
                            WorkerCard(
                                worker = worker,
                                onCardClick = { onNavigateToWorkerDetail(worker.id) }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(24.dp)) }
                    }
                }
            }
        }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchFilterHeader(
    skillOptions: List<String>,
    selectedSkillFilter: String,
    onSkillSelected: (String) -> Unit,
    onAllTradesClick: () -> Unit,
    maxDistanceKm: Float,
    onMaxDistanceChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.FilterList,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Filters",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 8.dp),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Trade",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val allSelected = selectedSkillFilter.isBlank()
            FilterChip(
                selected = allSelected,
                onClick = onAllTradesClick,
                label = { Text("All") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
            skillOptions.forEach { label ->
                val selected = selectedSkillFilter.equals(label, ignoreCase = true)
                FilterChip(
                    selected = selected,
                    onClick = { onSkillSelected(label) },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Map,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Within ${maxDistanceKm.roundToInt()} km",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        Text(
            text = "Slide to include workers farther away (2–10 km).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )

        Slider(
            value = maxDistanceKm,
            onValueChange = onMaxDistanceChange,
            valueRange = CustomerSearchViewModel.MIN_DISTANCE_KM..CustomerSearchViewModel.MAX_DISTANCE_KM,
            /* Continuous thumb; filter uses rounded km — avoids step-count edge cases across Compose versions. */
            steps = 0,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
            ),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "${CustomerSearchViewModel.MIN_DISTANCE_KM.toInt()} km",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "${CustomerSearchViewModel.MAX_DISTANCE_KM.toInt()} km",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 780)
@Composable
private fun CustomerSearchScreenPreview() {
    NammaKelsaTheme(dynamicColor = false) {
        Column(Modifier.padding(16.dp)) {
                SearchFilterHeader(
                    skillOptions = listOf("Painter", "Plumber", "Gardener", "Tiler", "Electrician"),
                    selectedSkillFilter = "Painter",
                    onSkillSelected = {},
                    onAllTradesClick = {},
                    maxDistanceKm = 6f,
                    onMaxDistanceChange = {},
                )
                Spacer(Modifier.height(12.dp))
                WorkerCard(
                    worker = CustomerSearchWorker(
                        id = "1",
                        name = "Ravi Kumar",
                        skill = "Painter",
                        dailyRateInr = 800,
                        distanceKm = 2,
                        isAvailable = true,
                    ),
                )
            }
    }
}
