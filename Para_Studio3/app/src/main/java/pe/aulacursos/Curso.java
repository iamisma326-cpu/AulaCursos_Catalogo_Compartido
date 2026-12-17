package pe.aulacursos;
import android.arch.persistence.room.*;

@Entity(indices = {@Index(value = "nombreNormalizado", unique = true), @Index(value = "codigo", unique = true)})
public class Curso {
    @PrimaryKey(autoGenerate = true) public int id;
    public String nombre, nombreNormalizado, codigo, categoria, descripcion;
        public int publicado;
    public int centimos;
    public int horas;
}
