package com.team.emergencydirection.ui.screens.firstaid

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.FirstAidGuide
import com.team.emergencydirection.ui.components.ExpressiveButton
import com.team.emergencydirection.ui.theme.AppThemeMode
import com.team.emergencydirection.ui.theme.MaterialExpressiveTheme

/**
 * Modern Material 3 Expressive Offline First Aid Screen.
 */
@Composable
fun FirstAidScreen(
    onCallEmergency112: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val guides = listOf(
        FirstAidGuide(
            id = "fa-cpr-adult",
            title = "CPR (Adults Only)",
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
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "OFFLINE MEDICAL GUIDANCE",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "First Aid Guides",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.MedicalServices, contentDescription = "Offline", tint = MaterialTheme.colorScheme.onTertiaryContainer)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Works 100% offline without internet connection. Call 112 first for serious injuries.",
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(guides) { guide ->
                val containerColor = if (guide.isUnverified) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceContainerHigh

                Card(
                    colors = CardDefaults.cardColors(containerColor = containerColor),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (guide.isUnverified) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = "Warning", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = guide.title,
                                    color = if (guide.isUnverified) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (guide.isAdultOnly) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "ADULT ONLY",
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (guide.isUnverified) {
                                Surface(
                                    color = MaterialTheme.colorScheme.error,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "UNVERIFIED",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        guide.instructions.forEachIndexed { index, step ->
                            Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                Surface(
                                    color = if (guide.isUnverified) MaterialTheme.colorScheme.error.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                    shape = CircleShape,
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("${index + 1}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (guide.isUnverified) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = step,
                                    color = if (guide.isUnverified) MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .navigationBarsPadding()
            ) {
                Button(
                    onClick = onCallEmergency112,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = "Call", tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("CALL EMERGENCY SERVICES (112)", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
                }

                if (onBack != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text("Back", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Preview(name = "1. Light Theme", showSystemUi = true)
@Composable
fun FirstAidScreenPreviewLight() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.LIGHT) {
        FirstAidScreen(onCallEmergency112 = {}, onBack = {})
    }
}

@Preview(name = "2. Dark Theme", showSystemUi = true)
@Composable
fun FirstAidScreenPreviewDark() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.DARK) {
        FirstAidScreen(onCallEmergency112 = {}, onBack = {})
    }
}
