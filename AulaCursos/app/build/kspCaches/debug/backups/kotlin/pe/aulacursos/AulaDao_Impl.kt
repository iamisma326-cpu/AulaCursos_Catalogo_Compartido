package pe.aulacursos

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.getTotalChangedRows
import androidx.room.util.performBlocking
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AulaDao_Impl(
  __db: RoomDatabase,
) : AulaDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfCurso: EntityInsertAdapter<Curso>

  private val __insertAdapterOfCancelacion: EntityInsertAdapter<Cancelacion>

  private val __insertAdapterOfUsuario: EntityInsertAdapter<Usuario>

  private val __insertAdapterOfCurso_1: EntityInsertAdapter<Curso>

  private val __insertAdapterOfCompra: EntityInsertAdapter<Compra>

  private val __deleteAdapterOfCompra: EntityDeleteOrUpdateAdapter<Compra>

  private val __updateAdapterOfCurso: EntityDeleteOrUpdateAdapter<Curso>
  init {
    this.__db = __db
    this.__insertAdapterOfCurso = object : EntityInsertAdapter<Curso>() {
      protected override fun createQuery(): String =
          "INSERT OR IGNORE INTO `Curso` (`id`,`nombre`,`nombreNormalizado`,`codigo`,`categoria`,`descripcion`,`publicado`,`centimos`,`horas`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Curso) {
        statement.bindLong(1, entity.id.toLong())
        val _tmpNombre: String? = entity.nombre
        if (_tmpNombre == null) {
          statement.bindNull(2)
        } else {
          statement.bindText(2, _tmpNombre)
        }
        val _tmpNombreNormalizado: String? = entity.nombreNormalizado
        if (_tmpNombreNormalizado == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpNombreNormalizado)
        }
        val _tmpCodigo: String? = entity.codigo
        if (_tmpCodigo == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpCodigo)
        }
        val _tmpCategoria: String? = entity.categoria
        if (_tmpCategoria == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpCategoria)
        }
        val _tmpDescripcion: String? = entity.descripcion
        if (_tmpDescripcion == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpDescripcion)
        }
        statement.bindLong(7, entity.publicado.toLong())
        statement.bindLong(8, entity.centimos.toLong())
        statement.bindLong(9, entity.horas.toLong())
      }
    }
    this.__insertAdapterOfCancelacion = object : EntityInsertAdapter<Cancelacion>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `Cancelacion` (`id`,`usuarioId`,`cursoId`,`importe`,`fechaCompra`,`fechaCancelacion`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Cancelacion) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindLong(2, entity.usuarioId.toLong())
        statement.bindLong(3, entity.cursoId.toLong())
        statement.bindLong(4, entity.importe.toLong())
        statement.bindLong(5, entity.fechaCompra)
        statement.bindLong(6, entity.fechaCancelacion)
      }
    }
    this.__insertAdapterOfUsuario = object : EntityInsertAdapter<Usuario>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `Usuario` (`id`,`usuario`,`nombre`,`rol`,`sal`,`huella`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Usuario) {
        statement.bindLong(1, entity.id.toLong())
        val _tmpUsuario: String? = entity.usuario
        if (_tmpUsuario == null) {
          statement.bindNull(2)
        } else {
          statement.bindText(2, _tmpUsuario)
        }
        val _tmpNombre: String? = entity.nombre
        if (_tmpNombre == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpNombre)
        }
        val _tmpRol: String? = entity.rol
        if (_tmpRol == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpRol)
        }
        val _tmpSal: String? = entity.sal
        if (_tmpSal == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpSal)
        }
        val _tmpHuella: String? = entity.huella
        if (_tmpHuella == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpHuella)
        }
      }
    }
    this.__insertAdapterOfCurso_1 = object : EntityInsertAdapter<Curso>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `Curso` (`id`,`nombre`,`nombreNormalizado`,`codigo`,`categoria`,`descripcion`,`publicado`,`centimos`,`horas`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Curso) {
        statement.bindLong(1, entity.id.toLong())
        val _tmpNombre: String? = entity.nombre
        if (_tmpNombre == null) {
          statement.bindNull(2)
        } else {
          statement.bindText(2, _tmpNombre)
        }
        val _tmpNombreNormalizado: String? = entity.nombreNormalizado
        if (_tmpNombreNormalizado == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpNombreNormalizado)
        }
        val _tmpCodigo: String? = entity.codigo
        if (_tmpCodigo == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpCodigo)
        }
        val _tmpCategoria: String? = entity.categoria
        if (_tmpCategoria == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpCategoria)
        }
        val _tmpDescripcion: String? = entity.descripcion
        if (_tmpDescripcion == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpDescripcion)
        }
        statement.bindLong(7, entity.publicado.toLong())
        statement.bindLong(8, entity.centimos.toLong())
        statement.bindLong(9, entity.horas.toLong())
      }
    }
    this.__insertAdapterOfCompra = object : EntityInsertAdapter<Compra>() {
      protected override fun createQuery(): String =
          "INSERT OR IGNORE INTO `Compra` (`usuarioId`,`cursoId`,`fecha`,`importe`) VALUES (?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Compra) {
        statement.bindLong(1, entity.usuarioId.toLong())
        statement.bindLong(2, entity.cursoId.toLong())
        statement.bindLong(3, entity.fecha)
        statement.bindLong(4, entity.importe.toLong())
      }
    }
    this.__deleteAdapterOfCompra = object : EntityDeleteOrUpdateAdapter<Compra>() {
      protected override fun createQuery(): String =
          "DELETE FROM `Compra` WHERE `usuarioId` = ? AND `cursoId` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Compra) {
        statement.bindLong(1, entity.usuarioId.toLong())
        statement.bindLong(2, entity.cursoId.toLong())
      }
    }
    this.__updateAdapterOfCurso = object : EntityDeleteOrUpdateAdapter<Curso>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `Curso` SET `id` = ?,`nombre` = ?,`nombreNormalizado` = ?,`codigo` = ?,`categoria` = ?,`descripcion` = ?,`publicado` = ?,`centimos` = ?,`horas` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Curso) {
        statement.bindLong(1, entity.id.toLong())
        val _tmpNombre: String? = entity.nombre
        if (_tmpNombre == null) {
          statement.bindNull(2)
        } else {
          statement.bindText(2, _tmpNombre)
        }
        val _tmpNombreNormalizado: String? = entity.nombreNormalizado
        if (_tmpNombreNormalizado == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpNombreNormalizado)
        }
        val _tmpCodigo: String? = entity.codigo
        if (_tmpCodigo == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpCodigo)
        }
        val _tmpCategoria: String? = entity.categoria
        if (_tmpCategoria == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpCategoria)
        }
        val _tmpDescripcion: String? = entity.descripcion
        if (_tmpDescripcion == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpDescripcion)
        }
        statement.bindLong(7, entity.publicado.toLong())
        statement.bindLong(8, entity.centimos.toLong())
        statement.bindLong(9, entity.horas.toLong())
        statement.bindLong(10, entity.id.toLong())
      }
    }
  }

  public override fun importar(curso: Curso?): Long = performBlocking(__db, false, true) {
      _connection ->
    val _result: Long = __insertAdapterOfCurso.insertAndReturnId(_connection, curso)
    _result
  }

  public override fun archivar(registro: Cancelacion?): Unit = performBlocking(__db, false, true) {
      _connection ->
    __insertAdapterOfCancelacion.insert(_connection, registro)
  }

  public override fun agregarUsuario(usuario: Usuario?): Long = performBlocking(__db, false, true) {
      _connection ->
    val _result: Long = __insertAdapterOfUsuario.insertAndReturnId(_connection, usuario)
    _result
  }

  public override fun agregarCurso(curso: Curso?): Long = performBlocking(__db, false, true) {
      _connection ->
    val _result: Long = __insertAdapterOfCurso_1.insertAndReturnId(_connection, curso)
    _result
  }

  public override fun agregarCompra(compra: Compra?): Long = performBlocking(__db, false, true) {
      _connection ->
    val _result: Long = __insertAdapterOfCompra.insertAndReturnId(_connection, compra)
    _result
  }

  public override fun quitar(compra: Compra?): Int = performBlocking(__db, false, true) {
      _connection ->
    var _result: Int = 0
    _result += __deleteAdapterOfCompra.handle(_connection, compra)
    _result
  }

  public override fun actualizar(curso: Curso?): Int = performBlocking(__db, false, true) {
      _connection ->
    var _result: Int = 0
    _result += __updateAdapterOfCurso.handle(_connection, curso)
    _result
  }

  public override fun porCodigo(codigo: String?): Curso? {
    val _sql: String = "SELECT * FROM Curso WHERE codigo=?"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        if (codigo == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, codigo)
        }
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNombre: Int = getColumnIndexOrThrow(_stmt, "nombre")
        val _columnIndexOfNombreNormalizado: Int = getColumnIndexOrThrow(_stmt, "nombreNormalizado")
        val _columnIndexOfCodigo: Int = getColumnIndexOrThrow(_stmt, "codigo")
        val _columnIndexOfCategoria: Int = getColumnIndexOrThrow(_stmt, "categoria")
        val _columnIndexOfDescripcion: Int = getColumnIndexOrThrow(_stmt, "descripcion")
        val _columnIndexOfPublicado: Int = getColumnIndexOrThrow(_stmt, "publicado")
        val _columnIndexOfCentimos: Int = getColumnIndexOrThrow(_stmt, "centimos")
        val _columnIndexOfHoras: Int = getColumnIndexOrThrow(_stmt, "horas")
        val _result: Curso?
        if (_stmt.step()) {
          _result = Curso()
          _result.id = _stmt.getLong(_columnIndexOfId).toInt()
          if (_stmt.isNull(_columnIndexOfNombre)) {
            _result.nombre = null
          } else {
            _result.nombre = _stmt.getText(_columnIndexOfNombre)
          }
          if (_stmt.isNull(_columnIndexOfNombreNormalizado)) {
            _result.nombreNormalizado = null
          } else {
            _result.nombreNormalizado = _stmt.getText(_columnIndexOfNombreNormalizado)
          }
          if (_stmt.isNull(_columnIndexOfCodigo)) {
            _result.codigo = null
          } else {
            _result.codigo = _stmt.getText(_columnIndexOfCodigo)
          }
          if (_stmt.isNull(_columnIndexOfCategoria)) {
            _result.categoria = null
          } else {
            _result.categoria = _stmt.getText(_columnIndexOfCategoria)
          }
          if (_stmt.isNull(_columnIndexOfDescripcion)) {
            _result.descripcion = null
          } else {
            _result.descripcion = _stmt.getText(_columnIndexOfDescripcion)
          }
          _result.publicado = _stmt.getLong(_columnIndexOfPublicado).toInt()
          _result.centimos = _stmt.getLong(_columnIndexOfCentimos).toInt()
          _result.horas = _stmt.getLong(_columnIndexOfHoras).toInt()
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun compra(usuario: Int, curso: Int): Compra? {
    val _sql: String = "SELECT * FROM Compra WHERE usuarioId=? AND cursoId=?"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, usuario.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, curso.toLong())
        val _columnIndexOfUsuarioId: Int = getColumnIndexOrThrow(_stmt, "usuarioId")
        val _columnIndexOfCursoId: Int = getColumnIndexOrThrow(_stmt, "cursoId")
        val _columnIndexOfFecha: Int = getColumnIndexOrThrow(_stmt, "fecha")
        val _columnIndexOfImporte: Int = getColumnIndexOrThrow(_stmt, "importe")
        val _result: Compra?
        if (_stmt.step()) {
          _result = Compra()
          _result.usuarioId = _stmt.getLong(_columnIndexOfUsuarioId).toInt()
          _result.cursoId = _stmt.getLong(_columnIndexOfCursoId).toInt()
          _result.fecha = _stmt.getLong(_columnIndexOfFecha)
          _result.importe = _stmt.getLong(_columnIndexOfImporte).toInt()
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun buscarUsuario(cuenta: String?): Usuario? {
    val _sql: String = "SELECT * FROM Usuario WHERE usuario = ? LIMIT 1"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        if (cuenta == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, cuenta)
        }
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfUsuario: Int = getColumnIndexOrThrow(_stmt, "usuario")
        val _columnIndexOfNombre: Int = getColumnIndexOrThrow(_stmt, "nombre")
        val _columnIndexOfRol: Int = getColumnIndexOrThrow(_stmt, "rol")
        val _columnIndexOfSal: Int = getColumnIndexOrThrow(_stmt, "sal")
        val _columnIndexOfHuella: Int = getColumnIndexOrThrow(_stmt, "huella")
        val _result: Usuario?
        if (_stmt.step()) {
          _result = Usuario()
          _result.id = _stmt.getLong(_columnIndexOfId).toInt()
          if (_stmt.isNull(_columnIndexOfUsuario)) {
            _result.usuario = null
          } else {
            _result.usuario = _stmt.getText(_columnIndexOfUsuario)
          }
          if (_stmt.isNull(_columnIndexOfNombre)) {
            _result.nombre = null
          } else {
            _result.nombre = _stmt.getText(_columnIndexOfNombre)
          }
          if (_stmt.isNull(_columnIndexOfRol)) {
            _result.rol = null
          } else {
            _result.rol = _stmt.getText(_columnIndexOfRol)
          }
          if (_stmt.isNull(_columnIndexOfSal)) {
            _result.sal = null
          } else {
            _result.sal = _stmt.getText(_columnIndexOfSal)
          }
          if (_stmt.isNull(_columnIndexOfHuella)) {
            _result.huella = null
          } else {
            _result.huella = _stmt.getText(_columnIndexOfHuella)
          }
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun clientes(): MutableList<Usuario?>? {
    val _sql: String = "SELECT * FROM Usuario WHERE rol = 'cliente' ORDER BY id DESC"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfUsuario: Int = getColumnIndexOrThrow(_stmt, "usuario")
        val _columnIndexOfNombre: Int = getColumnIndexOrThrow(_stmt, "nombre")
        val _columnIndexOfRol: Int = getColumnIndexOrThrow(_stmt, "rol")
        val _columnIndexOfSal: Int = getColumnIndexOrThrow(_stmt, "sal")
        val _columnIndexOfHuella: Int = getColumnIndexOrThrow(_stmt, "huella")
        val _result: MutableList<Usuario?> = mutableListOf()
        while (_stmt.step()) {
          val _item: Usuario?
          _item = Usuario()
          _item.id = _stmt.getLong(_columnIndexOfId).toInt()
          if (_stmt.isNull(_columnIndexOfUsuario)) {
            _item.usuario = null
          } else {
            _item.usuario = _stmt.getText(_columnIndexOfUsuario)
          }
          if (_stmt.isNull(_columnIndexOfNombre)) {
            _item.nombre = null
          } else {
            _item.nombre = _stmt.getText(_columnIndexOfNombre)
          }
          if (_stmt.isNull(_columnIndexOfRol)) {
            _item.rol = null
          } else {
            _item.rol = _stmt.getText(_columnIndexOfRol)
          }
          if (_stmt.isNull(_columnIndexOfSal)) {
            _item.sal = null
          } else {
            _item.sal = _stmt.getText(_columnIndexOfSal)
          }
          if (_stmt.isNull(_columnIndexOfHuella)) {
            _item.huella = null
          } else {
            _item.huella = _stmt.getText(_columnIndexOfHuella)
          }
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun catalogo(usuarioId: Int): MutableList<VistaCurso?>? {
    val _sql: String =
        "SELECT c.*, v.fecha AS fechaCompra, v.importe AS importeCompra, (SELECT MAX(fechaCancelacion) FROM Cancelacion WHERE usuarioId=? AND cursoId=c.id) AS ultimaCancelacion FROM Curso c LEFT JOIN Compra v ON c.id=v.cursoId AND v.usuarioId=? ORDER BY c.id DESC"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, usuarioId.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, usuarioId.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNombre: Int = getColumnIndexOrThrow(_stmt, "nombre")
        val _columnIndexOfNombreNormalizado: Int = getColumnIndexOrThrow(_stmt, "nombreNormalizado")
        val _columnIndexOfCodigo: Int = getColumnIndexOrThrow(_stmt, "codigo")
        val _columnIndexOfCategoria: Int = getColumnIndexOrThrow(_stmt, "categoria")
        val _columnIndexOfDescripcion: Int = getColumnIndexOrThrow(_stmt, "descripcion")
        val _columnIndexOfPublicado: Int = getColumnIndexOrThrow(_stmt, "publicado")
        val _columnIndexOfCentimos: Int = getColumnIndexOrThrow(_stmt, "centimos")
        val _columnIndexOfHoras: Int = getColumnIndexOrThrow(_stmt, "horas")
        val _columnIndexOfFechaCompra: Int = getColumnIndexOrThrow(_stmt, "fechaCompra")
        val _columnIndexOfImporteCompra: Int = getColumnIndexOrThrow(_stmt, "importeCompra")
        val _columnIndexOfUltimaCancelacion: Int = getColumnIndexOrThrow(_stmt, "ultimaCancelacion")
        val _result: MutableList<VistaCurso?> = mutableListOf()
        while (_stmt.step()) {
          val _item: VistaCurso?
          val _tmpCurso: Curso?
          if (!(_stmt.isNull(_columnIndexOfId) && _stmt.isNull(_columnIndexOfNombre) &&
              _stmt.isNull(_columnIndexOfNombreNormalizado) && _stmt.isNull(_columnIndexOfCodigo) &&
              _stmt.isNull(_columnIndexOfCategoria) && _stmt.isNull(_columnIndexOfDescripcion) &&
              _stmt.isNull(_columnIndexOfPublicado) && _stmt.isNull(_columnIndexOfCentimos) &&
              _stmt.isNull(_columnIndexOfHoras))) {
            _tmpCurso = Curso()
            _tmpCurso.id = _stmt.getLong(_columnIndexOfId).toInt()
            if (_stmt.isNull(_columnIndexOfNombre)) {
              _tmpCurso.nombre = null
            } else {
              _tmpCurso.nombre = _stmt.getText(_columnIndexOfNombre)
            }
            if (_stmt.isNull(_columnIndexOfNombreNormalizado)) {
              _tmpCurso.nombreNormalizado = null
            } else {
              _tmpCurso.nombreNormalizado = _stmt.getText(_columnIndexOfNombreNormalizado)
            }
            if (_stmt.isNull(_columnIndexOfCodigo)) {
              _tmpCurso.codigo = null
            } else {
              _tmpCurso.codigo = _stmt.getText(_columnIndexOfCodigo)
            }
            if (_stmt.isNull(_columnIndexOfCategoria)) {
              _tmpCurso.categoria = null
            } else {
              _tmpCurso.categoria = _stmt.getText(_columnIndexOfCategoria)
            }
            if (_stmt.isNull(_columnIndexOfDescripcion)) {
              _tmpCurso.descripcion = null
            } else {
              _tmpCurso.descripcion = _stmt.getText(_columnIndexOfDescripcion)
            }
            _tmpCurso.publicado = _stmt.getLong(_columnIndexOfPublicado).toInt()
            _tmpCurso.centimos = _stmt.getLong(_columnIndexOfCentimos).toInt()
            _tmpCurso.horas = _stmt.getLong(_columnIndexOfHoras).toInt()
          } else {
            _tmpCurso = null
          }
          _item = VistaCurso()
          if (_stmt.isNull(_columnIndexOfFechaCompra)) {
            _item.fechaCompra = null
          } else {
            _item.fechaCompra = _stmt.getLong(_columnIndexOfFechaCompra)
          }
          if (_stmt.isNull(_columnIndexOfImporteCompra)) {
            _item.importeCompra = null
          } else {
            _item.importeCompra = _stmt.getLong(_columnIndexOfImporteCompra).toInt()
          }
          if (_stmt.isNull(_columnIndexOfUltimaCancelacion)) {
            _item.ultimaCancelacion = null
          } else {
            _item.ultimaCancelacion = _stmt.getLong(_columnIndexOfUltimaCancelacion)
          }
          _item.curso = _tmpCurso
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun curso(id: Int): Curso? {
    val _sql: String = "SELECT * FROM Curso WHERE id=?"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNombre: Int = getColumnIndexOrThrow(_stmt, "nombre")
        val _columnIndexOfNombreNormalizado: Int = getColumnIndexOrThrow(_stmt, "nombreNormalizado")
        val _columnIndexOfCodigo: Int = getColumnIndexOrThrow(_stmt, "codigo")
        val _columnIndexOfCategoria: Int = getColumnIndexOrThrow(_stmt, "categoria")
        val _columnIndexOfDescripcion: Int = getColumnIndexOrThrow(_stmt, "descripcion")
        val _columnIndexOfPublicado: Int = getColumnIndexOrThrow(_stmt, "publicado")
        val _columnIndexOfCentimos: Int = getColumnIndexOrThrow(_stmt, "centimos")
        val _columnIndexOfHoras: Int = getColumnIndexOrThrow(_stmt, "horas")
        val _result: Curso?
        if (_stmt.step()) {
          _result = Curso()
          _result.id = _stmt.getLong(_columnIndexOfId).toInt()
          if (_stmt.isNull(_columnIndexOfNombre)) {
            _result.nombre = null
          } else {
            _result.nombre = _stmt.getText(_columnIndexOfNombre)
          }
          if (_stmt.isNull(_columnIndexOfNombreNormalizado)) {
            _result.nombreNormalizado = null
          } else {
            _result.nombreNormalizado = _stmt.getText(_columnIndexOfNombreNormalizado)
          }
          if (_stmt.isNull(_columnIndexOfCodigo)) {
            _result.codigo = null
          } else {
            _result.codigo = _stmt.getText(_columnIndexOfCodigo)
          }
          if (_stmt.isNull(_columnIndexOfCategoria)) {
            _result.categoria = null
          } else {
            _result.categoria = _stmt.getText(_columnIndexOfCategoria)
          }
          if (_stmt.isNull(_columnIndexOfDescripcion)) {
            _result.descripcion = null
          } else {
            _result.descripcion = _stmt.getText(_columnIndexOfDescripcion)
          }
          _result.publicado = _stmt.getLong(_columnIndexOfPublicado).toInt()
          _result.centimos = _stmt.getLong(_columnIndexOfCentimos).toInt()
          _result.horas = _stmt.getLong(_columnIndexOfHoras).toInt()
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun marcarPublicado(codigo: String?) {
    val _sql: String = "UPDATE Curso SET publicado=1 WHERE codigo=?"
    return performBlocking(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        if (codigo == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, codigo)
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun aplicarFicha(
    codigo: String?,
    nombre: String?,
    normalizado: String?,
    categoria: String?,
    descripcion: String?,
    horas: Int,
    centimos: Int,
  ): Int {
    val _sql: String =
        "UPDATE OR IGNORE Curso SET nombre=?, nombreNormalizado=?, categoria=?, descripcion=?, horas=?, centimos=?, publicado=1 WHERE codigo=? AND publicado IN (0,1)"
    return performBlocking(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        if (nombre == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, nombre)
        }
        _argIndex = 2
        if (normalizado == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, normalizado)
        }
        _argIndex = 3
        if (categoria == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, categoria)
        }
        _argIndex = 4
        if (descripcion == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, descripcion)
        }
        _argIndex = 5
        _stmt.bindLong(_argIndex, horas.toLong())
        _argIndex = 6
        _stmt.bindLong(_argIndex, centimos.toLong())
        _argIndex = 7
        if (codigo == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, codigo)
        }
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
