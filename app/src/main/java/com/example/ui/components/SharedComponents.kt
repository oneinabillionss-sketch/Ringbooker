package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.Disposition
import com.example.ui.theme.ArenaElevated
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FaceCyan
import com.example.ui.theme.FaceCyanContainer
import com.example.ui.theme.RingCrimson
import com.example.ui.theme.RingCrimsonContainer
import com.example.ui.theme.RingCrimsonLight
import com.example.ui.theme.RingEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import java.text.NumberFormat
import java.util.Locale

fun formatCurrency(amount: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }
    return formatter.format(amount)
}

fun ratingColor(score: Int): Color = when {
    score >= 85 -> RingEmerald
    score >= 70 -> ChampionshipGold
    score >= 55 -> WarningAmber
    else -> RingCrimsonLight
}

@Composable
fun DispositionBadge(disposition: Disposition) {
    val isFace = disposition == Disposition.FACE
    val bg = if (isFace) FaceCyanContainer else RingCrimsonContainer
    val fg = if (isFace) FaceCyan else RingCrimsonLight
    Surface(
        color = bg,
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier.border(1.dp, fg.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
    ) {
        Text(
            text = disposition.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun TagPill(
    text: String,
    containerColor: Color = ArenaElevated,
    contentColor: Color = TextSecondary
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun StatMeter(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
    barColor: Color = ratingColor(value)
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Text(text = "$value", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
        }
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            color = barColor,
            trackColor = ArenaElevated,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
fun ScoreBadge(score: Int, label: String = "%") {
    val color = ratingColor(score)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = "$score$label",
            style = MaterialTheme.typography.titleMedium,
            color = color
        )
    }
}
