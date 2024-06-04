package com.example.eziprensas;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;

import androidx.core.content.FileProvider;

import android.os.Handler;
import android.os.Message;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Map;

public class verDibujo extends Entorno implements View.OnClickListener, View.OnFocusChangeListener  {

    //region Atributos

    private JSONArray dtDemanda,dtArchivos;
    private String  numeroParte, nombreArchivo,anexo;
    private EditText txtNumeroParte, txtDescripcion, txtCliente, txtProFabricacion;
    private ImageView imgDibujo;
    private int No=0,Tr=0,Pz=100,index=0,idMaterial,idProceso;
    private boolean selecionado=false;
    private TableLayout header,body,demanda;

    private enum evento{
      descargarArchivo
    }
    private evento op;

    //endregion

    //region Eventos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTitle(Entorno.title);
        setTheme(Entorno.theme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver_dibujo);
        idMaterial=getIntent().getExtras().getInt("idMaterial");
        InicializarDatos();

    }

    @SuppressLint("NonConstantResourceId")
    @Override
    public void onClick(View view) {


        if(selecionado) {

            switch (view.getId()) {

                case R.id.btnver:

                    pd = new ProgressDialog(verDibujo.this);
                    pd.setMessage("Cargando ...");
                    pd.setTitle("Consultando PDF");
                    pd.setOnDismissListener(this);
                    pd.setCancelable(false);
                    pd.show();

                    op= verDibujo.evento.descargarArchivo;
                    nInstancia.NombreArchivo(nombreArchivo);
                    nInstancia.Anexo(anexo);
                    nInstancia.Context(this);
                  //  nInstancia.updateTokenn();

                    String mUrl = "?anexo="+anexo+"&nombreArchivo="+nombreArchivo;
                    nInstancia.getArchivo(mUrl,nombreArchivo);



                    break;
            }
        }
        else{

            MostrarMensajeCorto(nInstancia.Mensajes.get("MSGQUERY2"),this);
        }

    }



    @Override
    public void onFocusChange(View view, boolean b) {

        if( view!= null){

            if(b) {
                selecionado=true;
                try {

                    TableRow row = (TableRow) view;
                    index=row.getId();
                    JSONObject obj;
                    JSONArray json=dtArchivos;

                    for (int i=0;i < json.length();i++){

                        obj=json.getJSONObject(i);

                        if(obj.getInt("id")==index){

                            nombreArchivo=obj.getString("nombreArchivo");
                            anexo=obj.getString("archivo");

                            break;
                        }
                    }



                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }else
                selecionado=false;
        }

    }

    @Override
    public void onBackPressed() {
        finish();
    }


    @Override
    public void onDismiss(final DialogInterface dialog) {
        super.onDismiss(dialog);
        final Activity activity = verDibujo.getInstance();
        if (activity instanceof DialogInterface.OnDismissListener) {
            ((DialogInterface.OnDismissListener) activity).onDismiss(dialog);
            if (op == evento.descargarArchivo) {

                if (nInstancia.Exito()) {
                    verFile(nombreArchivo);
                } else
                    Entorno.MostrarMensajeCorto(nInstancia.Message(), this);
            }
        }
    }

    //endregion

    //region Metodos

    private void ConsultarDatos(String url, String storeProcedure, String datos) {

        JsonArrayRequest sr = new JsonArrayRequest(url + "?storeProcedure=" + storeProcedure + "&dato=" + datos, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                try {

                    if (response.length() > 0) {
                        JSONObject obj = response.getJSONObject(0);
                        numeroParte = obj.getString("numeroParte");
                        txtNumeroParte.setText(numeroParte);
                        txtCliente.setText(obj.getString("cliente"));
                        txtDescripcion.setText(obj.getString("Descripcion"));
                        txtProFabricacion.setText(obj.getString("poFabricacion"));
                        ConsultaDibujo("normal");
                        ConsultarDemanda(nInstancia.Liga() + "consultaDatos", "sptabletConsultaDemanda", String.valueOf(idMaterial));

                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {


                String message = "Conexión débil o sin acceso a internet!";

                if (error instanceof NetworkError) {
                    message = "No puede conectarse a internet...Por favor verifica la conexión!";
                } else if (error instanceof ServerError) {
                    message = "El servidor no esta en linea. Por favor intentelo mas tarde!!";
                } else if (error instanceof AuthFailureError) {
                    message = "Fallo en la autenticación...Por favor verifica la conexión!";
                } else if (error instanceof ParseError) {
                    message = "Fallo al enlazar la informacion! Por favor intentelo mas tarde!!";
                } else if (error instanceof NoConnectionError) {
                    message = "No puede conectarse a internet...Por favor verifica la conexión!!";
                } else if (error instanceof TimeoutError) {
                    message = "Se agoto el tiempo de respuesta de servidor! Por favor verifica la conexión.";
                }


                MostrarMensajeCorto(message,verDibujo.this);

            }
        }) {
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 10,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        ServicioJSON.getInstance().addToRequestQueue(sr);


    }

    private void ConsultaDibujo( String tamaño) {
        imgDibujo=findViewById(R.id.imgFoto);
        Log.e("url", BuildConfig.ACCESS_ISOMETRICO + numeroParte + "&Tamaño="+tamaño);
        Picasso.with(this)
                .load(BuildConfig.ACCESS_ISOMETRICO + numeroParte + "&Tamaño="+tamaño)
                .placeholder(R.drawable.img_download)
                .error(R.drawable.img_download)
                .fit().centerInside()
                .into(imgDibujo);
    }

    private void ConsultarDemanda(String url, String storeProcedure, String datos) {

        JsonArrayRequest sr = new JsonArrayRequest(url + "?storeProcedure=" + storeProcedure + "&dato1=" + "&dato2=" + datos, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                dtDemanda = response;
                if (response.length() > 0)
                    crearTablaDemanda();
                else {
                    limpiarRows(demanda,2);
                }

                consultar();
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {


                limpiarRows(demanda,2);
                dtDemanda = null;
                String message = "Conexión débil o sin acceso a internet!";

                if (error instanceof NetworkError) {
                    message = "No puede conectarse a internet...Por favor verifica la conexión!";
                } else if (error instanceof ServerError) {
                    message = "El servidor no esta en linea. Por favor intentelo mas tarde!!";
                } else if (error instanceof AuthFailureError) {
                    message = "Fallo en la autenticación...Por favor verifica la conexión!";
                } else if (error instanceof ParseError) {
                    message = "Fallo al enlazar la informacion! Por favor intentelo mas tarde!!";
                } else if (error instanceof NoConnectionError) {
                    message = "No puede conectarse a internet...Por favor verifica la conexión!!";
                } else if (error instanceof TimeoutError) {
                    message = "Se agoto el tiempo de respuesta de servidor! Por favor verifica la conexión.";
                }

                //Entorno.MostrarMensaje(message, verDibujo.this);

            }
        }) {
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


        ServicioJSON.getInstance().addToRequestQueue(sr);

    }

    public void crearTabla() {
        try
        {
            TableRow tr;
            limpiarRows(body,0);
            int textSize=12;
            JSONArray json=null;

            if(dtArchivos != null) {
                json = dtArchivos;
                Tr = json.length();
            }

            TextView nombreArhivo,tipoArchivo,fecha;

            for (int i = No; i < No + Pz; i++) {

                if(i > Tr)
                    break;

                JSONObject obj=json.getJSONObject(i);

                String NombreArhivo = obj.getString("nombreArchivo");
                String TipoArchivo = obj.getString("descripcion");
                String Fecha = obj.getString("fecha");
                int id=obj.getInt("id");

                tr = new TableRow(this);
                tr.setId(id);
                tr.setFocusableInTouchMode(true);
                tr.setFocusable(true);
                tr.setBackgroundResource(R.drawable.selector);
                tr.setOnClickListener(this);
                tr.setOnFocusChangeListener(this);


                nombreArhivo = new TextView(this);
                nombreArhivo.setText(NombreArhivo);
                nombreArhivo.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                nombreArhivo.setPadding(5, 5, 5, 5);
                nombreArhivo.setTextSize(textSize);
                nombreArhivo.setWidth(150);
                nombreArhivo.setGravity(Gravity.CENTER);
                tr.addView(nombreArhivo);

                tipoArchivo = new TextView(this);
                tipoArchivo.setText(TipoArchivo);
                tipoArchivo.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                tipoArchivo.setPadding(5, 5, 5, 5);
                tipoArchivo.setTextSize(textSize);
                tipoArchivo.setWidth(100);
                tipoArchivo.setGravity(Gravity.CENTER);
                tr.addView(tipoArchivo);

                fecha = new TextView(this);
                fecha.setText(Fecha);
                fecha.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                fecha.setPadding(5, 5, 5, 5);
                fecha.setTextSize(textSize);
                fecha.setWidth(100);
                fecha.setGravity(Gravity.CENTER);
                tr.addView(fecha);

                body.addView(tr,new TableLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                // Add the TableRow to the TableLayout
            }

        }
        catch(Exception e){
            e.printStackTrace();
        }

    }

    private void crearTablaDemanda() {
        try {
            TableRow tr;
            limpiarRows(demanda,2);
            int textSize = 12;
            JSONArray json = dtDemanda;
            TextView bk, sem1, sem2, sem3;

            for (int i = 0; i < json.length(); i++) {
                JSONObject obj = json.getJSONObject(i);

                String BK = obj.getString("BK");
                String SEM1 = obj.getString("Sem1");
                String SEM2 = obj.getString("Sem2");
                String SEM3 = obj.getString("Sem3");
                tr = new TableRow(this);

                    /*
                    tr.setId(idNesteo[0]);
                    tr.setTag(currentIndex);
                    */
                //tr.setTag(idMaterial);
                tr.setBackgroundResource(R.drawable.selector);

                bk = new TextView(this);
                bk.setText(BK);
                bk.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                bk.setPadding(5, 5, 5, 5);
                bk.setTextSize(textSize);
                bk.setGravity(Gravity.CENTER);
                tr.addView(bk);

                sem1 = new TextView(this);
                sem1.setText(SEM1);
                sem1.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                sem1.setPadding(5, 5, 5, 5);
                sem1.setTextSize(textSize);
                sem1.setGravity(Gravity.CENTER);
                sem1.setInputType(InputType.TYPE_CLASS_NUMBER);
                tr.addView(sem1);


                sem2 = new TextView(this);
                sem2.setText(SEM2);
                sem2.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                sem2.setPadding(5, 5, 5, 5);
                sem2.setTextSize(textSize);
                sem2.setGravity(Gravity.CENTER);
                sem2.setInputType(InputType.TYPE_CLASS_NUMBER);
                tr.addView(sem2);  // Adding textView to tablerow.


                sem3 = new TextView(this);
                sem3.setText(SEM3);
                sem3.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                sem3.setPadding(5, 5, 5, 5);
                sem3.setTextSize(textSize);
                sem3.setGravity(Gravity.CENTER);
                sem3.setInputType(InputType.TYPE_CLASS_NUMBER);
                tr.addView(sem3);  // Adding textView to tablerow.


                demanda.addView(tr, new TableLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                // Add the TableRow to the TableLayout

            }
        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    public  void limpiarRows(TableLayout tabla,int index){
        int count = tabla.getChildCount();

        if (count > index) {
            tabla.removeViews(index, count - 1);
        }

    }

    private void consultar(){

        try{

            JSONArray parametros=new JSONArray();
            JSONObject obj= new JSONObject();
            obj.put("idUsuario",nInstancia.IdUsuario());
            obj.put("idProceso",idProceso);
            obj.put("idMaterial",idMaterial);
            parametros.put(obj);
            consultarArchivos(nInstancia.Liga()+"ConsultaGenerica","Produccion.spConsultaAnexos",parametros.toString());

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void InicializarDatos(){

        body=findViewById(R.id.TablaBody);
        //btnver=findViewById(R.id.btnver);
        demanda=findViewById(R.id.Tabla);
        txtNumeroParte = findViewById(R.id.txtNumeroParte);
        txtCliente = findViewById(R.id.txtNumCliente);
        txtDescripcion = findViewById(R.id.txtDescripcion);
        imgDibujo = findViewById(R.id.ImgDibujo);
        txtProFabricacion = findViewById(R.id.txtProcesoFab);

        try {

            JSONArray datm = new JSONArray();
            JSONObject obj1 = new JSONObject();
            obj1.put("idMaterial",idMaterial);
            obj1.put("idUsuario",nInstancia.IdUsuario());
            datm.put(obj1);
            ConsultarDatos(nInstancia.Liga() + "ConsultaGenerica", "sptabletConsultaMaterialDatos", datm.toString());

        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

    private void consultarArchivos(String url, String storeProcedure, String datos) {

        JsonArrayRequest sr = new JsonArrayRequest(url + "?storeProcedure=" + storeProcedure + "&dato=" + datos, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {


                if (response.length() > 0) {
                    dtArchivos=response;
                    crearTabla();
                }
                else{
                    dtArchivos=null;
                    limpiarRows(body,0);
                }

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                dtArchivos=null;
                limpiarRows(body,0);
                String message = "Conexión débil o sin acceso a internet!";

                if (error instanceof NetworkError) {
                    message = "No puede conectarse a internet...Por favor verifica la conexión!";
                } else if (error instanceof ServerError) {
                    message = "El servidor no esta en linea. Por favor intentelo mas tarde!!";
                } else if (error instanceof AuthFailureError) {
                    message = "Fallo en la autenticación...Por favor verifica la conexión!";
                } else if (error instanceof ParseError) {
                    message = "Fallo al enlazar la informacion! Por favor intentelo mas tarde!!";
                } else if (error instanceof NoConnectionError) {
                    message = "No puede conectarse a internet...Por favor verifica la conexión!!";
                } else if (error instanceof TimeoutError) {
                    message = "Se agoto el tiempo de respuesta de servidor! Por favor verifica la conexión.";
                }

              //  Entorno.MostrarMensaje(message, verDibujo.this);

            }
        }) {
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 10,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


        ServicioJSON.getInstance().addToRequestQueue(sr);

    }

    public void verFile(String nombreArchivo) {


        File f = new File(this.getFilesDir()+"/shared_pdf",nombreArchivo);
        String authority = this.getApplicationContext().getPackageName() + ".fileprovider";
        Uri uriToFile = FileProvider.getUriForFile(this, authority, f);
        Intent shareIntent = new Intent(Intent.ACTION_VIEW);
        shareIntent.setDataAndType(uriToFile, "application/pdf");
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);


        //if (shareIntent.resolveActivity(verDibujo.this.getPackageManager()) != null) {

            try {
                this.startActivity(shareIntent);
            }
            catch (ActivityNotFoundException e) {
                Entorno.MostrarMensajeCorto("No se pudo abrir el archivo selecione otra opcion",this);
            }

        /*


        }
        else{
            Entorno.MostrarMensajeCorto("No se encontro programa para abrir el archivo",this);
        }
        */


    }




    //endregion
}