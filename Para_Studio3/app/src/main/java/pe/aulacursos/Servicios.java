package pe.aulacursos;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.http.GET;
import retrofit2.http.Url;

public interface Servicios {
    @GET Call<ResponseBody> leer(@Url String url);
    static Servicios crear() {
        return new Retrofit.Builder().baseUrl("https://aulacursos-api.vercel.app/")
                .build().create(Servicios.class);
    }
}
