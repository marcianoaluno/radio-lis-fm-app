package br.com.marciano.radiolisfm;
import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
public class MainActivity extends Activity {
    private Button btnOuvir;
    private TextView txtPrograma, txtEstado;
    private BroadcastReceiver receptor;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        if(Build.VERSION.SDK_INT>=33){
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
        }
        ScrollView scroll=new ScrollView(this);
        LinearLayout raiz=new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setPadding(48,48,48,48);
        raiz.setBackgroundColor(Color.WHITE);
        scroll.addView(raiz);

        TextView titulo=new TextView(this);
        titulo.setText("Rádio Lis FM");
        titulo.setTextSize(34); titulo.setTextColor(Color.rgb(120,20,90));
        titulo.setTypeface(Typeface.DEFAULT_BOLD);
        titulo.setGravity(Gravity.CENTER);
        raiz.addView(titulo);

        TextView slogan=new TextView(this);
        slogan.setText("A rádio que liga você! Salvador, Bahia, toca tudo.");
        slogan.setTextSize(20); slogan.setTextColor(Color.DKGRAY);
        slogan.setGravity(Gravity.CENTER);
        raiz.addView(slogan);

        txtPrograma=new TextView(this);
        txtPrograma.setText("Agora na Lis FM: "+Grade.programaAtual());
        txtPrograma.setTextSize(22); txtPrograma.setTextColor(Color.BLACK);
        txtPrograma.setGravity(Gravity.CENTER);
        txtPrograma.setPadding(0,40,0,10);
        raiz.addView(txtPrograma);

        txtEstado=new TextView(this);
        txtEstado.setText(RadioService.tocando ? "Tocando ao vivo" : "Rádio pausada");
        txtEstado.setTextSize(18); txtEstado.setGravity(Gravity.CENTER);
        raiz.addView(txtEstado);

        btnOuvir=botao(raiz, RadioService.tocando ? "Pausar a rádio" : "Ouvir ao vivo");
        btnOuvir.setTextSize(28);
        btnOuvir.setOnClickListener(v->{
            if(RadioService.tocando || RadioService.carregando){
                Intent i=new Intent(this,RadioService.class); i.setAction(RadioService.ACAO_PAUSAR);
                startService(i);
                txtEstado.setText("Rádio pausada"); btnOuvir.setText("Ouvir ao vivo");
            }else{
                txtEstado.setText("Carregando a rádio...");
                btnOuvir.setText("Pausar a rádio");
                Intent i=new Intent(this,RadioService.class); i.setAction(RadioService.ACAO_TOCAR);
                if(Build.VERSION.SDK_INT>=26) startForegroundService(i); else startService(i);
            }
        });

        Button btnGrade=botao(raiz,"Grade de programas");
        btnGrade.setOnClickListener(v->mostrarTexto("Grade de programas da Lis FM",Grade.gradeCompleta()));

        Button btnPedir=botao(raiz,"Pedir música no WhatsApp");
        btnPedir.setOnClickListener(v->abrir("https://wa.me/5582996550478?text="+Uri.encode("Olá, Rádio Lis FM! Quero pedir uma música.")));

        Button btnSite=botao(raiz,"Site da rádio");
        btnSite.setOnClickListener(v->abrir("https://radiolisfm.com.br"));

        Button btnTunein=botao(raiz,"Ouvir no TuneIn");
        btnTunein.setOnClickListener(v->abrir("https://tunein.com/radio/s367430"));

        Button btnSobre=botao(raiz,"Sobre a rádio");
        btnSobre.setOnClickListener(v->mostrarTexto("Sobre a Rádio Lis FM",
            "Rádio Lis FM, a rádio que liga você!\n\nRádio online de Salvador, Bahia, para o mundo, que toca tudo: música o dia todo e programação variada.\n\nDiretor e locutor: Marciano dos Santos.\n\nPeça sua música pelo WhatsApp (82) 99655-0478.\n\nOuça também no site radiolisfm.com.br e no TuneIn."));

        setContentView(scroll);

        receptor=new BroadcastReceiver(){
            @Override public void onReceive(Context c,Intent i){
                String e=i.getStringExtra("estado");
                txtPrograma.setText("Agora na Lis FM: "+Grade.programaAtual());
                if("tocando".equals(e)){ txtEstado.setText("Tocando ao vivo"); btnOuvir.setText("Pausar a rádio"); }
                else if("erro".equals(e)){ txtEstado.setText("Não deu para tocar agora. Confira a internet e aperte Ouvir ao vivo de novo."); btnOuvir.setText("Ouvir ao vivo"); }
                else { txtEstado.setText("Rádio pausada"); btnOuvir.setText("Ouvir ao vivo"); }
            }
        };
        IntentFilter f=new IntentFilter("br.com.marciano.radiolisfm.ESTADO");
        if(Build.VERSION.SDK_INT>=33) registerReceiver(receptor,f,Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(receptor,f);
    }
    private Button botao(LinearLayout raiz,String texto){
        Button btn=new Button(this);
        btn.setText(texto); btn.setTextSize(22);
        btn.setMinHeight(160);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0,24,0,0);
        btn.setLayoutParams(lp);
        raiz.addView(btn);
        return btn;
    }
    private void mostrarTexto(String titulo,String texto){
        ScrollView s=new ScrollView(this);
        TextView t=new TextView(this);
        t.setText(texto); t.setTextSize(20); t.setPadding(48,48,48,48); t.setTextColor(Color.BLACK);
        s.addView(t);
        new android.app.AlertDialog.Builder(this)
            .setTitle(titulo).setView(s)
            .setPositiveButton("Fechar",null).show();
    }
    private void abrir(String url){
        try{ startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url))); }
        catch(Exception e){ Toast.makeText(this,"Não deu para abrir agora",Toast.LENGTH_LONG).show(); }
    }
    @Override protected void onResume(){
        super.onResume();
        txtPrograma.setText("Agora na Lis FM: "+Grade.programaAtual());
        txtEstado.setText(RadioService.tocando ? "Tocando ao vivo" : "Rádio pausada");
        btnOuvir.setText(RadioService.tocando ? "Pausar a rádio" : "Ouvir ao vivo");
    }
    @Override protected void onDestroy(){
        try{ unregisterReceiver(receptor); }catch(Exception e){}
        super.onDestroy();
    }
}
