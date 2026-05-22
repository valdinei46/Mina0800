package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.database.DatingDatabase
import com.example.data.repository.DatingRepository
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.DatingViewModel
import com.example.ui.viewmodel.DatingViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge-to-Edge System Bars color config
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val context = LocalContext.current
                
                // Initialize Room components locally
                val database = remember { DatingDatabase.getDatabase(context) }
                val repository = remember { DatingRepository(database) }
                
                val datingViewModelFactory = remember { DatingViewModelFactory(repository) }
                val datingViewModel: DatingViewModel = viewModel(factory = datingViewModelFactory)

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppScaffold(viewModel = datingViewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold(viewModel: DatingViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    Scaffold(
        topBar = {
            // Elegant application banner showing title branding & currency status
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFFFF2A54), Color(0xFFFF6B6B))
                                    ),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(6.dp))
                        
                        Text(
                            text = "Mina 0800",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            letterSpacing = 0.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    // Right actions: displays glowing real-time balance
                    userProfile?.let {
                        DrexcoinBalanceBadge(
                            balance = it.drexcoins,
                            onClick = { viewModel.navigateTo(AppScreen.Wallet) }
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.testTag("app_top_bar")
            )
        },
        bottomBar = {
            // Mandated custom M3 Navigation Bar with correct safe system insets
            NavigationBar(
                modifier = Modifier
                    .navigationBarsPadding() // Mandated spacer to prevent navigation bar overlaps
                    .testTag("app_navigation_bar"),
                tonalElevation = 8.dp
            ) {
                // Explorar (Home Feed)
                NavigationBarItem(
                    selected = currentScreen is AppScreen.Home,
                    onClick = { viewModel.navigateTo(AppScreen.Home) },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Descobrir") },
                    label = { Text("Mural") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFFF2A54)
                    ),
                    modifier = Modifier.testTag("nav_home")
                )

                // Conversas list
                NavigationBarItem(
                    selected = currentScreen is AppScreen.ChatsList || currentScreen is AppScreen.ChatRoom,
                    onClick = { viewModel.navigateTo(AppScreen.ChatsList) },
                    icon = { Icon(Icons.Default.Forum, contentDescription = "Conversas") },
                    label = { Text("Chats") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("nav_chats")
                )

                // Verificação / Perfil
                NavigationBarItem(
                    selected = currentScreen is AppScreen.Verification,
                    onClick = { viewModel.navigateTo(AppScreen.Verification) },
                    icon = { Icon(Icons.Default.VerifiedUser, contentDescription = "Verificar") },
                    label = { Text("Verificar") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF0D94F6)
                    ),
                    modifier = Modifier.testTag("nav_verify")
                )

                // Wallet / Drexcoin Packs
                NavigationBarItem(
                    selected = currentScreen is AppScreen.Wallet,
                    onClick = { viewModel.navigateTo(AppScreen.Wallet) },
                    icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Carteira") },
                    label = { Text("Carteira") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFFFD700)
                    ),
                    modifier = Modifier.testTag("nav_wallet")
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing // Safe drawing context to prevent camera notch cuts
    ) { innerPadding ->
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Transition container for seamless views switching
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(120))
                },
                label = "screennavigation",
                modifier = Modifier.fillMaxSize()
            ) { screen ->
                when (screen) {
                    is AppScreen.Home -> {
                        HomeScreen(viewModel = viewModel)
                    }
                    is AppScreen.ChatsList -> {
                        ChatsScreen(viewModel = viewModel)
                    }
                    is AppScreen.ChatRoom -> {
                        ChatsScreen(viewModel = viewModel)
                    }
                    is AppScreen.Verification -> {
                        VerificationScreen(viewModel = viewModel)
                    }
                    is AppScreen.Wallet -> {
                        WalletScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
