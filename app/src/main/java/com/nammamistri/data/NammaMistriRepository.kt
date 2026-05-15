package com.nammamistri.data

import kotlinx.coroutines.flow.Flow

class NammaMistriRepository(
    private val siteDao: SiteDao,
    private val laborerDao: LaborerDao,
    private val materialRateDao: MaterialRateDao
) {
    val allSites: Flow<List<SiteEntity>> = siteDao.getAllSites()
    val allMaterialRates: Flow<List<MaterialRateEntity>> = materialRateDao.getAllRates()

    fun getLaborersWithBalance(siteId: Int): Flow<List<LaborerWithBalance>> {
        return laborerDao.getLaborersWithBalance(siteId)
    }

    suspend fun insertSite(site: SiteEntity) {
        siteDao.insertSite(site)
    }

    suspend fun insertLaborer(laborer: LaborerEntity) {
        laborerDao.insertLaborer(laborer)
    }

    suspend fun insertWageLog(wageLog: WageLogEntity) {
        laborerDao.insertWageLog(wageLog)
    }

    suspend fun updateMaterialRate(rate: MaterialRateEntity) {
        materialRateDao.insertOrUpdateRate(rate)
    }
}
