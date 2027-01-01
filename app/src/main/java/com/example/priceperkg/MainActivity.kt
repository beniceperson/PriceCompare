package com.example.priceperkg

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CompareProductsScreen()
                }
            }
        }
    }
}

@Composable
fun CompareProductsScreen() {
    var price1 by remember { mutableStateOf("") }
    var weight1 by remember { mutableStateOf("") }
    var isGrams1 by remember { mutableStateOf(true) }

    var price2 by remember { mutableStateOf("") }
    var weight2 by remember { mutableStateOf("") }
    var isGrams2 by remember { mutableStateOf(true) }

    val perKg1 = calculatePricePerKg(price1, weight1, isGrams1)
    val perKg2 = calculatePricePerKg(price2, weight2, isGrams2)

    val bothValid = perKg1 > 0 && perKg2 > 0
    val isFirstCheaper = bothValid && perKg1 < perKg2
    val isSecondCheaper = bothValid && perKg2 < perKg1

    val savingsPercent = remember(perKg1, perKg2) {
        if (bothValid && perKg1 != perKg2) {
            val maxPrice = maxOf(perKg1, perKg2)
            val minPrice = minOf(perKg1, perKg2)
            ((maxPrice - minPrice) / maxPrice) * 100.0
        } else {
            0.0
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Сравнение товаров",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        ProductInputCard(
            title = "Товар 1",
            priceInput = price1,
            onPriceChange = { price1 = it },
            weightInput = weight1,
            onWeightChange = { weight1 = it },
            isGrams = isGrams1,
            onUnitChange = { isGrams1 = it },
            pricePerKg = perKg1,
            isWinner = isFirstCheaper,
            savingsPercent = if (isFirstCheaper) savingsPercent else 0.0
        )

        ProductInputCard(
            title = "Товар 2",
            priceInput = price2,
            onPriceChange = { price2 = it },
            weightInput = weight2,
            onWeightChange = { weight2 = it },
            isGrams = isGrams2,
            onUnitChange = { isGrams2 = it },
            pricePerKg = perKg2,
            isWinner = isSecondCheaper,
            savingsPercent = if (isSecondCheaper) savingsPercent else 0.0
        )

        if (bothValid && perKg1 == perKg2) {
            Text(
                text = "Цена за килограмм одинаковая!",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }

        if (price1.isNotEmpty() || weight1.isNotEmpty() || price2.isNotEmpty() || weight2.isNotEmpty()) {
            OutlinedButton(
                onClick = {
                    price1 = ""; weight1 = ""
                    price2 = ""; weight2 = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Очистить всё")
            }
        }
    }
}

@Composable
fun ProductInputCard(
    title: String,
    priceInput: String,
    onPriceChange: (String) -> Unit,
    weightInput: String,
    onWeightChange: (String) -> Unit,
    isGrams: Boolean,
    onUnitChange: (Boolean) -> Unit,
    pricePerKg: Double,
    isWinner: Boolean,
    savingsPercent: Double
) {
    val winnerGreen = Color(0xFF2E7D32)
    val winnerBg = Color(0xFFE8F5E9)

    val containerColor = if (isWinner) winnerBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val border = if (isWinner) BorderStroke(2.dp, winnerGreen) else null

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = border
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isWinner) winnerGreen else MaterialTheme.colorScheme.onSurface
                )
                if (isWinner) {
                    Surface(
                        color = winnerGreen,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = String.format(Locale.getDefault(), "Выгоднее на %.0f%%", savingsPercent),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = priceInput,
                    onValueChange = onPriceChange,
                    label = { Text("Цена (₽)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = onWeightChange,
                    label = { Text(if (isGrams) "Вес (г/мл)" else "Вес (кг/л)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(
                        selected = isGrams,
                        onClick = { onUnitChange(true) },
                        label = { Text("г / мл") }
                    )
                    FilterChip(
                        selected = !isGrams,
                        onClick = { onUnitChange(false) },
                        label = { Text("кг / л") }
                    )
                }

                Text(
                    text = String.format(Locale.getDefault(), "%.2f ₽/кг", pricePerKg),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isWinner) winnerGreen else MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun calculatePricePerKg(priceStr: String, weightStr: String, isGrams: Boolean): Double {
    val price = priceStr.replace(',', '.').toDoubleOrNull() ?: 0.0
    val weight = weightStr.replace(',', '.').toDoubleOrNull() ?: 0.0
    return if (price > 0 && weight > 0) {
        if (isGrams) (price / weight) * 1000.0 else price / weight
    } else {
        0.0
    }
}
