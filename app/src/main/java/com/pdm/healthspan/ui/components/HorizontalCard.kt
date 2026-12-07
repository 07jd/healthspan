package com.pdm.healthspan.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HorizontalCard(
    @DrawableRes iconRes: Int,
    @StringRes iconDescriptionRes: Int?,
    @StringRes labelRes: Int,
    onClick: () -> Unit,
    cardHeight: Dp = 80.dp
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight),
        onClick = { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(.15f)
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = if(iconDescriptionRes != null) stringResource(iconDescriptionRes) else null,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp)
                )
            }


            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(.85f)
                    .padding(start = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.Start)
            ) {
                VerticalDivider(
                    modifier = Modifier.fillMaxHeight(.9f),
                    thickness = 3.dp
                )

                Text(
                    text = stringResource(labelRes),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Left,
                    modifier = Modifier.basicMarquee(Int.MAX_VALUE),
                    fontSize = 20.sp
                )
            }
        }
    }
}