package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.ui.components.UploadBookBottomSheet
import com.example.ui.components.CloudSyncBottomSheet
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.KhiterBottomNavBar
import com.example.ui.components.KhiterTopBar
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AudiobookPlayerScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookDetailScreen
import com.example.ui.screens.CategoryBrowseScreen
import com.example.ui.screens.DiscoverFeedScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KidsModeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.ReadingWrappedScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.KhiterDarkBackground
import com.example.ui.theme.KhiterDarkBorder
import com.example.ui.theme.KhiterDarkCard
import com.example.ui.theme.KhiterDarkSurface
import com.example.ui.theme.KhiterGold
import com.example.ui.theme.KhiterGoldDark
import com.example.ui.theme.KhiterGoldLight
import com.example.ui.theme.KhiterSerif
import com.example.ui.theme.KhiterTextMuted
import com.example.ui.theme.KhiterTextPrimary
import com.example.ui.theme.KhiterTextSecondary
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppDestination
import com.example.ui.viewmodel.KhiterViewModel
import com.example.ui.viewmodel.MainTab
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: KhiterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isArabic by viewModel.isArabicLanguage.collectAsState()
            val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                MyApplicationTheme {
                    KhiterApp(viewModel = viewModel, isArabic = isArabic)
                }
            }
        }
    }
}

