
import dom.button
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLButtonElement

private var audioContext: dynamic = null
private var isPlaying = false
private var audioButton: HTMLButtonElement? = null
private var currentTimeoutIds: MutableList<Int> = mutableListOf()
private var previewTimeoutIds: MutableList<Int> = mutableListOf()
private var isPreviewPlaying = false

private val mutedIcon = """
<svg viewBox="0 0 24 24" fill="currentColor">
  <path d="M16.5 12c0-1.77-1.02-3.29-2.5-4.03v2.21l2.45 2.45c.03-.2.05-.41.05-.63zm2.5 0c0 .94-.2 1.82-.54 2.64l1.51 1.51C20.63 14.91 21 13.5 21 12c0-4.28-2.99-7.86-7-8.77v2.06c2.89.86 5 3.54 5 6.71zM4.27 3L3 4.27 7.73 9H3v6h4l5 5v-6.73l4.25 4.25c-.67.52-1.42.93-2.25 1.18v2.06c1.38-.31 2.63-.95 3.69-1.81L19.73 21 21 19.73l-9-9L4.27 3zM12 4L9.91 6.09 12 8.18V4z"/>
</svg>
"""

private val playingIcon = """
<svg viewBox="0 0 24 24" fill="currentColor">
  <path d="M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z"/>
</svg>
"""

// Note frequencies (Hz)
private object Notes {
    val C4 = 261.63
    val D4 = 293.66
    val E4 = 329.63
    val F4 = 349.23
    val G4 = 392.00
    val A4 = 440.00
    val B4 = 493.88
    val C5 = 523.25
}

data class Note(val freq: Double, val duration: Double)

fun setupAudioToggle(theme: Theme, autoplay: Boolean = false) {
    val body = document.body ?: return

    audioButton = body.button {
        className = "audio-toggle"
        innerHTML = mutedIcon
        title = "Toggle music"

        onclick = {
            toggleAudio(theme)
        }
    }

    if (autoplay) {
        // Small delay to ensure page is ready
        window.setTimeout({
            toggleAudio(theme)
        }, 500)
    }
}

private fun toggleAudio(theme: Theme) {
    if (isPlaying) {
        stopMelody()
        audioButton?.innerHTML = mutedIcon
        isPlaying = false
    } else {
        if (audioContext == null) {
            audioContext = js("new (window.AudioContext || window.webkitAudioContext)()")
        }
        playMelody(theme)
        audioButton?.innerHTML = playingIcon
        isPlaying = true
    }
}

private fun stopMelody() {
    currentTimeoutIds.forEach { window.clearTimeout(it) }
    currentTimeoutIds.clear()
}

private fun playMelody(theme: Theme) {
    val melody = getMelody(theme)
    var time = 0.0

    fun scheduleLoop() {
        melody.forEach { note ->
            val id = window.setTimeout({
                if (isPlaying) {
                    playNote(note.freq, note.duration * 0.9)
                }
            }, (time * 1000).toInt())
            currentTimeoutIds.add(id)
            time += note.duration
        }

        // Schedule the loop to repeat
        val loopId = window.setTimeout({
            if (isPlaying) {
                currentTimeoutIds.clear()
                scheduleLoop()
            }
        }, (time * 1000).toInt())
        currentTimeoutIds.add(loopId)
    }

    scheduleLoop()
}

private fun playNote(frequency: Double, duration: Double) {
    val ctx = audioContext ?: return

    val oscillator = ctx.createOscillator()
    val gainNode = ctx.createGain()

    oscillator.connect(gainNode)
    gainNode.connect(ctx.destination)

    oscillator.frequency.value = frequency
    oscillator.type = "sine"

    val now = ctx.currentTime as Double
    gainNode.gain.setValueAtTime(0.0, now)
    gainNode.gain.linearRampToValueAtTime(0.15, now + 0.05)
    gainNode.gain.linearRampToValueAtTime(0.0, now + duration)

    oscillator.start(now)
    oscillator.stop(now + duration + 0.1)
}

private fun getMelody(theme: Theme): List<Note> {
    return when (theme) {
        Theme.Christmas -> christmasMelody()
        Theme.Birthday -> birthdayMelody()
        Theme.ThankYou -> thankYouMelody()
        Theme.Custom -> customMelody()
    }
}

