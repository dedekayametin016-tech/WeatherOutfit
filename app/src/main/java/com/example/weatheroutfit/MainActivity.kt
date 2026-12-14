package com.example.weatheroutfit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatheroutfit.ui.theme.WeatherOutfitTheme
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Üstteki ve alttaki sistem çubuklarının simgeleri beyaz olsun
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            WeatherOutfitTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun WeatherScreen(
    userName: String,
    onOpenWardrobe: () -> Unit,
    onChangeName: (String) -> Unit,
    onLogout: () -> Unit,
    wardrobe: Map<String, Set<String>>,
    viewModel: WeatherViewModel = viewModel()
) {
    var query by remember { mutableStateOf("") }
    // "Başka kombin öner" tuşuna kaç kez basıldı?
    var variant by remember { mutableStateOf(0) }
    val state = viewModel.uiState

    // Hava durumuna göre arka plan renkleri (veri yokken varsayılan renk)
    val colors = if (state is WeatherUiState.Success) {
        backgroundColors(state.weather.weatherCode, state.weather.temperature)
    } else {
        listOf(Color(0xFF2C3E50), Color(0xFF4CA1AF))
    }
    // Renk değişirken yumuşak geçiş olsun
    val topColor by animateColorAsState(colors[0], tween(800), label = "top")
    val bottomColor by animateColorAsState(colors[1], tween(800), label = "bottom")

    CompositionLocalProvider(LocalContentColor provides Color.White) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileMenu(
                    userName = userName,
                    onChangeName = onChangeName,
                    onLogout = onLogout,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = onOpenWardrobe, colors = glassButtonColors()) {
                    Text(text = "Kıyafetlerim")
                }
            }

            // Üstteki arama satırı
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Şehir ara") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.6f),
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.White.copy(alpha = 0.8f),
                        cursorColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { viewModel.searchCity(query) },
                    colors = glassButtonColors()
                ) {
                    Text(text = "Ara")
                }
            }

            // Altta durum neyse onu göster
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (state) {
                    is WeatherUiState.Loading -> LoadingContent()
                    is WeatherUiState.Success -> {
                        // Gardırobuna ve havaya göre kombin hesapla
                        val combo = remember(state.weather, wardrobe, variant) {
                            buildOutfit(state.weather, wardrobe, variant)
                        }
                        WeatherContent(
                            city = state.city,
                            temperature = "${state.weather.temperature.roundToInt()}°C",
                            description = weatherDescription(state.weather.weatherCode),
                            emoji = weatherEmoji(state.weather.weatherCode),
                            outfit = outfitAdvice(state.weather),
                            combo = combo,
                            onNewCombo = { variant++ },
                            daily = state.daily
                        )
                    }
                    is WeatherUiState.Error -> ErrorContent(
                        message = state.message,
                        onRetry = { viewModel.loadWeather() }
                    )
                }
            }
        }
    }
}

// Yarı saydam "cam" görünümlü kutu ve tuş renkleri
@Composable
fun glassCardColors() = CardDefaults.cardColors(
    containerColor = Color.White.copy(alpha = 0.2f),
    contentColor = Color.White
)

@Composable
fun glassButtonColors() = ButtonDefaults.buttonColors(
    containerColor = Color.White.copy(alpha = 0.25f),
    contentColor = Color.White
)

@Composable
fun LoadingContent() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = Color.White)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Hava durumu yükleniyor...")
    }
}

@Composable
fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = message)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry, colors = glassButtonColors()) {
            Text(text = "Tekrar dene")
        }
    }
}

@Composable
fun WeatherContent(
    city: String,
    temperature: String,
    description: String,
    emoji: String,
    outfit: String,
    combo: OutfitSuggestion,
    onNewCombo: () -> Unit,
    daily: DailyWeather
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = emoji, fontSize = 72.sp)
        Text(text = city, fontSize = 32.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = temperature, fontSize = 72.sp)
        Text(text = description, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(24.dp))
        Card(modifier = Modifier.fillMaxWidth(), colors = glassCardColors()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Bugün ne giymeli?", fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = outfit, fontSize = 16.sp)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        ComboCard(combo = combo, onNewCombo = onNewCombo)
        Spacer(modifier = Modifier.height(16.dp))
        ForecastCard(daily = daily)
    }
}

