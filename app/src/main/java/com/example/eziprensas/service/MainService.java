package com.example.eziprensas.service;

import android.app.ActivityManager;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.eziprensas.BuildConfig;
import com.example.eziprensas.Entorno;
import com.example.eziprensas.MainActivity;
import com.example.eziprensas.R;
import com.example.eziprensas.controller.dialogs.DialogResponse;
import com.example.eziprensas.interfaces.VolleyCallback;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class MainService extends Application {
    private static final int LOADING = 1;
    public static final int OK = 2;
    public static final int ERROR = 3;
    private static final int PING = 4;
    private static final int OK_R = 5;
    private static final int SET_RESPONSE_OK = 50;
    private static final int SET_RESPONSE_ERROR = 55;
    private static final int GET_RESPONSE_OK = 60;
    private static final int GET_RESPONSE_ERROR = 65;
    private static final int SET_RESPONSE_OK_R = 70;
    public static final int  MY_TIMEOUT = 120000; //2 min

    //-------------------------------PARA PRODUCCION 192.168.4.5------------------------------------
    public String urlPing = BuildConfig.ACCESS_PING;
    private String urlAuthenticate = BuildConfig.ACCESS_AUTHENTICATE;
    private String urlCustomers = BuildConfig.ACCESS_CUSTOMERS;

    private String urlCustomersDownload = BuildConfig.ACCESS_CUSTOMERS_DOWNLOAD;
    //---------------------------------------------------------------------------------------------

    //-------------------------------PARA PRUEBAS EZISOL 172----------------------------------------
    /*private String urlPing = BuildConfig.ACCESS_PING_172;
    private String urlAuthenticate = BuildConfig.ACCESS_AUTHENTICATE_172;
    private String urlCustomers = BuildConfig.ACCESS_CUSTOMERS_172;
    private String urlCustomersXml = BuildConfig.ACCESS_CUSTOMERS_XML_172;
    private String urlCustomersDownload = BuildConfig.ACCESS_CUSTOMERS_DOWNLOAD_172;*/
    //----------------------------------------------------------------------------------------------

    //----------------------------------INFORMACION USUARIO-----------------------------------------
    public int ID_USER = 0,ID_PLANTA = 0,exito = 0;
    public String USER = "", CLAVE_QR = "",PWS = "",USUARIO = "";
    private String TOKEN, COD_LOGIN = "";//""9JCNzITMiojIzdHciwiI6Vmdhh2YyJiOiIXZzVnIsIyUX5Wan9GTfB1UiojIl1WYu9FczJyexo3MtQXZyNWZT1ybk5WZz9mU" ;
    //----------------------------------------------------------------------------------------------
    //----------------------------------JSON CONFIGURACION-----------------------------------------
    public boolean camara = true;
    //----------------------------------------------------------------------------------------------

    private static MainService nInstancia;
    private static RequestQueue peticion;
    private static String TAG="DEFAULT";
    private Runnable RunnableToken;
    private Handler hTimeOutToken;
    private KeySecurity keyS = new KeySecurity();

    public JSONArray JsonReturn;
    public String messageServer;
    public DialogResponse DialogResponseWS;
    public RequestQueue requestQueue;
    public Context context;
    public Handler mhandler;
    public Preferences sesion;


    private final Handler thisHandlerMainService = new Handler(new Handler.Callback(){
        @Override
        public boolean handleMessage(Message msg) {
            switch (msg.what){
                case SET_RESPONSE_OK:
                    DialogResponseWS.update(false,OK,messageServer);
                    break;
                case SET_RESPONSE_OK_R:
                    Message mngs = Message.obtain();
                    mngs.what = msg.arg1;
                    mhandler.sendMessage(mngs);
                    DialogResponseWS.update(false,OK_R,messageServer);
                    break;
                case SET_RESPONSE_ERROR:
                    DialogResponseWS.update(false,ERROR,messageServer);
                    break;
                case GET_RESPONSE_OK:
                    Message mng = Message.obtain();
                    mng.what = msg.arg1;
                    mhandler.sendMessage(mng);
                    break;
                case GET_RESPONSE_ERROR:
                    DialogResponseWS.update(false,ERROR,"ERROR\n Al cargar tus datos :(\n Inténtalo más tarde..");
                    break;
            }
            return false;
        }
    });


    //Get tipo de Servidor 0:Produccion 4.5  1:Pruebas  2:Externo
    @Override
    public void onCreate() {
        super.onCreate();
        sesion = new Preferences(this);
        camara = sesion.getCamara();

        switch (sesion.getTipoService()){
            case "0"://192.168.4.5
                changeServerProduccion();
                break;
            case "1":// Ezisol 172
                changeServerPruebas();
                break;
            case "2"://Lo que tenga firebase
                FirebaseDatabase database = FirebaseDatabase.getInstance("https://ezimetales.firebaseio.com/");
                DatabaseReference myRef = database.getReference("Etiquetas");

                myRef.addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if(snapshot.exists()){
                            Boolean use_url =  (Boolean) snapshot.child("use_url").getValue();
                            if(use_url != null){
                                if(use_url.equals(Boolean.TRUE)){
                                    changeServerExterno(snapshot.child("url_ping").getValue().toString(),
                                            snapshot.child("url_autenticate").getValue().toString(),
                                            snapshot.child("url_customers").getValue().toString(),
                                            snapshot.child("url_customers_xml").getValue().toString(),
                                            snapshot.child("url_customers_download").getValue().toString());
                                }else if(use_url.equals(Boolean.FALSE)){
                                    if(!sesion.getTipoService().equals("1")){
                                        if(!urlPing.equals(BuildConfig.ACCESS_PING)){
                                            cerrarSesion();
                                        }
                                        changeServerProduccion();
                                    }
                                }
                            }
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        changeServerProduccion();
                        Toast.makeText(getApplicationContext(),"ERROR \n¡URGENTE! Comunica al Dpto. de Datos \n- FIREBASE -", Toast.LENGTH_LONG).show();
                    }
                });
                break;
        }
        RunnableToken = new Runnable() {
            public void run()
            {
                if(isExecute()){
                    updateTokenn();
                }
                hTimeOutToken.postDelayed(RunnableToken, 570000);
            }
        };
        hTimeOutToken = new Handler();
        //Servicio Miguel
        nInstancia = this;
        requestQueue = Volley.newRequestQueue(nInstancia);
    }

    public void MainService(Context context) {
        this.context = context;
        DialogResponseWS = new DialogResponse(context);
    }

    public boolean isExecute() { //Verifica si la aplicación esta en primier plano
        ActivityManager activityManager = (ActivityManager) this.getSystemService(ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> processInfos = activityManager.getRunningAppProcesses();
        for (ActivityManager.RunningAppProcessInfo info : processInfos) {
            if (BuildConfig.APPLICATION_ID.equalsIgnoreCase(info.processName) && ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND == info.importance)
                return true;
        }
        return false;
    }

    public void autoToken(){
        //Log.e("BadEZI","-----> Go Auto Token");
        hTimeOutToken.removeCallbacks(RunnableToken);
        ConnectivityManager cm =
                (ConnectivityManager) this.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        if (activeNetwork != null && activeNetwork.isConnectedOrConnecting()) {
            hTimeOutToken.postDelayed(RunnableToken, 570000); //9.5 minutos 570000
        }
    }

    public void stopAutoToken(){
        //Log.e("BadEZI","-----> Stop Auto Token");
        hTimeOutToken.removeCallbacks(RunnableToken);
    }

    public void setCod_Login(String cod){
        COD_LOGIN = cod;
    }

    public JSONArray getJsonReturn(){ return JsonReturn; }

    public void ping(){
        JsonArrayRequest JArray = new JsonArrayRequest
                (Request.Method.GET, urlPing, null, new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            if(((response.getJSONObject(0)).getString("exito")).equals("True")){
                                DialogResponseWS.update(true,PING,"1");
                            }else if(((response.getJSONObject(0)).getString("exito")).equals("False")){
                                DialogResponseWS.update(true,PING,"0");
                            }
                        } catch (JSONException e) {
                            DialogResponseWS.update(false,ERROR,"Error TryCatch 204 Servidor\n¡Contacta a un desarrollador!");
                            Log.e("BadEZI","Error en el try del Server Ping");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        NetworkResponse response = error.networkResponse;
                        if(response != null && response.data != null){
                            DialogResponseWS.update(false,ERROR,"Error "+response.statusCode);
                        }else{
                            String errorMessage=error.getClass().getSimpleName();
                            if(!TextUtils.isEmpty(errorMessage)){
                                DialogResponseWS.update(false,ERROR,"Error 424 "+errorMessage);
                            }
                        }
                    }
                });
        JArray.setRetryPolicy(new DefaultRetryPolicy(MY_TIMEOUT, 0,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(JArray);
    }

    public void updateTokenn(){
        JSONObject jsonObj = new JSONObject();
        try {
            jsonObj.put("code", keyS.decrypt(COD_LOGIN));
            JsonArrayRequest JArray = new JsonArrayRequest
                    (Request.Method.POST, urlAuthenticate, new JSONArray().put(jsonObj), new Response.Listener<JSONArray>() {
                        @Override
                        public void onResponse(JSONArray response) {
                            try {
                                messageServer = "";
                                TOKEN = (response.getJSONObject(0)).getString("token");
                                Log.e("BadEZI","------------> Se Actualizo token");
                            } catch (JSONException e) {
                                Toast.makeText(context,"No eres tú, somos nosotros cierra sesión e intenta de nuevo",Toast.LENGTH_LONG).show();
                                Log.e("BadEZI","Error en el try del Server TOKEN");
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            String message = "";
                            NetworkResponse response = error.networkResponse;
                            if(response != null && response.data != null){
                                message += response.statusCode +  " ";
                            }
                            if (error instanceof NetworkError) {
                                message += "TOKEN -> Error. No puede conectarse a internet...Por favor verifica la conexión!";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            } else if (error instanceof ServerError) {
                                message += "TOKEN -> Error. Por favor intentelo mas tarde!!";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            } else if (error instanceof ParseError) {
                                message += "TOKEN -> Error. Fallo al enlazar la informacion! Por favor intentelo mas tarde!!";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            } else if (error instanceof NoConnectionError) {
                                message += "TOKEN -> Error. No puede conectarse... Por favor verifica la conexión!!";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            } else if (error instanceof TimeoutError) {
                                message += "TOKEN -> Error. Se agoto el tiempo de respuesta de servidor! Por favor verifica la conexión.";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            }
                        }
                    });
            JArray.setRetryPolicy(new DefaultRetryPolicy(MY_TIMEOUT, 0,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(JArray);
        } catch (JSONException e) {
            Log.e("BadEZI","Error en el try inicial del Server TOKEN");
        }
    }

    public void updateTokenn(final String data64, final int metodo, final Handler handler, final int tipo, final boolean retorna){
        Log.e("BadEZI","data = "+ data64 + "Cod Login_  :" +COD_LOGIN);
        JSONObject jsonObj = new JSONObject();
        try {
            jsonObj.put("code", keyS.decrypt(COD_LOGIN));
            JsonArrayRequest JArray = new JsonArrayRequest
                    (Request.Method.POST, urlAuthenticate, new JSONArray().put(jsonObj), new Response.Listener<JSONArray>() {
                        @Override
                        public void onResponse(JSONArray response) {
                            try {
                                messageServer = "";
                                TOKEN = (response.getJSONObject(0)).getString("token");
                                switch (tipo){
                                    case 1://get
                                        Log.e("BadEZI","----------------------------------amonos");
                                        get(data64,metodo,handler);
                                        break;
                                    case 2://getSimple
                                        getSimple(data64,metodo,handler);
                                        break;
                                    case 3://set
                                        set(data64, metodo, handler,retorna);
                                        break;


                                }
                            } catch (JSONException e) {
                                Toast.makeText(context,"No eres tú, somos nosotros cierra sesión e intenta de nuevo",Toast.LENGTH_LONG).show();
                                Log.e("BadEZI","Error en el try del Server TOKEN");
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            NetworkResponse response = error.networkResponse;
                            if(response != null && response.data != null){
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,"Credenciales incorrectas!!");
                            }else{
                                String errorMessage=error.getClass().getSimpleName();
                                if(!TextUtils.isEmpty(errorMessage)){
                                    DialogResponseWS.cancel();
                                    DialogResponseWS.update(false,ERROR,"Error "+errorMessage);
                                }
                            }
                        }
                    });
            JArray.setRetryPolicy(new DefaultRetryPolicy(MY_TIMEOUT, 0,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(JArray);
        } catch (JSONException e) {
            Log.e("BadEZI","Error en el try inicial del Server TOKEN");
        }
    }

    public void get(final String data64, final int metodo, final Handler handler){
        mhandler = handler;
        DialogResponseWS.update(false,LOADING,null);
        JSONObject jsonObj = new JSONObject();
        try {
            JsonReturn = new JSONArray("[]");
            jsonObj.put("code", keyS.GetJsonBase(data64));
            JsonArrayRequest JArray = new JsonArrayRequest
                    (Request.Method.POST, urlCustomers, new JSONArray().put(jsonObj), new Response.Listener<JSONArray>() {
                        @Override
                        public void onResponse(JSONArray response) {
                            Message mng = Message.obtain();
                            try {
                                for (int i = 0; i<response.length(); i++){
                                    JsonReturn.put(response.getJSONObject(i));
                                }
                                mng.what = GET_RESPONSE_OK;
                                mng.arg1 = metodo;
                                thisHandlerMainService.sendMessage(mng);
                                DialogResponseWS.cancel();
                            } catch (JSONException er) {
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,"Error GET 204 Servidor\n¡Contacta a un desarrollador!");
                                Log.e("BadEZI","Error en el try del Server GET");
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            String message = "";
                            NetworkResponse response = error.networkResponse;
                            if(response != null && response.data != null){
                                message += response.statusCode +  " ";
                            }
                            if (error instanceof NetworkError) {
                                message += "No puede conectarse a internet...Por favor verifica la conexión!";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            } else if (error instanceof ServerError) {
                                updateTokenn(data64,metodo,handler,1,true);
                                DialogResponseWS.cancel();
                            } else if (error instanceof ParseError) {
                                message += "Fallo al enlazar la informacion! Por favor intentelo mas tarde!!";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            } else if (error instanceof NoConnectionError) {
                                message += "No puede conectarse... Por favor verifica la conexión!!";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            } else if (error instanceof TimeoutError) {
                                message += "Se agoto el tiempo de respuesta de servidor! Por favor verifica la conexión.";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            }

                        }
                    }) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    headers.put("Authorization", "Bearer " + TOKEN);
                    return headers;
                }
            };
            JArray.setRetryPolicy(new DefaultRetryPolicy(MY_TIMEOUT, 0,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(JArray);
        } catch (JSONException e) {
            DialogResponseWS.cancel();
            DialogResponseWS.update(false,ERROR,"!! HEY LO ROMPISTE !!\nIntenta iniciando sesión nuevamente");
            Log.e("BadEZI","Error en el try inicial del Server GET");
        }
    }

    public void getSimple(final String data64, final int metodo, final Handler handler){
        mhandler = handler;
        JSONObject jsonObj = new JSONObject();
        try {
            JsonReturn = new JSONArray("[]");
            jsonObj.put("code", keyS.GetJsonBase(data64));
            JsonArrayRequest JArray = new JsonArrayRequest
                    (Request.Method.POST, urlCustomers, new JSONArray().put(jsonObj), new Response.Listener<JSONArray>() {
                        @Override
                        public void onResponse(JSONArray response) {
                            Message mng = Message.obtain();
                            try {
                                for (int i = 0; i<response.length(); i++){
                                    JsonReturn.put(response.getJSONObject(i));
                                }
                                mng.what = GET_RESPONSE_OK;
                                mng.arg1 = metodo;
                                thisHandlerMainService.sendMessage(mng);
                            } catch (JSONException er) {
                                DialogResponseWS.update(false,ERROR,"Error GET 204 Servidor\n¡Contacta a un desarrollador!");
                                Log.e("BadEZI","Error en el try del Server GET");
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            String message = "";
                            NetworkResponse response = error.networkResponse;
                            if(response != null && response.data != null){
                                message += response.statusCode +  " ";
                            }
                            if (error instanceof NetworkError) {
                                message += "No puede conectarse a internet...Por favor verifica la conexión!";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            } else if (error instanceof ServerError) {
                                updateTokenn(data64,metodo,handler,2,true);
                            } else if (error instanceof ParseError) {
                                message += "Fallo al enlazar la informacion! Por favor intentelo mas tarde!!";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            } else if (error instanceof NoConnectionError) {
                                message += "No puede conectarse... Por favor verifica la conexión!!";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            } else if (error instanceof TimeoutError) {
                                message += "Se agoto el tiempo de respuesta de servidor! Por favor verifica la conexión.";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            }
                        }
                    }) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    headers.put("Authorization", "Bearer " + TOKEN);
                    return headers;
                }
            };
            JArray.setRetryPolicy(new DefaultRetryPolicy(MY_TIMEOUT, 0,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(JArray);
        } catch (JSONException e) {
            DialogResponseWS.update(false,ERROR,"!! HEY LO ROMPISTE !!\nIntenta iniciando sesión nuevamente");
            Log.e("BadEZI","Error en el try inicial del Server GET");
        }
    }

    public void set(final String data64, final int metodo, final Handler handler, final boolean retorna){
        mhandler = handler;
        exito = 0;
        DialogResponseWS.update(false,LOADING,null);
        JSONObject jsonObj = new JSONObject();
        try {
            JsonReturn = new JSONArray("[]");
            jsonObj.put("code", keyS.GetJsonBase(data64));
            JsonArrayRequest JArray = new JsonArrayRequest
                    (Request.Method.POST, urlCustomers, new JSONArray().put(jsonObj), new Response.Listener<JSONArray>() {
                        @Override
                        public void onResponse(JSONArray response) {
                            Message mng = Message.obtain();
                            DialogResponseWS.cancel();
                            try {
                                    if(response.length()>0){
                                        exito = response.getJSONObject(0).getInt("exito");
                                        messageServer = response.getJSONObject(0).getString("mensaje");
                                        if(exito == 1){
                                            if(retorna){
                                                mng.what = SET_RESPONSE_OK_R;
                                                mng.arg1 = metodo;
                                                thisHandlerMainService.sendMessage(mng);
                                            }else{
                                                mng.what = SET_RESPONSE_OK;
                                                thisHandlerMainService.sendMessage(mng);
                                            }
                                        }else{
                                            mng.what = SET_RESPONSE_ERROR;
                                            thisHandlerMainService.sendMessage(mng);
                                        }
                                    }else{
                                        DialogResponseWS.update(false,ERROR,"Error GET 204 Servidor\n¡Contacta a un desarrollador!");
                                    }

                            } catch (JSONException er) {
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,"Error GET 204 Servidor\n¡Contacta a un desarrollador!");
                                Log.e("BadEZI","Error en el try del Server SET");
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            String message = "";
                            NetworkResponse response = error.networkResponse;
                            if(response != null && response.data != null){
                                message += response.statusCode +  " ";
                            }
                            if (error instanceof NetworkError) {
                                message += "No puede conectarse a internet...Por favor verifica la conexión!";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            } else if (error instanceof ServerError) {
                                updateTokenn(data64, metodo, handler, 3,retorna);
                            } else if (error instanceof ParseError) {
                                message += "Fallo al enlazar la informacion! Por favor intentelo mas tarde!!";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            } else if (error instanceof NoConnectionError) {
                                message += "No puede conectarse... Por favor verifica la conexión!!";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            } else if (error instanceof TimeoutError) {
                                message += "Se agoto el tiempo de respuesta de servidor! Por favor verifica la conexión.";
                                DialogResponseWS.cancel();
                                DialogResponseWS.update(false,ERROR,message);
                            }

                        }
                    }) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    headers.put("Authorization", "Bearer " + TOKEN);
                    return headers;
                }
            };
            JArray.setRetryPolicy(new DefaultRetryPolicy(MY_TIMEOUT, 0,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            requestQueue.add(JArray);
        } catch (JSONException e) {
            DialogResponseWS.cancel();
            DialogResponseWS.update(false,ERROR,"!! HEY LO ROMPISTE !!\nIntenta iniciando sesión nuevamente");
            Log.e("BadEZI","Error en el try inicial del Server GET");
        }
    }

    // Realiza una consulta a un SP enviando ciertos parámetros y retorna un modelo
    public void setSP(final String storedProcedure, final String paramsData, final VolleyCallback callback){

        RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());

        StringRequest sr = new StringRequest(Request.Method.POST, Entorno.getInstance().Liga() + "Post", new Response.Listener<String>() {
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


    public void getArchivo(final String url, final String nombreArchivo, final Handler handler){
        DialogResponseWS.update(false,LOADING,null);
        InputStreamVolleyRequest request = new InputStreamVolleyRequest(Request.Method.GET, (urlCustomersDownload+url),"",
                new Response.Listener<byte[]>() {
                    @Override
                    public void onResponse(byte[] response) {
                        Message mng = Message.obtain();
                        try {
                            if (response != null) {

                                File dir = new File(getApplicationContext().getFilesDir(), "/shared_pdf");
                                dir.mkdir();
                                File f = new File(dir,nombreArchivo);
                                File[] files = dir.listFiles();
                                if(files != null)
                                    for(File file : files) {
                                        file.delete();
                                    }
                                FileOutputStream outputStream = new FileOutputStream(f);
                                outputStream.write(response);
                                outputStream.close();
                                DialogResponseWS.cancel();
                                mng.what = GET_RESPONSE_OK;
                                handler.sendMessage(mng);
                            }
                        } catch (Exception e) {
                            DialogResponseWS.cancel();
                            mng.what = GET_RESPONSE_ERROR;
                            handler.sendMessage(mng);
                            e.printStackTrace();
                        }
                    }
                } ,new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                String message = "";
                NetworkResponse response = error.networkResponse;
                if(response != null && response.data != null){
                    message += response.statusCode +  " ";
                }
                if (error instanceof NetworkError) {
                    message += "No puede conectarse a internet...Por favor verifica la conexión!";
                    DialogResponseWS.cancel();
                    DialogResponseWS.update(false,ERROR,message);
                } else if (error instanceof ServerError) {
                    updateTokenn();
                    getArchivo(url,nombreArchivo,handler);
                } else if (error instanceof ParseError) {
                    message += "Fallo al enlazar la informacion! Por favor intentelo mas tarde!!";
                    DialogResponseWS.cancel();
                    DialogResponseWS.update(false,ERROR,message);
                } else if (error instanceof NoConnectionError) {
                    message += "No puede conectarse... Por favor verifica la conexión!!";
                    DialogResponseWS.cancel();
                    DialogResponseWS.update(false,ERROR,message);
                } else if (error instanceof TimeoutError) {
                    message += "Se agoto el tiempo de respuesta de servidor! Por favor verifica la conexión.";
                    DialogResponseWS.cancel();
                    DialogResponseWS.update(false,ERROR,message);
                }
            }
        },null){
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                headers.put("Authorization", "Bearer " + TOKEN);
                return headers;
            }
        };
        requestQueue.add(request);
    }

    public void getApk(final String url, final  Handler handler){
        InputStreamVolleyRequest request = new InputStreamVolleyRequest(Request.Method.GET, url,"",
                new Response.Listener<byte[]>() {
                    @Override
                    public void onResponse(byte[] response) {
                        Message mng = Message.obtain();
                        try {
                            if (response != null) {
                                FileOutputStream outputStream;
                                outputStream = openFileOutput("update.apk", Context.MODE_PRIVATE);
                                outputStream.write(response);
                                outputStream.close();
                                mng.what = GET_RESPONSE_OK;
                                handler.sendMessage(mng);
                            }
                        } catch (Exception e) {
                            mng.what = GET_RESPONSE_ERROR;
                            handler.sendMessage(mng);
                            e.printStackTrace();
                        }
                    }
                } ,new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Message mng = Message.obtain();
                mng.what = GET_RESPONSE_ERROR;
                handler.sendMessage(mng);
                error.printStackTrace();
            }
        },null){
        };
        requestQueue.add(request);
    }

    //Get tipo de Servidor 0:Produccion 4.5  1:Pruebas  2:Externo

    public void cerrarSesion(){
        Intent main = new Intent(getApplicationContext(), MainActivity.class);
        context.startActivity(main);
        camara = sesion.getCamara();
        ID_PLANTA = 0;
        ID_USER = 0;
        USER = "";
        COD_LOGIN = "";
        TOKEN = "";
    }

    public void changeServerProduccion(){
        sesion.setTipoService("0");
        Entorno.theme = R.style.AppTheme;
        urlPing = BuildConfig.ACCESS_PING;
        urlAuthenticate = BuildConfig.ACCESS_AUTHENTICATE;
        urlCustomers = BuildConfig.ACCESS_CUSTOMERS;
        urlCustomersDownload = BuildConfig.ACCESS_CUSTOMERS_DOWNLOAD;

    }

    public void changeServerPruebas(){
        sesion.setTipoService("1");
        Entorno.theme = R.style.AppTheme2;
        urlPing = BuildConfig.ACCESS_PING_172;
        urlAuthenticate = BuildConfig.ACCESS_AUTHENTICATE_172;
        urlCustomers = BuildConfig.ACCESS_CUSTOMERS_172;
        urlCustomersDownload = BuildConfig.ACCESS_CUSTOMERS_DOWNLOAD_172;
    }

    public void changeServerExterno(String ping,String autenticate ,String customers,String customersXml,String CustomersDownload){
        sesion.setTipoService("2");
        Entorno.theme = R.style.AppTheme3;
        urlPing = ping;
        urlAuthenticate = autenticate;
        urlCustomers = customers;
        urlCustomersDownload = CustomersDownload;
    }

    //Service Miguel
    public static synchronized MainService getInstance() {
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

