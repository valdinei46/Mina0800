package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.CoinTransaction
import com.example.ui.viewmodel.DatingViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WalletScreen(
    viewModel: DatingViewModel,
    modifier: Modifier = Modifier
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val transactions by viewModel.transactionHistory.collectAsState()
    val isPurchasing by viewModel.isPurchasing.collectAsState()
    val context = LocalContext.current

    // Checkout UI states
    var selectedPackCoins by remember { mutableStateOf<Int?>(null) }
    var selectedPackPrice by remember { mutableStateOf<String?>(null) }
    var showingReceiptAnimation by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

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
                imageVector = Icons.Default.AccountBalanceWallet,
                contentDescription = "Carteira de Drexcoins",
                tint = Color(0xFFFFB300),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Carteira Drexcoin",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
        }

        Text(
            text = "Gerencie seus Drexcoins (DXC) para continuar enviando mensagens para as garotas de Manaus ou Boa Vista.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 1. Sleek Wallet Balance Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(16.dp))
                .testTag("wallet_balance_card"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF232526), Color(0xFF414345))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SEU SALDO ATUAL",
                            color = Color.White.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        DrexcoinCoin(size = 28.dp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${userProfile?.drexcoins ?: 0} DXC",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 32.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "1 DXC equivale a 1 moeda de interações no Mina 0800",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 10.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 2. Checkout or Pack Listing Row
        AnimatedContent(
            targetState = selectedPackCoins,
            transitionSpec = {
                slideInVertically { height -> height } + fadeIn() togetherWith
                        slideOutVertically { height -> -height } + fadeOut()
            },
            label = "checkoutFlow"
        ) { packCoins ->
            if (packCoins != null) {
                // Checkout payment state showing PIX details
                CheckoutPixLayout(
                    coins = packCoins,
                    price = selectedPackPrice ?: "R$ 5,00",
                    isPurchasing = isPurchasing,
                    onCancel = {
                        selectedPackCoins = null
                        selectedPackPrice = null
                    },
                    onConfirm = {
                        viewModel.simulatePixPurchase(packCoins) {
                            selectedPackCoins = null
                            selectedPackPrice = null
                            showingReceiptAnimation = true
                        }
                    }
                )
            } else {
                // List of packages to buy
                Column {
                    Text(
                        text = "Adquirir Moedas Drexcoin via PIX",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "O pagamento é processado instantaneamente de forma segura.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CoinPackCard(
                            coins = 50,
                            bonus = null,
                            price = "R$ 5,00",
                            modifier = Modifier.weight(1f),
                            onSelect = {
                                selectedPackCoins = 50
                                selectedPackPrice = "R$ 5,00"
                            }
                        )

                        CoinPackCard(
                            coins = 120,
                            bonus = "+20 Grátis",
                            price = "R$ 10,00",
                            modifier = Modifier.weight(1f),
                            onSelect = {
                                selectedPackCoins = 120
                                selectedPackPrice = "R$ 10,00"
                            }
                        )

                        CoinPackCard(
                            coins = 300,
                            bonus = "+100 Grátis",
                            price = "R$ 20,00",
                            modifier = Modifier.weight(1f),
                            onSelect = {
                                selectedPackCoins = 300
                                selectedPackPrice = "R$ 20,00"
                            }
                        )
                    }
                }
            }
        }

        // Dynamic successful deposit notification
        LaunchedEffect(showingReceiptAnimation) {
            if (showingReceiptAnimation) {
                delay(3000)
                showingReceiptAnimation = false
            }
        }

        AnimatedVisibility(visible = showingReceiptAnimation) {
            Surface(
                color = Color(0xFF4CAF50),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .shadow(3.dp, RoundedCornerShape(8.dp)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Pagamento PIX Confirmado! Suas Drexcoins foram adicionadas com sucesso! 🎉",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. Transactions List Section
        Text(
            text = "Histórico de Transações",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Ainda não há transações registradas.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    fontSize = 12.sp
                )
            }
        } else {
            // Direct vertical stacking instead of nested LazyColumn to ensure zero layout exceptions
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                transactions.forEach { trans ->
                    TransactionHistoryRow(transaction = trans)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun CoinPackCard(
    coins: Int,
    bonus: String?,
    price: String,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit
) {
    Card(
        modifier = modifier
            .height(140.dp)
            .clickable { onSelect() }
            .shadow(2.dp, RoundedCornerShape(12.dp))
            .testTag("coin_pack_$coins"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                DrexcoinCoin(size = 24.dp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$coins DXC",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (bonus != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = bonus,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = Color(0xFF4CAF50),
                        modifier = Modifier
                            .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }

            Button(
                onClick = onSelect,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFB300)
                ),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
            ) {
                Text(price, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

// Checkout UI Flow showing designated PIX email key
@Composable
fun CheckoutPixLayout(
    coins: Int,
    price: String,
    isPurchasing: Boolean,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    val context = LocalContext.current
    val pixEmailKey = "ney22@gmail.com"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .testTag("checkout_pix_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Pack Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🔐 PAGAMENTO SEGURO VIA PIX",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onCancel, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Cancelar")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Comprar $coins Drexcoins por apenas $price",
                fontWeight = FontWeight.Black,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Instructions Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = "Instruções do PIX:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.Black
                    )
                    Text(
                        text = "1. Faça a transferência do valor de $price no aplicativo do seu banco.",
                        fontSize = 11.sp,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Chave PIX E-mail:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.Black
                    )
                    
                    // Copy Email Box
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF3F3F3), RoundedCornerShape(6.dp))
                            .clickable {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Chave PIX", pixEmailKey)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Chave PIX Copiada!", Toast.LENGTH_SHORT).show()
                            }
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = pixEmailKey,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = Color(0xFFEF5350)
                        )
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copiar chave",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isPurchasing) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = Color(0xFFFFB300))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Aguardando confirmação do PIX...", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Voltar", fontSize = 13.sp)
                    }

                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        ),
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("confirm_pix_payment_button")
                    ) {
                        Text("Confirmar PIX Pago", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// Transaction item row representation
@Composable
fun TransactionHistoryRow(transaction: CoinTransaction) {
    val formatter = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val dateString = formatter.format(Date(transaction.timestamp))

    val isCredit = transaction.amount > 0
    val iconColor = if (isCredit) Color(0xFF4CAF50) else Color(0xFFF44336)
    val indicatorIcon = if (isCredit) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(iconColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = indicatorIcon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.description,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$dateString - ${transaction.type}",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            Text(
                text = if (isCredit) "+${transaction.amount} DXC" else "${transaction.amount} DXC",
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = iconColor
            )
        }
    }
}
