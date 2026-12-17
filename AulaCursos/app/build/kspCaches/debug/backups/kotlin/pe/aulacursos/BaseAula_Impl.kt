package pe.aulacursos

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass
import pe.aulacursos.local.Consultas
import pe.aulacursos.local.Consultas_Impl

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class BaseAula_Impl : BaseAula() {
  private val _aulaDao: Lazy<AulaDao> = lazy {
    AulaDao_Impl(this)
  }

  private val _consultas: Lazy<Consultas> = lazy {
    Consultas_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(4,
        "8978a0021f7b3dda3f0f2c2ec1ae9882", "fc0745e6ac2e2352775e40f556209ee2") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `Usuario` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `usuario` TEXT, `nombre` TEXT, `rol` TEXT, `sal` TEXT, `huella` TEXT)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_Usuario_usuario` ON `Usuario` (`usuario`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `Curso` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT, `nombreNormalizado` TEXT, `codigo` TEXT, `categoria` TEXT, `descripcion` TEXT, `publicado` INTEGER NOT NULL DEFAULT 0, `centimos` INTEGER NOT NULL, `horas` INTEGER NOT NULL DEFAULT 0)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_Curso_nombreNormalizado` ON `Curso` (`nombreNormalizado`)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_Curso_codigo` ON `Curso` (`codigo`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `Compra` (`usuarioId` INTEGER NOT NULL, `cursoId` INTEGER NOT NULL, `fecha` INTEGER NOT NULL, `importe` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`usuarioId`, `cursoId`), FOREIGN KEY(`usuarioId`) REFERENCES `Usuario`(`id`) ON UPDATE NO ACTION ON DELETE NO ACTION , FOREIGN KEY(`cursoId`) REFERENCES `Curso`(`id`) ON UPDATE NO ACTION ON DELETE NO ACTION )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_Compra_cursoId` ON `Compra` (`cursoId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `Cancelacion` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `usuarioId` INTEGER NOT NULL, `cursoId` INTEGER NOT NULL, `importe` INTEGER NOT NULL, `fechaCompra` INTEGER NOT NULL, `fechaCancelacion` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_Cancelacion_usuarioId_cursoId` ON `Cancelacion` (`usuarioId`, `cursoId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '8978a0021f7b3dda3f0f2c2ec1ae9882')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `Usuario`")
        connection.execSQL("DROP TABLE IF EXISTS `Curso`")
        connection.execSQL("DROP TABLE IF EXISTS `Compra`")
        connection.execSQL("DROP TABLE IF EXISTS `Cancelacion`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsUsuario: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsUsuario.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUsuario.put("usuario", TableInfo.Column("usuario", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUsuario.put("nombre", TableInfo.Column("nombre", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUsuario.put("rol", TableInfo.Column("rol", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUsuario.put("sal", TableInfo.Column("sal", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUsuario.put("huella", TableInfo.Column("huella", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysUsuario: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesUsuario: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesUsuario.add(TableInfo.Index("index_Usuario_usuario", true, listOf("usuario"),
            listOf("ASC")))
        val _infoUsuario: TableInfo = TableInfo("Usuario", _columnsUsuario, _foreignKeysUsuario,
            _indicesUsuario)
        val _existingUsuario: TableInfo = read(connection, "Usuario")
        if (!_infoUsuario.equals(_existingUsuario)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |Usuario(pe.aulacursos.Usuario).
              | Expected:
              |""".trimMargin() + _infoUsuario + """
              |
              | Found:
              |""".trimMargin() + _existingUsuario)
        }
        val _columnsCurso: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCurso.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCurso.put("nombre", TableInfo.Column("nombre", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCurso.put("nombreNormalizado", TableInfo.Column("nombreNormalizado", "TEXT", false,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCurso.put("codigo", TableInfo.Column("codigo", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCurso.put("categoria", TableInfo.Column("categoria", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCurso.put("descripcion", TableInfo.Column("descripcion", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCurso.put("publicado", TableInfo.Column("publicado", "INTEGER", true, 0, "0",
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCurso.put("centimos", TableInfo.Column("centimos", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCurso.put("horas", TableInfo.Column("horas", "INTEGER", true, 0, "0",
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCurso: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCurso: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesCurso.add(TableInfo.Index("index_Curso_nombreNormalizado", true,
            listOf("nombreNormalizado"), listOf("ASC")))
        _indicesCurso.add(TableInfo.Index("index_Curso_codigo", true, listOf("codigo"),
            listOf("ASC")))
        val _infoCurso: TableInfo = TableInfo("Curso", _columnsCurso, _foreignKeysCurso,
            _indicesCurso)
        val _existingCurso: TableInfo = read(connection, "Curso")
        if (!_infoCurso.equals(_existingCurso)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |Curso(pe.aulacursos.Curso).
              | Expected:
              |""".trimMargin() + _infoCurso + """
              |
              | Found:
              |""".trimMargin() + _existingCurso)
        }
        val _columnsCompra: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCompra.put("usuarioId", TableInfo.Column("usuarioId", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCompra.put("cursoId", TableInfo.Column("cursoId", "INTEGER", true, 2, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCompra.put("fecha", TableInfo.Column("fecha", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCompra.put("importe", TableInfo.Column("importe", "INTEGER", true, 0, "0",
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCompra: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysCompra.add(TableInfo.ForeignKey("Usuario", "NO ACTION", "NO ACTION",
            listOf("usuarioId"), listOf("id")))
        _foreignKeysCompra.add(TableInfo.ForeignKey("Curso", "NO ACTION", "NO ACTION",
            listOf("cursoId"), listOf("id")))
        val _indicesCompra: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesCompra.add(TableInfo.Index("index_Compra_cursoId", false, listOf("cursoId"),
            listOf("ASC")))
        val _infoCompra: TableInfo = TableInfo("Compra", _columnsCompra, _foreignKeysCompra,
            _indicesCompra)
        val _existingCompra: TableInfo = read(connection, "Compra")
        if (!_infoCompra.equals(_existingCompra)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |Compra(pe.aulacursos.Compra).
              | Expected:
              |""".trimMargin() + _infoCompra + """
              |
              | Found:
              |""".trimMargin() + _existingCompra)
        }
        val _columnsCancelacion: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCancelacion.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCancelacion.put("usuarioId", TableInfo.Column("usuarioId", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCancelacion.put("cursoId", TableInfo.Column("cursoId", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCancelacion.put("importe", TableInfo.Column("importe", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsCancelacion.put("fechaCompra", TableInfo.Column("fechaCompra", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCancelacion.put("fechaCancelacion", TableInfo.Column("fechaCancelacion", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCancelacion: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCancelacion: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesCancelacion.add(TableInfo.Index("index_Cancelacion_usuarioId_cursoId", false,
            listOf("usuarioId", "cursoId"), listOf("ASC", "ASC")))
        val _infoCancelacion: TableInfo = TableInfo("Cancelacion", _columnsCancelacion,
            _foreignKeysCancelacion, _indicesCancelacion)
        val _existingCancelacion: TableInfo = read(connection, "Cancelacion")
        if (!_infoCancelacion.equals(_existingCancelacion)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |Cancelacion(pe.aulacursos.Cancelacion).
              | Expected:
              |""".trimMargin() + _infoCancelacion + """
              |
              | Found:
              |""".trimMargin() + _existingCancelacion)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "Usuario", "Curso", "Compra",
        "Cancelacion")
  }

  public override fun clearAllTables() {
    super.performClear(true, "Compra", "Usuario", "Curso", "Cancelacion")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(AulaDao::class, AulaDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(Consultas::class, Consultas_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun dao(): AulaDao? = _aulaDao.value

  public override fun consultas(): Consultas? = _consultas.value
}
