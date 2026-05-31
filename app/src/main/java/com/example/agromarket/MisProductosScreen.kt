package com.example.agromarket

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.agromarket.model.Producto
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun MisProductosScreen(
    firestore: FirebaseFirestore,
    onVolver: () -> Unit
) {
    val productos = remember { mutableStateListOf<Producto>() }
    val context = LocalContext.current
    val productorId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    DisposableEffect(Unit) {
        val listener = firestore.collection("productos")
            .whereEqualTo("productorId", productorId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                productos.clear()

                snapshot?.documents?.forEach { doc ->
                    productos.add(
                        Producto(
                            id = doc.id,
                            nombre = doc.getString("nombre") ?: "",
                            descripcion = doc.getString("descripcion") ?: "",
                            precio = doc.getDouble("precio") ?: 0.0,
                            stock = doc.getLong("stock")?.toInt() ?: 0,
                            imagenUrl = doc.getString("imagenUrl") ?: "",
                            productorId = doc.getString("productorId") ?: ""
                        )
                    )
                }
            }

        onDispose {
            listener.remove()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("Mis Productos", fontSize = 28.sp)

        Spacer(modifier = Modifier.height(16.dp))

        if (productos.isEmpty()) {
            Text("No tienes productos publicados")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(productos) { producto ->
                    var stockTemporal = remember(producto.id, producto.stock) {
                        androidx.compose.runtime.mutableStateOf(producto.stock)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(producto.nombre, fontSize = 22.sp)

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(producto.descripcion)
                            Text("Precio: $${producto.precio}")
                            Text("Stock actual: ${producto.stock}")
                            Text("Nuevo stock: ${stockTemporal.value}")

                            Spacer(modifier = Modifier.height(8.dp))

                            Row {
                                Button(
                                    onClick = {
                                        if (stockTemporal.value > 0) {
                                            stockTemporal.value--
                                        }
                                    }
                                ) {
                                    Text("-")
                                }

                                Spacer(modifier = Modifier.padding(8.dp))

                                Button(
                                    onClick = {
                                        stockTemporal.value++
                                    }
                                ) {
                                    Text("+")
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    firestore.collection("productos")
                                        .document(producto.id)
                                        .update("stock", stockTemporal.value)
                                        .addOnSuccessListener {
                                            Toast.makeText(
                                                context,
                                                "Stock actualizado",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                        .addOnFailureListener {
                                            Toast.makeText(
                                                context,
                                                "Error al actualizar stock",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Guardar stock")
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}