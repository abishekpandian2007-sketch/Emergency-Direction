package com.team.emergencydirection.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.FirstAidGuide

@Composable
fun FirstAidScreen(
    onCallEmergency112: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val guides = listOf(
        FirstAidGuide(
            id = "fa-cpr-adult",
            title = "CPR (Adult CPR — Adults Only, Not Breathing)",
            isAdultOnly = true,
            instructions = listOf(
                "Push hard in the centre of the chest, 5-6 cm deep, 100-120 a minute.",
                "If trained, give 2 breaths after every 30 pushes.",
                "Continue until emergency medical responders arrive."
            )
        ),
        FirstAidGuide(
            id = "fa-cpr-child",
            title = "CPR (Child CPR)",
            isUnverified = true,
            instructions = listOf(
                "TO BE VERIFIED — Consult certified pediatric medical guidance."
            )
        ),
        FirstAidGuide(
            id = "fa-choking",
            title = "Choking First Aid",
            isUnverified = true,
            instructions = listOf(
                "TO BE VERIFIED — Consult certified first aid choking protocol."
            )
        ),
        FirstAidGuide(
            id = "fa-bleeding",
            title = "Heavy Bleeding",
            instructions = listOf(
                "Press firmly on the wound with a clean cloth.",
                "Keep pressing continuously until emergency help arrives."
            )
        ),
        FirstAidGuide(
            id = "fa-burns",
            title = "Burns First Aid",
            instructions = listOf(
                "Cool under running water for 20 minutes.",
                "Do NOT apply ice, butter, or toothpaste."
            )
        ),
        FirstAidGuide(
            id = "fa-electric",
            title = "Electric Shock",
            instructions = listOf(
                "Do not touch the person until the power is safely switched off."
            )
        ),
        FirstAidGuide(
            id = "fa-snake",
            title = "Snake Bite First Aid",
            instructions = listOf(
                "Keep the person still and calm, and get to a hospital immediately.",
                "Do NOT cut or suck the bite wound."
            )
        )
    )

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
                        text = "OFFLINE MEDICAL GUIDANCE",
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "First Aid Guides",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (onBack != null) {
                    TextButton(onClick = onBack) {
                        Text("Back", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Text(
                    text = "📡 Works 100% offline without internet connection. Call 112 first for serious injuries.",
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(10.dp)
                )
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(guides) { guide ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (guide.isUnverified) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = guide.title,
                                    color = if (guide.isUnverified) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                if (guide.isAdultOnly) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "ADULTS ONLY",
                                            color = MaterialTheme.colorScheme.primary,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                if (guide.isUnverified) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "TO BE VERIFIED",
                                            color = MaterialTheme.colorScheme.tertiary,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            guide.instructions.forEach { step ->
                                Text(
                                    text = "• $step",
                                    color = if (guide.isUnverified) MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onCallEmergency112,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
        ) {
            Text("📞 CALL 112 EMERGENCY SERVICES", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
