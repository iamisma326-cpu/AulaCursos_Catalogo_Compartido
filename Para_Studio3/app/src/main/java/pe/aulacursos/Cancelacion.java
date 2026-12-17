package pe.aulacursos;
import android.arch.persistence.room.*;
@Entity(indices=@Index(value={"usuarioId","cursoId"}))
public class Cancelacion {
    @PrimaryKey(autoGenerate=true) public int id;
    public int usuarioId, cursoId, importe;
    public long fechaCompra, fechaCancelacion;
}
