package com.example.firebase

import org.json.JSONArray
import org.json.JSONObject

/**
 * Live Admin-configured Invite Reward settings & 16-chest milestone rules.
 * Stored compactly inside Firestore document `upi_config/invite_rewards` (`qrImageData` JSON field)
 * so existing deployed rules allow instant public reads and admin-only writes with zero rule errors.
 */
data class InviteChestRule(
    val id: String,
    val playersRequired: Int,
    val rewardAmount: Long,
)

data class InviteRewardConfig(
    val inviteUrl: String = DEFAULT_INVITE_BASE_URL,
    val milestones: List<InviteChestRule> = DEFAULT_16_INVITE_CHESTS,
) {
    fun effectiveInviteUrl(): String = inviteUrl.trim().ifBlank { DEFAULT_INVITE_BASE_URL }

    fun buildShareUrl(referralCode: String): String {
        val base = effectiveInviteUrl()
        val code = referralCode.trim().ifBlank { "SPIN567VIP" }
        return when {
            base.contains("code=", ignoreCase = true) && (base.endsWith("=") || base.endsWith("&")) -> "$base$code"
            base.contains("code=", ignoreCase = true) -> base
            base.endsWith("?") -> "${base}code=$code"
            base.contains("?") -> "$base&code=$code"
            base.endsWith("/") -> "${base}?code=$code"
            else -> "$base/?code=$code"
        }
    }

    fun effectiveMilestones16(): List<InviteChestRule> {
        val cleaned = milestones
            .filter { it.playersRequired > 0 && it.rewardAmount >= 0L }
            .sortedBy { it.playersRequired }
            .distinctBy { it.playersRequired }
            .take(16)
        return if (cleaned.isNotEmpty()) cleaned else DEFAULT_16_INVITE_CHESTS
    }

    fun withRule(players: Int, amount: Long): InviteRewardConfig {
        val safePlayers = players.coerceAtLeast(1)
        val safeAmount = amount.coerceAtLeast(0L)
        val nextId = "m$safePlayers"
        val current = if (milestones.isEmpty()) DEFAULT_16_INVITE_CHESTS else milestones
        val updated = (current.filterNot { it.playersRequired == safePlayers } +
            InviteChestRule(id = nextId, playersRequired = safePlayers, rewardAmount = safeAmount))
            .sortedBy { it.playersRequired }
            .take(16)
        return copy(milestones = updated)
    }

    fun withoutRule(players: Int): InviteRewardConfig {
        val current = if (milestones.isEmpty()) DEFAULT_16_INVITE_CHESTS else milestones
        return copy(milestones = current.filterNot { it.playersRequired == players })
    }

    fun toJsonString(): String {
        val arr = JSONArray()
        effectiveMilestones16().forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("p", r.playersRequired)
                    put("a", r.rewardAmount)
                },
            )
        }
        return JSONObject()
            .put("url", effectiveInviteUrl())
            .put("items", arr)
            .toString()
    }

    companion object {
        const val DEFAULT_INVITE_BASE_URL = "https://spin567.app/?code="

        val DEFAULT_16_INVITE_CHESTS: List<InviteChestRule> = listOf(
            InviteChestRule("m1", 1, 60L),
            InviteChestRule("m2", 2, 70L),
            InviteChestRule("m3", 3, 80L),
            InviteChestRule("m4", 4, 100L),
            InviteChestRule("m5", 5, 130L),
            InviteChestRule("m7", 7, 150L),
            InviteChestRule("m9", 9, 150L),
            InviteChestRule("m11", 11, 180L),
            InviteChestRule("m13", 13, 210L),
            InviteChestRule("m15", 15, 240L),
            InviteChestRule("m20", 20, 300L),
            InviteChestRule("m25", 25, 400L),
            InviteChestRule("m30", 30, 600L),
            InviteChestRule("m35", 35, 700L),
            InviteChestRule("m40", 40, 800L),
            InviteChestRule("m50", 50, 1000L),
        )

        fun fromJsonString(raw: String): InviteRewardConfig {
            if (raw.isBlank()) return InviteRewardConfig()
            return runCatching {
                val root = JSONObject(raw)
                val url = root.optString("url", DEFAULT_INVITE_BASE_URL).ifBlank { DEFAULT_INVITE_BASE_URL }
                val arr = root.optJSONArray("items")
                val parsed = if (arr != null) {
                    buildList {
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            val players = obj.optInt("p", 0)
                            if (players <= 0) continue
                            val amt = obj.optLong("a", 0L).coerceAtLeast(0L)
                            val id = obj.optString("id", "m$players").ifBlank { "m$players" }
                            add(InviteChestRule(id = id, playersRequired = players, rewardAmount = amt))
                        }
                    }.sortedBy { it.playersRequired }.distinctBy { it.playersRequired }.take(16)
                } else {
                    emptyList()
                }
                InviteRewardConfig(
                    inviteUrl = url,
                    milestones = if (parsed.isNotEmpty()) parsed else DEFAULT_16_INVITE_CHESTS,
                )
            }.getOrDefault(InviteRewardConfig())
        }
    }
}
