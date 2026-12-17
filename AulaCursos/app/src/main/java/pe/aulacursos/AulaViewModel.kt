package pe.aulacursos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import pe.aulacursos.firebase.CatalogoFirebase
import pe.aulacursos.retrofit.*

data class Estado(
    val usuario: Usuario? = null,
    val cursos: List<VistaCurso> = emptyList(),
    val clientes: List<Usuario> = emptyList(),
    val destacado: String = "",
    val aviso: Aviso? = null,
    val selecciones: Set<String> = emptySet(),
    val ocupado: Boolean = false,
    val mensaje: String? = null,
)

class AulaViewModel(app: Application) : AndroidViewModel(app) {
    private val bd = BaseAula.abrir(app)
    private val registro = Registro(bd)
    private val nube = CatalogoFirebase(app)
    private val configurado
        get() = FirebaseApp.getApps(getApplication<Application>()).isNotEmpty()

    private val interno = MutableStateFlow(Estado())
    val estado = interno.asStateFlow()

    private suspend fun <T> local(accion: () -> T): T = withContext(Dispatchers.IO) { accion() }

    private fun administrador() =
        check(interno.value.usuario?.rol == "admin") { "Se requiere administrador." }

    private suspend fun cargar(u: Usuario) {
        val cursos = local { bd.dao().catalogo(u.id) }
        val clientes = if (u.rol == "admin") local { bd.dao().clientes() } else emptyList()
        interno.value = interno.value.copy(usuario = u, cursos = cursos, clientes = clientes)
    }

    private fun ejecutar(fin: () -> Unit = {}, accion: suspend () -> Unit) {
        if (interno.value.ocupado) return
        interno.value = interno.value.copy(ocupado = true, mensaje = null)
        viewModelScope.launch {
            val resultado: Result<Unit> =
                try {
                    accion()
                    Result.success(Unit)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Result.failure(e)
                }
            interno.value = interno.value.copy(ocupado = false)
            resultado
                .onSuccess { fin() }
                .onFailure { mensaje(it.localizedMessage ?: "Operación pendiente.") }
        }
    }

    fun mensaje(texto: String?) {
        interno.value = interno.value.copy(mensaje = texto)
    }

    fun ingresar(cuenta: String, clave: String, fin: () -> Unit) =
        ejecutar(fin) {
            val u = local {
                registro.prepararDemo()
                registro.ingresar(cuenta, clave)
            }
            cargar(u)
        }

    fun salir() {
        if (configurado) nube.salir()
        interno.value = Estado()
    }

    fun cliente(nombre: String, cuenta: String, clave: String, fin: () -> Unit) =
        ejecutar(fin) {
            administrador()
            local { registro.registrar(nombre, cuenta, clave, "cliente") }
            cargar(interno.value.usuario!!)
            mensaje("Cliente registrado.")
        }

    fun editarCliente(id: Int, nombre: String, cuenta: String, fin: () -> Unit) =
        ejecutar(fin) {
            administrador()
            require(nombre.isNotBlank() && cuenta.trim().length >= 3) {
                "Revisa el nombre y el usuario."
            }
            try {
                check(
                    bd.consultas()
                        .editarCliente(
                            id,
                            nombre.trim(),
                            cuenta.trim().lowercase(java.util.Locale.ROOT),
                        ) == 1
                )
            } catch (e: android.database.sqlite.SQLiteConstraintException) {
                error("Ese usuario ya existe.")
            }
            cargar(interno.value.usuario!!)
            mensaje("Cliente actualizado.")
        }

    fun eliminarCliente(id: Int) = ejecutar {
        administrador()
        check(bd.consultas().eliminarCliente(id) == 1) {
            "Se conserva el cliente porque tiene historial."
        }
        cargar(interno.value.usuario!!)
        mensaje("Cliente eliminado.")
    }

