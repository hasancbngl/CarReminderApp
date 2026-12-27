package com.hasancbngl.carreminderapp.app.deeplink

import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Where a notification (or one of its buttons) takes the user. */
sealed interface DeepLink {
    data object CarList : DeepLink

    /** Car detail; optionally with the mark-done sheet of [markDone] or the km sheet open. */
    data class CarDetail(
        val carId: Long,
        val markDone: TrackedItemType? = null,
        val updateKm: Boolean = false,
    ) : DeepLink
}

private const val SCHEME = "carreminder://"

/** `carreminder://cars`, `carreminder://car/5`, `…/car/5/mark/INSURANCE`, `…/car/5/km`. */
fun DeepLink.toUri(): String = when (this) {
    DeepLink.CarList -> "${SCHEME}cars"
    is DeepLink.CarDetail -> when {
        markDone != null -> "${SCHEME}car/$carId/mark/${markDone.name}"
        updateKm -> "${SCHEME}car/$carId/km"
        else -> "${SCHEME}car/$carId"
    }
}

/** The link for [uri], or `null` for anything this app did not create. */
fun parseDeepLink(uri: String?): DeepLink? {
    if (uri == null || !uri.startsWith(SCHEME)) return null
    val parts = uri.removePrefix(SCHEME).trimEnd('/').split('/')
    return when {
        parts == listOf("cars") -> DeepLink.CarList
        parts.firstOrNull() != "car" -> null
        else -> {
            val carId = parts.getOrNull(1)?.toLongOrNull()?.takeIf { it > 0 } ?: return null
            when (parts.size) {
                2 -> DeepLink.CarDetail(carId)
                3 -> if (parts[2] == "km") DeepLink.CarDetail(carId, updateKm = true) else null
                4 -> if (parts[2] == "mark") {
                    TrackedItemType.entries.firstOrNull { it.name == parts[3] }?.let { DeepLink.CarDetail(carId, markDone = it) }
                } else {
                    null
                }
                else -> null
            }
        }
    }
}

/**
 * The link of the notification the app was opened from, waiting for the nav host. Platforms call
 * [open]; the nav host navigates and calls [consume].
 */
object DeepLinks {
    private val _pending = MutableStateFlow<DeepLink?>(null)
    val pending: StateFlow<DeepLink?> = _pending.asStateFlow()

    fun open(uri: String?) {
        parseDeepLink(uri)?.let { _pending.value = it }
    }

    fun consume() {
        _pending.value = null
    }
}
