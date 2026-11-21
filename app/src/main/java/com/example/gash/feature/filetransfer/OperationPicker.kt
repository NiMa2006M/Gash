package com.example.gash.feature.filetransfer

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.ui.components.SearchField
import com.example.gash.ui.helper.normalizedForSearch
import com.example.gash.ui.theme.GashBorder
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashSurface
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun <T> OperationPicker(
    items: List<T>,
    selectedId: Long?,
    idOf: (T) -> Long,
    startedAtOf: (T) -> Long,
    searchTextOf: (T, Locale) -> String,
    sheetTitle: String,
    placeholder: String,
    emptyText: String,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier,
    itemContent: @Composable (item: T, selected: Boolean, showRadio: Boolean, onClick: () -> Unit) -> Unit
) {
    val locale = LocalConfiguration.current.locales[0]
    val scope = rememberCoroutineScope()
    var sheetOpen by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val selectedItem = remember(items, selectedId) { items.firstOrNull { idOf(it) == selectedId } }

    Column(modifier = modifier.fillMaxWidth().animateContentSize()) {
        when {
            items.isEmpty() -> Text(
                text = emptyText,
                color = GashTextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 4.dp)
            )

            selectedItem != null -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    itemContent(selectedItem, true, false) { sheetOpen = true }
                }
                Text(
                    text = stringResource(R.string.file_transfer_picker_change),
                    color = GashGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { sheetOpen = true }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }

            else -> Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GashSurface)
                    .border(1.dp, GashBorder, RoundedCornerShape(14.dp))
                    .clickable { sheetOpen = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = placeholder,
                    color = GashTextSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.file_transfer_picker_count, items.size),
                    color = GashGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (sheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { sheetOpen = false },
            sheetState = sheetState
        ) {
            var query by rememberSaveable { mutableStateOf("") }
            val normalizedQuery = remember(query) { query.normalizedForSearch() }

            val grouped = remember(items, normalizedQuery, locale) {
                val monthFormat = SimpleDateFormat("LLLL yyyy", locale)
                items
                    .filter {
                        normalizedQuery.isEmpty() ||
                                searchTextOf(it, locale).normalizedForSearch().contains(normalizedQuery)
                    }
                    .sortedByDescending(startedAtOf)
                    .groupBy { monthFormat.format(Date(startedAtOf(it))) }
            }
            val resultCount = grouped.values.sumOf { it.size }

            Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                Text(
                    text = sheetTitle,
                    color = GashTextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Text(
                    text = stringResource(R.string.file_transfer_picker_count, resultCount),
                    color = GashTextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                )

                SearchField(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = stringResource(R.string.file_transfer_picker_search_hint),
                    clearContentDescription = stringResource(R.string.common_btn_clear),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)
                )

                if (grouped.isEmpty()) {
                    Text(
                        text = stringResource(R.string.file_transfer_picker_no_results),
                        color = GashTextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp)
                    )
                } else {
                    LazyColumn(
                        state = rememberLazyListState(),
                        modifier = Modifier.heightIn(max = 520.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        grouped.forEach { (month, monthItems) ->
                            stickyHeader(key = "month_$month") {
                                Text(
                                    text = month,
                                    color = GashTextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(GashSurface)
                                        .padding(vertical = 6.dp)
                                )
                            }
                            items(count = monthItems.size, key = { "item_${idOf(monthItems[it])}" }) { index ->
                                val item = monthItems[index]
                                itemContent(item, idOf(item) == selectedId, true) {
                                    onSelect(idOf(item))
                                    scope.launch { sheetState.hide() }.invokeOnCompletion { sheetOpen = false }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}