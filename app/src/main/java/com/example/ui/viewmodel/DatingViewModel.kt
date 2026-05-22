package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.CandidateProfile
import com.example.data.database.CoinTransaction
import com.example.data.database.Message
import com.example.data.database.UserProfile
import com.example.data.repository.DatingRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface AppScreen {
    object Home : AppScreen
    object ChatsList : AppScreen
    object Verification : AppScreen
    object Wallet : AppScreen
    data class ChatRoom(val candidateId: Int) : AppScreen
}

class DatingViewModel(private val repository: DatingRepository) : ViewModel() {

    // Current screen navigation state
    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // Filter states
    private val _selectedCity = MutableStateFlow("Todas")
    val selectedCity: StateFlow<String> = _selectedCity.asStateFlow()

    private val _selectedHobby = MutableStateFlow("Todos")
    val selectedHobby: StateFlow<String> = _selectedHobby.asStateFlow()

    // Master user profile and candidates
    val userProfile: StateFlow<UserProfile?> = repository.userProfileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allCandidates: StateFlow<List<CandidateProfile>> = repository.allCandidatesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered candidates exposed to UI
    val filteredCandidates: StateFlow<List<CandidateProfile>> = combine(
        repository.allCandidatesFlow, _selectedCity, _selectedHobby
    ) { candidates, city, hobby ->
        candidates.filter { candidate ->
            val matchCity = city == "Todas" || candidate.city == city
            val matchHobby = hobby == "Todos" || candidate.hobbies.contains(hobby, ignoreCase = true)
            matchCity && matchHobby
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All chat logs in DB
    val transactionHistory: StateFlow<List<CoinTransaction>> = repository.coinTransactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active chatbot target messages state
    private val _activeChatCandidateId = MutableStateFlow<Int?>(null)
    
    val activeChatMessages: StateFlow<List<Message>> = _activeChatCandidateId
        .flatMapLatest { id ->
            if (id != null) repository.getMessagesForCandidateFlow(id)
            else flowOf(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeCandidate: StateFlow<CandidateProfile?> = _activeChatCandidateId
        .flatMapLatest { id ->
            if (id != null) repository.getCandidateFlow(id)
            else flowOf(null)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Chat listing: Candidates with whom the user has active conversation (has messages)
    // We can fetch from repository message DAO but to keep it live we'll combine with messages
    private val _allMessages = MutableStateFlow<List<Message>>(emptyList())

    init {
        // Initialize the DB
        viewModelScope.launch {
            repository.initializeDataIfEmpty()
        }
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
        if (screen is AppScreen.ChatRoom) {
            _activeChatCandidateId.value = screen.candidateId
        } else {
            _activeChatCandidateId.value = null
        }
    }

    fun selectCity(city: String) {
        _selectedCity.value = city
    }

    fun selectHobby(hobby: String) {
        _selectedHobby.value = hobby
    }

    fun toggleFavorite(candidateId: Int, isFav: Boolean) {
        viewModelScope.launch {
            repository.updateCandidateFavorite(candidateId, isFav)
        }
    }

    fun saveProfile(name: String, city: String, hobbies: String, userPhoto: String?) {
        viewModelScope.launch {
            repository.saveUserProfile(name, city, hobbies, userPhoto)
        }
    }

    // PIX Drexcoin Purchase Simulation
    private val _isPurchasing = MutableStateFlow(false)
    val isPurchasing: StateFlow<Boolean> = _isPurchasing.asStateFlow()

    fun simulatePixPurchase(amount: Int, onComplete: () -> Unit) {
        viewModelScope.launch {
            _isPurchasing.value = true
            // brief artificial payment verification wait
            kotlinx.coroutines.delay(1500)
            repository.buyDrexcoins(amount)
            _isPurchasing.value = false
            onComplete()
        }
    }

    // Verification Upload Simulation
    private val _isVerifying = MutableStateFlow(false)
    val isVerifying: StateFlow<Boolean> = _isVerifying.asStateFlow()

    fun simulateProfileVerification(selfiePath: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            _isVerifying.value = true
            kotlinx.coroutines.delay(2000)
            repository.processVerification(selfiePath)
            _isVerifying.value = false
            onComplete()
        }
    }

    // Messages interactions
    private val _isSendingMessage = MutableStateFlow(false)
    val isSendingMessage: StateFlow<Boolean> = _isSendingMessage.asStateFlow()

    fun sendChatMessage(candidateId: Int, text: String, onNoCoins: () -> Unit) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            _isSendingMessage.value = true
            val success = repository.sendMessage(candidateId, text)
            if (!success) {
                onNoCoins()
            }
            _isSendingMessage.value = false
        }
    }

    fun clearChat(candidateId: Int) {
        viewModelScope.launch {
            repository.clearMessages(candidateId)
        }
    }
}

class DatingViewModelFactory(private val repository: DatingRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DatingViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DatingViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
