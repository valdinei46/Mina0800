package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlin.random.Random

class DatingRepository(private val database: DatingDatabase) {
    private val userProfileDao = database.userProfileDao()
    private val candidateProfileDao = database.candidateProfileDao()
    private val messageDao = database.messageDao()
    private val coinTransactionDao = database.coinTransactionDao()

    val userProfileFlow: Flow<UserProfile?> = userProfileDao.getUserProfileFlow()
    val allCandidatesFlow: Flow<List<CandidateProfile>> = candidateProfileDao.getAllCandidatesFlow()
    val coinTransactionsFlow: Flow<List<CoinTransaction>> = coinTransactionDao.getTransactionsFlow()

    fun getMessagesForCandidateFlow(candidateId: Int): Flow<List<Message>> {
        return messageDao.getMessagesForCandidateFlow(candidateId)
    }

    fun getCandidateFlow(id: Int): Flow<CandidateProfile?> {
        return candidateProfileDao.getCandidateFlow(id)
    }

    suspend fun initializeDataIfEmpty() {
        val count = candidateProfileDao.getCount()
        if (count == 0) {
            val cities = listOf("Boa Vista - RR", "Manaus - AM")
            
            val candidates = listOf(
                CandidateProfile(
                    id = 1,
                    name = "Amanda Silva",
                    age = 22,
                    city = "Boa Vista - RR",
                    hobbies = "Games, Anime, Cinema",
                    bio = "Procurando um duo inteligente para jogar Valorant ou League of Legends aos finais de semana e ir no shopping em Boa Vista de 0800! Haha 😂🎮",
                    colorHex = "#FF2A54" // Pinkish Red
                ),
                CandidateProfile(
                    id = 2,
                    name = "Beatriz Santos",
                    age = 25,
                    city = "Boa Vista - RR",
                    hobbies = "Academia, Culinária, Música",
                    bio = "Focada na saúde e no treino. Amo praticar musculação e preparar minhas próprias receitas fits. Bora dar uma corrida lá no Parque Anauá ou comer algo saudável?",
                    colorHex = "#FF6B6B" // Coral Light
                ),
                CandidateProfile(
                    id = 3,
                    name = "Carol Pinheiro",
                    age = 24,
                    city = "Boa Vista - RR",
                    hobbies = "Literatura, Cinema, Games",
                    bio = "Tranquila, fascinada por ficção científica, cafés charmosos e debates intelectuais sobre o espaço. Buscando conexão real, respeito e boas risadas em Roraima. 📖🍿",
                    colorHex = "#9C27B0" // Deep Purple
                ),
                CandidateProfile(
                    id = 4,
                    name = "Diana Souza",
                    age = 21,
                    city = "Boa Vista - RR",
                    hobbies = "Trilhas, Música, Academia",
                    bio = "Aventureira nata, louca para subir o Monte Roraima e fazer trilhas na Serra do Tepequém. Gosto de tocar violão à beira do rio Branco fone de ouvido sempre. 🎒🎸",
                    colorHex = "#009688" // Teal
                ),
                CandidateProfile(
                    id = 5,
                    name = "Evelyn Costa",
                    age = 23,
                    city = "Manaus - AM",
                    hobbies = "Games, Cinema, Anime",
                    bio = "Gamer assídua, fã de RPG de mesa e maratonar séries geek de suspense. Que tal marcarmos um cinema no Manauara Shopping ou dividirmos uma pizza jogando no Discord? 💻🍕",
                    colorHex = "#2196F3" // Beautiful Blue
                ),
                CandidateProfile(
                    id = 6,
                    name = "Fernanda Melo",
                    age = 26,
                    city = "Manaus - AM",
                    hobbies = "Trilhas, Culinária, Literatura",
                    bio = "Filha da Amazônia, amo a energia da nossa floresta, passeios de barco e trilhas ecológicas no Tarumã. Se souber fazer um tambaqui assado maravilhoso já ganhou pontos!",
                    colorHex = "#FF9800" // Vibrant Orange
                ),
                CandidateProfile(
                    id = 7,
                    name = "Gisele Oliveira",
                    age = 24,
                    city = "Manaus - AM",
                    hobbies = "Anime, Literatura, Música",
                    bio = "Cosplayer nas horas vagas e fã devota da cultura japonesa. Tenho uma coleção linda de mangás e adoro ouvir rock clássico ou lofi. Vamos dividir opiniões sobre mangás? 🌸🦊",
                    colorHex = "#3F51B5" // Indigo Royal
                ),
                CandidateProfile(
                    id = 8,
                    name = "Heloísa Neves",
                    age = 27,
                    city = "Manaus - AM",
                    hobbies = "Academia, Música, Culinária",
                    bio = "Instrutora de zumba e apaixonada por musculação e coreografia. Levo a vida de forma leve, alegre e animadora. Buscando sintonia perfeita com alguém especial! 💃🔥",
                    colorHex = "#E91E63" // Romantic Rose
                )
            )
            candidateProfileDao.insertCandidates(candidates)
        }

        val existingUser = userProfileDao.getUserProfileDirect()
        if (existingUser == null) {
            val defaultUser = UserProfile(
                id = 1,
                name = "Julio Neves",
                city = "Manaus - AM",
                hobbies = "Games, Academia",
                drexcoins = 500, // Starts with a generous 500 coins
                verified = false
            )
            userProfileDao.insertOrUpdateUserProfile(defaultUser)
            
            // Welcome Transaction
            coinTransactionDao.insertTransaction(
                CoinTransaction(
                    amount = 500,
                    type = "Bônus",
                    description = "Bônus de boas-vindas do Mina 0800!"
                )
            )
        }
    }

