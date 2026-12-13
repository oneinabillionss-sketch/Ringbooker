package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.PressConferenceUiState
import com.example.ui.components.TagPill
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaElevated
import com.example.ui.theme.ArenaObsidian
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FaceCyan
import com.example.ui.theme.RingCrimsonLight
import com.example.ui.theme.RingEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PressConferenceDialog(
    state: PressConferenceUiState,
    promotionShortName: String,
    onSubmitAnswer: (String) -> Unit,
    onNextQuestion: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    if (state is PressConferenceUiState.Idle) return

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaCard,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Mic, contentDescription = null, tint = ChampionshipGold)
                Column {
                    Text(
                        text = "$promotionShortName MEDIA SCRUM",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampionshipGold
                    )
                    Text(
                        text = "Live Press Conference",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (state) {
                    PressConferenceUiState.Idle -> Unit

                    PressConferenceUiState.GeneratingQuestions -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = ChampionshipGold)
                            Text(
                                text = "Press corps is taking their seats with tough questions...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    is PressConferenceUiState.Error -> {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = RingCrimsonLight
                        )
                    }

                    is PressConferenceUiState.InSession -> {
                        val q = state.questions.getOrNull(state.currentIndex)
                        var draftAnswer by remember(state.currentIndex) { mutableStateOf("") }

                        if (q != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TagPill(
                                    text = "QUESTION ${state.currentIndex + 1} OF ${state.questions.size}",
                                    containerColor = ArenaElevated,
                                    contentColor = ChampionshipGold
                                )
                                TagPill(
                                    text = q.tone,
                                    containerColor = ArenaElevated,
                                    contentColor = FaceCyan
                                )
                            }

                            Surface(
                                color = ArenaElevated,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, ArenaOutline, RoundedCornerShape(10.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${q.reporterName} • ${q.reporterOutlet}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = FaceCyan
                                    )
                                    Text(
                                        text = "\"${q.question}\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                }
                            }

                            val feedback = state.latestEvaluation
                            if (feedback == null) {
                                OutlinedTextField(
                                    value = draftAnswer,
                                    onValueChange = { if (it.length <= 1000) draftAnswer = it },
                                    label = { Text("Your Response (in your own words)") },
                                    placeholder = { Text("Address the media honestly, cut a promo, or hype the main event...") },
                                    minLines = 3,
                                    maxLines = 5,
                                    enabled = !state.isEvaluating,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("press_answer_input")
                                )
                                state.errorMessage?.let { err ->
                                    Text(text = err, style = MaterialTheme.typography.bodySmall, color = RingCrimsonLight)
                                }
                                Button(
                                    onClick = { onSubmitAnswer(draftAnswer) },
                                    enabled = !state.isEvaluating && draftAnswer.trim().isNotEmpty(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ChampionshipGold,
                                        contentColor = ArenaObsidian
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("submit_press_answer_button")
                                ) {
                                    if (state.isEvaluating) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = ArenaObsidian,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.size(8.dp))
                                        Text("Press Reacting...")
                                    } else {
                                        Text("Deliver Statement", fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else {
                                Surface(
                                    color = ArenaElevated,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, ChampionshipGold.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "HEADLINE: ${feedback.headline}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ChampionshipGold
                                        )
                                        Text(
                                            text = feedback.mediaReaction,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            DeltaPill("Prestige", feedback.prestigeDelta)
                                            DeltaPill("Morale", feedback.moraleDelta)
                                            DeltaPill("Ticket Buzz", feedback.ticketBuzzDelta)
                                            val tvSign = if (feedback.tvMomentumDelta >= 0) "+" else ""
                                            TagPill(
                                                text = "TV ${tvSign}${"%.2f".format(feedback.tvMomentumDelta)}",
                                                containerColor = ArenaCard,
                                                contentColor = if (feedback.tvMomentumDelta >= 0) RingEmerald else RingCrimsonLight
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = onNextQuestion,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = FaceCyan,
                                        contentColor = ArenaObsidian
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("next_press_question_button")
                                ) {
                                    Text(
                                        text = if (state.currentIndex == state.questions.lastIndex) {
                                            "Wrap Up Press Scrum"
                                        } else {
                                            "Next Question (${state.currentIndex + 2}/${state.questions.size})"
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    is PressConferenceUiState.Completed -> {
                        Text(
                            text = "Media Scrum Complete! Here are the headlines hitting wrestling news outlets:",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        HorizontalDivider(color = ArenaOutline)
                        state.records.forEach { rec ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ArenaElevated)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(rec.headline, style = MaterialTheme.typography.titleSmall, color = ChampionshipGold)
                                Text(rec.mediaReaction, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                Text(
                                    text = "Asked by ${rec.reporterOutlet}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            when (state) {
                is PressConferenceUiState.Error -> {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian)
                    ) {
                        Text("Retry")
                    }
                }
                is PressConferenceUiState.Completed -> {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ArenaObsidian),
                        modifier = Modifier.testTag("finish_press_dialog_button")
                    ) {
                        Text("Done")
                    }
                }
                else -> Unit
            }
        },
        dismissButton = {
            if (state !is PressConferenceUiState.Completed) {
                TextButton(onClick = onDismiss) {
                    Text(if (state is PressConferenceUiState.InSession) "End Early" else "Close")
                }
            }
        }
    )
}

@Composable
private fun DeltaPill(label: String, delta: Int) {
    val sign = if (delta >= 0) "+" else ""
    val color = when {
        delta > 0 -> RingEmerald
        delta < 0 -> RingCrimsonLight
        else -> TextMuted
    }
    TagPill("$label $sign$delta", ArenaCard, color)
}
