package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.Championship
import com.example.model.ContractType
import com.example.model.PromotionSave
import com.example.model.PromotionStyle
import com.example.model.Wrestler
import com.example.ui.components.TagPill
import com.example.ui.components.formatCurrency
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaElevated
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ArenaSlate
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FaceCyan
import com.example.ui.theme.RingEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

private enum class DatabaseSection(val label: String) {
    WRESTLERS("Wrestlers"),
    TITLES("Titles"),
    PROMOTION("Promotion")
}

private enum class WrestlerDbFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    FREE_AGENTS("Free Agents")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatabaseEditorScreen(
    save: PromotionSave,
    wrestlers: List<Wrestler>,
    titles: List<Championship>,
    isBusy: Boolean,
    initialWrestlerToEdit: Wrestler? = null,
    onSaveWrestler: (Wrestler, Boolean) -> Unit,
    onDeleteWrestler: (Wrestler) -> Unit,
    onSaveTitle: (Championship, Boolean) -> Unit,
    onDeleteTitle: (Championship) -> Unit,
    onUpdatePromotion: (PromotionSave) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    var selectedSection by remember { mutableStateOf(DatabaseSection.WRESTLERS) }
    var editingWrestler by remember(initialWrestlerToEdit?.id) { mutableStateOf(initialWrestlerToEdit) }
    var isCreatingWrestler by remember { mutableStateOf(false) }
    var editingTitle by remember { mutableStateOf<Championship?>(null) }
    var isCreatingTitle by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ArenaObsidian,
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("DATABASE EDITOR", style = MaterialTheme.typography.titleLarge, color = ChampionshipGold)
                        Text(
                            text = "${save.promotionName} • Live Career Database",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onClose, modifier = Modifier.testTag("db_editor_close_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close database editor", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ArenaSlate)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ArenaObsidian),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TabRow(
                selectedTabIndex = selectedSection.ordinal,
                containerColor = ArenaSlate,
                contentColor = ChampionshipGold
            ) {
                DatabaseSection.entries.forEach { section ->
                    Tab(
                        selected = selectedSection == section,
                        onClick = { selectedSection = section },
                        text = { Text(section.label) },
                        modifier = Modifier.testTag("db_tab_${section.name.lowercase()}")
                    )
                }
            }

            when (selectedSection) {
                DatabaseSection.WRESTLERS -> WrestlersDatabaseTab(
                    wrestlers = wrestlers,
                    supportsWrittenContracts = save.supportsWrittenContracts,
                    onEditWrestler = { w ->
                        isCreatingWrestler = false
                        editingWrestler = w
                    },
                    onAddWrestler = {
                        isCreatingWrestler = true
                        editingWrestler = Wrestler(
                            name = "",
                            promotionStatus = "ACTIVE",
                            contractType = if (save.supportsWrittenContracts) ContractType.WRITTEN.name else ContractType.VERBAL.name
                        )
                    }
                )

                DatabaseSection.TITLES -> TitlesDatabaseTab(
                    titles = titles,
                    onEditTitle = { t ->
                        isCreatingTitle = false
                        editingTitle = t
                    },
                    onAddTitle = {
                        isCreatingTitle = true
                        editingTitle = Championship(name = "", shortName = "", tier = "MIDCARD", prestige = 75L)
                    }
                )

                DatabaseSection.PROMOTION -> PromotionDatabaseTab(
                    save = save,
                    isBusy = isBusy,
                    onSavePromotion = onUpdatePromotion
                )
            }
        }
    }

    editingWrestler?.let { target ->
        WrestlerDatabaseEditorDialog(
            initial = target,
            isNew = isCreatingWrestler,
            allWrestlers = wrestlers,
            supportsWrittenContracts = save.supportsWrittenContracts,
            onDismiss = {
                editingWrestler = null
                isCreatingWrestler = false
            },
            onSave = { updated ->
                onSaveWrestler(updated, isCreatingWrestler)
                editingWrestler = null
                isCreatingWrestler = false
            },
            onDelete = if (isCreatingWrestler) null else {
                {
                    onDeleteWrestler(target)
                    editingWrestler = null
                }
            }
        )
    }

    editingTitle?.let { target ->
        TitleDatabaseEditorDialog(
            initial = target,
            isNew = isCreatingTitle,
            activeRoster = wrestlers.filter { it.isActiveRoster },
            onDismiss = {
                editingTitle = null
                isCreatingTitle = false
            },
            onSave = { updated ->
                onSaveTitle(updated, isCreatingTitle)
                editingTitle = null
                isCreatingTitle = false
            },
            onDelete = if (isCreatingTitle) null else {
                {
                    onDeleteTitle(target)
                    editingTitle = null
                }
            }
        )
    }
}

