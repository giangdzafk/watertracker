package com.example.watertracker.util

object WaterGoalCalculator {

    fun calculate(
        gender: String,
        age: Int,
        weight: Float,
        activityLevel: String,
        climate: String
    ): Int {
        var goalMl = (weight * 35).toInt()

        goalMl += when (gender) {
            "male"              -> 0
            "female"            -> 0
            "pregnant"          -> 300
            "breastfeeding"     -> 500
            else                -> 0
        }

        goalMl += when {
            age < 18  -> 200
            age > 55  -> -200
            else      -> 0
        }

        goalMl += when (activityLevel) {
            "sedentary"         -> 0
            "light"             -> 350
            "moderate"          -> 500
            "active"            -> 700
            "very_active"       -> 900




            else                -> 0
        }

        // Điều chỉnh theo thời tiết
        goalMl += when (climate) {
            "temperate"         -> 0
            "hot"               -> 400
            "cold"              -> -100
            else                -> 0
        }

        // Giới hạn an toàn: không ít hơn 1500ml, không nhiều hơn 5000ml
        return goalMl.coerceIn(1500, 5000)
    }
}