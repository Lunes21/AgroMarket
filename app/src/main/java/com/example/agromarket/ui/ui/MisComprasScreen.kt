package com.example.agromarket.ui.ui


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class Compra(
    val id: String = "",
    val productoId: String = "",
    val compradorId: String = "",
    val cantidad: Int = 0,
    val total: Double = 0.0,
    val estatus: String = "",
    val fechaRegistro: String = ""
)

@Composable
fun MisComprasScreen(
    firestore: FirebaseFirestore,
    onVolver: () -> Unit
) {

    val compras = remember {
        mutableStateListOf<Compra>()
    }

    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    DisposableEffect(Unit) {

        val listener = firestore.collection("intenciones_compra")
            .whereEqualTo("compradorId", uid)
            .addSnapshotListener { snapshot, error ->

                if (error != null) return@addSnapshotListener

                compras.clear()

                snapshot?.documents?.forEach { doc ->

                    compras.add(
                        Compra(
                            id = doc.id,
                            productoId = doc.getString("productoId") ?: "",
                            compradorId = doc.getString("compradorId") ?: "",
                            cantidad = doc.getLong("cantidad")?.toInt() ?: 0,
                            total = doc.getDouble("total") ?: 0.0,
                            estatus = doc.getString("estatus") ?: "",
                            fechaRegistro = doc.getString("fechaRegistro") ?: ""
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

        Text(
            text = "Mis Compras",
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (compras.isEmpty()) {

            Text("No tienes compras registradas")

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {

                items(compras) { compra ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text("Compra: ${compra.id}")

                            Spacer(
                                modifier = Modifier.height(6.dp)
                            )

                            Text("Cantidad: ${compra.cantidad}")

                            Text("Total: $${compra.total}")

                            Text("Estado: ${compra.estatus}")

                            Text("Fecha: ${compra.fechaRegistro}")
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