package com.jrozmus.scalehelper.music

/**
 * An instrument tuning. [strings] runs from the lowest-pitched string to the highest,
 * which is the order a tuning is normally written in (E A D G B E).
 */
data class Tuning(
    val id: String,
    val name: String,
    val strings: List<NoteName>,
) {
    val stringCount: Int get() = strings.size

    /** `E A D G B E`, for showing next to the tuning's name. */
    val description: String get() = strings.joinToString(" ") { it.toString() }

    companion object {
        fun of(id: String, name: String, notes: String): Tuning = Tuning(
            id = id,
            name = name,
            strings = notes.trim().split(Regex("\\s+")).map { requireNotNull(NoteName.parse(it)) },
        )
    }
}

object Tunings {

    val all: List<Tuning> = listOf(
        Tuning.of("standard", "Standard", "E A D G B E"),
        Tuning.of("drop-d", "Drop D", "D A D G B E"),
        Tuning.of("half-step-down", "Half step down", "Eb Ab Db Gb Bb Eb"),
        Tuning.of("full-step-down", "Whole step down", "D G C F A D"),
        Tuning.of("dadgad", "DADGAD", "D A D G A D"),
        Tuning.of("open-g", "Open G", "D G D G B D"),
        Tuning.of("open-d", "Open D", "D A D F# A D"),
        Tuning.of("open-e", "Open E", "E B E G# B E"),
        Tuning.of("seven-string", "7-string standard", "B E A D G B E"),
        Tuning.of("eight-string", "8-string standard", "F# B E A D G B E"),
        Tuning.of("bass-4", "Bass (4-string)", "E A D G"),
        Tuning.of("bass-5", "Bass (5-string)", "B E A D G"),
        Tuning.of("ukulele", "Ukulele (reentrant G)", "G C E A"),
        Tuning.of("mandolin", "Mandolin", "G D A E"),
    )

    private val byId = all.associateBy { it.id }

    val default: Tuning = requireNotNull(byId["standard"])

    fun byId(id: String?): Tuning = byId[id] ?: default
}
