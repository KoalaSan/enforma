package com.koalasa.enforma.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.koalasa.enforma.data.dayNames
import java.time.LocalDate

@Composable
fun CalendarDayCell(
    date: LocalDate?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    isToday: Boolean = false,
    sessionCount: Int = 0,
    planLabel: String? = null,
    restDay: Boolean = false,
    completed: Boolean = false,
    showWeekday: Boolean = false,
) {
    if (date == null) {
        Box(modifier = modifier.height(if (showWeekday) 96.dp else 64.dp))
        return
    }
    val containerColor = when {
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        restDay -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    }
    val contentColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
        restDay -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val todayBorder = if (isToday) {
        Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
    } else {
        Modifier
    }
    Card(
        modifier = modifier.height(if (showWeekday) 96.dp else 64.dp).padding(2.dp).then(todayBorder),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor, contentColor = contentColor),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (showWeekday) {
                Text(
                    dayNames[date.dayOfWeek.value - 1],
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.8f),
                )
            }
            Text(
                date.dayOfMonth.toString(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Bold,
                color = contentColor,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (sessionCount > 0) {
                    Box(Modifier.size(8.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
                    if (sessionCount > 1) {
                        Text("$sessionCount", style = MaterialTheme.typography.labelSmall, color = contentColor)
                    }
                }
                if (planLabel != null) {
                    Box(
                        modifier = Modifier.size(14.dp).border(1.dp, contentColor, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            planLabel.first().uppercaseChar().toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor,
                        )
                    }
                }
                if (completed) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = "Completado",
                        modifier = Modifier.size(13.dp),
                        tint = contentColor,
                    )
                }
            }
        }
    }
}
