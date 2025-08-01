package com.example.eziprensas;

import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;

import androidx.core.content.FileProvider;
import androidx.appcompat.app.AppCompatActivity;

import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class Corte extends Entorno implements Chronometer.OnChronometerTickListener {

    //region Atributos

    private Chronometer cronometro;
    private TableLayout tblcortos;
    private TextView lblTitulo,lblEstatus,lblPaso;
    private Button btnAceptar,btnCancelar;
    private Date fechaInicio,fechaFin;
    private NumberPicker nppiezaTermianda,nppiezascrap;
    private EditText txtNumeroParte,txtCantidad;
    private TableLayout tblParos,tblRechazos;
    private ImageView imgDibujo;
    private String claveMaterial,storeGuardar;
    private Spinner cboMaterial;
    private JSONArray dtRechazos,dtDatosGenerales,dtParosProduccion,dtCantidad;
    private ArrayList<CheckBox> chks;
    private ArrayList<EditText> textos ;
    private LinearLayout layControlesProduccion,layoutTitulo;
    private ProgressDialog progeso;
    private int cantidad,idMaterial,guardarFin=0,idMaterialPadre,idProceso;
    private boolean click;
    private enum evento{

        GuardarProduccionCorte,
        paros,
        fin,
        confirmarfin,
        regresar,
        setup,
        consultaPDF,
        Aceptar,


    }
    private evento op;
    public Dialog popConfirmarMaterial;

    //endregion

    //region Métodos y funciones

    private   void limpiarRows(TableLayout tabla, int indice){
        int count = tabla.getChildCount();

        if (count > indice) {
            tabla.removeViews(indice, count - indice);
        }

    }

    private void InicializarDatos(){
        lblPaso=findViewById(R.id.lblPasos);
        nppiezaTermianda=findViewById(R.id.piezaTerminada);
        nppiezaTermianda.setMaxValue(100);
        nppiezaTermianda.setMinValue(0);
        nppiezascrap=findViewById(R.id.piezaScrap);
        nppiezascrap.setMaxValue(100);
        nppiezascrap.setMinValue(0);
        cronometro=findViewById(R.id.cronometro);
        cronometro.start();
        cronometro.setOnChronometerTickListener(this);
        lblEstatus=findViewById(R.id.lblEstatus);
        tblRechazos=findViewById(R.id.tblRechazos);
        layControlesProduccion=findViewById(R.id.layControles);
        txtNumeroParte=findViewById(R.id.txtNumeroParte);
        txtCantidad=findViewById(R.id.txtCantidad);
        fechaInicio=new Date();
        tblParos=findViewById(R.id.tSetupParos);
        imgDibujo=findViewById(R.id.ImgDibujo);


        if(nInstancia.IdPlanta()==2 && idProceso==4)
            findViewById(R.id.btnGuardar).setVisibility(View.VISIBLE);
        else if (idProceso != 4) {
            findViewById(R.id.btnGuardar).setVisibility(View.VISIBLE);
        }

        CargarDatos();

        progeso = new ProgressDialog(this);
        progeso.setMessage("Cargando ...");
        progeso.setTitle("Consultando información");
        progeso.setOnDismissListener(this);
        progeso.setCancelable(false);

        progeso.show();


                try{

                    JSONArray datm= new JSONArray();
                    JSONObject obj= new JSONObject();
                    obj.put("idMaterial",String.valueOf(nInstancia.IdMaterial()));
                    obj.put("idEstacionRuta",String.valueOf(nInstancia.IdEstacionRuta()));
                    datm.put(obj);

                    ConsultaRechazos(nInstancia.Liga() + "ConsultaGenerica", "sptabletConsultaRechazosProceso", datm.toString());


                }catch (JSONException ex){

                    nInstancia.Message(ex.getMessage());
                    nInstancia.Exito(false);
                    if(progeso != null){
                        if(progeso.isShowing()){
                            progeso.dismiss();
                        }
                    }
                }


    }

    private void CargarDatos(){

        try {

            idProceso=nInstancia.DtConfiguracion().getJSONObject(0).getInt("idProceso");


            if(idProceso!=4){
                storeGuardar="Produccion.spGuardarRutaMaterial";
            }else {
                storeGuardar="sptabletGuardarDatosFabricacion";
            }

            guardarFin=0;
            String texto="Fin: "+nInstancia.RowEstatusProduccion().getString("FechaFin");
            ((TextView)findViewById(R.id.lblFechaFin)).setText(texto);
            JSONObject datos=nInstancia.RowEstatusProduccion();
            txtNumeroParte.setText(datos.getString("ClaveMaterial"));
            claveMaterial=datos.getString("ClaveMaterial");
            idMaterial=datos.getInt("idMaterial");
            lblEstatus.setText("Estatus: "+datos.getString("estatus"));
            JSONArray param=new JSONArray();
            JSONObject obj= new JSONObject();
            obj.put("idMaterial",nInstancia.IdMaterial());
            obj.put("idEstacionRuta",nInstancia.IdEstacionRuta());
            obj.put("idPlanProduccion",nInstancia.IdPlanProducion());
            obj.put("secuenciaProduccion",nInstancia.SecuenciaPlan());
            obj.put("piezasok",nppiezaTermianda.getValue());
            obj.put("piezasScrap",nppiezascrap.getValue());
            obj.put("idRegistroProduccion",nInstancia.IdRegistroProduccion());
            obj.put("fin",guardarFin);
            param.put(obj);
            ConsultaCantidadPiezas(nInstancia.Liga() + "ConsultaGenerica", storeGuardar, param.toString());

        }

        catch (JSONException ex){
            nInstancia.Message(ex.getMessage());

        }


    }

    private void consultaParosRegistrados(final String url, final String storeProcedure, final String datos){

        mThread = new Thread() {
            @Override
            public void run() {

                JsonArrayRequest sr = new JsonArrayRequest(url + "?storeProcedure=" + storeProcedure + "&dato=" + datos, new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {

                        dtParosProduccion=response;
                        CrearTablaParos();

                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        limpiarRows(tblRechazos,1);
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

                        if(progeso != null){
                            if(progeso.isShowing()){
                                progeso.dismiss();
                            }
                        }

                    }
                }) {
                };

                sr.setRetryPolicy(new DefaultRetryPolicy(
                        DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 10,
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


                ServicioJSON.getInstance().addToRequestQueue(sr);


            }

        };
        mThread.start();




    }

    private void CrearTablaParos(){
        try
        {
            TableRow tr;
            limpiarRows(tblParos,0);
            int textSize=12;
            JSONArray json=dtParosProduccion;
            TextView paro,tiempo;


            if(dtParosProduccion != null) {

                if(dtParosProduccion.length() > 0) {
                    for (int i = 0; i < json.length(); i++) {


                        JSONObject obj = json.getJSONObject(i);

                        String Paro = obj.getString("MotivoParo");
                        String Tiempo = obj.getString("tiempo");
                        tr = new TableRow(this);

                        tr.setBackgroundResource(R.drawable.selector);

                        paro = new TextView(this);
                        paro.setText(Paro);
                        paro.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                        paro.setPadding(5, 5, 5, 5);
                        paro.setTextSize(textSize);
                        paro.setGravity(Gravity.CENTER);
                        tr.addView(paro);


                        tiempo = new TextView(this);
                        tiempo.setText(Tiempo);
                        tiempo.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                        tiempo.setPadding(5, 5, 5, 5);
                        tiempo.setTextSize(textSize);
                        tiempo.setGravity(Gravity.CENTER);
                        tr.addView(tiempo);


                        tblParos.addView(tr, new TableLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));



                    }
                }
            }




        }
        catch(Exception e){
        }
    }

    private void  ConsultaCantidadPiezas (String url, String storeProcedure, String datos) {

        JsonArrayRequest sr = new JsonArrayRequest(url + "?storeProcedure=" + storeProcedure + "&dato=" + datos, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                try {

                    if (response!= null) {

                        if(response.getJSONObject(0).getInt("exito") == 1){

                            dtCantidad = response;
                            cantidad=response.getJSONObject(0).getInt("cantidadPiezas");
                            txtCantidad.setText(response.getJSONObject(0).getString("cantidadPiezas"));
                            nppiezascrap.setMaxValue(response.getJSONObject(0).getInt("cantidadPiezas"));
                            nppiezaTermianda.setMaxValue(response.getJSONObject(0).getInt("cantidadPiezas"));

                            if(dtCantidad.getJSONObject(0).getInt("pasosTotales") > 0){

                                lblPaso.setText("Paso "+ String.valueOf(dtCantidad.getJSONObject(0).getInt("pasosRegistrados")) + "/"+ String.valueOf(dtCantidad.getJSONObject(0).getInt("pasosTotales")));
                                lblPaso.setVisibility(View.VISIBLE);
                            }
                            else{
                                lblPaso.setVisibility(View.GONE);
                            }

                            JSONArray param = new JSONArray();
                            JSONObject obj = new JSONObject();
                            obj.put("idPlanProduccion", nInstancia.IdPlanProducion());
                            obj.put("idEstacionRuta", nInstancia.IdEstacionRuta());
                            obj.put("secuenciaProduccion", nInstancia.SecuenciaPlan());
                            obj.put("idUsuario", nInstancia.IdUsuario());
                            obj.put("pantalla", OpcionPantalla.IC);
                            param.put(obj);
                            consultaParosRegistrados(nInstancia.Liga() + "ConsultaGenerica", "sptabletConsultaParoProduccion", param.toString());
                        }

                        else{

                            dtCantidad=null;
                            nInstancia.Exito(false);
                            nInstancia.Message(response.getJSONObject(0).getString("mensaje"));

                        }

                    }


                }
                catch (JSONException e) {

                    dtCantidad=null;
                    e.printStackTrace();
                    nInstancia.Exito(false);
                    nInstancia.Message(e.getMessage());

                    if(progeso != null){
                        if(progeso.isShowing()){
                            progeso.dismiss();
                        }
                    }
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

                if(progeso != null){
                    if(progeso.isShowing()){
                        progeso.dismiss();
                    }
                }

            }
        }) {
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 10,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


        ServicioJSON.getInstance().addToRequestQueue(sr);

    }

    private void ConsultaRechazos(String url, String storeProcedure, String datos) {

        JsonArrayRequest sr = new JsonArrayRequest(url + "?storeProcedure=" + storeProcedure + "&dato=" + datos, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                dtRechazos=response;
                CrearTablaRechazos();

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                limpiarRows(tblRechazos,1);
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

                if(progeso != null){
                    if(progeso.isShowing()){
                        progeso.dismiss();
                    }
                }

            }
        }) {
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 15,
                0,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


        ServicioJSON.getInstance().addToRequestQueue(sr);

    }

    private void CrearTablaRechazos(){
        try
        {
            TableRow tr;
            limpiarRows(tblRechazos,0);
            int textSize=12;
            JSONArray json=dtRechazos;
            TextView rechazo,fecha;


            if(dtRechazos != null) {

                if(dtRechazos.length() > 0) {
                    for (int i = 0; i < json.length(); i++) {
                        JSONObject obj = json.getJSONObject(i);

                        String Rechazo = obj.getString("MotivoRechazo");
                        String Fecha = obj.getString("FechaRechazo");
                        tr = new TableRow(this);


                        tr.setBackgroundResource(R.drawable.selector);

                        rechazo = new TextView(this);
                        rechazo.setText(Rechazo);
                        rechazo.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                        rechazo.setPadding(5, 5, 5, 5);
                        rechazo.setTextSize(textSize);
                        rechazo.setGravity(Gravity.CENTER);
                        tr.addView(rechazo);


                        fecha = new TextView(this);
                        fecha.setText(Fecha);
                        fecha.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                        fecha.setPadding(5, 5, 5, 5);
                        fecha.setTextSize(textSize);
                        fecha.setGravity(Gravity.CENTER);
                        tr.addView(fecha);


                        tblRechazos.addView(tr, new TableLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                        // Add the TableRow to the TableLayout

                    }
                }
            }

            JSONArray datm= new JSONArray();
            JSONObject obj= new JSONObject();
            obj.put("idMaterial",String.valueOf(nInstancia.IdMaterial()));
            obj.put("idEstacionRuta",nInstancia.IdEstacionRuta());
            datm.put(obj);

            ConsultaDatosGenerales(nInstancia.Liga() + "ConsultaGenerica", datm.toString(),"sptabletConsultaInfoGeneral");




        }
        catch(Exception e){
            nInstancia.Message(e.getMessage());
            nInstancia.Exito(false);
            e.printStackTrace();
        }
    }

    private void ConsultaDatosGenerales(String url,String datos,String storeProcedure){

        JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+datos+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                if(response.length() > 0) {


                    dtDatosGenerales=response;

                }
                else {


                    dtDatosGenerales=null;
                    nInstancia.Message(Mensajes.get("MSGQUERY1"));

                }


                CargarNotaIngenieria();

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                dtDatosGenerales=null;
                String message="Conexión débil o sin acceso a internet!";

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


                nInstancia.Message(message);


                //Entorno.MostrarMensajeCorto(message,principal.this);

            }
        }){
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 15,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


        ServicioJSON.getInstance().addToRequestQueue(sr);

    }

    private void CargarNotaIngenieria(){

        try{


            if(dtDatosGenerales != null) {
                JSONObject datos = dtDatosGenerales.getJSONObject(0);
                ((TextView) findViewById(R.id.txtNotaIngenieria)).setText(datos.getString("notaIngenieria"));

                if(datos.getBoolean("materialSimilar")){
                    findViewById(R.id.lblMensajeSimilar).setVisibility(View.VISIBLE);
                }else{
                    findViewById(R.id.lblMensajeSimilar).setVisibility(View.GONE);
                }


                ((TextView)findViewById(R.id.lblRate)).setText(datos.getString("rate"));
            }

            ConsultaDibujo(nInstancia.Liga() + "getDibujo", "normal");

        }

        catch (JSONException ex){

        }


    }

    private void ConsultaDibujo(String url, String tamaño) {

        ImageRequest sr = new ImageRequest(url + "?idMaterial=" + claveMaterial + "&Tamaño=" + tamaño, new Response.Listener<Bitmap>() {
            @Override
            public void onResponse(Bitmap response) {

                //  image=response;
                imgDibujo.setImageBitmap(response);

                if(progeso != null){
                    if(progeso.isShowing()){
                        progeso.dismiss();
                    }
                }



            }
        }, 0, 0, ImageView.ScaleType.CENTER_CROP, Bitmap.Config.RGB_565,

                new Response.ErrorListener() {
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

                        // Entorno.MostrarMensaje(message,confirmaReimpresionEtiqueta.this);

                    }
                }) {
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 10,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


        if(progeso != null){
            if(progeso.isShowing()){
                progeso.dismiss();
            }
        }

        ServicioJSON.getInstance().addToRequestQueue(sr);
    }

    private void GuardarProduccion(){

       try{

           if(nppiezaTermianda.getValue() + nppiezascrap.getValue() <= cantidad) {

            op=evento.GuardarProduccionCorte;
            JSONArray param = new JSONArray();
            JSONObject obj = new JSONObject();
            obj.put("idMaterial", nInstancia.IdMaterial());
            obj.put("idEstacionRuta", nInstancia.IdEstacionRuta());
            obj.put("idPlanProduccion", nInstancia.IdPlanProducion());
            obj.put("secuenciaProduccion", nInstancia.SecuenciaPlan());
            obj.put("piezasok", nppiezaTermianda.getValue());
            obj.put("piezasScrap", nppiezascrap.getValue());
            obj.put("idRegistroProduccion", nInstancia.IdRegistroProduccion());
            obj.put("fin", guardarFin);
            obj.put("idMaterialPadre",idMaterialPadre);
            param.put(obj);


            Consulta(nInstancia.Liga() + "ConsultaGenerica",  param.toString(),storeGuardar, this);

            }

             else
               Entorno.MostrarMensajeCorto(Entorno.Mensajes.get("MSGQUERY11"),this);
       }

       catch (JSONException ex){
             nInstancia.Message(ex.getMessage());
             nInstancia.Exito(false);
       }
    }

    private void GuardarProduccionFin(final String url, final String storeProcedure, final String datos){

                JsonArrayRequest sr = new JsonArrayRequest(url + "?storeProcedure=" + storeProcedure + "&dato=" + datos, new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {

                        try{

                            if(response.getJSONObject(0).getInt("exito")==1){

                                JSONArray param = new JSONArray();
                                JSONObject dato = new JSONObject();
                                dato.put("idPlanProduccion", nInstancia.IdPlanProducion());
                                dato.put("idEstacionRuta", nInstancia.IdEstacionRuta());
                                dato.put("secuenciaProduccion", nInstancia.SecuenciaPlan());
                                dato.put("idRegistroTurno", nInstancia.IdRegistroTurno());
                                dato.put("idRegistroProduccion", nInstancia.IdRegistroProduccion());
                                dato.put("idTipoRegistro", 2);
                                dato.put("idUsuario", nInstancia.IdUsuario());
                                dato.put("tipoFecha", "FIN");
                                dato.put("idAyudante2",nInstancia.IdAyudante2());
                                dato.put("idAyudante3",nInstancia.IdAyudante3());
                                dato.put("idAyudante4",nInstancia.IdAyudante4());
                                param.put(dato);
                                Registrar(nInstancia.Liga() + "ConsultaGenerica", param.toString(), "sptabletRegistrarProduccion");
                            }
                            else{

                                if(pd != null){
                                    if(pd.isShowing()){
                                        pd.dismiss();
                                    }
                                }

                              nInstancia.Message(response.getJSONObject(0).getString("mensaje"));
                              nInstancia.Exito(false);
                             }

                            }catch (JSONException ex){

                            nInstancia.Exito(false);
                            nInstancia.Message(ex.getMessage());

                            if(pd != null){
                                if(pd.isShowing()){
                                    pd.dismiss();
                                }
                            }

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

                        nInstancia.Exito(false);
                        nInstancia.Message(message);

                        if(pd != null){
                            if(pd.isShowing()){
                                pd.dismiss();
                            }
                        }
                    }
                }) {
                };

                sr.setRetryPolicy(new DefaultRetryPolicy(
                        DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 10,
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


                ServicioJSON.getInstance().addToRequestQueue(sr);


    }

    private void GuardarProduccionFin(){

            try {

                if (nppiezaTermianda.getValue() + nppiezascrap.getValue() <= cantidad) {

                    JSONArray param = new JSONArray();
                    JSONObject obj = new JSONObject();
                    obj.put("idMaterial", nInstancia.IdMaterial());
                    obj.put("idEstacionRuta", nInstancia.IdEstacionRuta());
                    obj.put("idPlanProduccion", nInstancia.IdPlanProducion());
                    obj.put("secuenciaProduccion", nInstancia.SecuenciaPlan());
                    obj.put("piezasok", nppiezaTermianda.getValue());
                    obj.put("piezasScrap", nppiezascrap.getValue());
                    obj.put("idRegistroProduccion", nInstancia.IdRegistroProduccion());
                    obj.put("fin", guardarFin);
                    obj.put("idMaterialPadre",idMaterialPadre);
                    param.put(obj);
                    GuardarProduccionFin(nInstancia.Liga() + "ConsultaGenerica", storeGuardar, param.toString());

                } else {

                    nInstancia.Message(Entorno.Mensajes.get("MSGQUERY11"));
                    nInstancia.Exito(false);

                    if (pd != null) {
                        if (pd.isShowing()) {
                            pd.dismiss();
                        }
                    }
                }
            } catch (JSONException ex) {

                if (pd != null) {
                    if (pd.isShowing()) {
                        pd.dismiss();
                    }
                }
                nInstancia.Message(ex.getMessage());
                nInstancia.Exito(false);
            }

    }

    private void GuardaRegistroFin(){


        nInstancia.Exito(false);
        pd = new ProgressDialog(this);
        pd.setMessage("Cargando ...");
        pd.setTitle("Guardando información");
        pd.setOnDismissListener(this);
        pd.setCancelable(false);

        pd.show();

        op = evento.fin;
        GuardarProduccionFin();

    }

    private void ValidaGenerarEtiqueta(){

        try {

            JSONArray param = new JSONArray();
            JSONObject obj = new JSONObject();
            obj.put("idMaterial", nInstancia.IdMaterial());
            obj.put("idEstacionRuta", nInstancia.IdEstacionRuta());
            obj.put("idUsuario",nInstancia.IdUsuario());
            param.put(obj);
            JsonArrayRequest sr = new JsonArrayRequest(nInstancia.Liga() + "ConsultaGenerica" + "?storeProcedure=Produccion.spGetMaterialPadrePrensas"  + "&dato=" + param.toString(), new Response.Listener<JSONArray>() {
                @Override
                public void onResponse(JSONArray response) {

                    try{

                        if(response.getJSONObject(0).getInt("padre")==1){
                            CargarCombo(response);
                        }
                        else{

                             idMaterialPadre=0;

                             if(guardarFin==1)
                                 showpop("Estas seguro que deseas finalizar el registro de producción, ¿Desea continuar?");
                             else
                                 GuardarProduccion();

                        }

                    }catch (JSONException ex){

                        Entorno.MostrarMensajeCorto("Numero de parte sin demanda. Favor de comunicarse con el departamento de ingenieria",Corte.this);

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


                    Entorno.MostrarMensajeCorto(message,Corte.this);
                }
            }) {
            };

            sr.setRetryPolicy(new DefaultRetryPolicy(
                    DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 10,
                    0,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


            ServicioJSON.getInstance().addToRequestQueue(sr);


        } catch (JSONException e) {
            throw new RuntimeException(e);
        }


    }

    private void CargarCombo(JSONArray dt){

        ArrayList<listCombo> list = new ArrayList<>();
        String nombre,id;
        try {

        for (int i = 0; i < dt.length(); i++) {

            id=dt.getJSONObject(i).getString("idMaterial");
            nombre=dt.getJSONObject(i).getString("nombre");
            list.add(new listCombo(nombre,id));

        }

        idMaterialPadre=dt.getJSONObject(0).getInt("idMaterial");

        }
        catch (JSONException e) {
          e.printStackTrace();
        }


        ArrayAdapter<listCombo> adapter =
                new ArrayAdapter<listCombo>(getApplicationContext(),  android.R.layout.simple_spinner_dropdown_item, list);
        adapter.setDropDownViewResource( android.R.layout.simple_spinner_dropdown_item);
        showpopMaterial(adapter);

    }

    public void showpopMaterial(ArrayAdapter<listCombo> adapter){

        popConfirmarMaterial= new Dialog(this);
        popConfirmarMaterial.setContentView(R.layout.popmaterial);
        popConfirmarMaterial.setCanceledOnTouchOutside(false);
        popConfirmarMaterial.setCancelable(false);
        popConfirmarMaterial.setOnDismissListener(this);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        btnAceptar=popConfirmarMaterial.findViewById(R.id.btnAceptar);
        btnAceptar.setOnClickListener(this);
        btnCancelar=popConfirmarMaterial.findViewById(R.id.btnCancelar);
        btnCancelar.setOnClickListener(this);
        cboMaterial=popConfirmarMaterial.findViewById(R.id.cboMaterialHijo);
        lp.copyFrom(popConfirmarMaterial.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        popConfirmarMaterial.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popConfirmarMaterial.show();
        popConfirmarMaterial.getWindow().setAttributes(lp);
        cboMaterial.setAdapter(adapter);
        cboMaterial.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
               listCombo item =  (listCombo)adapterView.getItemAtPosition(position);
               idMaterialPadre= Integer.parseInt(item.getId());
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });





    }


    //endregion

    //region Eventos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTitle(Entorno.title);
        setTheme(Entorno.theme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_corte);
        layoutTitulo=findViewById(R.id.layTitulo);
        lblTitulo=findViewById(R.id.lbltitulo);
        layoutTitulo.setBackgroundResource(R.color.green);
        InicializarDatos();

    }

    public void onClick(View view) {

        if(findViewById(R.id.btnGuardar)==view){
            guardarFin=0;

            if(nInstancia.IdPlanta()==1){
                ValidaGenerarEtiqueta();
            }
            else {
                GuardarProduccion();
            }

        }

        else if(view==findViewById(R.id.btnParo)){

            nInstancia.Pantalla(OpcionPantalla.IC.toString());
            op=evento.paros;
            Intent pop = new Intent(Corte.this, RegistrarParo.class);
            startActivityForResult(pop,2);

        }

        else if(view==findViewById(R.id.btnFinCorte)){

            guardarFin=1;
            op=evento.confirmarfin;

            if(nInstancia.IdPlanta()==1){
                ValidaGenerarEtiqueta();
            }
            else {
                showpop("Estas seguro que deseas finalizar el registro de producción, ¿Desea continuar?");
            }
        }

        else  if(view==btnSi){
            nInstancia.Exito(true);
            popConfirmacionOperacion.dismiss();
        }

        else if (view==btnNo){
            nInstancia.Exito(false);
            popConfirmacionOperacion.dismiss();
        }

        else if(view==findViewById(R.id.btnRegresar)){
            op=evento.regresar;
            showpop("Estas seguro que deseas regresar, ¿Desea continuar?");
        }

        else if(view==findViewById(R.id.btnPlan)){

            nInstancia.Pantalla(OpcionPantalla.IC.toString());
            Intent pop = new Intent(Corte.this, PlanTrabajo.class);
            startActivityForResult(pop,3);

        }

        else if(view==findViewById(R.id.btnpdf)){
            Intent pop = new Intent(Corte.this, verDibujo.class);
            pop.putExtra("idMaterial",idMaterial);
            startActivity(pop);
        }

        else if(view==btnAceptar){
            op=evento.Aceptar;
            popConfirmarMaterial.dismiss();

        }

        else if (view==btnCancelar) {
            op=null;
            popConfirmarMaterial.dismiss();
        }


    }

    @Override
    public void onChronometerTick(Chronometer chronometer) {
        try {


            String StringFecha= nInstancia.RowEstatusProduccion().getString("FechaFin");
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date fecha = sdf.parse(StringFecha);
            long milliseconds1 = System.currentTimeMillis();
            long milliseconds2 = fecha.getTime();
            long diff = milliseconds2 - milliseconds1;
            long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
            if(diff < 0)
                layoutTitulo.setBackgroundResource(R.color.rojo);
            else if(minutes <= 20)
                layoutTitulo.setBackgroundResource(R.color.amarillo);


        } catch (JSONException  e) {
            e.printStackTrace();
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onDismiss(final DialogInterface dialog) {
        super.onDismiss(dialog);
        final Activity activity = MainActivity.getInstance();
        if (activity instanceof DialogInterface.OnDismissListener) {
            ((DialogInterface.OnDismissListener) activity).onDismiss(dialog);

            if(op == evento.GuardarProduccionCorte){

                if(!nInstancia.Exito()){

                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                }
                else {

                    try {

                        dtCantidad = nInstancia.DsDatos();
                        cantidad = dtCantidad.getJSONObject(0).getInt("cantidadPiezas");
                        txtCantidad.setText(dtCantidad.getJSONObject(0).getString("cantidadPiezas"));
                        nppiezascrap.setMaxValue(dtCantidad.getJSONObject(0).getInt("cantidadPiezas"));
                        nppiezaTermianda.setMaxValue(dtCantidad.getJSONObject(0).getInt("cantidadPiezas"));

                        nppiezascrap.setValue(0);
                        nppiezaTermianda.setValue(0);

                        if(dtCantidad.getJSONObject(0).getInt("pasosTotales") > 0){

                            lblPaso.setText("Paso "+ String.valueOf(dtCantidad.getJSONObject(0).getInt("pasosRegistrados")) + "/"+ String.valueOf(dtCantidad.getJSONObject(0).getInt("pasosTotales")));
                            lblPaso.setVisibility(View.VISIBLE);
                        }
                        else{
                            lblPaso.setVisibility(View.GONE);
                        }


                    }catch (JSONException ex){

                        Entorno.MostrarMensajeCorto(ex.getMessage(),this);
                    }
                }


            }

            else if(op==evento.fin){

                if(nInstancia.Exito()){
                    nInstancia.Pantalla(OpcionPantalla.PLN.toString());
                    finish();
                    Intent pop = new Intent(this, PlanTrabajo.class);
                    startActivity(pop);
                }else{

                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                }

            }

            else if(op==evento.confirmarfin){

                if(nInstancia.Exito()){
                    GuardaRegistroFin();
                }
            }

            else if(op==evento.regresar){

                if(nInstancia.Exito()) {

                    pd = new ProgressDialog(this);
                    pd.setMessage("Cargando ...");
                    pd.setTitle("Consultando información");
                    pd.setOnDismissListener(this);
                    pd.setCancelable(false);

                    pd.show();


                    mThread = new Thread() {
                        @Override
                        public void run() {


                            if(Entorno.idTipoRegistroPendiente == 3 || Entorno.idTipoRegistroPendiente == 2){

                                op=evento.setup;
                                Regresar(OpcionPantalla.PLN.toString());
                            }

                            else{

                                op=evento.setup;
                                Regresar(OpcionPantalla.SUP.toString());
                            }



                        }

                    };
                    mThread.start();


                }



            }

            else if(op==evento.setup){


                if(nInstancia.Exito()) {


                    if(Entorno.idTipoRegistroPendiente == 3 || Entorno.idTipoRegistroPendiente == 2){

                        nInstancia.Pantalla(OpcionPantalla.PLN.toString());
                        Entorno.idTipoRegistroPendiente=0;
                        Entorno.idParo=0;
                        finish();
                        Intent pop = new Intent(Corte.this, PlanTrabajo.class);
                        startActivity(pop);
                    }

                    else{

                        nInstancia.Pantalla(OpcionPantalla.SUP.toString());
                        Entorno.idTipoRegistroPendiente=0;
                        Entorno.idParo=0;
                        finish();
                        Intent pop = new Intent(Corte.this, Setup.class);
                        startActivity(pop);
                    }



                }

                else
                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
            }

            else  if(op == evento.consultaPDF){

                if(!nInstancia.Exito()){

                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                }


            }

            else if(op==evento.Aceptar){

                if(guardarFin==1){
                    GuardaRegistroFin();
                }else
                    GuardarProduccion();

            }

        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        try{

            if(requestCode==2)
            {

                if(resultCode == 1) {

                    JSONArray param=new JSONArray();
                    JSONObject obj= new JSONObject();
                    obj.put("idPlanProduccion",nInstancia.IdPlanProducion());
                    obj.put("idEstacionRuta",nInstancia.IdEstacionRuta());
                    obj.put("secuenciaProduccion",nInstancia.SecuenciaPlan());
                    obj.put("idUsuario",nInstancia.IdUsuario());
                    obj.put("pantalla", OpcionPantalla.IC);
                    param.put(obj);
                    consultaParosRegistrados(nInstancia.Liga() + "ConsultaGenerica", "sptabletConsultaParoProduccion", param.toString());

                }
            }



        }catch (JSONException ex){


        }
    }

    @Override
    public void onBackPressed() {

    }

    //endregion

}
