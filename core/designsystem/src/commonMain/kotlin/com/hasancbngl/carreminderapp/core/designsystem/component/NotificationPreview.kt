package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.icon.withStroke
import com.hasancbngl.carreminderapp.core.designsystem.platform.isIosPlatform

// System notification UI: these colours are the OS's, not the app theme's (Components · Notifications).
private val BrandBlue = Color(0xFF0B57D0)
private val IosBackground = Color(0xEBF5F5F7)
private val IosSecondary = Color(0x993C3C43)
private val AndroidBackground = Color(0xFFF0F2F5)
private val AndroidTitle = Color(0xFF1B1F24)
private val AndroidHeader = Color(0xFF5A6270)
private val AndroidBody = Color(0xFF434A55)

/**
 * A reminder as the system shows it, for illustrations (onboarding). Looks like an iOS banner on
 * iOS and an Android notification on Android (`.notif-ios` / `.notif-android`). Decorative.
 */
@Composable
fun NotificationPreview(
    appName: String,
    title: String,
    body: String,
    time: String,
    modifier: Modifier = Modifier,
) {
    if (isIosPlatform) {
        IosNotification(title, body, time, modifier)
    } else {
        AndroidNotification(appName, title, body, time, modifier)
    }
}

@Composable
private fun IosNotification(title: String, body: String, time: String, modifier: Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = IosBackground,
        contentColor = Color.Black,
        shadowElevation = 4.dp,
    ) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppSquare(size = 38, corner = 9, glyph = 22, stroke = 1.8f)
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, style = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f))
                    Text(time, style = TextStyle(fontSize = 13.sp, lineHeight = 20.sp), color = IosSecondary)
                }
                Text(body, style = TextStyle(fontSize = 15.sp, lineHeight = 20.sp))
            }
        }
    }
}

@Composable
private fun AndroidNotification(appName: String, title: String, body: String, time: String, modifier: Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = AndroidBackground,
        contentColor = AndroidTitle,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppSquare(size = 18, corner = 9, glyph = 12, stroke = 2.4f)
                Text("$appName · $time", style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp), color = AndroidHeader)
            }
            Text(title, style = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium))
            Text(body, style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp), color = AndroidBody)
        }
    }
}

@Composable
private fun AppSquare(size: Int, corner: Int, glyph: Int, stroke: Float) {
    val icon = remember(stroke) { AppIcons.Car.withStroke(stroke) }
    Surface(
        modifier = Modifier.size(size.dp),
        shape = if (corner * 2 >= size) CircleShape else RoundedCornerShape(corner.dp),
        color = BrandBlue,
        contentColor = Color.White,
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, modifier = Modifier.size(glyph.dp)) }
    }
}

private const val SAMPLE_TITLE = "Insurance due in 7 days"
private const val SAMPLE_BODY = "34 ABC 123 · Fiat Egea ends on 14 Mar 2027."

@Preview(name = "iOS", widthDp = 360) @Composable
private fun IosNotificationPreview() = PreviewContainer {
    IosNotification(SAMPLE_TITLE, SAMPLE_BODY, "10:00", Modifier)
}

@Preview(name = "Android", widthDp = 360) @Composable
private fun AndroidNotificationPreview() = PreviewContainer {
    AndroidNotification("Car Reminder", SAMPLE_TITLE, SAMPLE_BODY, "10:00", Modifier)
}

@Preview(name = "iOS · on dark app", widthDp = 360) @Composable
private fun IosNotificationDarkPreview() = PreviewContainer(darkTheme = true) {
    IosNotification(SAMPLE_TITLE, SAMPLE_BODY, "10:00", Modifier)
}

@Preview(name = "Android · long text · narrow", widthDp = 280) @Composable
private fun AndroidNotificationLongPreview() = PreviewContainer {
    AndroidNotification("Car Reminder", "Araç muayenesi için 14 gün kaldı", "34 ABC 123 · Fiat Egea 2021 için son tarih 20 Ağu 2027.", "10:00", Modifier)
}
