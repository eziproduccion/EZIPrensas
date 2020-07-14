package com.example.eziprensas;

import android.app.ProgressDialog;
import android.graphics.Typeface;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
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
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class info extends Entorno {

    //region atributos

   private TableLayout tabla, etiqueta,tblRechazos,tblInventario;
   private JSONArray dtDemanda,dtRechazos,dtInventario,dtDatosGenerales;
   private ProgressDialog progeso;

    //endregion

    //region eventos


    @Override
    public void onBackPressed() {
        this.finish();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTitle(Entorno.title);
        setTheme(Entorno.theme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_info);
        InicializarDatos();
    }

    //endregion

    //region Métodos y funciones

    private   void limpiarRows(TableLayout tabla,int indice){
        int count = tabla.getChildCount();

        if (count > indice) {
            tabla.removeViews(indice, count - indice);
        }

    }

    private void InicializarDatos(){

        tblInventario=findViewById(R.id.tblInventario);
        tblRechazos=findViewById(R.id.tblPiezasRechazadas);
        tabla=findViewById(R.id.Tabla);

        progeso = new ProgressDialog(info.this);
        progeso.setMessage("Cargando ...");
        progeso.setTitle("Consultando información");
        progeso.setOnDismissListener(this);
        progeso.setCancelable(false);

        progeso.show();
        mThread = new Thread() {
            @Override
            public void run() {


                ConsultarDemanda(nInstancia.Liga() + "consultaDatos", "sptabletConsultaDemanda", String.valueOf(nInstancia.IdMaterial()));


            }

        };
        mThread.start();


    }

    private void ConsultarDemanda(String url, String storeProcedure, String datos) {

        JsonArrayRequest sr = new JsonArrayRequest(url + "?storeProcedure=" + storeProcedure + "&dato1=" + "&dato2=" + datos, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {


                dtDemanda = response;
                if (response.length() == 0)
                    dtDemanda=null;

                   crearTablaDemanda();



            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                limpiarRows(tabla,2);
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

                nInstancia.Message(message);

                if(progeso.isShowing()) {
                    progeso.dismiss();

                }



            }
        }) {
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 5,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


        ServicioJSON.getInstance().addToRequestQueue(sr);

    }

    private void crearTablaDemanda() {
        try {
            TableRow tr;
            limpiarRows(tabla,2);
            int textSize = 12;
            JSONArray json = dtDemanda;
            TextView bk, sem1, sem2, sem3;

            if(dtDemanda!= null) {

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
                    // tr.setTag(idMaterial);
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


                    tabla.addView(tr, new TableLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                    // Add the TableRow to the TableLayout

                }
            }

            JSONArray datm= new JSONArray();
            JSONObject obj= new JSONObject();
            obj.put("idMaterial",String.valueOf(nInstancia.IdMaterial()));
            obj.put("idEstacionRuta",String.valueOf(nInstancia.IdEstacionRuta()));
            datm.put(obj);

            ConsultaRechazos(nInstancia.Liga() + "ConsultaGenerica", "sptabletConsultaRechazosProceso", datm.toString());


        } catch (Exception e) {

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

                // Entorno.MostrarMensaje(message, RegistroInventario.this);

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
            limpiarRows(tblRechazos,1);
            int textSize=12;
            JSONArray json=dtRechazos;
            TextView rechazo,fecha;


            if(dtRechazos != null) {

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

            ConsultaInventario(nInstancia.Liga() + "consultaDatos", "sptabletConsultaInventarioEtiqueta", String.valueOf(nInstancia.IdMaterial()));



        }
        catch(Exception e){

            e.printStackTrace();
        }
    }

    private void ConsultaInventario(String url, String storeProcedure, String datos) {

        JsonArrayRequest sr = new JsonArrayRequest(url + "?storeProcedure=" + storeProcedure + "&dato1=" + "&dato2=" + datos, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                dtInventario = response;
                if (response.length()== 0) {
                    dtInventario=null;
                }
                crearTablaInvenatario();
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                limpiarRows(tblInventario,1);

                dtInventario = null;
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


                nInstancia.Message(message);
                if(progeso.isShowing()) {
                    progeso.dismiss();

                }

            }
        }) {
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 15,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


        ServicioJSON.getInstance().addToRequestQueue(sr);

    }

    private void crearTablaInvenatario() {
        try {
            TableRow tr;
            limpiarRows(tblInventario,1);
            int textSize = 12;
            JSONArray json = dtInventario;
            TextView folio, ubicacion, cantidad, ultimoMovimiento,proceso,impresora,tipoEtiqueta,fechaAlta;
            String FOLIO,UBICACION,CANTIDAD,ULTIMOMOV,PROCESO,IMPRESORA,TIPOETQUETA,FECHAALTA;


            if(dtInventario != null) {
                for (int i = 0; i < json.length(); i++) {
                    JSONObject obj = json.getJSONObject(i);

                    FOLIO = obj.getString("idEtiqueta");
                    UBICACION = obj.getString("Ubicacion");
                    CANTIDAD = obj.getString("Cantidad");
                    ULTIMOMOV = obj.getString("ultimoMov");
                    PROCESO = obj.getString("proceso");
                    IMPRESORA = obj.getString("impresora");
                    TIPOETQUETA = obj.getString("tipoEtiqueta");
                    FECHAALTA = obj.getString("fechaAlta");
                    tr = new TableRow(this);

                    //tr.setTag(idMaterial);
                    tr.setBackgroundResource(R.drawable.selector);

                    folio = new TextView(this);
                    folio.setText(FOLIO);
                    folio.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    folio.setPadding(5, 5, 5, 5);
                    folio.setTextSize(textSize);
                    folio.setGravity(Gravity.CENTER);
                    tr.addView(folio);

                    ubicacion = new TextView(this);
                    ubicacion.setText(UBICACION);
                    ubicacion.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    ubicacion.setPadding(5, 5, 5, 5);
                    ubicacion.setTextSize(textSize);
                    ubicacion.setGravity(Gravity.CENTER);
                    tr.addView(ubicacion);


                    cantidad = new TextView(this);
                    cantidad.setText(CANTIDAD);
                    cantidad.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    cantidad.setPadding(5, 5, 5, 5);
                    cantidad.setTextSize(textSize);
                    cantidad.setGravity(Gravity.CENTER);
                    tr.addView(cantidad);  // Adding textView to tablerow.


                    ultimoMovimiento = new TextView(this);
                    ultimoMovimiento.setText(ULTIMOMOV);
                    ultimoMovimiento.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    ultimoMovimiento.setPadding(5, 5, 5, 5);
                    ultimoMovimiento.setTextSize(textSize);
                    ultimoMovimiento.setGravity(Gravity.CENTER);
                    // tespera.setWidth(220);
                    tr.addView(ultimoMovimiento);  // Adding textView to tablerow.


                    proceso = new TextView(this);
                    proceso.setText(PROCESO);
                    proceso.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    proceso.setPadding(5, 5, 5, 5);
                    proceso.setTextSize(textSize);
                    proceso.setGravity(Gravity.CENTER);
                    // tespera.setWidth(220);
                    tr.addView(proceso);  // Adding textView to tablerow.

                    impresora = new TextView(this);
                    impresora.setText(IMPRESORA);
                    impresora.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    impresora.setPadding(5, 5, 5, 5);
                    impresora.setTextSize(textSize);
                    impresora.setGravity(Gravity.CENTER);
                    // tespera.setWidth(220);
                    tr.addView(impresora);  // Adding textView to tablerow.

                    tipoEtiqueta = new TextView(this);
                    tipoEtiqueta.setText(TIPOETQUETA);
                    tipoEtiqueta.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    tipoEtiqueta.setPadding(5, 5, 5, 5);
                    tipoEtiqueta.setTextSize(textSize);
                    tipoEtiqueta.setGravity(Gravity.CENTER);
                    // tespera.setWidth(220);
                    tr.addView(tipoEtiqueta);  // Adding textView to tablerow.

                    fechaAlta = new TextView(this);
                    fechaAlta.setText(FECHAALTA);
                    fechaAlta.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    fechaAlta.setPadding(5, 5, 5, 5);
                    fechaAlta.setTextSize(textSize);
                    fechaAlta.setGravity(Gravity.CENTER);
                    // tespera.setWidth(220);
                    tr.addView(fechaAlta);  // Adding textView to tablerow.


                    tblInventario.addView(tr, new TableLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
                    // Add the TableRow to the TableLayout

                }
            }



            JSONArray datm= new JSONArray();
            JSONObject obj= new JSONObject();
            obj.put("idMaterial",String.valueOf(nInstancia.IdMaterial()));
            obj.put("idEstacionRuta",nInstancia.RowEstatusProduccion().getString("idEstacionRuta"));
            datm.put(obj);

            ConsultaDatosGenerales(nInstancia.Liga() + "ConsultaGenerica", datm.toString(),"sptabletConsultaInfoGeneral");



        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    private void ConsultaDatosGenerales(String url,String datos,String storeProcedure){

        JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+datos+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                    dtDatosGenerales=response;
                    if(response.length() == 0)
                        dtDatosGenerales=null;

                    CargarDatos();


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


                if(progeso.isShowing()) {
                    progeso.dismiss();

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

    private void CargarDatos(){

        try{

            if(dtDatosGenerales != null) {
                JSONObject datos = dtDatosGenerales.getJSONObject(0);
                ((TextView) findViewById(R.id.txtNumeroParte)).setText(datos.getString("numeroParte"));
                ((TextView) findViewById(R.id.txtEstatus)).setText(datos.getString("estatus"));
                ((TextView) findViewById(R.id.txtDescripcion)).setText(datos.getString("descripcion"));
                ((TextView) findViewById(R.id.txtNombreCliente)).setText(datos.getString("cliente"));
                ((TextView) findViewById(R.id.txtCiudad)).setText(datos.getString("ciudad"));
                ((TextView) findViewById(R.id.txtTIPOABC)).setText(datos.getString("tipoABC"));
                ((TextView) findViewById(R.id.txtContencionCalidad)).setText(datos.getString("contencionCalidad"));
                ((TextView) findViewById(R.id.txtNotaIngenieria)).setText(datos.getString("notaIngenieria"));
                ((TextView) findViewById(R.id.txtProcesoFabricacion)).setText(datos.getString("poFabricacion"));
                ((TextView) findViewById(R.id.txtProcesoSiguiente)).setText(datos.getString("procesoSiguiente"));
                ((TextView) findViewById(R.id.txtProcesoAnterior)).setText(datos.getString("procesoAnterior"));
                ((TextView) findViewById(R.id.txtPlantaSiguiene)).setText(datos.getString("plantaSiguiente"));

            }

            if(progeso.isShowing()) {
                progeso.dismiss();

            }

        }

        catch (JSONException ex){
        }


    }

    //endregion

}
