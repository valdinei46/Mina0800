package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileDirect(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUserProfile(profile: UserProfile)

    @Query("UPDATE user_profile SET drexcoins = :balance WHERE id = 1")
    suspend fun updateDrexcoinBalance(balance: Int)

    @Query("UPDATE user_profile SET verified = :verified, verificationSelfiePath = :selfiePath WHERE id = 1")
    suspend fun updateVerification(verified: Boolean, selfiePath: String?)

    @Query("UPDATE user_profile SET userPhotoPath = :photoPath WHERE id = 1")
    suspend fun updateProfilePhoto(photoPath: String?)
}

@Dao
interface CandidateProfileDao {
    @Query("SELECT * FROM candidate_profile ORDER BY id ASC")
    fun getAllCandidatesFlow(): Flow<List<CandidateProfile>>

    @Query("SELECT COUNT(*) FROM candidate_profile")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCandidates(candidates: List<CandidateProfile>)

    @Query("UPDATE candidate_profile SET isFavorite = :isFav WHERE id = :id")
    suspend fun updateCandidateFavorite(id: Int, isFav: Boolean)

    @Query("SELECT * FROM candidate_profile WHERE id = :id LIMIT 1")
    fun getCandidateFlow(id: Int): Flow<CandidateProfile?>
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM chat_message WHERE candidateId = :candidateId ORDER BY timestamp ASC")
    fun getMessagesForCandidateFlow(candidateId: Int): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)

    @Query("DELETE FROM chat_message WHERE candidateId = :candidateId")
    suspend fun clearMessagesForCandidate(candidateId: Int)

    @Query("SELECT * FROM chat_message ORDER BY timestamp DESC")
    fun getAllMessagesFlow(): Flow<List<Message>>
}

@Dao
interface CoinTransactionDao {
    @Query("SELECT * FROM coin_transaction ORDER BY timestamp DESC")
    fun getTransactionsFlow(): Flow<List<CoinTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: CoinTransaction)
}
