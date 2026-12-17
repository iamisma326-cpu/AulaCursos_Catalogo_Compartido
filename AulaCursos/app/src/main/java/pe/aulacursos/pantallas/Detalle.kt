package pe.aulacursos.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import pe.aulacursos.VistaCurso
import pe.aulacursos.retrofit.Aviso

@Composable
fun Detalle(
    v: VistaCurso,
    admin: Boolean,
    aviso: Aviso?,
    editar: () -> Unit,
    publicar: () -> Unit,
    eliminar: () -> Unit,
    inscribir: (Boolean) -> Unit,
) {
    val c = v.curso
    var confirmar by remember { mutableStateOf(false) }
    var quitar by remember { mutableStateOf(false) }
    var simular by remember { mutableStateOf(false) }
    FormularioSimple(c.nombre) {
        Text(
            c.categoria + "   ·   " + c.horas + " horas",
            color = MaterialTheme.colorScheme.primary,
        )
        Text(c.descripcion)
        Text(soles(c.centimos), style = MaterialTheme.typography.headlineSmall)
        if (
            aviso != null &&
                (aviso.codigo == c.codigo ||
                    (aviso.codigo == null &&
                        c.codigo == "EXCEL-BASICO" &&
                        aviso.tema.orEmpty().contains("Excel", true)))
        )
            Text(listOfNotNull(aviso.tema, aviso.fecha, aviso.modalidad).joinToString(" · "))
        if (admin) {
            Button(editar) { Text("Editar curso") }
            OutlinedButton(publicar) { Text("Publicar curso") }
            if (c.publicado == 0 || c.publicado == 3)
                TextButton({ quitar = true }) { Text("Eliminar borrador") }
        } else {
            if (v.comprado()) Text("Pagaste " + soles(v.importeCompra))
            if (!v.comprado() && v.ultimaCancelacion != null) Text("Inscripción anterior cancelada")
            Button({ confirmar = true }) {
                Text(if (v.comprado()) "Cancelar inscripción" else "Comprar curso")
            }
            TextButton({ simular = !simular }) { Text("Simular cuotas") }
            if (simular) Simulador(c.centimos)
        }
    }
    if (quitar)
        AlertDialog(
            onDismissRequest = { quitar = false },
            title = { Text("¿Eliminar este borrador?") },
            text = { Text(c.nombre) },
            confirmButton = {
                TextButton({
                    quitar = false
                    eliminar()
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = { TextButton({ quitar = false }) { Text("Conservar") } },
        )
    if (confirmar)
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text(if (v.comprado()) "¿Cancelar inscripción?" else "¿Confirmar compra?") },
            text = {
                Text(c.nombre + " · " + soles(if (v.comprado()) v.importeCompra else c.centimos))
            },
            confirmButton = {
                TextButton({
                    confirmar = false
                    inscribir(v.comprado())
                }) {
                    Text("Confirmar")
                }
            },
            dismissButton = { TextButton({ confirmar = false }) { Text("Volver") } },
        )
}

@Composable
private fun Simulador(precio: Int) {
    var cuotas by remember { mutableIntStateOf(6) }
    val tasa =
        when (cuotas) {
            6 -> 5
            12 -> 8
            else -> 10
        }
    var material by remember { mutableStateOf(false) }
    val totalBase = ((precio.toLong() * (100 + tasa) + 50) / 100).toInt()
    val total = totalBase + if (material) 1000 else 0
    val cuota = totalBase / cuotas
    Text("Ejercicio de cuotas · compra al contado en la app")
    Row(verticalAlignment = Alignment.CenterVertically) {
        listOf(6, 12, 18).forEach { n ->
            RadioButton(cuotas == n, { cuotas = n })
            Text(n.toString())
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(material, { material = it })
        Text("Material impreso · S/ 10.00 (simulado)")
    }
    Text("Recargo " + tasa + "% · Total " + soles(total))
    Text(
        (cuotas - 1).toString() +
            " cuotas de " +
            soles(cuota) +
            " y la última de " +
            soles(totalBase - cuota * (cuotas - 1))
    )
}
