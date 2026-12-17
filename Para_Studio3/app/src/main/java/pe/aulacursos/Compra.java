package pe.aulacursos;
import android.arch.persistence.room.*;
@Entity(primaryKeys={"usuarioId","cursoId"}, indices=@Index("cursoId"), foreignKeys={
    @ForeignKey(entity=Usuario.class,parentColumns="id",childColumns="usuarioId"),
    @ForeignKey(entity=Curso.class,parentColumns="id",childColumns="cursoId")})
public class Compra {
    public int usuarioId, cursoId;
    public long fecha;
    public int importe;
}
