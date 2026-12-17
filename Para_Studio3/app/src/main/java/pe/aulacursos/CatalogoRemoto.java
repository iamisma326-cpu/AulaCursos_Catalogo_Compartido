package pe.aulacursos;

import okhttp3.*;
import org.json.*;
import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/** Catálogo público de Firestore. Las escrituras requieren la sesión de Firebase. */
final class CatalogoRemoto {
    private static final String COLECCION = "https://firestore.googleapis.com/v1/projects/aulacursos-30274/databases/(default)/documents/cursos";
    private final OkHttpClient http = new OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS).readTimeout(12, TimeUnit.SECONDS).build();
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private String token = "";

    boolean conectado() { return !token.isEmpty(); }
    void desconectar() { token = ""; }

    private JSONObject enviar(Request peticion) throws Exception {
        try (Response r = http.newCall(peticion).execute()) {
            if (!r.isSuccessful()) {
                if (r.code()==401 || r.code()==403) desconectar();
                throw new ErrorHttp(r.code());
            }
            return new JSONObject(r.body().string());
        }
    }

    private static class ErrorHttp extends IOException {
        final int codigo;
        ErrorHttp(int codigo) {
            super(codigo==400 ? "Revisa el correo y la contraseña de publicación." :
                    codigo==403 ? "Esta cuenta no tiene permiso para publicar en el catálogo." :
                    "No se pudo completar la solicitud a Firebase (" + codigo + ").");
            this.codigo = codigo;
        }
    }

    void conectar(String claveWeb, String correo, String clave) throws Exception {
        if (claveWeb.trim().isEmpty()) {
            String configuracion = "https://aulacursos-30274-default-rtdb.firebaseio.com/configuracion.json";
            try {
                claveWeb = enviar(new Request.Builder().url(configuracion).build()).optString("claveWeb");
            } catch (Exception e) {
                throw new IOException("Publicación sin configurar o sin conexión. El curso sigue en el equipo.");
            }
            if (claveWeb.isEmpty()) throw new IOException("Falta configurar la publicación del catálogo en Firebase.");
        }
        HttpUrl url = HttpUrl.parse("https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword")
                .newBuilder().addQueryParameter("key", claveWeb).build();
        JSONObject datos = new JSONObject().put("email", correo).put("password", clave)
                .put("returnSecureToken", true);
        token = enviar(new Request.Builder().url(url).post(RequestBody.create(JSON, datos.toString()))
                .build()).getString("idToken");
    }

    private JSONObject texto(String s) throws JSONException { return new JSONObject().put("stringValue", s); }
    private JSONObject entero(int i) throws JSONException { return new JSONObject().put("integerValue", String.valueOf(i)); }
    private JSONObject campos(Curso c) throws JSONException {
        return new JSONObject().put("nombre", texto(c.nombre)).put("categoria", texto(c.categoria))
                .put("descripcion", texto(c.descripcion)).put("horas", entero(c.horas))
                .put("centimos", entero(c.centimos));
    }

    private Curso leer(JSONObject doc) throws JSONException {
        JSONObject f = doc.getJSONObject("fields");
        String ruta = doc.getString("name");
        Curso c = new Curso();
        c.codigo = ruta.substring(ruta.lastIndexOf('/') + 1);
        c.nombre = f.getJSONObject("nombre").getString("stringValue");
        c.nombreNormalizado = c.nombre.trim().toLowerCase(Locale.ROOT);
        c.categoria = f.getJSONObject("categoria").getString("stringValue");
        c.descripcion = f.getJSONObject("descripcion").getString("stringValue");
        c.horas = f.getJSONObject("horas").getInt("integerValue");
        c.centimos = f.getJSONObject("centimos").getInt("integerValue");
        c.publicado = 1;
        return c;
    }

    void publicar(Curso curso, AulaDao dao) throws Exception {
        if (token.isEmpty()) throw new IOException("Conecta la cuenta de publicación y vuelve a pulsar Publicar.");
        HttpUrl url = HttpUrl.parse(COLECCION).newBuilder().addPathSegment(curso.codigo).build();
        JSONObject doc = new JSONObject().put("fields", campos(curso));
        enviar(new Request.Builder().url(url).header("Authorization", "Bearer " + token)
                .patch(RequestBody.create(JSON, doc.toString())).build());
        dao.marcarPublicado(curso.codigo);
    }

    int descargar(AulaDao dao) throws Exception {
        String siguiente = "";
        int conflictos = 0;
        do {
            HttpUrl.Builder url = HttpUrl.parse(COLECCION).newBuilder().addQueryParameter("pageSize", "100");
            if (!siguiente.isEmpty()) url.addQueryParameter("pageToken", siguiente);
            JSONObject pagina = enviar(new Request.Builder().url(url.build()).build());
            JSONArray docs = pagina.optJSONArray("documents");
            for (int i = 0; docs != null && i < docs.length(); i++) {
                Curso remoto = leer(docs.getJSONObject(i));
                if (dao.importar(remoto) == -1) {
                    Curso local = dao.porCodigo(remoto.codigo);
                    if (local == null) conflictos++;
                    else if (local.publicado != 2 && dao.aplicarFicha(remoto.codigo, remoto.nombre,
                            remoto.nombreNormalizado, remoto.categoria, remoto.descripcion,
                            remoto.horas, remoto.centimos) == 0) conflictos++;
                }
            }
            siguiente = pagina.optString("nextPageToken");
        } while (!siguiente.isEmpty());
        return conflictos;
    }
}
