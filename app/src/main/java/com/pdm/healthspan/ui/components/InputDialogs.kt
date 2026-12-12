package com.pdm.healthspan.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pdm.healthspan.R

@Composable
fun IntInputDialog(
    @StringRes titleRes: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
    valueRange: IntRange,
    initialValue: Int? = null,
    unit: String? = null
) {
    var input by rememberSaveable {
        mutableStateOf(
            initialValue?.toString() ?: valueRange.first.toString()
        )
    }

    Dialog(
        onDismissRequest = { onDismiss() }
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(45.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(titleRes),
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                }


                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val rangesText = stringResource(R.string.range, valueRange.first, valueRange.last)
                    Text(
                        text = if(unit == null) rangesText else "$rangesText($unit)",
                        fontSize = 12.sp
                    )

                    OutlinedTextField(
                        value = input,
                        onValueChange = { new ->
                            if (new.all(Char::isDigit)) {
                                input = new
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }


                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(
                        onClick = { onDismiss() }
                    ) {
                        Text(stringResource(R.string.back))
                    }
                    TextButton(
                        enabled = (input.toIntOrNull() != null && input.toInt() in valueRange),
                        onClick = { onConfirm(input.toInt()) }
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                }
            }
        }
    }
}

@Composable
fun TimeInputDialog(
    @StringRes titleRes: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
    initialValue: Int, // Offset in minutes from 00:00
    referenceValue: Int,
    shouldBeAfter: Boolean
) {
    val time = remember(initialValue) {
        val hours = initialValue.div(60)
        hours to (initialValue - hours*60)
    }

    val state = rememberTimePickerState(
        initialHour = time.first,
        initialMinute = time.second
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(45.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(titleRes),
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                }

                TimeInput(state = state)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.back))
                    }
                    TextButton(
                        enabled = when {
                            shouldBeAfter -> state.hour * 60 + state.minute > referenceValue
                            else -> state.hour * 60 + state.minute < referenceValue
                        },
                        onClick = { onConfirm(state.hour * 60 + state.minute) }
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                }
            }
        }
    }
}