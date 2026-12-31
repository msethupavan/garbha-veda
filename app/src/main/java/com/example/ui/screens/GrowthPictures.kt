package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R

/** Baby beside something of about the same size. The words next to it say the same, so it is not read aloud. */
@Composable
internal fun GrowthPictures(week: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(babyPicture(week)),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(babyScale(week))
            )
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(objectPicture(week)),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(0.9f)
            )
        }
    }
}

/** A little bigger every week. It shows growth, not true size: the object beside it gives that. */
internal fun babyScale(week: Int): Float = 0.6f + 0.4f * (week.coerceIn(4, 40) - 4) / 36f

@DrawableRes
private fun babyPicture(week: Int): Int = when (week.coerceIn(4, 40)) {
    4 -> R.drawable.baby_week_04
    5 -> R.drawable.baby_week_05
    6 -> R.drawable.baby_week_06
    7 -> R.drawable.baby_week_07
    8 -> R.drawable.baby_week_08
    9 -> R.drawable.baby_week_09
    10 -> R.drawable.baby_week_10
    11 -> R.drawable.baby_week_11
    12 -> R.drawable.baby_week_12
    13 -> R.drawable.baby_week_13
    14 -> R.drawable.baby_week_14
    15 -> R.drawable.baby_week_15
    16 -> R.drawable.baby_week_16
    17 -> R.drawable.baby_week_17
    18 -> R.drawable.baby_week_18
    19 -> R.drawable.baby_week_19
    20 -> R.drawable.baby_week_20
    21 -> R.drawable.baby_week_21
    22 -> R.drawable.baby_week_22
    23 -> R.drawable.baby_week_23
    24 -> R.drawable.baby_week_24
    25 -> R.drawable.baby_week_25
    26 -> R.drawable.baby_week_26
    27 -> R.drawable.baby_week_27
    28 -> R.drawable.baby_week_28
    29 -> R.drawable.baby_week_29
    30 -> R.drawable.baby_week_30
    31 -> R.drawable.baby_week_31
    32 -> R.drawable.baby_week_32
    33 -> R.drawable.baby_week_33
    34 -> R.drawable.baby_week_34
    35 -> R.drawable.baby_week_35
    36 -> R.drawable.baby_week_36
    37 -> R.drawable.baby_week_37
    38 -> R.drawable.baby_week_38
    39 -> R.drawable.baby_week_39
    else -> R.drawable.baby_week_40
}

@DrawableRes
private fun objectPicture(week: Int): Int = when (week.coerceIn(4, 40)) {
    4 -> R.drawable.size_week_04
    5 -> R.drawable.size_week_05
    6 -> R.drawable.size_week_06
    7 -> R.drawable.size_week_07
    8 -> R.drawable.size_week_08
    9 -> R.drawable.size_week_09
    10 -> R.drawable.size_week_10
    11 -> R.drawable.size_week_11
    12 -> R.drawable.size_week_12
    13 -> R.drawable.size_week_13
    14 -> R.drawable.size_week_14
    15 -> R.drawable.size_week_15
    16 -> R.drawable.size_week_16
    17 -> R.drawable.size_week_17
    18 -> R.drawable.size_week_18
    19 -> R.drawable.size_week_19
    20 -> R.drawable.size_week_20
    21 -> R.drawable.size_week_21
    22 -> R.drawable.size_week_22
    23 -> R.drawable.size_week_23
    24 -> R.drawable.size_week_24
    25 -> R.drawable.size_week_25
    26 -> R.drawable.size_week_26
    27 -> R.drawable.size_week_27
    28 -> R.drawable.size_week_28
    29 -> R.drawable.size_week_29
    30 -> R.drawable.size_week_30
    31 -> R.drawable.size_week_31
    32 -> R.drawable.size_week_32
    33 -> R.drawable.size_week_33
    34 -> R.drawable.size_week_34
    35 -> R.drawable.size_week_35
    36 -> R.drawable.size_week_36
    37 -> R.drawable.size_week_37
    38 -> R.drawable.size_week_38
    39 -> R.drawable.size_week_39
    else -> R.drawable.size_week_40
}
