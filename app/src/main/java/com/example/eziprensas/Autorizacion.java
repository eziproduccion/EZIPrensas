package com.example.eziprensas;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import android.app.Activity;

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

public class Autorizacion extends Entorno {

    //region Atributos

    private String barcode,idProceso;
    private ProgressDialog pd;
    private Thread mThread;
    private int tipo,idPlanta,idProcesoConfig;
    private boolean cargarCamara,mostrarPantalla;
    private LinearLayout layBotones;

    private enum evento{
        consulta,
        consultaParametro
    }

    private evento op;

    //endregion

    //region Métodos y funciones

    public String remueveCaracter(String input,int numCaracter){
        return input.substring(numCaracter);
    }

    public void CargarConfiguracion(){

        try {String archivo;
            archivo=Entorno.LeerJson(Autorizacion.this,"configuracionPrensas.json");
            JSONObject obj;
            if(archivo != null){


                nInstancia.DtConfiguracion(new JSONArray(archivo));
                obj = nInstancia.DtConfiguracion().getJSONObject(0);
                idPlanta=obj.getInt("idPlanta");
                idProcesoConfig=obj.getInt("idProceso");


                if(obj.getBoolean("PermitirScanner")){
                    cargarCamara=true;
                }else
                    cargarCamara=false;


            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void CargarInformacion(){


        try {

            if(nInstancia.DtGafete().getJSONObject(0).getInt("exito")==1) {
                ((EditText) findViewById(R.id.txtUsuario)).setText(nInstancia.DtGafete().getJSONObject(0).getString("usuarioLogin"));
                ((EditText) findViewById(R.id.txtNombre)).setText(nInstancia.DtGafete().getJSONObject(0).getString("usuario"));
                ((EditText) findViewById(R.id.txtPlanta)).setText(nInstancia.DtGafete().getJSONObject(0).getString("planta"));
            }
            if(!mostrarPantalla){

                Intent intent=new Intent();
                setResult(1,intent);
                finish();
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }



    }

    private void ConsultarParametro(){
        try {

            int perfilEncontrado=0;

            JSONObject datos=nInstancia.RowEstatusProduccion();
            idProceso= datos.getString("idProceso");
            if(nInstancia.DsDatos() != null){

                for(int a=0;a<nInstancia.DsDatos().length();a++){

                    JSONObject obj=nInstancia.DsDatos().getJSONObject(a);

                    if(obj.getString("Parametro").equals(nInstancia.BuscarParametro()) && obj.getInt("idPlanta")==nInstancia.IdPlanta() &&
                            obj.getString("idProceso").equals(idProceso)
                    ) {
                        perfilEncontrado = obj.getInt("idUsuario");
                        nInstancia.IdUsuarioAutoriza(perfilEncontrado);
                    }

                }

            }


            if(!mostrarPantalla){

                Intent intent=new Intent();
                setResult(perfilEncontrado,intent);
                finish();
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }


    }

    private void ConsultarPerfil(){
        try {


            int perfilEncontrado=0;

            if(nInstancia.DtAutoriza() != null){

                for(int a=0;a<nInstancia.DtAutoriza().length();a++){

                    JSONObject obj=nInstancia.DtAutoriza().getJSONObject(a);

                    if(obj.getInt("idGroup")==nInstancia.Perfil())
                        perfilEncontrado=obj.getInt("idGroup");

                }

            }

            ((EditText) findViewById(R.id.txtUsuario)).setText(nInstancia.DtAutoriza().getJSONObject(0).getString("usuarioLogin"));
            ((EditText) findViewById(R.id.txtNombre)).setText(nInstancia.DtAutoriza().getJSONObject(0).getString("usuario"));
            ((EditText) findViewById(R.id.txtPlanta)).setText(nInstancia.DtAutoriza().getJSONObject(0).getString("planta"));

            if(!mostrarPantalla){

                Intent intent=new Intent();
                setResult(perfilEncontrado,intent);
                finish();
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }


    }

    private void Capturar(String barcode){

        final String[] args = barcode.split("\\|");

        if(args[0].equals("FE")){

            try{

                op=evento.consulta;
                JSONArray param = new JSONArray();
                JSONObject obj = new JSONObject();
                obj.put("idUsuario", args[1]);
                obj.put("clave", args[2]);
                obj.put("idProceso",idProcesoConfig);
                obj.put("idPlanta",idPlanta);
                obj.put("tipo",tipo);

                param.put(obj);

                ConsultaUsuario(nInstancia.Liga() + "ConsultaGenerica", param.toString(), "Produccion.spValidarUsuarioProduccion",Autorizacion.this);

            } catch (JSONException e)
            {
                Entorno.MostrarMensajeCorto(e.getMessage(),Autorizacion.this);
            }

        }

        else{

            Entorno.MostrarMensajeCorto(Entorno.Mensajes.get("MSGQUERY12"),Autorizacion.this);
        }

    }

    private void validar(String barcode){

        final String[] args = barcode.split("\\|");

        if(args[0].equals("FE")){

            try{

                op=evento.consulta;
                JSONArray param = new JSONArray();
                JSONObject obj = new JSONObject();
                obj.put("idUsuario", args[1]);
                obj.put("clave", args[2]);
                param.put(obj);


                Consulta(nInstancia.Liga() + "ConsultaGenerica", param.toString(), "sptabletConsultaPerfilUsuarioGafete",Autorizacion.this);

            } catch (JSONException e)
            {
                Entorno.MostrarMensajeCorto(e.getMessage(),Autorizacion.this);
            }

        }

        else{

            Entorno.MostrarMensajeCorto(Entorno.Mensajes.get("MSGQUERY12"),Autorizacion.this);
        }

    }

    private void procesoUsuario(String barcode){

        final String[] args = barcode.split("\\|");

        if(args[0].equals("FE")){

            try{

                op=evento.consultaParametro;
                JSONArray param = new JSONArray();
                JSONObject obj = new JSONObject();
                obj.put("idUsuario", args[1]);
                obj.put("clave", args[2]);
                param.put(obj);


                Consulta(nInstancia.Liga() + "ConsultaGenerica", param.toString(), "sptabletConsultaParametroUsuario",Autorizacion.this);

            } catch (JSONException e)
            {
                Entorno.MostrarMensajeCorto(e.getMessage(),Autorizacion.this);
            }

        }

        else{

            Entorno.MostrarMensajeCorto(Entorno.Mensajes.get("MSGQUERY12"),Autorizacion.this);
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


    //endregion

    //region Eventos

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        setTitle(Entorno.title);
        setTheme(Entorno.title);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_autorizacion);
        layBotones=findViewById(R.id.divButton);
        CargarConfiguracion();
        mostrarPantalla=getIntent().getExtras().getBoolean("mostrarPantalla");
        tipo=getIntent().getExtras().getInt("tipo");


        if(!mostrarPantalla){
            layBotones.setVisibility(View.GONE);
        }


        if(cargarCamara){

            Intent pop = new Intent(this, ScannerQR.class);
            startActivityForResult(pop,2);

        }
    }

    public void onClick(View view) {



    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent ev) {

        if(ev.getAction()== KeyEvent.ACTION_MULTIPLE) {

            barcode= ev.getCharacters();
            Capturar(barcode);

            return true;
        }

        return super.dispatchKeyEvent(ev);
    }

    @Override
    public void onDismiss(final DialogInterface dialog) {
        super.onDismiss(dialog);
        final Activity activity = MainActivity.getInstance();
        if (activity instanceof DialogInterface.OnDismissListener) {
            ((DialogInterface.OnDismissListener) activity).onDismiss(dialog);

            if(op == evento.consulta){

                if(!nInstancia.Exito()){
                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                }

                else
                {

                    if(nInstancia.TagButton().equals("btnGafete")) {
                        nInstancia.DtGafete(nInstancia.DsDatos());
                        CargarInformacion();
                    }


                    else if(nInstancia.TagButton().equals("validar")) {
                        nInstancia.DtAutoriza(nInstancia.DsDatos());
                        ConsultarPerfil();
                    }

                }


            }
            else if(op == evento.consultaParametro){

                if(!nInstancia.Exito()){
                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                }
                else{
                    ConsultarParametro();
                }
            }

        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);


        if(requestCode==2)
        {

            if(resultCode==1){

                if(nInstancia.TagButton().equals("btnGafete"))
                Capturar(nInstancia.FolioCaptura());

                else if(nInstancia.TagButton().equals("validar"))
                 validar(nInstancia.FolioCaptura());

                else if(nInstancia.TagButton().equals("ProcesoUsuario"))
                    procesoUsuario(nInstancia.FolioCaptura());

            }

            else{

                if(!mostrarPantalla){

                    Intent intent=new Intent();
                    setResult(0,intent);
                    finish();
                }

            }


        }
    }

    //endregion

}
