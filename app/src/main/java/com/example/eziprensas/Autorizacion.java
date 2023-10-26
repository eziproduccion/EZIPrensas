package com.example.eziprensas;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import android.app.Activity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class Autorizacion extends Entorno {

    //region Atributos

    private String barcode,idProceso;
    private ProgressDialog pd;
    private Thread mThread;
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
                obj.put("version",getString(R.string.app_version));
                param.put(obj);

                Consulta(nInstancia.Liga() + "ConsultaGenerica", param.toString(), "sptabletConsultaUsuarioGafete",Autorizacion.this);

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
