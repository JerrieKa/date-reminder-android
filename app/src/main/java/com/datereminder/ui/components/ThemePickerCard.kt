package com.datereminder.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.datereminder.ui.theme.AppTheme
import com.datereminder.ui.theme.AppThemeDef

data class ThemeItem(
    val def: AppThemeDef,
    val isActive: Boolean
)

@Composable
fun ThemePickerGrid(
    themes: List<ThemeItem>,
    onSelect: (AppThemeDef) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(themes) { item ->
            ThemeCard(item = item, onClick = { onSelect(item.def) })
        }
    }
}

@Composable
private fun ThemeCard(item: ThemeItem, onClick: () -> Unit) {
    val c = item.def.colors
    val borderColor = if (item.isActive) c.primary else c.border

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(item.def.colors.cardBg)
            .border(2.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(c.gradientStart)
        )
        Spacer(Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(14.dp).clip(CircleShape).background(c.pageBg))
            Box(Modifier.size(14.dp).clip(CircleShape).background(c.cardBg).border(1.dp, c.border.copy(alpha = 0.3f), CircleShape))
            Box(Modifier.size(14.dp).clip(CircleShape).background(c.primary))
            Box(Modifier.size(14.dp).clip(CircleShape).background(c.text))
        }
        Spacer(Modifier.height(8.dp))
        Text(text = item.def.icon, fontSize = 18.sp)
        Text(
            text = item.def.displayName,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = item.def.colors.text
        )
        if (item.isActive) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(c.primary),
                contentAlignment = Alignment.Center
            ) {
                Text("\u2713", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
