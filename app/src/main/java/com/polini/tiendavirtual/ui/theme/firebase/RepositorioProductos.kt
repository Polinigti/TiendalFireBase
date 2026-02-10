package com.polini.tiendavirtual.ui.theme.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.polini.tiendavirtual.ui.theme.data.ProductoFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class RepositorioProductos(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val coleccion = db.collection("productos")

    fun observarProductos(): Flow<List<ProductoFirestore>> = callbackFlow {
        val registro = coleccion.addSnapshotListener { snap, err ->
            if (err != null || snap == null) {
                trySend(emptyList())
                return@addSnapshotListener
            }

            val lista = snap.documents.map { doc ->
                val nombre = doc.getString("nombre") ?: ""
                val descripcion = doc.getString("descripcion") ?: ""
                val urlImagen = doc.getString("urlImagen") ?: ""


                val precio = doc.getDouble("precio")
                    ?: doc.getLong("precio")?.toDouble()
                    ?: 0.0

                ProductoFirestore(
                    id = doc.id,
                    nombre = nombre,
                    precio = precio,
                    descripcion = descripcion,
                    urlImagen = urlImagen
                )
            }

            trySend(lista)
        }

        awaitClose { registro.remove() }
    }

    fun agregarProducto(
        nombre: String,
        precio: Double,
        descripcion: String,
        urlImagen: String,
        onOk: () -> Unit,
        onError: (String) -> Unit
    ) {
        val producto = ProductoFirestore(
            nombre = nombre.trim(),
            precio = precio,
            descripcion = descripcion.trim(),
            urlImagen = urlImagen.trim()
        )

        coleccion.add(producto)
            .addOnSuccessListener { onOk() }
            .addOnFailureListener { e -> onError(e.message ?: "Error al agregar producto") }
    }

    fun borrarProducto(
        docId: String,
        onOk: () -> Unit,
        onError: (String) -> Unit
    ) {
        coleccion.document(docId).delete()
            .addOnSuccessListener { onOk() }
            .addOnFailureListener { e -> onError(e.message ?: "Error al borrar producto") }
    }

    fun actualizarProducto(
        docId: String,
        nuevoNombre: String,
        nuevoPrecio: Double,
        nuevaDescripcion: String,
        nuevaUrlImagen: String,
        onOk: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cambios = mapOf(
            "nombre" to nuevoNombre.trim(),
            "precio" to nuevoPrecio,
            "descripcion" to nuevaDescripcion.trim(),
            "urlImagen" to nuevaUrlImagen.trim()
        )

        coleccion.document(docId).update(cambios)
            .addOnSuccessListener { onOk() }
            .addOnFailureListener { e -> onError(e.message ?: "Error al actualizar producto") }
    }
}

