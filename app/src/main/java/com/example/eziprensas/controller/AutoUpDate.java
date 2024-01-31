package com.example.eziprensas.controller;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;


import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.eziprensas.BuildConfig;
import com.example.eziprensas.Entorno;
import com.example.eziprensas.R;
import com.example.eziprensas.ServicioJSON;
import com.example.eziprensas.service.InputStreamVolleyRequest;


import java.io.File;
import java.io.FileOutputStream;

public class AutoUpDate extends AppCompatActivity {

    private static final int GET_RESPONSE_OK = 60;
    private static final int GET_RESPONSE_ERROR = 65;
    //private MainService service;
    private LinearLayout LLCargando;
    private TextView mns;
    private Button btn_reintento;
    private String url;
    File toInstall;

    public RequestQueue requestQueue;

    private final Handler mHandler = new Handler(new Handler.Callback() {
        @Override
        public boolean handleMessage(Message msg) {
            switch (msg.what) {
                case GET_RESPONSE_OK:
                    install();
                    break;
                case GET_RESPONSE_ERROR:
                    mns.setText("Ocurrio un error al descargar \nVerifica el estado de tu Red...");
                    btn_reintento.setVisibility(View.VISIBLE);
                    LLCargando.setVisibility(View.INVISIBLE);
                    break;
            }
            return false;
        }
    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(Entorno.theme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auto_up_date);

        url = getIntent().getExtras().getString("url");

        TextView tuVersion = findViewById(R.id.tu_version);
        TextView versionActual = findViewById(R.id.version_actual);


        LLCargando = findViewById(R.id.LLdownload);
        mns = findViewById(R.id.TVmnsD);
        btn_reintento = findViewById(R.id.btn_reintento);

        if(isExternalStorageWritable()){

            getApk(url,mHandler);
            btn_reintento.setVisibility(View.INVISIBLE);
            LLCargando.setVisibility(View.VISIBLE);
            mns.setText("descargando...");
        }else{
            btn_reintento.setVisibility(View.INVISIBLE);
            LLCargando.setVisibility(View.INVISIBLE);
            mns.setText("Verifica espacio de almacenamiento para realizar la descarga");
        }

        btn_reintento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                btn_reintento.setVisibility(View.INVISIBLE);
                LLCargando.setVisibility(View.VISIBLE);
                mns.setText("descargando...");
                getApk(url,mHandler);
            }
        });
        tuVersion.setText(BuildConfig.VERSION_NAME);
        versionActual.setText(getIntent().getExtras().getString("vActual"));
    }

    @Override
    public void onBackPressed() {
        Toast.makeText(this,"Espera por favor, estoy trabajando...",Toast.LENGTH_LONG).show();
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

        ServicioJSON.getInstance().addToRequestQueue(request);

    }


    private void install(){
        toInstall = new File( AutoUpDate.this.getFilesDir(), "update.apk");
        mns.setText("");
        btn_reintento.setVisibility(View.VISIBLE);
        if ( toInstall.exists() ) {
            Intent intent;
            LLCargando.setVisibility(View.GONE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                Uri apkUri = FileProvider.getUriForFile(AutoUpDate.this, BuildConfig.APPLICATION_ID + ".fileprovider", toInstall);
                intent = new Intent(Intent.ACTION_INSTALL_PACKAGE);
                intent.setData(apkUri);
                intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } else {
                toInstall.setReadable(true, false);
                intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(Uri.fromFile(toInstall), "application/vnd.android.package-archive");
            }
            this.startActivity(intent);
        }else{
            Toast.makeText(AutoUpDate.this,"El archivo update.apk no existe",Toast.LENGTH_LONG).show();
        }
    }

    //Permisos
    public boolean isExternalStorageWritable() {
        String state = Environment.getExternalStorageState();
        if (Environment.MEDIA_MOUNTED.equals(state)) {
            return true;
        }
        return false;
    }
}