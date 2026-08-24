package com.example.data.repository

import com.example.data.local.BookDao
import com.example.data.model.Book
import com.example.data.model.BookClub
import com.example.data.model.BookQuote
import com.example.data.model.BookReview
import com.example.data.model.ReadingGoal
import com.example.data.model.UserProfile
import com.example.data.remote.CommunityCloudApi
import com.example.data.remote.OpenLibraryApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class KhiterRepository(
    private val bookDao: BookDao,
    private val api: OpenLibraryApi = OpenLibraryApi.create(),
    private val cloudApi: CommunityCloudApi = CommunityCloudApi.create()
) {
    val allBooks: Flow<List<Book>> = bookDao.getAllBooks()
    val continueReading: Flow<List<Book>> = bookDao.getContinueReadingBooks()
    val downloadedBooks: Flow<List<Book>> = bookDao.getDownloadedBooks()

    private var isCloudSyncActive = false

    suspend fun initializeCatalogIfEmpty() {
        val existing = allBooks.first()
        if (existing.size < InitialCatalog.sampleBooks.size) {
            bookDao.insertBooks(InitialCatalog.sampleBooks)
        }
        startCloudSyncLoop()
    }

    private fun startCloudSyncLoop() {
        if (isCloudSyncActive) return
        isCloudSyncActive = true

        GlobalScope.launch(Dispatchers.IO) {
            while (true) {
                try {
                    syncCommunityBooksFromCloud()
                } catch (e: Exception) {
                    android.util.Log.e("KhiterRepository", "Cloud sync loop exception", e)
                }
                delay(12_000)
            }
        }
    }

    suspend fun syncCommunityBooksFromCloud(): Int = kotlinx.coroutines.withContext(Dispatchers.IO) {
        try {
            val cloudBooks = cloudApi.getCommunityBooks()
            if (cloudBooks.isNotEmpty()) {
                val currentLocal = allBooks.first()
                val currentIds = currentLocal.map { it.id }.toSet()
                val newBooks = cloudBooks.filterNot { currentIds.contains(it.id) }
                bookDao.insertBooks(cloudBooks)
                android.util.Log.d("KhiterRepository", "Synced ${cloudBooks.size} books from Cloud (new: ${newBooks.size})")
                return@withContext newBooks.size
            }
        } catch (e: Exception) {
            android.util.Log.e("KhiterRepository", "Failed to fetch community books from cloud", e)
        }
        return@withContext 0
    }

    suspend fun forceCloudSync(): Int = kotlinx.coroutines.withContext(Dispatchers.IO) {
        // 1. Pull from cloud
        val newCount = syncCommunityBooksFromCloud()
        
        // 2. Also push our local uploaded books to ensure cloud has them
        try {
            val localBooks = allBooks.first()
            val userUploaded = localBooks.filter {
                it.id.startsWith("local_") || it.id.startsWith("user_upload_") ||
                it.id.startsWith("admin_upload_") || it.subCategory.contains("المرفوعة") ||
                it.subCategory.contains("Uploaded") || it.publisher.contains("مكتبة الهاتف") ||
                it.publisher.contains("Personal Library") || it.publisher.contains("القراء") ||
                it.category.contains("Community")
            }
            if (userUploaded.isNotEmpty()) {
                val currentCloud = cloudApi.getCommunityBooks()
                val merged = (currentCloud.filterNot { c -> userUploaded.any { u -> u.id == c.id } } + userUploaded)
                cloudApi.uploadCommunityBooks(merged)
            }
        } catch (e: Exception) {
            android.util.Log.e("KhiterRepository", "Force sync push error", e)
        }
        return@withContext newCount
    }

    suspend fun importCommunityBooks(books: List<Book>): Int = kotlinx.coroutines.withContext(Dispatchers.IO) {
        if (books.isEmpty()) return@withContext 0
        bookDao.insertBooks(books)
        GlobalScope.launch(Dispatchers.IO) {
            try {
                val currentCloud = cloudApi.getCommunityBooks()
                val merged = (currentCloud.filterNot { c -> books.any { b -> b.id == c.id } } + books)
                cloudApi.uploadCommunityBooks(merged)
            } catch (e: Exception) {
                android.util.Log.e("KhiterRepository", "Import cloud push error", e)
            }
        }
        return@withContext books.size
    }

    suspend fun getBookById(id: String): Book? {
        return bookDao.getBookById(id)
    }

    suspend fun updateReadingProgress(id: String, page: Int, percent: Int) {
        bookDao.updateReadingProgress(id, page, percent, System.currentTimeMillis())
    }

    suspend fun updateShelf(id: String, shelf: String) {
        bookDao.updateShelf(id, shelf)
    }

    suspend fun toggleDownload(id: String, isDownloaded: Boolean) {
        bookDao.updateDownloadStatus(id, isDownloaded)
    }

    suspend fun searchRealBooksOnline(query: String): List<Book> {
        return try {
            val response = api.searchBooks(query, limit = 15)
            response.docs.map { doc ->
                Book(
                    id = "ol_${doc.key.replace("/works/", "")}",
                    title = doc.title,
                    author = doc.authorName?.firstOrNull() ?: "Unknown Author",
                    coverUrl = doc.getCoverUrl(),
                    category = doc.subject?.firstOrNull() ?: "General",
                    description = "A real world literary work cataloged on Open Library. First published in ${doc.firstPublishYear ?: 2020}.",
                    rating = 4.7,
                    reviewsCount = 480,
                    pageCount = 280,
                    language = doc.language?.firstOrNull() ?: "en",
                    price = 0.0,
                    format = "PDF",
                    isbn = doc.isbn?.firstOrNull() ?: "978-0-000000-00-0",
                    contentSample = "This book was imported from Open Library's public catalog. You can read, review, and add it to your Khiter Store shelves.",
                    aiSummary = "Key insights: This edition presents a comprehensive study of ${doc.title} with historical context."
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addBookToCatalog(book: Book) {
        var processedCover = book.coverUrl
        if (processedCover.startsWith("/")) {
            val coverFile = java.io.File(processedCover)
            if (coverFile.exists()) {
                try {
                    val bitmap = android.graphics.BitmapFactory.decodeFile(coverFile.absolutePath)
                    if (bitmap != null) {
                        val scaledBitmap = android.graphics.Bitmap.createScaledBitmap(bitmap, 300, 450, true)
                        val baos = java.io.ByteArrayOutputStream()
                        scaledBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 75, baos)
                        val bytes = baos.toByteArray()
                        val base64 = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
                        processedCover = "data:image/jpeg;base64,$base64"
                    }
                } catch (e: Exception) {
                    android.util.Log.e("KhiterRepository", "Cover bitmap scaling error", e)
                }
            } else {
                processedCover = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=600&auto=format&fit=crop"
            }
        }

        if (processedCover.startsWith("/") || processedCover.isBlank()) {
            processedCover = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=600&auto=format&fit=crop"
        }

        val bookToUpload = book.copy(coverUrl = processedCover)
        bookDao.insertBook(bookToUpload)

        GlobalScope.launch(Dispatchers.IO) {
            try {
                val currentCloudBooks = try {
                    cloudApi.getCommunityBooks()
                } catch (e: Exception) {
                    emptyList<Book>()
                }

                val updatedList = (currentCloudBooks.filterNot { it.id == bookToUpload.id } + bookToUpload)
                val success = cloudApi.uploadCommunityBooks(updatedList)
                if (success) {
                    android.util.Log.d("KhiterRepository", "Successfully uploaded ${bookToUpload.title} to Cloud REST API!")
                } else {
                    android.util.Log.e("KhiterRepository", "Cloud upload failed")
                }
            } catch (e: Exception) {
                android.util.Log.e("KhiterRepository", "Cloud upload exception", e)
            }
        }
    }

    suspend fun removeBook(id: String) {
        bookDao.deleteBook(id)
        GlobalScope.launch(Dispatchers.IO) {
            try {
                val currentCloudBooks = try {
                    cloudApi.getCommunityBooks()
                } catch (e: Exception) {
                    emptyList<Book>()
                }
                val updatedList = currentCloudBooks.filterNot { it.id == id }
                cloudApi.uploadCommunityBooks(updatedList)
            } catch (e: Exception) {
                android.util.Log.e("KhiterRepository", "Cloud delete exception", e)
            }
        }
    }
}

object InitialCatalog {
    val sampleBooks = listOf(
        Book(
            id = "muallaqat_1",
            title = "The Mu'allaqat (The Seven Odes)",
            titleArabic = "المعلقات السبع",
            author = "Imru' al-Qais & Classical Poets",
            authorArabic = "امرؤ القيس وطرفة وزهير",
            coverUrl = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=600&auto=format&fit=crop",
            category = "Arabic Classical Literature",
            subCategory = "Classical Arabic Poetry",
            description = "The Mu'allaqat are seven pre-Islamic Arabic master poems celebrated for centuries, hanging in the Kaaba in golden script. Rich in desert imagery, love, courage, and classical Arabic grandeur.",
            descriptionArabic = "المعلقات السبع هي درة الشعر العربي الجاهلي وأشهر القصائد العربية التي خلدها التاريخ، علقت على أستار الكعبة بماء الذهب لعظمتها وجزالتها.",
            rating = 4.9,
            reviewsCount = 3840,
            pageCount = 300,
            currentPage = 245,
            percentRead = 85,
            language = "ar",
            price = 0.0,
            format = "EPUB",
            isDownloaded = true,
            isFeatured = true,
            isBestseller = true,
            audioDurationMinutes = 240,
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            narrator = "Sheikh Hamza Al-Makki",
            publisher = "Dar Al-Hikmah Cairo",
            publishYear = 2024,
            isbn = "978-977-1234-56-1",
            contentSample = "Stop, let us weep at the memory of a loved one and her dwelling,\nAt the edge of the twisted sands between Dakhool and Haumal,\nAnd Toodhih and Miqrat, whose traces have not been erased\nBy the weaving of the south winds and the north winds.",
            contentArabicSample = "قِفَا نَبْكِ مِنْ ذِكْرَى حَبِيبٍ ومَنْزِلِ\nبِسِقْطِ اللِّوَى بَيْنَ الدَّخُولِ فَحَوْمَلِ\n\nفَتُوْضِحَ فَالْمِقْراةِ لَمْ يَعْفُ رَسْمُها\nلِمَا نَسَجَتْهَا مِنْ جَنُوبٍ وَشَمْأَلِ\n\nتَرَى بَعَرَ الأرْآمِ فِي عَرَصَاتِهَا\nوَقِيعَانِهَا كَأَنَّهُ حَبُّ فُلْفُلِ",
            aiSummary = "Core Themes: The classical desert journey, melancholy at vanished campsites, tribal chivalry, and the pinnacle of pre-Islamic Arabic rhetoric.",
            shelf = "reading",
            lastReadTimestamp = System.currentTimeMillis() - 120000
        ),
        Book(
            id = "sunlit_kingdom_2",
            title = "The Sunlit Kingdom",
            titleArabic = "المملكة المضيئة",
            author = "Elara Vance",
            authorArabic = "إيلارا فانس",
            coverUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?q=80&w=600&auto=format&fit=crop",
            category = "Fiction",
            subCategory = "Epic Fantasy & Adventure",
            description = "Book One of the Aethelgard Chronicles. An epic tale of high adventure, golden mountain fortresses, lost arcane magic, and destiny across the sun-drenched valleys of the east.",
            descriptionArabic = "رواية ملحمية آسرة تدور أحداثها في قلاع جبلية ذهبية حيث تتصادم قوى السحر القديم والمصير المشترك في عوالم مضيئة.",
            rating = 4.8,
            reviewsCount = 2950,
            pageCount = 480,
            currentPage = 120,
            percentRead = 25,
            language = "en",
            price = 9.99,
            format = "EPUB",
            isDownloaded = false,
            isFeatured = true,
            isTrending = true,
            isPremium = true,
            audioDurationMinutes = 620,
            narrator = "Michael Page",
            publisher = "Khiter Epic Press",
            publishYear = 2025,
            isbn = "978-1-987654-32-1",
            contentSample = "The sun rose over the spires of Aethelgard, casting golden light upon the vast stone bridges that spanned the cloud canyon. Kael stood on the battlements, knowing the peace would not last.",
            contentArabicSample = "أشرقت الشمس فوق أبراج إيثلغارد ملقية خيوطاً ذهبية على الجسور الحجرية الشاهقة. وقف كايل فوق الأسوار شاعراً أن الهدوء لن يطول.",
            aiSummary = "An unforgettable journey through political intrigue, elemental magic, and brotherhood in a visually stunning high-fantasy realm.",
            shelf = "wishlist",
            lastReadTimestamp = System.currentTimeMillis() - 86400000
        ),
        Book(
            id = "expanse_leviathan_3",
            title = "The Expanse: Leviathan Wakes",
            titleArabic = "اتساع الفضاء: صحوة الوحش",
            author = "James S.A. Corey",
            authorArabic = "جيمس إس. إيه. كوري",
            coverUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?q=80&w=600&auto=format&fit=crop",
            category = "Science & Technology",
            subCategory = "Hard Sci-Fi & Space Opera",
            description = "Humanity has colonized the solar system—Mars, the Moon, the Asteroid Belt and beyond—but stars are still out of reach. When Jim Holden discovers a derelict ship with a terrifying secret, the fate of the system hangs in the balance.",
            descriptionArabic = "ملحمة فضائية تقنية في مستقبل استعمر فيه البشر الكواكب، حتى تكشف سفينة مهجورة عن سر يهدد الوجود البشري برمته.",
            rating = 4.9,
            reviewsCount = 8400,
            pageCount = 560,
            currentPage = 364,
            percentRead = 65,
            language = "en",
            price = 12.99,
            format = "EPUB",
            isDownloaded = true,
            isFeatured = false,
            isTrending = true,
            isPremium = true,
            audioDurationMinutes = 740,
            narrator = "Jefferson Mays",
            publisher = "Orbit Books",
            publishYear = 2023,
            isbn = "978-0-316129-08-4",
            contentSample = "Holden watched the telemetry display flick from amber to flashing crimson. Space was quiet, but inside the Canterbury's flight deck, the silence screamed.",
            contentArabicSample = "راقب هولدن شاشات القياس وهي تتحول من اللون الكهرماني إلى الأحمر الوامض. كان الفضاء ساكناً، لكن في مقصورة القيادة كان الصمت يصرخ.",
            aiSummary = "Masterclass in grounded science fiction, geopolitical solar-system conflict, and detective noir in deep space.",
            shelf = "reading",
            lastReadTimestamp = System.currentTimeMillis() - 3600000
        ),
        Book(
            id = "muqaddimah_4",
            title = "The Muqaddimah: An Introduction to History",
            titleArabic = "مقدمة ابن خلدون",
            author = "Ibn Khaldun",
            authorArabic = "عبد الرحمن بن خلدون",
            coverUrl = "https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?q=80&w=600&auto=format&fit=crop",
            category = "Islamic Studies & Quran Tafsir",
            subCategory = "Sociology & Civilization",
            description = "The foundational masterpiece of sociology, historiography, and political science by the 14th-century polymath Ibn Khaldun, introducing 'Asabiyyah' and the rise and fall of civilizations.",
            descriptionArabic = "العمل الموسوعي الخالد لعبد الرحمن بن خلدون، المؤسس الحقيقي لعلم الاجتماع وفلسفة التاريخ، وشرح مفهوم العصبية ودورات الحضارات.",
            rating = 5.0,
            reviewsCount = 6120,
            pageCount = 850,
            currentPage = 0,
            percentRead = 0,
            language = "ar",
            price = 0.0,
            format = "PDF",
            isDownloaded = true,
            isFeatured = true,
            isBestseller = true,
            publisher = "Dar Al-Qalam",
            publishYear = 2024,
            isbn = "978-9953-123-45-6",
            contentSample = "History is a discipline that has a widespread appeal, is very useful, and leads to noble goals. It acquaints us with the conditions of past nations as they are reflected in their national character.",
            contentArabicSample = "اعلم أن فن التاريخ فن عزيز المذهب جم الفوائد شريف الغاية، إذ هو يوقفنا على أحوال الماضين من الأمم في أخلاقهم، والأنبياء في سيرهم، والملوك في دولهم وسياستهم.",
            aiSummary = "Foundational insights: Cyclical rise of dynasties, economic interdependence, climate effects on civilization, and group solidarity (Asabiyyah).",
            shelf = "favorites"
        ),
        Book(
            id = "atomic_habits_5",
            title = "Atomic Habits",
            titleArabic = "العادات الذرية",
            author = "James Clear",
            authorArabic = "جيمس كلير",
            coverUrl = "https://images.unsplash.com/photo-1506880018603-83d5b814b5a6?q=80&w=600&auto=format&fit=crop",
            category = "Self-Development",
            subCategory = "Productivity & Psychology",
            description = "No matter your goals, Atomic Habits offers a proven framework for improving--every day. James Clear reveals practical strategies to form good habits, break bad ones, and master tiny behaviors that lead to remarkable results.",
            descriptionArabic = "دليل عملي مثبت لتغيير العادات اليومية بنسبة 1% يومياً لتحقيق نتائج مذهلة واستدامة في الإنتاجية والنمو الشخصي.",
            rating = 4.9,
            reviewsCount = 14200,
            pageCount = 320,
            currentPage = 320,
            percentRead = 100,
            language = "en",
            price = 11.99,
            format = "EPUB",
            isDownloaded = true,
            isFeatured = true,
            isBestseller = true,
            audioDurationMinutes = 330,
            narrator = "James Clear",
            publisher = "Avery",
            publishYear = 2022,
            isbn = "978-0-735211-29-2",
            contentSample = "Changes that seem small and unimportant at first will compound into remarkable results if you're willing to stick with them for years.",
            contentArabicSample = "التغييرات التي تبدو صغيرة وغير مهمة في البداية ستتضاعف وتتحول إلى نتائج مذهلة إذا واصلت الالتزام بها عبر السنين.",
            aiSummary = "The 4 Laws of Behavior Change: Make it Obvious, Make it Attractive, Make it Easy, Make it Satisfying.",
            shelf = "finished"
        ),
        Book(
            id = "arabic_poetry_diwan_6",
            title = "Diwan Al-Mutanabbi: The Crest of Arabic Eloquence",
            titleArabic = "ديوان أبي الطيب المتنبي",
            author = "Abu at-Tayyib al-Mutanabbi",
            authorArabic = "أبو الطيب المتنبي",
            coverUrl = "https://images.unsplash.com/photo-1455390582262-044cdead277a?q=80&w=600&auto=format&fit=crop",
            category = "Arabic Poetry",
            subCategory = "Classical Verse",
            description = "The greatest poet of the Abbasid era whose immortal verses shaped Arabic literature with unmatched pride, wisdom, philosophical depth, and linguistic power.",
            descriptionArabic = "ديوان مالئ الدنيا وشاغل الناس، أمير الشعر العربي الذي صاغ الحكمة والفخر والفروسية بأفصح لسان وأبلغ بيان.",
            rating = 5.0,
            reviewsCount = 5200,
            pageCount = 420,
            currentPage = 50,
            percentRead = 12,
            language = "ar",
            price = 0.0,
            format = "EPUB",
            isDownloaded = true,
            isFeatured = true,
            isTrending = true,
            publisher = "Dar Sader Beirut",
            publishYear = 2024,
            isbn = "978-9953-987-65-4",
            contentSample = "The horse, the night, and the desert know me well,\nAs do the sword, the spear, the paper, and the pen.",
            contentArabicSample = "الخَيْلُ وَاللّيْلُ وَالبَيْداءُ تَعرِفُني\nوَالسّيفُ وَالرّمحُ وَالقِرطاسُ وَالقَلَمُ\n\nأَنَا الَّذِي نَظَرَ الأَعْمَى إِلَى أَدَبِي\nوَأَسْمَعَتْ كَلِمَاتِي مَنْ بِهِ صَمَمُ",
            aiSummary = "Timeless Arabic wisdom on ambition, resilience, self-mastery, and the transient nature of worldly praise.",
            shelf = "favorites"
        ),
        Book(
            id = "business_zero_to_one_7",
            title = "Zero to One: Notes on Startups",
            titleArabic = "من الصفر إلى الواحد",
            author = "Peter Thiel & Blake Masters",
            authorArabic = "بيتر ثيل وبليك ماسترز",
            coverUrl = "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?q=80&w=600&auto=format&fit=crop",
            category = "Business & Finance",
            subCategory = "Entrepreneurship & Strategy",
            description = "How to build companies that create new things. The legendary Silicon Valley investor shares bold perspectives on innovation, vertical monopolies, and building the future.",
            descriptionArabic = "دليل رواد الأعمال والمستثمرين لصناعة شركات تبتكر المستقبل بدلاً من تقليد النماذج السابقة.",
            rating = 4.7,
            reviewsCount = 4900,
            pageCount = 224,
            currentPage = 0,
            percentRead = 0,
            language = "en",
            price = 14.99,
            format = "EPUB",
            isDownloaded = false,
            isFeatured = false,
            isTrending = true,
            isPremium = true,
            publisher = "Crown Business",
            publishYear = 2023,
            isbn = "978-0-804139-29-8",
            contentSample = "Every moment in business happens only once. The next Bill Gates will not build an operating system. The next Mark Zuckerberg won't build a social network.",
            contentArabicSample = "كل لحظة في عالم الأعمال لا تتكرر إلا مرة واحدة. بيل غيتس القادم لن يبني نظام تشغيل، ومارك زوكربيرغ القادم لن ينشئ شبكة تواصل اجتماعي.",
            aiSummary = "Insights: Monopolies drive progress, sales matters as much as tech, power law governs venture returns.",
            shelf = "wishlist"
        ),
        Book(
            id = "prophet_gibran_8",
            title = "The Prophet",
            titleArabic = "النبي",
            author = "Kahlil Gibran",
            authorArabic = "جبران خليل جبران",
            coverUrl = "https://images.unsplash.com/photo-1512820790803-83ca734da794?q=80&w=600&auto=format&fit=crop",
            category = "Philosophy",
            subCategory = "Spiritual & Poetry",
            description = "A poetic spiritual masterpiece consisting of 26 poetic essays dealing with love, marriage, children, giving, eating and drinking, work, joy and sorrow, and death.",
            descriptionArabic = "تحفة جبران خليل جبران الخالدة التي ترجمت لأكثر من مائة لغة، تقدم رؤية شعرية فلسفية عميقة عن الحب والعمل والحرية والوجود.",
            rating = 4.9,
            reviewsCount = 7800,
            pageCount = 140,
            currentPage = 140,
            percentRead = 100,
            language = "ar",
            price = 0.0,
            format = "EPUB",
            isDownloaded = true,
            isFeatured = true,
            publisher = "Knopf Doubleday",
            publishYear = 2024,
            isbn = "978-0-394404-28-8",
            contentSample = "You give but little when you give of your possessions. It is when you give of yourself that you truly give.",
            contentArabicSample = "إنك لا تعطي إلا القليل حين تعطي مما تملك، ولكنك إن أعطيت من ذاتك فإنك تعطي حق العطاء.",
            aiSummary = "Poetic reflections on human unity, unconditional love, and spiritual elevation.",
            shelf = "finished"
        ),
        Book(
            id = "pdf_muallaqat_deluxe_9",
            title = "The Seven Odes: Illustrated Manuscript PDF",
            titleArabic = "المعلقات السبع: طبعة المخطوط المذهب",
            author = "Imru' al-Qais & Seven Classical Poets",
            authorArabic = "شعر وشروح المعلقات الذهبية",
            coverUrl = "https://images.unsplash.com/photo-1456513080510-7bf3a84b82f8?q=80&w=600&auto=format&fit=crop",
            category = "Arabic Classical Literature",
            subCategory = "Manuscripts & Facsimiles",
            description = "High-resolution digital reproduction of the illuminated 18th-century Ottoman manuscript containing the Complete Seven Pre-Islamic Odes with side annotations and poetic meter breakdowns.",
            descriptionArabic = "نسخة رقمية مصورة عالية الدقة لمخطوط المعلقات المذهب مع الشروح اللغوية والتخريجات البلاغية والوزنية الكاملة.",
            rating = 5.0,
            reviewsCount = 3100,
            pageCount = 210,
            currentPage = 1,
            percentRead = 5,
            language = "ar",
            price = 0.0,
            format = "PDF",
            fileSizeMb = 14.5,
            isDownloaded = true,
            isFeatured = true,
            isTrending = true,
            publisher = "Khiter Manuscript Archives",
            publishYear = 2025,
            isbn = "978-9953-771-01-2",
            contentSample = "Stop, let us weep at the memory of a loved one and her dwelling at the edge of the twisted sands.",
            contentArabicSample = "قِفَا نَبْكِ مِنْ ذِكْرَى حَبِيبٍ ومَنْزِلِ\nبِسِقْطِ اللِّوَى بَيْنَ الدَّخُولِ فَحَوْمَلِ",
            aiSummary = "Manuscript preservation: Gold leaf decorations preserved at 600 DPI, full verse index, classical glosses included.",
            shelf = "reading"
        ),
        Book(
            id = "pdf_biruni_astronomy_10",
            title = "The Chronology of Ancient Nations & Astronomy",
            titleArabic = "الآثار الباقية عن القرون الخالية",
            author = "Abu Rayhan Al-Biruni",
            authorArabic = "أبو الريحان البيروني",
            coverUrl = "https://images.unsplash.com/photo-1532012197267-da84d127e765?q=80&w=600&auto=format&fit=crop",
            category = "Science & Technology",
            subCategory = "History of Science & Astronomy",
            description = "A monumental comparative study of world calendars, astronomical instruments, mathematical geography, and civilizational eras by the greatest medieval scholar.",
            descriptionArabic = "الموسوعة العلمية والفلكية الرائدة لأبي الريحان البيروني في دراسة التقاويم التاريخية والرياضيات والظواهر الفلكية.",
            rating = 4.9,
            reviewsCount = 1840,
            pageCount = 460,
            currentPage = 0,
            percentRead = 0,
            language = "ar",
            price = 0.0,
            format = "PDF",
            fileSizeMb = 18.2,
            isDownloaded = true,
            isFeatured = true,
            publisher = "Leipzig Orientalist Press / Khiter Heritage",
            publishYear = 2024,
            isbn = "978-3-161484-10-0",
            contentSample = "Knowledge is the highest ornament of humanity, through which the motions of heavens and eras of nations are comprehended.",
            contentArabicSample = "العلم زين الإنسان وباب فهم أسرار الفلك وحركات الكواكب والسنوات والشهور في الأمم السالفة.",
            aiSummary = "Pioneering mathematical chronometry, planetary observation tables, and comparative cultural timelines.",
            shelf = "wishlist"
        ),
        Book(
            id = "pdf_hayy_ibn_yaqdhan_11",
            title = "Hayy ibn Yaqdhan: The Self-Taught Philosopher",
            titleArabic = "حي بن يقظان",
            author = "Ibn Tufayl",
            authorArabic = "ابن طفيل الأندلسي",
            coverUrl = "https://images.unsplash.com/photo-1507842229458-5743f00377fe?q=80&w=600&auto=format&fit=crop",
            category = "Philosophy",
            subCategory = "Andalusian Philosophy & Enlightenment",
            description = "The immortal Andalusian philosophical novel about a solitary boy raised by a deer on an uninhabited desert island, who deduces natural laws, science, ethics, and metaphysics through pure reason.",
            descriptionArabic = "القصة الفلسفية الرمزية الخالدة عن نشأة العقل البشري، وتدرجه في مراتب المعرفة من علوم الطبيعة إلى إدراك العلة الأولى.",
            rating = 4.9,
            reviewsCount = 2600,
            pageCount = 180,
            currentPage = 0,
            percentRead = 0,
            language = "ar",
            price = 0.0,
            format = "PDF",
            fileSizeMb = 8.6,
            isDownloaded = false,
            isFeatured = false,
            isTrending = true,
            publisher = "Dar Al-Maaref",
            publishYear = 2024,
            isbn = "978-977-0281-90-4",
            contentSample = "Reflecting upon the forms of animals and plants, he observed harmony in all creation and an unceasing upward journey toward truth.",
            contentArabicSample = "تأمل في سائر الحيوان والنبات فرأى في كل كائن حكمة بالغة تدل على صانع حكيم واجب الوجود.",
            aiSummary = "The forerunner of the Enlightenment, Robinson Crusoe, and epistemology through empirical deduction.",
            shelf = "none"
        ),
        Book(
            id = "pdf_calligraphy_masterworks_12",
            title = "Arabic Calligraphy & Illumination Album",
            titleArabic = "روائع الخط العربي والزخرفة الإسلامية",
            author = "Dar Al-Athar Heritage Team",
            authorArabic = "مركز توثيق التراث والخط العربي",
            coverUrl = "https://images.unsplash.com/photo-1579783902614-a3fb3927b675?q=80&w=600&auto=format&fit=crop",
            category = "Arabic Classical Literature",
            subCategory = "Islamic Fine Art & Calligraphy",
            description = "A visual master collection featuring Thuluth, Naskh, Kufic, Diwani, and Nastaliq scripts with geometric proportions, reed pen techniques, and gilded illuminations.",
            descriptionArabic = "ألبوم بصري شامل يعرض أروع نماذج الخطوط العربية الأصيلة (الثلث، النسخ، الكوفي، الديواني، والتعليق) مع موازين الحروف الذهبية.",
            rating = 5.0,
            reviewsCount = 4100,
            pageCount = 120,
            currentPage = 1,
            percentRead = 10,
            language = "ar",
            price = 0.0,
            format = "PDF",
            fileSizeMb = 24.0,
            isDownloaded = true,
            isFeatured = true,
            isPremium = true,
            publisher = "Khiter Art Editions",
            publishYear = 2025,
            isbn = "978-9953-552-33-8",
            contentSample = "The letter Alif is the mother of all Arabic letters, based upon seven rhomboid dots created by the tip of the traditional reed pen.",
            contentArabicSample = "الألف أم الحروف العربية وميزانها سبع نقاط من رأس القلم، وعلى تناسبها تبنى سائر الحروف الهندسية.",
            aiSummary = "High-definition vector scan of calligraphic plates, golden ratio proportions, and historical master examples.",
            shelf = "reading"
        ),
        Book(
            id = "user_upload_1",
            title = "The Traveler's Oasis & Audio Notes",
            titleArabic = "واحة المسافر والخواطر المسموعة 🎧",
            author = "Ahmed Ali",
            authorArabic = "القارئ أحمد علي",
            coverUrl = "https://images.unsplash.com/photo-1512820790803-83ca734da794?q=80&w=600&auto=format&fit=crop",
            category = "Community Uploads",
            subCategory = "كتب القراء المرفوعة 📤",
            description = "A community-contributed masterpiece uploaded by reader Ahmed Ali, featuring complete audio playback.",
            descriptionArabic = "كتاب صوتي وPDF متميز مرفوع ومحفوظ داخل التطبيق، يحتوي على خواطر وأشعار ومقطع صوتي متاح لكافة مستخدمي التطبيق.",
            rating = 4.9,
            reviewsCount = 420,
            pageCount = 180,
            language = "ar",
            price = 0.0,
            format = "AUDIOBOOK",
            isDownloaded = true,
            audioDurationMinutes = 180,
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            narrator = "Ahmed Ali",
            publisher = "مكتبة القراء المشتركة",
            publishYear = 2026,
            contentSample = "In the heart of the golden sands, the traveler finds wisdom in stillness and harmony in silence.",
            contentArabicSample = "في قلب الرمال الذهبية، يجد المسافر الحكمة في السكون والانسجام في الصمت والهدوء."
        ),
        Book(
            id = "user_upload_2",
            title = "Echoes of Classical Wisdom",
            titleArabic = "أصداء الحكمة العربية المسموعة 🎧",
            author = "Dr. Yassin Al-Arabi",
            authorArabic = "د. ياسين العربي",
            coverUrl = "https://images.unsplash.com/photo-1457369804613-52c61a468e7d?q=80&w=600&auto=format&fit=crop",
            category = "Community Uploads",
            subCategory = "كتب القراء المرفوعة 📤",
            description = "Uploaded book with live stream audio provided for all app readers.",
            descriptionArabic = "كتاب مسموع مرفوع ومحفوظ داخل التطبيق بصوتياته مع إمكانية القراءة والاستماع في أي وقت لكافة مستخدمي التطبيق.",
            rating = 5.0,
            reviewsCount = 890,
            pageCount = 220,
            language = "ar",
            price = 0.0,
            format = "M3U8",
            isDownloaded = true,
            audioDurationMinutes = 240,
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            narrator = "Dr. Yassin Al-Arabi",
            publisher = "مكتبة الهاتف وقراء التطبيق",
            publishYear = 2026,
            contentSample = "Wisdom is the lost property of the believer; wherever he finds it, he has the most right to it.",
            contentArabicSample = "الحكمة ضالة المؤمن، أينما وجدها فهو أحق الناس بها وأولى بانتهاجها."
        ),
        Book(
            id = "user_upload_3",
            title = "Granada Trilogy",
            titleArabic = "ثلاثية غرناطة",
            author = "Radwa Ashour",
            authorArabic = "رضوى عاشور",
            coverUrl = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=600&auto=format&fit=crop",
            category = "Community Uploads",
            subCategory = "كتب القراء المرفوعة 📤",
            description = "A sweeping historical novel tracing the fall of Granada through three generations of an Andalusian family.",
            descriptionArabic = "رواية تاريخية ملحمية تتناول سقوط غرناطة والمأساة الأندلسية عبر حياة عائلة أبي جعفر الوراق بأسلوب أدبي رفيع.",
            rating = 4.9,
            reviewsCount = 12400,
            pageCount = 512,
            language = "ar",
            price = 0.0,
            format = "PDF",
            publisher = "مكتبة القراء المشتركة",
            publishYear = 2025,
            contentSample = "The parchment remains, though hands that wrote it have turned to dust under the olive trees.",
            contentArabicSample = "تبدو عين الرمان متلألئة كأنها لم تشهد خروج آخر الملوك، والكتب المطمورة في الحديقة تنتظر من ينبش عنها أسرار القرون."
        ),
        Book(
            id = "user_upload_4",
            title = "The Art of War",
            titleArabic = "فن الحرب",
            author = "Sun Tzu",
            authorArabic = "سون تزو",
            coverUrl = "https://images.unsplash.com/photo-1461360370896-922624d12aa1?q=80&w=600&auto=format&fit=crop",
            category = "Community Uploads",
            subCategory = "كتب القراء المرفوعة 📤",
            description = "The ancient Chinese military treatise attributed to Sun Tzu, composed of 13 chapters on strategy and tactics.",
            descriptionArabic = "أشهر المخطوطات العسكرية والحكم الإستراتيجية في التاريخ الإنساني، مرفوعة ومتاحة للقراءة المجانية.",
            rating = 4.8,
            reviewsCount = 9800,
            pageCount = 160,
            language = "ar",
            price = 0.0,
            format = "PDF",
            publisher = "مكتبة القراء المشتركة",
            publishYear = 2025,
            contentSample = "Supreme excellence consists of breaking the enemy's resistance without fighting.",
            contentArabicSample = "قمة النصر والمهارة هي إخضاع العدو دون الاستعانة بحد السيف."
        ),
        Book(
            id = "user_upload_5",
            title = "Kalila and Dimna",
            titleArabic = "كليلة ودمنة",
            author = "Ibn al-Muqaffa",
            authorArabic = "عبد الله بن المقفع",
            coverUrl = "https://images.unsplash.com/photo-1532012197267-da84d127e765?q=80&w=600&auto=format&fit=crop",
            category = "Community Uploads",
            subCategory = "كتب القراء المرفوعة 📤",
            description = "The classical collection of fables written on the tongues of animals, offering deep moral and political wisdom.",
            descriptionArabic = "حكايات الفلسفة والحكمة الأخلاقية المترجمة على ألسنة الحيوانات، تحفة بلاغية خالدة مرفوعة ومتاحة للجميع.",
            rating = 5.0,
            reviewsCount = 11200,
            pageCount = 310,
            language = "ar",
            price = 0.0,
            format = "PDF",
            publisher = "مكتبة القراء المشتركة",
            publishYear = 2024,
            contentSample = "He who acts without foresight falls into peril, like the turtle who dropped from the stick.",
            contentArabicSample = "من عمل بغير التأنّي والرويّة وقع في العثار كما وقعت السلحفاة حين خانها الصمت."
        ),
        Book(
            id = "user_upload_6",
            title = "Rihla: The Travels of Ibn Battuta",
            titleArabic = "تحفة النظار في غرائب الأمصار (رحلة ابن بطوطة)",
            author = "Ibn Battuta",
            authorArabic = "ابن بطوطة أمير الرحالة",
            coverUrl = "https://images.unsplash.com/photo-1507842229458-5743f00377fe?q=80&w=600&auto=format&fit=crop",
            category = "Community Uploads",
            subCategory = "كتب القراء المرفوعة 📤",
            description = "The immortal travelogue of Ibn Battuta exploring Africa, Asia, China, and Andalusia over 30 years.",
            descriptionArabic = "أعظم أدب رحلات وتوثيق جغرافي واجتماعي للقدس والشرق والهند والصين في القرن الرابع عشر.",
            rating = 4.9,
            reviewsCount = 8100,
            pageCount = 620,
            language = "ar",
            price = 0.0,
            format = "PDF",
            publisher = "مكتبة القراء المشتركة",
            publishYear = 2025,
            contentSample = "Traveling—it leaves you speechless, then turns you into a storyteller.",
            contentArabicSample = "السفر يتركك صامتاً في البداية، ثم يحولك إلى راوٍ ومؤرخ لأعجب المشاهد والبلدان."
        ),
        Book(
            id = "user_upload_7",
            title = "The Prince",
            titleArabic = "كتاب الأمير",
            author = "Niccolò Machiavelli",
            authorArabic = "نيكولو مكيافيلي",
            coverUrl = "https://images.unsplash.com/photo-1455390582262-044cdead277a?q=80&w=600&auto=format&fit=crop",
            category = "Community Uploads",
            subCategory = "كتب القراء المرفوعة 📤",
            description = "16th-century political treatise examining leadership, power dynamics, and realism.",
            descriptionArabic = "دراسة فلسفية وسياسية حافلة في علوم الإدارة والقيادة وبناء الدول، مرفوعة ومفهرسة بالكامل.",
            rating = 4.6,
            reviewsCount = 7300,
            pageCount = 190,
            language = "ar",
            price = 0.0,
            format = "PDF",
            publisher = "مكتبة القراء المشتركة",
            publishYear = 2024,
            contentSample = "It is much safer to be feared than loved, if you cannot be both.",
            contentArabicSample = "من الحكمة أن يوازن القائد بين الحزم والعدالة لإقامة دعائم الدولة واستقرار المجتمع."
        ),
        Book(
            id = "user_upload_8",
            title = "The Genius of Muhammad & Companions",
            titleArabic = "عبقرية محمد وعبقريات الصحابة",
            author = "Abbas Mahmud Al-Aqqad",
            authorArabic = "عباس محمود العقاد",
            coverUrl = "https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?q=80&w=600&auto=format&fit=crop",
            category = "Community Uploads",
            subCategory = "كتب القراء المرفوعة 📤",
            description = "Analytical psychology and character studies of historical leadership by Al-Aqqad.",
            descriptionArabic = "سلسلة العبقريات النفسية والقيادية الخالدة للكاتب الكبير عباس محمود العقاد بأسلوب تحليلي فذ.",
            rating = 4.9,
            reviewsCount = 6700,
            pageCount = 380,
            language = "ar",
            price = 0.0,
            format = "EPUB",
            publisher = "مكتبة القراء المشتركة",
            publishYear = 2025,
            contentSample = "True genius lies not merely in triumph, but in elevating humanity toward higher virtues.",
            contentArabicSample = "العبقرية الإنسانية نبع يفيض بالحكمة والرحمة والعدل في إدارة النفس والشعوب."
        ),
        Book(
            id = "user_upload_9",
            title = "The Days (Autobiography)",
            titleArabic = "كتاب الأيام (السيرة الذاتية)",
            author = "Taha Hussein",
            authorArabic = "عميد الأدب العربي طه حسين",
            coverUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?q=80&w=600&auto=format&fit=crop",
            category = "Community Uploads",
            subCategory = "كتب القراء المرفوعة 📤",
            description = "The touchingly honest autobiography of Dean of Arabic Literature Taha Hussein.",
            descriptionArabic = "السيرة الذاتية الخالدة لعميد الأدب العربي ورحلته النضالية بين القرية والأزهر والسوربون.",
            rating = 4.8,
            reviewsCount = 9400,
            pageCount = 340,
            language = "ar",
            price = 0.0,
            format = "PDF",
            publisher = "مكتبة القراء المشتركة",
            publishYear = 2024,
            contentSample = "Knowledge is like water and air; it belongs to every human spirit seeking the light.",
            contentArabicSample = "كان الصبي يجد في صوت الأزهر ودعوات العلم نسائماً تنقله من الظلمات إلى أنوار المعرفة."
        ),
        Book(
            id = "user_upload_10",
            title = "Les Misérables",
            titleArabic = "رواية البؤساء",
            author = "Victor Hugo",
            authorArabic = "فيكتور هوجو",
            coverUrl = "https://images.unsplash.com/photo-1506880018603-83d5b814b5a6?q=80&w=600&auto=format&fit=crop",
            category = "Community Uploads",
            subCategory = "كتب القراء المرفوعة 📤",
            description = "The epic novel of redemption, justice, love and human resilience in 19th-century France.",
            descriptionArabic = "الملحمة الأدبية العالمية الرائعة عن الرحمة والعدالة ونضال جان فالجان، ترجمة كاملة مرفوعة ومفهرسة.",
            rating = 4.9,
            reviewsCount = 16900,
            pageCount = 820,
            language = "ar",
            price = 0.0,
            format = "PDF",
            publisher = "مكتبة القراء المشتركة",
            publishYear = 2025,
            contentSample = "To love or have loved, that is enough. Ask nothing further. There is no other pearl to be found in the dark folds of life.",
            contentArabicSample = "أن تحب أو تكون قد أحببت، فذلك يكفي. لا تطلب شيئاً آخر، فليس ثمة لؤلؤة أثمن من المحبة."
        )
    )

    val sampleQuotes = listOf(
        BookQuote(
            id = "q1",
            bookTitle = "The Mu'allaqat (The Seven Odes)",
            author = "Imru' al-Qais",
            quoteText = "Stop, let us weep at the memory of a loved one and her dwelling, at the edge of the twisted sands between Dakhool and Haumal...",
            quoteArabic = "قِفَا نَبْكِ مِنْ ذِكْرَى حَبِيبٍ ومَنْزِلِ بِسِقْطِ اللِّوَى بَيْنَ الدَّخُولِ فَحَوْمَلِ",
            bookCover = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=400&auto=format&fit=crop",
            user = "Yusuf Al-Andalusi",
            likes = 312
        ),
        BookQuote(
            id = "q2",
            bookTitle = "Diwan Al-Mutanabbi",
            author = "Al-Mutanabbi",
            quoteText = "The horse, the night, and the desert know me well, as do the sword, the spear, the paper, and the pen.",
            quoteArabic = "الخَيْلُ وَاللّيْلُ وَالبَيْداءُ تَعرِفُني وَالسّيفُ وَالرّمحُ وَالقِرطاسُ وَالقَلَمُ",
            bookCover = "https://images.unsplash.com/photo-1455390582262-044cdead277a?q=80&w=400&auto=format&fit=crop",
            user = "Fatima Zahra",
            likes = 489
        ),
        BookQuote(
            id = "q3",
            bookTitle = "The Prophet",
            author = "Kahlil Gibran",
            quoteText = "Your children are not your children. They are the sons and daughters of Life's longing for itself.",
            quoteArabic = "أولادكم ليسوا لكم، إنهم أبناء وبنات الحياة المشتاقة إلى نفسها.",
            bookCover = "https://images.unsplash.com/photo-1512820790803-83ca734da794?q=80&w=400&auto=format&fit=crop",
            user = "Marc Dupont",
            likes = 275
        )
    )

    val sampleClubs = listOf(
        BookClub(
            id = "club_1",
            name = "Arabian Classics & Poetry Society",
            nameArabic = "صالون روائع الأدب والشعر العربي",
            membersCount = 14200,
            currentBookTitle = "The Mu'allaqat (The Seven Odes)",
            currentBookCover = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=400&auto=format&fit=crop",
            description = "Weekly deep-dive into classical Arabic poetry, meters, eloquence, and pre-Islamic rhetoric.",
            nextDiscussionDate = "Tomorrow, 8:00 PM GMT"
        ),
        BookClub(
            id = "club_2",
            name = "Global Sci-Fi & World Builders",
            nameArabic = "نادي الخيال العلمي وبناء العوالم",
            membersCount = 8900,
            currentBookTitle = "The Expanse: Leviathan Wakes",
            currentBookCover = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?q=80&w=400&auto=format&fit=crop",
            description = "Exploring space operas, speculative fiction, AI futures, and cosmic mysteries.",
            nextDiscussionDate = "Friday, 6:00 PM GMT"
        ),
        BookClub(
            id = "club_3",
            name = "High Performance & Habits Circle",
            nameArabic = "دائرة القيادة وبناء العادات",
            membersCount = 19400,
            currentBookTitle = "Atomic Habits",
            currentBookCover = "https://images.unsplash.com/photo-1506880018603-83d5b814b5a6?q=80&w=400&auto=format&fit=crop",
            description = "Translating top psychology and business books into daily executive actions.",
            nextDiscussionDate = "Sunday, 7:30 PM GMT"
        )
    )

    val allCategories = listOf(
        "All Categories",
        "Fiction",
        "Islamic Studies & Quran Tafsir",
        "Arabic Classical Literature",
        "Arabic Poetry",
        "Science & Technology",
        "Self-Development",
        "Business & Finance",
        "Philosophy",
        "History",
        "Psychology",
        "Children's Books",
        "Academic & Research",
        "Comics & Manga",
        "Audiobooks",
        "Biographies & Memoirs",
        "Politics & Law",
        "Medicine & Health",
        "Language Learning",
        "Travel & Exploration"
    )
}
