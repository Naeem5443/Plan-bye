package com.example.model

data class PlanTier(
    val id: Int,
    val name: String,
    val pricePkr: Double,
    val weeklyReturnPkr: Double,
    val totalWeeks: Int = 6,
    val badge: String,
    val isPopular: Boolean = false,
    val description: String
) {
    val totalReturnPkr: Double get() = weeklyReturnPkr * totalWeeks
    val roiPercentage: Double get() = ((totalReturnPkr - pricePkr) / pricePkr) * 100

    companion object {
        val DEFAULT_PLANS = listOf(
            PlanTier(
                id = 1,
                name = "Starter Plan",
                pricePkr = 300.0,
                weeklyReturnPkr = 200.0,
                totalWeeks = 6,
                badge = "MICRO",
                isPopular = false,
                description = "Ideal entry level investment. Earn 200 PKR every week for 6 weeks."
            ),
            PlanTier(
                id = 2,
                name = "Basic Plan",
                pricePkr = 600.0,
                weeklyReturnPkr = 420.0,
                totalWeeks = 6,
                badge = "POPULAR",
                isPopular = true,
                description = "Get 420 PKR weekly return with low risk and steady earnings."
            ),
            PlanTier(
                id = 3,
                name = "Bronze Growth",
                pricePkr = 1200.0,
                weeklyReturnPkr = 850.0,
                totalWeeks = 6,
                badge = "BRONZE",
                isPopular = false,
                description = "Earn 850 PKR weekly payouts directly to JazzCash or EasyPaisa."
            ),
            PlanTier(
                id = 4,
                name = "Silver Wealth",
                pricePkr = 2500.0,
                weeklyReturnPkr = 1800.0,
                totalWeeks = 6,
                badge = "SILVER",
                isPopular = false,
                description = "High efficiency yield. Earn 1,800 PKR per week."
            ),
            PlanTier(
                id = 5,
                name = "Gold Yield",
                pricePkr = 5000.0,
                weeklyReturnPkr = 3700.0,
                totalWeeks = 6,
                badge = "HOT",
                isPopular = true,
                description = "Double your capital fast. Receive 3,700 PKR every single week."
            ),
            PlanTier(
                id = 6,
                name = "Diamond Elite",
                pricePkr = 8000.0,
                weeklyReturnPkr = 6000.0,
                totalWeeks = 6,
                badge = "DIAMOND",
                isPopular = false,
                description = "Premium capital plan generating 6,000 PKR weekly profits."
            ),
            PlanTier(
                id = 7,
                name = "VIP Master Plan",
                pricePkr = 12000.0,
                weeklyReturnPkr = 9200.0,
                totalWeeks = 6,
                badge = "MAX RETURN",
                isPopular = true,
                description = "Maximum investment plan. Enjoy 9,200 PKR every week (Total 55,200 PKR return!)."
            )
        )
    }
}
