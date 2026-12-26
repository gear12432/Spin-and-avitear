package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.SpinWinDatabase
import com.example.data.SpinWinRepository
import com.example.firebase.Spin567FirestoreRepository
import com.example.ui.Spin567App
import com.example.ui.auth.AuthStore
import com.example.ui.lobby.LobbyViewModel
import com.example.ui.theme.SpinWinTheme
import com.example.ui.viewmodel.SpinWinViewModel
import com.example.ui.viewmodel.SpinWinViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        val database = SpinWinDatabase.getInstance(applicationContext)
        val repository = SpinWinRepository(database)
        val spinWinFactory = SpinWinViewModelFactory(repository)
        val spinWinViewModel = ViewModelProvider(this, spinWinFactory)[SpinWinViewModel::class.java]
        val lobbyViewModel = ViewModelProvider(this)[LobbyViewModel::class.java]
        val authStore = AuthStore(applicationContext)
        val firestoreRepository = Spin567FirestoreRepository(applicationContext)

        setContent {
            SpinWinTheme {
                Spin567App(
                    lobbyViewModel = lobbyViewModel,
                    spinWinViewModel = spinWinViewModel,
                    authStore = authStore,
                    firestoreRepository = firestoreRepository,
                )
            }
        }
    }
}
