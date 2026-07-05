package com.datereminder.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.datereminder.data.local.DateEntity
import com.datereminder.ui.theme.AppTheme
import com.datereminder.util.DateUtils

@Composable
fun DateCard(
    date: DateEntity,
    onTap: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val daysUntil = DateUtils.getDaysUntil(date.date)
    val daysText = DateUtils.getDaysText(daysUntil)
    val daysClass = DateUtils.getDaysClass(daysUntil)
    val displayDate = DateUtils.formatDisplayDate(date.date)

    val daysBg = when (daysClass) {
        "past" -> colors.badgeBg
        "today" -> colors.dangerBg
        "soon" -> Color(0xFFFFFBE6)
        else -> Color(0xFFE6F7FF)
    }
    val daysFg = when (daysClass) {
        "past" -> colors.badgeText
        "today" -> colors.dangerText
        "soon" -> Color(0xFFFAAD14)
        else -> colors.primary
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(colors.cardBg)
            .clickable { onTap() }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = date.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = colors.text,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = daysText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = daysFg,
                modifier = Modifier
                    .background(daysBg, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = displayDate, fontSize = 13.sp, color = colors.textSecondary)
            TypeBadge(type = date.type)
        }

        if (date.notes.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = date.notes,
                fontSize = 13.sp,
                color = colors.textSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Edit",
                fontSize = 13.sp,
                color = colors.primary,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .background(Color(0xFFE6F7FF), RoundedCornerShape(4.dp))
                    .clickable { onEdit() }
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
            Text(
                text = "Delete",
                fontSize = 13.sp,
                color = colors.dangerText,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .background(colors.dangerBg, RoundedCornerShape(4.dp))
                    .clickable { onDelete() }
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}
