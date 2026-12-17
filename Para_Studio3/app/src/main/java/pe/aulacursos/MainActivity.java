package pe.aulacursos;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import android.text.*;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.util.*;
import java.util.concurrent.*;
import org.json.JSONObject;
import okhttp3.ResponseBody;
import retrofit2.*;

public class MainActivity extends Pantalla {
    private final ExecutorService hilo=Executors.newSingleThreadExecutor();
    private final Servicios nube=Servicios.crear();
    private Registro registro;
    private final CatalogoRemoto compartido = new CatalogoRemoto();
    private final ExecutorService descargas = Executors.newSingleThreadExecutor();
    private boolean descargando;
    private String estadoCatalogo = "";
    private void conectarPublicacion(Curso curso) {
        LinearLayout campos = new LinearLayout(this);
        campos.setOrientation(LinearLayout.VERTICAL);
        campos.setPadding(dp(20),dp(8),dp(20),0);
        texto(campos,"Autoriza la publicación de "+curso.nombre+".",15,false);
        EditText correo = campo(campos, "Correo del administrador Firebase", 33);
        EditText clave = campo(campos, "Contraseña de Firebase", 129);
        new AlertDialog.Builder(this).setTitle("Cuenta de publicación").setView(campos)
                .setNegativeButton("Cancelar", null).setPositiveButton("Conectar", (dialogo, cual) -> {
                    String key = getPreferences(0).getString("claveWeb",getString(R.string.firebase_clave_web)), email = valor(correo), password = clave.getText().toString();
                    tarea(() -> { compartido.conectar(key, email, password); return key; }, k -> {
                        publicarCurso(curso);
                    });
                }).show();
    }
    private void descargarCursos() {
        if (descargando) return;
        descargando = true;
        descargas.execute(() -> {
            String mensaje;
            try {
                int conflictos = compartido.descargar(registro.dao);
                mensaje = conflictos == 0 ? ""
                        : "Cursos omitidos por coincidencia de nombre o código: " + conflictos;
            } catch (Exception e) {
                mensaje = "Estás viendo los cursos guardados en este equipo.";
            }
            final String resultado = mensaje;
            runOnUiThread(() -> {
                descargando = false;
                if (isDestroyed()) return;
                estadoCatalogo = resultado;
                if ("catalogo".equals(pagina) && !trabajando) cargarCatalogo(false, false);
            });
        });
    }
    private Usuario sesion;
    private boolean trabajando, clientesActivos, volverACompras;
    private List<VistaCurso> cursos=new ArrayList<>();
    private String filtro="", destacado="", destacadoAnterior="", avisoNube="";
    private LinearLayout tarjetas;
    private int consultaNube;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);setContentView(R.layout.principal);panel=findViewById(R.id.contenido);
        registro=new Registro(BaseAula.abrir(this));login();
    }
    @Override public void onDestroy(){consultaNube++;descargas.shutdown();hilo.shutdown();super.onDestroy();}
    @Override public void onBackPressed(){
        if(trabajando)return;
        switch(pagina){
            case "login":super.onBackPressed();break;
            case "alta":admin(clientesActivos);break;
            case "detalle":if(esAdmin())admin(false);else catalogo(volverACompras);break;
            case "compras":catalogo(false);break;
            default:salir();
        }
    }
    boolean esAdmin(){return sesion!=null && "admin".equals(sesion.rol);}
    interface Mostrar<T>{void aceptar(T datos);}
    private <T> void tarea(Callable<T> trabajo,Mostrar<T> fin) {
        if(trabajando)return;trabajando=true;
        hilo.execute(()->{
            try{T r=trabajo.call();runOnUiThread(()->{if(!isDestroyed()){trabajando=false;fin.aceptar(r);}});}
            catch(Exception e){runOnUiThread(()->{if(!isDestroyed()){trabajando=false;aviso(e.getLocalizedMessage()==null?"Revisa los datos.":e.getLocalizedMessage());}});}
        });
    }
    void login(){
        abrir("login","Iniciar sesión");LinearLayout form=bloque(panel);
        EditText u=campo(form,"Usuario",InputType.TYPE_CLASS_TEXT);
        EditText c=campo(form,"Clave",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        boton(form,"Ingresar",true,()->{
            String cuenta=valor(u),pass=c.getText().toString();
            tarea(()->{registro.prepararDemo();return registro.ingresar(cuenta,pass);},usuario->{
                sesion=usuario;if(esAdmin())admin(false);else cargarCatalogo(false,true);
            });
        });
    }
    void salir(){
        if(trabajando)return;consultaNube++;compartido.desconectar();sesion=null;filtro="";cursos=new ArrayList<>();login();
    }
    void admin(boolean clientes){
        if(trabajando || !esAdmin())return;clientesActivos=clientes;abrir("admin","Administración");
        LinearLayout tabs=fila();boton(tabs,"Cursos",!clientes,()->admin(false));boton(tabs,"Clientes",clientes,()->admin(true));
        boton(panel,clientes?"Registrar cliente":"Registrar curso",true,()->{if(!trabajando)formulario(clientes);});
        LinearLayout lista=new LinearLayout(this);lista.setOrientation(LinearLayout.VERTICAL);panel.addView(lista);
        if(clientes)tarea(()->registro.dao.clientes(),usuarios->{
            texto(lista,"Clientes registrados ("+usuarios.size()+")",20,true);
            for(Usuario u:usuarios){LinearLayout b=bloque(lista);texto(b,u.nombre,19,true);texto(b,"Usuario: "+u.usuario,15,false);}
        });else tarea(()->registro.dao.catalogo(sesion.id),resultado->{
            texto(lista,"Cursos registrados ("+resultado.size()+")",20,true);
            for(VistaCurso v:resultado)tarjeta(lista,v,false);
        });
        boton(panel,"Cerrar sesión",false,this::salir);
    }
    void formulario(boolean cliente){ formulario(cliente,null); }
    void formulario(boolean cliente,Curso original){
        abrir("alta",cliente?"Registrar cliente":original==null?"Registrar curso":"Editar curso");LinearLayout form=bloque(panel);
        EditText n=campo(form,cliente?"Nombre del cliente":"Nombre del curso",InputType.TYPE_CLASS_TEXT);
        if(cliente){
            EditText u=campo(form,"Usuario · mínimo 3 caracteres",1);
            EditText c=campo(form,"Clave · mínimo 6 caracteres",129);
            boton(form,"Guardar cliente",true,()->{
                String nombre=valor(n),cuenta=valor(u),pass=c.getText().toString();
                tarea(()->{registro.registrar(nombre,cuenta,pass,"cliente");return nombre;},s->{admin(true);aviso("Cliente registrado: "+s);});
            });
        }else{
            EditText cat=campo(form,"Categoría",1),horas=campo(form,"Duración en horas",2);
            EditText precio=campo(form,"Precio (S/)",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
            EditText d=campo(form,"Qué aprenderá el cliente",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            d.setSingleLine(false); d.setMinLines(2);
            if(original!=null){
                n.setText(original.nombre);cat.setText(original.categoria);horas.setText(String.valueOf(original.horas));
                precio.setText(BigDecimal.valueOf(original.centimos,2).toPlainString());d.setText(original.descripcion);
            }
            boton(form,"Guardar curso",true,()->{
                String nombre=valor(n),categoria=valor(cat),desc=valor(d);
                try{
                    int h=Integer.parseInt(valor(horas)),cent=new BigDecimal(valor(precio).replace(',','.')).movePointRight(2).intValueExact();
                    tarea(()->{if(original==null) registro.nuevoCurso(nombre,categoria,h,cent,desc);
                        else registro.guardarFicha(registro.dao.curso(original.id),original.codigo,nombre,categoria,h,cent,desc);
                        return nombre;},s->{admin(false);aviso("Curso guardado: "+s);});
                }catch(RuntimeException e){aviso("Escribe horas enteras y un precio con hasta dos decimales.");}
            });
        }
        boton(panel,"Volver",false,()->admin(cliente));
    }
    void cargarCatalogo(boolean compras,boolean refrescar){
        tarea(()->registro.dao.catalogo(sesion.id),lista->{cursos=lista;catalogo(compras);if(refrescar&&!compras){actualizarNube();descargarCursos();}});
    }
    private TextView avisoDetalle;
    private String codigoAviso="", cursoAbierto="";
    void catalogo(boolean compras){
        if(trabajando)return;
        abrir(compras?"compras":"catalogo",compras?"Mis cursos":"Catálogo");
        ((TextView)findViewById(R.id.marca)).setText("AulaCursos   /   "+sesion.nombre);
        LinearLayout tabs=fila();boton(tabs,"Catálogo",!compras,()->catalogo(false));boton(tabs,"Mis cursos",compras,()->catalogo(true));
        if(!compras){
            EditText buscar=new EditText(this);
            buscar.setSingleLine(); buscar.setHint("Buscar un curso"); buscar.setText(filtro);
            buscar.setPadding(dp(14),0,dp(14),0); buscar.setMinHeight(dp(48));
            buscar.setBackgroundResource(R.drawable.tarjeta); panel.addView(buscar);
            buscar.addTextChangedListener(new TextWatcher(){
                public void beforeTextChanged(CharSequence s,int a,int b,int c){}
                public void onTextChanged(CharSequence s,int a,int b,int c){filtro=s.toString();dibujarLista(false);}
                public void afterTextChanged(Editable e){}
            });
        }
        tarjetas=new LinearLayout(this);tarjetas.setOrientation(LinearLayout.VERTICAL);panel.addView(tarjetas);
        dibujarLista(compras);
        if (!compras) {
            if (!estadoCatalogo.isEmpty()) texto(panel,estadoCatalogo,14,false);
            boton(panel,"Actualizar catálogo",false,()->cargarCatalogo(false,true));
        }
        boton(panel,"Cerrar sesión",false,this::salir);
    }
    private String dinero(int c){return String.format(Locale.US,"S/ %d.%02d",c/100,c%100);}
    private String fecha(long t){return DateFormat.getDateInstance(DateFormat.MEDIUM,new Locale("es","PE")).format(new Date(t));}
    private String duracion(Curso c){return c.horas>0?c.horas+" h":"Duración por confirmar";}
    void dibujarLista(boolean compras){
        if(tarjetas==null)return;tarjetas.removeAllViews();int visibles=0;
        for(VistaCurso v:cursos){
            if(compras&&!v.comprado() && v.ultimaCancelacion==null)continue;
            if(!compras&&!v.curso.nombre.toLowerCase(Locale.ROOT).contains(filtro.trim().toLowerCase(Locale.ROOT)))continue;
            tarjeta(tarjetas,v,compras);visibles++;
        }
        if(visibles==0)texto(tarjetas,compras?"Tus compras aparecerán aquí.":"No se encontraron cursos.",16,false);
    }
    void tarjeta(LinearLayout padre,VistaCurso v,boolean compras){
        Curso c=v.curso;View card=getLayoutInflater().inflate(R.layout.fila_curso,padre,false);
        boolean elegido=c.codigo!=null && c.codigo.equals(destacado);
        if(destacado.isEmpty())elegido=c.nombre.equalsIgnoreCase(destacadoAnterior);
        if(elegido&&!compras&&!esAdmin())card.findViewById(R.id.distintivo).setVisibility(View.VISIBLE);
        ((TextView)card.findViewById(R.id.categoria)).setText(c.categoria);
        int[] portadas={R.drawable.portada_hojas,R.drawable.portada_diseno,R.drawable.portada_codigo};
        int indice=c.categoria.toLowerCase(Locale.ROOT).contains("diseño") ? 1 :
                c.categoria.toLowerCase(Locale.ROOT).contains("program") ? 2 : 0;
        card.findViewById(R.id.portada).setBackgroundResource(portadas[indice]);
        ((TextView)card.findViewById(R.id.nombreCurso)).setText(c.nombre);
        String info=duracion(c);
        if(esAdmin()) info += c.publicado==1 ? " · Publicado" : " · Solo en este equipo";
        if(compras && !v.comprado() && v.ultimaCancelacion!=null) info+="  ·  Cancelada";
        if(v.comprado())info+="  ·  Comprado el "+fecha(v.fechaCompra);
        ((TextView)card.findViewById(R.id.infoCurso)).setText(info);
        ((TextView)card.findViewById(R.id.precioCurso)).setText(compras && v.comprado()?"Pagado: "+dinero(v.importeCompra):dinero(c.centimos));
        card.findViewById(R.id.accionCurso).setOnClickListener(x->{if(!trabajando){volverACompras=compras;detalle(v);}});
        padre.addView(card);
    }
    void detalle(VistaCurso v){
        Curso c=v.curso;abrir("detalle","Detalle del curso");LinearLayout b=bloque(panel);
        texto(b,c.categoria+"   ·   "+duracion(c),15,false);texto(b,c.nombre,26,true);
        texto(b,"Qué aprenderás",17,true);texto(b,c.descripcion,17,false);
        texto(b,"Precio: "+dinero(c.centimos),20,true);
        cursoAbierto=c.codigo;
        avisoDetalle=texto(b,"",15,false); mostrarAviso();
        if(esAdmin()) boton(b,"Editar curso",false,()->formulario(false,c));
        if (esAdmin() && c.publicado != 1) {
            texto(b,"Disponible en este equipo. Publícalo para compartirlo con otros equipos.",15,false);
            boton(b,"Publicar en el catálogo",true,()->{
                if(compartido.conectado()) publicarCurso(c);
                else conectarPublicacion(c);
            });
        }
        if(v.comprado())texto(b,"Comprado el "+fecha(v.fechaCompra)+" por "+dinero(v.importeCompra),16,true);
        if(!esAdmin() && v.comprado()) boton(b,"Cancelar inscripción",false,()->
            new AlertDialog.Builder(this).setTitle("¿Cancelar inscripción?").setMessage(c.nombre)
            .setNegativeButton("Mantener",null).setPositiveButton("Sí, cancelar",(dialogo,id)->
                tarea(()->{registro.cancelar(sesion.id,c.id);return registro.dao.catalogo(sesion.id);},
                    lista->{cursos=lista;catalogo(true);aviso("Inscripción cancelada.");})).show());
        if (!v.comprado() && v.ultimaCancelacion!=null)
            texto(b,"Última cancelación: "+fecha(v.ultimaCancelacion),15,false);
        if(!esAdmin()&&!v.comprado())boton(b,"Comprar por "+dinero(c.centimos),true,()->
            new AlertDialog.Builder(this).setTitle("Confirmar compra").setMessage(c.nombre+" por "+dinero(c.centimos)+". Compra simulada.")
            .setNegativeButton("Cancelar",null).setPositiveButton("Confirmar",(dlg,id)->
                tarea(()->{registro.comprar(sesion.id,c.id,c.centimos);return registro.dao.catalogo(sesion.id);},
                        lista->{cursos=lista;catalogo(true);aviso("Compra registrada.");})).show());
        else if(v.comprado()&&!volverACompras)boton(b,"Ver en Mis cursos",true,()->catalogo(true));
        boton(panel,"Volver",false,this::onBackPressed);
    }
    private void publicarCurso(Curso curso) {
        tarea(()->{compartido.publicar(curso,registro.dao); return curso.nombre;},
                nombre->{admin(false);aviso("Publicado: "+nombre);});
    }
    void mostrarAviso(){
        boolean visible=cursoAbierto!=null && cursoAbierto.equals(codigoAviso) && !avisoNube.isEmpty();
        avisoDetalle.setVisibility(visible?View.VISIBLE:View.GONE);
        if(visible) avisoDetalle.setText(avisoNube);
    }
    void actualizarNube(){
        int ronda=++consultaNube;
        solicitar(getString(R.string.url_firebase),ronda,true);
        solicitar(getString(R.string.url_api),ronda,false);
    }
    void solicitar(String url,int ronda,boolean firebase){
        nube.leer(url).enqueue(new Callback<ResponseBody>(){
            public void onResponse(Call<ResponseBody> call,Response<ResponseBody> r){
                if(ronda!=consultaNube||isDestroyed()){if(r.body()!=null)r.body().close();if(r.errorBody()!=null)r.errorBody().close();return;}
                if(!r.isSuccessful()||r.body()==null){if(r.errorBody()!=null)r.errorBody().close();fallo();return;}
                try(ResponseBody body=r.body()){
                    JSONObject obj=new JSONObject(body.string());
                    if(firebase){
                        String tema=obj.optString("tema"),fecha=obj.optString("fecha"),modo=obj.optString("modalidad");
                        codigoAviso=obj.optString("codigo");
                        if(codigoAviso.isEmpty() && tema.toLowerCase(Locale.ROOT).contains("excel básico"))
                            codigoAviso="EXCEL-BASICO";
                        avisoNube=tema.isEmpty()?obj.getString("mensaje"):tema+"\n"+fecha+" · "+modo;
                    }else{
                        destacado=obj.optString("codigo");
                        String prefijo="Curso destacado de la semana: ";
                        String m=obj.optString("mensaje");
                        destacadoAnterior=m.startsWith(prefijo)?m.substring(prefijo.length()).replaceFirst("\\.$",""):"";
                    }
                    if("catalogo".equals(pagina)) dibujarLista(false);
                    if("detalle".equals(pagina)) mostrarAviso();
                }catch(Exception ex){fallo();}
            }
            private void fallo(){
                if(ronda!=consultaNube||isDestroyed())return;
                if(firebase){avisoNube="";if("detalle".equals(pagina)) mostrarAviso();}
                else{destacado="";destacadoAnterior="";if("catalogo".equals(pagina))dibujarLista(false);}
            }
            public void onFailure(Call<ResponseBody> call,Throwable t){fallo();}
        });
    }
}
