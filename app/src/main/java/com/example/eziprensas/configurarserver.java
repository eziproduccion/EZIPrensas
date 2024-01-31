package com.example.eziprensas;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class configurarserver extends Entorno implements AdapterView.OnItemSelectedListener {

    //region Atributos

    private int idProceso,idPlanta,idEstacionRuta;
    private  String protocolo,ip,directorio,servicioWeb,camara;
    private JSONArray dtProceso,dtPlanta,dtEstacionRuta;
    private ProgressDialog pd;
    private Thread mThread;
    private String mensaje;
    private boolean conexionExitosa=false,click=false,inicio=true;
    private Spinner cboPlanta,cboProceso,cboEstacionRuta;
    private ProgressDialog progeso;
    private LinearLayout layEstacionTrabajo;



    private enum evento{
        conexion,
        cargarCombo
    }

    private evento op;

    //endregion

    //region Eventos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTitle(Entorno.title);
        setTheme(Entorno.theme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_configurarserver);
        camara="1";
        InicializarDatos();
    }

    public void onClick(View view) {

        if(view==findViewById(R.id.btnconectar)){

            if(!click) {
                click=true;
                if (((RadioButton) findViewById(R.id.rdbOtro)).isChecked()) {

                    inicio=false;
                    ip = ((EditText) findViewById(R.id.txtOtroServer)).getText().toString();
                    directorio = ((EditText) findViewById(R.id.txtdirectorio)).getText().toString();
                    servicioWeb = ((EditText) findViewById(R.id.txtservicioweb)).getText().toString();
                    protocolo = ((EditText) findViewById(R.id.txtProtocolo)).getText().toString();
                }

                op=evento.conexion;
                String cadena = String.format("%1$s://%2$s/%3$s/%4$s", protocolo, ip, directorio, servicioWeb);
                nInstancia.Liga(cadena+"/");
                conexion(cadena,configurarserver.this);


            }

        }

        else if(view==findViewById(R.id.btnGuardar)){

            if(conexionExitosa){
                if(!click){
                    click=true;
                    crearArchivoConfiguracion();
                }

            }

        }

        else if (view == findViewById(R.id.rdbProduccion)) {


            protocolo="http";
            ip="192.168.4.5";
            directorio="ezi";
            servicioWeb="Rastreabilidad.asmx";

            findViewById(R.id.laytextosConfiguracion).setVisibility(View.GONE);
            findViewById(R.id.btnGuardar).setVisibility(View.GONE);

        }

        else if (view == findViewById(R.id.rdbPruebas)) {

            findViewById(R.id.laytextosConfiguracion).setVisibility(View.GONE);
            findViewById(R.id.btnGuardar).setVisibility(View.GONE);
            protocolo="http";
            ip="192.168.14.2:8085";
            directorio="ezi";
            servicioWeb="Rastreabilidad.asmx";
        }

        else if (view == findViewById(R.id.rdbOtro)) {

            findViewById(R.id.laytextosConfiguracion).setVisibility(View.VISIBLE);
            findViewById(R.id.btnGuardar).setVisibility(View.GONE);


        }

        else if(view==findViewById(R.id.btnRegresar)){
            Intent pop = new Intent(configurarserver.this, MainActivity.class);
            startActivity(pop);
        }

        else if (view==findViewById(R.id.rdbFrontal)) {
            camara="1";
        }

        else if(view==findViewById(R.id.rdbTrasera)){
            camara="2";
        }

    }

    @Override
    public void onDismiss(final DialogInterface dialog) {
        super.onDismiss(dialog);
        final Activity activity = MainActivity.getInstance();
        if (activity instanceof DialogInterface.OnDismissListener) {
            ((DialogInterface.OnDismissListener) activity).onDismiss(dialog);

            if(op == evento.conexion){

                click=false;
                if(!nInstancia.Exito()){
                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                }


                else {


                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                    findViewById(R.id.btnGuardar).setVisibility(View.VISIBLE);
                    conexionExitosa=true;

                    if(conexionExitosa){
                        if(!click){
                            click=true;
                            op=evento.cargarCombo;
                            layEstacionTrabajo.setVisibility(View.VISIBLE);
                            CargarCombos();
                        }

                    }


                }


            }

        }
    }

    @Override
    public void onBackPressed() {

        Intent pop = new Intent(configurarserver.this, MainActivity.class);
        startActivity(pop);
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

                JSONArray aux = new JSONArray();
                JSONObject obj = new JSONObject();
                obj.put("idPlanta",  idPlanta);
                obj.put("idProceso",idProceso);
                aux.put(obj);

                ConsultaEstacionRuta(nInstancia.Liga() + "ConsultaGenerica", aux.toString(),"sptabletConsultaEstacionRutaTrabajo");

            }

            else if(view != null && parent==cboPlanta && dtPlanta != null){

                idPlanta=dtPlanta.getJSONObject(position).getInt("id");

                String[] parm= new String[2];
                parm[0]= nInstancia.Liga()+"ConsultaGenerica";
                parm[1]= "sptabletConsultaProcesoEstacion";
                new CargarComboProceso().execute(parm);
            }


            else if(view != null && parent==cboEstacionRuta && dtEstacionRuta != null){

                idEstacionRuta=dtEstacionRuta.getJSONObject(position).getInt("id");


            }

        }

        catch (JSONException e) {
            e.printStackTrace();
        }

    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {

    }



    //endregion

    //region Metodos

    private void InicializarDatos(){

        CargarConfiguracion();
        cboEstacionRuta=findViewById(R.id.cboEstacionRuta);
        cboEstacionRuta.setOnItemSelectedListener(this);
        cboPlanta=findViewById(R.id.cboPlanta);
        cboPlanta.setOnItemSelectedListener(this);
        cboProceso=findViewById(R.id.cboProceso);
        cboProceso.setOnItemSelectedListener(this);
        layEstacionTrabajo=findViewById(R.id.layEstacion);
        findViewById(R.id.btnGuardar).setVisibility(View.GONE);
        CargarCombos();

    }

    private void CargarCombos(){

        progeso = new ProgressDialog(configurarserver.this);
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

    private void crearArchivoConfiguracion(){
        try {


            JSONArray config= new JSONArray();
            JSONObject obj=  new JSONObject();

            if(((RadioButton)findViewById(R.id.rdbProduccion)).isChecked())
                obj.put("Configuracion",1);

            else if(((RadioButton)findViewById(R.id.rdbPruebas)).isChecked())
                obj.put("Configuracion",2);

            else if(((RadioButton)findViewById(R.id.rdbOtro)).isChecked())
                obj.put("Configuracion",3);

            obj.put("protocolo",protocolo);
            obj.put("ip",ip);
            obj.put("directorio",directorio);
            obj.put("ServicioWeb",servicioWeb);

            if(((RadioButton)findViewById(R.id.rdbsi)).isChecked())
                obj.put("PermitirScanner",true);
            else if(((RadioButton)findViewById(R.id.rdbno)).isChecked())
                obj.put("PermitirScanner",false);


             obj.put("idEstacionRuta",idEstacionRuta);

             obj.put("idProceso",idProceso);

             obj.put("idPlanta",idPlanta);

             obj.put("camara",camara);

            config.put(obj);

            nInstancia.Liga(String.format("%1$s://%2$s/%3$s/%4$s/", protocolo, ip, directorio, servicioWeb));
            Entorno.CreateJson(configurarserver.this,config.toString(),"configuracionPrensas.json");
            Entorno.MostrarMensajeCorto(Entorno.Mensajes.get("MSGSAVE"),configurarserver.this);
            click=false;

        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

    public void CargarConfiguracion(){

        try {String archivo;
            archivo=Entorno.LeerJson(configurarserver.this,"configuracionPrensas.json");
            JSONObject obj;
            if(archivo != null){

                nInstancia.DtConfiguracion(new JSONArray(archivo));
                obj =  nInstancia.DtConfiguracion().getJSONObject(0);

                ((EditText) findViewById(R.id.txtProtocolo)).setText(obj.getString("protocolo"));
                ((EditText) findViewById(R.id.txtOtroServer)).setText(obj.getString("ip"));
                ((EditText) findViewById(R.id.txtdirectorio)).setText(obj.getString("directorio"));
                ((EditText) findViewById(R.id.txtservicioweb)).setText(obj.getString("ServicioWeb"));


                if(obj.getInt("Configuracion")==1){

                    ((RadioButton)findViewById(R.id.rdbProduccion)).setChecked(true);
                    protocolo="http";
                    ip="192.168.4.5";
                    directorio=nInstancia.Directorio2();
                    servicioWeb="Rastreabilidad.asmx";
                }
                else if(obj.getInt("Configuracion")==2){

                    ((RadioButton)findViewById(R.id.rdbPruebas)).setChecked(true);
                    protocolo="http";
                    ip="172.17.201.2:83";
                    directorio=nInstancia.Directorio2();
                    servicioWeb="Rastreabilidad.asmx";
                }
                else if(obj.getInt("Configuracion")==3){

                    ((RadioButton)findViewById(R.id.rdbOtro)).setChecked(true);
                    findViewById(R.id.laytextosConfiguracion).setVisibility(View.VISIBLE);
                }

                if(obj.getBoolean("PermitirScanner")){
                    ((RadioButton)findViewById(R.id.rdbsi)).setChecked(true);
                }else
                    ((RadioButton)findViewById(R.id.rdbno)).setChecked(true);

                if(obj.getString("camara").equals("1")){

                    camara="1";
                    ((RadioButton)findViewById(R.id.rdbFrontal)).setChecked(true);
                }

                if(obj.getString("camara").equals("2")){

                    camara="2";
                    ((RadioButton)findViewById(R.id.rdbTrasera)).setChecked(true);
                }



            }else{

                ((RadioButton)findViewById(R.id.rdbProduccion)).setChecked(true);
                protocolo="http";
                ip="192.168.4.5";
                directorio="ezi";
                servicioWeb="Rastreabilidad.asmx";
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private class CargarComboProceso extends AsyncTask<String[], Void, Void> {

        @Override
        protected Void doInBackground(String[]... params) {
            String[] arr = new String[2];
            arr = params[0];
            String url = arr[0].toString();
            final String datos = arr[1].toString();

            final ArrayList<combo> world = new ArrayList<combo>();
            final ArrayList<String> worldlist = new ArrayList<String>();


            JsonArrayRequest sr = new JsonArrayRequest(url + "?dato=[]&storeProcedure=" + datos , new Response.Listener<JSONArray>() {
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



                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {



                    if(progeso.isShowing()) {
                        progeso.dismiss();
                        click=false;
                        //   mThread.interrupt();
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
                            click=false;
                        }

                    }

                    cboPlanta.setAdapter(new ArrayAdapter<String>(getApplicationContext(), android.R.layout.simple_spinner_dropdown_item, worldlist));


                    if(inicio) {

                        if (progeso.isShowing()) {
                            progeso.dismiss();
                            click = false;
                        }

                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {

                    if(progeso.isShowing()) {
                        progeso.dismiss();
                        click=false;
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

    private void ConsultaEstacionRuta(String url,String arr,String storeProcedure){


        final ArrayList<combo>  world = new ArrayList<combo>();
        final ArrayList<String> worldlist = new ArrayList<String>();


        JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+arr+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                dtEstacionRuta=response;

                if(dtEstacionRuta != null) {

                    if (dtEstacionRuta.length() > 0) {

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



                    cboEstacionRuta.setAdapter(new ArrayAdapter<String>(getApplicationContext(), android.R.layout.simple_spinner_dropdown_item, worldlist));
                }
                    if (progeso.isShowing()) {
                        progeso.dismiss();
                        click=false;
                    }
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                if(progeso.isShowing()) {
                    progeso.dismiss();
                    click=false;
                }
            }
        });

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 2,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


        ServicioJSON.getInstance().addToRequestQueue(sr);
    }




    //endregion




}