@Composable
private fun WrestlersDatabaseTab(
    wrestlers: List<Wrestler>,
    supportsWrittenContracts: Boolean,
    onEditWrestler: (Wrestler) -> Unit,
    onAddWrestler: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(WrestlerDbFilter.ALL) }

    val filtered = remember(wrestlers, search, filter) {
        val q = search.trim()
        wrestlers
            .filter {
                when (filter) {
                    WrestlerDbFilter.ALL -> true
                    WrestlerDbFilter.ACTIVE -> it.isActiveRoster
                    WrestlerDbFilter.FREE_AGENTS -> !it.isActiveRoster
                }
            }
            .filter { w ->
                q.isEmpty() || w.name.contains(q, ignoreCase = true) || w.gimmick.contains(q, ignoreCase = true)
            }
            .sortedWith(compareBy<Wrestler> { !it.isActiveRoster }.thenByDescending { it.overness })
    }

    Column(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${filtered.size} Wrestlers",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Button(
                onClick = onAddWrestler,
                colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                modifier = Modifier.height(48.dp).testTag("db_add_wrestler_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("Add Wrestler")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WrestlerDbFilter.entries.forEach { opt ->
                FilterChip(
                    selected = filter == opt,
                    onClick = { filter = opt },
                    label = { Text(opt.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChampionshipGold,
                        selectedLabelColor = ArenaObsidian
                    )
                )
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Filter database wrestlers...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextMuted) },
            trailingIcon = {
                if (search.isNotEmpty()) {
                    IconButton(onClick = { search = "" }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Clear search", tint = TextMuted)
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("db_wrestler_search")
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.id }) { w ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ArenaOutline, MaterialTheme.shapes.medium)
                        .clickable { onEditWrestler(w) }
                        .testTag("db_wrestler_row_${w.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(w.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                text = "${if (w.isActiveRoster) "Active" else "Free Agent"} • ${w.pushEnum.label} • ${w.divisionEnum.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TagPill("OVR ${w.overness}", ArenaElevated, ChampionshipGold)
                                TagPill(w.attitudeEnum.label, ArenaElevated, FaceCyan)
                                TagPill(w.contractTypeEnum.label.uppercase(), ArenaElevated, if (w.isWrittenContract && supportsWrittenContracts) RingEmerald else FaceCyan)
                                TagPill(formatCurrency(w.salary), ArenaElevated, TextMuted)
                            }
                        }
                        Icon(Icons.Filled.Edit, contentDescription = "Edit ${w.name}", tint = ChampionshipGold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TitlesDatabaseTab(
    titles: List<Championship>,
    onEditTitle: (Championship) -> Unit,
    onAddTitle: () -> Unit
) {
    Column(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${titles.size} Championships", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Button(
                onClick = onAddTitle,
                colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                modifier = Modifier.height(48.dp).testTag("db_add_title_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("Add Title")
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(titles, key = { it.id }) { belt ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ArenaOutline, MaterialTheme.shapes.medium)
                        .clickable { onEditTitle(belt) }
                        .testTag("db_title_row_${belt.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(belt.name, style = MaterialTheme.typography.titleSmall, color = ChampionshipGold)
                            Text(
                                text = "Holder: ${belt.holderName} • Tier: ${belt.tier} • ${belt.defenses} defenses",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TagPill("PRESTIGE ${belt.prestige}", ArenaElevated, FaceCyan)
                            Icon(Icons.Filled.Edit, contentDescription = "Edit ${belt.name}", tint = ChampionshipGold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PromotionDatabaseTab(
    save: PromotionSave,
    isBusy: Boolean,
    onSavePromotion: (PromotionSave) -> Unit
) {
    var promotionName by remember(save.id) { mutableStateOf(save.promotionName) }
    var shortName by remember(save.id) { mutableStateOf(save.shortName) }
    var style by remember(save.id) { mutableStateOf(save.styleEnum) }
    var tagline by remember(save.id) { mutableStateOf(save.tagline) }
    var tvNetwork by remember(save.id) { mutableStateOf(save.tvNetwork) }
    var nextShowName by remember(save.id) { mutableStateOf(save.nextShowName) }
    var cashText by remember(save.id) { mutableStateOf(save.cash.toString()) }
    var tvRatingText by remember(save.id) { mutableStateOf(save.tvRating.toString()) }
    var prestige by remember(save.id) { mutableFloatStateOf(save.prestige.toFloat()) }
    var pleWeek by remember(save.id) { mutableStateOf(save.pleWeek) }

    Column(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = promotionName,
            onValueChange = { if (it.length <= 60) promotionName = it },
            label = { Text("Promotion Name *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("db_promotion_name")
        )
        OutlinedTextField(
            value = shortName,
            onValueChange = { if (it.length <= 12) shortName = it },
            label = { Text("Short Name (WWE / AEW enable Written contracts)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text("Promotion Style", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PromotionStyle.entries.forEach { option ->
                FilterChip(
                    selected = style == option,
                    onClick = { style = option },
                    label = { Text(option.label) }
                )
            }
        }
        OutlinedTextField(
            value = tagline,
            onValueChange = { if (it.length <= 160) tagline = it },
            label = { Text("Promotion Tagline") },
            maxLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = tvNetwork,
            onValueChange = { if (it.length <= 60) tvNetwork = it },
            label = { Text("TV / Streaming Network *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = nextShowName,
            onValueChange = { if (it.length <= 80) nextShowName = it },
            label = { Text("Next Scheduled Show *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = cashText,
                onValueChange = { if (it.all { c -> c.isDigit() || c == '-' } && it.length <= 12) cashText = it },
                label = { Text("Cash Balance ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1.4f)
            )
            OutlinedTextField(
                value = tvRatingText,
                onValueChange = { if (it.length <= 5) tvRatingText = it },
                label = { Text("TV Rating (0-20)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        DbStatSlider("Promotion Prestige", prestige, ChampionshipGold) { prestige = it }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Next Event is a Major ${save.majorEventShortLabel}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Switch(checked = pleWeek, onCheckedChange = { pleWeek = it })
        }
        Button(
            onClick = {
                onSavePromotion(
                    save.copy(
                        promotionName = promotionName,
                        shortName = shortName,
                        style = style.name,
                        tagline = tagline,
                        tvNetwork = tvNetwork,
                        nextShowName = nextShowName,
                        cash = cashText.toLongOrNull() ?: save.cash,
                        tvRating = (tvRatingText.toDoubleOrNull() ?: save.tvRating).coerceIn(0.0, 20.0),
                        prestige = prestige.roundToInt().toLong(),
                        pleWeek = pleWeek
                    )
                )
            },
            enabled = !isBusy && promotionName.trim().isNotEmpty() && shortName.trim().isNotEmpty(),
            colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("db_save_promotion_button")
        ) {
            Text("Save Promotion Changes")
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
