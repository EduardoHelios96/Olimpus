package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.LanguageToggleRow
import com.example.ui.components.MarbleCard
import com.example.ui.components.MeanderDivider
import com.example.ui.theme.DarkMarbleBorder
import com.example.ui.theme.Ivory
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MarbleMuted
import com.example.ui.theme.Obsidian
import com.example.ui.theme.OlympicGold

@Composable
fun OnboardingScreen(
    selectedLanguage: String,
    onLanguageChange: (String) -> Unit,
    onComplete: (name: String, baselineReps: Int) -> Unit
) {
    var warriorName by remember { mutableStateOf("") }
    var baselineReps by remember { mutableIntStateOf(12) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
    ) {
        // Subtle background artwork
        Image(
            painter = painterResource(id = R.drawable.img_temple_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.28f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Obsidian.copy(alpha = 0.65f),
                            Obsidian.copy(alpha = 0.94f),
                            Obsidian
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Instant language selector right at the top
            LanguageToggleRow(
                selectedCode = selectedLanguage,
                onSelect = onLanguageChange,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // App emblem
            Image(
                painter = painterResource(id = R.drawable.ic_olympos_icon),
                contentDescription = stringResource(R.string.app_full_title),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .border(2.dp, OlympicGold, CircleShape)
            )

            Text(
                text = stringResource(R.string.onboarding_system_tag),
                style = MaterialTheme.typography.titleSmall,
                color = OlympicGold
            )

            Text(
                text = stringResource(R.string.onboarding_headline),
                style = MaterialTheme.typography.displayMedium,
                textAlign = TextAlign.Center,
                color = Ivory
            )

            Text(
                text = stringResource(R.string.onboarding_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MarbleMuted
            )

            MeanderDivider()

            MarbleCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.onboarding_name_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = OlympicGold
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = warriorName,
                    onValueChange = { warriorName = it.take(28) },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.onboarding_name_placeholder),
                            color = MarbleMuted.copy(alpha = 0.6f)
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OlympicGold,
                        unfocusedBorderColor = DarkMarbleBorder,
                        focusedTextColor = Ivory,
                        unfocusedTextColor = Ivory,
                        cursorColor = OlympicGold
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_name_input")
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = stringResource(R.string.onboarding_baseline_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = OlympicGold
                )
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Obsidian,
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkMarbleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (baselineReps > 5) baselineReps-- },
                            modifier = Modifier.testTag("baseline_dec_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = stringResource(R.string.arena_decrease_rep),
                                tint = OlympicGold
                            )
                        }
                        Text(
                            text = baselineReps.toString(),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = Ivory
                        )
                        IconButton(
                            onClick = { if (baselineReps < 120) baselineReps++ },
                            modifier = Modifier.testTag("baseline_inc_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = stringResource(R.string.arena_increase_rep),
                                tint = OlympicGold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = { onComplete(warriorName, baselineReps) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = OlympicGold,
                    contentColor = Obsidian
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_begin_btn")
            ) {
                Text(
                    text = stringResource(R.string.onboarding_begin_btn),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                    color = Obsidian
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
