package com.bracelet.pricing.ui.inventory.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.bracelet.pricing.domain.model.BeadMaterial
import com.bracelet.pricing.domain.model.BeadShape
import com.bracelet.pricing.domain.model.StockCategory
import com.bracelet.pricing.domain.model.StockItem
import com.bracelet.pricing.util.CurrencyFormatter
import com.bracelet.pricing.util.InputSanitizer

/**
 * Modal dialog for creating a new inventory item or modifying an existing [StockItem].
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditStockDialog(
    initialItem: StockItem?,
    onSave: (StockItem) -> Unit,
    onDismiss: () -> Unit
) {
    val isEditingExisting = initialItem != null && initialItem.id != 0L

    var category by remember { mutableStateOf(initialItem?.category ?: StockCategory.BEAD) }
    var name by remember { mutableStateOf(initialItem?.name ?: "") }
    var color by remember { mutableStateOf(initialItem?.color ?: "") }
    var finish by remember { mutableStateOf(initialItem?.finish ?: "Gold") }
    var materialType by remember { mutableStateOf(initialItem?.materialType ?: BeadMaterial.NATURAL_STONE.displayName) }
    var shape by remember { mutableStateOf(initialItem?.shape ?: BeadShape.ROUND.displayName) }
    var sizeMmInput by remember { mutableStateOf(initialItem?.let { CurrencyFormatter.formatInputNumber(it.sizeMm) } ?: "") }
    var quantityInStockInput by remember { mutableStateOf(if (initialItem != null && initialItem.quantityInStock > 0) initialItem.quantityInStock.toString() else "") }
    var packPriceInput by remember { mutableStateOf(initialItem?.let { CurrencyFormatter.formatInputNumber(it.packPrice) } ?: "") }
    var packQuantityInput by remember { mutableStateOf(if (initialItem != null && initialItem.packQuantity > 0) initialItem.packQuantity.toString() else "") }
    var spoolLengthInput by remember { mutableStateOf(initialItem?.let { CurrencyFormatter.formatInputNumber(it.spoolLengthMeters) } ?: "") }
    var remainingSpoolInput by remember { mutableStateOf(initialItem?.let { CurrencyFormatter.formatInputNumber(it.remainingMetersOnCurrentSpool) } ?: "") }
    var notes by remember { mutableStateOf(initialItem?.notes ?: "") }
    var showNameError by remember { mutableStateOf(false) }

    var categoryExpanded by remember { mutableStateOf(false) }
    var materialExpanded by remember { mutableStateOf(false) }
    var shapeExpanded by remember { mutableStateOf(false) }

    val calculatedUnitCost = remember(category, packPriceInput, packQuantityInput) {
        val price = packPriceInput.toDoubleOrNull() ?: 0.0
        when (category) {
            StockCategory.STRING, StockCategory.PACKAGING -> price
            else -> {
                val qty = packQuantityInput.toIntOrNull() ?: 1
                if (qty > 0) price / qty else 0.0
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (!isEditingExisting) "Add to Stock Inventory" else "Edit Stock Item",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                // Category Dropdown
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = category.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        listOf(StockCategory.BEAD, StockCategory.CHARM, StockCategory.STRING, StockCategory.PACKAGING).forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.displayName) },
                                onClick = {
                                    category = cat
                                    showNameError = false
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                when (category) {
                    StockCategory.BEAD -> {
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                if (it.isNotBlank()) showNameError = false
                            },
                            label = { Text("Bead Name *") },
                            placeholder = { Text("e.g. Matte Lava Stone") },
                            isError = showNameError,
                            supportingText = if (showNameError) ({ Text("Please enter a bead name") }) else null,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = color,
                            onValueChange = { color = it },
                            label = { Text("Color / Finish") },
                            placeholder = { Text("e.g. Matte Black, Rose Quartz") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        ExposedDropdownMenuBox(
                            expanded = materialExpanded,
                            onExpandedChange = { materialExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = materialType,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Material Type") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = materialExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = materialExpanded,
                                onDismissRequest = { materialExpanded = false }
                            ) {
                                BeadMaterial.entries.forEach { mat ->
                                    DropdownMenuItem(
                                        text = { Text(mat.displayName) },
                                        onClick = {
                                            materialType = mat.displayName
                                            materialExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = shapeExpanded,
                            onExpandedChange = { shapeExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = shape,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Bead Shape") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = shapeExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = shapeExpanded,
                                onDismissRequest = { shapeExpanded = false }
                            ) {
                                BeadShape.entries.forEach { sh ->
                                    DropdownMenuItem(
                                        text = { Text(sh.displayName) },
                                        onClick = {
                                            shape = sh.displayName
                                            shapeExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = sizeMmInput,
                                onValueChange = { sizeMmInput = sanitizeDecimal(it) },
                                label = { Text("Size (mm)") },
                                placeholder = { Text("8") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = quantityInStockInput,
                                onValueChange = { quantityInStockInput = it.filter { c -> c.isDigit() } },
                                label = { Text("Qty in Stock") },
                                placeholder = { Text("50") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = packPriceInput,
                                onValueChange = { packPriceInput = sanitizeDecimal(it) },
                                label = { Text("Pack Price (R)") },
                                placeholder = { Text("45.00") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = packQuantityInput,
                                onValueChange = { packQuantityInput = it.filter { c -> c.isDigit() } },
                                label = { Text("Pcs / Pack") },
                                placeholder = { Text("48") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Text(
                            text = "Unit Cost: ${CurrencyFormatter.formatRand(calculatedUnitCost)} / bead",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    StockCategory.CHARM -> {
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                if (it.isNotBlank()) showNameError = false
                            },
                            label = { Text("Charm Name *") },
                            placeholder = { Text("e.g. Star Charm, Heart Pendant") },
                            isError = showNameError,
                            supportingText = if (showNameError) ({ Text("Please enter a charm name") }) else null,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Metallic Finish / Type:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Gold", "Silver", "Other").forEach { f ->
                                    FilterChip(
                                        selected = finish.equals(f, ignoreCase = true),
                                        onClick = { finish = f },
                                        label = { Text(f, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = packPriceInput,
                                onValueChange = { packPriceInput = sanitizeDecimal(it) },
                                label = { Text("Pack Price (R)") },
                                placeholder = { Text("20.00") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = packQuantityInput,
                                onValueChange = { packQuantityInput = it.filter { c -> c.isDigit() } },
                                label = { Text("Pcs / Pack") },
                                placeholder = { Text("1") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = quantityInStockInput,
                            onValueChange = { quantityInStockInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Qty in Stock") },
                            placeholder = { Text("10") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Cost: ${CurrencyFormatter.formatRand(calculatedUnitCost)} / charm",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    StockCategory.STRING -> {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Cord Name (Optional)") },
                            placeholder = { Text("e.g. 0.8mm Clear Elastic") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Quick Spool Length:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(5.0, 10.0, 20.0, 50.0).forEach { m ->
                                    val isSelected = spoolLengthInput.toDoubleOrNull() == m
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { spoolLengthInput = m.toInt().toString() },
                                        label = { Text("${m.toInt()}m Spool", style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = spoolLengthInput,
                                onValueChange = { spoolLengthInput = sanitizeDecimal(it) },
                                label = { Text("Spool Len (m)") },
                                placeholder = { Text("10") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = packPriceInput,
                                onValueChange = { packPriceInput = sanitizeDecimal(it) },
                                label = { Text("Spool Price (R)") },
                                placeholder = { Text("45.00") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = quantityInStockInput,
                                onValueChange = { quantityInStockInput = it.filter { c -> c.isDigit() } },
                                label = { Text("Spools in Stock") },
                                placeholder = { Text("3") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )

                            if (isEditingExisting) {
                                OutlinedTextField(
                                    value = remainingSpoolInput,
                                    onValueChange = { remainingSpoolInput = sanitizeDecimal(it) },
                                    label = { Text("Left on Roll (m)") },
                                    placeholder = { Text(spoolLengthInput.ifBlank { "10" }) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    StockCategory.PACKAGING -> {
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                if (it.isNotBlank()) showNameError = false
                            },
                            label = { Text("Packaging Name *") },
                            placeholder = { Text("e.g. Velvet Pouch, Backing Card") },
                            isError = showNameError,
                            supportingText = if (showNameError) ({ Text("Please enter a packaging name") }) else null,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = packPriceInput,
                                onValueChange = { packPriceInput = sanitizeDecimal(it) },
                                label = { Text("Price Each (R)") },
                                placeholder = { Text("3.50") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = quantityInStockInput,
                                onValueChange = { quantityInStockInput = it.filter { c -> c.isDigit() } },
                                label = { Text("Qty in Stock") },
                                placeholder = { Text("25") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    StockCategory.ALL -> {}
                }

                // Supplier / SKU Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Supplier / SKU / Notes (Optional)") },
                    placeholder = { Text("e.g. Supplier code, market name") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                // Action Buttons Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            if (category != StockCategory.STRING && name.isBlank()) {
                                showNameError = true
                                return@Button
                            }

                            val spoolLen = maxOf(0.1, spoolLengthInput.toDoubleOrNull() ?: 10.0)
                            val finalName = when (category) {
                                StockCategory.STRING -> {
                                    val m = CurrencyFormatter.formatInputNumber(spoolLen)
                                    name.trim().ifBlank { "${m}m Spool" }
                                }
                                else -> name.trim()
                            }
                            val price = packPriceInput.toDoubleOrNull() ?: 0.0
                            val qtyInPack = maxOf(1, packQuantityInput.toIntOrNull() ?: 1)
                            val qtyInStock = quantityInStockInput.toIntOrNull() ?: 0
                            val remainingMeters = if (isEditingExisting) {
                                (remainingSpoolInput.toDoubleOrNull() ?: spoolLen).coerceIn(0.0, spoolLen)
                            } else {
                                if (qtyInStock > 0) spoolLen else 0.0
                            }

                            val newItem = StockItem(
                                id = initialItem?.id ?: 0L,
                                category = category,
                                name = finalName,
                                color = color.trim(),
                                finish = finish,
                                materialType = materialType,
                                shape = shape,
                                sizeMm = sizeMmInput.toDoubleOrNull() ?: 8.0,
                                quantityInStock = qtyInStock,
                                packPrice = price,
                                packQuantity = if (category == StockCategory.STRING || category == StockCategory.PACKAGING) 1 else qtyInPack,
                                unitCost = calculatedUnitCost,
                                spoolLengthMeters = spoolLen,
                                remainingMetersOnCurrentSpool = remainingMeters,
                                notes = notes.trim()
                            )
                            onSave(newItem)
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save Item")
                    }
                }
            }
        }
    }
}

private fun sanitizeDecimal(raw: String): String = InputSanitizer.sanitizeDecimal(raw)
