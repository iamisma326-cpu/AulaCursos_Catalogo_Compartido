package pe.aulacursos.local

import androidx.room.RoomDatabase
import androidx.room.util.getTotalChangedRows
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class Consultas_Impl(
  __db: RoomDatabase,
) : Consultas {
  private val __db: RoomDatabase
  init {
    this.__db = __db
  }

  public override suspend fun editarCliente(
    id: Int,
    nombre: String,
    cuenta: String,
  ): Int {
    val _sql: String = "UPDATE Usuario SET nombre=?, usuario=? WHERE id=? AND rol='cliente'"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, nombre)
        _argIndex = 2
        _stmt.bindText(_argIndex, cuenta)
        _argIndex = 3
        _stmt.bindLong(_argIndex, id.toLong())
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun eliminarCliente(id: Int): Int {
    val _sql: String = """
        |DELETE FROM Usuario WHERE id=? AND rol='cliente'
        |        AND NOT EXISTS (SELECT 1 FROM Compra WHERE usuarioId=?)
        |        AND NOT EXISTS (SELECT 1 FROM Cancelacion WHERE usuarioId=?)
        """.trimMargin()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, id.toLong())
        _argIndex = 3
        _stmt.bindLong(_argIndex, id.toLong())
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun eliminarBorrador(id: Int): Int {
    val _sql: String = """
        |DELETE FROM Curso WHERE id=? AND publicado IN (0,3)
        |        AND NOT EXISTS (SELECT 1 FROM Compra WHERE cursoId=?)
        |        AND NOT EXISTS (SELECT 1 FROM Cancelacion WHERE cursoId=?)
        """.trimMargin()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, id.toLong())
        _argIndex = 3
        _stmt.bindLong(_argIndex, id.toLong())
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
