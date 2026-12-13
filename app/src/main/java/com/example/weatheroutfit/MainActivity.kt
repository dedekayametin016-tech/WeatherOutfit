package com.example.weatheroutfit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
        enableEdgeToEdge()
        setContent {
            WeatherOutfitTheme {
                WeatherScreen()
            }
        }
    }
}

@Composable
fun WeatherScreen(viewModel: WeatherViewModel = viewModel()) {
    var query by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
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
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { viewModel.searchCity(query) }) {
                Text(text = "Ara")
            }
        }

        // Altta durum neyse onu göster
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (val state = viewModel.uiState) {
                is WeatherUiState.Loading -> LoadingContent()
                is WeatherUiState.Success -> WeatherContent(
                    city = state.city,
                    temperature = "${state.weather.temperature.roundToInt()}°C",
                    description = weatherDescription(state.weather.weatherCode),
                    outfit = outfitAdvice(state.weather),
                    daily = state.daily
                )
                is WeatherUiState.Error -> ErrorContent(
                    message = state.message,
                    onRetry = { viewModel.loadWeather() }
                )
            }
        }
    }
}

@Composable
fun LoadingContent() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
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
        Button(onClick = onRetry) {
            Text(text = "Tekrar dene")
        }
    }
}

@Composable
fun WeatherContent(
    city: String,
    temperature: String,
    description: String,
    outfit: String,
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
        Text(text = city, fontSize = 32.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = temperature, fontSize = 72.sp)
        Text(text = description, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(24.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Bugün ne giymeli?", fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = outfit, fontSize = 16.sp)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        ForecastCard(daily = daily)
    }
}

// Önümüzdeki günlerin listesi
@Composable
fun ForecastCard(daily: DailyWeather) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Önümüzdeki günler", fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))
            daily.time.forEachIndexed { index, date ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = dayName(date), modifier = Modifier.weight(1f))
                    Text(
                        text = weatherDescription(daily.weatherCodes[index]),
                        modifier = Modifier.weight(1.5f)
                    )
                    Text(
                        text = "${daily.minTemps[index].roundToInt()}° / ${daily.maxTemps[index].roundToInt()}°"
                    )
                }
            }
        }
    }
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
        WeatherContent(
            city = "İstanbul",
            temperature = "18°C",
            description = "Parçalı bulutlu",
            outfit = "Serin. Ceket ya da hırka al.",
            daily = DailyWeather(
                time = listOf("2026-12-14", "2026-12-15", "2026-12-16"),
                maxTemps = listOf(18.0, 16.0, 14.0),
                minTemps = listOf(10.0, 9.0, 8.0),
                weatherCodes = listOf(2, 61, 3)
            )
        )
    }
}