    suspend fun updateCandidateFavorite(candidateId: Int, isFav: Boolean) {
        candidateProfileDao.updateCandidateFavorite(candidateId, isFav)
    }

    suspend fun saveUserProfile(name: String, city: String, hobbies: String, userPhoto: String?) {
        val currentProfile = userProfileDao.getUserProfileDirect() ?: UserProfile()
        userProfileDao.insertOrUpdateUserProfile(
            currentProfile.copy(
                name = name,
                city = city,
                hobbies = hobbies,
                userPhotoPath = userPhoto
            )
        )
    }

    suspend fun processVerification(selfiePath: String) {
        userProfileDao.updateVerification(verified = true, selfiePath = selfiePath)
        // Give 50 Drexcoin bonus for verified profiles!
        val currentProfile = userProfileDao.getUserProfileDirect()
        val newBalance = (currentProfile?.drexcoins ?: 0) + 50
        userProfileDao.updateDrexcoinBalance(newBalance)
        coinTransactionDao.insertTransaction(
            CoinTransaction(
                amount = 50,
                type = "Bônus",
                description = "Bônus de Perfil Verificado! Parabéns!"
            )
        )
    }

    suspend fun buyDrexcoins(amount: Int): Boolean {
        if (amount <= 0) return false
        val currentProfile = userProfileDao.getUserProfileDirect() ?: return false
        val newBalance = currentProfile.drexcoins + amount
        userProfileDao.updateDrexcoinBalance(newBalance)
        coinTransactionDao.insertTransaction(
            CoinTransaction(
                amount = amount,
                type = "PIX Compra",
                description = "Adquirido via PIX (ney22@gmail.com)"
            )
        )
        return true
    }

    suspend fun clearMessages(candidateId: Int) {
        messageDao.clearMessagesForCandidate(candidateId)
    }

    suspend fun sendMessage(candidateId: Int, text: String): Boolean {
        val user = userProfileDao.getUserProfileDirect() ?: return false
        if (user.drexcoins < 5) return false // Cost is 5 Drexcoins per message

        // 1. Deduct cost
        val newBalance = user.drexcoins - 5
        userProfileDao.updateDrexcoinBalance(newBalance)
        
        coinTransactionDao.insertTransaction(
            CoinTransaction(
                amount = -5,
                type = "Mensagem",
                description = "Envio de mensagem para chat"
            )
        )

        // 2. Insert user message
        val userMsg = Message(candidateId = candidateId, isUser = true, text = text)
        messageDao.insertMessage(userMsg)

        // 3. Trigger simulated elegant reply from candidate after brief delay
        val candidate = candidateProfileDao.getCandidateFlow(candidateId).firstOrNull() ?: return true
        
        delay(1200) // Aesthetic visual simulation of typing...

        val responseText = generateReplyText(candidate, text)
        val candidateMsg = Message(candidateId = candidateId, isUser = false, text = responseText)
        messageDao.insertMessage(candidateMsg)

        return true
    }

