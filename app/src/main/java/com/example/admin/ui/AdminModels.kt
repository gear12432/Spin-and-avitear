package com.example.admin.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.vector.ImageVector

enum class AdminSection(
    val title: String,
    val icon: ImageVector,
    val gameId: String? = null,
) {
    DASHBOARD("Dashboard", Icons.Rounded.Dashboard),
    ALL_USERS("All Users", Icons.Rounded.Group),
    USER_DETAILS("User Details", Icons.Rounded.Person),
    GAMES("Games", Icons.Rounded.SportsEsports),
    ADD_GAME("Add Game", Icons.Rounded.AddCircle),
    SPIN_GAME("Spin Game", Icons.Rounded.Casino, gameId = "spin_game"),
    LOTTERY_GAME("Lottery Game", Icons.Rounded.ConfirmationNumber, gameId = "lottery_game"),
    TEEN_PATTI_GAME("Teen Patti Game", Icons.Rounded.Style, gameId = "teen_patti"),
    SLOTS_777_GAME("777 Game", Icons.AutoMirrored.Rounded.TrendingUp, gameId = "slots_777"),
    LOTUS_GAME("Lotus Game", Icons.Rounded.Spa, gameId = "lotus_game"),
    AVIATOR_GAME("Aviator Game", Icons.Rounded.FlightTakeoff, gameId = "aviator"),
    SLIDER("Slider", Icons.Rounded.ViewCarousel),
    ADD_SLIDER("Add Slider", Icons.Rounded.AddPhotoAlternate),
    CONTACT_US("Contact Us", Icons.Rounded.SupportAgent),
    APP_SETTING("App Setting", Icons.Rounded.Settings),
    APP_UPDATE("App Update", Icons.Rounded.SystemUpdate),
    ADD_MONEY("Add Money", Icons.Rounded.AddCard),
    ADD_UPI("Add UPI", Icons.Rounded.QrCode2),
    WITHDRAWAL("Withdrawal", Icons.Rounded.AccountBalanceWallet),
    VIP("VIP", Icons.Rounded.WorkspacePremium),
    ADD_PROMO_CODE("Add Promo Code", Icons.Rounded.LocalOffer),
}
