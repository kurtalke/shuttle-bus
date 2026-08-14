package com.example.shuttlemanifest;

import android.content.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ManifestStore {
    static final String PREF="shuttle_store";
    static final String CURRENT="current";
    static final String HISTORY="history";
    static SharedPreferences p(Context c){ return c.getSharedPreferences(PREF,Context.MODE_PRIVATE); }

    static JSONObject current(Context c){
        try {
            String s=p(c).getString(CURRENT,"");
            if(!s.isEmpty()) return new JSONObject(s);
        } catch(Exception ignored){}
        return null;
    }

    static void saveCurrent(Context c, JSONObject o){ p(c).edit().putString(CURRENT,o.toString()).apply(); }

    static JSONObject newTrip(Context c,String date,String bus,String driver,String email){
        JSONObject o=new JSONObject();
        try {
            o.put("tripId", UUID.randomUUID().toString());
            o.put("date",date); o.put("bus",bus); o.put("driver",driver); o.put("email",email);
            o.put("status","OPEN"); o.put("createdAt",now());
            o.put("closedAt",""); o.put("employees",new JSONArray());
        } catch(Exception ignored){}
        saveCurrent(c,o); return o;
    }

    static String now(){ return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.US).format(new Date()); }

    static JSONArray employees(JSONObject o){ return o.optJSONArray("employees"); }

    static boolean addEmployee(Context c,String id){
        JSONObject o=current(c); if(o==null || !"OPEN".equals(o.optString("status"))) return false;
        try{
            JSONArray a=employees(o);
            for(int i=0;i<a.length();i++) if(id.equalsIgnoreCase(a.getJSONObject(i).optString("empId"))) return false;
            JSONObject e=new JSONObject(); e.put("empId",id); e.put("scanTime",now());
            a.put(e); saveCurrent(c,o); return true;
        }catch(Exception e){ return false; }
    }

    static void closeTrip(Context c){
        JSONObject o=current(c); if(o==null) return;
        try{
            o.put("status","CLOSED"); o.put("closedAt",now());
            String h=p(c).getString(HISTORY,"[]");
            JSONArray a=new JSONArray(h); a.put(o);
            p(c).edit().putString(HISTORY,a.toString()).remove(CURRENT).apply();
        }catch(Exception ignored){}
    }

    static JSONArray history(Context c){
        try { return new JSONArray(p(c).getString(HISTORY,"[]")); }
        catch(Exception e){ return new JSONArray(); }
    }
}
