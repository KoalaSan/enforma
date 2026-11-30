package com.koalasa.enforma.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.koalasa.enforma.MainViewModel
import com.koalasa.enforma.Routes
import com.koalasa.enforma.data.allExercises
import com.koalasa.enforma.data.label
import com.koalasa.enforma.data.templateById
import com.koalasa.enforma.ui.components.ConfirmDialog
import com.koalasa.enforma.ui.components.ExerciseThumb
import com.koalasa.enforma.ui.components.RoutineTemplateThumb
import com.koalasa.enforma.ui.components.categoryColor
import com.koalasa.enforma.util.formatClock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateDetailScreen(
    navController: NavHostController,
    viewModel: MainViewModel,
    templateId: String,
) {
    val appData by viewModel.appData.collectAsState()
    val template = templateById(templateId, appData.templates)
    val exercises = allExercises(appData.customExercises)
    var showDelete by remember { mutableStateOf(false) }

    if (template == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(title = { Text("Plantilla") }, navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            })
            Text("No se encontró la plantilla.", modifier = Modifier.padding(20.dp))
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(template.name, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )

            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = categoryColor(template.category).copy(alpha = 0.13f),
                        ),
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            RoutineTemplateThumb(
                                template = template,
                                modifier = Modifier.size(96.dp).align(Alignment.CenterHorizontally),
                            )
                            Text(
                                template.category.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = categoryColor(template.category),
                                fontWeight = FontWeight.Bold,
                            )
                            Text(template.description, style = MaterialTheme.typography.bodyMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                MetaText("${template.durationMinutes} min", "Duración")
                                MetaText("${template.exercises.size}", "Ejercicios")
                                MetaText("${template.exercises.sumOf { it.sets }}", "Series")
                                MetaText(template.level.label(), "Nivel")
                            }
                        }
                    }
                }

                if (template.tags.isNotEmpty()) {
                    item {
                        Text("Etiquetas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            template.tags.forEach { tag ->
                                AssistChip(onClick = {}, enabled = false, label = { Text(tag) })
                            }
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                viewModel.duplicateTemplate(template.id)?.let { id ->
                                    navController.navigate(Routes.templateDetail(id))
                                }
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Duplicar")
                        }
                        if (template.isCustom) {
                            OutlinedButton(
                                onClick = { navController.navigate(Routes.templateEditor(template.id)) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Editar")
                            }
                            OutlinedButton(
                                onClick = { showDelete = true },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Eliminar")
                            }
                        }
                    }
                }

                item {
                    Text("Ejercicios", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                itemsIndexed(template.exercises) { index, item ->
                    val exercise = exercises.find { it.id == item.exerciseId }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (exercise != null) {
                                ExerciseThumb(exercise = exercise, modifier = Modifier.size(58.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${index + 1}. ${exercise?.name ?: item.exerciseId}", fontWeight = FontWeight.Bold)
                                Text(
                                    if (item.isTimed) "${item.sets} × ${formatClock(item.durationSeconds)}"
                                    else "${item.sets} × ${item.reps} repeticiones",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (item.restSeconds > 0) {
                                    Text(
                                        "Descanso: ${item.restSeconds} s",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                viewModel.createRoutineFromTemplate(template.id)?.let { id ->
                    navController.navigate(Routes.routineDetail(id))
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text("  Crear rutina desde plantilla")
        }
    }

    if (showDelete) {
        ConfirmDialog(
            title = "Eliminar plantilla",
            message = "¿Quieres eliminar «${template.name}»? No se borrarán tus rutinas guardadas.",
            confirmLabel = "Eliminar",
            onConfirm = {
                viewModel.deleteTemplate(template.id)
                showDelete = false
                navController.popBackStack()
            },
            onDismiss = { showDelete = false },
        )
    }
}

@Composable
private fun MetaText(value: String, label: String) {
    Column {
        Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
