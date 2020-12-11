package com.example.eziprensas;

import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.SystemClock;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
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

public class RegistrarParo extends Entorno implements View.OnClickListener, Chronometer.OnChronometerTickListener, AdapterView.OnItemSelectedListener {

    //region Atributos

    private int idMotivoParo,index=0,idMotivo=0;
    private Chronometer cronometro;
    private LinearLayout layTiempo;
    private Spinner cboMotivoParo;

    @Override
    public void onChronometerTick(Chronometer chronometer) {

        long elapsedMillis = SystemClock.elapsedRealtime() - chronometer.getBase();

        //600000
        if(elapsedMillis > 600000){
            //txtEstatus.setText("Advertencia tiempo");
            //txtEstatus.setBackgroundColor(Color.rgb(230, 230, 0));
        }

        //900000
        if(elapsedMillis > 900000){
            // txtEstatus.setText("Tiempo terminado");
            // txtEstatus.setBackgroundColor(Color.rgb(255, 26, 26));
        }
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

        try {

            if (view != null) {
                ((TextView) view).setTextColor(Color.BLACK);
                ((TextView) view).setTextSize(12);
            }


            if(view != null && nInstancia.DsMotivosParo() != null && parent==cboMotivoParo){

                JSONObject obj = nInstancia.DsMotivosParo().getJSONObject(position);
                idMotivoParo = obj.getInt("id");

            }


        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {

    }

    private enum evento{
        iniciarParo,
        finalizarParo,
        confirmar
    }

    private evento op;


    // endregion

    //region Eventos


    @Override
    public void onBackPressed() {

    }

    @Override
    public void onDismiss(final DialogInterface dialog) {
        super.onDismiss(dialog);
        final Activity activity = MainActivity.getInstance();
        if (activity instanceof DialogInterface.OnDismissListener) {
            ((DialogInterface.OnDismissListener) activity).onDismiss(dialog);

            if(op == evento.iniciarParo){

                if(nInstancia.Exito()){

                    findViewById(R.id.btnIniciar).setVisibility(View.GONE);
                    findViewById(R.id.btnRegresar).setVisibility(View.GONE);
                    findViewById(R.id.btnFinalizar).setVisibility(View.VISIBLE);
                    layTiempo.setVisibility(View.VISIBLE);
                    cboMotivoParo.setEnabled(false);
                    popConfirmacionOperacion.dismiss();
                    cronometro.start();


                }else{

                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                }

            }
            else if(op == evento.finalizarParo){

                if(nInstancia.Exito()){

                    Intent pop;

                    if(pantallaParo == 0) {
                        pop = new Intent();
                        setResult(1, pop);
                        finish();
                    }

                    else{

                        switch (pantallaParo){

                            case 1:
                                pop = new Intent(RegistrarParo.this, Setup.class);
                            break;

                            case 2:
                                pop = new Intent(RegistrarParo.this, Corte.class);
                                break;

                            case 5:
                                pop = new Intent(RegistrarParo.this, PlanTrabajo.class);
                                break;

                                default: pop = new Intent(RegistrarParo.this, PlanTrabajo.class);
                                break;


                        }


                        pantallaParo=0;
                        idParo=0;

                        startActivity(pop);
                        finish();

                    }

                }

                else
                {
                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);

                }
            }

            else if(op==evento.confirmar){

                if(nInstancia.Exito()){

                    GuardaRegistroProduccion();

                }
            }

        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTitle(Entorno.title);
        setTheme(Entorno.theme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrar_paro);
        inicializarDatos();
    }

    public void onClick(View view) {

        if(view==findViewById(R.id.btnIniciar)){

            if(idMotivoParo > 0) {
                op = evento.iniciarParo;
                showpop("Estas seguro de iniciar un paro de producción, ¿Desea continuar?");
            }
            else
            Entorno.MostrarMensajeCorto(Entorno.Mensajes.get("MSGQUERY14"),this);

        }

        else if(view==findViewById(R.id.btnRegresar)){

            finish();

        }

        else if(view==findViewById(R.id.btnFinalizar)){

            GuardaRegistroFin();

        }

        if(view==btnSi){
            op=evento.confirmar;
            nInstancia.Exito(true);
            popConfirmacionOperacion.dismiss();
        }


        else if (view==btnNo){
            op=evento.confirmar;
            nInstancia.Exito(false);
            popConfirmacionOperacion.dismiss();
        }





    }

    //endregion

    //region Métodos y funciones

    private void GuardaRegistroProduccion(){



        nInstancia.Exito(false);
        pd = new ProgressDialog(this);
        pd.setMessage("Cargando ...");
        pd.setTitle("Guardando información");
        pd.setOnDismissListener(this);
        pd.setCancelable(false);

        pd.show();


        mThread = new Thread() {
            @Override
            public void run() {


                try{

                    op=evento.iniciarParo;
                    JSONArray param= new JSONArray();
                    JSONObject dato= new JSONObject();
                    dato.put("idPlanProduccion",nInstancia.IdPlanProducion());
                    dato.put("idEstacionRuta",nInstancia.IdEstacionRuta());
                    dato.put("secuenciaProduccion",nInstancia.SecuenciaPlan());
                    dato.put("idRegistroTurno",nInstancia.IdRegistroTurno());
                    dato.put("idRegistroProduccion",nInstancia.IdRegistroProduccion());
                    dato.put("idTipoRegistro",4);
                    dato.put("idUsuario",nInstancia.IdUsuario());
                    dato.put("tipoFecha","INICIO");
                    dato.put("idMotivoParo",idMotivoParo);
                    dato.put("pantalla",nInstancia.Pantalla());

                    //dato.put()

                    param.put(dato);

                    Registrar(nInstancia.Liga()+"ConsultaGenerica",param.toString(),"sptabletRegistrarParoProduccion");


                }catch (JSONException ex){
                    nInstancia.Message(ex.getMessage());
                    nInstancia.Exito(false);

                }
            }
        };

        mThread.start();


    }

    private void GuardaRegistroFin(){


        nInstancia.Exito(false);
        pd = new ProgressDialog(this);
        pd.setMessage("Cargando ...");
        pd.setTitle("Consultando información");
        pd.setOnDismissListener(this);
        pd.setCancelable(false);

        pd.show();


        mThread = new Thread() {
            @Override
            public void run() {


                try {
                    op = evento.finalizarParo;
                    JSONArray param = new JSONArray();
                    JSONObject dato = new JSONObject();
                    dato.put("idPlanProduccion", nInstancia.IdPlanProducion());
                    dato.put("idEstacionRuta", nInstancia.IdEstacionRuta());
                    dato.put("secuenciaProduccion", nInstancia.SecuenciaPlan());
                    dato.put("idRegistroTurno", nInstancia.IdRegistroTurno());
                    dato.put("idRegistroProduccion", nInstancia.IdRegistroProduccion());
                    dato.put("idTipoRegistro", 5);
                    dato.put("idUsuario", nInstancia.IdUsuario());
                    dato.put("tipoFecha", "FIN");
                    dato.put("idMotivoParo",idMotivoParo);
                    dato.put("pantalla",nInstancia.Pantalla());

                    param.put(dato);


                    Registrar(nInstancia.Liga() + "ConsultaGenerica", param.toString(), "sptabletRegistrarParoProduccion");
                }catch (JSONException ex){

                    nInstancia.Message(ex.getMessage());
                    nInstancia.Exito(false);

                }
            }
        };

        mThread.start();




    }

    private void inicializarDatos(){


        cronometro=findViewById(R.id.cronometro);
        cronometro.setOnChronometerTickListener(this);
        layTiempo=findViewById(R.id.layTiempo);
        cboMotivoParo=findViewById(R.id.spinParos);
        cboMotivoParo.setOnItemSelectedListener(this);
        findViewById(R.id.btnFinalizar).setVisibility(View.GONE);

        try {

        JSONArray param= new JSONArray();
        JSONObject obj= new JSONObject();
        param.put(obj);
        obj.put("idEstacionRuta",nInstancia.IdEstacionRuta());
        ConsultaMotivosParo(Entorno.getInstance().Liga() + "ConsultaGenerica", param.toString(), "sptabletConsultaMotivosParoRuta");

        } catch (JSONException e) {
        e.printStackTrace();
        }

    }

    public void ConsultaMotivosParo(final String url,final String param,final String storeProcedure){

        mThread = new Thread() {
            @Override
            public void run() {

                JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+param+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {

                        if(response.length() > 0) {
                            nInstancia.Exito(true);
                            nInstancia.DsMotivosParo(response);
                            CargarCombo(cboMotivoParo);
                        }
                        else {
                            nInstancia.Exito(false);
                            nInstancia.Message(Mensajes.get("MSGQUERY1"));

                        }

                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        nInstancia.DsParos(null);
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


                        Entorno.MostrarMensajeCorto(message,RegistrarParo.this);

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

    private void CargarCombo(Spinner cbo){


        ArrayList<String> worldlist = new ArrayList<String>();

        for (int i = 0; i < nInstancia.DsMotivosParo().length(); i++) {
            JSONObject jsonobject = null;
            try {


                jsonobject = nInstancia.DsMotivosParo().getJSONObject(i);
                worldlist.add(jsonobject.optString("nombre"));

                if(jsonobject.getString("id").equals(String.valueOf(idParo))){
                    idMotivo=idParo;
                    index=i;
                }

            } catch (JSONException e) {
                e.printStackTrace();
            }

        }


        cbo.setAdapter(new ArrayAdapter<String>(getApplicationContext(), android.R.layout.simple_spinner_dropdown_item, worldlist));

        if(idMotivo > 0) {

            cbo.setSelection(index);
            cbo.setEnabled(false);
            findViewById(R.id.btnIniciar).setVisibility(View.GONE);
            findViewById(R.id.btnRegresar).setVisibility(View.GONE);
            findViewById(R.id.btnFinalizar).setVisibility(View.VISIBLE);
        }

    }

    public void Paro(final String url,final String param,final String storeProcedure,final Context context){

        nInstancia.Exito(false);
        pd = new ProgressDialog(context);
        pd.setMessage("Cargando ...");
        pd.setTitle("Guardando información");
        pd.setOnDismissListener(this);
        pd.setCancelable(false);
        pd.show();

        mThread = new Thread() {
            @Override
            public void run() {

                JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+param+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {

                        if(response !=null) {

                            if(response.length() > 0) {

                                GuardaRegistroProduccion();

                            }

                            else{
                                nInstancia.Exito(false);
                                nInstancia.Message(Mensajes.get("MSGQUERY1"));

                                if(pd != null){
                                    if(pd.isShowing()){
                                        pd.dismiss();
                                    }
                                }
                            }

                        }

                        else{

                            nInstancia.Exito(false);
                            nInstancia.Message(Mensajes.get("MSGQUERY1"));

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


                        if(pd != null){
                            if(pd.isShowing()){
                                pd.dismiss();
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

        };
        mThread.start();



    }


    //endregion
}
