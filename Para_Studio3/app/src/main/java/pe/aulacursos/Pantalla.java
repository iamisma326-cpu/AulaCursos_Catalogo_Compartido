package pe.aulacursos;

import android.app.Activity;
import android.graphics.Typeface;
import android.text.InputType;
import android.view.View;
import android.widget.*;

class Pantalla extends Activity {
    LinearLayout panel;
    String pagina = "";
    int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    int color(int id) { return getResources().getColor(id); }
    void abrir(String clave, String titulo) {
        pagina = clave;
        ((TextView)findViewById(R.id.marca)).setText("AulaCursos");
        panel.removeAllViews();
        ((TextView)findViewById(R.id.titulo)).setText(titulo);
        ((ScrollView)findViewById(R.id.scroll)).scrollTo(0,0);
    }
    TextView texto(LinearLayout padre, String s, int tam, boolean fuerte) {
        TextView v=new TextView(this);
        v.setText(s); v.setTextSize(tam); v.setTextColor(color(fuerte ? R.color.tinta : R.color.secundario));
        if (fuerte) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        v.setPadding(0,dp(5),0,dp(5)); padre.addView(v); return v;
    }
    LinearLayout bloque(LinearLayout padre) {
        LinearLayout b=new LinearLayout(this); b.setOrientation(LinearLayout.VERTICAL);
        b.setBackgroundResource(R.drawable.tarjeta); b.setPadding(dp(14),dp(10),dp(14),dp(12));
        LinearLayout.LayoutParams m=new LinearLayout.LayoutParams(-1,-2); m.topMargin=dp(10);
        padre.addView(b,m);return b;
    }
    Button boton(LinearLayout padre, String titulo, boolean principal, Runnable accion) {
        Button b=new Button(this); b.setText(titulo); b.setAllCaps(false);
        b.setBackgroundTintList(null); b.setBackgroundResource(principal?R.drawable.boton_primario:R.drawable.boton_suave);
        b.setTextColor(color(principal?R.color.blanco:R.color.indigo)); b.setMinHeight(dp(48));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        if(padre.getOrientation()==LinearLayout.HORIZONTAL){lp.width=0;lp.weight=1;lp.rightMargin=dp(4);}
        lp.topMargin=dp(8);padre.addView(b,lp);b.setOnClickListener(v->accion.run());return b;
    }
    LinearLayout fila() { LinearLayout f=new LinearLayout(this); f.setOrientation(LinearLayout.HORIZONTAL);panel.addView(f);return f; }
    EditText campo(LinearLayout padre,String etiqueta,int tipo) {
        TextView label=texto(padre,etiqueta,15,true);
        EditText e=new EditText(this);e.setId(View.generateViewId());label.setLabelFor(e.getId());
        e.setSingleLine();e.setInputType(tipo);e.setMinHeight(dp(48));
        e.setTextSize(16);e.setTextColor(color(R.color.tinta));padre.addView(e);return e;
    }
    String valor(EditText e){return e.getText().toString().trim();}
    void aviso(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
