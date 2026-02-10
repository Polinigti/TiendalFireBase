package com.polini.tiendavirtual.ui.theme.data

import androidx.annotation.DrawableRes

data class Producto(
    val id: Int,
    val nombre: String,
    val precio: Double,
    val descripcion: String,
    @DrawableRes val imagenRes: Int
)
