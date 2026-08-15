package com.polli.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import com.polli.ui.components.polliClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import com.polli.ui.theme.PolliColors
import com.polli.ui.theme.PolliDimens

/** Matches Android chat-header back: 36dp circle, 20dp chevron, 3dp optical end pad. */
@Composable
fun RoundBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = PolliDimens.DetailBackIconSize,
    iconEndPadding: Dp = PolliDimens.DetailBackIconEndPadding,
) {
    Box(
        modifier =
            modifier
                .size(PolliDimens.DetailBackButtonSize)
                .clip(CircleShape)
                .background(PolliColors.Foreground66)
                .border(PolliDimens.ShellBorderWidth, PolliColors.Border, CircleShape)
                .polliClickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        PolliIcon(
            icon = PolliIconName.ChevronLeft,
            size = iconSize,
            color = PolliColors.Text33,
            modifier = if (iconEndPadding.value > 0f) Modifier.padding(end = iconEndPadding) else Modifier,
        )
    }
}