    fun guardar(
        id: Int?,
        nombre: String,
        categoria: String,
        horas: String,
        precio: String,
        descripcion: String,
        fin: () -> Unit,
    ) =
        ejecutar(fin) {
            administrador()
            val centimos =
                precio.replace(',', '.').toBigDecimalOrNull()?.movePointRight(2)?.intValueExact()
                    ?: error("Escribe un precio válido.")
            val duracion = horas.toIntOrNull() ?: error("Escribe las horas enteras.")
            local {
                if (id == null)
                    registro.nuevoCurso(nombre, categoria, duracion, centimos, descripcion)
                else {
                    val c = bd.dao().curso(id)
                    registro.guardarFicha(
                        c,
                        c.codigo,
                        nombre,
                        categoria,
                        duracion,
                        centimos,
                        descripcion,
                    )
                }
            }
            cargar(interno.value.usuario!!)
            mensaje("Curso guardado en el equipo.")
        }

    fun eliminar(id: Int, fin: () -> Unit = {}) =
        ejecutar(fin) {
            administrador()
            check(bd.consultas().eliminarBorrador(id) == 1) {
                "Solo se eliminan borradores locales sin historial."
            }
            cargar(interno.value.usuario!!)
            mensaje("Curso eliminado.")
        }

    fun inscribir(v: VistaCurso, cancelar: Boolean) = ejecutar {
        val u = requireNotNull(interno.value.usuario)
        check(u.rol == "cliente")
        local {
            if (cancelar) registro.cancelar(u.id, v.curso.id)
            else registro.comprar(u.id, v.curso.id, v.curso.centimos)
        }
        cargar(u)
        mensaje(if (cancelar) "Inscripción cancelada." else "Compra registrada.")
    }

    fun publicar(id: Int, correo: String, clave: String, seleccion: Boolean, fin: () -> Unit) =
        ejecutar(fin) {
            administrador()
            nube.acceder(correo, clave)
            val c = local { bd.dao().curso(id) }
            nube.publicar(c)
            local { bd.dao().marcarPublicado(c.codigo) }
            cargar(interno.value.usuario!!)
            if (seleccion) {
                try {
                    ClienteRest.api.registrar(
                        "Bearer " + nube.token(),
                        Promocion(c.codigo, "Selección de la semana"),
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    error("El curso ya está publicado. La selección semanal está pendiente.")
                }
                interno.value =
                    interno.value.copy(
                        destacado = c.codigo,
                        selecciones = interno.value.selecciones + c.codigo,
                    )
            }
            mensaje("Curso publicado.")
        }

    fun actualizar() = ejecutar {
        val errores = mutableListOf<String>()
        try {
            val promos = ClienteRest.api.selecciones()
            interno.value =
                interno.value.copy(
                    destacado = promos.firstOrNull()?.codigo.orEmpty(),
                    selecciones = promos.map { it.codigo }.toSet(),
                )
        } catch (e: com.google.gson.JsonParseException) {
            errores.add("promoción")
        } catch (e: java.io.IOException) {
            errores.add("promoción")
        } catch (e: retrofit2.HttpException) {
            errores.add("promoción")
        }
        try {
            val aviso = ClienteRest.api.agenda()
            interno.value = interno.value.copy(aviso = aviso)
        } catch (e: java.io.IOException) {
            errores.add("agenda")
        } catch (e: retrofit2.HttpException) {
            errores.add("agenda")
        }
        run {
            try {
                val remotos = nube.descargar()
                local {
                    for (c in remotos) {
                        if (bd.dao().importar(c) == -1L)
                            bd.dao()
                                .aplicarFicha(
                                    c.codigo,
                                    c.nombre,
                                    c.nombreNormalizado,
                                    c.categoria,
                                    c.descripcion,
                                    c.horas,
                                    c.centimos,
                                )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errores.add("catálogo compartido")
            }
        }
        cargar(interno.value.usuario!!)
        mensaje(
            if (errores.isEmpty()) "Catálogo actualizado."
            else "Datos locales disponibles. Pendiente: " + errores.joinToString()
        )
    }
}
