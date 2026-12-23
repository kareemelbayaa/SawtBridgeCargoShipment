package com.tajalhowah.myapplication.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.VehicleType

@Composable
fun VehicleTypeBadge(
    type: VehicleType,
    modifier: Modifier = Modifier,
) {
    val badgeColor = if (isSystemInDarkTheme()) {
        Color(0xFF1E3A3C)
    } else {
        Color(0xFFEBF4F5)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            color = badgeColor,
            shape = RoundedCornerShape(10.dp),
        ) {
            Image(
                painter = painterResource(type.iconRes()),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
