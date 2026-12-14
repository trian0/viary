package com.trian0.viary.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

object Travel {
    val Background = Color(0xFFF2F5F6)
    val Ink = NavBarDark
    val Muted = Color(0xFF56676E)
    val Surface = White
    val Field = Color(0xFFF2F5F6)
    val Handle = Color(0xFFD5DDE0)
    val Info = Color(0xFFE3EEF2)
    val AdStrip = Color(0xFFE9EEF0)
    val Accent = Primary
    val Peach = Color(0xFFFFE9DF)
    val PeachText = Color(0xFF8A2A06)
    val Divider = Color(0xFFE1E8EA)
    val Outline = Color(0xFFCBD5D8)
    val Dash = Color(0xFFB9C6CA)
}

object TravelType {
    private fun style(size: TextUnit, weight: FontWeight, tracking: TextUnit = 0.sp) = TextStyle(
        fontFamily = PlusJakartaSans,
        fontSize = size,
        fontWeight = weight,
        letterSpacing = tracking,
    )

    val ScreenTitle = style(26.sp, FontWeight.SemiBold, (-0.02).em)
    val SheetTitle = style(22.sp, FontWeight.SemiBold, (-0.02).em)
    val CardTitle = style(24.sp, FontWeight.SemiBold, (-0.02).em)
    val SectionTitle = style(18.sp, FontWeight.SemiBold, (-0.01).em)
    val Subtitle = style(13.5.sp, FontWeight.Normal)
    val Chip = style(14.sp, FontWeight.Medium)
    val Meta = style(12.5.sp, FontWeight.Normal)
    val MetaStrong = style(12.5.sp, FontWeight.SemiBold)
    val FieldLabel = style(13.sp, FontWeight.Medium)
    val FieldText = style(15.sp, FontWeight.Medium)
    val RowTitle = style(15.sp, FontWeight.SemiBold)
    val Button = style(16.sp, FontWeight.SemiBold)
    val GlassButton = style(15.sp, FontWeight.Medium)
    val Link = style(14.sp, FontWeight.Medium)
    val DetailTitle = style(20.sp, FontWeight.SemiBold, (-0.01).em)
    val Stat = style(16.sp, FontWeight.SemiBold)
    val Badge = style(11.5.sp, FontWeight.SemiBold)
}
