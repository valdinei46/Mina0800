package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.CandidateProfile
import kotlinx.coroutines.delay

// Beautiful Golden Drexcoin Badge Composable
@Composable
fun DrexcoinCoin(modifier: Modifier = Modifier, size: Dp = 24.dp) {
    val infiniteTransition = rememberInfiniteTransition(label = "coinSpin")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFFFFD700), Color(0xFFFFA500))
                ),
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = size.toPx() / 2f
            // Outer golden ridge
            drawCircle(
                color = Color(0xFFFFDF00),
                radius = center * 0.85f,
                style = Stroke(width = 2.dp.toPx())
            )
        }
        Text(
            text = "D",
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.5f).sp,
            textAlign = TextAlign.Center
        )
    }
}

// Balance Display with glow
@Composable
fun DrexcoinBalanceBadge(balance: Int, onClick: () -> Unit = {}) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .shadow(2.dp, RoundedCornerShape(24.dp))
            .testTag("drexcoin_balance_badge")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DrexcoinCoin(size = 20.dp)
            Column {
                Text(
                    text = "$balance DXC",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Icon(
                imageVector = Icons.Default.AddCircle,
                contentDescription = "Adicionar Drexcoins",
                tint = Color(0xFFFFBF00),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// Gorgeous Profile Vector Generator
// Renders stylized abstract illustrations of beautiful candidates instead of broken/bland placeholders
@Composable
fun StylizedProfileImage(
    name: String,
    modifier: Modifier = Modifier,
    backgroundColorHex: String = "#FF2A54",
    isVerified: Boolean = true,
    size: Dp = 80.dp,
    showBorder: Boolean = true
) {
    val seedColor = Color(android.graphics.Color.parseColor(backgroundColorHex))
    
    Box(
        modifier = modifier
            .size(size)
            .shadow(if (showBorder) 6.dp else 0.dp, CircleShape)
            .then(
                if (showBorder) {
                    Modifier.background(
                        Brush.linearGradient(
                            colors = listOf(seedColor, seedColor.copy(alpha = 0.5f))
                        ),
                        CircleShape
                    ).padding(3.dp)
                } else Modifier
            )
            .background(Color(0xFF1E1E2E), CircleShape)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // Draw artistic abstract female face/portrait inside Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.toPx()
            val height = size.toPx()
            val centerX = width / 2f
            val centerY = height / 2f

            // 1. Background abstract glow or heart-shaped pattern
            drawCircle(
                color = seedColor.copy(alpha = 0.35f),
                radius = width * 0.45f
            )

            // 2. Artistic hair background
            val hairPath = Path().apply {
                moveTo(centerX, centerY - height * 0.4f)
                cubicTo(
                    centerX - width * 0.45f, centerY - height * 0.35f,
                    centerX - width * 0.45f, centerY + height * 0.15f,
                    centerX - width * 0.2f, centerY + height * 0.43f
                )
                lineTo(centerX + width * 0.2f, centerY + height * 0.43f)
                cubicTo(
                    centerX + width * 0.45f, centerY + height * 0.15f,
                    centerX + width * 0.45f, centerY - height * 0.35f,
                    centerX, centerY - height * 0.4f
                )
                close()
            }
            drawPath(
                path = hairPath,
                color = seedColor.copy(alpha = 0.85f)
            )

            // 3. Artistic Face Silhouette
            drawCircle(
                color = Color(0xFFFFD3B6), // Soft skin tone
                radius = width * 0.25f,
                center = androidx.compose.ui.geometry.Offset(centerX, centerY - height * 0.05f)
            )

            // 4. Hair over face / fringe
            val fringePath = Path().apply {
                moveTo(centerX - width * 0.25f, centerY - height * 0.2f)
                quadraticTo(
                    centerX, centerY - height * 0.3f,
                    centerX + width * 0.25f, centerY - height * 0.2f
                )
                quadraticTo(
                    centerX + width * 0.1f, centerY - height * 0.1f,
                    centerX, centerY - height * 0.12f
                )
                quadraticTo(
                    centerX - width * 0.1f, centerY - height * 0.1f,
                    centerX - width * 0.25f, centerY - height * 0.2f
                )
                close()
            }
            drawPath(fringePath, color = seedColor)

            // 5. Closed eyelashes
            val lashLeft = Path().apply {
                moveTo(centerX - width * 0.15f, centerY - height * 0.05f)
                quadraticTo(
                    centerX - width * 0.08f, centerY - height * 0.02f,
                    centerX - width * 0.03f, centerY - height * 0.05f
                )
            }
            drawPath(lashLeft, color = Color(0xFF1F1F2E), style = Stroke(width = 1.5.dp.toPx()))

            val lashRight = Path().apply {
                moveTo(centerX + width * 0.03f, centerY - height * 0.05f)
                quadraticTo(
                    centerX + width * 0.08f, centerY - height * 0.02f,
                    centerX + width * 0.15f, centerY - height * 0.05f
                )
            }
            drawPath(lashRight, color = Color(0xFF1F1F2E), style = Stroke(width = 1.5.dp.toPx()))

            // Rosy cheeks
            drawCircle(
                color = Color(0xFFFF8B94).copy(alpha = 0.6f),
                radius = width * 0.05f,
                center = androidx.compose.ui.geometry.Offset(centerX - width * 0.12f, centerY)
            )
            drawCircle(
                color = Color(0xFFFF8B94).copy(alpha = 0.6f),
                radius = width * 0.05f,
                center = androidx.compose.ui.geometry.Offset(centerX + width * 0.12f, centerY)
            )

            // Golden/pink lips
            val lipsPath = Path().apply {
                moveTo(centerX - width * 0.06f, centerY + height * 0.06f)
                quadraticTo(
                    centerX, centerY + height * 0.1f,
                    centerX + width * 0.06f, centerY + height * 0.06f
                )
                quadraticTo(
                    centerX, centerY + height * 0.04f,
                    centerX - width * 0.06f, centerY + height * 0.06f
                )
                close()
            }
            drawPath(lipsPath, color = Color(0xFFFF2A54))
        }

        // Overlay initials if small
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 6.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Text(
                text = name.split(" ").firstOrNull() ?: "",
                color = Color.White.copy(alpha = 0.75f),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center
            )
        }

        // Verification Badge overlay at bottom right
        if (isVerified) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp),
                contentAlignment = Alignment.TopEnd
            ) {
                Box(
                    modifier = Modifier
                        .size((size.value * 0.28f).dp)
                        .background(Color(0xFF0D94F6), CircleShape)
                        .shadow(1.dp, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Verified",
                        tint = Color.White,
                        modifier = Modifier.fillMaxSize(0.6f)
                    )
                }
            }
        }
    }
}

