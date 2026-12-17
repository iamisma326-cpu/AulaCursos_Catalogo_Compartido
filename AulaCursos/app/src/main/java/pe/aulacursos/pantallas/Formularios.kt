package pe.aulacursos.pantallas

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import pe.aulacursos.Curso
import pe.aulacursos.R

@Composable
fun FormularioSimple(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(titulo, style = MaterialTheme.typography.headlineMedium)
        contenido()
    }
}

@Composable
fun Campo(nombre: String, valor: String, cambiar: (String) -> Unit, secreto: Boolean = false) {
    OutlinedTextField(
        valor,
        cambiar,
        Modifier.fillMaxWidth(),
        label = { Text(nombre) },
        singleLine = true,
        visualTransformation =
            if (secreto) PasswordVisualTransformation() else VisualTransformation.None,
    )
}

@Composable
fun Acceso(entrar: (String, String) -> Unit) {
    var cuenta by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(R.drawable.portada_diseno, R.drawable.portada_hojas, R.drawable.portada_codigo)
                .forEach { portada ->
                    Image(
                        painterResource(portada),
                        null,
                        Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(20.dp)),
                    )
                }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Iniciar sesión",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Text("Ingresa con la cuenta que te asignó el administrador.")
        Campo("Usuario", cuenta, { cuenta = it })
        Campo("Contraseña", clave, { clave = it }, true)
        Button({ entrar(cuenta, clave) }, Modifier.fillMaxWidth().height(50.dp)) {
            Text("Ingresar")
        }
    }
}

@Composable
fun NuevoCliente(cliente: pe.aulacursos.Usuario?, guardar: (String, String, String) -> Unit) {
    var nombre by remember { mutableStateOf(cliente?.nombre.orEmpty()) }
    var usuario by remember { mutableStateOf(cliente?.usuario.orEmpty()) }
    var clave by remember { mutableStateOf("") }
    FormularioSimple(if (cliente == null) "Registrar cliente" else "Editar cliente") {
        Campo("Nombre completo", nombre, { nombre = it })
        Campo("Usuario", usuario, { usuario = it })
        if (cliente == null) Campo("Contraseña", clave, { clave = it }, true)
        Button({ guardar(nombre, usuario, clave) }) { Text("Guardar cliente") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormCurso(c: Curso?, guardar: (String, String, String, String, String) -> Unit) {
    var nombre by remember { mutableStateOf(c?.nombre.orEmpty()) }
    var categoria by remember { mutableStateOf(c?.categoria ?: "Ofimática") }
    var horas by remember { mutableStateOf(c?.horas?.toString().orEmpty()) }
    var precio by remember {
        mutableStateOf(
            c?.let { BigDecimal.valueOf(it.centimos.toLong(), 2).toPlainString() }.orEmpty()
        )
    }
    var descripcion by remember { mutableStateOf(c?.descripcion.orEmpty()) }
    var abierto by remember { mutableStateOf(false) }
    FormularioSimple(if (c == null) "Nuevo curso" else "Editar curso") {
        Campo("Nombre del curso", nombre, { nombre = it })
        ExposedDropdownMenuBox(abierto, { abierto = it }) {
            OutlinedTextField(
                categoria,
                {},
                Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
                readOnly = true,
                label = { Text("Área") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(abierto) },
            )
            ExposedDropdownMenu(abierto, { abierto = false }) {
                (listOf("Ofimática", "Diseño", "Programación", "General") + categoria)
                    .distinct()
                    .forEach {
                        DropdownMenuItem(
                            text = { Text(it) },
                            onClick = {
                                categoria = it
                                abierto = false
                            },
                        )
                    }
            }
        }
        Campo("Duración en horas", horas, { horas = it })
        Campo("Precio en soles", precio, { precio = it })
        OutlinedTextField(
            descripcion,
            { descripcion = it },
            Modifier.fillMaxWidth(),
            label = { Text("Qué aprenderás") },
        )
        Button({ guardar(nombre, categoria, horas, precio, descripcion) }) { Text("Guardar curso") }
    }
}

@Composable
fun Publicar(enviar: (String, String, Boolean) -> Unit) {
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var destacar by remember { mutableStateOf(false) }
    FormularioSimple("Publicar curso") {
        Text("Autoriza la publicación con la cuenta de tu grupo.")
        Campo("Correo de publicación", correo, { correo = it })
        Campo("Contraseña", clave, { clave = it }, true)
        Row {
            Checkbox(destacar, { destacar = it })
            Text("Destacar esta semana", Modifier.padding(top = 12.dp))
        }
        Button(
            { enviar(correo, clave, destacar) },
            enabled = correo.isNotBlank() && clave.isNotEmpty(),
        ) {
            Text("Publicar")
        }
    }
}
