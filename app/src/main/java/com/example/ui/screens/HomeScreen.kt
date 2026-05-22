package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.CandidateProfile
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.DatingViewModel

@Composable
fun HomeScreen(
    viewModel: DatingViewModel,
    modifier: Modifier = Modifier
) {
    val candidates by viewModel.allCandidates.collectAsState()
    val filteredCandidates by viewModel.filteredCandidates.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val selectedHobby by viewModel.selectedHobby.collectAsState()

    val citiesList = listOf("Todas", "Boa Vista - RR", "Manaus - AM")
    val hobbiesList = listOf(
        "Todos", "Games", "Anime", "Academia", "Culinária", "Literatura", "Trilhas", "Música", "Cinema"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // 1. Sliding Panel at top
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = "Destaques do Dia",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        SlideshowBanner(
            candidates = candidates.shuffled().take(4),
            onCandidateClick = { candidateId ->
                viewModel.navigateTo(AppScreen.ChatRoom(candidateId))
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 2. City Selector Filter Tabs
        Text(
            text = "Filtrar por Região",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(6.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            citiesList.forEach { city ->
                val isSelected = selectedCity == city
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectCity(city) },
                    label = { Text(city, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("filter_city_$city")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Specific Match Hobbies
        Text(
            text = "Explorar Hobbies Favoritos",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(hobbiesList) { hobby ->
                val isSelected = selectedHobby == hobby
                val hobbyIcon = when (hobby) {
                    "Games" -> Icons.Default.SportsEsports
                    "Anime" -> Icons.Default.Face
                    "Academia" -> Icons.Default.FitnessCenter
                    "Culinária" -> Icons.Default.Restaurant
                    "Literatura" -> Icons.Default.Book
                    "Trilhas" -> Icons.Default.DirectionsRun
                    "Música" -> Icons.Default.MusicNote
                    "Cinema" -> Icons.Default.Movie
                    else -> Icons.Default.LocalActivity
                }
                
                InputChip(
                    selected = isSelected,
                    onClick = { viewModel.selectHobby(hobby) },
                    label = { Text(hobby) },
                    leadingIcon = {
                        Icon(
                            imageVector = hobbyIcon,
                            contentDescription = hobby,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("filter_hobby_$hobby")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grid Content Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pessoas Compatíveis (${filteredCandidates.size})",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 4. Grid of Profiles
        if (filteredCandidates.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = "Nenhuma pessoa encontrada",
                        tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Nenhuma mina ativa com esse filtro.",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Experimente trocar de cidade ou pesquisar outros hobbies!",
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredCandidates, key = { it.id }) { candidate ->
                    CandidateGridItem(
                        candidate = candidate,
                        onFavoriteClick = { isFav ->
                            viewModel.toggleFavorite(candidate.id, isFav)
                        },
                        onClick = {
                            viewModel.navigateTo(AppScreen.ChatRoom(candidate.id))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CandidateGridItem(
    candidate: CandidateProfile,
    onFavoriteClick: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    val themeColor = Color(android.graphics.Color.parseColor(candidate.colorHex))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .testTag("candidate_card_${candidate.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Background Header gradient inside card
            Box(
                modifier = Modifier
                    .fillIsValidHeaderHeight()
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(themeColor.copy(alpha = 0.65f), Color.Transparent)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Outer image container
                Box(
                    modifier = Modifier.size(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    StylizedProfileImage(
                        name = candidate.name,
                        backgroundColorHex = candidate.colorHex,
                        isVerified = candidate.isVerified,
                        size = 72.dp,
                        showBorder = true
                    )
                    
                    // Simple online indicator glowing circle
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .background(Color.White, CircleShape)
                            .padding(2.dp)
                            .align(Alignment.BottomEnd)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF4CAF50), CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Name and Age Row
                Text(
                    text = "${candidate.name.split(" ").firstOrNull() ?: ""}, ${candidate.age}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Location tag
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Cidade",
                        tint = themeColor,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = candidate.city.split("-").firstOrNull()?.trim() ?: "",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Favorite action inside grid cell
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onFavoriteClick(!candidate.isFavorite) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = if (candidate.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (candidate.isFavorite) "Remover favoritados" else "Favoritar",
                            tint = if (candidate.isFavorite) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    
                    // Dynamic primary action: "Chat" Pill
                    Button(
                        onClick = onClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = themeColor
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(26.dp)
                            .testTag("chat_button_${candidate.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text("Papo", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Default.ChatBubble,
                                contentDescription = "Conversar",
                                tint = Color.White,
                                modifier = Modifier.size(8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Custom Modifier helper to define background heights safely
private fun Modifier.fillIsValidHeaderHeight(): Modifier = this.height(48.dp)
