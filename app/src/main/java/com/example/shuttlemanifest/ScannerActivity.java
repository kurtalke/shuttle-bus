package com.example.shuttlemanifest;

import android.Manifest;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.*;
import com.google.mlkit.vision.common.InputImage;
import java.util.concurrent.Executors;

public class ScannerActivity extends AppCompatActivity {
    PreviewView preview; boolean handled=false;
    @Override public void onCreate(Bundle b){
        super.onCreate(b); setContentView(R.layout.activity_scanner);
        preview=findViewById(R.id.previewView);
        findViewById(R.id.closeButton).setOnClickListener(v->finish());
        if(ContextCompat.checkSelfPermission(this,Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED)
            ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.CAMERA},10);
        else startCamera();
    }
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){
        super.onRequestPermissionsResult(r,p,g);
        if(r==10 && g.length>0 && g[0]==PackageManager.PERMISSION_GRANTED)startCamera();
    }
    void startCamera(){
        ListenableFuture<ProcessCameraProvider> f=ProcessCameraProvider.getInstance(this);
        f.addListener(()->{
            try{
                ProcessCameraProvider cp=f.get();
                Preview pv=new Preview.Builder().build(); pv.setSurfaceProvider(preview.getSurfaceProvider());
                ImageAnalysis ia=new ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build();
                BarcodeScanner scanner=BarcodeScanning.getClient();
                ia.setAnalyzer(Executors.newSingleThreadExecutor(),ip->{
                    android.media.Image m=ip.getImage();
                    if(m==null){ip.close();return;}
                    InputImage in=InputImage.fromMediaImage(m,ip.getImageInfo().getRotationDegrees());
                    scanner.process(in).addOnSuccessListener(list->{
                        if(handled)return;
                        for(Barcode b:list){
                            String raw=b.getRawValue();
                            if(raw!=null&&!raw.trim().isEmpty()){
                                handled=true;
                                Intent out=new Intent();out.putExtra("EMP_ID",raw.trim());
                                setResult(RESULT_OK,out);finish();break;
                            }
                        }
                    }).addOnCompleteListener(x->ip.close());
                });
                cp.unbindAll(); cp.bindToLifecycle(this,CameraSelector.DEFAULT_BACK_CAMERA,pv,ia);
            }catch(Exception ignored){}
        },ContextCompat.getMainExecutor(this));
    }
}
