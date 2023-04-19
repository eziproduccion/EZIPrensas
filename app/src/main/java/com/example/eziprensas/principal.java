package com.example.eziprensas;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.AsyncTask;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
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
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class principal extends Entorno implements AdapterView.OnItemSelectedListener, View.OnClickListener, View.OnFocusChangeListener {

    //region atributos

    private boolean selecionado;
    private int idPlanta,idProceso,idEstacionRuta,idMaterial;
    private ProgressDialog progeso;
    private TableLayout tblResultados;
    private JSONArray dtProceso,dtPlanta,dtEstatusProducion;
    private Spinner cboPlanta,cboProceso;
    TextView fechaUltimaActualizacion;

    private enum evento{

        CargarCombos,
        consultaEstatusProduccion,
        consultaPDF,
        consultaINFO,
        registrar,
        Plan,
        ultimoRegistro

    }

    private evento op;

    //endregion

    //region Eventos

    @Override
    public void onClick(View v) {

        if (v==findViewById(R.id.btnPdf)){

            if(selecionado) {
                if(nInstancia.IdMaterial()==0){
                    Entorno.MostrarMensajeCorto(Entorno.Mensajes.get("MSGQUERY1"),principal.this);
                }
                else {
                    Intent pop = new Intent(principal.this, verDibujo.class);
                    pop.putExtra("idMaterial",nInstancia.IdMaterial());
                    startActivity(pop);
                }
            }else
                Entorno.MostrarMensajeCorto(Entorno.Mensajes.get("MSGQUERY2"),principal.this);
        }

        else if (v==findViewById(R.id.btnInfo)){

            if(selecionado) {

                if(nInstancia.IdMaterial()==0){
                    Entorno.MostrarMensajeCorto(Entorno.Mensajes.get("MSGQUERY1"),principal.this);
                }
                else {

                    op = evento.consultaINFO;
                    Intent pop = new Intent(principal.this, info.class);
                    startActivity(pop);
                }
            }else
                Entorno.MostrarMensajeCorto(Entorno.Mensajes.get("MSGQUERY2"),principal.this);
        }

        else if (v==findViewById(R.id.btnPlan)){

            if(selecionado) {
                op = evento.Plan;
                nInstancia.Pantalla(OpcionPantalla.PRC.toString());
                Intent pop = new Intent(principal.this, PlanTrabajo.class);
                startActivity(pop);
            }else
                Entorno.MostrarMensajeCorto(Entorno.Mensajes.get("MSGQUERY2"),principal.this);
        }

        else if (v==findViewById(R.id.btnRegistrar)){

            if(selecionado) {

                try {

                    nInstancia.Pantalla(null);
                    op = evento.ultimoRegistro;
                    JSONArray aux = new JSONArray();
                    JSONObject obj = new JSONObject();
                    obj.put("idEstacionRuta", idEstacionRuta);
                    obj.put("idUsuario", nInstancia.IdUsuario());
                    obj.put("idRegistroTurno",nInstancia.IdRegistroTurno());
                    obj.put("version", getString(R.string.app_version));
                    aux.put(obj);


                    Consulta(Entorno.getInstance().Liga() + "ConsultaGenerica", aux.toString(), "sptabletConsultaUltimoRegistro", this);
                }

                catch (JSONException ex){
                    Entorno.MostrarMensajeCorto(ex.getMessage(),principal.this);
                }

            }
            else
                Entorno.MostrarMensajeCorto(Entorno.Mensajes.get("MSGQUERY2"),principal.this);
        }

        else if(v==findViewById(R.id.btnActualizar)){

             if(dtProceso !=null && dtPlanta != null){
                 CargarDatos();
             }
        }

        else if(v==findViewById(R.id.btnMTTO)){

            Intent launchIntent = getPackageManager().getLaunchIntentForPackage("com.mx.ezimetales");
            if (launchIntent != null) {
                launchIntent.putExtra("usuario",nInstancia.Usuario());
                launchIntent.putExtra("contraseña",nInstancia.Contraseña());
                startActivity(launchIntent);
            }
            else {

                Entorno.MostrarMensajeCorto("No se encontró la aplicación de mantenimiento",principal.this);

            }
        }

    }

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        if( v!= null){
            if(hasFocus) {

                try{
                selecionado=true;
                TableRow row = (TableRow) v;
                idEstacionRuta=row.getId();

                JSONObject obj;

                for (int i=0;i < dtEstatusProducion.length();i++){

                    obj=dtEstatusProducion.getJSONObject(i);

                    if(obj.getInt("idEstacionRuta")==idEstacionRuta){
                        nInstancia.IdEstacionRuta(idEstacionRuta);
                        nInstancia.IdMaterial(obj.getInt("IdMaterial"));
                        nInstancia.Maquina(obj.getString("estacion"));
                        nInstancia.RowEstatusProduccion(obj);
                        break;
                    }
                }

            } catch (JSONException e) {
                e.printStackTrace();
            }

            }

        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        setTitle(Entorno.title);
        setTheme(Entorno.theme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_principal);
        InicializarDatos();


    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

        try {

            if (view != null) {
                ((TextView) view).setTextColor(Color.BLACK);
                ((TextView) view).setTextSize(12);
            }

            if(view != null && dtProceso != null && parent==cboProceso){

                    idProceso=dtProceso.getJSONObject(position).getInt("id");


                        CargarDatos();

            }

            if(view != null && parent==cboPlanta && dtPlanta != null){

                idPlanta=dtPlanta.getJSONObject(position).getInt("id");
                cboPlanta.setEnabled(false);

                JSONArray array= new JSONArray();
                JSONObject obj= new JSONObject();
                obj.put("idPlanta",idPlanta);
                obj.put("idUsuario",nInstancia.IdUsuario());
                array.put(obj);

                CargarComboProceso(Entorno.getInstance().Liga() + "ConsultaGenerica", array.toString(), "sptabletConsultaProcesoxPlanta",this);
            }

        }

        catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {

    }

    @Override
    public void onDismiss(final DialogInterface dialog) {
        super.onDismiss(dialog);
        final Activity activity = MainActivity.getInstance();
        if (activity instanceof DialogInterface.OnDismissListener) {
            ((DialogInterface.OnDismissListener) activity).onDismiss(dialog);

            if(op == evento.CargarCombos){

                op=evento.consultaEstatusProduccion;

            }

            else if(op == evento.consultaEstatusProduccion){

               if(!nInstancia.Exito()){

                   Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
               }

            }

            else if(op==evento.consultaPDF){

                if(!nInstancia.Exito()){

                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                }
            }

            else if(op==evento.ultimoRegistro){

                try{

                if(nInstancia.Exito()){

                        JSONObject obj= nInstancia.DsDatos().getJSONObject(0);


                       if(obj.getInt("exito")==1) {

                           nInstancia.IdEstacionRuta(idEstacionRuta);
                           nInstancia.IdPlanProducion(obj.getInt("idPlanProduccion"));
                           nInstancia.IdMaterial(obj.getInt("idMaterial"));
                           nInstancia.SecuenciaPlan(obj.getInt("secuenciaProduccion"));
                           nInstancia.IdRegistroProduccion(obj.getInt("idRegistroProduccion"));
                           nInstancia.RowEstatusProduccion(obj);
                           pantallaParo=obj.getInt("pantallaParo");
                           idParo=obj.getInt("idMotivoParo");

                           if(pantallaParo > 0){

                               if(pantallaParo ==1)
                                   nInstancia.Pantalla(OpcionPantalla.SUP.toString());
                               else if(pantallaParo ==2)
                                   nInstancia.Pantalla(OpcionPantalla.IC.toString());
                               else if(pantallaParo == 5)
                                   nInstancia.Pantalla(OpcionPantalla.PLN.toString());
                           }
                           Intent pop;

                           switch (obj.getInt("idTipoRegistro")) {
                               case 1:
                                   pop = new Intent(principal.this, Setup.class);
                                   break;
                               case 2:
                                   pop = new Intent(principal.this, Corte.class);
                                   break;
                               case 3:
                                   pop = new Intent(principal.this, pantallaCalidad.class);
                                   break;
                               case 4:
                                   pop = new Intent(principal.this, RegistrarParo.class);
                                   break;

                               default:
                                   pop = new Intent(principal.this, PlanTrabajo.class);
                                   break;

                           }

                           startActivityForResult(pop,2);
                           //click=false;
                       }

                       else{

                           Entorno.MostrarMensajeCorto(obj.getString("mensaje"),this);
                       }


                }
                else{
                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                }




                }catch (JSONException ex){

                    Entorno.MostrarMensajeCorto(ex.getMessage(),this);
                }

            }

        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);


        /*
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
                    obj.put("pantalla", OpcionPantalla.SUP);
                    param.put(obj);
                    consultaParosRegistrados(nInstancia.Liga() + "ConsultaGenerica", "sptabletConsultaParoProduccion", param.toString());

                }
            }



        }catch (JSONException ex){


        }

        */

    }

    //endregion

    //region Métodos

    private void crearTabla() {
        try
        {
            TableRow tr;
            limpiarRows(tblResultados);
            int textSize=12;
            JSONObject obj = null;
            TextView estacion,estado,nota,cantidad,inicio,fin,tiempo;

            if(dtEstatusProducion != null) {
                for (int i = 0; i < dtEstatusProducion.length(); i++) {


                    obj = dtEstatusProducion.getJSONObject(i);

                    int id=obj.getInt("idEstacionRuta");
                    String Estacion = obj.getString("estacion");
                    String Estado = obj.getString("estado");
                    String Nota = obj.getString("nota");
                    String Cantidad = obj.getString("Cantidad");
                    String Inicio = obj.getString("inicio");
                    String Fin = obj.getString("fin");
                    String Tiempo=obj.getString("tiempo");

                    tr = new TableRow(this);

                    tr.setId(id);
                    tr.setFocusableInTouchMode(true);
                    tr.setFocusable(true);
                    tr.setBackgroundResource(R.drawable.selector);


                    tr.setOnClickListener(this);
                    tr.setOnFocusChangeListener(this);

                    estacion = new TextView(this);
                    estacion.setText(Estacion);
                    estacion.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    estacion.setPadding(5, 5, 5, 5);
                    estacion.setTextSize(textSize);
                    estacion.setGravity(Gravity.CENTER);
                    tr.addView(estacion);

                    estado = new TextView(this);
                    estado.setText(Estado);
                    estado.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    estado.setPadding(5, 5, 5, 5);
                    estado.setTextSize(textSize);
                    estado.setGravity(Gravity.CENTER);
                    tr.addView(estado);  // Adding textView to tablerow.

                    nota = new TextView(this);
                    nota.setText(Nota);
                    nota.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    nota.setPadding(5, 5, 5, 5);
                    nota.setTextSize(textSize);
                    nota.setGravity(Gravity.CENTER);
                    tr.addView(nota);  // Adding textView to tablerow.

                    cantidad = new TextView(this);
                    cantidad.setText(Cantidad);
                    cantidad.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    cantidad.setPadding(5, 5, 5, 5);
                    cantidad.setTextSize(textSize);
                    cantidad.setGravity(Gravity.CENTER);
                    tr.addView(cantidad);  // Adding textView to tablerow.

                    inicio = new TextView(this);
                    inicio.setText(Inicio);
                    inicio.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    inicio.setPadding(5, 5, 5, 5);
                    inicio.setTextSize(textSize);
                    inicio.setGravity(Gravity.CENTER);
                    tr.addView(inicio);  // Adding textView to tablerow.

                    tiempo = new TextView(this);
                    tiempo.setText(Tiempo);
                    tiempo.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    tiempo.setPadding(5, 5, 5, 5);
                    tiempo.setTextSize(textSize);
                    tiempo.setGravity(Gravity.CENTER);
                    tr.addView(tiempo);  // Adding textView to tablerow.

                    fin = new TextView(this);
                    fin.setText(Fin);
                    fin.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    fin.setPadding(5, 5, 5, 5);
                    fin.setTextSize(textSize);
                    fin.setGravity(Gravity.CENTER);
                    tr.addView(fin);  // Adding textView to tablerow.

                /*

                if(Integer.parseInt(PiezasRequeridas) > 0 &&  Integer.parseInt(Inventario) < Integer.parseInt(PiezasRequeridas) )
                    inventario.setBackgroundColor(Color.YELLOW);
                else if(Integer.parseInt(PiezasRequeridas) > 0 && Integer.parseInt(Inventario) == Integer.parseInt(PiezasRequeridas)) {
                    inventario.setBackgroundColor(Color.GREEN);
                }

                */

                    tblResultados.addView(tr, new TableLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

                }
            }

            if(obj != null){

                fechaUltimaActualizacion.setText("Ultima actualización:"+obj.get("fecha").toString());
            }

                if(progeso != null) {

                    if (progeso.isShowing()) {
                        progeso.dismiss();
                    }
                }


        }
        catch(Exception e){

            e.printStackTrace();
        }

    }

    private void ConsultaEstatusProduccion(String url,String datos,String storeProcedure){

        JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+datos+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                if(response.length() > 0) {

                    nInstancia.Exito(true);
                    dtEstatusProducion=response;
                    crearTabla();
                }
                else {
                    nInstancia.Exito(false);
                    dtEstatusProducion=null;
                    crearTabla();
                    nInstancia.Message(Mensajes.get("MSGQUERY1"));

                }

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                dtEstatusProducion=null;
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


                if(progeso.isShowing()) {
                    progeso.dismiss();

                }

                Entorno.MostrarMensajeCorto(message,principal.this);

            }
        }){
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 15,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


        ServicioJSON.getInstance().addToRequestQueue(sr);

    }

    private void InicializarDatos(){

        cboProceso=findViewById(R.id.cboProceso);
        cboProceso.setOnItemSelectedListener(this);
        cboPlanta=findViewById(R.id.cboPlanta);
        cboPlanta.setOnItemSelectedListener(this);
        tblResultados=findViewById(R.id.Tabla);
        fechaUltimaActualizacion=findViewById(R.id.lblFechaActualizacion);
        op=evento.CargarCombos;
        CargarCombos();


    }

    private void CargarDatos(){


      try {

         final JSONArray datos=new JSONArray();
         JSONObject obj= new JSONObject();
         obj.put("idProceso",idProceso);
         obj.put("idPlanta",idPlanta);
         datos.put(obj);

         if(op==evento.CargarCombos)
         ConsultaEstatusProduccion(nInstancia.Liga()+"ConsultaGenerica",datos.toString(),"sptabletConsultaEstatusEstacionRuta");

         else {

             progeso = new ProgressDialog(principal.this);
             progeso.setMessage("Cargando ...");
             progeso.setTitle("Consultando información");
             progeso.setOnDismissListener(this);
             progeso.setCancelable(false);

             progeso.show();
             mThread = new Thread() {
                 @Override
                 public void run() {

                     ConsultaEstatusProduccion(nInstancia.Liga()+"ConsultaGenerica",datos.toString(),"sptabletConsultaEstatusEstacionRuta");

                 }

             };
             mThread.start();

         }

        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

    private void CargarCombos(){

        progeso = new ProgressDialog(principal.this);
        progeso.setMessage("Cargando ...");
        progeso.setTitle("Consultando información");
        progeso.setOnDismissListener(this);
        progeso.setCancelable(false);

        progeso.show();
        mThread = new Thread() {
            @Override
            public void run() {


                String[] parm= new String[2];
                parm[0]= nInstancia.Liga()+"GetCombo";
                parm[1] = "sptabletConsultaPlanta";
                new CargarComboPlanta().execute(parm);

            }

        };
        mThread.start();


    }

    private void limpiarRows(TableLayout tabla){
        int count = tabla.getChildCount();

        if (count > 1) {
            tabla.removeViews(1, count - 1);
        }

    }

    //endregion

    //region Combos

    public void CargarComboProceso(final String url,final String param,final String storeProcedure,final Context context){

        mThread = new Thread() {
            @Override
            public void run() {

                final ArrayList<combo> world = new ArrayList<combo>();
                final ArrayList<String> worldlist = new ArrayList<String>();
                JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+param+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {

                        dtProceso = response;

                        for (int i = 0; i < response.length(); i++) {
                            JSONObject jsonobject = null;
                            try {


                                jsonobject = response.getJSONObject(i);
                                combo worldpop = new combo();

                                worldpop.setId(jsonobject.getInt("id"));
                                worldpop.setNombre(jsonobject.getString("nombre"));
                                world.add(worldpop);
                                // Populate spinner with country names
                                worldlist.add(jsonobject.optString("nombre"));
                                // Spinner adapter


                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                        }


                        cboProceso.setAdapter(new ArrayAdapter<String>(getApplicationContext(), android.R.layout.simple_spinner_dropdown_item, worldlist));

                        if(progeso != null){
                            if(progeso.isShowing()){
                                progeso.dismiss();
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


                    }
                }){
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

    private class CargarComboPlanta extends AsyncTask<String[], Void, Void> {

        @Override
        protected Void doInBackground(String[]... params) {
            String[] arr = new String[2];
            arr = params[0];
            String url = arr[0].toString();
            final String datos = arr[1].toString();

            final ArrayList<combo>  world = new ArrayList<combo>();
            final ArrayList<String> worldlist = new ArrayList<String>();


            JsonArrayRequest sr = new JsonArrayRequest(url + "?storeProcedure=" + datos+"&parm1=&parm2=", new Response.Listener<JSONArray>() {
                @Override
                public void onResponse(JSONArray response) {

                    dtPlanta=response;

                    try {

                    int selectionPosition=0;

                    for (int i = 0; i < response.length(); i++) {
                        JSONObject jsonobject = null;

                            jsonobject = response.getJSONObject(i);
                            combo worldpop = new combo();

                            worldpop.setId(jsonobject.getInt("id"));
                            worldpop.setNombre(jsonobject.getString("nombre"));
                            world.add(worldpop);
                            // Populate spinner with country names
                            worldlist.add(jsonobject.optString("nombre"));
                            // Spinner adapter

                            if(jsonobject.getInt("id")==nInstancia.IdPlanta()){
                                selectionPosition=i;
                            }




                    }


                    cboPlanta.setAdapter(new ArrayAdapter<String>(getApplicationContext(), android.R.layout.simple_spinner_dropdown_item, worldlist));

                    cboPlanta.setSelection(selectionPosition);
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {

                    if(progeso.isShowing()) {
                        progeso.dismiss();
                    }
                }
            });

            sr.setRetryPolicy(new DefaultRetryPolicy(
                    DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 2,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


            ServicioJSON.getInstance().addToRequestQueue(sr);


            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);


        }
    }

    //endregion

}
