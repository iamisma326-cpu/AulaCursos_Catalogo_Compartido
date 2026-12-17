package pe.aulacursos

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h915dp")
class PantallasTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    private fun captura(nombre: String) {
        app.waitForIdle()
        app.runOnIdle {
            val vista = app.activity.window.decorView
            val imagen =
                android.graphics.Bitmap.createBitmap(
                    vista.width,
                    vista.height,
                    android.graphics.Bitmap.Config.ARGB_8888,
                )
            vista.draw(android.graphics.Canvas(imagen))
            val carpeta = java.io.File("build/evidencias")
            carpeta.mkdirs()
            java.io.File(carpeta, nombre + ".png").outputStream().use {
                imagen.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }

    private fun escribir(pos: Int, texto: String) {
        app.onAllNodes(hasSetTextAction())[pos].performTextInput(texto)
    }

    private fun esperarSalida(texto: String) {
        app.waitUntil(12000) { app.onAllNodesWithText(texto).fetchSemanticsNodes().isEmpty() }
    }

    private fun esperar(texto: String) {
        app.waitUntil(20000) { app.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun iniciar(usuario: String, clave: String) {
        captura("acceso")
        escribir(0, usuario)
        escribir(1, clave)
        app.onNodeWithText("Ingresar").performClick()
        esperar("Excel básico")
        captura(usuario)
    }

    @Test
    fun administradorCreaConsultaYEliminaBorrador() {
        iniciar("admin", "Aula1234")
        app.onNodeWithText("+ Curso").performClick()
        escribir(0, "Fotografía del grupo")
        escribir(1, "8")
        escribir(2, "30")
        escribir(3, "Iluminación y encuadre")
        app.onNodeWithText("Guardar curso").performScrollTo().performClick()
        esperarSalida("Guardar curso")
        esperar("Fotografía del grupo")
        app.onNodeWithText("Fotografía del grupo").performClick()
        esperar("Editar curso")
        captura("ficha")
        app.onNodeWithText("Atrás").performClick()
        app.onNodeWithText("Fotografía del grupo").performTouchInput { swipeLeft() }
        esperar("¿Eliminar este borrador?")
        app.onNodeWithText("Conservar").performClick()
        esperarSalida("Conservar")
        app.mainClock.advanceTimeBy(800)
        app.waitForIdle()
        app.onNodeWithText("Fotografía del grupo").assertExists()
        app.onNodeWithText("Fotografía del grupo").performTouchInput { swipeLeft() }
        esperar("¿Eliminar este borrador?")
        app.onNodeWithText("Eliminar").performClick()
        app.waitUntil(10000) {
            app.onAllNodesWithText("Fotografía del grupo").fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun administradorEditaClienteYCurso() {
        iniciar("admin", "Aula1234")
        app.onNodeWithText("Clientes").performClick()
        app.onNodeWithText("+ Cliente").performClick()
        escribir(0, "Sara")
        escribir(1, "sara")
        escribir(2, "Curso1234")
        app.onNodeWithText("Guardar cliente").performClick()
        esperarSalida("Guardar cliente")
        esperar("Sara")
        app.onAllNodesWithText("Editar")[0].performClick()
        app.onAllNodes(hasSetTextAction())[0].performTextReplacement("Sara Ruiz")
        app.onNodeWithText("Guardar cliente").performClick()
        esperarSalida("Guardar cliente")
        esperar("Sara Ruiz")
        captura("clientes")
        app.onAllNodesWithText("Eliminar")[0].performClick()
        app.onNode(hasText("Eliminar") and hasAnyAncestor(isDialog())).performClick()
        app.waitUntil(10000) { app.onAllNodesWithText("Sara Ruiz").fetchSemanticsNodes().isEmpty() }
        app.onNode(hasText("Catálogo") and hasClickAction()).performClick()
        app.onNodeWithText("Excel básico").performTouchInput { swipeRight() }
        esperar("Editar curso")
        captura("ficha")
        app.onNodeWithText("Editar curso").performClick()
        app.onAllNodes(hasSetTextAction())[2].performTextReplacement("40")
        app.onNodeWithText("Guardar curso").performScrollTo().performClick()
        esperar("S/ 40.00")
    }

    @Test
    fun clienteCompraYCancela() {
        iniciar("alex", "Curso1234")
        app.onNodeWithText("Excel básico").performClick()
        app.onNodeWithText("Comprar curso").performClick()
        app.onNodeWithText("Confirmar").performClick()
        esperar("Cancelar inscripción")
        captura("compra")
        app.onNodeWithText("Cancelar inscripción").performClick()
        app.onNodeWithText("Confirmar").performClick()
        esperar("Inscripción anterior cancelada")
    }
}
