package com.example.weatherapp // veya 'com.example.weatherapp' (dosyanın olduğu yer)

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherapp.data.WeatherResponse
import com.example.weatherapp.ui.theme.WeatherAppTheme
import com.example.weatherapp.viewmodel.WeatherViewModel
import com.example.weatherapp.BuildConfig

class MainActivity : ComponentActivity() {

    //API anahtarım
    private val API_KEY = BuildConfig.WEATHER_API_KEY

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Jetpack compose kullanımı
        setContent {
            // WeatherAppTheme, ui.theme paketindeki Theme.kt dosyasından.
            WeatherAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // ViewModel'i Compose içine alma.
                    val viewModel: WeatherViewModel = viewModel()

                    // ViewModel'deki LiveData'ları "State" objelerine dönüştürürüz.
                    // Compose bu "State"ler değiştiğinde UI'ı otomatik günceller.
                    val weatherState = viewModel.weatherData.observeAsState()
                    val isLoadingState = viewModel.isLoading.observeAsState(initial = false)
                    val errorState = viewModel.error.observeAsState()

                    // Hataları göstermek için
                    errorState.value?.let { error ->
                        Toast.makeText(LocalContext.current, error, Toast.LENGTH_LONG).show()
                    }

                    // Ana UI fonksiyonumuzu çağırıyoruz
                    WeatherScreen(
                        weather = weatherState.value,
                        isLoading = isLoadingState.value,
                        onSearch = { city ->
                            viewModel.fetchWeather(city, API_KEY)
                        }
                    )
                }
            }
        }
    }
}


// Bu fonksiyon bizim eski XML layoutların yerini alır.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    weather: WeatherResponse?,
    isLoading: Boolean,
    onSearch: (String) -> Unit
) {
    var text by remember { mutableStateOf("") } // Arama kutusunun metnini tutar
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Arama Çubuğu (Eski EditText)
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Şehir adı girin") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                onSearch(text)
                keyboardController?.hide() // Klavyeyi gizle
            })
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Arama Butonu
        Button(
            onClick = {
                onSearch(text)
                keyboardController?.hide() // Klavyeyi gizle
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Hava Durumunu Getir")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Yükleniyorsa (Eski ProgressBar)
        if (isLoading) {
            CircularProgressIndicator()
        }

        // Veri geldiyse (Hava durumu görüntüleme)
        weather?.let {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = it.name, style = MaterialTheme.typography.displaySmall)
                Text(text = "${it.main.temp}°C", style = MaterialTheme.typography.headlineMedium)
                Text(text = it.weather.firstOrNull()?.description ?: "N/A", style = MaterialTheme.typography.bodyLarge)
                Text(text = "Nem: %${it.main.humidity}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}