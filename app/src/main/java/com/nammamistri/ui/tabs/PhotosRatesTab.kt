package com.nammamistri.ui.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nammamistri.R
import com.nammamistri.data.MaterialType
import com.nammamistri.ui.MainViewModel

@Composable
fun PhotosRatesTab(modifier: Modifier = Modifier, viewModel: MainViewModel) {
    val rates by viewModel.allRates.collectAsStateWithLifecycle()

    var cementPrice by remember { mutableStateOf("") }
    var brickPrice by remember { mutableStateOf("") }
    var sandPrice by remember { mutableStateOf("") }

    // Pre-fill prices when they load
    LaunchedEffect(rates) {
        rates.forEach { rate ->
            when (rate.materialType) {
                MaterialType.CEMENT_BAG.name -> cementPrice = rate.currentPrice.toString()
                MaterialType.BRICK_PIECE.name -> brickPrice = rate.currentPrice.toString()
                MaterialType.SAND_LOAD.name -> sandPrice = rate.currentPrice.toString()
            }
        }
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        // Rates Section
        Text(stringResource(R.string.rates_material_prices), style = MaterialTheme.typography.titleLarge)
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = cementPrice,
                    onValueChange = { cementPrice = it },
                    label = { Text(stringResource(R.string.rates_cement_bag)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = brickPrice,
                    onValueChange = { brickPrice = it },
                    label = { Text(stringResource(R.string.rates_brick_piece)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                OutlinedTextField(
                    value = sandPrice,
                    onValueChange = { sandPrice = it },
                    label = { Text(stringResource(R.string.rates_sand_load)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                
                Button(
                    onClick = {
                        cementPrice.toDoubleOrNull()?.let { viewModel.updateRate(MaterialType.CEMENT_BAG, it) }
                        brickPrice.toDoubleOrNull()?.let { viewModel.updateRate(MaterialType.BRICK_PIECE, it) }
                        sandPrice.toDoubleOrNull()?.let { viewModel.updateRate(MaterialType.SAND_LOAD, it) }
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(56.dp)
                ) {
                    Text(stringResource(R.string.rates_update_rates))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Photos Section Placeholder
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.rates_site_photos), style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = { /* TODO: Open Camera Intent */ }) {
                Icon(Icons.Default.Camera, contentDescription = stringResource(R.string.rates_capture_photo))
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize().padding(top = 8.dp),
            contentPadding = PaddingValues(4.dp)
        ) {
            // Placeholder empty state
            item {
                Box(
                    modifier = Modifier.aspectRatio(1f).padding(4.dp).background(Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Camera, contentDescription = null, tint = Color.Gray)
                }
            }
        }
    }
}
