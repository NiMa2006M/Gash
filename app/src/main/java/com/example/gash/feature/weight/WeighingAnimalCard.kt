package com.example.gash.feature.weight

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.weighing.WeighingEngine
import com.example.gash.domain.model.HerdMatch
import com.example.gash.ui.theme.GashBackground_WHITE
import com.example.gash.ui.theme.GashDanger_RED
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary
import kotlin.math.abs

@Composable
fun WeighingAnimalCard(state: WeighingUiState, modifier: Modifier = Modifier) {
    val locale = rememberWeighingLocale()
    val shape = RoundedCornerShape(22.dp)
    val animal = state.animal

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 82.dp)
            .shadow(3.dp, shape)
            .clip(shape)
            .background(GashBackground_WHITE)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (animal == null) {
            val waitingText = when {
                state.stage == WeighingEngine.Stage.WAITING_ID -> R.string.weighing_animal_waiting
                else -> R.string.weighing_animal_empty
            }
            Text(
                text = stringResource(waitingText),
                color = GashTextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            return@Row
        }

        val label = animalLabel(animal.tags, animal.rfidCode)
        val accent = when {
            animal.isUnknown || animal.isExpired -> GashDanger_RED
            animal.herdMatch == HerdMatch.IN_HERD -> GashGreen
            else -> GashOrange
        }

        Box(
            modifier = Modifier.size(46.dp).background(accent.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label.firstOrNull()?.toString().orEmpty(),
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(text = label, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = GashTextPrimary)
            if (!animal.rfidCode.isNullOrBlank() && animal.rfidCode != label) {
                Text(text = animal.rfidCode, fontSize = 12.sp, color = GashTextSecondary)
            }
            val (chipText, chipColor) = when {
                animal.isUnknown -> stringResource(R.string.weighing_chip_unknown) to GashDanger_RED
                animal.isExpired -> stringResource(R.string.weighing_chip_expired) to GashDanger_RED
                animal.herdMatch == HerdMatch.IN_HERD -> stringResource(R.string.weighing_chip_in_herd) to GashGreen
                animal.herdMatch == HerdMatch.OTHER_HERD -> stringResource(R.string.weighing_chip_other_herd) to GashOrange
                else -> stringResource(R.string.weighing_chip_no_herd) to GashOrange
            }
            Text(
                text = chipText,
                color = chipColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(chipColor.copy(alpha = 0.12f))
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            )
        }

        animal.previousWeightKg?.let { previous ->
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.weighing_previous_weight),
                    fontSize = 11.sp,
                    color = GashTextSecondary
                )
                Text(
                    text = formatWeight(previous, locale),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = GashTextPrimary
                )
                state.finalWeightKg?.let { final ->
                    val delta = final - previous
                    val deltaColor: Color = if (delta >= 0) GashGreen else GashDanger_RED
                    val sign = if (delta >= 0) "+" else "−"
                    Text(
                        text = sign + formatWeight(abs(delta), locale),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = deltaColor
                    )
                }
            }
        }
    }
}
