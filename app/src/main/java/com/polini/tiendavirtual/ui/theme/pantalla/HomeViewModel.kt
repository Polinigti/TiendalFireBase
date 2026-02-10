package com.polini.tiendavirtual.ui.theme.pantalla

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.polini.tiendavirtual.ui.theme.data.ProductoFirestore
import com.polini.tiendavirtual.ui.theme.firebase.RepositorioProductos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val productos: List<ProductoFirestore> = emptyList(),
    val error: String? = null
)

class HomeViewModel(
    private val repo: RepositorioProductos = RepositorioProductos()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        viewModelScope.launch {
            repo.observarProductos().collect { lista ->
                _uiState.update { it.copy(productos = lista) }
            }
        }
    }

    fun limpiarError() {
        _uiState.update { it.copy(error = null) }
    }

    fun agregar(nombre: String, precioTexto: String, descripcion: String, urlImagen: String) {
        val nombreOk = nombre.trim()
        val descripcionOk = descripcion.trim()
        val urlOk = urlImagen.trim()

        val precioOk = precioTexto.trim().toDoubleOrNull()
        if (nombreOk.isEmpty() || precioOk == null) {
            _uiState.update { it.copy(error = "Nombre obligatorio y precio válido") }
            return
        }

        repo.agregarProducto(
            nombre = nombreOk,
            precio = precioOk,
            descripcion = descripcionOk,
            urlImagen = urlOk,
            onOk = {},
            onError = { msg -> _uiState.update { it.copy(error = msg) } }
        )
    }

    fun borrar(docId: String) {
        repo.borrarProducto(
            docId = docId,
            onOk = {},
            onError = { msg -> _uiState.update { it.copy(error = msg) } }
        )
    }

    fun editar(docId: String, nombre: String, precioTexto: String, descripcion: String, urlImagen: String) {
        val nombreOk = nombre.trim()
        val descripcionOk = descripcion.trim()
        val urlOk = urlImagen.trim()

        val precioOk = precioTexto.trim().toDoubleOrNull()
        if (nombreOk.isEmpty() || precioOk == null) {
            _uiState.update { it.copy(error = "Nombre obligatorio y precio válido") }
            return
        }

        repo.actualizarProducto(
            docId = docId,
            nuevoNombre = nombreOk,
            nuevoPrecio = precioOk,
            nuevaDescripcion = descripcionOk,
            nuevaUrlImagen = urlOk,
            onOk = {},
            onError = { msg -> _uiState.update { it.copy(error = msg) } }
        )
    }
}


