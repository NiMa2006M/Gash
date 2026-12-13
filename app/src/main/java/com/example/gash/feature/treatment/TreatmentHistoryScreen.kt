package com.example.gash.feature.treatment

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gash.R
import com.example.gash.core.common.formatDate
import com.example.gash.core.operation.OperationHeader
import com.example.gash.domain.model.TreatmentHistoryItem
import com.example.gash.domain.model.TreatmentKind
import com.example.gash.feature.weight.formatWeightCount
import com.example.gash.feature.weight.rememberWeighingLocale
import com.example.gash.ui.theme.GashBackground_GRAY
import com.example.gash.ui.theme.GashDanger_RED
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashSurface
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary

@Composable
fun TreatmentHistoryRoute(
    onBack: () -> Unit,
    onAnimalClick: (Long) -> Unit,
    viewModel: TreatmentHistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val locale = rememberWeighingLocale()

    Column(modifier = Modifier.fillMaxSize().background(GashBackground_GRAY)) {
        OperationHeader(
            title = stringResource(R.string.treatment_history_title),
            subtitle = stringResource(R.string.treatment_history_subtitle, formatWeightCount(uiState.items.size, locale)),
            iconRes = R.drawable.gash_home_icon_disease,
            onBack = onBack
        )

        when {
            uiState.isLoading -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            uiState.items.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.treatment_history_empty),
                    color = GashTextSecondary,
                    fontSize = 14.sp
                )
            }

            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.items, key = { it.id }) { item ->
                    TreatmentHistoryCard(
                        item = item,
                        onClick = item.firstAnimalId
                            ?.takeIf { item.kind == TreatmentKind.INDIVIDUAL }
                            ?.let { id -> { onAnimalClick(id) } },
                        onDeleteClick = { viewModel.onDeleteClick(item) }
                    )
                }
                item { Spacer(Modifier.navigationBarsPadding()) }
            }
        }
    }

    uiState.pendingDelete?.let {
        AlertDialog(
            onDismissRequest = viewModel::onDismissDelete,
            title = { Text(stringResource(R.string.treatment_history_delete_title)) },
            text = { Text(stringResource(R.string.treatment_history_delete_message)) },
            confirmButton = {
                TextButton(onClick = viewModel::onConfirmDelete) {
                    Text(stringResource(R.string.common_btn_delete), color = GashDanger_RED)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissDelete) {
                    Text(stringResource(R.string.common_btn_cancel))
                }
            }
        )
    }
}

@Composable
private fun TreatmentHistoryCard(
    item: TreatmentHistoryItem,
    onClick: (() -> Unit)?,
    onDeleteClick: () -> Unit
) {
    val locale = rememberWeighingLocale()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(GashSurface)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(start = 16.dp, top = 12.dp, bottom = 14.dp, end = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            KindChip(item.kind)
            Spacer(Modifier.width(8.dp))
            Text(
                text = formatDate(item.treatedAt, locale),
                fontSize = 12.sp,
                color = GashTextSecondary,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.common_btn_delete),
                    tint = GashTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Column(modifier = Modifier.padding(end = 12.dp)) {
            Text(
                text = item.diseaseName,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = GashTextPrimary
            )
            Spacer(Modifier.height(2.dp))
            Text(text = item.treatmentName, fontSize = 14.sp, color = GashTextPrimary)

            val details = listOfNotNull(
                item.dosageText,
                item.durationDays?.let { stringResource(R.string.treatment_duration_days, formatWeightCount(it, locale)) }
            )
            if (details.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    details.forEach { DetailChip(it) }
                }
            }

            Spacer(Modifier.height(8.dp))
            val target = when (item.kind) {
                TreatmentKind.INDIVIDUAL -> item.firstPlaque
                TreatmentKind.GROUP -> stringResource(
                    R.string.treatment_history_animals,
                    formatWeightCount(item.animalCount, locale)
                )
            }
            val line = listOfNotNull(target, item.herdName).joinToString("  •  ")
            if (line.isNotEmpty()) {
                Text(text = line, fontSize = 12.sp, color = GashTextSecondary)
            }
            item.notes?.let {
                Spacer(Modifier.height(4.dp))
                Text(text = it, fontSize = 12.sp, color = GashTextSecondary)
            }
        }
    }
}

@Composable
private fun KindChip(kind: TreatmentKind) {
    val color = if (kind == TreatmentKind.GROUP) GashOrange else GashGreen
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = stringResource(kind.labelRes()),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = GashTextPrimary
        )
    }
}

@Composable
private fun DetailChip(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(GashGreen.copy(alpha = 0.10f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(text = text, fontSize = 11.sp, color = GashGreen, fontWeight = FontWeight.Medium)
    }
}
