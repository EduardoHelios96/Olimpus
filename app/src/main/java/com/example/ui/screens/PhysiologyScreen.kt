package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.PhysiologyData
import com.example.domain.PhysiologySection
import com.example.ui.components.MarbleCard
import com.example.ui.theme.AgedBronze
import com.example.ui.theme.DarkMarbleBorder
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.Ivory
import com.example.ui.theme.MarbleMuted
import com.example.ui.theme.Obsidian
import com.example.ui.theme.OlympicGold

/**
 * Renders the 5 evidence-based Human Physiology Atlas cards directly inside a parent LazyColumn
 * to keep memory overhead minimal and scrolling seamless.
 */
fun LazyListScope.physiologyAtlasItems(
    expandedIds: Set<String>,
    onToggleSection: (String) -> Unit
) {
    item(key = "phys_header") {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Obsidian,
            border = BorderStroke(1.dp, OlympicGold.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = stringResource(R.string.phys_atlas_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = OlympicGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.phys_atlas_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ivory.copy(alpha = 0.85f)
                )
            }
        }
    }

    items(PhysiologyData.sections, key = { "phys_${it.id}" }) { section ->
        PhysiologySectionCard(
            section = section,
            expanded = section.id in expandedIds,
            onToggle = { onToggleSection(section.id) }
        )
    }
}

@Composable
fun PhysiologySectionCard(
    section: PhysiologySection,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (expanded) OlympicGold.copy(alpha = 0.6f) else DarkMarbleBorder
    MarbleCard(
        borderColor = borderColor,
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(220))
            .testTag("phys_card_${section.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = OlympicGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, OlympicGold.copy(alpha = 0.45f)),
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = section.icon,
                        contentDescription = stringResource(section.titleRes),
                        tint = OlympicGold,
                        modifier = Modifier.padding(9.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(section.tagRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = AgedBronze
                    )
                    Text(
                        text = stringResource(section.titleRes),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Ivory
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = OlympicGold,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Always-visible core summary & metrics strip
        Text(
            text = stringResource(section.summaryRes),
            style = MaterialTheme.typography.bodyMedium,
            color = Ivory.copy(alpha = 0.9f)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Obsidian,
            border = BorderStroke(1.dp, OlympicGold.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                Text(
                    text = stringResource(R.string.phys_key_metrics),
                    style = MaterialTheme.typography.labelSmall,
                    color = OlympicGold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(section.metricsRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = Ivory
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
        ) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Text(
                    text = stringResource(section.detailRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MarbleMuted
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldVictory.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, EmeraldVictory.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = EmeraldVictory,
                            modifier = Modifier.size(16.dp).padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.phys_myth_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldVictory
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(section.evidenceNoteRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Ivory.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }
    }
}
