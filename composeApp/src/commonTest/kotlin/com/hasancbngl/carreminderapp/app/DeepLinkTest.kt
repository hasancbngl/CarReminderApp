package com.hasancbngl.carreminderapp.app

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.hasancbngl.carreminderapp.app.deeplink.DeepLink
import com.hasancbngl.carreminderapp.app.deeplink.DeepLinks
import com.hasancbngl.carreminderapp.app.deeplink.parseDeepLink
import com.hasancbngl.carreminderapp.app.deeplink.toUri
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import kotlin.test.Test

class DeepLinkTest {

    @Test
    fun everyLinkRoundTrips() {
        val links = listOf(DeepLink.CarList, DeepLink.CarDetail(5), DeepLink.CarDetail(5, updateKm = true)) +
            TrackedItemType.entries.map { DeepLink.CarDetail(Long.MAX_VALUE, markDone = it) }
        links.forEach { link -> assertThat(parseDeepLink(link.toUri()), name = link.toUri()).isEqualTo(link) }
    }

    @Test
    fun foreignOrBrokenLinksAreIgnored() {
        listOf(
            null, "", "https://example.com/car/5", "carreminder://", "carreminder://car", "carreminder://car/0",
            "carreminder://car/-1", "carreminder://car/abc", "carreminder://car/5/mark/NOPE", "carreminder://car/5/oil",
            "carreminder://car/5/mark", "carreminder://car/5/km/extra", "carreminder://car/99999999999999999999",
        ).forEach { uri -> assertThat(parseDeepLink(uri), name = "$uri").isNull() }
    }

    @Test
    fun aTrailingSlashIsAccepted() {
        assertThat(parseDeepLink("carreminder://car/5/")).isEqualTo(DeepLink.CarDetail(5))
    }

    @Test
    fun openingAnUnknownLinkKeepsThePendingOne() {
        DeepLinks.open("carreminder://car/3")
        DeepLinks.open("https://elsewhere")

        assertThat(DeepLinks.pending.value).isEqualTo(DeepLink.CarDetail(3))
        DeepLinks.consume()
        assertThat(DeepLinks.pending.value).isNull()
    }
}
