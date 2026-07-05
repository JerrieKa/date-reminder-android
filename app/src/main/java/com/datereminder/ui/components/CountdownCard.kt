package com.datereminder.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.datereminder.ui.theme.AppTheme

@Composable
fun CountdownCard(
    nextTitle: String,
    nextText: String,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(listOf(colors.gradientStart, colors.gradientEnd))
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Next Reminder",
            fontSize = 13.sp,
            color = colors.cardBg.copy(alpha = 0.8f)
        )
        Text(
            text = nextText,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = colors.cardBg,
            modifier = Modifier.padding(top = 4.dp)
        )
        if (nextTitle.isNotBlank()) {
            Text(
                text = nextTitle,
                fontSize = 15.sp,
                color = colors.cardBg.copy(alpha = 0.9f),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
