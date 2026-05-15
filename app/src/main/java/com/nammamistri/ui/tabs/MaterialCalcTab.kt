package com.nammamistri.ui.tabs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nammamistri.R
import com.nammamistri.engine.MaterialCalculatorUtil
import com.nammamistri.engine.MaterialEstimate
import com.nammamistri.ui.MainViewModel

@Composable
fun MaterialCalcTab(modifier: Modifier = Modifier, viewModel: MainViewModel) {
    var length by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var is9InchWall by remember { mutableStateOf(true) }
    var result by remember { mutableStateOf<MaterialEstimate?>(null) }
    
    // Default prices, could be pulled from viewModel if needed
    val cementPrice = 400.0
    val brickPrice = 8.0
    val sandPrice = 4500.0

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.calc_wall_thickness),
            style = MaterialTheme.typography.titleLarge
        )
        
        Row(modifier = Modifier.padding(vertical = 8.dp)) {
            RadioButton(
                selected = !is9InchWall,
                onClick = { is9InchWall = false },
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(stringResource(R.string.calc_4_inch), modifier = Modifier.padding(end = 16.dp))
            
            RadioButton(
                selected = is9InchWall,
                onClick = { is9InchWall = true },
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(stringResource(R.string.calc_9_inch))
        }

        OutlinedTextField(
            value = length,
            onValueChange = { length = it },
            label = { Text(stringResource(R.string.calc_length_ft)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        OutlinedTextField(
            value = height,
            onValueChange = { height = it },
            label = { Text(stringResource(R.string.calc_height_ft)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        Button(
            onClick = {
                val len = length.toDoubleOrNull() ?: 0.0
                val hgt = height.toDoubleOrNull() ?: 0.0
                result = MaterialCalculatorUtil.calculateMaterials(
                    lengthFt = len,
                    heightFt = hgt,
                    is9InchWall = is9InchWall,
                    cementPrice = cementPrice,
                    brickPrice = brickPrice,
                    sandPrice = sandPrice
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .height(64.dp), // Rugged large button
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(stringResource(R.string.calc_button), style = MaterialTheme.typography.titleLarge)
        }

        result?.let {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.calc_results), style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("${stringResource(R.string.calc_bricks_req)} ${it.totalBricks}", style = MaterialTheme.typography.bodyLarge)
                    Text("${stringResource(R.string.calc_cement_req)} ${it.cementBags}", style = MaterialTheme.typography.bodyLarge)
                    Text("${stringResource(R.string.calc_sand_req)} ${it.sandLoads}", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("${stringResource(R.string.calc_est_cost)} ₹${it.estimatedCost}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
