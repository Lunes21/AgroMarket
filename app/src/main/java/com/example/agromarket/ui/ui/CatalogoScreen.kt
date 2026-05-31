package com.example.agromarket

import android.widget.Toast
import androidx.compose.foundation.layout.Column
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
import coil.compose.AsyncImage
import com.example.agromarket.model.Producto
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CatalogoScreen(
    firestore: FirebaseFirestore,
    onVolver: () -> Unit
) {
    val productos = remember { mutableStateListOf<Producto>() }
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    DisposableEffect(Unit) {
        val listener = firestore.collection("productos")
            .whereGreaterThan("stock", 0)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }

                productos.clear()

                snapshot?.documents?.forEach { doc ->
                    val producto = Producto(
                        id = doc.id,
                        nombre = doc.getString("nombre") ?: "",
                        descripcion = doc.getString("descripcion") ?: "",
                        precio = doc.getDouble("precio") ?: 0.0,
                        stock = doc.getLong("stock")?.toInt() ?: 0,
                        imagenUrl = doc.getString("imagenUrl") ?: "",
                        productorId = doc.getString("productorId") ?: ""
                    )

                    productos.add(producto)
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
        Text("Catálogo de productos", fontSize = 28.sp)

        Spacer(modifier = Modifier.height(16.dp))

        if (productos.isEmpty()) {
            Text("No hay productos disponibles")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(productos) { producto ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            if (producto.imagenUrl.isNotBlank()) {
                                AsyncImage(
                                    model = producto.imagenUrl,
                                    contentDescription = producto.nombre,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            Text(
                                text = producto.nombre,
                                fontSize = 22.sp
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(producto.descripcion)

                            Spacer(modifier = Modifier.height(6.dp))

                            Text("Precio: $${producto.precio}")
                            Text("Stock: ${producto.stock}")

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    val compradorId = auth.currentUser?.uid ?: ""

                                    if (compradorId.isBlank()) {
                                        Toast.makeText(
                                            context,
                                            "Debes iniciar sesión",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        return@Button
                                    }

                                    val cantidad = 1
                                    val total = producto.precio * cantidad

                                    val fecha = SimpleDateFormat(
                                        "yyyy-MM-dd",
                                        Locale.getDefault()
                                    ).format(Date())

                                    val intencionCompra = hashMapOf(
                                        "productoId" to producto.id,
                                        "compradorId" to compradorId,
                                        "cantidad" to cantidad,
                                        "total" to total,
                                        "estatus" to "PENDIENTE",
                                        "fechaRegistro" to fecha
                                    )

                                    firestore.collection("intenciones_compra")
                                        .add(intencionCompra)
                                        .addOnSuccessListener {
                                            Toast.makeText(
                                                context,
                                                "Intención de compra registrada",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                        .addOnFailureListener {
                                            Toast.makeText(
                                                context,
                                                "Error al registrar compra",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Comprar")
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}