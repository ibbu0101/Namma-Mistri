package com.nammamistri.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nammamistri.data.LaborerEntity
import com.nammamistri.data.LaborerWithBalance
import com.nammamistri.data.MaterialRateEntity
import com.nammamistri.data.MaterialType
import com.nammamistri.data.NammaMistriRepository
import com.nammamistri.data.SiteEntity
import com.nammamistri.data.WageLogEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repository: NammaMistriRepository) : ViewModel() {

    // --- Rates Tab State ---
    val allRates: StateFlow<List<MaterialRateEntity>> = repository.allMaterialRates
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // --- Diary Tab State ---
    val allSites: StateFlow<List<SiteEntity>> = repository.allSites
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedSiteId = MutableStateFlow<Int?>(null)
    val selectedSiteId: StateFlow<Int?> = _selectedSiteId.asStateFlow()

    // Reactive flow of laborers based on the selected site
    val siteLaborers: StateFlow<List<LaborerWithBalance>> = _selectedSiteId
        .flatMapLatest { siteId ->
            if (siteId != null) {
                repository.getLaborersWithBalance(siteId)
            } else {
                MutableStateFlow(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // --- Actions ---

    fun selectSite(siteId: Int?) {
        _selectedSiteId.value = siteId
    }

    fun addSite(name: String, owner: String) {
        viewModelScope.launch {
            repository.insertSite(SiteEntity(siteName = name, ownerName = owner))
        }
    }

    fun addLaborer(siteId: Int, name: String, wage: Double) {
        viewModelScope.launch {
            repository.insertLaborer(LaborerEntity(siteId = siteId, name = name, dailyWageRate = wage))
        }
    }

    fun logAttendance(laborerId: Int) {
        viewModelScope.launch {
            repository.insertWageLog(WageLogEntity(laborerId = laborerId, isPresent = true, advancePaid = 0.0))
        }
    }

    fun addAdvance(laborerId: Int, amount: Double) {
        viewModelScope.launch {
            repository.insertWageLog(WageLogEntity(laborerId = laborerId, isPresent = false, advancePaid = amount))
        }
    }

    fun updateRate(type: MaterialType, price: Double) {
        viewModelScope.launch {
            repository.updateMaterialRate(MaterialRateEntity(type.name, price))
        }
    }
}

class MainViewModelFactory(private val repository: NammaMistriRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
