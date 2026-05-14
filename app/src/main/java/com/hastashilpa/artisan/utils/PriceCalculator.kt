package com.hastashilpa.artisan.utils

object PriceCalculator {
    fun calculateTotalCost(poles: Int, poleCost: Double, strips: Int, stripCost: Double, hours: Int, laborRate: Double): Double {
        val materialCost = (poles * poleCost) + (strips * stripCost)
        val laborCost = hours * laborRate
        return materialCost + laborCost
    }
}
