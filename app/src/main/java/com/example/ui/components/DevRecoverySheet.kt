package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.swarm.InterfaceRecipeId
import com.example.core.swarm.MorphPageState
import com.example.ui.OrganismUiState
import com.example.ui.RecipeVaultState
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.MintAccent
import com.example.ui.theme.VioletAccent

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DevRecoverySheet(
    organismState: OrganismUiState,
    vaultState: RecipeVaultState,
    morphPageState: MorphPageState,
    onDismissRequest: () -> Unit,
    onToggleRunning: () -> Unit,
    onStep: () -> Unit,
    onUndo: () -> Unit,
    onPurgeAllToLowSpace: () -> Unit,
    onReset: () -> Unit,
    onExportJournal: () -> Unit,
    onToggleAutoMorph: (Boolean) -> Unit,
    onTriggerSwarmReorganize: () -> Unit,
    onIngestFileClick: () -> Unit,
    onIngestTextArtifact: (String, String) -> Unit,
    onMaterializeRecipe: (String) -> Unit,
    onPurgeRecipePayload: (String) -> Unit,
    onDeleteRecipe: (String) -> Unit,
    onToggleDevPin: (InterfaceRecipeId) -> Unit,
    onToggleAccel: () -> Unit,
    onToggleLight: () -> Unit,
    onToggleHum: () -> Unit,
    onToggleSpeech: () -> Unit,
    onCyclePalette: () -> Unit,
    onTeachButtons: () -> Unit,
    onMorphIntoTarget: (InterfaceRecipeId) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var specTitle by rememberSaveable { mutableStateOf("") }
    var specBody by rememberSaveable { mutableStateOf("") }

    val activeNodeByRecipe = morphPageState.nodes
        .filter { it.recipeId != null }
        .associateBy { it.recipeId!! }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Recovery & Developer Controls",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "Separate control plane · ${organismState.storageStatus}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent,
                    )
                }
                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.testTag("close_dev_recovery_sheet"),
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close Recovery and Developer drawer")
                }
            }

            // Section 1: Recovery & Fail-Safe Controls
            Surface(
                color = Color(0xFF0C1523),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "RECOVERY & LIFECYCLE",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberAccent,
                    )
                    Text(
                        text = "Footprint: ${morphPageState.activeMemoryEstimateBytes}B active / ${morphPageState.totalCatalogBytes}B catalog · ${vaultState.reclaimedBytes}B payload reclaimed",
                        style = MaterialTheme.typography.labelSmall,
                        color = MintAccent,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onToggleRunning,
                            modifier = Modifier.testTag("dev_toggle_running"),
                        ) {
                            Icon(
                                imageVector = if (organismState.running) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (organismState.running) "Pause Loop" else "Resume Loop")
                        }
                        OutlinedButton(
                            onClick = onStep,
                            modifier = Modifier.testTag("dev_step_tick"),
                        ) {
                            Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Step +1")
                        }
                        OutlinedButton(
                            onClick = onUndo,
                            modifier = Modifier.testTag("dev_undo_action"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Undo")
                        }
                        OutlinedButton(
                            onClick = onPurgeAllToLowSpace,
                            modifier = Modifier.testTag("dev_purge_low_space"),
                        ) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Purge to Seed")
                        }
                        OutlinedButton(
                            onClick = onExportJournal,
                            modifier = Modifier.testTag("dev_export_journal"),
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Export JSON")
                        }
                        OutlinedButton(
                            onClick = onReset,
                            modifier = Modifier.testTag("dev_reset_organism"),
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = ErrorCoral, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Hard Reset", color = ErrorCoral)
                        }
                    }
                }
            }

            // Section 2: Whole-Page Swarm Autonomy
            Surface(
                color = Color(0xFF0C1523),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SWARM AUTO-MORPHOLOGY",
                                style = MaterialTheme.typography.labelLarge,
                                color = CyanAccent,
                            )
                            Text(
                                text = "${morphPageState.topology.label} · ${morphPageState.topology.description}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = morphPageState.autoMorphEnabled,
                            onCheckedChange = onToggleAutoMorph,
                            modifier = Modifier.testTag("dev_auto_morph_switch"),
                        )
                    }
                    Button(
                        onClick = onTriggerSwarmReorganize,
                        modifier = Modifier.fillMaxWidth().testTag("dev_reorganize_swarm"),
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Wake & Reorganize Whole Page")
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onTeachButtons,
                            modifier = Modifier.testTag("dev_teach_buttons"),
                        ) {
                            Text("Teach Button Links")
                        }
                        OutlinedButton(
                            onClick = {
                                onMorphIntoTarget(InterfaceRecipeId.WORLD_AUTONOVEL_MAP)
                                onDismissRequest()
                            },
                            modifier = Modifier.testTag("dev_become_3d_world"),
                        ) {
                            Text("Become 3D World")
                        }
                        OutlinedButton(
                            onClick = {
                                onMorphIntoTarget(InterfaceRecipeId.PRESENTATION_DECK)
                                onDismissRequest()
                            },
                            modifier = Modifier.testTag("dev_become_slide_deck"),
                        ) {
                            Text("Become Slide Deck")
                        }
                    }
                }
            }

            // Section 3: File Ingestion & Recipe Vault (Always reachable even in Minimal Seed)
            Surface(
                color = Color(0xFF0C1523),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "INGESTION & ADDRESS RECIPE VAULT",
                        style = MaterialTheme.typography.labelLarge,
                        color = MintAccent,
                    )
                    Text(
                        text = vaultState.vaultStatus,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = onIngestFileClick,
                        modifier = Modifier.fillMaxWidth().testTag("dev_ingest_file_button"),
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ingest Local File (Offline Ontological Address)")
                    }
                    OutlinedTextField(
                        value = specTitle,
                        onValueChange = { specTitle = it },
                        label = { Text("Artifact Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("dev_spec_title"),
                    )
                    OutlinedTextField(
                        value = specBody,
                        onValueChange = { specBody = it },
                        label = { Text("Paste source / spec to address & pack") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("dev_spec_body"),
                    )
                    OutlinedButton(
                        onClick = {
                            if (specBody.isNotBlank()) {
                                onIngestTextArtifact(specTitle, specBody)
                                specTitle = ""
                                specBody = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("dev_ingest_spec_submit"),
                    ) {
                        Text("Assign Address Recipe & Materialize")
                    }
                    vaultState.entries.forEach { entry ->
                        AddressRecipeCardItem(
                            entry = entry,
                            isActiveBuild = vaultState.activeBuild?.recipe?.id == entry.recipe.id,
                            onMaterialize = {
                                onMaterializeRecipe(entry.recipe.id)
                                onDismissRequest()
                            },
                            onPurgePayload = { onPurgeRecipePayload(entry.recipe.id) },
                            onDelete = { onDeleteRecipe(entry.recipe.id) },
                        )
                    }
                }
            }

            // Section 4: Interface Recipe Registry & Developer Pin Overrides
            Surface(
                color = Color(0xFF0C1523),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "SWAPPABLE INTERFACE RECIPES (${InterfaceRecipeId.entries.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = VioletAccent,
                    )
                    Text(
                        text = "Fixed screens are decomposed into recipes. Pin to override Swarm placement during debugging.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    InterfaceRecipeId.entries.forEach { recipe ->
                        val activeNode = activeNodeByRecipe[recipe]
                        val pinned = activeNode?.pinnedByDev == true
                        val statusLabel = when {
                            pinned -> "PINNED"
                            activeNode != null -> "SWARM ${activeNode.form.label.uppercase()}"
                            else -> "DORMANT"
                        }
                        val statusColor = when {
                            pinned -> AmberAccent
                            activeNode != null -> CyanAccent
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Surface(
                            color = Color(0xFF090E1A),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = recipe.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${recipe.pillar.label} · G${recipe.preferredGate} · ${recipe.compactBytes}B · $statusLabel",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusColor,
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleDevPin(recipe) },
                                    modifier = Modifier.testTag("dev_pin_${recipe.name}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PushPin,
                                        contentDescription = if (pinned) "Unpin ${recipe.title}" else "Pin ${recipe.title}",
                                        tint = if (pinned) AmberAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 5: Hardware Sensors & Audio Bridges
            Surface(
                color = Color(0xFF0C1523),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "HARDWARE BRIDGES",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyanAccent,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = organismState.accelOn,
                            onClick = onToggleAccel,
                            label = { Text("Accelerometer") },
                            modifier = Modifier.testTag("dev_accel_chip"),
                        )
                        FilterChip(
                            selected = organismState.lightOn,
                            onClick = onToggleLight,
                            label = { Text("Ambient Light") },
                            modifier = Modifier.testTag("dev_light_chip"),
                        )
                        FilterChip(
                            selected = organismState.humOn,
                            onClick = onToggleHum,
                            label = { Text("Harmonic Hum") },
                            modifier = Modifier.testTag("dev_hum_chip"),
                        )
                        FilterChip(
                            selected = organismState.speechOn,
                            onClick = onToggleSpeech,
                            label = { Text("Device TTS") },
                            modifier = Modifier.testTag("dev_tts_chip"),
                        )
                        OutlinedButton(
                            onClick = onCyclePalette,
                            modifier = Modifier.testTag("dev_palette_button"),
                        ) {
                            Text("Palette: ${organismState.palette.label}")
                        }
                    }
                }
            }

            // Section 6: Decision Log (When / Where / Why)
            Surface(
                color = Color(0xFF0C1523),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "MORPHOLOGY DECISION LOG (WHEN · WHERE · WHY)",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberAccent,
                    )
                    if (morphPageState.decisionLog.isEmpty()) {
                        Text(
                            text = "No morphology transitions recorded yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        morphPageState.decisionLog.take(12).forEach { entry ->
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = "T${entry.tick} · ${entry.verb} · ${entry.targetTitle}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (entry.verb == "MATERIALIZED") MintAccent else AmberAccent,
                            )
                            Text(
                                text = entry.detail,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.size(16.dp))
        }
    }
}
