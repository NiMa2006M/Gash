package com.example.gash.feature.census

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.ui.theme.GashBackground_GRAY
import com.example.gash.ui.theme.GashBorder
import com.example.gash.ui.theme.GashTextSecondary

@Composable
fun CensusStatsBar(
    present: Int,
    absent: Int,
    surplus: Int,
    onStatClick: (CensusListFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = rememberCensusLocale()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(GashBackground_GRAY)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CensusStat(
            category = CensusCategory.PRESENT,
            count = formatCount(present, locale),
            onClick = { onStatClick(CensusListFilter.PRESENT) },
            modifier = Modifier.weight(1f)
        )
        Box(Modifier.width(1.dp).height(22.dp).background(GashBorder))
        CensusStat(
            category = CensusCategory.ABSENT,
            count = formatCount(absent, locale),
            onClick = { onStatClick(CensusListFilter.ABSENT) },
            modifier = Modifier.weight(1f)
        )
        Box(Modifier.width(1.dp).height(22.dp).background(GashBorder))
        CensusStat(
            category = CensusCategory.SURPLUS,
            count = formatCount(surplus, locale),
            onClick = { onStatClick(CensusListFilter.SURPLUS) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CensusStat(
    category: CensusCategory,
    count: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(category.color(), CircleShape)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = stringResource(category.labelRes()),
            fontSize = 12.sp,
            color = GashTextSecondary
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = count,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = category.color()
        )
    }
}

@Composable
fun CensusStatusChip(
    category: CensusCategory,
    reasonLabel: String?,
    modifier: Modifier = Modifier
) {
    val base = stringResource(category.labelRes())
    Text(
        text = if (reasonLabel != null) "$base · $reasonLabel" else base,
        color = category.color(),
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(category.color().copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}