// Slidable Carousel Banner showing Beautiful Seeded Women
@Composable
fun SlideshowBanner(
    candidates: List<CandidateProfile>,
    onCandidateClick: (Int) -> Unit
) {
    if (candidates.isEmpty()) return

    var currentIndex by remember { mutableStateOf(0) }

    // Auto-scroll logic (switches index every 4.5 seconds for active slides)
    LaunchedEffect(candidates) {
        while (true) {
            delay(4000)
            currentIndex = (currentIndex + 1) % candidates.size
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .testTag("slideshow_banner"),
        shape = RoundedCornerShape(16.dp)
    ) {
        val currentCandidate = candidates[currentIndex]

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF2E1A2F),
                            Color(0xFF1E1E2E)
                        )
                    )
                )
                .clickable { onCandidateClick(currentCandidate.id) }
        ) {
            // Background artistic lights or curves based on current candidate profile
            val candidateColor = Color(android.graphics.Color.parseColor(currentCandidate.colorHex))
            
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = candidateColor.copy(alpha = 0.22f),
                    radius = size.width * 0.65f,
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height * 0.3f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Info Section
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        color = candidateColor.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "❤️ NOVIDADE EM " + currentCandidate.city.uppercase(),
                            color = candidateColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "${currentCandidate.name}, ${currentCandidate.age}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = currentCandidate.bio,
                        maxLines = 2,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.75f),
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Hobbies tags in slider
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        currentCandidate.hobbies.split(",").take(2).forEach { hobby ->
                            AssistChip(
                                onClick = {},
                                label = { Text(hobby.trim(), fontSize = 9.sp, color = Color.White) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = Color.White.copy(alpha = 0.12f)
                                ),
                                border = null,
                                modifier = Modifier.height(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Beautiful Portrait Generator
                StylizedProfileImage(
                    name = currentCandidate.name,
                    backgroundColorHex = currentCandidate.colorHex,
                    isVerified = currentCandidate.isVerified,
                    size = 100.dp,
                    showBorder = true
                )
            }

            // Beautiful page slide indicators at bottom-left
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                candidates.forEachIndexed { idx, _ ->
                    Box(
                        modifier = Modifier
                            .size(if (idx == currentIndex) 16.dp else 6.dp, 6.dp)
                            .background(
                                color = if (idx == currentIndex) candidateColor else Color.Gray,
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}
