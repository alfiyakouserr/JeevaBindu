package com.jeevabindu.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jeevabindu.app.R

@Composable
fun JeevaLogo(modifier: Modifier = Modifier, size: Dp = 120.dp) {
    Image(
        painter = painterResource(R.drawable.ic_splash_logo),
        contentDescription = "Jeeva-Bindu Logo",
        modifier = modifier.size(size),
        contentScale = ContentScale.Fit
    )
}
