package com.datereminder.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppColors(
    val pageBg: Color,
    val cardBg: Color,
    val primary: Color,
    val primaryBtn: Color,
    val text: Color,
    val textSecondary: Color,
    val border: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val inputBg: Color,
    val inputBorder: Color,
    val badgeBg: Color,
    val badgeText: Color,
    val dangerBg: Color,
    val dangerText: Color,
    val birthdayColor: Color,
    val birthdayBg: Color,
    val anniversaryColor: Color,
    val anniversaryBg: Color,
    val deadlineColor: Color,
    val deadlineBg: Color,
    val reminderColor: Color,
    val reminderBg: Color,
    val otherColor: Color,
    val otherBg: Color,
) {
    fun dateTypeColor(type: String): Color = when (type) {
        "birthday" -> birthdayColor
        "anniversary" -> anniversaryColor
        "deadline" -> deadlineColor
        "reminder" -> reminderColor
        else -> otherColor
    }

    fun dateTypeBg(type: String): Color = when (type) {
        "birthday" -> birthdayBg
        "anniversary" -> anniversaryBg
        "deadline" -> deadlineBg
        "reminder" -> reminderBg
        else -> otherBg
    }
}

val LightAppColors = AppColors(
    pageBg = LightPageBg, cardBg = LightCardBg,
    primary = LightPrimary, primaryBtn = LightPrimaryBtn,
    text = LightText, textSecondary = LightTextSecondary,
    border = LightBorder, gradientStart = LightGradientStart, gradientEnd = LightGradientEnd,
    inputBg = LightInputBg, inputBorder = LightInputBorder,
    badgeBg = LightBadgeBg, badgeText = LightBadgeText,
    dangerBg = LightDangerBg, dangerText = LightDangerText,
    birthdayColor = BirthdayColor, birthdayBg = BirthdayBg,
    anniversaryColor = AnniversaryColor, anniversaryBg = AnniversaryBg,
    deadlineColor = DeadlineColor, deadlineBg = DeadlineBg,
    reminderColor = ReminderColor, reminderBg = ReminderBg,
    otherColor = OtherColor, otherBg = OtherBg
)

val DarkAppColors = AppColors(
    pageBg = DarkPageBg, cardBg = DarkCardBg,
    primary = DarkPrimary, primaryBtn = DarkPrimaryBtn,
    text = DarkText, textSecondary = DarkTextSecondary,
    border = DarkBorder, gradientStart = DarkGradientStart, gradientEnd = DarkGradientEnd,
    inputBg = DarkInputBg, inputBorder = DarkInputBorder,
    badgeBg = DarkBadgeBg, badgeText = DarkBadgeText,
    dangerBg = DarkDangerBg, dangerText = DarkDangerText,
    birthdayColor = DarkBirthdayColor, birthdayBg = DarkBirthdayBg,
    anniversaryColor = DarkAnniversaryColor, anniversaryBg = DarkAnniversaryBg,
    deadlineColor = DarkDeadlineColor, deadlineBg = DarkDeadlineBg,
    reminderColor = DarkReminderColor, reminderBg = DarkReminderBg,
    otherColor = DarkOtherColor, otherBg = DarkOtherBg
)

val ForestAppColors = LightAppColors.copy(
    pageBg = ForestPageBg, cardBg = ForestCardBg,
    primary = ForestPrimary, primaryBtn = ForestPrimaryBtn,
    text = ForestText, textSecondary = ForestTextSecondary,
    border = ForestBorder, gradientStart = ForestGradientStart, gradientEnd = ForestGradientEnd,
    inputBg = ForestInputBg, inputBorder = ForestInputBorder,
    badgeBg = ForestBadgeBg, badgeText = ForestBadgeText,
    dangerBg = ForestDangerBg, dangerText = ForestDangerText,
    birthdayColor = BirthdayColor, birthdayBg = BirthdayBg,
    anniversaryColor = ForestPrimary, anniversaryBg = ForestBadgeBg,
    deadlineColor = DeadlineColor, deadlineBg = DeadlineBg,
    reminderColor = ReminderColor, reminderBg = ReminderBg,
    otherColor = ForestBadgeText, otherBg = ForestBadgeBg
)

val OceanAppColors = LightAppColors.copy(
    pageBg = OceanPageBg, cardBg = OceanCardBg,
    primary = OceanPrimary, primaryBtn = OceanPrimaryBtn,
    text = OceanText, textSecondary = OceanTextSecondary,
    border = OceanBorder, gradientStart = OceanGradientStart, gradientEnd = OceanGradientEnd,
    inputBg = OceanInputBg, inputBorder = OceanInputBorder,
    badgeBg = OceanBadgeBg, badgeText = OceanBadgeText,
    dangerBg = OceanDangerBg, dangerText = OceanDangerText,
    birthdayColor = BirthdayColor, birthdayBg = BirthdayBg,
    anniversaryColor = OceanPrimary, anniversaryBg = OceanBadgeBg,
    deadlineColor = DeadlineColor, deadlineBg = DeadlineBg,
    reminderColor = ReminderColor, reminderBg = ReminderBg,
    otherColor = OceanBadgeText, otherBg = OceanBadgeBg
)

val SunsetAppColors = LightAppColors.copy(
    pageBg = SunsetPageBg, cardBg = SunsetCardBg,
    primary = SunsetPrimary, primaryBtn = SunsetPrimaryBtn,
    text = SunsetText, textSecondary = SunsetTextSecondary,
    border = SunsetBorder, gradientStart = SunsetGradientStart, gradientEnd = SunsetGradientEnd,
    inputBg = SunsetInputBg, inputBorder = SunsetInputBorder,
    badgeBg = SunsetBadgeBg, badgeText = SunsetBadgeText,
    dangerBg = SunsetDangerBg, dangerText = SunsetDangerText,
    birthdayColor = Color(0xFF7B1FA2), birthdayBg = Color(0xFFF3E5F5),
    anniversaryColor = Color(0xFFC2185B), anniversaryBg = Color(0xFFFCE4EC),
    deadlineColor = DeadlineColor, deadlineBg = DeadlineBg,
    reminderColor = Color(0xFFF57F17), reminderBg = Color(0xFFFFF8E1),
    otherColor = SunsetBadgeText, otherBg = SunsetBadgeBg
)

enum class AppThemeDef(val key: String, val displayName: String, val icon: String, val colors: AppColors) {
    LIGHT("light", "Light", "\u2600\uFE0F", LightAppColors),
    DARK("dark", "Dark", "\uD83C\uDF19", DarkAppColors),
    FOREST("forest", "Forest", "\uD83C\uDF3F", ForestAppColors),
    OCEAN("ocean", "Ocean", "\uD83C\uDF0A", OceanAppColors),
    SUNSET("sunset", "Sunset", "\uD83C\uDF05", SunsetAppColors);

    companion object {
        fun fromKey(key: String): AppThemeDef = entries.find { it.key == key } ?: LIGHT
    }
}

val LocalAppColors = staticCompositionLocalOf { LightAppColors }
val LocalAppThemeDef = staticCompositionLocalOf { AppThemeDef.LIGHT }

@Composable
fun DateReminderTheme(
    theme: AppThemeDef = AppThemeDef.LIGHT,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalAppColors provides theme.colors,
        LocalAppThemeDef provides theme,
    ) {
        MaterialTheme(
            colorScheme = lightColorScheme(primary = theme.colors.primary),
            content = content
        )
    }
}

object AppTheme {
    val colors: AppColors @Composable get() = LocalAppColors.current
    val def: AppThemeDef @Composable get() = LocalAppThemeDef.current
}