@Composable
fun KhiterApp(viewModel: KhiterViewModel, isArabic: Boolean) {
    val destination by viewModel.currentDestination.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val allBooks by viewModel.allBooks.collectAsState()
    val continueReading by viewModel.continueReading.collectAsState()
    val onlineResults by viewModel.onlineSearchResults.collectAsState()
    val isSearchingOnline by viewModel.isSearchingOnline.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedBook by viewModel.selectedBook.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val readerSettings by viewModel.readerSettings.collectAsState()
    val audiobookState by viewModel.audiobookState.collectAsState()
    val readingGoal by viewModel.readingGoal.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val adminState by viewModel.adminUploadState.collectAsState()
    val quotes by viewModel.quotes.collectAsState()
    val clubs by viewModel.clubs.collectAsState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showGlobalUploadSheet by remember { mutableStateOf(false) }
    var showCloudSyncSheet by remember { mutableStateOf(false) }

    // Back handling
    BackHandler(enabled = destination != AppDestination.SPLASH && destination != AppDestination.MAIN) {
        when (destination) {
            AppDestination.BOOK_DETAIL,
            AppDestination.CATEGORY_BROWSE,
            AppDestination.ADMIN_DASHBOARD,
            AppDestination.KIDS_MODE,
            AppDestination.READING_WRAPPED -> viewModel.navigateTo(AppDestination.MAIN)
            AppDestination.READER,
            AppDestination.AUDIOBOOK_PLAYER -> {
                if (selectedBook != null) {
                    viewModel.navigateTo(AppDestination.BOOK_DETAIL)
                } else {
                    viewModel.navigateTo(AppDestination.MAIN)
                }
            }
            AppDestination.AUTH -> viewModel.navigateTo(AppDestination.ONBOARDING)
            AppDestination.ONBOARDING -> viewModel.navigateTo(AppDestination.SPLASH)
            else -> viewModel.navigateTo(AppDestination.MAIN)
        }
    }

    AnimatedContent(
        targetState = destination,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "screen_transition"
    ) { currentScreen ->
        when (currentScreen) {
            AppDestination.SPLASH -> {
                SplashScreen(
                    onSplashFinished = { viewModel.navigateTo(AppDestination.ONBOARDING) }
                )
            }

            AppDestination.ONBOARDING -> {
                OnboardingScreen(
                    isArabic = isArabic,
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onGetStarted = { viewModel.navigateTo(AppDestination.MAIN) },
                    onLoginClick = { viewModel.navigateTo(AppDestination.AUTH) }
                )
            }

            AppDestination.AUTH -> {
                AuthScreen(
                    isArabic = isArabic,
                    onAuthSuccess = { viewModel.navigateTo(AppDestination.MAIN) },
                    onGuestLogin = { viewModel.navigateTo(AppDestination.MAIN) }
                )
            }

            AppDestination.BOOK_DETAIL -> {
                selectedBook?.let { book ->
                    BookDetailScreen(
                        book = book,
                        allBooks = allBooks,
                        onBack = { viewModel.navigateTo(AppDestination.MAIN) },
                        onReadClick = { viewModel.openReader(book) },
                        onAudiobookClick = { viewModel.openAudiobook(book) },
                        onToggleShelf = { shelf -> viewModel.toggleShelf(book, shelf) },
                        onToggleDownload = { viewModel.toggleDownload(book) },
                        isArabic = isArabic,
                        onRelatedBookClick = { relBook -> viewModel.openBookDetail(relBook) }
                    )
                } ?: viewModel.navigateTo(AppDestination.MAIN)
            }

            AppDestination.READER -> {
                selectedBook?.let { book ->
                    ReaderScreen(
                        book = book,
                        settings = readerSettings,
                        onBack = { viewModel.navigateTo(AppDestination.BOOK_DETAIL) },
                        onProgressChange = { page, totalPages -> viewModel.updateReadingProgress(page, totalPages) },
                        onThemeChange = { theme -> viewModel.setReaderTheme(theme) },
                        onFontSizeChange = { delta -> viewModel.adjustFontSize(delta) },
                        onOpenAudiobook = { viewModel.openAudiobook(book) },
                        audiobookState = audiobookState,
                        onTogglePlay = { viewModel.toggleAudioPlayback() },
                        onSeek = { secs -> viewModel.seekAudioBy(secs) },
                        onSpeedChange = { speed -> viewModel.setPlaybackSpeed(speed) },
                        isArabicUI = isArabic
                    )
                } ?: viewModel.navigateTo(AppDestination.MAIN)
            }

            AppDestination.AUDIOBOOK_PLAYER -> {
                selectedBook?.let { book ->
                    AudiobookPlayerScreen(
                        book = book,
                        audiobookState = audiobookState,
                        onBack = { viewModel.navigateTo(AppDestination.BOOK_DETAIL) },
                        onTogglePlay = { viewModel.toggleAudioPlayback() },
                        onSeek = { secs -> viewModel.seekAudioBy(secs) },
                        onSpeedChange = { speed -> viewModel.setPlaybackSpeed(speed) },
                        onSleepTimerChange = { mins -> viewModel.setSleepTimer(mins) },
                        onSwitchToEbook = { viewModel.openReader(book) },
                        isArabic = isArabic
                    )
                } ?: viewModel.navigateTo(AppDestination.MAIN)
            }

            AppDestination.CATEGORY_BROWSE -> {
                CategoryBrowseScreen(
                    category = selectedCategory,
                    books = allBooks,
                    onBack = { viewModel.navigateTo(AppDestination.MAIN) },
                    onBookClick = { book -> viewModel.openBookDetail(book) },
                    isArabic = isArabic
                )
            }

            AppDestination.ADMIN_DASHBOARD -> {
                AdminDashboardScreen(
                    catalogBooks = allBooks,
                    adminState = adminState,
                    onBack = { viewModel.navigateTo(AppDestination.MAIN) },
                    onSearchOnline = { query -> viewModel.onSearchQueryChanged(query) },
                    onlineResults = onlineResults,
                    isSearchingOnline = isSearchingOnline,
                    onImportBook = { book ->
                        viewModel.publishUploadedBook(book.title, book.author, book.category, book.language == "ar")
                    },
                    onTriggerAiAnalysis = { title, text -> viewModel.triggerAiCatalogAnalysis(title, text) },
                    onPublishBook = { title, author, cat, isAr -> viewModel.publishUploadedBook(title, author, cat, isAr) },
                    isArabic = isArabic
                )
            }

            AppDestination.KIDS_MODE -> {
                KidsModeScreen(
                    onExitKidsMode = { viewModel.navigateTo(AppDestination.MAIN) },
                    onBookClick = { book -> viewModel.openBookDetail(book) },
                    isArabic = isArabic
                )
            }

            AppDestination.READING_WRAPPED -> {
                ReadingWrappedScreen(
                    goal = readingGoal,
                    onBack = { viewModel.navigateTo(AppDestination.MAIN) },
                    isArabic = isArabic
                )
            }

            AppDestination.MAIN -> {
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet(
                            drawerContainerColor = KhiterDarkSurface,
                            drawerContentColor = KhiterTextPrimary
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(20.dp)
                                    .fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "KHITER STORE",
                                        fontFamily = KhiterSerif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = KhiterGold,
                                        letterSpacing = 1.5.sp
                                    )
                                    IconButton(onClick = { scope.launch { drawerState.close() } }) {
                                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = KhiterTextSecondary)
                                    }
                                }

                                Text(
                                    text = if (isArabic) "المكتبة الرقمية العالمية" else "Global Digital Library",
                                    fontSize = 12.sp,
                                    color = KhiterTextSecondary,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                HorizontalDivider(color = KhiterDarkBorder)

                                Spacer(modifier = Modifier.height(14.dp))

                                NavigationDrawerItem(
                                    label = { Text(if (isArabic) "الرئيسية" else "Home") },
                                    icon = { Icon(Icons.Default.Home, null, tint = KhiterGold) },
                                    selected = selectedTab == MainTab.HOME,
                                    onClick = {
                                        viewModel.selectTab(MainTab.HOME)
                                        scope.launch { drawerState.close() }
                                    },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = KhiterGold.copy(alpha = 0.15f),
                                        unselectedContainerColor = Color.Transparent,
                                        selectedTextColor = KhiterGold,
                                        unselectedTextColor = KhiterTextPrimary
                                    )
                                )

                                NavigationDrawerItem(
                                    label = { Text(if (isArabic) "رفع كتاب من الهاتف 📤" else "Upload Book from Phone 📤") },
                                    icon = { Icon(Icons.Default.UploadFile, null, tint = KhiterGold) },
                                    selected = false,
                                    onClick = {
                                        scope.launch { drawerState.close() }
                                        showGlobalUploadSheet = true
                                    },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        unselectedTextColor = KhiterGoldLight,
                                        unselectedContainerColor = Color.Transparent
                                    )
                                )

                                NavigationDrawerItem(
                                    label = { Text(if (isArabic) "حصاد القراءة 2026 🔥" else "Reading Wrapped 2026 🔥") },
                                    icon = { Icon(Icons.Default.EmojiEvents, null, tint = KhiterGold) },
                                    selected = false,
                                    onClick = {
                                        scope.launch { drawerState.close() }
                                        viewModel.navigateTo(AppDestination.READING_WRAPPED)
                                    },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        unselectedTextColor = KhiterGoldLight,
                                        unselectedContainerColor = Color.Transparent
                                    )
                                )

                                NavigationDrawerItem(
                                    label = { Text(if (isArabic) "عالم الأطفال (Kids Mode)" else "Kids Mode") },
                                    icon = { Icon(Icons.Default.ChildCare, null, tint = KhiterGold) },
                                    selected = false,
                                    onClick = {
                                        scope.launch { drawerState.close() }
                                        viewModel.navigateTo(AppDestination.KIDS_MODE)
                                    },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        unselectedTextColor = KhiterTextPrimary,
                                        unselectedContainerColor = Color.Transparent
                                    )
                                )

                                NavigationDrawerItem(
                                    label = { Text(if (isArabic) "لوحة إدارة المكتبة (Enterprise)" else "Enterprise Admin Dashboard") },
                                    icon = { Icon(Icons.Default.AdminPanelSettings, null, tint = KhiterGold) },
                                    selected = false,
                                    onClick = {
                                        scope.launch { drawerState.close() }
                                        viewModel.navigateTo(AppDestination.ADMIN_DASHBOARD)
                                    },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        unselectedTextColor = KhiterTextPrimary,
                                        unselectedContainerColor = Color.Transparent
                                    )
                                )
                            }
                        }
                    }
                ) {
                    Scaffold(
                        topBar = {
                            KhiterTopBar(
                                isArabic = isArabic,
                                onMenuClick = { scope.launch { drawerState.open() } },
                                onSearchClick = { /* focus search */ },
                                onNotificationsClick = { /* notifications */ },
                                onCrownClick = { viewModel.selectTab(MainTab.PROFILE) },
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onSyncClick = { showCloudSyncSheet = true }
                            )
                        },
                        bottomBar = {
                            KhiterBottomNavBar(
                                selectedTab = selectedTab,
                                onTabSelected = { tab -> viewModel.selectTab(tab) },
                                isArabic = isArabic
                            )
                        },
                        containerColor = KhiterDarkBackground
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (selectedTab) {
                                MainTab.HOME -> {
                                    HomeScreen(
                                        books = allBooks,
                                        continueReadingList = continueReading,
                                        onlineSearchResults = onlineResults,
                                        isSearchingOnline = isSearchingOnline,
                                        searchQuery = searchQuery,
                                        onSearchQueryChange = { query -> viewModel.onSearchQueryChanged(query) },
                                        isArabic = isArabic,
                                        onBookClick = { book -> viewModel.openBookDetail(book) },
                                        onCategoryClick = { cat ->
                                            viewModel.filterByCategory(cat)
                                            viewModel.navigateTo(AppDestination.CATEGORY_BROWSE)
                                        },
                                        onOpenAdmin = { viewModel.navigateTo(AppDestination.ADMIN_DASHBOARD) },
                                        onOpenWrapped = { viewModel.navigateTo(AppDestination.READING_WRAPPED) },
                                        onOpenUploadSheet = { showGlobalUploadSheet = true },
                                        onOpenSyncSheet = { showCloudSyncSheet = true }
                                    )
                                }

                                MainTab.DISCOVER -> {
                                    DiscoverFeedScreen(
                                        quotes = quotes,
                                        clubs = clubs,
                                        onLikeQuote = { id -> viewModel.likeQuote(id) },
                                        isArabic = isArabic
                                    )
                                }

                                MainTab.LIBRARY -> {
                                    LibraryScreen(
                                        allBooks = allBooks,
                                        onBookClick = { book -> viewModel.openBookDetail(book) },
                                        onToggleDownload = { book -> viewModel.toggleDownload(book) },
                                        onBookUploaded = { uploadedBook ->
                                            viewModel.uploadLocalBook(uploadedBook)
                                            viewModel.openReader(uploadedBook)
                                        },
                                        isArabic = isArabic
                                    )
                                }

                                MainTab.COMMUNITY -> {
                                    DiscoverFeedScreen(
                                        quotes = quotes,
                                        clubs = clubs,
                                        onLikeQuote = { id -> viewModel.likeQuote(id) },
                                        isArabic = isArabic
                                    )
                                }

                                MainTab.PROFILE -> {
                                    ProfileScreen(
                                        profile = userProfile,
                                        isArabic = isArabic,
                                        onToggleLanguage = { viewModel.toggleLanguage() },
                                        onSelectLanguageArabic = { isAr -> viewModel.setLanguageArabic(isAr) },
                                        onOpenAdmin = { viewModel.navigateTo(AppDestination.ADMIN_DASHBOARD) },
                                        onSwitchProfile = { prof -> viewModel.switchUserProfile(prof) },
                                        onLogout = { viewModel.navigateTo(AppDestination.AUTH) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGlobalUploadSheet) {
        UploadBookBottomSheet(
            onDismiss = { showGlobalUploadSheet = false },
            onBookUploaded = { uploadedBook ->
                viewModel.uploadLocalBook(uploadedBook)
                viewModel.openReader(uploadedBook)
            },
            isArabic = isArabic
        )
    }

    if (showCloudSyncSheet) {
        CloudSyncBottomSheet(
            allBooks = allBooks,
            isArabic = isArabic,
            onDismiss = { showCloudSyncSheet = false },
            onForceSync = { viewModel.forceCloudSync() },
            onImportBooks = { imported -> viewModel.importCommunityBooks(imported) }
        )
    }
}
