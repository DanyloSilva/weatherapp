package com.example.weatherapp.ui

import MainViewModel
import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue // Import adicionado
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember // Import adicionado
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.weatherapp.R
import com.example.weatherapp.model.Forecast
import java.text.DecimalFormat


@SuppressLint("ContextCastToActivity")
@Composable
fun HomePage(viewModel: MainViewModel) {
    Column {
        if (viewModel.city == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Blue)
                    .wrapContentSize(Alignment.Center)
            ) {
                Text(
                    text = "Selecione uma cidade!",
                    fontWeight = FontWeight.Bold, color = Color.White,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    textAlign = TextAlign.Center, fontSize = 28.sp
                )
            }
        } else {
            // Linha principal para imagem, detalhes da cidade e ícone de monitoramento
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp), // Adicionado padding
                verticalAlignment = Alignment.CenterVertically // Alinha itens verticalmente
            ) {
                AsyncImage(
                    model = viewModel.city?.weather?.imgUrl,
                    modifier = Modifier.size(100.dp),
                    error = painterResource(id = R.drawable.loading),
                    contentDescription = "Imagem do tempo"
                )

                // Coluna para nome da cidade e detalhes do tempo
                Column(
                    modifier = Modifier
                        .weight(1f) // Faz a coluna ocupar o espaço restante
                        .padding(start = 8.dp) // Espaçamento à esquerda da imagem
                ) {
                    // Linha para o nome da cidade e o ícone de monitoramento
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = viewModel.city?.name ?: "Selecione uma cidade...",
                            fontSize = 28.sp,
                            modifier = Modifier.weight(1f) // Nome da cidade ocupa espaço disponível
                        )

                        // Ícone de Monitoramento
                        val currentCity = viewModel.city
                        // remember o estado do ícone baseado em isMonitored
                        // para que o Composable seja recomposto quando isMonitored mudar.
                        val isMonitored by remember(currentCity?.isMonitored) {
                            mutableStateOf(currentCity?.isMonitored == true)
                        }

                        val icon = if (isMonitored) {
                            Icons.Filled.Notifications
                        } else {
                            Icons.Outlined.Notifications
                        }

                        Icon(
                            imageVector = icon,
                            contentDescription = "Monitorada?",
                            modifier = Modifier
                                .size(32.dp)
                                .clickable(enabled = currentCity != null) {
                                    currentCity?.let {
                                        viewModel.update(
                                            it.copy(
                                                isMonitored = !it.isMonitored
                                            )
                                        )
                                    }
                                }
                        )
                    }

                    Spacer(modifier = Modifier.size(4.dp)) // Reduzido o Spacer
                    Text(
                        text = viewModel.city?.weather?.desc ?: "...",
                        fontSize = 22.sp
                    )
                    Spacer(modifier = Modifier.size(4.dp)) // Reduzido o Spacer
                    Text(
                        text = "Temp: " + (viewModel.city?.weather?.temp?.toString() ?: "...") + "℃",
                        fontSize = 22.sp
                    )
                }
            }

            LaunchedEffect(viewModel.city!!.name, viewModel.city!!.isMonitored) { // Adicionado isMonitored como chave
                // Recarrega o forecast se a cidade mudar ou o status de monitoramento mudar
                // (embora o status de monitoramento não afete diretamente o forecast aqui,
                // é uma boa prática incluir todas as dependências relevantes no LaunchedEffect)
                if (viewModel.city!!.forecast == null ||
                    viewModel.city!!.forecast!!.isEmpty()
                ) {
                    viewModel.loadForecast(viewModel.city!!.name)
                }
            }

            if (viewModel.city?.forecast != null) {
                LazyColumn(modifier = Modifier.padding(top = 8.dp)) { // Adicionado padding
                    items(viewModel.city!!.forecast!!) { forecast ->
                        ForecastItem(forecast, onClick = { /* TODO: Implementar clique no item do forecast, se necessário */ })
                    }
                }
            }
        }
    }
}

@Composable
fun ForecastItem(
    forecast: Forecast,
    onClick: (Forecast) -> Unit,
    modifier: Modifier = Modifier
) {
    val format = DecimalFormat("#.0")
    val tempMin = format.format(forecast.tempMin)
    val tempMax = format.format(forecast.tempMax)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp) // Ajustado padding
            .clickable(onClick = { onClick(forecast) }),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = forecast.imgUrl,
            modifier = Modifier.size(40.dp),
            error = painterResource(id = R.drawable.loading),
            contentDescription = "Imagem da previsão"
        )

        Spacer(modifier = Modifier.size(16.dp))
        Column {
            Text(modifier = Modifier, text = forecast.weather, fontSize = 24.sp)
            Row(verticalAlignment = Alignment.CenterVertically) { // Alinhamento vertical para esta Row
                Text(modifier = Modifier, text = forecast.date, fontSize = 20.sp)
                Spacer(modifier = Modifier.size(12.dp))
                Text(modifier = Modifier, text = "Min: $tempMin℃", fontSize = 16.sp)
                Spacer(modifier = Modifier.size(12.dp))
                Text(modifier = Modifier, text = "Max: $tempMax℃", fontSize = 16.sp)
            }
        }
    }
}
