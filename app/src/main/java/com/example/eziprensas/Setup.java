package com.example.eziprensas;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import androidx.appcompat.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class Setup extends Entorno implements Chronometer.OnChronometerTickListener {

    //region Atributos
    private Chronometer cronometro;
    private EditText txtNumeroParte,txtCantidad;
    private TableLayout tblParos,tblRechazos;
    private ImageView imgDibujo;
    private Date fechaInicio;
    private String[] parametroValores,parametroSetup;
    private String claveMaterial;
    private boolean primeraPieza,validarSetup;
    private JSONArray dtRechazos,dtDatosGenerales,dtParosProduccion,dtCriteriosProduccion;
    private ArrayList<CheckBox> chks;
    private ArrayList<EditText> textos ;
    private LinearLayout layControlesProduccion;
    private ProgressDialog progeso;
    private int idTipoRegistroSiguiente=0,idMaterial;
    private String idProceso="0";
    private TextView lblTitulo,lblEstatus;



    private enum evento{

        paros,
        plan,
        finSetup,
        regresar,
        consultaPDF,
        consultaCalidad,
        confirmaInsepccion,
        validarSetup,
        Autorizacion

    }

    private evento op;

    //endregion

    //region Métodos y funciones

    private   void limpiarRows(TableLayout tabla, int indice){
        int count = tabla.getChildCount();

        if (count > indice) {
            tabla.removeViews(indice, count - indice);
        }

    }

    private void InicializarDatos(){
       primeraPieza=false;
       validarSetup=false;
       lblEstatus=findViewById(R.id.lblEstatus);
       tblRechazos=findViewById(R.id.tblRechazos);
       layControlesProduccion=findViewById(R.id.layControles);
       txtNumeroParte=findViewById(R.id.txtNumeroParte);
       txtCantidad=findViewById(R.id.txtCantidad);
       fechaInicio=new Date();
       tblParos=findViewById(R.id.tSetupParos);
       cronometro=findViewById(R.id.cronometro);
       cronometro.start();
       cronometro.setOnChronometerTickListener(this);
       imgDibujo=findViewById(R.id.ImgDibujo);
       CargarDatos();

        progeso = new ProgressDialog(this);
        progeso.setMessage("Cargando ...");
        progeso.setTitle("Consultando información");
        progeso.setOnDismissListener(this);
        progeso.setCancelable(false);

        progeso.show();


        mThread = new Thread() {
            @Override
            public void run() {

                preparaCriteriosProduccion();

            }

        };
        mThread.start();

        try {

        if(nInstancia.DtParametroValue() != null){

            String parametroPrimeraPieza="APK_INSPECCION_1ER_PIEZA",paramtetroSetup="APK_LIBERAR_SETUP";
            if(nInstancia.IdPlanta() != 2){
                parametroPrimeraPieza= "APK_INSPECCION_1ER_PIEZA_P"+String.valueOf(nInstancia.IdPlanta());
                paramtetroSetup="APK_LIBERAR_SETUP_P"+String.valueOf(nInstancia.IdPlanta());
            }

            for(int a=0;a < nInstancia.DtParametroValue().length();a++){

                JSONObject obj= null;

                    obj = Entorno.nInstancia.DtParametroValue().getJSONObject(a);


                if(obj.getString("Parameter").equals(parametroPrimeraPieza)){
                    if(!obj.getString("ParameterValue").isEmpty()){
                        parametroValores=obj.getString("ParameterValue").split(",");
                    }
                }

                if(obj.getString("Parameter").equals(paramtetroSetup)){
                    if(!obj.getString("ParameterValue").isEmpty()){
                        parametroSetup=obj.getString("ParameterValue").split(",");
                    }
                }

            }

            if(parametroValores != null) {
                List<String> list = Arrays.asList(parametroValores);
                if (list.contains(idProceso)) {
                    primeraPieza = true;
                }
            }

            if(parametroSetup != null) {
                List<String> list2 = Arrays.asList(parametroSetup);
                if (list2.contains(idProceso)) {
                    validarSetup = true;
                }
            }

        }
        } catch (JSONException e) {
            e.printStackTrace();
        }


   }

    private void preparaCriteriosProduccion(){

        try{

            JSONArray datos=new JSONArray();
            JSONObject obj= new JSONObject();
            obj.put("idEstacionRuta",nInstancia.IdEstacionRuta());
            obj.put("idMaterial",nInstancia.IdMaterial());
            datos.put(obj);

            ConsultaCheckList(nInstancia.Liga()+"ConsultaGenerica",datos.toString(),"Produccion.spConsultaCheckProduccion");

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

          JSONObject datos=nInstancia.RowEstatusProduccion();
          lblEstatus.setText("Estatus: "+datos.getString("estatus"));
          txtNumeroParte.setText(datos.getString("ClaveMaterial"));
          txtCantidad.setText(datos.getString("Cantidad"));
          claveMaterial=datos.getString("ClaveMaterial");
          idProceso= datos.getString("idProceso");
          idMaterial=datos.getInt("idMaterial");
          JSONArray param=new JSONArray();
          JSONObject obj= new JSONObject();
          obj.put("idPlanProduccion",nInstancia.IdPlanProducion());
          obj.put("idEstacionRuta",nInstancia.IdEstacionRuta());
          obj.put("secuenciaProduccion",nInstancia.SecuenciaPlan());
          obj.put("idUsuario",nInstancia.IdUsuario());
          obj.put("pantalla", OpcionPantalla.SUP);
          param.put(obj);
          consultaParosRegistrados(nInstancia.Liga() + "ConsultaGenerica", "sptabletConsultaParoProduccion", param.toString());

      }

      catch (JSONException ex){
          nInstancia.Message(ex.getMessage());

      }

    }

    private void ConsultaDibujo(String url, String tamaño) {

        ImageRequest sr = new ImageRequest(url + "?idMaterial=" + claveMaterial + "&Tamaño=" + tamaño, new Response.Listener<Bitmap>() {
            @Override
            public void onResponse(Bitmap response) {

                //  image=response;
                imgDibujo.setImageBitmap(response);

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


        ServicioJSON.getInstance().addToRequestQueue(sr);
    }

    private void ConsultaCheckList(final String url,final String param,final String storeProcedure){

                JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+param+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {

                        if(response !=null) {

                            if(response.length() > 0) {


                                nInstancia.Exito(true);
                                CrearControles(response);

                            }

                            else{
                                nInstancia.Exito(false);
                                nInstancia.Message(Mensajes.get("MSGQUERY1"));
                            }

                        }else{

                            nInstancia.Exito(false);
                            nInstancia.Message(Mensajes.get("MSGQUERY1"));
                        }

                        try{

                            JSONArray datm= new JSONArray();
                            JSONObject obj= new JSONObject();
                            obj.put("idMaterial",String.valueOf(nInstancia.IdMaterial()));
                            obj.put("idEstacionRuta",String.valueOf(nInstancia.IdEstacionRuta()));
                            datm.put(obj);

                            ConsultaRechazos(nInstancia.Liga() + "ConsultaGenerica", "sptabletConsultaRechazosProceso", datm.toString());

                        }catch (JSONException ex){

                            nInstancia.Exito(false);
                            nInstancia.Message(ex.getMessage());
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

                        nInstancia.Message("Conexión débil o sin acceso a internet!");

                        if (error instanceof NetworkError) {
                            nInstancia.Message("No puede conectarse a internet...Por favor verifica la conexión!");
                        } else if (error instanceof ServerError) {
                            nInstancia.Message("El servidor no esta en linea. Por favor intentelo mas tarde!!");
                        } else if (error instanceof AuthFailureError) {
                            nInstancia.Message("Fallo en la autenticación...Por favor verifica la conexión!");
                        } else if (error instanceof ParseError) {
                            nInstancia.Message("Fallo al enlazar la informacion! Por favor intentelo mas tarde!!");
                        } else if (error instanceof NoConnectionError) {
                            nInstancia.Message("No puede conectarse a internet...Por favor verifica la conexión!!");
                        } else if (error instanceof TimeoutError) {
                            nInstancia.Message("Se agoto el tiempo de respuesta de servidor! Por favor verifica la conexión.");
                        }


                        if(progeso != null){
                            if(progeso.isShowing()){
                                progeso.dismiss();
                            }
                        }
                        nInstancia.Exito(false);

                    }
                }){
                };

                sr.setRetryPolicy(new DefaultRetryPolicy(
                        DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 10,
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


                ServicioJSON.getInstance().addToRequestQueue(sr);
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

    private void CrearControles(JSONArray arr){
        try {



            chks = new ArrayList<CheckBox>();
            textos= new ArrayList<EditText>();


            if(chks.size() == 0) {

                layControlesProduccion.removeAllViews();

                int aux = arr.length();
                for (int i = 0; i < aux; i++) {

                    LinearLayout lay = new LinearLayout(this);
                    lay.setOrientation(LinearLayout.VERTICAL);
                    lay.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                    JSONObject tipoCheck=arr.getJSONObject(i);
                    CheckBox ch = new CheckBox(this);
                    TextView lblDescripcion=new TextView(this);

                    if(tipoCheck.getInt("idTipoCheck")==1) {

                        ch.setTag(tipoCheck.getString("idCheckList"));
                        ch.setText(tipoCheck.getString("Descripcion"));
                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        params.rightMargin = 10;
                        ch.setLayoutParams(params);
                        lay.addView(ch);
                        chks.add(ch);
                    }


                    else if(tipoCheck.getInt("idTipoCheck")==2) {

                        /*

                        LinearLayout layHoriz = new LinearLayout(this);
                        layHoriz.setOrientation(LinearLayout.HORIZONTAL);
                        layHoriz.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                        */

                        lblDescripcion.setText(tipoCheck.getString("Descripcion"));
                        lblDescripcion.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                        lay.addView(lblDescripcion);
                        //textos.add(lblDescripcion);

                        EditText txt = new EditText(this);
                        txt.setTag(tipoCheck.getString("idCheckList"));
                        txt.setHint("                        ");
                        txt.setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL);
                        txt.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                        lay.addView(txt);
                        textos.add(txt);



                    }

                    layControlesProduccion.addView(lay);

                   // click=false;
                }
            }


        } catch (JSONException e) {
            e.printStackTrace();
        }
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
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 10,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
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

                    /*
                    tr.setId(idNesteo[0]);
                    tr.setTag(currentIndex);



                tr.setId(i);
                tr.setTag(NumeroParte);
                tr.setFocusableInTouchMode(true);
                tr.setFocusable(true);

                */
                        tr.setBackgroundResource(R.drawable.selector);
                /*
                tr.setOnClickListener(this);
                tr.setOnFocusChangeListener(this);
                   */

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

                    /*
                    tr.setId(idNesteo[0]);
                    tr.setTag(currentIndex);



                tr.setId(i);
                tr.setTag(NumeroParte);
                tr.setFocusableInTouchMode(true);
                tr.setFocusable(true);

                */
                        tr.setBackgroundResource(R.drawable.selector);
                /*
                tr.setOnClickListener(this);
                tr.setOnFocusChangeListener(this);
                   */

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
                        // Add the TableRow to the TableLayout

                    }
                }
            }




        }
        catch(Exception e){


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

                if(progeso != null){
                    if(progeso.isShowing()){
                        progeso.dismiss();
                    }
                }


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
            }

            ConsultaDibujo(nInstancia.Liga() + "getDibujo", "normal");

        }



        catch (JSONException ex){

        }


        if(progeso != null){
            if(progeso.isShowing()){
                progeso.dismiss();
            }
        }


    }

    private void valores(){

        try {

            JSONObject propiedad = new JSONObject();
            dtCriteriosProduccion = new JSONArray();
            op=evento.validarSetup;

            if(chks != null) {

                for (CheckBox ch : chks) {

                    propiedad = new JSONObject();
                    propiedad.put("idRegistroProduccion", nInstancia.IdRegistroProduccion());
                    propiedad.put("idPlanProduccion", nInstancia.IdPlanProducion());
                    propiedad.put("SecuenciaProduccion", nInstancia.SecuenciaPlan());
                    propiedad.put("idUsuario", nInstancia.IdUsuario());
                    propiedad.put("idUsuarioAutoriza", nInstancia.IdUsuarioAutoriza());
                    propiedad.put("idMaterial",nInstancia.IdMaterial());
                    propiedad.put("idEstacionRuta",nInstancia.IdEstacionRuta());
                    propiedad.put("idTipoCheck", 1);
                    propiedad.put("idCheckList", ch.getTag().toString());

                    if (ch.isChecked()) {
                        propiedad.put("valor", "SI");
                    } else {
                        propiedad.put("valor", "NO");
                    }

                    propiedad.put("pantalla", OpcionPantalla.SUP.toString());
                    propiedad.put("calidad", false);

                    dtCriteriosProduccion.put(propiedad);

                }
            }

            if(textos != null) {
                for (EditText txt : textos) {

                    propiedad = new JSONObject();
                    propiedad.put("idRegistroProduccion", nInstancia.IdRegistroProduccion());
                    propiedad.put("idPlanProduccion", nInstancia.IdPlanProducion());
                    propiedad.put("SecuenciaProduccion", nInstancia.SecuenciaPlan());
                    propiedad.put("idUsuario", nInstancia.IdUsuario());
                    propiedad.put("idUsuarioAutoriza", nInstancia.IdUsuarioAutoriza());
                    propiedad.put("idMaterial",nInstancia.IdMaterial());
                    propiedad.put("idEstacionRuta",nInstancia.IdEstacionRuta());
                    propiedad.put("idTipoCheck", 2);
                    propiedad.put("idCheckList", txt.getTag().toString());
                    propiedad.put("valor", txt.getText().toString());
                    propiedad.put("pantalla", OpcionPantalla.SUP.toString());
                    propiedad.put("calidad", false);

                    dtCriteriosProduccion.put(propiedad);
                }
            }

            if(dtCriteriosProduccion.length()==0){

                propiedad = new JSONObject();
                propiedad.put("idRegistroProduccion", nInstancia.IdRegistroProduccion());
                propiedad.put("idPlanProduccion", nInstancia.IdPlanProducion());
                propiedad.put("SecuenciaProduccion", nInstancia.SecuenciaPlan());
                propiedad.put("idUsuario", nInstancia.IdUsuario());
                propiedad.put("idUsuarioAutoriza", nInstancia.IdUsuarioAutoriza());
                propiedad.put("idMaterial",nInstancia.IdMaterial());
                propiedad.put("idEstacionRuta",nInstancia.IdEstacionRuta());
                propiedad.put("pantalla", OpcionPantalla.SUP.toString());
                propiedad.put("calidad", false);
                dtCriteriosProduccion.put(propiedad);

            }

            ValidarSetup(nInstancia.Liga()+"ConsultaGenerica",dtCriteriosProduccion.toString(),"sptabletValidaCriterios");

        }catch (JSONException ex){}
    }

    public void ValidarSetup(final String url, final String param, final String storeProcedure){

        pd = new ProgressDialog(this);
        pd.setMessage("Cargando ...");
        pd.setTitle("Consultando información");
        pd.setOnDismissListener(this);
        pd.setCancelable(false);

        pd.show();

        mThread = new Thread() {
            @Override
            public void run() {

                JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+param+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {

                        try {


                            if(response != null){
                                if (response.length() > 0){

                                    JSONObject obj= response.getJSONObject(0);
                                    nInstancia.Exito(false);

                                    if(obj.getInt("exito")==0){

                                        final AlertDialog.Builder builder = new AlertDialog.Builder(Setup.this);
                                        builder.setTitle("Resultado:");
                                        builder.setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface dialog, int which) {


                                            }
                                        });

                                        builder.setMessage(obj.getString("mensaje"));
                                        AlertDialog alert1 = builder.create();
                                        alert1.setCancelable(false);
                                        alert1.setCanceledOnTouchOutside(false);
                                        alert1.show();

                                        if(pd != null) {
                                            if (pd.isShowing()) {
                                                pd.dismiss();
                                            }
                                        }



                                    }

                                    else {


                                        op=evento.consultaCalidad;
                                        JSONArray param= new JSONArray();
                                        JSONObject dato= new JSONObject();
                                        dato.put("idUsuario",nInstancia.IdUsuario());
                                        dato.put("idPlanProduccion", nInstancia.IdPlanProducion());
                                        dato.put("idEstacionRuta", nInstancia.IdEstacionRuta());
                                        dato.put("secuenciaProduccion", nInstancia.SecuenciaPlan());
                                        dato.put("idTipoInspeccion",1);
                                        param.put(dato);
                                        ConsultaSinProgreso(nInstancia.Liga()+"ConsultaGenerica", param.toString(),"sptabletConsultaInspeccion",Setup.this);

                                    }

                                }


                            }else{
                                if(pd != null) {
                                    if (pd.isShowing()) {
                                        pd.dismiss();
                                    }
                                }

                            }


                        }catch (JSONException e){

                            nInstancia.Message(e.getMessage());
                            nInstancia.Exito(false);
                            if(pd != null) {
                                if (pd.isShowing()) {
                                    pd.dismiss();
                                }
                            }
                        }



                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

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

                        nInstancia.Exito(false);
                        nInstancia.Message(message);

                        if(pd != null){
                            if(pd.isShowing()){
                                pd.dismiss();
                            }
                        }

                        // Entorno.MostrarMensajeCorto(message,context);

                    }
                }){
                };

                sr.setRetryPolicy(new DefaultRetryPolicy(
                        DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 15,
                        0,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


                ServicioJSON.getInstance().addToRequestQueue(sr);

            }

        };
        mThread.start();

    }

    private void GuardaRegistroFin(int idTipoRegistro){

       try {
             op = evento.finSetup;
             JSONArray param = new JSONArray();
             JSONObject dato = new JSONObject();
             dato.put("idPlanProduccion", nInstancia.IdPlanProducion());
             dato.put("idEstacionRuta", nInstancia.IdEstacionRuta());
             dato.put("secuenciaProduccion", nInstancia.SecuenciaPlan());
             dato.put("idRegistroTurno", nInstancia.IdRegistroTurno());
             dato.put("idRegistroProduccion", nInstancia.IdRegistroProduccion());
             dato.put("idTipoRegistro", idTipoRegistro);
             dato.put("idUsuario", nInstancia.IdUsuario());
             dato.put("tipoFecha", "FIN");
             dato.put("Primerapieza",primeraPieza);
             param.put(dato);
             Registrar(nInstancia.Liga() + "ConsultaGenerica", param.toString(), "sptabletRegistrarProduccion");

           }

          catch (JSONException ex){

              if(pd != null){
                  if(pd.isShowing()){
                      pd.dismiss();
                  }
              }

              nInstancia.Message(ex.getMessage());
              nInstancia.Exito(false);


           }

    }

    //endregion

    //region Eventos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTitle(Entorno.title);
        setTheme(Entorno.theme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);
        lblTitulo=findViewById(R.id.lbltitulo);
        lblTitulo.setBackgroundResource(R.color.green);
        InicializarDatos();

    }

    @Override
    public void onDismiss(final DialogInterface dialog) {
        super.onDismiss(dialog);
        final Activity activity = MainActivity.getInstance();
        if (activity instanceof DialogInterface.OnDismissListener){
            ((DialogInterface.OnDismissListener) activity).onDismiss(dialog);

            if(op == evento.consultaPDF){

                if(!nInstancia.Exito()){

                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                }


            }

            else if(op==evento.finSetup){

                if(nInstancia.Exito()){

                    finish();
                    nInstancia.Pantalla(OpcionPantalla.CAL.toString());
                    Intent pop;


                    if(!primeraPieza) {
                        nInstancia.Pantalla(OpcionPantalla.IC.toString());
                        pop = new Intent(this, Corte.class);
                    }
                    else {
                        if (idTipoRegistroSiguiente == 1)
                            pop = new Intent(this, pantallaCalidad.class);
                        else if (idTipoRegistroSiguiente == 3)
                            pop = new Intent(this, Corte.class);
                        else
                            pop = new Intent(this, pantallaCalidad.class);
                    }
                    startActivity(pop);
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

                            op=evento.plan;
                            Regresar(OpcionPantalla.PLN.toString());

                        }

                    };
                    mThread.start();
                }


            }

            else if(op==evento.plan){

                if(nInstancia.Exito()) {

                    nInstancia.Pantalla(OpcionPantalla.PLN.toString());

                    if(Entorno.idTipoRegistroPendiente > 0){

                        nInstancia.Pantalla(OpcionPantalla.PLN.toString());
                        Entorno.idTipoRegistroPendiente=0;
                        Entorno.idParo=0;
                        finish();
                        Intent pop = new Intent(Setup.this, PlanTrabajo.class);
                        startActivity(pop);
                    }
                    else{

                        finish();
                        Intent pop = new Intent(Setup.this, PlanTrabajo.class);
                        startActivity(pop);
                    }

                }

                else
                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
            }

            else if(op==evento.consultaCalidad){


                try {

                    if(!nInstancia.Exito()){

                        Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                    }

                    else
                    {

                        if(nInstancia.DsDatos().getJSONObject(0).getInt("exito")==1){

                            if(nInstancia.DsDatos().getJSONObject(0).getInt("calidad")==1){

                                op=evento.confirmaInsepccion;
                                showpop("Se detecto una inspección de primera pieza anteriormente. ¿Desea continuar a la pantalla de registro de material?");

                            }
                            else{



                                pd = new ProgressDialog(this);
                                pd.setMessage("Cargando ...");
                                pd.setTitle("Guardando información");
                                pd.setOnDismissListener(this);
                                pd.setCancelable(false);

                                pd.show();

                                mThread = new Thread() {
                                    @Override
                                    public void run() {

                                        idTipoRegistroSiguiente=1;
                                        GuardaRegistroFin(idTipoRegistroSiguiente);
                                    }

                                };
                                mThread.start();

                            }
                        }
                        else{

                            pd = new ProgressDialog(this);
                            pd.setMessage("Cargando ...");
                            pd.setTitle("Guardando información");
                            pd.setOnDismissListener(this);
                            pd.setCancelable(false);

                            pd.show();

                            mThread = new Thread() {
                                @Override
                                public void run() {

                                    idTipoRegistroSiguiente=1;
                                    GuardaRegistroFin(idTipoRegistroSiguiente);
                                }

                            };
                            mThread.start();
                        }


                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }

            }

            else if(op==evento.confirmaInsepccion){

                if(nInstancia.Exito()){

                    idTipoRegistroSiguiente=3;


                }else{

                    idTipoRegistroSiguiente=1;
                }

                pd = new ProgressDialog(this);
                pd.setMessage("Cargando ...");
                pd.setTitle("Guardando información");
                pd.setOnDismissListener(this);
                pd.setCancelable(false);

                pd.show();

                mThread = new Thread() {
                    @Override
                    public void run() {


                        GuardaRegistroFin(idTipoRegistroSiguiente);
                    }

                };
                mThread.start();
            }

        }
    }

    public void onClick(View view) {

       if(view==findViewById(R.id.btnRegresar)){

           op = evento.regresar;
           showpop("Estas seguro que deseas regresar, ¿Desea continuar?");

       }

       else if(view==findViewById(R.id.btnParo)){

           nInstancia.Pantalla(OpcionPantalla.SUP.toString());
           op=evento.paros;
           Intent pop = new Intent(Setup.this, RegistrarParo.class);
           startActivityForResult(pop,2);

       }

       else if(view==findViewById(R.id.btnpdf)){

           Intent pop = new Intent(Setup.this, verDibujo.class);
           pop.putExtra("idMaterial",idMaterial);
           startActivity(pop);
           //op=evento.consultaPDF;
           //GetPDF(nInstancia.IdMaterial(),3,this,"sptabletConsultaTipoPDF");
       }

       /*
       else if(view==findViewById(R.id.btn3d)){
           op=evento.consultaPDF;
           GetPDF(nInstancia.IdMaterial(),7,this,"sptabletConsultaTipoPDF");
       }

        */

       /*
       else if(view==findViewById(R.id.lblMensajeSimilar)){
           op=evento.consultaPDF;
           GetPDF(nInstancia.IdMaterial(),9,this,"sptabletConsultaTipoPDF");
       }
       */

       else  if(view==btnSi){
            nInstancia.Exito(true);
            popConfirmacionOperacion.dismiss();

        }

       else if (view==btnNo){
            nInstancia.Exito(false);
            popConfirmacionOperacion.dismiss();
        }

       else if(view==findViewById(R.id.btnFinSetup)){

           if(!validarSetup) {
               valores();
           }
           else{
               op=evento.Autorizacion;
               nInstancia.TagButton("ProcesoUsuario");
               nInstancia.BuscarParametro("liberaSetup");
               Intent pop = new Intent(Setup.this, Autorizacion.class);
               pop.putExtra("mostrarPantalla", false);
               startActivityForResult(pop,2);
           }

       }

       else if(view==findViewById(R.id.btnPlan)){

           nInstancia.Pantalla(OpcionPantalla.SUP.toString());
           Intent pop = new Intent(Setup.this, PlanTrabajo.class);
           startActivityForResult(pop,3);

       }

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        try{

            if(op==evento.Autorizacion){

                if(resultCode > 0){

                    valores();
                }

                else{

                    Entorno.MostrarMensajeCorto(Mensajes.get("MSGQUERY15"),this);

                }
            }
            else {

                if (requestCode == 2) {

                    if (resultCode == 1) {

                        JSONArray param = new JSONArray();
                        JSONObject obj = new JSONObject();
                        obj.put("idPlanProduccion", nInstancia.IdPlanProducion());
                        obj.put("idEstacionRuta", nInstancia.IdEstacionRuta());
                        obj.put("secuenciaProduccion", nInstancia.SecuenciaPlan());
                        obj.put("idUsuario", nInstancia.IdUsuario());
                        obj.put("pantalla", OpcionPantalla.SUP);
                        param.put(obj);
                        consultaParosRegistrados(nInstancia.Liga() + "ConsultaGenerica", "sptabletConsultaParoProduccion", param.toString());

                    }
                }
            }



        }catch (JSONException ex){


        }



    }

    @Override
    public void onBackPressed() {

    }

    @Override
    public void onChronometerTick(Chronometer chronometer) {

        try {


            String StringFecha= nInstancia.RowEstatusProduccion().getString("FechaFin");
            //Date mydate =Calendar.getInstance().getTime();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date fecha = sdf.parse(StringFecha);


            long milliseconds1 = System.currentTimeMillis();
            long milliseconds2 = fecha.getTime();
            long diff = milliseconds2 - milliseconds1;
            long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
            if(diff < 0)
                lblTitulo.setBackgroundResource(R.color.rojo);
            else if(minutes <= 20)
                lblTitulo.setBackgroundResource(R.color.amarillo);


        } catch (JSONException  e) {
            e.printStackTrace();
        } catch (ParseException e) {
            e.printStackTrace();
        }


    }

    //endregion
}
