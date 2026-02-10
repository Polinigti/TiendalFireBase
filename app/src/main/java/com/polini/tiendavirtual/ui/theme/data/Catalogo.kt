package com.polini.tiendavirtual.ui.theme.data

import com.polini.tiendavirtual.R

object Catalogo {

    val productos: List<Producto> = listOf(
        Producto(
            id = 1,
            nombre = "Zapatillas Nike",
            precio = 99.99,
            descripcion = "Zapatillas cómodas para el día a día. Suela ligera y buen agarre.",
            imagenRes = R.drawable.zapas
        ),
        Producto(
            id = 2,
            nombre = "Camiseta Malaga CF",
            precio = 69.90,
            descripcion = "Camiseta oficial estilo retro. Tejido transpirable y ajuste clásico.",
            imagenRes = R.drawable.camiseta
        ),
        Producto(
            id = 3,
            nombre = "Gorra Malaga CF",
            precio = 15.00,
            descripcion = "Gorra con visera curva, cierre ajustable y bordado frontal.",
            imagenRes = R.drawable.gorra
        )
    )

    fun getById(id: Int): Producto? = productos.firstOrNull { it.id == id }

    fun imagenPorId(id: Int): Int = when (id) {
        1 -> R.drawable.zapas
        2 -> R.drawable.camiseta
        3 -> R.drawable.gorra
        else -> R.drawable.zapas
    }
}


