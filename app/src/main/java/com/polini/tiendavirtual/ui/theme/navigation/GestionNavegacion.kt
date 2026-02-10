package com.polini.tiendavirtual.ui.theme.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.google.firebase.auth.FirebaseAuth
import com.polini.tiendavirtual.auth.AuthViewModel
import com.polini.tiendavirtual.auth.PantallaLogin
import com.polini.tiendavirtual.auth.PantallaRegistro
import com.polini.tiendavirtual.ui.theme.pantalla.PantConfirmacion
import com.polini.tiendavirtual.ui.theme.pantalla.PantDetalleProducto
import com.polini.tiendavirtual.ui.theme.pantalla.pantHome

@Composable
fun GestionNavegacion(auth: FirebaseAuth) {

    val pilaNavegacion = rememberNavBackStack(Routes.Arranque)

    NavDisplay(
        backStack = pilaNavegacion,
        onBack = { pilaNavegacion.removeLastOrNull() },
        entryProvider = { key ->
            when (key) {

                is Routes.Arranque -> NavEntry(key) {
                    LaunchedEffect(Unit) {
                        pilaNavegacion.clear()
                        if (auth.currentUser != null) {
                            pilaNavegacion.add(Routes.Home)
                        } else {
                            pilaNavegacion.add(Routes.Login)
                        }
                    }
                }

                is Routes.Login -> NavEntry(key) {
                    val vm = remember { AuthViewModel(auth) }
                    val estado by vm.uiState.collectAsState()

                    PantallaLogin(
                        estado = estado,
                        onEmail = vm::cambiarEmail,
                        onPass = vm::cambiarPassword,
                        onLogin = {
                            vm.login {
                                pilaNavegacion.clear()
                                pilaNavegacion.add(Routes.Home)
                            }
                        },
                        onIrARegistro = { pilaNavegacion.add(Routes.Registro) },
                        onCerrarError = vm::limpiarError
                    )
                }

                is Routes.Registro -> NavEntry(key) {
                    val vm = remember { AuthViewModel(auth) }
                    val estado by vm.uiState.collectAsState()

                    PantallaRegistro(
                        estado = estado,
                        onEmail = vm::cambiarEmail,
                        onPass = vm::cambiarPassword,
                        onRegistro = {
                            vm.registrar {
                                pilaNavegacion.clear()
                                pilaNavegacion.add(Routes.Home)
                            }
                        },
                        onVolver = { pilaNavegacion.removeLastOrNull() },
                        onCerrarError = vm::limpiarError
                    )
                }

                is Routes.Home -> NavEntry(key) {
                    val email = auth.currentUser?.email ?: "usuario"

                    pantHome(
                        email = email,
                        cerrarSesion = {
                            auth.signOut()
                            pilaNavegacion.clear()
                            pilaNavegacion.add(Routes.Login)
                        },
                        navegaADetalles = { docId ->
                            pilaNavegacion.add(Routes.Detalle(docId))
                        }
                    )
                }

                is Routes.Detalle -> NavEntry(key) {
                    PantDetalleProducto(
                        docId = key.docId,
                        navegaAtras = { pilaNavegacion.removeLastOrNull() }
                    )
                }

                is Routes.Confirmacion -> NavEntry(key) {
                    PantConfirmacion(
                        volverATienda = {
                            pilaNavegacion.clear()
                            pilaNavegacion.add(Routes.Home)
                        }
                    )
                }

                else -> NavEntry(Routes.Error) {
                    Text("Error")
                }
            }
        }
    )
}



