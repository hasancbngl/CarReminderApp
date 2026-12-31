package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.icon.withStroke

/** Tile sizes from Components · App icon tile (`.app-tile.sm/md/lg/xl`). */
enum class AppIconTileSize(internal val side: Dp, internal val corner: Dp, internal val glyph: Dp) {
    Small(48.dp, 14.dp, 28.dp),
    Medium(72.dp, 20.dp, 42.dp),
    Large(88.dp, 24.dp, 52.dp),
    XLarge(112.dp, 30.dp, 64.dp),
}

/**
 * The app's mark: the car line icon (1.6 stroke) on a `primary` rounded square, or a circle when
 * [round]. Decorative: the app name next to it carries the meaning.
 */
@Composable
fun AppIconTile(
    modifier: Modifier = Modifier,
    size: AppIconTileSize = AppIconTileSize.Large,
    round: Boolean = false,
) {
    val glyph = remember { AppIcons.Car.withStroke(1.6f) }
    Surface(
        modifier = modifier.size(size.side),
        shape = if (round) CircleShape else RoundedCornerShape(size.corner),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = glyph, contentDescription = null, modifier = Modifier.size(size.glyph))
        }
    }
}

@Composable
private fun AllTiles(darkTheme: Boolean) = PreviewContainer(darkTheme = darkTheme) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        AppIconTileSize.entries.forEach { AppIconTile(size = it) }
    }
    AppIconTile(size = AppIconTileSize.XLarge, round = true)
}

@Preview(name = "Sizes and round", widthDp = 420) @Composable
private fun AppIconTilePreview() = AllTiles(darkTheme = false)

@Preview(name = "Sizes and round · dark", widthDp = 420) @Composable
private fun AppIconTileDarkPreview() = AllTiles(darkTheme = true)
