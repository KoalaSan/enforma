package com.koalasa.enforma.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.koalasa.enforma.MainViewModel
import com.koalasa.enforma.Routes
import com.koalasa.enforma.data.Movement
import com.koalasa.enforma.data.RoutineCategory
import com.koalasa.enforma.data.RoutineTemplate
import com.koalasa.enforma.data.allTemplates
import com.koalasa.enforma.data.label
import com.koalasa.enforma.ui.components.EmptyState
import com.koalasa.enforma.ui.components.categoryColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesScreen(navController: NavHostController, viewModel: MainViewModel) {
    val appData by viewModel.appData.collectAsState()
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<RoutineCategory?>(null) }
    var customOnly by remember { mutableStateOf(false) }
    var selectedTag by remember { mutableStateOf<String?>(null) }

    val templates = allTemplates(appData.templates).filter { template ->
        (category == null || template.category == category) &&
            (!customOnly || template.isCustom) &&
            (selectedTag == null || selectedTag in template.tags) &&
            (query.isBlank() ||
                template.name.contains(query, true) ||
                template.description.contains(query, true) ||
                template.tags.any { it.contains(query, true) })
    }.sortedWith(compareByDescending<RoutineTemplate> { it.isCustom }.thenBy { it.name })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Plantillas", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(
                        onClick = {
                            navController.navigate(Routes.ROUTINES) {
                                popUpTo(Routes.ROUTINES) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                    ) {
                        Icon(Icons.Filled.FitnessCenter, contentDescription = "Rutinas")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Routes.templateEditor("new")) },
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("Nueva plantilla")
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Buscar plantilla") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 4.dp),
            ) {
                item {
                    FilterChip(
                        selected = customOnly,
                        onClick = { customOnly = !customOnly },
                        label = { Text("Mis plantillas") },
                    )
                }
                (listOf<RoutineCategory?>(null) + RoutineCategory.entries).forEach { itemCategory ->
                    item {
                        FilterChip(
                            selected = category == itemCategory,
                            onClick = { category = itemCategory },
                            label = { Text(itemCategory?.label ?: "Todas") },
                        )
                    }
                }
            }
            Text(
                "Etiquetas",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 20.dp, top = 4.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 4.dp),
            ) {
                item {
                    FilterChip(
                        selected = selectedTag == null,
                        onClick = { selectedTag = null },
                        label = { Text("Todas") },
                    )
                }
                appData.tags.forEach { tag ->
                    item {
                        FilterChip(
                            selected = selectedTag == tag,
                            onClick = { selectedTag = tag },
                            label = { Text(tag) },
                        )
                    }
                }
            }
            if (templates.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.FitnessCenter,
                    title = "No hay plantillas",
                    description = "Prueba con otra búsqueda o crea una plantilla nueva con el botón +.",
                    movement = Movement.LEVANTAR,
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(templates, key = { it.id }) { template ->
                        TemplateCard(
                            template = template,
                            onClick = { navController.navigate(Routes.templateDetail(template.id)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TemplateCard(template: RoutineTemplate, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Card(
                colors = CardDefaults.cardColors(containerColor = categoryColor(template.category)),
                modifier = Modifier.padding(top = 4.dp, end = 12.dp).size(width = 4.dp, height = 56.dp),
            ) {}
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    template.category.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = categoryColor(template.category),
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    template.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    template.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssistChip(onClick = {}, enabled = false, label = { Text("${template.durationMinutes} min") })
                    AssistChip(onClick = {}, enabled = false, label = { Text("${template.exercises.size} ejercicios") })
                    AssistChip(onClick = {}, enabled = false, label = { Text(template.level.label()) })
                }
                if (template.isCustom) {
                    Text(
                        "Personalizada",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