// Önümüzdeki günlerin listesi
@Composable
fun ForecastCard(daily: DailyWeather) {
    Card(modifier = Modifier.fillMaxWidth(), colors = glassCardColors()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Önümüzdeki günler", fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))
            daily.time.forEachIndexed { index, date ->
                val code = daily.weatherCodes[index]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = dayName(date), modifier = Modifier.weight(1f))
                    Text(
                        text = "${weatherEmoji(code)} ${weatherDescription(code)}",
                        modifier = Modifier.weight(1.6f)
                    )
                    Text(
                        text = "${daily.minTemps[index].roundToInt()}° / ${daily.maxTemps[index].roundToInt()}°"
                    )
                }
            }
        }
    }
}

// Hava koduna göre arka plan renk geçişi (üst renk, alt renk)
fun backgroundColors(code: Int, temp: Double): List<Color> = when {
    code in 95..99 -> listOf(Color(0xFF232526), Color(0xFF414345))
    code in 71..77 || code == 85 || code == 86 -> listOf(Color(0xFF4A6FA5), Color(0xFF7EA0C8))
    code in 51..67 || code in 80..82 -> listOf(Color(0xFF4B6CB7), Color(0xFF182848))
    code == 45 || code == 48 -> listOf(Color(0xFF5D6B85), Color(0xFF8E9BB3))
    code == 0 && temp >= 25 -> listOf(Color(0xFFF12711), Color(0xFFF5AF19))
    code == 0 -> listOf(Color(0xFF2193B0), Color(0xFF6DD5ED))
    else -> listOf(Color(0xFF606C88), Color(0xFF3F4C6B))
}

// Hava koduna göre emoji
fun weatherEmoji(code: Int): String = when (code) {
    0 -> "☀️"
    1, 2 -> "🌤️"
    3 -> "☁️"
    45, 48 -> "🌫️"
    in 51..57 -> "🌦️"
    in 61..67 -> "🌧️"
    in 71..77 -> "❄️"
    in 80..82 -> "🌧️"
    85, 86 -> "🌨️"
    in 95..99 -> "⛈️"
    else -> "🌡️"
}

// "2026-12-14" yazısını "Pazartesi" gibi bir gün adına çevirir
fun dayName(date: String): String {
    return try {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)
        SimpleDateFormat("EEEE", Locale.forLanguageTag("tr")).format(parsed!!)
            .replaceFirstChar { it.uppercase() }
    } catch (e: Exception) {
        date
    }
}

// Servisin verdiği hava kodunu Türkçe yazıya çevirir
fun weatherDescription(code: Int): String = when (code) {
    0 -> "Açık"
    1, 2, 3 -> "Parçalı bulutlu"
    45, 48 -> "Sisli"
    in 51..57 -> "Çiseleyen yağmur"
    in 61..67 -> "Yağmurlu"
    in 71..77 -> "Karlı"
    in 80..82 -> "Sağanak yağmur"
    85, 86 -> "Kar sağanağı"
    in 95..99 -> "Fırtına"
    else -> "Bilinmiyor"
}

@Preview(showBackground = true)
@Composable
fun WeatherContentPreview() {
    WeatherOutfitTheme {
        Box(
            modifier = Modifier.background(
                Brush.verticalGradient(backgroundColors(61, 12.0))
            )
        ) {
            CompositionLocalProvider(LocalContentColor provides Color.White) {
                WeatherContent(
                    city = "İstanbul",
                    temperature = "12°C",
                    description = "Yağmurlu",
                    emoji = "🌧️",
                    outfit = "Serin. Ceket ya da hırka al. Yağmur var, şemsiye al.",
                    combo = OutfitSuggestion(
                        text = "Siyah pantolon, üstüne kahverengi kazak, üstüne siyah ceket giyebilirsin.",
                        notes = emptyList()
                    ),
                    onNewCombo = {},
                    daily = DailyWeather(
                        time = listOf("2026-12-14", "2026-12-15", "2026-12-16"),
                        maxTemps = listOf(18.0, 16.0, 14.0),
                        minTemps = listOf(10.0, 9.0, 8.0),
                        weatherCodes = listOf(2, 61, 3)
                    )
                )
            }
        }
    }
}