// Jingle Bells melody
private fun christmasMelody(): List<Note> = listOf(
    Note(Notes.E4, 0.3), Note(Notes.E4, 0.3), Note(Notes.E4, 0.6),
    Note(Notes.E4, 0.3), Note(Notes.E4, 0.3), Note(Notes.E4, 0.6),
    Note(Notes.E4, 0.3), Note(Notes.G4, 0.3), Note(Notes.C4, 0.4), Note(Notes.D4, 0.2), Note(Notes.E4, 0.8),
    Note(Notes.F4, 0.3), Note(Notes.F4, 0.3), Note(Notes.F4, 0.4), Note(Notes.F4, 0.2),
    Note(Notes.F4, 0.3), Note(Notes.E4, 0.3), Note(Notes.E4, 0.3), Note(Notes.E4, 0.3),
    Note(Notes.E4, 0.3), Note(Notes.D4, 0.3), Note(Notes.D4, 0.3), Note(Notes.E4, 0.3), Note(Notes.D4, 0.5), Note(Notes.G4, 0.7)
)

// Happy Birthday melody
private fun birthdayMelody(): List<Note> = listOf(
    Note(Notes.C4, 0.3), Note(Notes.C4, 0.2), Note(Notes.D4, 0.5), Note(Notes.C4, 0.5), Note(Notes.F4, 0.5), Note(Notes.E4, 0.8),
    Note(Notes.C4, 0.3), Note(Notes.C4, 0.2), Note(Notes.D4, 0.5), Note(Notes.C4, 0.5), Note(Notes.G4, 0.5), Note(Notes.F4, 0.8),
    Note(Notes.C4, 0.3), Note(Notes.C4, 0.2), Note(Notes.C5, 0.5), Note(Notes.A4, 0.5), Note(Notes.F4, 0.4), Note(Notes.E4, 0.4), Note(Notes.D4, 0.8),
    Note(Notes.B4, 0.3), Note(Notes.B4, 0.2), Note(Notes.A4, 0.5), Note(Notes.F4, 0.5), Note(Notes.G4, 0.5), Note(Notes.F4, 1.0)
)

// Gentle ascending/descending pattern
private fun thankYouMelody(): List<Note> = listOf(
    Note(Notes.C4, 0.5), Note(Notes.E4, 0.5), Note(Notes.G4, 0.5), Note(Notes.C5, 0.7),
    Note(Notes.B4, 0.4), Note(Notes.G4, 0.4), Note(Notes.E4, 0.5),
    Note(Notes.D4, 0.5), Note(Notes.F4, 0.5), Note(Notes.A4, 0.5), Note(Notes.G4, 0.7),
    Note(Notes.E4, 0.4), Note(Notes.C4, 0.6),
    Note(Notes.G4, 0.5), Note(Notes.E4, 0.5), Note(Notes.C4, 0.8)
)

// Simple cheerful pattern
private fun customMelody(): List<Note> = listOf(
    Note(Notes.G4, 0.4), Note(Notes.A4, 0.4), Note(Notes.B4, 0.4), Note(Notes.G4, 0.6),
    Note(Notes.C5, 0.5), Note(Notes.B4, 0.3), Note(Notes.A4, 0.5),
    Note(Notes.G4, 0.4), Note(Notes.E4, 0.4), Note(Notes.D4, 0.4), Note(Notes.C4, 0.6),
    Note(Notes.D4, 0.4), Note(Notes.E4, 0.4), Note(Notes.G4, 0.8)
)

// Preview functions for generator
fun togglePreview(theme: Theme, onStateChange: (Boolean) -> Unit) {
    if (isPreviewPlaying) {
        stopPreview()
        onStateChange(false)
    } else {
        if (audioContext == null) {
            audioContext = js("new (window.AudioContext || window.webkitAudioContext)()")
        }
        playPreview(theme)
        onStateChange(true)
    }
}

fun stopPreview() {
    previewTimeoutIds.forEach { window.clearTimeout(it) }
    previewTimeoutIds.clear()
    isPreviewPlaying = false
}

private fun playPreview(theme: Theme) {
    isPreviewPlaying = true
    val melody = getMelody(theme)
    var time = 0.0

    melody.forEach { note ->
        val id = window.setTimeout({
            if (isPreviewPlaying) {
                playNote(note.freq, note.duration * 0.9)
            }
        }, (time * 1000).toInt())
        previewTimeoutIds.add(id)
        time += note.duration
    }

    // Auto-stop after melody finishes
    val stopId = window.setTimeout({
        isPreviewPlaying = false
    }, (time * 1000).toInt())
    previewTimeoutIds.add(stopId)
}
