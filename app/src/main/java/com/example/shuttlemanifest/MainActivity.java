package com.example.shuttlemanifest;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

public class MainActivity extends AppCompatActivity {
    EditText dateEdit,busDummy,driverEdit,emailEdit;
    Spinner busSpinner; TextView countText,statusText;
    final String[] buses={"BUS-01","BUS-02","BUS-03","BUS-04","BUS-05","BUS-06","BUS-07","BUS-08","BUS-09","BUS-10"};

    @Override public void onCreate(Bundle b){
        super.onCreate(b); setContentView(R.layout.activity_main);
        dateEdit=findViewById(R.id.dateEdit); busSpinner=findViewById(R.id.busSpinner);
        driverEdit=findViewById(R.id.driverEdit); emailEdit=findViewById(R.id.emailEdit);
        countText=findViewById(R.id.countText); statusText=findViewById(R.id.statusText);
        ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,buses);
        busSpinner.setAdapter(ad);
        dateEdit.setText(new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()));
        dateEdit.setOnClickListener(v->showDate());
        loadOrCreate();

        findViewById(R.id.scanButton).setOnClickListener(v->{
            if(ManifestStore.current(this)==null){ toast("Create a trip first."); return; }
            JSONObject o=ManifestStore.current(this);
            if(!"OPEN".equals(o.optString("status"))){toast("Trip is already closed.");return;}
            startActivityForResult(new Intent(this,ScannerActivity.class),100);
        });
        findViewById(R.id.sendButton).setOnClickListener(v->sendManifest());
        findViewById(R.id.closeButton).setOnClickListener(v->closeTrip());
        findViewById(R.id.historyButton).setOnClickListener(v->startActivity(new Intent(this,HistoryActivity.class)));
        findViewById(R.id.newTripButton).setOnClickListener(v->newTrip());
    }

    void showDate(){
        Calendar c=Calendar.getInstance();
        try{c.setTime(new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(dateEdit.getText().toString()));}catch(Exception ignored){}
        new DatePickerDialog(this,(v,y,m,d)->dateEdit.setText(String.format(Locale.US,"%04d-%02d-%02d",y,m+1,d)),
            c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();
    }

    void loadOrCreate(){
        JSONObject o=ManifestStore.current(this);
        if(o==null) newTrip(); else {
            dateEdit.setText(o.optString("date")); driverEdit.setText(o.optString("driver"));
            emailEdit.setText(o.optString("email")); setBus(o.optString("bus")); refresh();
        }
    }
    void setBus(String bus){ for(int i=0;i<buses.length;i++) if(buses[i].equals(bus)) {busSpinner.setSelection(i);break;} }

    void newTrip(){
        JSONObject o=ManifestStore.newTrip(this,dateEdit.getText().toString(),busSpinner.getSelectedItem().toString(),
            driverEdit.getText().toString(),emailEdit.getText().toString());
        refresh();
    }

    void closeTrip(){
        JSONObject o=ManifestStore.current(this);
        if(o==null){toast("No open trip.");return;}
        new AlertDialog.Builder(this).setTitle("Finalize trip?")
            .setMessage("This will move the current manifest to History and close the trip.")
            .setPositiveButton("CLOSE",(d,w)->{ManifestStore.closeTrip(this);toast("Trip finalized.");newTrip();})
            .setNegativeButton("CANCEL",null).show();
    }

    @Override protected void onActivityResult(int r,int c,Intent data){
        super.onActivityResult(r,c,data);
        if(r==100 && c==RESULT_OK && data!=null){
            String id=data.getStringExtra("EMP_ID");
            if(id!=null){
                boolean ok=ManifestStore.addEmployee(this,id.trim());
                toast(ok?"EMP ID "+id+" saved":"Duplicate EMP ID or trip closed");
                refresh();
            }
        }
    }

    void refresh(){
        JSONObject o=ManifestStore.current(this);
        if(o==null)return;
        JSONArray a=o.optJSONArray("employees");
        countText.setText("PASSENGERS: "+(a==null?0:a.length()));
        statusText.setText("TRIP STATUS: "+o.optString("status"));
        driverEdit.setText(o.optString("driver"));
        emailEdit.setText(o.optString("email"));
        setBus(o.optString("bus"));
    }

    File csvFile() throws Exception{
        JSONObject o=ManifestStore.current(this);
        if(o==null)throw new Exception("No current trip.");
        String name="Shuttle_Manifest_"+o.optString("date")+"_"+o.optString("bus")+".csv";
        File f=new File(getCacheDir(),name.replaceAll("[^A-Za-z0-9_.-]","_"));
        PrintWriter w=new PrintWriter(new OutputStreamWriter(new FileOutputStream(f),"UTF-8"));
        w.println("Date,Bus Number,Driver,EMP ID,Scan Time");
        JSONArray a=o.optJSONArray("employees");
        for(int i=0;i<a.length();i++){
            JSONObject e=a.getJSONObject(i);
            w.println(q(o.optString("date"))+","+q(o.optString("bus"))+","+q(o.optString("driver"))+","+q(e.optString("empId"))+","+q(e.optString("scanTime")));
        }
        w.close(); return f;
    }
    String q(String s){return "\""+s.replace("\"","\"\"")+"\"";}

    void sendManifest(){
        JSONObject o=ManifestStore.current(this);
        if(o==null){toast("No current trip.");return;}
        String email=o.optString("email").trim();
        if(email.isEmpty()){toast("Enter a declared email address.");return;}
        try{
            File f=csvFile();
            Uri uri=androidx.core.content.FileProvider.getUriForFile(this,getPackageName()+".fileprovider",f);
            Intent i=new Intent(Intent.ACTION_SEND);
            i.setType("text/csv"); i.putExtra(Intent.EXTRA_EMAIL,new String[]{email});
            i.putExtra(Intent.EXTRA_SUBJECT,"Shuttle Bus Manifest - "+o.optString("date")+" - "+o.optString("bus"));
            i.putExtra(Intent.EXTRA_TEXT,"Attached is the shuttle bus manifest.\nPassengers: "+o.optJSONArray("employees").length());
            i.putExtra(Intent.EXTRA_STREAM,uri); i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(i,"Send Shuttle Manifest"));
        }catch(Exception e){toast("Unable to prepare email: "+e.getMessage());}
    }

    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
