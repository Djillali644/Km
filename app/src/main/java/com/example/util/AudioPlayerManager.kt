package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.model.Book
import com.example.ui.viewmodel.AudiobookState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

class AudioPlayerManager(private val context: Context) {
    private val _audioState = MutableStateFlow(AudiobookState())
    val audioState: StateFlow<AudiobookState> = _audioState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false
    private var currentBook: Book? = null
    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    init {
        initTts()
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isTtsInitialized = true
                    tts?.let { engine ->
                        val arAvailable = engine.setLanguage(Locale("ar"))
                        if (arAvailable == TextToSpeech.LANG_MISSING_DATA || arAvailable == TextToSpeech.LANG_NOT_SUPPORTED) {
                            engine.language = Locale.ENGLISH
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playBook(book: Book) {
        currentBook = book
        val totalSecs = if (book.audioDurationMinutes > 0) book.audioDurationMinutes * 60 else 1800
        _audioState.value = _audioState.value.copy(
            isPlaying = false,
            currentPositionSeconds = 0,
            totalDurationSeconds = totalSecs
        )

        if (book.audioUrl.isNotBlank()) {
            playAudioUrlOrFile(book.audioUrl)
        } else {
            playTtsForBook(book)
        }
    }

    fun togglePlayPause() {
        val book = currentBook ?: return
        if (_audioState.value.isPlaying) {
            pause()
        } else {
            if (mediaPlayer != null) {
                try {
                    mediaPlayer?.start()
                    _audioState.value = _audioState.value.copy(isPlaying = true)
                    startProgressTracker()
                } catch (e: Exception) {
                    playBook(book)
                }
            } else if (isTtsInitialized && tts?.isSpeaking == true) {
                pause()
            } else {
                playBook(book)
            }
        }
    }

    fun pause() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.pause()
                }
            }
            tts?.stop()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _audioState.value = _audioState.value.copy(isPlaying = false)
        progressJob?.cancel()
    }

    fun seekBy(seconds: Int) {
        val current = _audioState.value.currentPositionSeconds
        val total = _audioState.value.totalDurationSeconds
        val target = (current + seconds).coerceIn(0, total)
        seekTo(target)
    }

    fun seekTo(seconds: Int) {
        _audioState.value = _audioState.value.copy(currentPositionSeconds = seconds)
        mediaPlayer?.let { mp ->
            try {
                mp.seekTo(seconds * 1000)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun setSpeed(speed: Float) {
        _audioState.value = _audioState.value.copy(playbackSpeed = speed)
        mediaPlayer?.let { mp ->
            try {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    val params = mp.playbackParams
                    params.speed = speed
                    mp.playbackParams = params
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        if (tts != null) {
            try {
                tts?.setSpeechRate(speed)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun playAudioUrlOrFile(urlOrPath: String) {
        releaseMediaPlayer()
        tts?.stop()

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )

                if (urlOrPath.startsWith("http://") || urlOrPath.startsWith("https://")) {
                    setDataSource(urlOrPath)
                } else {
                    val file = File(urlOrPath)
                    if (file.exists()) {
                        setDataSource(context, Uri.fromFile(file))
                    } else {
                        setDataSource(urlOrPath)
                    }
                }

                setOnPreparedListener { player ->
                    val durationMs = player.duration
                    val durationSecs = if (durationMs > 0) durationMs / 1000 else 1800
                    _audioState.value = _audioState.value.copy(
                        isPlaying = true,
                        totalDurationSeconds = durationSecs,
                        currentPositionSeconds = 0
                    )
                    player.start()
                    setSpeed(_audioState.value.playbackSpeed)
                    startProgressTracker()
                }

                setOnCompletionListener {
                    _audioState.value = _audioState.value.copy(
                        isPlaying = false,
                        currentPositionSeconds = _audioState.value.totalDurationSeconds
                    )
                    progressJob?.cancel()
                }

                setOnErrorListener { _, _, _ ->
                    currentBook?.let { playTtsForBook(it) }
                    true
                }

                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            e.printStackTrace()
            currentBook?.let { playTtsForBook(it) }
        }
    }

    private fun playTtsForBook(book: Book) {
        releaseMediaPlayer()
        if (!isTtsInitialized || tts == null) {
            // Fallback to progress simulation if TTS is unavailable
            startSimulatedAudio()
            return
        }

        try {
            val isArabic = book.language.equals("ar", ignoreCase = true) || book.titleArabic.isNotBlank()
            val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
            tts?.language = locale

            val textToRead = buildString {
                val title = if (isArabic && book.titleArabic.isNotBlank()) book.titleArabic else book.title
                val author = if (isArabic && book.authorArabic.isNotBlank()) book.authorArabic else book.author
                val sample = if (isArabic && book.contentArabicSample.isNotBlank()) book.contentArabicSample else book.contentSample

                append(title)
                append(". ")
                if (author.isNotBlank()) {
                    append(if (isArabic) "بقلم $author. " else "By $author. ")
                }
                if (book.descriptionArabic.isNotBlank() && isArabic) {
                    append(book.descriptionArabic)
                    append(". ")
                } else if (book.description.isNotBlank()) {
                    append(book.description)
                    append(". ")
                }
                if (sample.isNotBlank()) {
                    append(sample)
                }
            }

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _audioState.value = _audioState.value.copy(isPlaying = true)
                    startProgressTracker()
                }

                override fun onDone(utteranceId: String?) {
                    _audioState.value = _audioState.value.copy(isPlaying = false)
                    progressJob?.cancel()
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _audioState.value = _audioState.value.copy(isPlaying = false)
                    progressJob?.cancel()
                }
            })

            tts?.setSpeechRate(_audioState.value.playbackSpeed)
            tts?.speak(textToRead, TextToSpeech.QUEUE_FLUSH, null, "BOOK_NARRATION_${book.id}")
            _audioState.value = _audioState.value.copy(
                isPlaying = true,
                totalDurationSeconds = (textToRead.length / 5).coerceAtLeast(60)
            )
            startProgressTracker()
        } catch (e: Exception) {
            e.printStackTrace()
            startSimulatedAudio()
        }
    }

    private fun startSimulatedAudio() {
        _audioState.value = _audioState.value.copy(isPlaying = true)
        startProgressTracker()
    }

    private fun startProgressTracker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (_audioState.value.isPlaying) {
                delay(1000)
                mediaPlayer?.let { mp ->
                    try {
                        if (mp.isPlaying) {
                            val posMs = mp.currentPosition
                            val durMs = mp.duration
                            _audioState.value = _audioState.value.copy(
                                currentPositionSeconds = (posMs / 1000).coerceAtLeast(0),
                                totalDurationSeconds = if (durMs > 0) durMs / 1000 else _audioState.value.totalDurationSeconds
                            )
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                } ?: run {
                    val curr = _audioState.value.currentPositionSeconds
                    val tot = _audioState.value.totalDurationSeconds
                    if (curr < tot) {
                        _audioState.value = _audioState.value.copy(currentPositionSeconds = curr + 1)
                    } else {
                        _audioState.value = _audioState.value.copy(isPlaying = false)
                        progressJob?.cancel()
                    }
                }
            }
        }
    }

    private fun releaseMediaPlayer() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        mediaPlayer = null
    }

    fun release() {
        progressJob?.cancel()
        releaseMediaPlayer()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
