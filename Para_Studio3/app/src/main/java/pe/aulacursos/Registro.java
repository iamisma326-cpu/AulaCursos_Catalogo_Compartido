package pe.aulacursos;
import android.database.sqlite.SQLiteConstraintException;
import android.util.Base64;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Locale;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class Registro {
    private final BaseAula base;
    final AulaDao dao;
    Registro(BaseAula b) { base = b; dao = b.dao(); }

    void prepararDemo() {
        base.runInTransaction(() -> {
            if (dao.buscarUsuario("admin") == null) {
                registrar("Administrador", "admin", "Aula1234", "admin");
                registrar("Alex", "alex", "Curso1234", "cliente");
                crearCurso("EXCEL-BASICO","Excel básico","Ofimática",12,2500,"Organiza datos, usa fórmulas y prepara un reporte de ventas.");
                crearCurso("DISENO-GRAFICO","Diseño gráfico","Diseño",16,3500,"Combina tipografía y color para crear un afiche digital.");
                crearCurso("JAVA-INICIAL","Programación en Java","Programación",20,4500,"Practica variables, decisiones y ciclos con ejercicios de consola.");
            }
        });
    }
    private static String normalizar(String s) { return s.trim().toLowerCase(Locale.ROOT); }
    private static byte[] huella(String clave, byte[] sal) {
        PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), sal, 100000, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).getEncoded(); }
        catch (java.security.GeneralSecurityException e) { throw new IllegalStateException("No se pudo validar la clave.", e); }
        finally { spec.clearPassword(); }
    }
    Usuario ingresar(String usuario, String clave) {
        Usuario u = dao.buscarUsuario(normalizar(usuario));
        if (u == null || !MessageDigest.isEqual(Base64.decode(u.huella, 0), huella(clave, Base64.decode(u.sal, 0))))
            throw new IllegalArgumentException("Usuario o clave incorrectos.");
        return u;
    }
    void registrar(String nombre, String cuenta, String clave, String rol) {
        if (nombre.trim().isEmpty() || cuenta.trim().length() < 3 || clave.length() < 6)
            throw new IllegalArgumentException("Completa el nombre, usuario (mínimo 3) y clave (mínimo 6).");
        byte[] sal = new byte[16]; new SecureRandom().nextBytes(sal);
        Usuario u = new Usuario(); u.nombre = nombre.trim(); u.usuario = normalizar(cuenta); u.rol = rol;
        u.sal = Base64.encodeToString(sal, Base64.NO_WRAP);
        u.huella = Base64.encodeToString(huella(clave, sal), Base64.NO_WRAP);
        try { dao.agregarUsuario(u); }
        catch (SQLiteConstraintException e) { throw new IllegalArgumentException("Ese usuario ya existe."); }
    }
    void nuevoCurso(String nombre, String categoria, int horas, int centimos, String descripcion) {
        crearCurso("CUR-" + java.util.UUID.randomUUID().toString(), nombre, categoria, horas, centimos, descripcion);
    }
    private void crearCurso(String codigo, String nombre, String categoria, int horas, int centimos, String descripcion) {
        guardarFicha(new Curso(), codigo, nombre, categoria, horas, centimos, descripcion);
    }
    void guardarFicha(Curso c,String codigo,String nombre,String categoria,int horas,int centimos,String descripcion) {
        if (nombre.trim().isEmpty() || categoria.trim().isEmpty() || descripcion.trim().isEmpty()
                || horas < 1 || horas > 2000 || centimos < 1 || centimos > 9999999)
            throw new IllegalArgumentException("Completa todos los datos. Revisa las horas y el precio.");
        c.nombre=nombre.trim(); c.nombreNormalizado=normalizar(nombre); c.codigo=codigo;
        c.categoria=categoria.trim(); c.horas=horas; c.centimos=centimos; c.descripcion=descripcion.trim();
        try {
            if (c.id == 0) dao.agregarCurso(c);
            else { c.publicado=2; dao.actualizar(c); }
        }
        catch (SQLiteConstraintException e) { throw new IllegalArgumentException("Ya existe un curso con ese nombre."); }
    }
    void cancelar(int usuario, int curso) {
        base.runInTransaction(() -> {
            Compra compra = dao.compra(usuario,curso);
            if (compra == null) throw new IllegalArgumentException("La inscripción ya está cancelada.");
            Cancelacion registro = new Cancelacion();
            registro.usuarioId=usuario; registro.cursoId=curso; registro.importe=compra.importe;
            registro.fechaCompra=compra.fecha; registro.fechaCancelacion=System.currentTimeMillis();
            dao.archivar(registro);
            dao.quitar(compra);
        });
    }
    void comprar(int usuarioId, int cursoId, int importeVisto) {
        base.runInTransaction(() -> {
            Curso curso = dao.curso(cursoId);
            if (curso == null || curso.centimos != importeVisto)
                throw new IllegalArgumentException("Actualiza el catálogo para consultar el precio vigente.");
            Compra c=new Compra(); c.usuarioId=usuarioId; c.cursoId=cursoId;
            c.importe=curso.centimos; c.fecha=System.currentTimeMillis();
            if (dao.agregarCompra(c) == -1) throw new IllegalArgumentException("Ya compraste este curso.");
        });
    }
}
