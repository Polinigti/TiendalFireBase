package com.polini.tiendavirtual.ui.theme.pantalla

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantDetalleProducto(
    docId: String,
    navegaAtras: () -> Unit
) {
    val vm: HomeViewModel = viewModel()
    val estado by vm.uiState.collectAsState()

    val producto = estado.productos.firstOrNull { it.id == docId }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Detalle") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (producto == null) {
                Text("Producto no encontrado")
                Spacer(Modifier.height(10.dp))
                Button(onClick = navegaAtras) { Text("Atrás") }
                return@Column
            }


            AsyncImage(
                model = producto.urlImagen.ifBlank { null },
                contentDescription = producto.nombre,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )

            Text(producto.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(String.format("%.2f €", producto.precio), style = MaterialTheme.typography.titleMedium)

            Divider()

            Text("Descripción:", fontWeight = FontWeight.SemiBold)
            Text(producto.descripcion.ifBlank { "Sin descripción" })

            Spacer(Modifier.height(16.dp))

            Button(onClick = navegaAtras, modifier = Modifier.fillMaxWidth()) {
                Text("Volver")
            }
        }
    }
}




