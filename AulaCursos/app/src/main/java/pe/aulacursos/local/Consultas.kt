package pe.aulacursos.local

import androidx.room.Dao
import androidx.room.Query

@Dao
interface Consultas {
    @Query("UPDATE Usuario SET nombre=:nombre, usuario=:cuenta WHERE id=:id AND rol='cliente'")
    suspend fun editarCliente(id: Int, nombre: String, cuenta: String): Int

    @Query(
        """DELETE FROM Usuario WHERE id=:id AND rol='cliente'
        AND NOT EXISTS (SELECT 1 FROM Compra WHERE usuarioId=:id)
        AND NOT EXISTS (SELECT 1 FROM Cancelacion WHERE usuarioId=:id)"""
    )
    suspend fun eliminarCliente(id: Int): Int

    // Conservamos las fichas compartidas y las que forman parte de un historial.
    @Query(
        """DELETE FROM Curso WHERE id=:id AND publicado IN (0,3)
        AND NOT EXISTS (SELECT 1 FROM Compra WHERE cursoId=:id)
        AND NOT EXISTS (SELECT 1 FROM Cancelacion WHERE cursoId=:id)"""
    )
    suspend fun eliminarBorrador(id: Int): Int
}
