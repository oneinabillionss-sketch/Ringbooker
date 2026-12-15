package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.BookingAssistantRepository
import com.example.data.RingBookerRepository
import com.example.firebase.configureAppCheck
import com.example.model.CalendarUtils
import com.example.ui.AiProposalUiState
import com.example.ui.AuthScreen
import com.example.ui.RingBookerViewModel
import com.example.ui.SavesUiState
import com.example.ui.signOut
import com.example.ui.screens.AiBookerScreen
import com.example.ui.screens.ContinentalClassicDialog
import com.example.ui.screens.CreativeDeskScreen
import com.example.ui.screens.DatabaseEditorScreen
import com.example.ui.screens.OfficeScreen
import com.example.ui.screens.OfficeSection
import com.example.ui.screens.PressConferenceDialog
import com.example.ui.screens.PromotionPickerScreen
import com.example.ui.screens.RosterScreen
import com.example.ui.screens.ShowCardScreen
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaSlate
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FaceCyan
import com.example.ui.theme.RingBookerTheme
import com.example.ui.theme.RingCrimsonLight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

enum class BookerTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    CARD("Card", Icons.AutoMirrored.Filled.EventNote, Icons.AutoMirrored.Outlined.EventNote, "nav_card"),
    ROSTER("Roster", Icons.Filled.Groups, Icons.Outlined.Groups, "nav_roster"),
    CREATIVE("Feuds", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_creative"),
    OFFICE("Office", Icons.Filled.BusinessCenter, Icons.Outlined.BusinessCenter, "nav_office"),
    AI_BOOKER("AI Booker", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai_booker")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // STEP 1: Configure App Check with launch intent before UI or ViewModels
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            RingBookerTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            RingBookerAuthenticatedShell(currentUserId = user.uid)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RingBookerAuthenticatedShell(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: RingBookerViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                RingBookerViewModel(
                    repository = RingBookerRepository(db),
                    aiRepository = BookingAssistantRepository(),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val savesState by viewModel.savesState.collectAsStateWithLifecycle()
    val careerData by viewModel.careerData.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val latestReport by viewModel.latestShowReport.collectAsStateWithLifecycle()
    val aiProposalState by viewModel.aiProposalState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatStreaming by viewModel.isChatStreaming.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val pressState by viewModel.pressState.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(BookerTab.CARD) }
    var officeSection by remember { mutableStateOf(OfficeSection.VENUES_TICKETS) }
    var showPromotionPicker by remember { mutableStateOf(false) }
    var showDatabaseEditor by remember { mutableStateOf(false) }
    var dbEditorInitialWrestlerId by remember { mutableStateOf<String?>(null) }
    var showContinentalClassicDialog by remember { mutableStateOf(false) }

    if (showPromotionPicker && careerData.save != null) {
        BackHandler { showPromotionPicker = false }
    }

    when (val state = savesState) {
        is SavesUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize().background(ArenaObsidian),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(color = ChampionshipGold)
                    Text("Loading promotion headquarters...", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        }

        is SavesUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize().background(ArenaObsidian).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Cloud Sync Error", style = MaterialTheme.typography.headlineMedium, color = RingCrimsonLight)
                    Text(state.message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Button(onClick = { signOut(credentialManager, scope) }) {
                        Text("Sign Out")
                    }
                }
            }
        }

        is SavesUiState.Success -> {
            val activeSave = careerData.save
            if (activeSave == null || showPromotionPicker) {
                Scaffold(
                    containerColor = ArenaObsidian,
                    topBar = {
                        TopAppBar(
                            title = { Text("RINGBOOKER", style = MaterialTheme.typography.headlineMedium, color = ChampionshipGold) },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = ArenaSlate),
                            actions = {
                                if (activeSave != null) {
                                    IconButton(onClick = { showPromotionPicker = false }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Back to active promotion", tint = TextPrimary)
                                    }
                                }
                                IconButton(onClick = { signOut(credentialManager, scope) }) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = TextSecondary)
                                }
                            }
                        )
                    }
                ) { padding ->
                    PromotionPickerScreen(
                        existingSaves = state.saves,
                        isBusy = isBusy,
                        onSelectSave = { saveId ->
                            viewModel.selectCareer(saveId)
                            showPromotionPicker = false
                            showDatabaseEditor = false
                            dbEditorInitialWrestlerId = null
                        },
                        onDeleteSave = viewModel::deleteCareer,
                        onStartPreset = { presetId, aggressiveness, difficulty ->
                            viewModel.startNewCareer(presetId, aggressiveness, difficulty)
                            showPromotionPicker = false
                            showDatabaseEditor = false
                            dbEditorInitialWrestlerId = null
                        },
                        modifier = Modifier.padding(padding)
                    )
                }
            } else if (showDatabaseEditor) {
                val initialWrestler = remember(dbEditorInitialWrestlerId, careerData.wrestlers) {
                    dbEditorInitialWrestlerId?.let { id -> careerData.wrestlers.firstOrNull { it.id == id } }
                }
                DatabaseEditorScreen(
                    save = activeSave,
                    wrestlers = careerData.wrestlers,
                    titles = careerData.titles,
                    isBusy = isBusy,
                    initialWrestlerToEdit = initialWrestler,
                    onSaveWrestler = viewModel::saveWrestlerToDatabase,
                    onDeleteWrestler = viewModel::deleteWrestlerFromDatabase,
                    onSaveTitle = viewModel::saveTitleToDatabase,
                    onDeleteTitle = viewModel::deleteTitleFromDatabase,
                    onUpdatePromotion = viewModel::updatePromotionDatabase,
                    onClose = {
                        showDatabaseEditor = false
                        dbEditorInitialWrestlerId = null
                    }
                )
            } else {
                val bookableRoster = remember(careerData.wrestlers) {
                    careerData.wrestlers.filter { it.canCompeteOnShow }
                }
                BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ArenaObsidian)) {
                    val useRail = maxWidth >= 700.dp

                    Scaffold(
                        containerColor = ArenaObsidian,
                        contentWindowInsets = WindowInsets.navigationBars,
                        topBar = {
                            TopAppBar(
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = activeSave.shortName,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = ChampionshipGold
                                        )
                                        Text(
                                            text = "${CalendarUtils.formattedDate(activeSave.week)} (WK ${activeSave.week})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = FaceCyan
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(containerColor = ArenaSlate),
                                actions = {
                                    IconButton(
                                        onClick = {
                                            dbEditorInitialWrestlerId = null
                                            showDatabaseEditor = true
                                        },
                                        modifier = Modifier.testTag("open_database_editor_button")
                                    ) {
                                        Icon(Icons.Filled.Storage, contentDescription = "Database Editor", tint = ChampionshipGold)
                                    }
                                    IconButton(
                                        onClick = { showPromotionPicker = true },
                                        modifier = Modifier.testTag("switch_promotion_button")
                                    ) {
                                        Icon(Icons.Filled.SwapHoriz, contentDescription = "Switch promotion", tint = TextPrimary)
                                    }
                                    IconButton(
                                        onClick = { signOut(credentialManager, scope) },
                                        modifier = Modifier.testTag("sign_out_button")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = TextSecondary)
                                    }
                                }
                            )
                        },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = ArenaSlate,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    BookerTab.entries.forEach { tab ->
                                        val selected = currentTab == tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = ArenaObsidian,
                                                selectedTextColor = ChampionshipGold,
                                                indicatorColor = ChampionshipGold,
                                                unselectedIconColor = TextMuted,
                                                unselectedTextColor = TextMuted
                                            ),
                                            modifier = Modifier.testTag(tab.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = ArenaSlate,
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    Spacer(modifier = Modifier.size(12.dp))
                                    BookerTab.entries.forEach { tab ->
                                        val selected = currentTab == tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label) },
                                            modifier = Modifier.testTag(tab.testTag)
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                if (statusBanner != null) {
                                    Surface(
                                        color = ArenaCard,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = statusBanner.orEmpty(),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ChampionshipGold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            IconButton(
                                                onClick = { viewModel.dismissBanner() },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = TextMuted, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }

                                when (currentTab) {
                                    BookerTab.CARD -> ShowCardScreen(
                                        save = activeSave,
                                        segments = careerData.cardSegments,
                                        activeRoster = bookableRoster,
                                        titles = careerData.titles,
                                        isBusy = isBusy,
                                        latestReport = latestReport,
                                        tournaments = careerData.tournaments,
                                        tournamentMatches = careerData.tournamentMatches,
                                        onAddSegment = viewModel::addCardSegment,
                                        onRemoveSegment = viewModel::removeCardSegment,
                                        onRunShow = viewModel::runShow,
                                        onOpenAiBooker = { currentTab = BookerTab.AI_BOOKER },
                                        onOpenContinentalClassic = { showContinentalClassicDialog = true },
                                        onQueueC2Week = { viewModel.queueC2MatchesForWeek(null) },
                                        onOpenOfficeVenues = {
                                            officeSection = OfficeSection.VENUES_TICKETS
                                            currentTab = BookerTab.OFFICE
                                        },
                                        onStartPressConference = viewModel::startPressConference,
                                        onDismissReport = viewModel::dismissShowReport
                                    )

                                    BookerTab.ROSTER -> RosterScreen(
                                        wrestlers = careerData.wrestlers,
                                        promotionSave = activeSave,
                                        promotionShortName = activeSave.shortName,
                                        promotionCash = activeSave.cash,
                                        supportsWrittenContracts = activeSave.supportsWrittenContracts,
                                        currentWeek = activeSave.week,
                                        rivals = careerData.rivals,
                                        isBusy = isBusy,
                                        contractTargets = careerData.contractTargets,
                                        onUpdateBooking = viewModel::updateWrestlerBooking,
                                        onSignFreeAgent = viewModel::signFreeAgent,
                                        onConvertContract = viewModel::convertWrestlerContract,
                                        onReleaseWrestler = viewModel::releaseWrestler,
                                        onDenyReleaseRequest = viewModel::denyReleaseRequest,
                                        onGrantRest = viewModel::grantRestWeek,
                                        onGiveBonus = viewModel::giveMoraleBonus,
                                        onCallUpNxt = viewModel::callUpFromNxt,
                                        onAssignToNxt = viewModel::assignToNxt,
                                        onExtendWrittenContract = viewModel::extendWrittenContract,
                                        onPreSignTarget = viewModel::preSignExpiringTarget,
                                        onOpenDatabaseEditor = {
                                            dbEditorInitialWrestlerId = null
                                            showDatabaseEditor = true
                                        },
                                        onEditWrestlerInDatabase = { wrestler ->
                                            dbEditorInitialWrestlerId = wrestler.id
                                            showDatabaseEditor = true
                                        }
                                    )

                                    BookerTab.CREATIVE -> CreativeDeskScreen(
                                        titles = careerData.titles,
                                        feuds = careerData.feuds,
                                        shows = careerData.showHistory,
                                        activeRoster = bookableRoster,
                                        currentWeek = activeSave.week,
                                        tournaments = careerData.tournaments,
                                        tournamentMatches = careerData.tournamentMatches,
                                        onOpenContinentalClassic = { showContinentalClassicDialog = true },
                                        onCreateFeud = viewModel::createFeud,
                                        onToggleFeud = viewModel::toggleFeudActive
                                    )

                                    BookerTab.OFFICE -> OfficeScreen(
                                        save = activeSave,
                                        wrestlers = careerData.wrestlers,
                                        rivals = careerData.rivals,
                                        sponsors = careerData.sponsors,
                                        arenaBookings = careerData.arenaBookings,
                                        pressConferences = careerData.pressConferences,
                                        isBusy = isBusy,
                                        initialSection = officeSection,
                                        onUpdateTicketPricing = viewModel::updateTicketPricing,
                                        onSetDefaultVenueTier = viewModel::setDefaultVenueTier,
                                        onReserveArena = viewModel::reserveArenaForWeek,
                                        onSignSponsor = viewModel::signSponsorDeal,
                                        onRenewSponsor = viewModel::renewSponsorDeal,
                                        onSwitchSponsorEarly = viewModel::switchSponsorEarly,
                                        onDropSponsor = viewModel::dropSponsorDeal,
                                        onScoutSponsors = viewModel::scoutSponsorDeals,
                                        onUpdateRivalAggressiveness = viewModel::updateRivalAggressiveness,
                                        onSetAllRivalsAggressiveness = viewModel::setAllRivalsAggressiveness,
                                        onUpdateDifficulty = { difficulty -> viewModel.updateCareerDifficulty(difficulty) },
                                        onAcceptBuyout = viewModel::acceptRivalBuyout,
                                        onDeclineBuyout = viewModel::declineRivalBuyout,
                                        onTogglePartnership = viewModel::toggleAewPartnership,
                                        onSignPartnerTalent = viewModel::signPartnerTalent,
                                        onSendAewTalent = viewModel::sendAewTalentToPartner,
                                        onStartPressConference = viewModel::startPressConference
                                    )

                                    BookerTab.AI_BOOKER -> AiBookerScreen(
                                        save = activeSave,
                                        wrestlers = careerData.wrestlers,
                                        titles = careerData.titles,
                                        proposalState = aiProposalState,
                                        chatMessages = chatMessages,
                                        isChatStreaming = isChatStreaming,
                                        chatError = chatError,
                                        isBusy = isBusy,
                                        onSaveVision = viewModel::updateBookingVision,
                                        onGenerateCard = viewModel::generateAiCard,
                                        onReviseProposal = viewModel::reviseAiProposal,
                                        onUpdateProposalMetadata = viewModel::updateAiProposalMetadata,
                                        onUpdateProposalSegment = viewModel::updateAiProposalSegment,
                                        onRemoveProposalSegment = viewModel::removeAiProposalSegment,
                                        onAddProposalSegment = viewModel::addAiProposalSegment,
                                        onMoveProposalSegment = viewModel::moveAiProposalSegment,
                                        onApplyProposal = { proposal ->
                                            viewModel.applyAiProposalToCard(proposal)
                                            currentTab = BookerTab.CARD
                                        },
                                        onSendChat = viewModel::sendCreativeChat,
                                        onClearChat = viewModel::clearChat,
                                        onApplyChatToVision = viewModel::applyChatTextToVision
                                    )
                                }
                            }
                        }
                    }

                    PressConferenceDialog(
                        state = pressState,
                        promotionShortName = activeSave.shortName,
                        onSubmitAnswer = viewModel::submitPressAnswer,
                        onNextQuestion = viewModel::advancePressQuestion,
                        onRetry = viewModel::startPressConference,
                        onDismiss = viewModel::dismissPressConference
                    )

                    if (showContinentalClassicDialog) {
                        ContinentalClassicDialog(
                            currentWeek = activeSave.week,
                            activeRoster = bookableRoster,
                            tournaments = careerData.tournaments,
                            tournamentMatches = careerData.tournamentMatches,
                            isBusy = isBusy,
                            onLaunchTournament = viewModel::launchContinentalClassic,
                            onUpdateMatchPlan = viewModel::updateC2MatchPlan,
                            onQueueWeekToCard = viewModel::queueC2MatchesForWeek,
                            onGenerateNextKnockoutRound = viewModel::generateNextC2KnockoutRound,
                            onDismiss = { showContinentalClassicDialog = false }
                        )
                    }
                }
            }
        }
    }
}
