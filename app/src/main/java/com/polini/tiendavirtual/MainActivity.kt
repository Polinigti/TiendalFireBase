package com.polini.tiendavirtual

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.google.firebase.auth.FirebaseAuth
import com.polini.tiendavirtual.ui.theme.Navigation3MovilesTheme
import com.polini.tiendavirtual.ui.theme.navigation.GestionNavegacion

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val auth = FirebaseAuth.getInstance()

        setContent {
            Navigation3MovilesTheme {
                GestionNavegacion(auth = auth)
            }
        }
    }
}