    private fun generateReplyText(candidate: CandidateProfile, userMessage: String): String {
        val normalized = userMessage.lowercase()
        val hasHobbyMatch = candidate.hobbies.split(",").any { hobby ->
            val cleanHobby = hobby.trim().lowercase()
            normalized.contains(cleanHobby)
        }

        val greetings = listOf("Oi!", "Oi, tudo bem?", "Opa!", "Olá!", "Oie!", "Oi oi!")
        val greeting = greetings[Random.nextInt(greetings.size)]

        return when {
            normalized.contains("oi") || normalized.contains("olá") || normalized.contains("tudo bem") || normalized.contains("beleza") -> {
                val intros = listOf(
                    "Fiquei sabendo que a gente combina em hobbies! Meu favorito é ${candidate.hobbies}. E você, o que curte fazer de bom em ${candidate.city}?",
                    "Que bom falar com você! Vi seu perfil e achei super interessante. Também mora em ${candidate.city} né?",
                    "Tudo ótimo por aqui, relaxando um pouco! Amo morar em ${candidate.city} e praticar ${candidate.hobbies.split(",").firstOrNull() ?: "meus hobbies"}. Como está seu dia?",
                    "Oi! 😊 Fico feliz que tenhamos hobbies em comum. O que me diz de me pagar um açaí geladinho ou passeio de 0800 pela cidade? Brincadeira... ou não! 😜"
                )
                "$greeting " + intros[Random.nextInt(intros.size)]
            }
            normalized.contains("casar") || normalized.contains("namoro") || normalized.contains("namorar") || normalized.contains("encontro") || normalized.contains("sair") -> {
                val dates = listOf(
                    "Adorei a iniciativa! Quem sabe a gente não marca algo em ${candidate.city}? Se for pra comer no shopping ou passeio de 0800 eu topo facil! 🌸🍿",
                    "Amo sair! Fazer trilhas me acalma, mas um cineminha ou barzinho de leve também é perfeito. O que você prefere para um primeiro encontro?",
                    "Topo sim! Sou super simples e focada em hobbies reais. Prefiro conexões sinceras do que superficialidade. Quando estiver livre, me avisa!",
                    "Quem sabe? Mas primeiro quero te conhecer melhor! O que você mais gosta de fazer no tempo livre por aqui em ${candidate.city}?"
                )
                dates[Random.nextInt(dates.size)]
            }
            normalized.contains("drex") || normalized.contains("moeda") || normalized.contains("drexcoin") || normalized.contains("pagar") -> {
                "Haha, no Mina 0800 tudo flui por Drexcoin! É nossa moeda oficial para demonstrar real interesse e verificação legítima. É super seguro!"
            }
            normalized.contains("bonita") || normalized.contains("gatinha") || normalized.contains("linda") || normalized.contains("fofa") -> {
                val compliments = listOf(
                    "Obrigada pelo elogio! 😉 Você também tem um olhar bem simpático. Vamos trocar mais papo?",
                    "Ah, que fofo! Você sabe como fazer uma garota sorrir! Qual é o seu maior hobby?",
                    "Fiquei vermelha aqui! 😳 Muito obrigada pelo carinho. Curte bater papo ou prefere marcar de treinar/jogar juntos?",
                    "Nossa, obrigada! Adoro receber elogios sinceros. Me conta, qual o seu plano de final de semana preferido?"
                )
                compliments[Random.nextInt(compliments.size)]
            }
            hasHobbyMatch -> {
                "Nossa, sim! Fico super empolgada em achar alguém em ${candidate.city} que partilha do mesmo interesse! Fazer isso é muito bom, né? Me diz, há quanto tempo você curte isso?"
            }
            else -> {
                val fallbacks = listOf(
                    "Adorei sua mensagem! Me conta, o que você acha das garotas de ${candidate.city} que compartilham do hobby ${candidate.hobbies.split(",").lastOrNull()?.trim()}?",
                    "Entendi! Achei super legal trocar papo sobre isso. O que te deu vontade de vir falar aqui no Mina 0800?",
                    "Que interessante! Aqui em ${candidate.city} às vezes é difícil achar alguém com sintonia real. Sigo em busca!",
                    "Interessante! 😊 Vamos conversar mais? Sabia que amo ${candidate.hobbies}? O seu perfil com certeza chamou minha atenção!"
                )
                fallbacks[Random.nextInt(fallbacks.size)]
            }
        }
    }
}
