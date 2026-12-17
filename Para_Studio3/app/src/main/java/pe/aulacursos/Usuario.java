package pe.aulacursos;
import android.arch.persistence.room.*;

@Entity(indices = @Index(value = "usuario", unique = true))
public class Usuario {
    @PrimaryKey(autoGenerate = true) public int id;
    public String usuario;
    public String nombre;
    public String rol;
    public String sal;
    public String huella;
}
