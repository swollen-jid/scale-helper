package com.jrozmus.scalehelper.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import com.jrozmus.scalehelper.music.NoteName
import com.jrozmus.scalehelper.music.ScaleLibrary
import com.jrozmus.scalehelper.music.ScaleType
import com.jrozmus.scalehelper.music.Tuning
import com.jrozmus.scalehelper.music.Tunings

/** Fret counts offered in the picker. 15 covers most positions without needing to scroll far. */
val FRET_COUNT_OPTIONS = listOf(12, 15, 17, 22, 24)

/**
 * What the user has chosen, held as Compose state and mirrored into SharedPreferences so the
 * app opens on the scale you were last working on. Assigning a property writes it through.
 */
class ScaleSettings(context: Context) {

    private val prefs = context.getSharedPreferences("scale-helper", Context.MODE_PRIVATE)

    private var rootState by mutableStateOf(
        NoteName.parse(prefs.getString(KEY_ROOT, null).orEmpty()) ?: DEFAULT_ROOT
    )
    var root: NoteName
        get() = rootState
        set(value) {
            rootState = value
            prefs.edit { putString(KEY_ROOT, value.toAsciiString()) }
        }

    private var scaleState by mutableStateOf(ScaleLibrary.byId(prefs.getString(KEY_SCALE, null)))
    var scale: ScaleType
        get() = scaleState
        set(value) {
            scaleState = value
            prefs.edit { putString(KEY_SCALE, value.id) }
        }

    private var tuningState by mutableStateOf(Tunings.byId(prefs.getString(KEY_TUNING, null)))
    var tuning: Tuning
        get() = tuningState
        set(value) {
            tuningState = value
            prefs.edit { putString(KEY_TUNING, value.id) }
        }

    private var fretCountState by mutableStateOf(
        prefs.getInt(KEY_FRETS, DEFAULT_FRETS).takeIf { it in FRET_COUNT_OPTIONS } ?: DEFAULT_FRETS
    )
    var fretCount: Int
        get() = fretCountState
        set(value) {
            fretCountState = value
            prefs.edit { putInt(KEY_FRETS, value) }
        }

    private var labelModeState by mutableStateOf(
        LabelMode.entries.firstOrNull { it.name == prefs.getString(KEY_LABELS, null) }
            ?: LabelMode.NOTE
    )
    var labelMode: LabelMode
        get() = labelModeState
        set(value) {
            labelModeState = value
            prefs.edit { putString(KEY_LABELS, value.name) }
        }

    private var leftHandedState by mutableStateOf(prefs.getBoolean(KEY_LEFT_HANDED, false))
    var leftHanded: Boolean
        get() = leftHandedState
        set(value) {
            leftHandedState = value
            prefs.edit { putBoolean(KEY_LEFT_HANDED, value) }
        }

    private companion object {
        const val KEY_ROOT = "root"
        const val KEY_SCALE = "scale"
        const val KEY_TUNING = "tuning"
        const val KEY_FRETS = "fretCount"
        const val KEY_LABELS = "labelMode"
        const val KEY_LEFT_HANDED = "leftHanded"

        const val DEFAULT_FRETS = 15

        val DEFAULT_ROOT: NoteName = requireNotNull(NoteName.parse("A"))
    }
}

/** ASCII accidentals, so what we store round-trips through [NoteName.parse]. */
private fun NoteName.toAsciiString(): String = buildString {
    append(letter)
    when {
        alteration < 0 -> repeat(-alteration) { append('b') }
        alteration > 0 -> repeat(alteration) { append('#') }
    }
}
