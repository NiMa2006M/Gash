package com.example.gash.feature.census

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.common.formatTime
import com.example.gash.ui.theme.GashBackground_GRAY
import com.example.gash.ui.theme.GashBorder
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CensusListSheet(
    uiState: CensusUiState,
    filter: CensusListFilter,
    onFilterSelected: (CensusListFilter) -> Unit,
    onDismiss: () -> Unit
) {
    val locale = rememberCensusLocale()
    val items = remember(uiState.records, uiState.expectedAnimals, filter) { uiState.itemsFor(filter) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
            Text(
                text = stringResource(R.string.census_list_title),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CensusListFilter.entries.forEach { option ->
                    FilterPill(
                        label = "${stringResource(option.labelRes())} ${formatCount(uiState.countFor(option), locale)}",
                        selected = option == filter,
                        onClick = { onFilterSelected(option) }
                    )
                }
            }

            if (items.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = stringResource(R.string.census_list_empty), color = GashTextSecondary)
                }
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 480.dp)) {
                    itemsIndexed(items, key = { _, item -> item.key }) { index, item ->
                        CensusListRow(position = index + 1, item = item)
                        HorizontalDivider(color = GashBorder, modifier = Modifier.padding(horizontal = 20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        fontSize = 13.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        color = if (selected) Color.White else GashTextPrimary,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) GashGreen else GashBackground_GRAY)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

@Composable
private fun CensusListRow(position: Int, item: CensusListItem) {
    val locale = rememberCensusLocale()
    val reasonLabel = item.reason?.let { stringResource(it.labelRes()) }
    val tagText = listOfNotNull(item.tags.tag1, item.tags.tag2, item.tags.tag3).joinToString(" · ")

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formatCount(position, locale),
            fontSize = 12.sp,
            color = GashTextSecondary,
            modifier = Modifier.width(36.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.code,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = GashTextPrimary
            )
            val sub = listOfNotNull(
                tagText.takeIf { it.isNotEmpty() },
                item.time?.let { formatTime(it, locale) }
            ).joinToString(" · ")
            if (sub.isNotEmpty()) {
                Text(text = sub, fontSize = 12.sp, color = GashTextSecondary)
            }
        }
        Spacer(Modifier.width(8.dp))
        CensusStatusChip(category = item.category, reasonLabel = reasonLabel)
    }
}
