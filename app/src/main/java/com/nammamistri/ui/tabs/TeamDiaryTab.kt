package com.nammamistri.ui.tabs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nammamistri.R
import com.nammamistri.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamDiaryTab(modifier: Modifier = Modifier, viewModel: MainViewModel) {
    val sites by viewModel.allSites.collectAsStateWithLifecycle()
    val selectedSiteId by viewModel.selectedSiteId.collectAsStateWithLifecycle()
    val laborers by viewModel.siteLaborers.collectAsStateWithLifecycle()

    var showAddSiteDialog by remember { mutableStateOf(false) }
    var showAddLaborerDialog by remember { mutableStateOf(false) }
    var expandedSiteMenu by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        // Site Selector
        ExposedDropdownMenuBox(
            expanded = expandedSiteMenu,
            onExpandedChange = { expandedSiteMenu = !expandedSiteMenu }
        ) {
            val selectedSiteName = sites.find { it.id == selectedSiteId }?.siteName ?: "Select Site"
            OutlinedTextField(
                value = selectedSiteName,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.diary_active_sites)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSiteMenu) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expandedSiteMenu,
                onDismissRequest = { expandedSiteMenu = false }
            ) {
                sites.forEach { site ->
                    DropdownMenuItem(
                        text = { Text(site.siteName) },
                        onClick = {
                            viewModel.selectSite(site.id)
                            expandedSiteMenu = false
                        }
                    )
                }
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.diary_add_site), color = MaterialTheme.colorScheme.primary) },
                    onClick = {
                        showAddSiteDialog = true
                        expandedSiteMenu = false
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedSiteId != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.diary_laborers), style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = { showAddLaborerDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.diary_add_laborer))
                }
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(laborers) { laborer ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(laborer.name, style = MaterialTheme.typography.titleLarge)
                            Text(String.format(stringResource(R.string.diary_balance_due), laborer.balanceDue), style = MaterialTheme.typography.bodyLarge, color = if (laborer.balanceDue >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                            
                            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Button(
                                    onClick = { viewModel.logAttendance(laborer.id) },
                                    modifier = Modifier.weight(1f).height(56.dp).padding(end = 4.dp)
                                ) {
                                    Text(stringResource(R.string.diary_log_attendance))
                                }
                                Button(
                                    onClick = { viewModel.addAdvance(laborer.id, 500.0) /* Simple fixed advance for demo, ideally a dialog */ },
                                    modifier = Modifier.weight(1f).height(56.dp).padding(start = 4.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                ) {
                                    Text(stringResource(R.string.diary_add_advance))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSiteDialog) {
        var siteName by remember { mutableStateOf("") }
        var ownerName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddSiteDialog = false },
            title = { Text(stringResource(R.string.diary_add_site)) },
            text = {
                Column {
                    OutlinedTextField(value = siteName, onValueChange = { siteName = it }, label = { Text(stringResource(R.string.diary_site_name)) })
                    OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text(stringResource(R.string.diary_owner_name)) })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (siteName.isNotBlank()) {
                        viewModel.addSite(siteName, ownerName)
                        showAddSiteDialog = false
                    }
                }) { Text(stringResource(R.string.diary_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showAddSiteDialog = false }) { Text(stringResource(R.string.diary_cancel)) }
            }
        )
    }

    if (showAddLaborerDialog && selectedSiteId != null) {
        var laborerName by remember { mutableStateOf("") }
        var wage by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddLaborerDialog = false },
            title = { Text(stringResource(R.string.diary_add_laborer)) },
            text = {
                Column {
                    OutlinedTextField(value = laborerName, onValueChange = { laborerName = it }, label = { Text(stringResource(R.string.diary_laborer_name)) })
                    OutlinedTextField(value = wage, onValueChange = { wage = it }, label = { Text(stringResource(R.string.diary_daily_wage)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
            },
            confirmButton = {
                Button(onClick = {
                    val w = wage.toDoubleOrNull() ?: 0.0
                    if (laborerName.isNotBlank() && w > 0) {
                        viewModel.addLaborer(selectedSiteId!!, laborerName, w)
                        showAddLaborerDialog = false
                    }
                }) { Text(stringResource(R.string.diary_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showAddLaborerDialog = false }) { Text(stringResource(R.string.diary_cancel)) }
            }
        )
    }
}
