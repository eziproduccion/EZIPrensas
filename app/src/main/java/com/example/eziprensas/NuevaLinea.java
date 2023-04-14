package com.example.eziprensas;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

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
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class NuevaLinea extends Entorno  {

    private TextInputEditText txtNumeroParte;
    private ListView listaMaterial;
    private ProgressDialog progreso;
    private int idMaterial=0;
    private enum evento{

        ConsultaPlanTrabajo,
        iniciarSetup,
        cerrarSession,
        finTurno,
        confirmacion,
        Regresar,
        Autorizacion,
        validarPlan,
        BuscarNumero,


    }
    private NuevaLinea.evento op;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nueva_linea);
        txtNumeroParte=findViewById(R.id.txtMaterial);
        listaMaterial=findViewById(R.id.lstMaterial);
        listaMaterial.setVisibility(View.GONE);
    }


    public void onClick(View view) {

        if(view==findViewById(R.id.btnBuscar)){
            String valor=txtNumeroParte.getText().toString();
           if(!valor.equals("")){
                BuscarNumeroParte(valor);
           }else
               nInstancia.Message("Favor de ingresar numero de parte");

        }

    }



    private void BuscarNumeroParte(String valor){

        try{

            progreso = new ProgressDialog(this);
            progreso.setMessage("Cargando ...");
            progreso.setTitle("Buscando numero de parte");
            progreso.setOnDismissListener(this);
            progreso.setCancelable(false);
            progreso.show();

            op=evento.BuscarNumero;
            JSONArray datos=new JSONArray();
            JSONObject obj= new JSONObject();
            obj.put("numeroParte",valor);
            obj.put("idProceso",nInstancia.DtConfiguracion().getJSONObject(0).getInt("idProceso"));
            obj.put("idUsuario",nInstancia.IdUsuario());
            obj.put("idPlanta",nInstancia.IdPlanta());
            datos.put(obj);

            ConsultaNumeroMaterial(nInstancia.Liga()+"ConsultaGenerica",datos.toString(),"Produccion.spConsultaMaterialPlan");

        }catch (JSONException ex){

            nInstancia.Message(ex.getMessage());
            nInstancia.Exito(false);
            if(progreso != null){
                if(progreso.isShowing()){
                    progreso.dismiss();
                }
            }
        }


    }

    @Override
    public void onDismiss(final DialogInterface dialog) {
        super.onDismiss(dialog);
        final Activity activity = MainActivity.getInstance();
        if (activity instanceof DialogInterface.OnDismissListener) {
            ((DialogInterface.OnDismissListener) activity).onDismiss(dialog);

            if(op == evento.BuscarNumero){

                if(!nInstancia.Exito()){

                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                }

            }



        }
    }



    private void ConsultaNumeroMaterial(final String url,final String param,final String storeProcedure){

        JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+param+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                if(response !=null) {

                    nInstancia.Exito(true);
                    JSONArray dtMaterial=response;
                    ArrayList<DataModel> dataModels=new ArrayList<>();
                    CustomAdapter adapter = null;

                        if (dtMaterial.length() > 0) {

                            listaMaterial.setVisibility(View.VISIBLE);

                            for (int i = 0; i < response.length(); i++) {
                                JSONObject jsonobject = null;
                                try {
                                    jsonobject = response.getJSONObject(i);
                                    dataModels.add(new DataModel(jsonobject.getInt("idMaterial"),jsonobject.getString("numeroParte")));
                                    adapter= new CustomAdapter(dataModels,getApplicationContext());

                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }

                            listaMaterial.setAdapter(adapter);
                            listaMaterial.setOnItemClickListener((parent, view, position, id) -> {
                                DataModel dataModel= dataModels.get(position);
                                txtNumeroParte.setText(dataModel.getNombre());
                                idMaterial=dataModel.getId();
                                listaMaterial.setVisibility(View.GONE);
                            });




                    }
                    else{

                        nInstancia.Exito(false);
                        nInstancia.Message(Mensajes.get("MSGQUERY1"));
                    }

                }else{

                    nInstancia.Exito(false);
                    nInstancia.Message(Mensajes.get("MSGQUERY1"));
                }

                if(progreso != null){
                    if(progreso.isShowing()){
                        progreso.dismiss();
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


                if(progreso != null){
                    if(progreso.isShowing()){
                        progreso.dismiss();
                    }
                }
                nInstancia.Exito(false);

            }
        }){
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 10,
                0,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        ServicioJSON.getInstance().addToRequestQueue(sr);
    }

}