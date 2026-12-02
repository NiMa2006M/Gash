package com.example.gash.feature.animal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import com.example.gash.R
import com.example.gash.core.common.formatDate
import com.example.gash.domain.model.RfidTagAssignment
import com.example.gash.feature.weight.formatWeightCount
import com.example.gash.feature.weight.rememberWeighingLocale
import com.example.gash.ui.theme.GashBorder
import com.example.gash.ui.theme.GashDanger_RED
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary

@Composable
fun AnimalRfidCard(
    activeRfidCode: String?,
    history: List<RfidTagAssignment>,
    canEdit: Boolean,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = rememberWeighingLocale()
    val hasTag = !activeRfidCode.isNullOrBlank()
    val activeAssignment = history.firstOrNull { it.isActive }
    val previous = history.filter { !it.isActive }
    var showHistory by rememberSaveable { mutableStateOf(false) }

    AnimalSectionCard(
        title = stringResource(R.string.animal_detail_rfid_title),
        modifier = modifier,
        action = if (canEdit) {
            {
                FilledTonalButton(
                    onClick = onEditClick,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = GashOrange.copy(alpha = 0.16f),
                        contentColor = GashTextPrimary
                    ),
                    contentPadding = ButtonDefaults.ButtonWithIconContentPadding
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (hasTag) R.string.animal_detail_rfid_change_button
                            else R.string.animal_detail_rfid_assign_button
                        ),
                        fontSize = 13.sp
                    )
                }
            }
        } else null
    ) {
        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (hasTag) GashGreen.copy(alpha = 0.08f) else GashDanger_RED.copy(alpha = 0.07f))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            if (hasTag) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = activeRfidCode.orEmpty(),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = GashTextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                    activeAssignment?.let {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(
                                R.string.animal_detail_rfid_assigned_on,
                                formatDate(it.assignedAt, locale)
                            ),
                            fontSize = 12.sp,
                            color = GashTextSecondary
                        )
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.animal_detail_rfid_none),
                    color = GashDanger_RED,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            }
        }

        if (previous.isNotEmpty()) {
            TextButton(
                onClick = { showHistory = !showHistory },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (showHistory) stringResource(R.string.common_show_less)
                    else stringResource(R.string.animal_detail_rfid_history_title) + " (" + formatWeightCount(previous.size, locale) + ")",
                    color = GashGreen,
                    fontSize = 13.sp
                )
            }
            if (showHistory) {
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    previous.forEachIndexed { index, tag ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = tag.code,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GashTextPrimary
                                )
                            }
                            Text(
                                text = stringResource(
                                    R.string.animal_detail_rfid_history_range,
                                    formatDate(tag.assignedAt, locale),
                                    tag.unassignedAt?.let { formatDate(it, locale) } ?: ""
                                ),
                                fontSize = 12.sp,
                                color = GashTextSecondary
                            )
                        }
                        if (index < previous.lastIndex) HorizontalDivider(color = GashBorder)
                    }
                }
            }
        }
    }
}
