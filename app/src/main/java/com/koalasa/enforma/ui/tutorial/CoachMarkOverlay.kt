package com.koalasa.enforma.ui.tutorial

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.koalasa.enforma.data.Movement
import com.koalasa.enforma.ui.components.FirstTimePhoto

private const val TutorialStepCount = 8

private val TutorialMovements = listOf(
    Movement.SALTAR,
    Movement.LEVANTAR,
    Movement.SENTADILLA,
    Movement.FLEXION,
    Movement.ESTIRAR,
    Movement.CARRERA,
    Movement.REMO,
    Movement.PLANCHA,
)

@Composable
fun CoachMarkOverlay(
    step: Int,
    title: String,
    body: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    val current = step.coerceIn(0, TutorialStepCount - 1)
    val isLast = current == TutorialStepCount - 1

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.08f),
                shape = RoundedCornerShape(28.dp),
            )
            .padding(6.dp),
    ) {
        Card(
            modifier = Modifier.border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                shape = RoundedCornerShape(24.dp),
            ),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Paso ${current + 1} de $TutorialStepCount",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = onSkip) {
                        Text("Saltar", style = MaterialTheme.typography.labelLarge)
                    }
                }
                CoachMarkDots(current = current)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    FirstTimePhoto(
                        movement = TutorialMovements[current],
                        modifier = Modifier.size(72.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Start,
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onPrevious,
                        enabled = current > 0,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Atrás")
                    }
                    Button(
                        onClick = onNext,
                        modifier = Modifier.weight(1.4f),
                    ) {
                        Text(if (isLast) "Empezar" else "Siguiente")
                    }
                }
            }
        }
    }
}

@Composable
private fun CoachMarkDots(current: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(TutorialStepCount) { index ->
            Box(
                modifier = Modifier
                    .size(if (index == current) 22.dp else 8.dp, 8.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            index == current -> MaterialTheme.colorScheme.primary
                            index < current -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.outlineVariant
                        },
                    ),
            )
        }
    }
}
