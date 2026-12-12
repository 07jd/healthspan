package com.pdm.healthspan.ui.exercises.activity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pdm.healthspan.R

@Composable
fun MissingNotificationPermissionDialog(
    onAcknowledge: () -> Unit
) {
    Dialog(
        onDismissRequest = { onAcknowledge() }
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(percent = 10))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.Top),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .height(76.dp)
                        .padding(top = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.missing_permission),
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        softWrap = true,
                        style = MaterialTheme.typography.labelLargeEmphasized
                    )
                }

                HorizontalDivider(modifier = Modifier.fillMaxWidth(.95f))

                Box(
                    modifier = Modifier
                        .height(80.dp)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.error_missing_notification_permission),
                        fontSize = 18.sp,
                        softWrap = true,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Start,
                        lineHeight = 24.sp
                    )
                }


                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .padding(end = 18.dp)
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { onAcknowledge() }
                    ) {
                        Text(
                            text = stringResource(R.string.ok)
                        )
                    }
                }

            }
        }
    }
}

@Composable
fun MissingPermissionsDialog(
    stringRes: List<Int>,
    onAcknowledge: () -> Unit
) {
    Dialog(
        onDismissRequest = { onAcknowledge() }
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(percent = 10))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.Top),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .height(76.dp)
                        .padding(top = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.missing_permission),
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        softWrap = true,
                        style = MaterialTheme.typography.labelLargeEmphasized
                    )
                }

                HorizontalDivider(modifier = Modifier.fillMaxWidth(.95f))

                Column(
                    modifier = Modifier
                        .height(170.dp)
                        .padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top)
                ) {
                    Text(
                        text = stringResource(R.string.missing_permissions),
                        fontSize = 18.sp,
                        softWrap = true,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Start,
                        lineHeight = 24.sp
                    )

                    stringRes.forEach {
                        Row(
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.Top
                        ) {
                            Spacer(modifier = Modifier.fillMaxWidth(.05f))

                            val text = "▪ " + stringResource(it)
                            Text(
                                text = text,
                                fontSize = 16.sp,
                                softWrap = true,
                                style = MaterialTheme.typography.labelMedium,
                                textAlign = TextAlign.Start
                            )
                        }
                    }
                }


                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .padding(end = 18.dp)
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { onAcknowledge() }
                    ) {
                        Text(
                            text = stringResource(R.string.ok)
                        )
                    }
                }

            }
        }
    }
}

@Composable
fun ExitExerciseDialog(
    onEnd: () -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = { onDismiss() }
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(.95f)
                .clip(RoundedCornerShape(percent = 10))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.Top),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .height(76.dp)
                        .padding(top = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.end_exercise),
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        style = MaterialTheme.typography.labelLargeEmphasized
                    )
                }

                HorizontalDivider(modifier = Modifier.fillMaxWidth(.95f))

                Column(
                    modifier = Modifier
                        .height(200.dp)
                        .padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
                ) {
                    // End exercise
                    Button(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(45.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        onClick = { onEnd() }
                    ) {
                        Text(text = stringResource(R.string.end_exercise))
                    }

                    // Scrap exercise
                    Button(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(45.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        ),
                        onClick = { onCancel() }
                    ) {
                        Text(text = stringResource(R.string.discard_exercise))
                    }

                    // Back btn
                    OutlinedButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(45.dp),
                        onClick = { onDismiss() }
                    ) {
                        Text(text = stringResource(R.string.back))
                    }
                }
            }
        }
    }
}