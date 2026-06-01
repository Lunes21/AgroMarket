package com.example.agromarket

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        enableEdgeToEdge()

        setContent {
            AgroMarketApp(auth, firestore)
        }
    }
}

@Composable
fun AgroMarketApp(
    auth: FirebaseAuth,
    firestore: FirebaseFirestore
) {
    var pantalla by remember { mutableStateOf("login") }
    var rolUsuario by remember { mutableStateOf("") }
    var uidUsuario by remember { mutableStateOf("") }

    when (pantalla) {
        "login" -> {
            LoginScreen(
                auth = auth,
                firestore = firestore,
                onIrRegistro = { pantalla = "registro" },
                onLoginExitoso = { rol ->
                    rolUsuario = rol
                    uidUsuario = auth.currentUser?.uid ?: ""
                    pantalla = "home"
                }
            )
        }

        "registro" -> {
            RegisterScreen(
                auth = auth,
                firestore = firestore,
                onVolverLogin = { pantalla = "login" }
            )
        }

        "home" -> {
            HomeScreen(
                rol = rolUsuario,
                onPublicarProducto = { pantalla = "publicar" },
                onVerCatalogo = { pantalla = "catalogo" },
                onVerMisCompras = { pantalla = "mis_compras" },
                onVerMisProductos = { pantalla = "mis_productos" },
                onCerrarSesion = {
                    auth.signOut()
                    rolUsuario = ""
                    uidUsuario = ""
                    pantalla = "login"
                }
            )
        }

        "publicar" -> {
            PublicarProductoScreen(
                firestore = firestore,
                productorId = uidUsuario,
                onVolver = { pantalla = "home" }
            )
        }

        "catalogo" -> {
            CatalogoScreen(
                firestore = firestore,
                onVolver = { pantalla = "home" }
            )
        }

        "mis_compras" -> {
            MisComprasScreen(
                firestore = firestore,
                onVolver = { pantalla = "home" }
            )
        }

        "mis_productos" -> {
            MisProductosScreen(
                firestore = firestore,
                onVolver = { pantalla = "home" }
            )
        }
    }
}

