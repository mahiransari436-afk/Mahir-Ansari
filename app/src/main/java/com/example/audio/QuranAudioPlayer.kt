package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.model.AyahItem
import com.example.data.model.ReciterOption
import com.example.data.model.RepeatMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AudioPlayerState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val activeSurahNumber: Int? = null,
    val activeSurahName: String = "",
    val activeAyahIndex: Int = -1,
    val activeAyahNumberInSurah: Int = 0,
    val reciter: ReciterOption = ReciterOption.ALL.first(),
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val errorMessage: String? = null,
    val playlistSize: Int = 0,
) {
    val isVisible: Boolean get() = activeSurahNumber != null && activeAyahIndex >= 0
}

class QuranAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var playlist: List<AyahItem> = emptyList()
    private var surahName: String = ""

    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    fun playSurahFrom(
        surahNumber: Int,
        surahTitle: String,
        ayahs: List<AyahItem>,
        startIndex: Int,
        reciter: ReciterOption,
    ) {
        if (ayahs.isEmpty()) return
        playlist = ayahs
        surahName = surahTitle
        val safeIndex = startIndex.coerceIn(0, ayahs.lastIndex)
        _state.value = _state.value.copy(
            activeSurahNumber = surahNumber,
            activeSurahName = surahTitle,
            reciter = reciter,
            playlistSize = ayahs.size,
            errorMessage = null,
        )
        playIndex(safeIndex)
    }

    private fun playIndex(index: Int) {
        val ayah = playlist.getOrNull(index) ?: return
        releasePlayer()

        _state.value = _state.value.copy(
            activeAyahIndex = index,
            activeAyahNumberInSurah = ayah.ayahNumberInSurah,
            isBuffering = true,
            isPlaying = false,
            errorMessage = null,
        )

        val url = _state.value.reciter.audioUrlFor(ayah.globalAyahNumber)
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { mp ->
                    mp.start()
                    _state.value = _state.value.copy(isBuffering = false, isPlaying = true, errorMessage = null)
                }
                setOnCompletionListener {
                    handleCompletion()
                }
                setOnErrorListener { _, _, _ ->
                    _state.value = _state.value.copy(
                        isBuffering = false,
                        isPlaying = false,
                        errorMessage = "Audio unavailable offline. Connect to stream recitation.",
                    )
                    true
                }
                prepareAsync()
            }
        } catch (_: Exception) {
            _state.value = _state.value.copy(
                isBuffering = false,
                isPlaying = false,
                errorMessage = "Unable to stream recitation right now.",
            )
        }
    }

    private fun handleCompletion() {
        val current = _state.value
        when (current.repeatMode) {
            RepeatMode.AYAH -> playIndex(current.activeAyahIndex)
            RepeatMode.SURAH -> {
                val next = if (current.activeAyahIndex + 1 < playlist.size) current.activeAyahIndex + 1 else 0
                playIndex(next)
            }
            RepeatMode.OFF -> {
                if (current.activeAyahIndex + 1 < playlist.size) {
                    playIndex(current.activeAyahIndex + 1)
                } else {
                    _state.value = current.copy(isPlaying = false, isBuffering = false)
                }
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer
        val current = _state.value
        if (current.isBuffering) return
        if (mp != null) {
            if (mp.isPlaying) {
                mp.pause()
                _state.value = current.copy(isPlaying = false)
            } else {
                mp.start()
                _state.value = current.copy(isPlaying = true)
            }
        } else if (current.isVisible) {
            playIndex(current.activeAyahIndex)
        }
    }

    fun playNext() {
        val current = _state.value
        if (playlist.isNotEmpty() && current.activeAyahIndex + 1 < playlist.size) {
            playIndex(current.activeAyahIndex + 1)
        }
    }

    fun playPrevious() {
        val current = _state.value
        if (playlist.isNotEmpty() && current.activeAyahIndex - 1 >= 0) {
            playIndex(current.activeAyahIndex - 1)
        }
    }

    fun cycleRepeatMode() {
        val next = when (_state.value.repeatMode) {
            RepeatMode.OFF -> RepeatMode.AYAH
            RepeatMode.AYAH -> RepeatMode.SURAH
            RepeatMode.SURAH -> RepeatMode.OFF
        }
        _state.value = _state.value.copy(repeatMode = next)
    }

    fun changeReciter(reciter: ReciterOption) {
        val current = _state.value
        _state.value = current.copy(reciter = reciter)
        if (current.isVisible && (current.isPlaying || current.isBuffering)) {
            playIndex(current.activeAyahIndex)
        }
    }

    fun stopAndDismiss() {
        releasePlayer()
        _state.value = AudioPlayerState(reciter = _state.value.reciter, repeatMode = _state.value.repeatMode)
    }

    fun releasePlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}
