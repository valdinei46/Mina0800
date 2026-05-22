package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.DatingViewModel

@Composable
fun VerificationScreen(
    viewModel: DatingViewModel,
    modifier: Modifier = Modifier
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val isVerifying by viewModel.isVerifying.collectAsState()
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    // Form states
    var nameState by remember { mutableStateOf("") }
    var cityState by remember { mutableStateOf("") }
    var hobbiesState by remember { mutableStateOf("") }
    var showingSuccessBanner by remember { mutableStateOf(false) }

    // Sync form with db profile
    LaunchedEffect(userProfile) {
        userProfile?.let {
            nameState = it.name
            cityState = it.city
            hobbiesState = it.hobbies
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Title Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.VerifiedUser,
                contentDescription = "Verificar Perfil",
                tint = Color(0xFF0D94F6),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Perfil & Verificação",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
        }

        Text(
            text = "Personalize sua identidade e ganhe o selo azul de verificação real para destravar mais papo!",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 1. Verification Status Banner
        if (userProfile?.verified == true) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                color = Color(0xFFE3F2FD),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFF0D94F6), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified Icon",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Parabéns! Conta Verificada",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Color(0xFF0D5D9E)
                        )
                        Text(
                            text = "Você recebeu selo de confiança real e um bônus de +50 Drexcoins para conversar!",
                            fontSize = 12.sp,
                            color = Color(0xFF0D5D9E).copy(alpha = 0.85f)
                        )
                    }
                }
            }
        } else {
            // Unverified explanation and simulation trigger
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .shadow(3.dp, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🚀 Ganhe +50 Drexcoins Grátis!",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0D94F6),
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Para evitar perfis falsos nas cidades de Boa Vista e Manaus, exigimos uma selfie de verificação rápida. Ao concluir, seu perfil ganha o selo oficial e bônus na carteira!",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isVerifying) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = Color(0xFF0D94F6))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Analisando foco e nitidez da selfie simulada...",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        // Simulated Upload Action Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    viewModel.simulateProfileVerification(
                                        selfiePath = "/simulated/selfies/user_selfie.jpg",
                                        onComplete = {
                                            showingSuccessBanner = true
                                        }
                                    )
                                }
                                .testTag("upload_verification_selfie_box"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Câmera selfie",
                                    tint = Color(0xFF0D94F6),
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Toque para Simular Upload de Selfie",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF0D94F6)
                                )
                                Text(
                                    text = "Tire uma foto sorrindo para validar",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Animated verification completion toast banner
        AnimatedVisibility(visible = showingSuccessBanner) {
            Surface(
                color = Color(0xFF4CAF50),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Verificação efetuada! Selo azul concedido e +50 Drexcoin adicionados à sua carteira! 🎉",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        // 2. Personal Information Settings Fields
        Text(
            text = "Informações do Seu Perfil",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Name
        OutlinedTextField(
            value = nameState,
            onValueChange = { nameState = it },
            label = { Text("Nome Completo") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("profile_name_input"),
            shape = RoundedCornerShape(10.dp),
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
        )

        // Local Selection City
        val cities = listOf("Boa Vista - RR", "Manaus - AM")
        Text(
            text = "Sua Cidade (Mina 0800 opera apenas nas seguintes regiões):",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            cities.forEach { cityOption ->
                val isSelected = cityState == cityOption
                Button(
                    onClick = { cityState = cityOption },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .testTag("select_profile_city_$cityOption")
                ) {
                    Text(cityOption, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Hobbies
        OutlinedTextField(
            value = hobbiesState,
            onValueChange = { hobbiesState = it },
            label = { Text("Hobbies Favoritos (separados por vírgula)") },
            placeholder = { Text("Ex: Games, Academia, Culinária") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("profile_hobbies_input"),
            shape = RoundedCornerShape(10.dp),
            leadingIcon = { Icon(Icons.Default.LocalActivity, contentDescription = null) }
        )

        // Photo Upload Simulation
        Text(
            text = "Foto de Exibição",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Stylized profile photo circle
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(Color.DarkGray, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = Color.LightGray,
                    modifier = Modifier.size(48.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = {
                    viewModel.saveProfile(
                        name = nameState,
                        city = cityState,
                        hobbies = hobbiesState,
                        userPhoto = "/simulated/user_pics/avatar.jpg"
                    )
                },
                modifier = Modifier.testTag("profile_photo_upload_btn")
            ) {
                Text("Simular Upload de Foto", fontSize = 11.sp)
            }
        }

        // Save Button
        Button(
            onClick = {
                viewModel.saveProfile(
                    name = nameState,
                    city = cityState,
                    hobbies = hobbiesState,
                    userPhoto = userProfile?.userPhotoPath
                )
                focusManager.clearFocus()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("profile_save_button"),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(imageVector = Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Salvar Alterações do Perfil", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}
