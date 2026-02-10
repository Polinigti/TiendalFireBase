package com.polini.tiendavirtual.ui.theme.pantalla

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.polini.tiendavirtual.ui.theme.data.ProductoFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun pantHome(
    email: String,
    cerrarSesion: () -> Unit,
    navegaADetalles: (String) -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val estado by vm.uiState.collectAsState()


    var nombre by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var urlImagen by remember { mutableStateOf("") }

    // Diálogo editar
    var mostrarEditar by remember { mutableStateOf(false) }
    var productoEditar by remember { mutableStateOf<ProductoFirestore?>(null) }

    var editNombre by remember { mutableStateOf("") }
    var editPrecio by remember { mutableStateOf("") }
    var editDescripcion by remember { mutableStateOf("") }
    var editUrlImagen by remember { mutableStateOf("") }

    if (estado.error != null) {
        AlertDialog(
            onDismissRequest = vm::limpiarError,
            confirmButton = { TextButton(onClick = vm::limpiarError) { Text("OK") } },
            title = { Text("Aviso") },
            text = { Text(estado.error ?: "") }
        )
    }

    if (mostrarEditar && productoEditar != null) {
        AlertDialog(
            onDismissRequest = { mostrarEditar = false },
            title = { Text("Editar producto") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editNombre,
                        onValueChange = { editNombre = it },
                        label = { Text("Nombre del producto") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editPrecio,
                        onValueChange = { editPrecio = it },
                        label = { Text("Precio") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editDescripcion,
                        onValueChange = { editDescripcion = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editUrlImagen,
                        onValueChange = { editUrlImagen = it },
                        label = { Text("URL imagen") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val docId = productoEditar?.id ?: return@TextButton
                        vm.editar(
                            docId = docId,
                            nombre = editNombre,
                            precioTexto = editPrecio,
                            descripcion = editDescripcion,
                            urlImagen = editUrlImagen
                        )
                        mostrarEditar = false
                    }
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarEditar = false }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bienvenido $email") },
                actions = {
                    IconButton(onClick = cerrarSesion) {
                        Icon(Icons.Outlined.Logout, contentDescription = "Cerrar sesión")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del producto") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = precio,
                onValueChange = { precio = it },
                label = { Text("Precio") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = urlImagen,
                onValueChange = { urlImagen = it },
                label = { Text("URL imagen") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    vm.agregar(
                        nombre = nombre,
                        precioTexto = precio,
                        descripcion = descripcion,
                        urlImagen = urlImagen
                    )

                    nombre = ""
                    precio = ""
                    descripcion = ""
                    urlImagen = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar Producto")
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(estado.productos) { p ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AsyncImage(
                                model = p.urlImagen.ifBlank { null },
                                contentDescription = p.nombre,
                                modifier = Modifier.size(64.dp)
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.nombre, style = MaterialTheme.typography.titleMedium)
                                Text(String.format("%.2f €", p.precio), style = MaterialTheme.typography.bodySmall)
                            }

                            Row {
                                IconButton(onClick = { p.id?.let { navegaADetalles(it) } }) {
                                    Icon(Icons.Outlined.Search, contentDescription = "Ver detalles")
                                }
                                IconButton(
                                    onClick = {
                                        productoEditar = p
                                        editNombre = p.nombre
                                        editPrecio = p.precio.toString()
                                        editDescripcion = p.descripcion
                                        editUrlImagen = p.urlImagen
                                        mostrarEditar = true
                                    }
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Editar")
                                }
                                IconButton(onClick = { p.id?.let { vm.borrar(it) } }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Borrar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

