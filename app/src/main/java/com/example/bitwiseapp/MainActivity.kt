package com.example.bitwiseapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    BitwiseScreen()
                }
            }
        }
    }
}

@Composable
fun BitwiseScreen() {
    // НАШЕ ГЛАВНОЕ СОСТОЯНИЕ
    var value by remember { mutableStateOf(0) }

    // Состояние для поля ввода (Ур 2)
    var inputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- БЛОК ВЫВОДА (Ур 1) ---
        Text(text = "DEC: $value", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(text = "HEX: 0x${value.toUInt().toString(16).uppercase().padStart(8, '0')}", fontSize = 18.sp)

        // Красивый вывод BIN по 8 бит
        val binStr = value.toUInt().toString(2).padStart(32, '0')
        val formattedBin = "${binStr.substring(0,8)} ${binStr.substring(8,16)} ${binStr.substring(16,24)} ${binStr.substring(24,32)}"
        Text(text = "BIN: $formattedBin", fontSize = 14.sp, fontFamily = FontFamily.Monospace)

        Spacer(modifier = Modifier.height(16.dp))

        // --- СЕТКА 4x8 (Ур 1) ---
        // Создаем список от 0 до 31. Это список ИНДЕКСОВ, а не битов.
        val indices = (0 until 32).toList()

        LazyVerticalGrid(
            columns = GridCells.Fixed(8),
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(indices) { index ->
                // Читаем бит: (value shr index) and 1
                val isBitSet = (value shr index) and 1 == 1

                Box(
                    modifier = Modifier
                        .aspectRatio(1f) // Квадратик
                        .background(if (isBitSet) Color(0xFF4CAF50) else Color.LightGray)
                        .border(1.dp, Color.DarkGray)
                        .clickable {
                            // Переключаем бит: value = value xor (1 shl index)
                            value = value xor (1 shl index)
                        }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- КНОПКИ (Ур 1) ---
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { value = 0 }) { Text("Сброс") }
            Button(onClick = { value = Random.nextInt() }) { Text("Случайное") }
            Button(onClick = { value = value.inv() }) { Text("NOT") }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Divider()
        Spacer(modifier = Modifier.height(16.dp))

        // --- УР 2: СДВИГИ И ВВОД ---
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { value = value shl 1 }) { Text("<<") }
            Button(onClick = { value = value shr 1 }) { Text(">>") }
            Button(onClick = { value = value ushr 1 }) { Text(">>>") }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it.filter { char -> char.isDigit() } },
                label = { Text("Ввод числа") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            Button(onClick = {
                val parsed = inputText.toIntOrNull() ?: 0
                value = parsed
            }) { Text("Set") }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Divider()
        Spacer(modifier = Modifier.height(16.dp))

        // --- УР 3: Два числа и операции ---
        BitwiseTwoNumbersSection()
    }
}
@Composable
fun BitwiseTwoNumbersSection() {
    var valA by remember { mutableStateOf(0) }
    var valB by remember { mutableStateOf(0) }
    var operation by remember { mutableStateOf("AND") }

    val operations = listOf("AND", "OR", "XOR")

    // Вычисляем результат на лету
    val result = when (operation) {
        "AND" -> valA and valB
        "OR" -> valA or valB
        "XOR" -> valA xor valB
        else -> 0
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Выбор операции
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            operations.forEachIndexed { index, label ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = operations.size),
                    onClick = { operation = label },
                    selected = (operation == label)
                ) {
                    Text(label)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Сетка А
        Text("Число A (${valA})", fontWeight = FontWeight.Bold)
        MiniBitGrid(value = valA, onBitClick = { valA = valA xor (1 shl it) }, color = Color(0xFF2196F3))

        Spacer(modifier = Modifier.height(8.dp))

        // Сетка B
        Text("Число B (${valB})", fontWeight = FontWeight.Bold)
        MiniBitGrid(value = valB, onBitClick = { valB = valB xor (1 shl it) }, color = Color(0xFFFF9800))

        Spacer(modifier = Modifier.height(8.dp))

        // Сетка Результата (Только для чтения)
        Text("Результат ($result)", fontWeight = FontWeight.Bold, color = Color.Red)
        MiniBitGrid(value = result, onBitClick = null, color = Color(0xFFF44336))
    }
}

// Вспомогательная сетка для Ур 3 (чтобы не дублировать код)
@Composable
fun MiniBitGrid(value: Int, onBitClick: ((Int) -> Unit)?, color: Color) {
    val indices = (0 until 32).toList()
    LazyVerticalGrid(
        columns = GridCells.Fixed(8),
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        userScrollEnabled = false // Отключаем скролл внутри сетки
    ) {
        items(indices) { index ->
            val isBitSet = (value shr index) and 1 == 1
            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .background(if (isBitSet) color else Color.LightGray)
                    .then(
                        if (onBitClick != null) Modifier.clickable { onBitClick(index) } else Modifier
                    )
            )
        }
    }
}