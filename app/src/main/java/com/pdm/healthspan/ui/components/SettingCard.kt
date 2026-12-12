package com.pdm.healthspan.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingCard(
    text: String,
    rightSideContent: (@Composable () -> Unit)? = null,
    iconRes: Int? = null,
    onClick: (() -> Unit)? = null,
    height: Dp = 80.dp
) {
    val modifier = Modifier
        .fillMaxWidth()
        .height(height)

    val content = @Composable {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.Start),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (iconRes != null) {
                    Icon(
                        modifier = Modifier.padding(12.dp),
                        painter = painterResource(iconRes),
                        contentDescription = null
                    )
                }

                Text(
                    text = text,
                    textAlign = TextAlign.Center,
                    fontSize = 24.sp,
                    softWrap = true
                )
            }

            rightSideContent?.invoke()
        }
    }

    if (onClick != null) {
        Card(modifier = modifier, onClick = { onClick() }) { content() }
    } else {
        Card(modifier) { content() }
    }
}

@Composable
fun SettingTextCard(
    leftText: String,
    rightText: String,
    onClick: (() -> Unit)?
) {
    SettingCard(
        text = leftText,
        rightSideContent = {
            Text(
                text = rightText,
                textAlign = TextAlign.Center,
                fontSize = 24.sp,
                softWrap = true
            )
        },
        onClick = onClick
    )
}