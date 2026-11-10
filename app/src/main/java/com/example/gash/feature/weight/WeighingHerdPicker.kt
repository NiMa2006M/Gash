package com.example.gash.feature.weight

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.domain.model.Herd
import com.example.gash.ui.theme.GashBackground_WHITE
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary

@Composable
fun WeighingHerdPicker(
    herds: List<Herd>,
    enabled: Boolean,
    onHerdSelected: (Long) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = rememberWeighingLocale()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.weighing_pick_title),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = GashTextPrimary
                )
                Text(
                    text = stringResource(R.string.weighing_pick_subtitle),
                    fontSize = 13.sp,
                    color = GashTextSecondary
                )
            }
            TextButton(onClick = onSettingsClick) {
                Icon(Icons.Filled.Settings, contentDescription = null, tint = GashGreen, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.weighing_settings_title), color = GashGreen, fontSize = 13.sp)
            }
        }

        HintCard(text = stringResource(R.string.weighing_pick_hint))

        if (herds.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.weighing_pick_empty),
                    color = GashTextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            herds.forEach { herd ->
                val shape = RoundedCornerShape(20.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(3.dp, shape)
                        .clip(shape)
                        .background(GashBackground_WHITE)
                        .clickable(enabled = enabled) { onHerdSelected(herd.id) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).background(GashGreen.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = herd.name.firstOrNull()?.toString().orEmpty(),
                            color = GashGreen,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = herd.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GashTextPrimary)
                        Text(
                            text = stringResource(
                                R.string.census_herd_animal_count,
                                formatWeightCount(herd.animalCount, locale)
                            ),
                            fontSize = 12.sp,
                            color = GashTextSecondary
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = GashGreen)
                }
            }
        }
    }
}

@Composable
private fun HintCard(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GashGreen.copy(alpha = 0.09f))
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(Icons.Filled.Info, contentDescription = null, tint = GashGreen, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(text = text, fontSize = 13.sp, lineHeight = 21.sp, color = GashTextPrimary)
    }
}
