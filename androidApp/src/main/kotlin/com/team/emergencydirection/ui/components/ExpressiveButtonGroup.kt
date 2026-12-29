package com.team.emergencydirection.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ButtonGroupItem<T>(
    val value: T,
    val label: String,
    val icon: String? = null
)

/**
 * Expressive Segmented Button Group component.
 * Used for rapid mode switching, disaster type filters, and roll call attendance.
 */
@Composable
fun <T> ExpressiveButtonGroup(
    items: List<ButtonGroupItem<T>>,
    selectedItem: T,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    selectedContainerColor: Color = MaterialTheme.colorScheme.primary,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEach { item ->
                val isSelected = item.value == selectedItem

                Button(
                    onClick = { onItemSelected(item.value) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) selectedContainerColor else Color.Transparent,
                        contentColor = if (isSelected) selectedContentColor else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    elevation = null,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (item.icon != null) {
                            Text(
                                text = item.icon,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                        }
                        Text(
                            text = item.label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
@com.team.emergencydirection.ui.preview.ComponentPreviews
@Composable
fun ExpressiveButtonGroupPreview() {
    var selected by remember { mutableStateOf("SAFE") }
    com.team.emergencydirection.ui.theme.MaterialExpressiveTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ExpressiveButtonGroup(
                items = listOf(
                    ButtonGroupItem("SAFE", "SAFE", "✅"),
                    ButtonGroupItem("MISSING", "MISSING", "⚠️"),
                    ButtonGroupItem("INJURED", "INJURED")
                ),
                selectedItem = selected,
                onItemSelected = { selected = it },
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedContentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}