package pe.aulacursos;
import android.arch.persistence.room.Embedded;
public class VistaCurso {
    @Embedded public Curso curso;
    public Long fechaCompra, ultimaCancelacion;
    public Integer importeCompra;
    public boolean comprado() { return fechaCompra != null; }
}
