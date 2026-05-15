package com.nammamistri.engine

import kotlin.math.ceil

data class MaterialEstimate(
    val totalBricks: Int,
    val cementBags: Double,
    val sandLoads: Double,
    val estimatedCost: Double
)

object MaterialCalculatorUtil {

    // Constants & Assumptions based on Standard Indian Construction
    // Modular brick size: 190mm x 90mm x 90mm
    // Nominal brick size with mortar: 200mm x 100mm x 100mm
    // 1 cubic foot (cft) = 0.0283168 cubic meters (cum)
    private const val CUBIC_FEET_TO_CUBIC_METERS = 0.0283168
    
    // Standard volume of 1 nominal brick in cum (0.2 * 0.1 * 0.1)
    private const val BRICK_VOL_CUM = 0.002
    
    // Volume of 1 bag of cement (50 kg)
    private const val CEMENT_BAG_VOL_CFT = 1.226
    private const val CEMENT_BAG_VOL_CUM = 0.03472
    
    // 1 Tractor Load of sand ~ 100 cft
    private const val TRACTOR_LOAD_CFT = 100.0

    /**
     * Calculates the required materials for a wall.
     * 
     * @param lengthFt Wall length in feet
     * @param heightFt Wall height in feet
     * @param is9InchWall true for 9" wall (Full brick), false for 4" wall (Half brick)
     * @param cementPrice Price per bag of cement
     * @param brickPrice Price per piece of brick
     * @param sandPrice Price per tractor load of sand
     */
    fun calculateMaterials(
        lengthFt: Double,
        heightFt: Double,
        is9InchWall: Boolean,
        cementPrice: Double,
        brickPrice: Double,
        sandPrice: Double
    ): MaterialEstimate {
        if (lengthFt <= 0 || heightFt <= 0) {
            return MaterialEstimate(0, 0.0, 0.0, 0.0)
        }

        // 1. Calculate Volume
        val thicknessFt = if (is9InchWall) 0.75 else 0.375 // 9 inches = 0.75 ft, 4.5 inches = 0.375 ft
        val volumeCft = lengthFt * heightFt * thicknessFt
        val volumeCum = volumeCft * CUBIC_FEET_TO_CUBIC_METERS

        // 2. Calculate Bricks
        // Generally, 500 bricks are required per cubic meter without wastage.
        val bricksPerCum = 500.0
        val pureBricks = volumeCum * bricksPerCum
        // Add 5% wastage
        val totalBricks = ceil(pureBricks * 1.05).toInt()

        // 3. Calculate Mortar Volume
        // Mortar volume is approximately 25-30% of total wet volume
        val wetMortarVolCum = volumeCum * 0.25
        // Dry volume of mortar is ~33% more than wet volume
        val dryMortarVolCum = wetMortarVolCum * 1.33

        // 4. Calculate Cement and Sand based on Ratio
        // 9-inch wall usually uses 1:6 (Cement:Sand), 4-inch uses 1:4
        val cementRatio = 1.0
        val sandRatio = if (is9InchWall) 6.0 else 4.0
        val sumRatio = cementRatio + sandRatio

        // Cement calculation
        val cementVolCum = (cementRatio / sumRatio) * dryMortarVolCum
        val cementBags = cementVolCum / CEMENT_BAG_VOL_CUM
        val roundedCementBags = Math.round(cementBags * 10.0) / 10.0 // 1 decimal place

        // Sand calculation
        val sandVolCum = (sandRatio / sumRatio) * dryMortarVolCum
        val sandVolCft = sandVolCum / CUBIC_FEET_TO_CUBIC_METERS
        val sandLoads = sandVolCft / TRACTOR_LOAD_CFT
        val roundedSandLoads = Math.round(sandLoads * 100.0) / 100.0 // 2 decimal places

        // 5. Cost Estimation
        val costBricks = totalBricks * brickPrice
        val costCement = roundedCementBags * cementPrice
        val costSand = roundedSandLoads * sandPrice
        val totalCost = costBricks + costCement + costSand

        return MaterialEstimate(
            totalBricks = totalBricks,
            cementBags = roundedCementBags,
            sandLoads = roundedSandLoads,
            estimatedCost = totalCost
        )
    }
}
