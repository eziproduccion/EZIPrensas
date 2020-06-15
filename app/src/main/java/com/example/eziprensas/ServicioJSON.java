package com.example.eziprensas;
import android.app.Application;
import android.text.TextUtils;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.Volley;

public class ServicioJSON extends Application {
    private static ServicioJSON nInstancia;
    private static RequestQueue peticion;
    private static String TAG="DEFAULT";

    @Override
    public void onCreate() {
        super.onCreate();
        nInstancia = this;
    }

    public static synchronized ServicioJSON getInstance() {
        return nInstancia;
    }

    public RequestQueue getRequestQuen() {
        if (peticion == null) {

            peticion = Volley.newRequestQueue(this.getApplicationContext());
        }

        return  peticion;
    }

    public <T> void addToRequestQueue(Request<T> request, String tag){
        request.setTag(TextUtils.isEmpty(tag) ? TAG : tag);
        VolleyLog.d("Adding request to queue: %s", request.getUrl());
        getRequestQuen().add(request);
    }

    public <T> void addToRequestQueue(Request<T> request){
        request.setTag(TAG);
        getRequestQuen().add(request);
    }

    public  void  cancelPendingRequests(Object tag){
        if(peticion != null){
            peticion.cancelAll(tag);
        }
    }

}
