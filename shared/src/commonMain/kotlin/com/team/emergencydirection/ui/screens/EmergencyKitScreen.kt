package com.team.emergencydirection.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.EmergencyKitItem
import com.team.emergencydirection.ui.components.ExpressiveButton

@Composable
fun EmergencyKitScreen(
    onBack: () -> Unit
) {
    var kitItems by remember {
        mutableStateOf(
            listOf(
                EmergencyKitItem("kit-1", "Drinking Water", "At least 3 litres per person per day", isPacked = true),
                EmergencyKitItem("kit-2", "Dry Food & Energy Bars", "Non-perishable food for at least 3 days", isPacked = true),
                EmergencyKitItem("kit-3", "Medicines & First Aid Box", "Prescription medicines and bandage box", isPacked = true),
                EmergencyKitItem("kit-4", "Torch & Batteries", "Flashlight with spare cells", isPacked = true),
                EmergencyKitItem("kit-5", "ID Documents", "Student ID, Insurance & Emergency Contact card in waterproof pouch", isPacked = false),
                EmergencyKitItem("kit-6", "Fully Charged Power Bank", "Spare battery pack for mobile phone", isPacked = false),
                EmergencyKitItem("kit-7", "Emergency Whistle", "High-pitch whistle to signal rescuers", isPacked = false)
            )
        )
    }

    val packedCount = kitItems.count { it.isPacked }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "EMERGENCY PREPAREDNESS",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Evacuation Kit Checklist",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "$packedCount of ${kitItems.size} PACKED",
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(kitItems) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = item.isPacked,
                                onCheckedChange = { isChecked ->
                                    kitItems = kitItems.map { if (it.id == item.id) it.copy(isPacked = isChecked) else it }
                                }
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.description,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        ExpressiveButton(
            text = "Save Checklist to Device",
            onClick = onBack,
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary
        )
    }
}
