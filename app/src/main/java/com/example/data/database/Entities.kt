package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Usuário",
    val city: String = "Boa Vista - RR",
    val hobbies: String = "Games, Cinema",
    val drexcoins: Int = 500, // Starts with a generous 500 Drexcoin bonus!
    val verified: Boolean = false,
    val verificationSelfiePath: String? = null,
    val userPhotoPath: String? = null
)

@Entity(tableName = "candidate_profile")
data class CandidateProfile(
    @PrimaryKey val id: Int,
    val name: String,
    val age: Int,
    val city: String,
    val hobbies: String, // Comma-separated (e.g. "Games, Anime, Academia")
    val bio: String,
    val isVerified: Boolean = true,
    val colorHex: String, // Background visual placeholder color (e.g. "#FF2A54" or "#FF6B6B")
    val isFavorite: Boolean = false,
    val imageUrl: String = "" // Placeholder if remote URLs are used
)

@Entity(tableName = "chat_message")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val candidateId: Int,
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "coin_transaction")
data class CoinTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Int, // e.g., +100 for buy, -5 for message
    val type: String, // "Bonus", "Mensagem", "PIX Compra"
    val timestamp: Long = System.currentTimeMillis(),
    val description: String
)
