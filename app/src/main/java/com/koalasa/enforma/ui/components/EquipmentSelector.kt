package com.koalasa.enforma.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.koalasa.enforma.data.Equipment
import com.koalasa.enforma.data.EquipmentGroup


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EquipmentSelector(
    selected: List<Equipment>,
    onToggle: (Equipment) -> Unit,
    modifier: Modifier = Modifier,
    singleSelection: Boolean = false,
) {
    var query by remember { mutableStateOf("") }
    var group by remember { mutableStateOf<EquipmentGroup?>(EquipmentGroup.BASICO) }
    val visible = Equipment.entries.filter { item ->
        (group == null || item.group == group) &&
            (query.isBlank() || item.label.contains(query, true))
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Buscar material") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 0.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(
                    selected = group == null,
                    onClick = { group = null },
                    label = { Text("Todos") },
                )
            }
            items(EquipmentGroup.entries, key = { it.name }) { itemGroup ->
                FilterChip(
                    selected = group == itemGroup,
                    onClick = { group = itemGroup },
                    label = { Text(itemGroup.label) },
                )
            }
        }
        Text(
            text = if (singleSelection) "Elige el material principal" else "${selected.size} elementos seleccionados · los básicos siempre están activos",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            selected.forEach { item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    EquipmentDrawing(item, Modifier.size(20.dp))
                    Text(item.label, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            visible.forEach { item ->
                val isSelected = item in selected
                FilterChip(
                    selected = isSelected,
                    enabled = singleSelection || !item.isRequired,
                    onClick = { onToggle(item) },
                    leadingIcon = {
                        EquipmentDrawing(
                            equipment = item,
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(equipmentTint(item).copy(alpha = if (isSelected) 0.2f else 0.1f))
                                .size(22.dp),
                        )
                    },
                    label = {
                        Text(
                            if (!singleSelection && item.isRequired) "${item.label} · fijo" else item.label,
                        )
                    },
                )
            }
        }
    }
}
