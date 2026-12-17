package pe.aulacursos.navegar

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import pe.aulacursos.*
import pe.aulacursos.pantallas.*

sealed interface Destino : java.io.Serializable

object Inicio : Destino

object Catalogo : Destino

object Clientes : Destino

data class DatosCliente(val id: Int? = null) : Destino

object MisCursos : Destino

data class Ficha(val id: Int) : Destino

data class Formulario(val id: Int? = null) : Destino

data class Publicacion(val id: Int) : Destino

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Navegacion(vm: AulaViewModel = viewModel()) {
    val estado by vm.estado.collectAsState()
    val pila = remember {
        mutableStateListOf<Destino>(if (estado.usuario == null) Inicio else Catalogo)
    }
    val avisos = remember { SnackbarHostState() }
    val admin = estado.usuario?.rol == "admin"
    val actual = pila.last()
    fun volver() {
        if (!vm.estado.value.ocupado && pila.size > 1) pila.removeAt(pila.lastIndex)
    }
    fun ir(d: Destino) {
        if (!vm.estado.value.ocupado) pila.add(d)
    }
    fun seccion(d: Destino) {
        if (!vm.estado.value.ocupado) {
            pila.clear()
            pila.add(d)
        }
    }
    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            avisos.showSnackbar(it)
            vm.mensaje(null)
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AulaCursos", style = MaterialTheme.typography.headlineSmall) },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF123E36),
                        titleContentColor = Color.White,
                    ),
                navigationIcon = {
                    if (pila.size > 1)
                        TextButton(onClick = { volver() }) { Text("Atrás", color = Color.White) }
                },
                actions = {
                    if (estado.usuario != null)
                        TextButton(
                            enabled = !estado.ocupado,
                            onClick = {
                                vm.salir()
                                seccion(Inicio)
                            },
                        ) {
                            Text("Salir", color = Color.White)
                        }
                },
            )
        },
        snackbarHost = { SnackbarHost(avisos) },
        bottomBar = {
            if (actual == Catalogo || actual == MisCursos || actual == Clientes)
                BottomAppBar {
                    NavigationBarItem(
                        selected = actual == Catalogo,
                        onClick = { seccion(Catalogo) },
                        icon = { Icon(Icons.Default.List, contentDescription = null) },
                        label = { Text("Catálogo") },
                    )
                    NavigationBarItem(
                        selected = actual != Catalogo,
                        onClick = { seccion(if (admin) Clientes else MisCursos) },
                        icon = {
                            Icon(
                                if (admin) Icons.Default.Person else Icons.Default.Star,
                                contentDescription = null,
                            )
                        },
                        label = { Text(if (admin) "Clientes" else "Mis cursos") },
                    )
                }
        },
        floatingActionButton = {
            if (admin && (actual == Catalogo || actual == Clientes))
                ExtendedFloatingActionButton(
                    onClick = { ir(if (actual == Clientes) DatosCliente() else Formulario()) }
                ) {
                    Text(if (actual == Clientes) "+ Cliente" else "+ Curso")
                }
        },
    ) { margen ->
        Column(Modifier.fillMaxSize().padding(margen)) {
            if (estado.ocupado) LinearProgressIndicator(Modifier.fillMaxWidth())
            NavDisplay(
                backStack = pila,
                onBack = { volver() },
                entryProvider = { d ->
                    NavEntry(d) {
                        when (d) {
                            Inicio ->
                                Acceso { cuenta, clave ->
                                    vm.ingresar(cuenta, clave) { seccion(Catalogo) }
                                }
                            Clientes ->
                                ListaClientes(
                                    estado.clientes,
                                    { ir(DatosCliente(it)) },
                                    vm::eliminarCliente,
                                )
                            is DatosCliente ->
                                NuevoCliente(estado.clientes.find { it.id == d.id }) { n, u, c ->
                                    if (d.id == null) vm.cliente(n, u, c) { volver() }
                                    else vm.editarCliente(d.id, n, u) { volver() }
                                }
                            Catalogo,
                            MisCursos ->
                                ListaCursos(
                                    estado,
                                    d == MisCursos,
                                    admin,
                                    { ir(Ficha(it)) },
                                    { id -> vm.eliminar(id) },
                                    vm::actualizar,
                                )
                            is Ficha ->
                                estado.cursos
                                    .find { it.curso.id == d.id }
                                    ?.let { v ->
                                        Detalle(
                                            v,
                                            admin,
                                            estado.aviso,
                                            { ir(Formulario(d.id)) },
                                            { ir(Publicacion(d.id)) },
                                            { vm.eliminar(d.id) { volver() } },
                                            { cancelar -> vm.inscribir(v, cancelar) },
                                        )
                                    }
                            is Formulario ->
                                FormCurso(estado.cursos.find { it.curso.id == d.id }?.curso) {
                                    n,
                                    c,
                                    h,
                                    p,
                                    t ->
                                    vm.guardar(d.id, n, c, h, p, t) { volver() }
                                }
                            is Publicacion ->
                                Publicar { correo, clave, destacar ->
                                    vm.publicar(d.id, correo, clave, destacar) { volver() }
                                }
                        }
                    }
                },
            )
        }
    }
}
