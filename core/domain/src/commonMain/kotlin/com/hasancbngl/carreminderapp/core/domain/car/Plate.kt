package com.hasancbngl.carreminderapp.core.domain.car

private val CANONICAL_PLATE = Regex("^([0-9]{2})([A-ZÇĞİÖŞÜ]{1,3})([0-9]{2,5})$")

/**
 * Brings a plate into the form it is stored and compared in: Turkish uppercase, no whitespace,
 * and `34 ABC 123` spacing when it has the province code / letters / number shape.
 * Input without that shape is only uppercased and stripped of whitespace.
 *
 * Mirrors `normPlate` in `design/system/prototype.js`.
 */
fun normalizePlate(raw: String): String {
    val compact = buildString(raw.length) {
        raw.forEach { char ->
            when {
                char.isWhitespace() -> Unit
                // Turkish casing: i -> İ and ı -> I; common uppercase() is locale-invariant.
                char == 'i' -> append('İ')
                char == 'ı' -> append('I')
                else -> append(char.uppercase())
            }
        }
    }
    return CANONICAL_PLATE.matchEntire(compact)
        ?.destructured
        ?.let { (province, letters, number) -> "$province $letters $number" }
        ?: compact
}
