package com.example.eziprensas;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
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
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ayudante extends Entorno {


    //region Atributos

    private TextView lblTitulo;
    private int idProceso,idPlanta;
    private TextInputEditText txtAyudante1,txtAyudante2,txtAyudante3,txtAyudante4;
    private int contadorUsuarios=0;
    private LinearLayout layAyudante2,layAyudante3,layAyudante4;

    private enum evento{

        Gafete,
        iniciarSetup,
        confirmacion


    }
    private ayudante.evento op;

    //endregion



    //region Metodos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTitle(Entorno.title);
        setTheme(Entorno.theme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ayudante);
        lblTitulo=findViewById(R.id.lbltitulo);
        lblTitulo.setBackgroundResource(R.color.green);
        txtAyudante1=findViewById(R.id.txtOperador1);
        txtAyudante2=findViewById(R.id.txtOperador2);
        txtAyudante3=findViewById(R.id.txtOperador3);
        txtAyudante4=findViewById(R.id.txtOperador4);
        nInstancia.IdAyudante1(nInstancia.IdUsuario());
        layAyudante2=findViewById(R.id.layOperador2);
        layAyudante3=findViewById(R.id.layOperador3);
        layAyudante4=findViewById(R.id.layOperador4);
        txtAyudante1.setText(nInstancia.NombreUsuario());
        contadorUsuarios=1;

        try {
            idProceso=nInstancia.DtConfiguracion().getJSONObject(0).getInt("idProceso");
            idPlanta=nInstancia.DtConfiguracion().getJSONObject(0).getInt("idPlanta");
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    public void onClick(View view) {

        if(view==findViewById(R.id.btnQR)) {

            if(contadorUsuarios < nInstancia.NumAyudante()){
              op= evento.Gafete;
              Intent pop = new Intent(this, ScannerQR.class);
               startActivityForResult(pop, 2);
            }
            else {
                Entorno.MostrarMensajeCorto("Ya se alcanzo el limite de operdores",ayudante.this);
            }
        }

        else if(view==findViewById(R.id.btnEliminarAyudante1)) {

            nInstancia.IdAyudante2(0);
            layAyudante2.setVisibility(View.GONE);
            txtAyudante2.setText("");    
            contadorUsuarios=contadorUsuarios - 1;
        }

        else if(view==findViewById(R.id.btnEliminarAyudante2)) {


            nInstancia.IdAyudante3(0);
            layAyudante3.setVisibility(View.GONE);
            txtAyudante3.setText("");
            contadorUsuarios=contadorUsuarios -1;

        }

        else if(view==findViewById(R.id.btnEliminarAyudante3)) {

            nInstancia.IdAyudante4(0);
            layAyudante4.setVisibility(View.GONE);
            txtAyudante4.setText("");
            contadorUsuarios=contadorUsuarios -1;
        }

        else if (view == findViewById(R.id.btnContinuar)) {

            op = evento.confirmacion;
            showpop("Estas seguro que deseas avanzar al SETUP, ¿Desea continuar?");

        }

        else  if(view==btnSi){

            nInstancia.Exito(true);
            popConfirmacionOperacion.dismiss();

        }

        else if (view==btnNo){
            nInstancia.Exito(false);
            popConfirmacionOperacion.dismiss();
        }


    }

    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

            if (requestCode == 2) {
                if (resultCode == 1) {
                    Capturar(nInstancia.FolioCaptura());
                }
            }

    }
    private void Capturar(String barcode){

        final String[] args = barcode.split("\\|");

        if(args[0].equals("FE")){

            try{

                op=evento.Gafete;
                JSONArray param = new JSONArray();
                JSONObject obj = new JSONObject();
                obj.put("idUsuario", args[1]);
                obj.put("clave", args[2]);
                obj.put("idProceso",idProceso);
                obj.put("idPlanta",idPlanta);
                obj.put("tipo",3);
                param.put(obj);

                ConsultaUsuario(nInstancia.Liga() + "ConsultaGenerica", param.toString(), "Produccion.spValidarUsuarioProduccion",ayudante.this);

            } catch (JSONException e)
            {
                Entorno.MostrarMensajeCorto(e.getMessage(),ayudante.this);
            }

        }

        else{

            Entorno.MostrarMensajeCorto(Entorno.Mensajes.get("MSGQUERY12"),ayudante.this);
        }

    }

    public void ConsultaUsuario(final String url,final String param,final String storeProcedure,final Context context){


        pd = new ProgressDialog(context);
        pd.setMessage("Cargando ...");
        pd.setTitle("Consultando información");
        pd.setOnDismissListener(this);
        pd.setCancelable(false);

        pd.show();

        JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+param+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                if(response !=null) {

                    try {
                        if(response.getJSONObject(0).getInt("exito")==1) {

                            nInstancia.DsDatos(response);
                            nInstancia.Exito(true);

                        }
                        else{
                            nInstancia.Exito(false);
                            nInstancia.Message(response.getJSONObject(0).getString("mensaje"));
                            nInstancia.DsDatos(null);
                        }
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }

                }else{

                    nInstancia.Exito(false);
                    nInstancia.DsDatos(null);
                    nInstancia.Message(Mensajes.get("MSGQUERY1"));
                }

                if(pd != null){
                    if(pd.isShowing()){
                        pd.dismiss();
                    }
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                nInstancia.Message("Conexión débil o sin acceso a internet!");
                nInstancia.DsDatos(null);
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

            }
        }){
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 10,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


        ServicioJSON.getInstance().addToRequestQueue(sr);

    }


    private void GuardaRegistroFin(){

        nInstancia.Exito(false);
        pd = new ProgressDialog(this);
        pd.setMessage("Cargando ...");
        pd.setTitle("Consultando información");
        pd.setOnDismissListener(this);
        pd.setCancelable(false);

        pd.show();

        try {


            op = ayudante.evento.iniciarSetup;
            JSONArray param = new JSONArray();
            JSONObject dato = new JSONObject();
            dato.put("idPlanProduccion", nInstancia.IdPlanProducion());
            dato.put("idEstacionRuta", nInstancia.IdEstacionRuta());
            dato.put("secuenciaProduccion", nInstancia.SecuenciaPlan());
            dato.put("idRegistroTurno", nInstancia.IdRegistroTurno());
            dato.put("idRegistroProduccion", nInstancia.IdRegistroProduccion());
            dato.put("idTipoRegistro", 5);
            dato.put("idUsuario", nInstancia.IdUsuario());
            dato.put("idAyudante2",nInstancia.IdAyudante2());
            dato.put("idAyudante3",nInstancia.IdAyudante3());
            dato.put("idAyudante4",nInstancia.IdAyudante4());
            dato.put("tipoFecha", "FIN");
            param.put(dato);

            Registrar(nInstancia.Liga() + "ConsultaGenerica", param.toString(), "sptabletRegistrarProduccion");

        }catch (JSONException ex){

            if(pd != null){
                if(pd.isShowing()){
                    pd.dismiss();
                }
            }

            nInstancia.Message(ex.getMessage());
            nInstancia.Exito(false);

        }

    }

    @SuppressLint("SuspiciousIndentation")
    @Override
    public void onDismiss(final DialogInterface dialog) {
        super.onDismiss(dialog);
        final Activity activity = MainActivity.getInstance();
        if (activity instanceof DialogInterface.OnDismissListener) {
            ((DialogInterface.OnDismissListener) activity).onDismiss(dialog);

            if(op== ayudante.evento.iniciarSetup){

                if(!nInstancia.Exito()){

                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                }

                else
                {
                    finish();
                    Intent pop = new Intent(ayudante.this, Setup.class);
                    startActivity(pop);
                }


            }

            else if (op==evento.Gafete) {

                CargaOperadores();

            }

            else if (op==evento.confirmacion) {

                if(nInstancia.Exito()) {
                    GuardaRegistroFin();
                }
            }


        }
    }

    private void CargaOperadores(){

        try {

            boolean encontrar = false;
            int idUsuario = 0;
            String nombre;

            if (nInstancia.DsDatos() != null) {

                JSONObject obj = nInstancia.DsDatos().getJSONObject(0);

                if (obj.getInt("exito") == 1) {

                    idUsuario = obj.getInt("idUsuario");
                    nombre = obj.getString("usuario");



                    if (layAyudante2.getVisibility() == View.GONE) {

                        if (idUsuario != nInstancia.IdAyudante1() && idUsuario != nInstancia.IdAyudante3() && idUsuario != nInstancia.IdAyudante4()) {
                            nInstancia.IdAyudante2(idUsuario);
                            layAyudante2.setVisibility(View.VISIBLE);
                            txtAyudante2.setText(nombre);
                            contadorUsuarios=contadorUsuarios + 1;
                            encontrar = true;
                        }

                    } else if (layAyudante3.getVisibility() == View.GONE) {

                        if (idUsuario != nInstancia.IdAyudante1() && idUsuario != nInstancia.IdAyudante2() && idUsuario != nInstancia.IdAyudante4()) {
                            nInstancia.IdAyudante3(idUsuario);
                            layAyudante3.setVisibility(View.VISIBLE);
                            txtAyudante3.setText(nombre);
                            contadorUsuarios=contadorUsuarios + 1;
                            encontrar = true;
                        }

                    } else if (layAyudante4.getVisibility() == View.GONE) {

                        if (idUsuario != nInstancia.IdAyudante1() && idUsuario != nInstancia.IdAyudante2() && idUsuario != nInstancia.IdAyudante3()) {
                            nInstancia.IdAyudante4(idUsuario);
                            layAyudante4.setVisibility(View.VISIBLE);
                            txtAyudante4.setText(nombre);
                            contadorUsuarios=contadorUsuarios + 1;
                            encontrar = true;
                        }

                    } else {

                        Entorno.MostrarMensajeCorto("Ya se escanearon el maximo de ayudantes", ayudante.this);
                        encontrar = true;

                    }

                    if (encontrar == false)
                        Entorno.MostrarMensajeCorto("El gafete ya se escaneo", ayudante.this);


                } else {

                    Entorno.MostrarMensajeCorto("El gafete que se escaneo, no tiene perfil de operador de doblez", ayudante.this);

                }
            }else
                Entorno.MostrarMensajeCorto(nInstancia.Message(), ayudante.this);

            } catch(JSONException e){
                throw new RuntimeException(e);
            }





    }

    @Override
    public void onBackPressed() {

    }



    //endregion
}