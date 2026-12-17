package pe.aulacursos;
import androidx.room.*;
@Entity(indices=@Index(value={"usuarioId","cursoId"}))
public class Cancelacion {
    @PrimaryKey(autoGenerate=true) public int id;
    public int usuarioId, cursoId, importe;
    public long fechaCompra, fechaCancelacion;
}
