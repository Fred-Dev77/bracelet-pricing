package com.bracelet.pricing.ui.history

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bracelet.pricing.ui.components.ShareQuoteSheet
import com.bracelet.pricing.ui.components.horizontalFadingEdge
import com.bracelet.pricing.ui.components.verticalFadingEdge
import com.bracelet.pricing.ui.history.components.HistoryItemCard
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec
import com.bracelet.pricing.util.ShareHelper

/**
 * Screen composable displaying saved historical bracelet calculations, search bar, sort order,
 * delete confirmation, and Customer Quote / Spec Sheet sharing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onSelectCalculation: (Long) -> Unit,
    onScrollOffsetChange: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val scrollPx by remember {
        derivedStateOf {
            (listState.firstVisibleItemIndex * 180 + listState.firstVisibleItemScrollOffset).toFloat()
        }
    }
    LaunchedEffect(scrollPx) {
        onScrollOffsetChange(scrollPx)
    }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissUserMessage()
        }
    }

    uiState.shareTarget?.let { target ->
        ShareQuoteSheet(
            calculation = target,
            onShare = { format -> ShareHelper.shareQuote(context, target, format) },
            onCopy = { format ->
                ShareHelper.copyQuoteToClipboard(context, target, format)
                viewModel.showInfoMessage("${format.title} copied to clipboard")
            },
            onDismiss = { viewModel.dismissShareSheet() }
        )
    }

    uiState.pendingDeleteItem?.let { target ->
        AlertDialog(
            onDismissRequest = { viewModel.cancelDeleteCalculation() },
            title = { Text("Delete Saved Design?") },
            text = {
                Text("Permanently remove \"${target.title.ifBlank { "Untitled Bracelet" }}\" from your history?")
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmDeleteCalculation() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelDeleteCalculation() }) {
                    Text("Cancel")
                }
            }
        )
    }

    val spec = LocalThemeVisualSpec.current

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Calculation History",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Past quotes, recipes & designs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = spec.chromeBarColor
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(imageVector = Icons.Rounded.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                placeholder = { Text("Search title, notes, beads, fit...") },
                shape = spec.controlShape,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )

            // Count + Sort Chips with Masked Fading Edge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${uiState.calculations.size} design${if (uiState.calculations.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .horizontalFadingEdge(startFade = 6.dp, endFade = 16.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HistorySortOrder.entries.forEach { order ->
                        FilterChip(
                            selected = uiState.sortOrder == order,
                            onClick = { viewModel.onSortOrderChange(order) },
                            label = { Text(order.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }

            if (uiState.calculations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = if (uiState.searchQuery.isBlank()) "No saved calculations yet" else "No matching records found",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (uiState.searchQuery.isBlank()) "Calculations saved in the Calculator will appear here." else "Try another search term.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalFadingEdge(topFade = 8.dp, bottomFade = 18.dp),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.calculations, key = { it.id }) { calculation ->
                        HistoryItemCard(
                            calculation = calculation,
                            onClick = { onSelectCalculation(calculation.id) },
                            onShare = { viewModel.openShareSheet(calculation) },
                            onDelete = { viewModel.requestDeleteCalculation(calculation) }
                        )
                    }
                }
            }
        }
    }
}
