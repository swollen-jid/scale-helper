package com.jrozmus.scalehelper.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jrozmus.scalehelper.music.DegreeRole
import com.jrozmus.scalehelper.music.FretNote
import com.jrozmus.scalehelper.music.NoteName
import com.jrozmus.scalehelper.music.ScaleLibrary
import com.jrozmus.scalehelper.music.Tunings
import com.jrozmus.scalehelper.music.layOutScale
import com.jrozmus.scalehelper.ui.theme.BoardColors
import com.jrozmus.scalehelper.ui.theme.DarkBoardColors
import com.jrozmus.scalehelper.ui.theme.DegreeColors
import com.jrozmus.scalehelper.ui.theme.LightBoardColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScaleHelperScreen(settings: ScaleSettings) {
    val boardColors = if (isSystemInDarkTheme()) DarkBoardColors else LightBoardColors

    val notes = remember(settings.root, settings.scale, settings.tuning, settings.fretCount) {
        layOutScale(settings.root, settings.scale, settings.tuning, settings.fretCount)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${settings.root} ${settings.scale.name}",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        settings.scale.aka?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RootPicker(settings)
            ScalePicker(settings)
            FretboardCard(settings, notes, boardColors)
            ScaleSummary(settings)
            DisplayOptions(settings)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RootPicker(settings: ScaleSettings) {
    SectionCard(title = "Key") {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (candidate in NoteName.SELECTABLE_ROOTS) {
                FilterChip(
                    selected = candidate == settings.root,
                    onClick = { settings.root = candidate },
                    label = { Text(candidate.toString()) },
                )
            }
        }
    }
}

@Composable
private fun ScalePicker(settings: ScaleSettings) {
    var expanded by remember { mutableStateOf(false) }

    SectionCard(title = "Scale") {
        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = true },
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(settings.scale.name, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "${settings.scale.category.displayName} · ${settings.scale.formula}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 420.dp),
            ) {
                for ((category, scales) in ScaleLibrary.byCategory) {
                    CategoryHeader(category.displayName)
                    for (scale in scales) {
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(scale.name)
                                    Text(
                                        text = scale.formula,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            },
                            onClick = {
                                settings.scale = scale
                                expanded = false
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryHeader(text: String) {
    HorizontalDivider()
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Composable
private fun FretboardCard(
    settings: ScaleSettings,
    notes: List<FretNote>,
    boardColors: BoardColors,
) {
    Card(
        modifier = Modifier.padding(horizontal = 12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            FretboardView(
                notes = notes,
                tuning = settings.tuning,
                fretCount = settings.fretCount,
                labelMode = settings.labelMode,
                leftHanded = settings.leftHanded,
                boardColors = boardColors,
                modifier = Modifier.fillMaxWidth(),
            )
            Legend(modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp))
        }
    }
}

@Composable
private fun Legend(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val entries = listOf(
            DegreeRole.ROOT to "Root",
            DegreeRole.THIRD to "3rd",
            DegreeRole.FIFTH to "5th",
            DegreeRole.SEVENTH to "7th",
            DegreeRole.OTHER to "Other",
        )
        for ((role, label) in entries) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DegreeSwatch(DegreeColors.forRole(role))
                Text(label, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

/** The scale written out from the chosen root, degree by degree. */
@Composable
private fun ScaleSummary(settings: ScaleSettings) {
    SectionCard(title = "Notes in ${settings.root} ${settings.scale.name}") {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (degree in settings.scale.degrees) {
                val color = DegreeColors.forRole(degree.role)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .background(color, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = settings.root.spell(degree).toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DegreeColors.contentFor(color),
                    )
                    Text(
                        text = degree.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = DegreeColors.contentFor(color).copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DisplayOptions(settings: ScaleSettings) {
    var tuningExpanded by remember { mutableStateOf(false) }

    SectionCard(title = "Fretboard") {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Tuning
            Box {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { tuningExpanded = true },
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(settings.tuning.name, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = settings.tuning.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                DropdownMenu(
                    expanded = tuningExpanded,
                    onDismissRequest = { tuningExpanded = false },
                    modifier = Modifier.heightIn(max = 420.dp),
                ) {
                    for (tuning in Tunings.all) {
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(tuning.name)
                                    Text(
                                        text = tuning.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            },
                            onClick = {
                                settings.tuning = tuning
                                tuningExpanded = false
                            },
                        )
                    }
                }
            }

            // Marker labels
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                LabelMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = settings.labelMode == mode,
                        onClick = { settings.labelMode = mode },
                        shape = SegmentedButtonDefaults.itemShape(index, LabelMode.entries.size),
                    ) { Text(mode.displayName) }
                }
            }

            // Fret count
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Frets", style = MaterialTheme.typography.labelLarge)
                for (count in FRET_COUNT_OPTIONS) {
                    FilterChip(
                        selected = settings.fretCount == count,
                        onClick = { settings.fretCount = count },
                        label = { Text(count.toString()) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Left-handed", style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = settings.leftHanded,
                    onCheckedChange = { settings.leftHanded = it },
                )
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
        )
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(vertical = 12.dp)) { content() }
        }
    }
}
