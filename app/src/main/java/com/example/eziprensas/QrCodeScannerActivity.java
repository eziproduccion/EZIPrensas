package com.example.eziprensas;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.google.zxing.Result;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import me.dm7.barcodescanner.zxing.ZXingScannerView;

import static android.Manifest.permission.CAMERA;

public class QrCodeScannerActivity extends Entorno implements ZXingScannerView.ResultHandler

{

    //region Atributos

    JSONObject Origen,Destino;
    String objOrigen,objDestino,datos,array,folio;
    int posicion;
    private static final int REQUEST_CAMERA = 1;
    private ZXingScannerView mScannerView;

    //endregion

    //region Eventos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTitle(Entorno.title);
        setTheme(Entorno.theme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_code_scanner);
        objOrigen=getIntent().getExtras().getString("objOrigen");
        objDestino=getIntent().getExtras().getString("objDestino");
        posicion=getIntent().getExtras().getInt("posicion");
        datos=getIntent().getExtras().getString("datos");
        array=getIntent().getExtras().getString("array");
        InicializarDatos();

        mScannerView = new ZXingScannerView(this);
        setContentView(mScannerView);
        int currentapiVersion = Build.VERSION.SDK_INT;
        if (currentapiVersion >= Build.VERSION_CODES.M) {

            if(!checkPermission())
                requestPermission();

            /*
            if (checkPermission()) {
                Toast.makeText(getApplicationContext(), "\n" +
                        "Permiso ya concedido", Toast.LENGTH_LONG).show();
            }
            else {
                requestPermission();
            }
            */
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        int currentapiVersion = Build.VERSION.SDK_INT;
        if (currentapiVersion >= Build.VERSION_CODES.M) {
            if (checkPermission()) {
                if(mScannerView == null) {
                    mScannerView = new ZXingScannerView(this);
                    setContentView(mScannerView);
                }
                mScannerView.setResultHandler(this);
                mScannerView.startCamera();
            } else {
                requestPermission();
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mScannerView.stopCamera();
    }

    @Override
    public void handleResult(Result rawResult) {

        final String result = rawResult.getText();
        Log.d("QRCodeScanner", rawResult.getText());
        Log.d("QRCodeScanner", rawResult.getBarcodeFormat().toString());

         /*
        if(Entorno.pantalla.toString().equals(Entorno.menu.armadokits.toString())){

            try{

                Integer.parseInt(result);
                folio=result;
                ValidarEtiqueta(Entorno.liga+"consultaDatos2",result,Entorno.idMaterial);

            }catch (Exception ex){
                mScannerView.resumeCameraPreview(QrCodeScannerActivity.this);
            }

        }
        else if(Entorno.pantalla.toString().equals(Entorno.menu.consultaDibujo.toString())){

           try{

             Integer.parseInt(result);
             folio=result;
             ValidarEtiqueta(Entorno.liga+"consultaDatos2",result,Entorno.idMaterial);

           }catch (Exception ex){
            mScannerView.resumeCameraPreview(QrCodeScannerActivity.this);
           }
        }
        else {

            try {
                if (posicion == 1) {
                    Destino.put("idEtiqueta", result);
                    Destino.put("punto", "destino");
                } else {
                    Origen.put("idEtiqueta", result);
                    Origen.put("punto", "origen");
                }

                Intent pop = new Intent(QrCodeScannerActivity.this, movimientoMaterial.class);
                pop.putExtra("datos", datos);
                pop.putExtra("objDestino", Destino.toString());
                pop.putExtra("objOrigen", Origen.toString());
                pop.putExtra("array", array);
                startActivity(pop);
            } catch (JSONException e) {
                e.printStackTrace();
            }

        }



        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Resultado:");
        builder.setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                     try {

                         if( posicion == 1) {
                             Destino.put("idEtiqueta", result);
                             Destino.put("punto", "destino");
                         }else
                         {
                             Origen.put("idEtiqueta", result);
                             Origen.put("punto", "origen");
                         }


                         Intent pop = new Intent(QrCodeScannerActivity.this, movimientoMaterial.class);
                         pop.putExtra("datos",datos);
                         pop.putExtra("objDestino",Destino.toString());
                         pop.putExtra("objOrigen",Origen.toString());
                         pop.putExtra("array",array);
                         startActivity(pop);

                     } catch (JSONException e) {
                         e.printStackTrace();
                     }


            }
        });

        builder.setNeutralButton("Cancelar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                mScannerView.resumeCameraPreview(QrCodeScannerActivity.this);
            }
        });
        builder.setMessage(rawResult.getText());
        AlertDialog alert1 = builder.create();
        alert1.setCancelable(false);
        alert1.setCanceledOnTouchOutside(false);
        alert1.show();
        */

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        mScannerView.stopCamera();

        /*
        if(Entorno.pantalla.equals(Entorno.menu.armadokits.toString())){
            Intent pop = new Intent(this,ArmadoKits.class);
            pop.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            pop.putExtra("array",array);
            startActivity(pop);

        }
        else if(Entorno.pantalla.equals(Entorno.menu.ReposicionPiezas.toString())){
            Intent pop = new Intent(this,ReposicionPiezas.class);
            pop.putExtra("array",array);
            startActivity(pop);
        }

        else{
            Intent pop = new Intent(this,movimientoMaterial.class);
            pop.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            pop.putExtra("array",array);
            pop.putExtra("datos",datos);
            pop.putExtra("objDestino",Destino.toString());
            pop.putExtra("objOrigen",Origen.toString());
            startActivity(pop);
        }

       */

    }

    //endregion

    //region Métodos y funciones

    private void InicializarDatos(){


        /*
        if(!Entorno.pantalla.equals(Entorno.menu.armadokits)) {
            try {

                if (objOrigen != null)
                    Origen = new JSONObject(objOrigen);
                else
                    Origen = new JSONObject();

                if (objDestino != null)
                    Destino = new JSONObject(objDestino);
                else
                    Destino = new JSONObject();

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        */
    }

    private boolean checkPermission() {
        return ( ContextCompat.checkSelfPermission(getApplicationContext(), CAMERA ) == PackageManager.PERMISSION_GRANTED);
    }

    private void requestPermission() {
        ActivityCompat.requestPermissions(this, new String[]{CAMERA}, REQUEST_CAMERA);
    }

    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        switch (requestCode) {
            case REQUEST_CAMERA:
                if (grantResults.length > 0) {

                    boolean cameraAccepted = grantResults[0] == PackageManager.PERMISSION_GRANTED;
                    if (cameraAccepted){
                        Toast.makeText(getApplicationContext(), "Permiso concedido, ahora puedes acceder a la cámara", Toast.LENGTH_LONG).show();
                    }else {
                        Toast.makeText(getApplicationContext(), "Permiso denegado, no puede acceder a la cámara", Toast.LENGTH_LONG).show();
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            if (shouldShowRequestPermissionRationale(CAMERA)) {
                                showMessageOKCancel("\n" +"Debe permitir el acceso a ambos permisos",
                                        new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface dialog, int which) {
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                                    requestPermissions(new String[]{CAMERA},
                                                            REQUEST_CAMERA);
                                                }
                                            }
                                        });
                                return;
                            }
                        }
                    }
                }
                break;
        }
    }

    private void showMessageOKCancel(String message, DialogInterface.OnClickListener okListener) {
        new android.support.v7.app.AlertDialog.Builder(QrCodeScannerActivity.this)
                .setMessage(message)
                .setPositiveButton("Aceptar", okListener)
                .setNegativeButton("Cancelar", null)
                .create()
                .show();
    }



    //endregion


}
