package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class Book(
    @PrimaryKey val id: String,
    val title: String,
    val titleArabic: String = "",
    val author: String,
    val authorArabic: String = "",
    val coverUrl: String,
    val category: String,
    val subCategory: String = "",
    val description: String,
    val descriptionArabic: String = "",
    val rating: Double = 4.8,
    val reviewsCount: Int = 1240,
    val pageCount: Int = 320,
    val currentPage: Int = 0,
    val percentRead: Int = 0,
    val language: String = "en", // "en", "ar", "fr", etc.
    val price: Double = 0.0, // 0.0 for Free
    val format: String = "EPUB", // "EPUB", "PDF", "AUDIOBOOK"
    val isDownloaded: Boolean = false,
    val fileSizeMb: Double = 14.5,
    val isFeatured: Boolean = false,
    val isBestseller: Boolean = false,
    val isTrending: Boolean = false,
    val isPremium: Boolean = false,
    val audioDurationMinutes: Int = 0,
    val audioUrl: String = "",
    val narrator: String = "",
    val publisher: String = "Khiter Publishing",
    val publishYear: Int = 2024,
    val isbn: String = "978-0-123456-78-9",
    val contentSample: String = "",
    val contentArabicSample: String = "",
    val aiSummary: String = "",
    val pdfUrl: String = "",
    val shelf: String = "none", // "reading", "finished", "wishlist", "favorites"
    val lastReadTimestamp: Long = 0L
)

data class BookReview(
    val id: String,
    val userName: String,
    val userAvatar: String,
    val rating: Int,
    val date: String,
    val comment: String,
    val verifiedPurchase: Boolean = true,
    val likesCount: Int = 42
)

data class BookQuote(
    val id: String,
    val bookTitle: String,
    val author: String,
    val quoteText: String,
    val quoteArabic: String = "",
    val bookCover: String,
    val user: String,
    val likes: Int = 184
)

data class ReadingGoal(
    val year: Int = 2026,
    val targetBooks: Int = 25,
    val completedBooks: Int = 14,
    val currentStreakDays: Int = 18,
    val longestStreakDays: Int = 34,
    val totalMinutesRead: Int = 4820,
    val totalPagesRead: Int = 3410,
    val xpPoints: Int = 1850
)

data class UserProfile(
    val id: String = "user_1",
    val name: String = "Ahmed Khiter",
    val email: String = "ahmed.khiter@example.com",
    val avatarUrl: String = "",
    val isPremiumPlus: Boolean = true,
    val preferredLanguage: String = "en",
    val currency: String = "USD",
    val currentProfile: String = "Personal",
    val availableProfiles: List<String> = listOf("Personal", "Work", "Kids Mode")
)

data class BookClub(
    val id: String,
    val name: String,
    val nameArabic: String,
    val membersCount: Int,
    val currentBookTitle: String,
    val currentBookCover: String,
    val description: String,
    val nextDiscussionDate: String
)
