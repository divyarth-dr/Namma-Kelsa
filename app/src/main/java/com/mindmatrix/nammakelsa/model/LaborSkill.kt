package com.mindmatrix.nammakelsa.model

/**
 * Canonical list of trade skills for **Namma-Kelsa** (dignity-first labor marketplace).
 *
 * **Why an enum?**
 * - Stable string values for Firestore `array-contains` queries (stored as [skillId] strings).
 * - Type-safe UI mapping (icons + short Kannada/English labels can live in UI layer).
 *
 * **Firestore note:** Persist [LaborSkill.id] in worker documents, not ordinal names, so
 * reordering this enum never breaks production data.
 */
enum class LaborSkill(
    /** Machine-readable token stored in Firestore. */
    val id: String,
    /** Short label suitable for chips / list rows (UI may localize further). */
    val defaultLabel: String,
) {
    PAINTER(id = "painter", defaultLabel = "Painter"),
    PLUMBER(id = "plumber", defaultLabel = "Plumber"),
    GARDENER(id = "gardener", defaultLabel = "Gardener"),
    TILER(id = "tiler", defaultLabel = "Tiler"),
    ELECTRICIAN(id = "electrician", defaultLabel = "Electrician"),
    CARPENTER(id = "carpenter", defaultLabel = "Carpenter"),
    MASON(id = "mason", defaultLabel = "Mason"),
    HVAC(id = "hvac", defaultLabel = "AC / HVAC"),
    CLEANER(id = "cleaner", defaultLabel = "Deep cleaning"),
    OTHER(id = "other", defaultLabel = "Other"),
    ;

    companion object {
        /** Safe parse for documents that may contain legacy or unknown ids. */
        fun fromId(raw: String?): LaborSkill? =
            entries.firstOrNull { it.id == raw }
    }
}
