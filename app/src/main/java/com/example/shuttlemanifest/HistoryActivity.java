package com.example.shuttlemanifest;

import android.app.*;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import org.json.*;

public class HistoryActivity extends AppCompatActivity {
    @Override public void onCreate(Bundle b){
        super.onCreate(b); setContentView(R.layout.activity_history);
        ListView list=findViewById(R.id.historyList);
        JSONArray h=ManifestStore.history(this);
        String[] rows=new String[h.length()];
        for(int i=0;i<h.length();i++){
            JSONObject o=h.optJSONObject(i);
            rows[i]=(i+1)+". "+o.optString("date")+" | "+o.optString("bus")+
                " | "+o.optString("driver")+" | Passengers: "+o.optJSONArray("employees").length()+
                " | "+o.optString("status");
        }
        list.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,rows));
        list.setOnItemClickListener((p,v,pos,id)->{
            JSONObject o=h.optJSONObject(pos);
            if(o==null)return;
            new AlertDialog.Builder(this).setTitle("Manifest Details")
                .setMessage(details(o)).setPositiveButton("OK",null).show();
        });
    }
    String details(JSONObject o){
        StringBuilder s=new StringBuilder();
        s.append("Date: ").append(o.optString("date")).append("\n");
        s.append("Bus: ").append(o.optString("bus")).append("\n");
        s.append("Driver: ").append(o.optString("driver")).append("\n");
        s.append("Closed: ").append(o.optString("closedAt")).append("\n\n");
        JSONArray a=o.optJSONArray("employees");
        for(int i=0;i<a.length();i++) {
            JSONObject e=a.optJSONObject(i);
            s.append(i+1).append(". ").append(e.optString("empId"))
             .append("  ").append(e.optString("scanTime")).append("\n");
        }
        return s.toString();
    }
}
