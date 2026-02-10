package com.polini.tiendavirtual.ui.theme.data


data class ProductoFirestore(
    var id: String? = null,
    val nombre: String = "",
    val precio: Double = 0.0,
    val descripcion: String = "",
    val urlImagen: String = ""
)
