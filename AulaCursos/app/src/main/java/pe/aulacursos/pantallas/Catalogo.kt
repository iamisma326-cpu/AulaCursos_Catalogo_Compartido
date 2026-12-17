package pe.aulacursos.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.math.BigDecimal
import pe.aulacursos.*
import pe.aulacursos.R

fun soles(centimos: Int) = "S/ " + BigDecimal.valueOf(centimos.toLong(), 2).toPlainString()

@Composable
fun ListaClientes(clientes: List<Usuario>, editar: (Int) -> Unit, eliminar: (Int) -> Unit) {
    var elegido by remember { mutableStateOf<Usuario?>(null) }
    elegido?.let { u ->
        AlertDialog(
            onDismissRequest = { elegido = null },
            title = { Text("¿Eliminar a " + u.nombre + "?") },
            text = { Text("Los clientes con historial se conservan.") },
            confirmButton = {
                TextButton({
                    elegido = null
                    eliminar(u.id)
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = { TextButton({ elegido = null }) { Text("Conservar") } },
        )
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { Text("Clientes registrados", style = MaterialTheme.typography.headlineMedium) }
        items(clientes, key = { it.id }) { u ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(u.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(u.usuario)
                    Row {
                        TextButton({ editar(u.id) }) { Text("Editar") }
                        TextButton({ elegido = u }) { Text("Eliminar") }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
fun ListaCursos(
    estado: Estado,
    compras: Boolean,
    admin: Boolean,
    abrir: (Int) -> Unit,
    eliminar: (Int) -> Unit,
    actualizar: () -> Unit,
) {
    var filtro by remember { mutableStateOf("") }
    var borrar by remember { mutableStateOf<Curso?>(null) }
    var recomendados by remember { mutableStateOf(false) }
    val lista =
        estado.cursos.filter {
            it.curso.nombre.contains(filtro.trim(), true) &&
                (!recomendados || it.curso.codigo in estado.selecciones) &&
                (!compras || it.comprado() || it.ultimaCancelacion != null)
        }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                if (compras) "Mis cursos" else "Catálogo",
                style = MaterialTheme.typography.headlineMedium,
            )
        }
        item {
            OutlinedTextField(
                filtro,
                { filtro = it },
                Modifier.fillMaxWidth(),
                label = { Text("Buscar curso") },
                singleLine = true,
            )
        }
        if (!compras && estado.selecciones.isNotEmpty())
            item {
                FilterChip(
                    recomendados,
                    { recomendados = !recomendados },
                    label = { Text("Recomendados") },
                )
            }
        if (admin)
            item {
                Text(
                    "Desliza a la derecha para consultar o a la izquierda para eliminar.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        if (lista.isEmpty())
            item {
                Text(if (compras) "Aquí aparecerán tus inscripciones." else "Sin coincidencias.")
            }
        items(lista, key = { it.curso.id }) { v ->
            val ficha: @Composable () -> Unit = {
                Card(
                    onClick = { abrir(v.curso.id) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Portada(v.curso)
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(v.curso.categoria, color = MaterialTheme.colorScheme.primary)
                            Text(
                                v.curso.nombre,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                "${v.curso.horas} h   ·   " +
                                    soles(
                                        if (compras && v.comprado()) v.importeCompra
                                        else v.curso.centimos
                                    )
                            )
                            if (estado.destacado == v.curso.codigo)
                                Text(
                                    "Selección de la semana",
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            if (compras)
                                Text(
                                    if (v.comprado()) "Inscripción activa" else "Cancelada",
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            if (admin)
                                Text(if (v.curso.publicado == 1) "Publicado" else "En este equipo")
                        }
                    }
                }
            }
            if (admin) Deslizable({ abrir(v.curso.id) }, { borrar = v.curso }, ficha) else ficha()
        }
        item {
            TextButton(onClick = actualizar, enabled = !estado.ocupado) {
                Text("Actualizar catálogo")
            }
        }
        item { Spacer(Modifier.height(64.dp)) }
    }
    borrar?.let { c ->
        AlertDialog(
            onDismissRequest = { borrar = null },
            title = { Text("¿Eliminar este borrador?") },
            text = { Text(c.nombre) },
            confirmButton = {
                TextButton({
                    borrar = null
                    eliminar(c.id)
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = { TextButton({ borrar = null }) { Text("Conservar") } },
        )
    }
}

@Composable
private fun Portada(c: Curso) {
    val (nombre, local) =
        when {
            c.categoria.contains("diseño", true) -> "diseno" to R.drawable.portada_diseno
            c.categoria.contains("program", true) -> "codigo" to R.drawable.portada_codigo
            else -> "hojas" to R.drawable.portada_hojas
        }
    AsyncImage(
        model = "https://aulacursos-api.vercel.app/portadas/" + nombre + ".png",
        contentDescription = null,
        modifier = Modifier.size(76.dp).clip(RoundedCornerShape(14.dp)),
        contentScale = ContentScale.Crop,
        placeholder = painterResource(local),
        error = painterResource(local),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Deslizable(
    consultar: () -> Unit,
    borrar: () -> Unit,
    contenido: @Composable () -> Unit,
) {
    val estado: SwipeToDismissBoxState =
        rememberSwipeToDismissBoxState(positionalThreshold = { it * 0.25f })
    LaunchedEffect(estado.currentValue) {
        when (estado.currentValue) {
            SwipeToDismissBoxValue.StartToEnd -> {
                consultar()
                estado.snapTo(SwipeToDismissBoxValue.Settled)
            }
            SwipeToDismissBoxValue.EndToStart -> {
                borrar()
                estado.snapTo(SwipeToDismissBoxValue.Settled)
            }
            else -> Unit
        }
    }
    SwipeToDismissBox(
        state = estado,
        backgroundContent = {
            val consulta = estado.dismissDirection == SwipeToDismissBoxValue.StartToEnd
            Box(
                Modifier.fillMaxSize()
                    .clearAndSetSemantics {}
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (consulta) Color(0xFFDAECE1) else Color(0xFFF8D8CE))
                    .padding(16.dp),
                contentAlignment = if (consulta) Alignment.CenterStart else Alignment.CenterEnd,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (consulta) Icons.Default.Search else Icons.Default.Delete,
                        contentDescription = null,
                    )
                    Text(if (consulta) "Consultar" else "Eliminar", Modifier.padding(start = 8.dp))
                }
            }
        },
    ) {
        contenido()
    }
}