@Composable
fun LoginScreen(
    auth: FirebaseAuth,
    firestore: FirebaseFirestore,
    onIrRegistro: () -> Unit,
    onLoginExitoso: (String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("AgroMarket", fontSize = 32.sp)

        Spacer(modifier = Modifier.height(10.dp))

        Text("Iniciar sesión")

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    Toast.makeText(
                        context,
                        "Completa correo y contraseña",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@Button
                }

                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val uid = auth.currentUser?.uid ?: ""

                            firestore.collection("usuarios")
                                .document(uid)
                                .get()
                                .addOnSuccessListener { document ->
                                    val rol = document.getString("rol") ?: "COMPRADOR"

                                    Toast.makeText(
                                        context,
                                        "Bienvenido $rol",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    onLoginExitoso(rol)
                                }
                                .addOnFailureListener {
                                    Toast.makeText(
                                        context,
                                        "No se pudo leer el rol",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                        } else {
                            Toast.makeText(
                                context,
                                task.exception?.message ?: "Error al iniciar sesión",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Iniciar sesión")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onIrRegistro,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Crear cuenta")
        }
    }
}

@Composable
fun RegisterScreen(
    auth: FirebaseAuth,
    firestore: FirebaseFirestore,
    onVolverLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var comerciante by remember { mutableStateOf("") }
    var nombreNegocio by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var rolSeleccionado by remember { mutableStateOf("COMPRADOR") }

    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Crear cuenta", fontSize = 30.sp)

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = comerciante,
            onValueChange = { comerciante = it },
            label = { Text("Nombre del comerciante") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = nombreNegocio,
            onValueChange = { nombreNegocio = it },
            label = { Text("Nombre del negocio") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it },
            label = { Text("Teléfono") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Selecciona un rol", fontSize = 18.sp)

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = rolSeleccionado == "COMPRADOR",
                    onClick = null
                )

                TextButton(onClick = { rolSeleccionado = "COMPRADOR" }) {
                    Text("Comprador")
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = rolSeleccionado == "PRODUCTOR",
                    onClick = null
                )

                TextButton(onClick = { rolSeleccionado = "PRODUCTOR" }) {
                    Text("Productor")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                if (
                    email.isBlank() ||
                    password.isBlank() ||
                    comerciante.isBlank() ||
                    nombreNegocio.isBlank() ||
                    telefono.isBlank()
                ) {
                    Toast.makeText(
                        context,
                        "Completa todos los campos",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@Button
                }

                if (password.length < 6) {
                    Toast.makeText(
                        context,
                        "La contraseña debe tener mínimo 6 caracteres",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@Button
                }

                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val uid = auth.currentUser?.uid ?: ""

                            val usuario = hashMapOf(
                                "id" to uid,
                                "nombreNegocio" to nombreNegocio,
                                "comerciante" to comerciante,
                                "rol" to rolSeleccionado,
                                "telefono" to telefono
                            )

                            firestore.collection("usuarios")
                                .document(uid)
                                .set(usuario)
                                .addOnSuccessListener {
                                    Toast.makeText(
                                        context,
                                        "Usuario registrado como $rolSeleccionado",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    onVolverLogin()
                                }
                                .addOnFailureListener {
                                    Toast.makeText(
                                        context,
                                        "Error al guardar en Firestore",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                        } else {
                            Toast.makeText(
                                context,
                                task.exception?.message ?: "Error al registrar",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrarse")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onVolverLogin,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}

@Composable
fun HomeScreen(
    rol: String,
    onPublicarProducto: () -> Unit,
    onVerCatalogo: () -> Unit,
    onVerMisCompras: () -> Unit,
    onVerMisProductos: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val titulo = if (rol == "PRODUCTOR") {
        "Bienvenido Productor"
    } else {
        "Bienvenido Comprador"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("AgroMarket", fontSize = 32.sp)

        Spacer(modifier = Modifier.height(12.dp))

        Text(titulo, fontSize = 22.sp)

        Spacer(modifier = Modifier.height(30.dp))

        if (rol == "PRODUCTOR") {
            Button(
                onClick = onPublicarProducto,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Publicar producto")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onVerMisProductos,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Mis productos")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onVerMisProductos,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Inventario")
            }
        } else {
            Button(
                onClick = onVerCatalogo,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ver catálogo")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onVerMisCompras,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Mis compras")
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedButton(
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar sesión")
        }
    }
}

@Composable
fun PublicarProductoScreen(
    firestore: FirebaseFirestore,
    productorId: String,
    onVolver: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var imagenUrl by remember { mutableStateOf("") }

    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Publicar Producto", fontSize = 28.sp)

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre del producto") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = precio,
            onValueChange = { precio = it },
            label = { Text("Precio") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = stock,
            onValueChange = { stock = it },
            label = { Text("Stock") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = imagenUrl,
            onValueChange = { imagenUrl = it },
            label = { Text("URL de imagen") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (
                    nombre.isBlank() ||
                    descripcion.isBlank() ||
                    precio.isBlank() ||
                    stock.isBlank()
                ) {
                    Toast.makeText(
                        context,
                        "Completa los campos obligatorios",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@Button
                }

                val precioNumero = precio.toDoubleOrNull()
                val stockNumero = stock.toIntOrNull()

                if (precioNumero == null || stockNumero == null) {
                    Toast.makeText(
                        context,
                        "Precio y stock deben ser números",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@Button
                }

                val producto = hashMapOf(
                    "nombre" to nombre,
                    "descripcion" to descripcion,
                    "precio" to precioNumero,
                    "stock" to stockNumero,
                    "imagenUrl" to imagenUrl,
                    "productorId" to productorId
                )

                firestore.collection("productos")
                    .add(producto)
                    .addOnSuccessListener {
                        Toast.makeText(
                            context,
                            "Producto publicado",
                            Toast.LENGTH_SHORT
                        ).show()

                        onVolver()
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            context,
                            "Error al publicar producto",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar producto")
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}