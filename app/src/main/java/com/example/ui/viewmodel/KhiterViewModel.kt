package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.KhiterDatabase
import com.example.data.model.Book
import com.example.data.model.BookClub
import com.example.data.model.BookQuote
import com.example.data.model.ReadingGoal
import com.example.data.model.UserProfile
import com.example.data.repository.InitialCatalog
import com.example.data.repository.KhiterRepository
import com.example.util.AudioPlayerManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppDestination {
    SPLASH,
    ONBOARDING,
    AUTH,
    MAIN,
    BOOK_DETAIL,
    READER,
    AUDIOBOOK_PLAYER,
    ADMIN_DASHBOARD,
    KIDS_MODE,
    READING_WRAPPED,
    CATEGORY_BROWSE
}

enum class MainTab {
    HOME,
    DISCOVER,
    LIBRARY,
    COMMUNITY,
    PROFILE
}

enum class ReaderThemeMode {
    SEPIA,
    DARK,
    LIGHT,
    MIDNIGHT
}

data class ReaderSettings(
    val themeMode: ReaderThemeMode = ReaderThemeMode.SEPIA,
    val fontSizeSp: Int = 18,
    val lineSpacingMultiplier: Float = 1.6f,
    val isJustified: Boolean = true,
    val arabicTypography: Boolean = true,
    val brightness: Float = 0.9f
)

data class AudiobookState(
    val isPlaying: Boolean = false,
    val currentPositionSeconds: Int = 145,
    val totalDurationSeconds: Int = 14400,
    val playbackSpeed: Float = 1.0f,
    val sleepTimerMinutes: Int = 0
)

data class AdminUploadState(
    val title: String = "",
    val author: String = "",
    val category: String = "Fiction",
    val language: String = "ar",
    val price: String = "0.00",
    val isProcessingAi: Boolean = false,
    val aiSuggestedTags: List<String> = emptyList(),
    val aiGeneratedSummary: String = "",
    val uploadProgress: Float = 0f,
    val uploadSuccess: Boolean = false
)

class KhiterViewModel(application: Application) : AndroidViewModel(application) {
    private val database = KhiterDatabase.getDatabase(application)
    private val repository = KhiterRepository(database.bookDao())

