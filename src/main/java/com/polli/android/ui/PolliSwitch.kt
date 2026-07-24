package com.polli.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.polli.android.theme.PolliColors
import com.polli.android.theme.accent

private val SwitchWidth = 36.dp
private val SwitchHeight = 20.dp
private val SwitchPad = 2.dp
private val KnobSize = 16.dp
private val KnobTravel = 16.dp

/**
 * Polli switch — port of zaplab_design [LabSwitch]:
 * 36×20 track, 16dp knob, accent gradient when on, White16 when off.
 */
@Composable
fun PolliSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val progress = remember { Animatable(if (checked) 1f else 0f) }
    LaunchedEffect(checked) {
        progress.animateTo(
            targetValue = if (checked) 1f else 0f,
            animationSpec = tween(durationMillis = 180),
        )
    }
    val interaction = remember { MutableInteractionSource() }
    val trackMod =
        if (checked) {
            Modifier.background(accent().gradientBrush(), RoundedCornerShape(10.dp))
        } else {
            Modifier.background(PolliColors.White16, RoundedCornerShape(10.dp))
        }
    val knobColor = if (checked) PolliColors.White else PolliColors.White33

    Box(
        modifier = modifier
            .size(SwitchWidth, SwitchHeight)
            .clip(RoundedCornerShape(10.dp))
            .then(trackMod)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = { onCheckedChange(!checked) },
            )
            .padding(SwitchPad),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = KnobTravel * progress.value)
                .size(KnobSize)
                .clip(CircleShape)
                .background(knobColor),
        )
    }
}
