package com.example.weatherapp.ui

import MainViewModel
import android.annotation.SuppressLint
import android.app.Activity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.weatherapp.R
import com.example.weatherapp.model.City
import com.example.weatherapp.ui.nav.BottomNavItem.Route


@SuppressLint("ContextCastToActivity")
@Composable
fun ListPage(modifier: Modifier = Modifier, viewModel: MainViewModel) {
    val cityList = viewModel.cities
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {

        items(cityList, key = { it.name }) { city ->

            LaunchedEffect(city.name) {
                if (city.weather == null) {
                    viewModel.loadWeather(city.name)
                }
            }
            CityItem(
                city = city,
                onClick = {
                    viewModel.city = city
                    viewModel.page = Route.Home
                },
                onClose = {
                    viewModel.remove(city)
                }
            )
        }
    }
}

@Composable
fun CityItem(
    city: City,
    onClick: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = city.weather?.imgUrl,
            modifier = Modifier.size(60.dp),
            error = painterResource(id = R.drawable.loading),
            contentDescription = "Imagem do tempo da cidade"
        )

        Spacer(modifier = Modifier.size(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = city.name,
                    fontSize = 22.sp, // Levemente reduzido o tamanho da fonte
                    modifier = Modifier.weight(1f, fill = false) // Para que o nome não expanda demais e empurre o ícone
                )
                Spacer(modifier = Modifier.size(8.dp)) // Espaço entre o nome e o ícone

                val icon = if (city.isMonitored) {
                    Icons.Filled.Notifications
                } else {
                    Icons.Outlined.Notifications
                }
                Icon(
                    imageVector = icon,
                    contentDescription = if (city.isMonitored) "Monitorada" else "Não monitorada",
                    modifier = Modifier.size(24.dp) // Ícone menor para a lista
                )
            }
            Spacer(modifier = Modifier.size(4.dp)) // Espaço entre a linha do nome/ícone e a descrição
            Text(
                text = city.weather?.desc ?: "carregando...",
                fontSize = 14.sp // Levemente reduzido o tamanho da fonte
            )
        }

        IconButton(onClick = onClose) {
            Icon(Icons.Filled.Close, contentDescription = "Remover cidade")
        }
    }
}
