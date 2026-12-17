package pe.aulacursos;
import androidx.room.*;

@Entity(indices = {@Index(value = "nombreNormalizado", unique = true), @Index(value = "codigo", unique = true)})
public class Curso {
    @PrimaryKey(autoGenerate = true) public int id;
    public String nombre, nombreNormalizado, codigo, categoria, descripcion;
        @ColumnInfo(defaultValue = "0")
    public int publicado;
    public int centimos;
    @ColumnInfo(defaultValue = "0") public int horas;
}
