package tech.shroyer.q25trackpadcustomizer

enum class ClutchAutoScrollSpeed(val prefValue: Int, val stepUnits: Int, val intervalMs: Int) {
    SLOW(0, 1, 34),
    MEDIUM(1, 2, 28),
    FAST(2, 3, 22),
    FASTER(3, 5, 18);

    companion object {
        fun fromPrefValue(value: Int): ClutchAutoScrollSpeed {
            return entries.firstOrNull { it.prefValue == value } ?: MEDIUM
        }
    }
}
