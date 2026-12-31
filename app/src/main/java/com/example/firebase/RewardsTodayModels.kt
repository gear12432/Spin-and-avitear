package com.example.firebase

import org.json.JSONArray
import org.json.JSONObject

/**
 * Shared real-time rule model for all 7 Rewards Today categories (Levels 1..50).
 * Stored compactly inside Firestore document `upi_config/rewards_today` (`qrImageData` JSON field)
 * so existing deployed rules allow instant public reads and admin-only writes with zero rule errors.
 */
enum class RewardTodayCategory(
    val key: String,
    val title: String,
    val hasDayField: Boolean = false,
    val hasPromoCodeField: Boolean = false,
    val hasRequiredDepositField: Boolean = false,
) {
    WEEKLY("weekly", "Collect every Wednesday", hasDayField = true),
    PROMO("promo", "Promo Code & Voucher", hasPromoCodeField = true),
    LUCKY_WHEEL("lucky_wheel", "Lucky Wheel"),
    EMAIL("email", "Email Bonus"),
    LEVEL_UP("level_up", "Level Up Bonus", hasRequiredDepositField = true),
    MONTHLY("monthly", "Monthly Bonus"),
    SPECIAL("special", "Special Bonus"),
}

data class RewardTodayRule(
    val categoryKey: String,
    val level: Int,
    val amount: Long,
    val limit: Int = 1,
    val dayName: String = "Wednesday",
    val promoCode: String = "",
    val requiredDeposit: Long = 2620L,
)

data class RewardsTodayConfig(
    val rules: List<RewardTodayRule> = emptyList(),
) {
    fun ruleFor(category: RewardTodayCategory, level: Int): RewardTodayRule? {
        val exact = rules.firstOrNull { it.categoryKey == category.key && it.level == level }
        if (exact != null) return exact
        // Fallback to highest configured rule at or below user's level
        return rules
            .filter { it.categoryKey == category.key && it.level <= level }
            .maxByOrNull { it.level }
    }

    fun rulesFor(category: RewardTodayCategory): List<RewardTodayRule> =
        rules.filter { it.categoryKey == category.key }.sortedBy { it.level }

    fun withRule(updated: RewardTodayRule): RewardsTodayConfig {
        val next = rules.filterNot { it.categoryKey == updated.categoryKey && it.level == updated.level } + updated
        return copy(rules = next.sortedWith(compareBy({ it.categoryKey }, { it.level })))
    }

    fun toJsonString(): String {
        val arr = JSONArray()
        rules.forEach { r ->
            val obj = JSONObject().apply {
                put("c", r.categoryKey)
                put("lv", r.level.coerceIn(1, 50))
                put("amt", r.amount.coerceAtLeast(0L))
                put("lim", r.limit.coerceAtLeast(1))
                if (r.dayName.isNotBlank()) put("day", r.dayName.trim().take(24))
                if (r.promoCode.isNotBlank()) put("code", r.promoCode.trim().uppercase().take(32))
                if (r.requiredDeposit > 0L) put("dep", r.requiredDeposit)
            }
            arr.put(obj)
        }
        return JSONObject().put("rules", arr).toString()
    }

    companion object {
        fun fromJsonString(raw: String): RewardsTodayConfig {
            if (raw.isBlank()) return RewardsTodayConfig()
            return runCatching {
                val root = JSONObject(raw)
                val arr = root.optJSONArray("rules") ?: return RewardsTodayConfig()
                val parsed = buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val key = obj.optString("c", "").trim()
                        if (key.isEmpty()) continue
                        add(
                            RewardTodayRule(
                                categoryKey = key,
                                level = obj.optInt("lv", 1).coerceIn(1, 50),
                                amount = obj.optLong("amt", 0L).coerceAtLeast(0L),
                                limit = obj.optInt("lim", 1).coerceAtLeast(1),
                                dayName = obj.optString("day", "Wednesday").ifBlank { "Wednesday" },
                                promoCode = obj.optString("code", ""),
                                requiredDeposit = obj.optLong("dep", 2620L).coerceAtLeast(0L),
                            ),
                        )
                    }
                }
                RewardsTodayConfig(parsed)
            }.getOrDefault(RewardsTodayConfig())
        }
    }
}
