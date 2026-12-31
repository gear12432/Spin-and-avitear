package com.example.ui.colorgame

import androidx.compose.ui.graphics.Color
import com.example.ui.teenpatti.HandCategory
import com.example.ui.teenpatti.PlayingCard
import com.example.ui.teenpatti.TeenPattiRules

/**
 * The 6 single-line betting boxes for the Queen 3-Card Color Game.
 * Exact multipliers requested: High Card 2x, Pair 3x, Color 4x, Sequence 5x, Pure Sequence 6x, Trail 10x.
 */
enum class ColorBetOption(
    val index: Int,
    val label: String,
    val shortLabel: String,
    val multiplier: Int,
    val cardHint: String,
    val baseColor: Color,
    val glowColor: Color,
    val handCategory: HandCategory,
) {
    HIGH_CARD(
        index = 0,
        label = "High Card",
        shortLabel = "HIGH\nCARD",
        multiplier = 2,
        cardHint = "A•7•3",
        baseColor = Color(0xFF1D4ED8),
        glowColor = Color(0xFF60A5FA),
        handCategory = HandCategory.HIGH_CARD,
    ),
    PAIR(
        index = 1,
        label = "Pair",
        shortLabel = "PAIR",
        multiplier = 3,
        cardHint = "K•K•4",
        baseColor = Color(0xFF0F766E),
        glowColor = Color(0xFF2DD4BF),
        handCategory = HandCategory.PAIR,
    ),
    COLOR(
        index = 2,
        label = "Color",
        shortLabel = "COLOR",
        multiplier = 4,
        cardHint = "♥•♥•♥",
        baseColor = Color(0xFFBE123C),
        glowColor = Color(0xFFFB7185),
        handCategory = HandCategory.COLOR,
    ),
    SEQUENCE(
        index = 3,
        label = "Sequence",
        shortLabel = "SEQ",
        multiplier = 5,
        cardHint = "7•6•5",
        baseColor = Color(0xFFB45309),
        glowColor = Color(0xFFFBBF24),
        handCategory = HandCategory.SEQUENCE,
    ),
    PURE_SEQUENCE(
        index = 4,
        label = "Pure Sequence",
        shortLabel = "PURE\nSEQ",
        multiplier = 6,
        cardHint = "♠Q•J•T",
        baseColor = Color(0xFF6D28D9),
        glowColor = Color(0xFFC084FC),
        handCategory = HandCategory.PURE_SEQUENCE,
    ),
    TRAIL(
        index = 5,
        label = "Trail",
        shortLabel = "TRAIL",
        multiplier = 10,
        cardHint = "A•A•A",
        baseColor = Color(0xFF9F1239),
        glowColor = Color(0xFFFFEA00),
        handCategory = HandCategory.TRAIL,
    );

    companion object {
        fun fromCategory(category: HandCategory): ColorBetOption =
            entries.firstOrNull { it.handCategory == category } ?: HIGH_CARD

        /**
         * Deals a crisp 3-card hand for the Color Game Queen table.
         * Uses a genuine shuffled 52-card deck so every outcome follows real Teen Patti odds.
         */
        fun dealThreeCardHand(): List<PlayingCard> =
            TeenPattiRules.createShuffledDeck().take(3)

        fun evaluateOption(cards: List<PlayingCard>): ColorBetOption =
            fromCategory(TeenPattiRules.evaluateHand(cards).category)
    }
}

enum class ColorGamePhase {
    DEALING,
    BETTING,   // 10-second live countdown with coin animations & box betting
    REVEALING, // Cards flipped face-up + winning box color highlight & glow + payout
}

data class ColorFlyingCoin(
    val id: Long,
    val targetBoxIndex: Int, // 0..5
    val isUserCoin: Boolean,
    val amount: Long,
)
