package com.example.eziprensas.service;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkError;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.eziprensas.MainActivity;
import com.example.eziprensas.PlanTrabajo;
import com.example.eziprensas.R;
import com.example.eziprensas.interfaces.VolleyCallback;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class Notificaciones extends FirebaseMessagingService {
    private MainService service;
    private RequestQueue requestQueue;

    @Override
    public void onNewToken(@NonNull String s) {
        super.onNewToken(s);

        String androidId = Settings.Secure.getString(getApplicationContext().getContentResolver(),
                Settings.Secure.ANDROID_ID);

        Preferences preferences = new Preferences(getApplicationContext());
        preferences.setAndroidId(androidId);
        preferences.setTokenPush(s);

        setSP("dbo.spRegistrarTokenUsuario",
                "[{'idUsuario':'','token':'" + s + "','dispositivo':'" + androidId + "'}]",
                new VolleyCallback() {
                    @Override
                    public <T> T onSuccess(String message) {
                        Log.d("TAG", message);
                        return null;
                    }
                    @Override
                    public void onError(String error) {
                        Toast.makeText(getApplicationContext(), "Ocurrió un error al momento de registrar el dispositivo", Toast.LENGTH_SHORT).show();
                    }
                });

        Log.d("[ANDROID_ID]:", androidId);
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        service = (MainService) getApplicationContext();

        if (remoteMessage.getNotification() != null){
            String mns = remoteMessage.getData().get("mns");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                mayorOreo(remoteMessage.getNotification().getTitle(),remoteMessage.getNotification().getBody(),mns);
            }else{
                menorOreo(remoteMessage.getNotification().getTitle(),remoteMessage.getNotification().getBody(),mns);
            }
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    public void mayorOreo(String titulo, String body, String mns){
        String id = "mnsChanel1";
        Random ram = new Random();
        NotificationManager nm = (NotificationManager)getSystemService(Context.NOTIFICATION_SERVICE);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this,id);
        Uri defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        builder.setAutoCancel(true)
                .setWhen(System.currentTimeMillis())
                .setContentTitle(titulo)
                .setSound(defaultSound)
                .setSmallIcon(R.drawable.splashscreen)
                .setContentText(body)
                .setContentIntent(click(mns))
                .setContentInfo("new")
                .setPriority(NotificationManager.IMPORTANCE_HIGH);

        assert nm != null;
        nm.notify(ram.nextInt(5000),builder.build());
    }

    public void menorOreo(String titulo, String body, String mns){
        String id = "mnsChanel1";
        Random ram = new Random();
        NotificationManager nm = (NotificationManager)getSystemService(Context.NOTIFICATION_SERVICE);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, id)
                .setAutoCancel(true)
                .setContentTitle(titulo)
                .setSmallIcon(R.drawable.splashscreen)
                .setContentText(body)
                .setContentIntent(click(mns))
                .setWhen(System.currentTimeMillis())
                .setContentInfo("new")
                .setPriority(NotificationCompat.PRIORITY_MAX);
        assert nm != null;
        nm.notify(ram.nextInt(5000),builder.build());
    }

    public PendingIntent click(String mns){

        final Intent notify;

        service = (MainService) getApplicationContext();

        if(service.ID_USER != 0){
            notify =  new Intent(getBaseContext(), PlanTrabajo.class);
            notify.putExtra("mns", mns);
        }else{
            notify =  new Intent(getBaseContext(), MainActivity.class);
            notify.putExtra("mns", mns);
        }

        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notify,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        //return PendingIntent.getActivity(this,0,notify,PendingIntent.FLAG_UPDATE_CURRENT);
        return pendingIntent;
    }

    // Realiza una consulta a un SP enviando ciertos parámetros y retorna un modelo
    public void setSP(final String storedProcedure, final String paramsData, final VolleyCallback callback){

        requestQueue = Volley.newRequestQueue(getApplicationContext());

        StringRequest sr = new StringRequest(Request.Method.POST, "http://172.17.201.2:83/ezi/Rastreabilidad.asmx/Post", new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    if (response.length() > 0) {
                        JSONArray dataResponse = new JSONArray(response);
                        JSONObject object = dataResponse.getJSONObject(0);
                        if (object.has("error")) {
                            callback.onError("Ocurrió un error durante el registro");
                        } else {
                            callback.onSuccess(object.toString());
                        }
                        Log.d("[RESPONSE]", object.toString());
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                if (error instanceof NetworkError) {
                    callback.onError("No puede conectarse a internet...Por favor verifica la conexión!");
                } else if (error instanceof ServerError) {
                    callback.onError("El servidor no esta en linea. Por favor intentelo mas tarde!!");
                } else if (error instanceof AuthFailureError) {
                    callback.onError("Fallo en la autenticación...Por favor verifica la conexión!");
                } else if (error instanceof ParseError) {
                    callback.onError("Fallo al enlazar la informacion! Por favor intentelo mas tarde!!");
                } else if (error instanceof NoConnectionError) {
                    callback.onError("No puede conectarse a internet...Por favor verifica la conexión!!");
                } else if (error instanceof TimeoutError) {
                    callback.onError("Se agoto el tiempo de respuesta de servidor! Por favor verifica la conexión.");
                }
            }
        }){
            @Override
            public String getBodyContentType() {
                return "application/x-www-form-urlencoded; charset=UTF-8";
            }
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("storeProcedure", storedProcedure);
                params.put("param", paramsData);
                Log.d("params", params.toString());
                return params;
            }
        };
        requestQueue.add(sr);
    }
}
