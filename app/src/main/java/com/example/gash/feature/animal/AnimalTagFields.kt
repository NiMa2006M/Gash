package com.example.gash.feature.animal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.gash.R
import com.example.gash.domain.model.AnimalTags
import com.example.gash.domain.model.TagConfig

@Composable
fun AnimalTagFields(
    tagConfigs: List<TagConfig>,
    values: AnimalTags,
    onValueChange: (slot: Int, value: String) -> Unit,
    modifier: Modifier = Modifier,
    onDone: (() -> Unit)? = null
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        tagConfigs.forEachIndexed { index, config ->
            val isLast = index == tagConfigs.lastIndex
            val label = config.name.ifBlank {
                stringResource(R.string.settings_tag_default_name, config.slot)
            }
            OutlinedTextField(
                value = values.valueFor(config.slot).orEmpty(),
                onValueChange = { onValueChange(config.slot, it.take(AnimalTags.MAX_VALUE_LENGTH)) },
                label = { Text(label) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = if (isLast) ImeAction.Done else ImeAction.Next
                ),
                keyboardActions = if (isLast && onDone != null) {
                    KeyboardActions(onDone = { onDone() })
                } else {
                    KeyboardActions.Default
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}