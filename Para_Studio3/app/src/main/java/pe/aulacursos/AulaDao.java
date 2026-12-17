package pe.aulacursos;
import android.arch.persistence.room.*;
import java.util.List;

@Dao
public interface AulaDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE) long importar(Curso curso);
    @Query("SELECT * FROM Curso WHERE codigo=:codigo") Curso porCodigo(String codigo);
    @Query("UPDATE Curso SET publicado=1 WHERE codigo=:codigo") void marcarPublicado(String codigo);
    @Update int actualizar(Curso curso);
    @Query("UPDATE OR IGNORE Curso SET nombre=:nombre, nombreNormalizado=:normalizado, categoria=:categoria, descripcion=:descripcion, horas=:horas, centimos=:centimos, publicado=1 WHERE codigo=:codigo AND publicado IN (0,1)")
    int aplicarFicha(String codigo,String nombre,String normalizado,String categoria,String descripcion,int horas,int centimos);
    @Query("SELECT * FROM Compra WHERE usuarioId=:usuario AND cursoId=:curso") Compra compra(int usuario,int curso);
    @Delete int quitar(Compra compra);
    @Insert void archivar(Cancelacion registro);
    @Insert long agregarUsuario(Usuario usuario);
    @Insert long agregarCurso(Curso curso);
    @Query("SELECT * FROM Usuario WHERE usuario = :cuenta LIMIT 1") Usuario buscarUsuario(String cuenta);
    @Query("SELECT * FROM Usuario WHERE rol = 'cliente' ORDER BY id DESC") List<Usuario> clientes();
    @Query("SELECT c.*, v.fecha AS fechaCompra, v.importe AS importeCompra, (SELECT MAX(fechaCancelacion) FROM Cancelacion WHERE usuarioId=:usuarioId AND cursoId=c.id) AS ultimaCancelacion FROM Curso c LEFT JOIN Compra v ON c.id=v.cursoId AND v.usuarioId=:usuarioId ORDER BY c.id DESC")
    List<VistaCurso> catalogo(int usuarioId);
    @Query("SELECT * FROM Curso WHERE id=:id") Curso curso(int id);
    @Insert(onConflict = OnConflictStrategy.IGNORE) long agregarCompra(Compra compra);
}
