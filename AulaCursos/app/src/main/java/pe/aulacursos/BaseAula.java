package pe.aulacursos;
import android.content.Context;
import androidx.room.*;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities={Usuario.class, Curso.class, Compra.class, Cancelacion.class}, version=4, exportSchema=false)
public abstract class BaseAula extends RoomDatabase {
    public abstract AulaDao dao();
    public abstract pe.aulacursos.local.Consultas consultas();
    private static BaseAula instancia;
    static final Migration VERSION_2 = new Migration(1, 2) {
        @Override public void migrate(SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE Curso ADD COLUMN codigo TEXT");
            db.execSQL("ALTER TABLE Curso ADD COLUMN categoria TEXT");
            db.execSQL("ALTER TABLE Curso ADD COLUMN descripcion TEXT");
            db.execSQL("ALTER TABLE Curso ADD COLUMN horas INTEGER NOT NULL DEFAULT 0");
            db.execSQL("UPDATE Curso SET codigo='CUR-' || id, categoria='General', descripcion='Descripción pendiente.'");
            db.execSQL("UPDATE Curso SET codigo='EXCEL-BASICO', categoria='Ofimática', descripcion='Organiza datos y aplica fórmulas en una hoja de cálculo.', horas=12 WHERE nombreNormalizado='excel básico'");
            db.execSQL("INSERT OR IGNORE INTO Curso(nombre,nombreNormalizado,codigo,categoria,descripcion,horas,centimos) VALUES ('Diseño gráfico','diseño gráfico','DISENO-GRAFICO','Diseño','Combina tipografía y color para crear un afiche digital.',16,3500)");
            db.execSQL("INSERT OR IGNORE INTO Curso(nombre,nombreNormalizado,codigo,categoria,descripcion,horas,centimos) VALUES ('Programación en Java','programación en java','JAVA-INICIAL','Programación','Practica variables, decisiones y ciclos con ejercicios de consola.',20,4500)");
            db.execSQL("CREATE UNIQUE INDEX index_Curso_codigo ON Curso(codigo)");
            db.execSQL("ALTER TABLE Compra ADD COLUMN importe INTEGER NOT NULL DEFAULT 0");
            db.execSQL("UPDATE Compra SET importe=(SELECT centimos FROM Curso WHERE Curso.id=Compra.cursoId)");
        }
    };
    static final Migration VERSION_3 = new Migration(2, 3) {
        @Override public void migrate(SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE Curso ADD COLUMN publicado INTEGER NOT NULL DEFAULT 0");
        }
    };
    static final Migration VERSION_4 = new Migration(3, 4) {
        @Override public void migrate(SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS Cancelacion (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, usuarioId INTEGER NOT NULL, cursoId INTEGER NOT NULL, importe INTEGER NOT NULL, fechaCompra INTEGER NOT NULL, fechaCancelacion INTEGER NOT NULL)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_Cancelacion_usuarioId_cursoId ON Cancelacion(usuarioId,cursoId)");
        }
    };
    public static synchronized BaseAula abrir(Context context) {
        if (instancia == null) instancia = Room.databaseBuilder(context.getApplicationContext(),
                BaseAula.class,"aula-cursos.db").addMigrations(VERSION_2, VERSION_3, VERSION_4).build();
        return instancia;
    }
}
