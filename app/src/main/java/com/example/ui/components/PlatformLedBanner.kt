package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnnouncementEvent
import com.example.data.AnnouncementKind
import com.example.ui.theme.AspectGreen
import com.example.ui.theme.CockpitBorder
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PlatformLedBg
import com.example.ui.theme.PlatformLedText
import com.example.ui.theme.RajdhaniCrimson

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlatformLedBanner(
    announcement: AnnouncementEvent?,
    isSpeaking: Boolean,
    modifier: Modifier = Modifier,
) {
    val ledColor = when (announcement?.kind) {
        AnnouncementKind.CAUTION_ORDER -> RajdhaniCrimson
        else -> PlatformLedText
    }
    val text = announcement?.tickerText
        ?: "★ INDIAN RAILWAYS • RELEASE AIR BRAKE & ADVANCE THROTTLE TO DEPART ★"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(PlatformLedBg)
            .border(1.dp, if (isSpeaking) ledColor.copy(alpha = 0.7f) else CockpitBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (isSpeaking) AspectGreen else ledColor.copy(alpha = 0.45f)),
        )
        Icon(
            imageVector = Icons.Filled.Campaign,
            contentDescription = "Station announcement indicator",
            tint = ledColor,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = text,
            color = ledColor,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            maxLines = 1,
            modifier = Modifier
                .weight(1f)
                .basicMarquee(iterations = Int.MAX_VALUE, velocity = 42.dp),
        )
    }
}
