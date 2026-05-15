package com.nammamistri.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SiteDao {
    @Query("SELECT * FROM sites ORDER BY dateCreated DESC")
    fun getAllSites(): Flow<List<SiteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSite(site: SiteEntity)
}

@Dao
interface LaborerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLaborer(laborer: LaborerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWageLog(log: WageLogEntity)

    // Advanced Query: Calculates total days present and total advances paid, then computes balance due
    @Query("""
        SELECT 
            l.id, 
            l.name, 
            l.dailyWageRate,
            COALESCE(SUM(CASE WHEN w.isPresent = 1 THEN 1 ELSE 0 END), 0) AS totalDaysPresent,
            COALESCE(SUM(w.advancePaid), 0.0) AS totalAdvancePaid,
            (COALESCE(SUM(CASE WHEN w.isPresent = 1 THEN 1 ELSE 0 END), 0) * l.dailyWageRate) - COALESCE(SUM(w.advancePaid), 0.0) AS balanceDue
        FROM laborers l
        LEFT JOIN wage_logs w ON l.id = w.laborerId
        WHERE l.siteId = :siteId
        GROUP BY l.id
    """)
    fun getLaborersWithBalance(siteId: Int): Flow<List<LaborerWithBalance>>
}

@Dao
interface MaterialRateDao {
    @Query("SELECT * FROM material_rates")
    fun getAllRates(): Flow<List<MaterialRateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateRate(rate: MaterialRateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rates: List<MaterialRateEntity>)
}
