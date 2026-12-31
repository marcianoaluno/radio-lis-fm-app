package br.com.marciano.radiolisfm;
import android.app.*;
import android.content.*;
import android.media.*;
import android.os.*;
import java.io.IOException;
public class RadioService extends Service {
    public static final String ACAO_TOCAR="br.com.marciano.radiolisfm.TOCAR";
    public static final String ACAO_PAUSAR="br.com.marciano.radiolisfm.PAUSAR";
    public static final String STREAM="https://s02.svrdedicado.org/7628/stream";
    public static volatile boolean tocando=false;
    public static volatile boolean carregando=false;
    private MediaPlayer player;
    private PowerManager.WakeLock wake;
    @Override public IBinder onBind(Intent i){ return null; }
    @Override public void onCreate(){
        super.onCreate();
        NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
        if(Build.VERSION.SDK_INT>=26){
            NotificationChannel ch=new NotificationChannel("radio","Rádio Lis FM",NotificationManager.IMPORTANCE_LOW);
            ch.setDescription("Rádio Lis FM tocando ao vivo");
            nm.createNotificationChannel(ch);
        }
        PowerManager pm=(PowerManager)getSystemService(POWER_SERVICE);
        wake=pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"LisFM:tocando");
        wake.setReferenceCounted(false);
    }
    private Notification notificacao(String texto){
        Intent abrir=new Intent(this,MainActivity.class);
        PendingIntent piAbrir=PendingIntent.getActivity(this,0,abrir,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Intent pausar=new Intent(this,RadioService.class); pausar.setAction(ACAO_PAUSAR);
        PendingIntent piPausar=PendingIntent.getService(this,1,pausar,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT>=26 ? new Notification.Builder(this,"radio") : new Notification.Builder(this);
        return b.setContentTitle("Rádio Lis FM")
            .setContentText(texto)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(piAbrir)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause,"Pausar",piPausar)
            .build();
    }
    @Override public int onStartCommand(Intent intent,int flags,int startId){
        String acao = intent!=null ? intent.getAction() : null;
        if(ACAO_PAUSAR.equals(acao)){ parar(); return START_NOT_STICKY; }
        tocar();
        return START_STICKY;
    }
    private void tocar(){
        if(tocando||carregando) return;
        carregando=true;
        startForeground(1,notificacao("Carregando a rádio..."));
        try{
            if(player!=null){ player.release(); }
            player=new MediaPlayer();
            player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            player.setDataSource(STREAM);
            player.setOnPreparedListener(mp->{ carregando=false; tocando=true; mp.start();
                NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
                nm.notify(1,notificacao("Ao vivo: "+Grade.programaAtual()));
                enviarEstado("tocando"); });
            player.setOnErrorListener((mp,what,extra)->{ carregando=false; tocando=false; enviarEstado("erro"); parar(); return true; });
            player.prepareAsync();
            if(wake!=null && !wake.isHeld()) wake.acquire(6*60*60*1000L);
        }catch(IOException e){ carregando=false; tocando=false; enviarEstado("erro"); parar(); }
    }
    private void parar(){
        tocando=false; carregando=false;
        try{ if(player!=null){ player.stop(); player.release(); player=null; } }catch(Exception e){}
        if(wake!=null && wake.isHeld()) wake.release();
        stopForeground(true);
        enviarEstado("pausado");
        stopSelf();
    }
    private void enviarEstado(String estado){
        Intent i=new Intent("br.com.marciano.radiolisfm.ESTADO");
        i.putExtra("estado",estado); i.setPackage(getPackageName());
        sendBroadcast(i);
    }
    @Override public void onDestroy(){ tocando=false; carregando=false; super.onDestroy(); }
}
