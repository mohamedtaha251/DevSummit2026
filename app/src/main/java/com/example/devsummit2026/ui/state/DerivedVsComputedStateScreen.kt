package com.example.devsummit2026.ui.state

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.sqrt

private val RecommendedBg = Color(0xFFD8F5DF)
private val RecommendedFg = Color(0xFF146C2E)
private val NotRecommendedBg = Color(0xFFFFDAD6)
private val NotRecommendedFg = Color(0xFFB3261E)

private enum class StateMode(val label: String) {
    COMPUTED("Computed (remember)"),
    DERIVED("Derived (derivedStateOf)")
}

private enum class HeavyFilter(val label: String) {
    ALL("All"),
    EVEN("Even"),
    HIGH("High")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DerivedVsComputedStateScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Heavy Computation", "Simple Computation")

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Derived vs Computed State",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Scroll both tabs to feel the difference",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            when (selectedTab) {
                0 -> HeavyComputationTab(modifier = Modifier.weight(1f))
                else -> SimpleComputationTab(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HeavyComputationTab(modifier: Modifier = Modifier) {
    var mode by remember { mutableStateOf(StateMode.COMPUTED) }
    var filter by remember { mutableStateOf(HeavyFilter.ALL) }
    val listState = rememberLazyListState()

    val calcCounter = remember(mode) { AtomicInteger(0) }
    val lastNanos = remember(mode) { AtomicLong(0L) }
    var displayedCalcs by remember(mode) { mutableIntStateOf(0) }
    var displayedMs by remember(mode) { mutableStateOf("0.00 ms") }
    var uiUpdates by remember(mode) { mutableIntStateOf(0) }

    // Heavy tab: Derived threshold is Recommended (Green); Computed on every scroll index is Slow (Red).
    val isRecommended = mode == StateMode.DERIVED

    val computedSummary = if (mode == StateMode.COMPUTED) {
        val scrollIndex = listState.firstVisibleItemIndex
        remember(scrollIndex, filter) {
            runHeavyComputation(filter, visibleHint = scrollIndex, calcCounter, lastNanos)
        }
    } else {
        val isPastThreshold by remember {
            derivedStateOf { listState.firstVisibleItemIndex > 5 }
        }
        remember(isPastThreshold, filter) {
            runHeavyComputation(
                filter = filter,
                visibleHint = if (isPastThreshold) 1 else 0,
                calcCounter = calcCounter,
                lastNanos = lastNanos
            )
        }
    }

    LaunchedEffect(mode, filter, listState.firstVisibleItemIndex) {
        displayedCalcs = calcCounter.get()
        displayedMs = String.format("%.2f ms", lastNanos.get() / 1_000_000.0)
    }

    LaunchedEffect(computedSummary) {
        uiUpdates++
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ModeSelectorRow(
            selectedMode = mode,
            recommendedMode = StateMode.DERIVED,
            onModeSelected = { mode = it }
        )

        PerformanceStatsCard(
            isRecommended = isRecommended,
            badgeText = if (isRecommended) "Recommended • Smooth" else "Not Recommended • Laggy",
            calcTime = displayedMs,
            calculations = displayedCalcs,
            uiUpdates = uiUpdates,
            summaryText = "Matches: $computedSummary • Scroll idx: ${listState.firstVisibleItemIndex}"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HeavyFilter.entries.forEach { option ->
                FilterChip(
                    selected = filter == option,
                    onClick = { filter = option },
                    label = { Text(option.label) }
                )
            }
        }

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(40, key = { it }) { index ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Heavy Dataset Row #${index + 1} (${filter.label})",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun SimpleComputationTab(modifier: Modifier = Modifier) {
    var mode by remember { mutableStateOf(StateMode.COMPUTED) }
    val listState = rememberLazyListState()

    val calcCounter = remember(mode) { AtomicInteger(0) }
    val lastNanos = remember(mode) { AtomicLong(0L) }
    var displayedCalcs by remember(mode) { mutableIntStateOf(0) }
    var displayedMicros by remember(mode) { mutableStateOf("0 µs") }
    var uiUpdates by remember(mode) { mutableIntStateOf(0) }

    // Simple 1:1 tab: Computed (remember) is Recommended (Green); derivedStateOf is unnecessary (Red).
    val isRecommended = mode == StateMode.COMPUTED

    val progressPercent = if (mode == StateMode.COMPUTED) {
        val index = listState.firstVisibleItemIndex
        remember(index) {
            val start = System.nanoTime()
            val result = (index * 100) / 39
            lastNanos.set(System.nanoTime() - start)
            calcCounter.incrementAndGet()
            result
        }
    } else {
        remember(mode) {
            derivedStateOf {
                val start = System.nanoTime()
                val result = (listState.firstVisibleItemIndex * 100) / 39
                lastNanos.set(System.nanoTime() - start)
                calcCounter.incrementAndGet()
                result
            }
        }.value
    }

    LaunchedEffect(mode, listState.firstVisibleItemIndex) {
        displayedCalcs = calcCounter.get()
        displayedMicros = "${lastNanos.get() / 1_000} µs"
    }

    LaunchedEffect(progressPercent) {
        uiUpdates++
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ModeSelectorRow(
            selectedMode = mode,
            recommendedMode = StateMode.COMPUTED,
            onModeSelected = { mode = it }
        )

        PerformanceStatsCard(
            isRecommended = isRecommended,
            badgeText = if (isRecommended) "Recommended • Direct 1:1" else "Not Recommended • Extra Overhead",
            calcTime = displayedMicros,
            calculations = displayedCalcs,
            uiUpdates = uiUpdates,
            summaryText = "Index: ${listState.firstVisibleItemIndex} • Progress: $progressPercent%"
        )

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(40, key = { it }) { index ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Simple Row #${index + 1}",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeSelectorRow(
    selectedMode: StateMode,
    recommendedMode: StateMode,
    onModeSelected: (StateMode) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StateMode.entries.forEach { mode ->
            val isGood = mode == recommendedMode
            FilterChip(
                selected = selectedMode == mode,
                onClick = { onModeSelected(mode) },
                label = { Text(mode.label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = if (isGood) RecommendedBg else NotRecommendedBg,
                    selectedLabelColor = if (isGood) RecommendedFg else NotRecommendedFg
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PerformanceStatsCard(
    isRecommended: Boolean,
    badgeText: String,
    calcTime: String,
    calculations: Int,
    uiUpdates: Int,
    summaryText: String
) {
    val bgColor = if (isRecommended) RecommendedBg else NotRecommendedBg
    val fgColor = if (isRecommended) RecommendedFg else NotRecommendedFg

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = fgColor.copy(alpha = 0.14f)
            ) {
                Text(
                    text = badgeText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = fgColor
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatCell(label = "Calc Time", value = calcTime, fgColor = fgColor)
                StatCell(label = "Calculations", value = "$calculations", fgColor = fgColor)
                StatCell(label = "UI Updates", value = "$uiUpdates", fgColor = fgColor)
            }

            Text(
                text = summaryText,
                style = MaterialTheme.typography.labelMedium,
                color = fgColor
            )
        }
    }
}

@Composable
private fun StatCell(label: String, value: String, fgColor: Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fgColor.copy(alpha = 0.8f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = fgColor
        )
    }
}

/**
 * Heavy CPU loop (500,000 iterations) so running on every scroll index
 * causes unmistakable main-thread jank.
 */
private fun runHeavyComputation(
    filter: HeavyFilter,
    visibleHint: Int,
    calcCounter: AtomicInteger,
    lastNanos: AtomicLong
): Int {
    val start = System.nanoTime()
    var count = 0
    for (i in 1..500_000) {
        val score = sqrt((i + visibleHint).toDouble()).toInt()
        val match = when (filter) {
            HeavyFilter.ALL -> score > 0
            HeavyFilter.EVEN -> (i % 2 == 0) && score > 10
            HeavyFilter.HIGH -> score > 500
        }
        if (match) count++
    }
    lastNanos.set(System.nanoTime() - start)
    calcCounter.incrementAndGet()
    return count
}