    val allBooks = repository.allBooks.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        InitialCatalog.sampleBooks
    )

    val continueReading = repository.continueReading.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val downloadedBooks = repository.downloadedBooks.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _currentDestination = MutableStateFlow(AppDestination.SPLASH)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _selectedBook = MutableStateFlow<Book?>(null)
    val selectedBook: StateFlow<Book?> = _selectedBook.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All Categories")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _onlineSearchResults = MutableStateFlow<List<Book>>(emptyList())
    val onlineSearchResults: StateFlow<List<Book>> = _onlineSearchResults.asStateFlow()

    private val _isSearchingOnline = MutableStateFlow(false)
    val isSearchingOnline: StateFlow<Boolean> = _isSearchingOnline.asStateFlow()

    private val _readerSettings = MutableStateFlow(ReaderSettings())
    val readerSettings: StateFlow<ReaderSettings> = _readerSettings.asStateFlow()

    private val audioPlayerManager = AudioPlayerManager(application)
    val audiobookState: StateFlow<AudiobookState> = audioPlayerManager.audioState

    private val _readingGoal = MutableStateFlow(ReadingGoal())
    val readingGoal: StateFlow<ReadingGoal> = _readingGoal.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _isArabicLanguage = MutableStateFlow(false)
    val isArabicLanguage: StateFlow<Boolean> = _isArabicLanguage.asStateFlow()

    private val _adminUploadState = MutableStateFlow(AdminUploadState())
    val adminUploadState: StateFlow<AdminUploadState> = _adminUploadState.asStateFlow()

    private val _quotes = MutableStateFlow(InitialCatalog.sampleQuotes)
    val quotes: StateFlow<List<BookQuote>> = _quotes.asStateFlow()

    private val _clubs = MutableStateFlow(InitialCatalog.sampleClubs)
    val clubs: StateFlow<List<BookClub>> = _clubs.asStateFlow()

    private val _activeDictionaryWord = MutableStateFlow<String?>(null)
    val activeDictionaryWord: StateFlow<String?> = _activeDictionaryWord.asStateFlow()

    private var searchJob: Job? = null
    private var audioJob: Job? = null

    init {
        viewModelScope.launch {
            repository.initializeCatalogIfEmpty()
            // Automatic transition from splash to onboarding or home after brief delay
            delay(1600)
            if (_currentDestination.value == AppDestination.SPLASH) {
                _currentDestination.value = AppDestination.ONBOARDING
            }
        }
    }

    fun navigateTo(destination: AppDestination) {
        _currentDestination.value = destination
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun openBookDetail(book: Book) {
        _selectedBook.value = book
        _currentDestination.value = AppDestination.BOOK_DETAIL
    }

    fun openReader(book: Book) {
        _selectedBook.value = book
        _currentDestination.value = AppDestination.READER
    }

    fun openAudiobook(book: Book) {
        _selectedBook.value = book
        _currentDestination.value = AppDestination.AUDIOBOOK_PLAYER
        audioPlayerManager.playBook(book)
    }

    fun filterByCategory(category: String) {
        _selectedCategory.value = category
    }

    fun toggleLanguage() {
        val newIsArabic = !_isArabicLanguage.value
        _isArabicLanguage.value = newIsArabic
        _userProfile.value = _userProfile.value.copy(
            preferredLanguage = if (newIsArabic) "ar" else "en"
        )
    }

    fun setLanguageArabic(isArabic: Boolean) {
        _isArabicLanguage.value = isArabic
        _userProfile.value = _userProfile.value.copy(
            preferredLanguage = if (isArabic) "ar" else "en"
        )
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.trim().length >= 3) {
            searchJob = viewModelScope.launch {
                _isSearchingOnline.value = true
                delay(400)
                val results = repository.searchRealBooksOnline(query)
                _onlineSearchResults.value = results
                _isSearchingOnline.value = false
            }
        } else {
            _onlineSearchResults.value = emptyList()
            _isSearchingOnline.value = false
        }
    }

    fun updateReadingProgress(page: Int, totalPages: Int) {
        val book = _selectedBook.value ?: return
        val percent = if (totalPages > 0) ((page.toFloat() / totalPages) * 100).toInt().coerceIn(0, 100) else 0
        val updated = book.copy(currentPage = page, percentRead = percent)
        _selectedBook.value = updated
        viewModelScope.launch {
            repository.updateReadingProgress(book.id, page, percent)
        }
    }

    fun toggleShelf(book: Book, targetShelf: String) {
        val newShelf = if (book.shelf == targetShelf) "none" else targetShelf
        val updated = book.copy(shelf = newShelf)
        _selectedBook.value = updated
        viewModelScope.launch {
            repository.updateShelf(book.id, newShelf)
        }
    }

    fun toggleDownload(book: Book) {
        val newStatus = !book.isDownloaded
        val updated = book.copy(isDownloaded = newStatus)
        _selectedBook.value = updated
        viewModelScope.launch {
            repository.toggleDownload(book.id, newStatus)
        }
    }

    fun setReaderTheme(mode: ReaderThemeMode) {
        _readerSettings.value = _readerSettings.value.copy(themeMode = mode)
    }

    fun adjustFontSize(delta: Int) {
        val newSize = (_readerSettings.value.fontSizeSp + delta).coerceIn(12, 32)
        _readerSettings.value = _readerSettings.value.copy(fontSizeSp = newSize)
    }

    fun setDictionaryWord(word: String?) {
        _activeDictionaryWord.value = word
    }

    fun toggleAudioPlayback() {
        val book = _selectedBook.value
        if (book != null) {
            if (!audiobookState.value.isPlaying && audiobookState.value.currentPositionSeconds == 0) {
                audioPlayerManager.playBook(book)
            } else {
                audioPlayerManager.togglePlayPause()
            }
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        audioPlayerManager.setSpeed(speed)
    }

    fun seekAudioBy(seconds: Int) {
        audioPlayerManager.seekBy(seconds)
    }

    fun setSleepTimer(minutes: Int) {
        // Sleep timer state logic
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayerManager.release()
    }

    // Admin & AI Ingest simulation
    fun triggerAiCatalogAnalysis(title: String, rawText: String) {
        viewModelScope.launch {
            _adminUploadState.value = _adminUploadState.value.copy(
                isProcessingAi = true,
                uploadProgress = 0.2f
            )
            delay(800)
            _adminUploadState.value = _adminUploadState.value.copy(uploadProgress = 0.6f)
            delay(800)
            _adminUploadState.value = _adminUploadState.value.copy(
                isProcessingAi = false,
                uploadProgress = 1.0f,
                uploadSuccess = true,
                aiSuggestedTags = listOf("Classical Literature", "Philosophy", "Arabic Heritage", "Desert Poetry", "Masterpiece"),
                aiGeneratedSummary = "Auto-generated metadata pipeline verified: Full high-resolution text embeddings created. Categorized with 99.4% confidence under Arabic Classical Literature."
            )
        }
    }

    fun publishUploadedBook(title: String, author: String, category: String, isArabic: Boolean) {
        val newBook = Book(
            id = "user_upload_${System.currentTimeMillis()}",
            title = title.ifBlank { "Untitled Manuscript" },
            titleArabic = if (isArabic) title else "",
            author = author.ifBlank { "Verified Contributor" },
            coverUrl = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=600&auto=format&fit=crop",
            category = category,
            description = "Digitized and ingested into Khiter Store with OCR extraction and verified indexing.",
            rating = 5.0,
            reviewsCount = 1,
            pageCount = 180,
            language = if (isArabic) "ar" else "en",
            format = "PDF",
            isDownloaded = true,
            contentSample = "Uploaded manuscript successfully processed and ready for global digital reading.",
            aiSummary = "AI Ingestion: Clean font formatting, semantic vector indexed."
        )
        viewModelScope.launch {
            repository.addBookToCatalog(newBook)
            _adminUploadState.value = AdminUploadState()
        }
    }

    fun uploadLocalBook(book: Book) {
        viewModelScope.launch {
            repository.addBookToCatalog(book)
            _selectedBook.value = book
        }
    }

    suspend fun forceCloudSync(): Int {
        return repository.forceCloudSync()
    }

    suspend fun importCommunityBooks(books: List<Book>): Int {
        return repository.importCommunityBooks(books)
    }

    fun likeQuote(quoteId: String) {
        _quotes.value = _quotes.value.map {
            if (it.id == quoteId) it.copy(likes = it.likes + 1) else it
        }
    }

    fun switchUserProfile(profileName: String) {
        _userProfile.value = _userProfile.value.copy(currentProfile = profileName)
        if (profileName == "Kids Mode") {
            _currentDestination.value = AppDestination.KIDS_MODE
        }
    }
}
