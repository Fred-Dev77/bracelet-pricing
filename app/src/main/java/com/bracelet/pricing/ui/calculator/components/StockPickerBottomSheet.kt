package com.bracelet.pricing.ui.calculator.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bracelet.pricing.domain.model.StockCategory
import com.bracelet.pricing.domain.model.StockItem
import com.bracelet.pricing.ui.components.horizontalFadingEdge
import com.bracelet.pricing.ui.components.verticalFadingEdge
import com.bracelet.pricing.util.CurrencyFormatter
import com.bracelet.pricing.util.InputSanitizer

/**
 * Modal bottom sheet allowing users to search, filter by category (horizontally scrollable),
 * and pick items from inventory stock.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockPickerBottomSheet(
    stockList: List<StockItem>,
    initialCategory: StockCategory = StockCategory.BEAD,
    onSelectItem: (StockItem) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val filteredItems = stockList.filter { item ->
        val matchesCategory = if (selectedCategory == StockCategory.ALL) true else item.category == selectedCategory
        val matchesQuery = InputSanitizer.matchesForgivingQuery(
            searchQuery,
            item.displayName,
            item.name,
            item.color,
            item.materialType,
            item.shape,
            "${item.sizeMm.toInt()}mm",
            item.finish,
            item.notes
        )
        matchesCategory && matchesQuery
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Pick Item from Inventory",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "${filteredItems.size} item${if (filteredItems.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Horizontally scrollable Category Filter Chips with Masked Fading Edge
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalFadingEdge(startFade = 6.dp, endFade = 20.dp)
                    .horizontalScroll(rememberScrollState())
            ) {
                listOf(
                    StockCategory.ALL,
                    StockCategory.BEAD,
                    StockCategory.CHARM,
                    StockCategory.STRING,
                    StockCategory.PACKAGING
                ).forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.displayName, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            // Search input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(24.dp)) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                placeholder = { Text("Search inventory...") },
                shape = RoundedCornerShape(10.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

            // Stock Items List
            if (filteredItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching stock items found.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.6f)
                        .verticalFadingEdge(topFade = 8.dp, bottomFade = 16.dp),
                    contentPadding = PaddingValues(vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredItems, key = { it.id }) { item ->
                        StockPickerItemRow(
                            item = item,
                            onClick = {
                                onSelectItem(item)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StockPickerItemRow(
    item: StockItem,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                val specs = buildList {
                    when (item.category) {
                        StockCategory.BEAD -> {
                            add("${item.sizeMm.toInt()}mm")
                            if (item.shape.isNotBlank()) add(item.shape)
                            if (item.materialType.isNotBlank()) add(item.materialType)
                        }
                        StockCategory.CHARM -> {
                            add(item.finish)
                        }
                        StockCategory.STRING -> {
                            val remainingM = CurrencyFormatter.formatMeters(item.remainingMetersOnCurrentSpool)
                            val fullM = "${CurrencyFormatter.formatInputNumber(item.spoolLengthMeters)}m"
                            add("$remainingM / $fullM left")
                        }
                        StockCategory.PACKAGING -> {}
                        StockCategory.ALL -> {}
                    }
                }.joinToString(" • ")

                if (specs.isNotBlank()) {
                    Text(
                        text = specs,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val unitSuffix = when (item.category) {
                    StockCategory.STRING -> "/spool"
                    StockCategory.PACKAGING -> "/unit"
                    StockCategory.CHARM -> "/charm"
                    else -> "/bead"
                }
                Text(
                    text = "${CurrencyFormatter.formatRand(item.calculatedUnitCost)}$unitSuffix",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                val stockText = when {
                    item.isOutOfStock -> "Out of stock"
                    item.category == StockCategory.STRING -> "${item.quantityInStock} spool${if (item.quantityInStock == 1) "" else "s"}"
                    else -> "Stock: ${item.quantityInStock}"
                }
                val stockColor = when {
                    item.isOutOfStock -> MaterialTheme.colorScheme.error
                    item.isLowStock -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Text(
                    text = stockText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (item.isOutOfStock || item.isLowStock) FontWeight.Bold else FontWeight.Normal,
                    color = stockColor
                )
            }
        }
    }
}
