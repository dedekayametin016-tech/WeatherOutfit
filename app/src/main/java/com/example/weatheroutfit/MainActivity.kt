package com.example.weatheroutfit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatheroutfit.ui.theme.WeatherOutfitTheme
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

// Durumu okuyup doğru ekranı seçen yönetici ekran
@Composable
fun WeatherScreen(viewModel: WeatherViewModel = viewModel()) {
    when (val state = viewModel.uiState) {
        is WeatherUiState.Loading -> LoadingContent()
        is WeatherUiState.Success -> WeatherContent(
            city = "İstanbul",
            temperature = "${state.weather.temperature.roundToInt()}°C",
            description = weatherDescription(state.weather.weatherCode),
            outfit = outfitAdvice(state.weather)
        )
        is WeatherUiState.Error -> ErrorContent(onRetry = { viewModel.loadWeather() })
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
fun ErrorContent(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Veri alınamadı. İnternetini kontrol et.")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text(text = "Tekrar dene")
        }
    }
}

@Composable
fun WeatherContent(city: String, temperature: String, description: String, outfit: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = city, fontSize = 32.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = temperature, fontSize = 72.sp)
        Text(text = description, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(32.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Bugün ne giymeli?", fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = outfit, fontSize = 16.sp)
            }
        }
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
            outfit = "Serin. Ceket ya da hırka al."
        )
    }
}