package es.prometeo.pmdm.ud3.e4;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import es.prometeo.pmdm.ud3.e4.databinding.ActivityMainBinding;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** E4: grabación y reproducción de notas de voz con MPEG-4/AAC. */
public class MainActivity extends AppCompatActivity {
    private static final String TAG="E4";
    private ActivityMainBinding binding;
    private MediaRecorder recorder;
    private MediaPlayer player;
    private File lastFile;
    private boolean recording=false;
    private long startedAt;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable meter=new Runnable(){ public void run(){
        if(!recording || recorder==null) return;
        long elapsed=System.currentTimeMillis()-startedAt;
        binding.txtCronometro.setText(formatTime(elapsed));
        try { binding.barraNivel.setProgress(Math.min(100,recorder.getMaxAmplitude()*100/32767)); }
        catch(IllegalStateException e){ Log.w(TAG,"No se pudo leer el nivel",e); }
        handler.postDelayed(this,100);
    }};
    private final ActivityResultLauncher<String> permission=registerForActivityResult(
        new ActivityResultContracts.RequestPermission(), granted->{
            Log.d(TAG,"RECORD_AUDIO concedido="+granted);
            if(granted) startRecording();
            else { binding.txtEstado.setText("Permiso denegado. No se puede grabar.");
                   Toast.makeText(this,"Debes permitir el acceso al micrófono.",Toast.LENGTH_LONG).show(); }
        });

    @Override protected void onCreate(Bundle state){ super.onCreate(state);
        binding=ActivityMainBinding.inflate(getLayoutInflater()); setContentView(binding.getRoot());
        binding.btnGrabar.setOnClickListener(v->{ if(recording) stopRecording(); else checkPermission(); });
        binding.btnEscuchar.setOnClickListener(v->playLast());
        binding.btnEscuchar.setEnabled(false);
        binding.txtEstado.setText("Pulsa Grabar para comenzar una nota de voz.");
        binding.txtCronometro.setText("00:00"); binding.barraNivel.setProgress(0);
    }
    private void checkPermission(){
        if(ContextCompat.checkSelfPermission(this,Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED){startRecording();return;}
        if(shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)){
            new AlertDialog.Builder(this).setTitle("Permiso de micrófono")
                .setMessage("Se necesita el micrófono para grabar tus notas de voz. El archivo se guardará en el almacenamiento privado de la aplicación.")
                .setNegativeButton("Cancelar",(d,w)->binding.txtEstado.setText("Grabación cancelada: falta el permiso."))
                .setPositiveButton("Continuar",(d,w)->permission.launch(Manifest.permission.RECORD_AUDIO)).show();
        } else permission.launch(Manifest.permission.RECORD_AUDIO);
    }
    private void startRecording(){
        File dir=getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        if(dir==null || (!dir.exists()&&!dir.mkdirs())){binding.txtEstado.setText("No se pudo crear la carpeta de grabaciones.");return;}
        String stamp=new SimpleDateFormat("yyyyMMdd_HHmmss",Locale.US).format(new Date());
        lastFile=new File(dir,"nota_"+stamp+".m4a");
        try{
            recorder=Build.VERSION.SDK_INT>=Build.VERSION_CODES.S?new MediaRecorder(this):new MediaRecorder();
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            recorder.setOutputFile(lastFile.getAbsolutePath()); recorder.prepare(); recorder.start();
            recording=true; startedAt=System.currentTimeMillis();
            binding.btnGrabar.setText("Parar"); binding.btnEscuchar.setEnabled(false);
            binding.txtEstado.setText("Grabando: "+lastFile.getName()); binding.barraNivel.setProgress(0);
            Log.d(TAG,"Grabación iniciada: "+lastFile.getAbsolutePath()); handler.post(meter);
        }catch(IOException|RuntimeException e){Log.e(TAG,"Error al iniciar la grabación",e); releaseRecorder();
            if(lastFile.exists())lastFile.delete(); recording=false; binding.btnGrabar.setText("Grabar");
            binding.txtEstado.setText("No se pudo iniciar la grabación.");}
    }
    private void stopRecording(){
        if(!recording)return; long elapsed=System.currentTimeMillis()-startedAt; recording=false;
        handler.removeCallbacks(meter); binding.btnGrabar.setText("Grabar"); binding.barraNivel.setProgress(0);
        boolean valid=true; try{recorder.stop();}catch(RuntimeException e){valid=false;Log.w(TAG,"Grabación corta o inválida",e);}finally{releaseRecorder();}
        if(elapsed<1000||!valid||lastFile==null||!lastFile.exists()||lastFile.length()==0){
            if(lastFile!=null&&lastFile.exists())lastFile.delete(); binding.txtCronometro.setText("00:00");
            binding.txtEstado.setText("Grabación demasiado corta. Se ha descartado."); binding.btnEscuchar.setEnabled(false);
            Toast.makeText(this,"La grabación debe durar al menos un segundo.",Toast.LENGTH_LONG).show();
            Log.d(TAG,"Archivo descartado: duración="+elapsed+" ms"); return;
        }
        long kb=Math.max(1,lastFile.length()/1024); binding.txtCronometro.setText(formatTime(elapsed));
        binding.txtEstado.setText("Guardada: "+lastFile.getName()+" ("+kb+" KB)"); binding.btnEscuchar.setEnabled(true);
        Log.d(TAG,"Grabación guardada: "+lastFile.getAbsolutePath()+" ("+kb+" KB)");
    }
    private void playLast(){
        if(lastFile==null||!lastFile.exists()){binding.txtEstado.setText("Todavía no hay ninguna nota grabada.");return;}
        releasePlayer(); try{player=new MediaPlayer(); player.setDataSource(lastFile.getAbsolutePath());
            player.setOnPreparedListener(mp->{mp.start();binding.txtEstado.setText("Reproduciendo: "+lastFile.getName());Log.d(TAG,"Reproducción iniciada");});
            player.setOnCompletionListener(mp->{binding.txtEstado.setText("Reproducción finalizada.");Log.d(TAG,"Reproducción finalizada");releasePlayer();});
            player.setOnErrorListener((mp,what,extra)->{binding.txtEstado.setText("Error al reproducir la nota.");Log.e(TAG,"MediaPlayer error: "+what+", "+extra);releasePlayer();return true;});
            player.prepareAsync();
        }catch(IOException|IllegalStateException e){Log.e(TAG,"No se pudo reproducir",e);binding.txtEstado.setText("No se pudo reproducir la nota.");releasePlayer();}
    }
    private void releaseRecorder(){if(recorder!=null){try{recorder.reset();}catch(RuntimeException ignored){}try{recorder.release();}catch(RuntimeException ignored){}recorder=null;}}
    private void releasePlayer(){if(player!=null){try{player.release();}catch(RuntimeException ignored){}player=null;}}
    private String formatTime(long ms){long s=ms/1000;return String.format(Locale.getDefault(),"%02d:%02d",s/60,s%60);}
    @Override protected void onStop(){if(recording){stopRecording();binding.txtEstado.setText("Grabación detenida al pasar a segundo plano.");Log.d(TAG,"Grabación detenida en onStop");}releasePlayer();super.onStop();}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);releaseRecorder();releasePlayer();super.onDestroy();}
}
