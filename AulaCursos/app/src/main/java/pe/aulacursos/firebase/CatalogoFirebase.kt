package pe.aulacursos.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import java.util.Locale
import kotlinx.coroutines.tasks.await
import pe.aulacursos.Curso

class CatalogoFirebase(private val app: android.app.Application) {
    private suspend fun preparar() {
        if (com.google.firebase.FirebaseApp.getApps(app).isNotEmpty()) return
        val config = pe.aulacursos.retrofit.ClienteRest.api.configuracion()
        val clave = config?.claveWeb
        val id = config?.appIdAndroid
        require(!clave.isNullOrBlank() && !id.isNullOrBlank()) {
            "La publicación de este proyecto está pendiente de configuración."
        }
        val opciones =
            com.google.firebase.FirebaseOptions.Builder()
                .setProjectId("aulacursos-30274")
                .setApiKey(clave)
                .setApplicationId(id)
                .build()
        com.google.firebase.FirebaseApp.initializeApp(app, opciones)
    }

    private val auth
        get() = FirebaseAuth.getInstance()

    private val cursos
        get() = FirebaseFirestore.getInstance().collection("cursos")

    suspend fun acceder(correo: String, clave: String) {
        preparar()
        auth.signInWithEmailAndPassword(correo.trim(), clave).await()
    }

    suspend fun token(): String =
        requireNotNull(auth.currentUser?.getIdToken(false)?.await()?.token) {
            "Conecta tu cuenta de publicación."
        }

    fun salir() {
        auth.signOut()
    }

    suspend fun publicar(c: Curso) {
        cursos
            .document(c.codigo)
            .set(
                mapOf(
                    "nombre" to c.nombre,
                    "categoria" to c.categoria,
                    "descripcion" to c.descripcion,
                    "horas" to c.horas,
                    "centimos" to c.centimos,
                )
            )
            .await()
    }

    suspend fun descargar(): List<Curso> {
        preparar()
        return cursos.get(Source.SERVER).await().documents.map { doc ->
            Curso().apply {
                codigo = doc.id
                nombre = requireNotNull(doc.getString("nombre"))
                nombreNormalizado = nombre.trim().lowercase(Locale.ROOT)
                categoria = requireNotNull(doc.getString("categoria"))
                descripcion = requireNotNull(doc.getString("descripcion"))
                horas = requireNotNull(doc.getLong("horas")).toInt()
                centimos = requireNotNull(doc.getLong("centimos")).toInt()
                publicado = 1
            }
        }
    }
}
