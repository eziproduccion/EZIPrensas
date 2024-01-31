package com.example.eziprensas.service;

import android.content.Context;
import android.content.SharedPreferences;

public class Preferences {
    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    public Preferences(Context context) {
        preferences = context.getSharedPreferences("sesionData", Context.MODE_PRIVATE);
        editor = preferences.edit();
    }

    public String getTipoService(){ return preferences.getString("Service","0"); }

    public void setTipoService(String t_service){
        editor.putString("Service",t_service);
        editor.commit();
    }

    public boolean getCamara(){ return preferences.getBoolean("camara",true); }

    public void setCamara(boolean camera){
        editor.putBoolean("camara",camera);
        editor.commit();
    }

    public void setAndroidId(String androidId){
        editor.putString("androidId",androidId);
        editor.commit();
    }

    public String getAndroidId() {
        return preferences.getString("androidId", "");
    }

    public void setTokenPush(String tokenPush){
        editor.putString("tokenPush",tokenPush);
        editor.commit();
    }

    public String getTokenPush() {
        return preferences.getString("tokenPush", "");
    }

}
