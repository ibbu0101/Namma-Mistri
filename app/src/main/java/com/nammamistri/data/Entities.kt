package com.nammamistri.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(tableName = "sites")
data class SiteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val siteName: String,
    val ownerName: String,
    val dateCreated: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "laborers",
    foreignKeys = [
        ForeignKey(
            entity = SiteEntity::class,
            parentColumns = ["id"],
            childColumns = ["siteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("siteId")]
)
data class LaborerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val siteId: Int,
    val name: String,
    val dailyWageRate: Double
)

@Entity(
    tableName = "wage_logs",
    foreignKeys = [
        ForeignKey(
            entity = LaborerEntity::class,
            parentColumns = ["id"],
            childColumns = ["laborerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("laborerId")]
)
data class WageLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val laborerId: Int,
    val date: Long = System.currentTimeMillis(),
    val isPresent: Boolean,
    val advancePaid: Double
)

enum class MaterialType {
    CEMENT_BAG,
    BRICK_PIECE,
    SAND_LOAD
}

@Entity(tableName = "material_rates")
data class MaterialRateEntity(
    @PrimaryKey val materialType: String,
    val currentPrice: Double
)

// Data class to represent a Laborer with their calculated balance
data class LaborerWithBalance(
    val id: Int,
    val name: String,
    val dailyWageRate: Double,
    val totalDaysPresent: Int,
    val totalAdvancePaid: Double,
    val balanceDue: Double
)
