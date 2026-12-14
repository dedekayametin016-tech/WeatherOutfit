package com.example.weatheroutfit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WardrobeScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { WardrobePrefs(context) }

    // Her kategori için seçili renklerin listesi
    val wardrobe = remember {
        mutableStateMapOf<String, Set<String>>().apply {
            clothingCategories.forEach { put(it.name, prefs.getColors(it.name)) }
        }
    }
    // Şu an renk seçilen kategori (null ise kategori listesi görünür)
    var openCategory by remember { mutableStateOf<ClothingCategory?>(null) }

    // Telefonun geri tuşu renk ekranından kategori listesine dönsün
    BackHandler(enabled = openCategory != null) {
        openCategory = null
    }

    CompositionLocalProvider(LocalContentColor provides Color.White) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF2C3E50), Color(0xFF4CA1AF)))
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            val category = openCategory
            if (category == null) {
                CategoryList(
                    wardrobe = wardrobe,
                    onOpen = { openCategory = it },
                    onDone = onDone
                )
            } else {
                ColorPicker(
                    category = category,
                    selected = wardrobe[category.name].orEmpty(),
                    onToggle = { colorName ->
                        val current = wardrobe[category.name].orEmpty()
                        val updated =
                            if (colorName in current) current - colorName else current + colorName
                        wardrobe[category.name] = updated
                        prefs.setColors(category.name, updated)
                    },
                    onBack = { openCategory = null }
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.CategoryList(
    wardrobe: Map<String, Set<String>>,
    onOpen: (ClothingCategory) -> Unit,
    onDone: () -> Unit
) {
    Text(text = "Kıyafetlerim", fontSize = 28.sp)
    Spacer(modifier = Modifier.height(4.dp))
    Text(text = "Bir kategoriye dokun ve sahip olduğun renkleri seç.")
    Spacer(modifier = Modifier.height(12.dp))

    Column(
        modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
    ) {
        clothingCategories.forEach { category ->
            val owned = wardrobe[category.name].orEmpty()
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { onOpen(category) },
                colors = glassCardColors()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = category.emoji, fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = category.name, fontSize = 18.sp)
                        Text(
                            text = if (owned.isEmpty()) "Henüz eklenmedi" else owned.joinToString(", "),
                            fontSize = 14.sp
                        )
                    }
                    Text(text = "›", fontSize = 24.sp)
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
    Button(
        onClick = onDone,
        colors = glassButtonColors(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = "Bitti")
    }
}

@Composable
private fun ColumnScope.ColorPicker(
    category: ClothingCategory,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onBack: () -> Unit
) {
    // Açık renkli yuvarlaklarda tik işareti siyah olsun
    val lightColors = setOf("Beyaz", "Bej", "Sarı")

    Text(text = "${category.emoji} ${category.name}", fontSize = 28.sp)
    Spacer(modifier = Modifier.height(4.dp))
    Text(text = "Sahip olduğun renkleri seç. Birden fazla seçebilirsin.")
    Spacer(modifier = Modifier.height(16.dp))

    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(clothingColors) { item ->
            val isSelected = item.name in selected
            Column(
                modifier = Modifier.clickable { onToggle(item.name) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(item.color)
                        .border(
                            width = if (isSelected) 4.dp else 1.dp,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.4f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Text(
                            text = "✓",
                            fontSize = 24.sp,
                            color = if (item.name in lightColors) Color.Black else Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = item.name, fontSize = 12.sp)
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
    Button(
        onClick = onBack,
        colors = glassButtonColors(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = "Tamam")
    }
}