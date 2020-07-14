package com.example.eziprensas;

import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.NumberPicker;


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

public class MainActivity extends Entorno implements View.OnClickListener  {

    //region Atributos

    private int idUsuario;
    boolean click=false;
    private JSONArray aux= new JSONArray();
    private EditText txtUsuario ;
    private EditText txtpassword;
    private Dialog popConfirmacionOperacion;
    private Button btnSi,btnNo;
    private enum evento{
          iniciarSession,
          gafete,
          configurarServer
    }
    private evento op;

    //endregion

    //region Eventos

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        Entorno.getInstance();
        nInstancia.CargarConfiguracionLogin(this);
        setTitle(title);
        setTheme(theme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        popConfirmacionOperacion = new Dialog(this);
        txtpassword = findViewById(R.id.txtContraseña);
        txtUsuario = findViewById(R.id.txtUsuario);


    }

    @Override
    public void onDismiss(final DialogInterface dialog) {
        super.onDismiss(dialog);
        final Activity activity = MainActivity.getInstance();
        if (activity instanceof DialogInterface.OnDismissListener) {
            ((DialogInterface.OnDismissListener) activity).onDismiss(dialog);

            if(op == evento.iniciarSession){

                if(!nInstancia.Exito()){

                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                    click=false;
                }

                else
                {
                    try{

                        JSONObject obj= nInstancia.DsDatos().getJSONObject(0);

                        nInstancia.IdRegistroTurno(obj.getInt("idRegistroTurno"));

                        if( nInstancia.DtGafete() == null) {
                            nInstancia.Usuario(txtUsuario.getText().toString());
                            nInstancia.Contraseña(txtpassword.getText().toString());
                        }
                        else{
                            nInstancia.Usuario(nInstancia.DtGafete().getJSONObject(0).getString("usuarioLogin"));
                            nInstancia.Contraseña(nInstancia.DtGafete().getJSONObject(0).getString("Password"));
                        }

                        if(nInstancia.DtConfiguracion() == null) {
                            Intent i = new Intent(MainActivity.this, principal.class);
                            startActivity(i);
                            click=false;
                        }

                        else
                        {
                            if(nInstancia.DtConfiguracion().getJSONObject(0).getInt("idEstacionRuta")>0)
                            {

                                vista=1;
                                nInstancia.IdEstacionRuta(nInstancia.DtConfiguracion().getJSONObject(0).getInt("idEstacionRuta"));
                                nInstancia.IdPlanProducion(obj.getInt("idPlanProduccion"));
                                nInstancia.IdMaterial(obj.getInt("idMaterial"));
                                nInstancia.SecuenciaPlan(obj.getInt("secuenciaProduccion"));
                                nInstancia.IdRegistroProduccion(obj.getInt("idRegistroProduccion"));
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

                                nInstancia.RowEstatusProduccion(obj);
                                Intent pop;

                                Entorno.idTipoRegistroPendiente=obj.getInt("idTipoRegistro");

                                switch (obj.getInt("idTipoRegistro")){
                                    case 1:
                                        pop = new Intent(MainActivity.this, Setup.class);
                                        break;
                                    case 2:
                                        pop = new Intent(MainActivity.this, Corte.class);
                                        break;
                                    case 3:
                                        pop = new Intent(MainActivity.this, pantallaCalidad.class);
                                        break;
                                    case 4:
                                        pop = new Intent(MainActivity.this, RegistrarParo.class);
                                        break;
                                    default:
                                            pop = new Intent(MainActivity.this, PlanTrabajo.class);
                                        break;

                                }

                                startActivity(pop);
                                click=false;
                            }

                            else{

                                vista=2;
                                Intent i = new Intent(MainActivity.this, principal.class);
                                startActivity(i);
                                click=false;
                            }

                        }
                    }catch (JSONException ex){
                        click=false;
                        Entorno.MostrarMensajeCorto(ex.getMessage(),this);
                    }



                }


            }
            else if(op == evento.configurarServer){

                if(!nInstancia.Exito()){
                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                    click=false;
                }

                else
                {

                    Intent pop = new Intent(MainActivity.this, configurarserver.class);
                    startActivity(pop);
                    click=false;

                }
            }

        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(requestCode==2)
        {

            if(resultCode==1) {


                if(op==evento.gafete){

                    if(nInstancia.DtGafete() != null) {

                        try {

                        if(nInstancia.DtGafete().getJSONObject(0).getInt("exito")==1) {
                            aux = new JSONArray();
                            JSONObject obj = new JSONObject();

                            obj.put("usuario", nInstancia.DtGafete().getJSONObject(0).getString("usuarioLogin"));
                            obj.put("pass", nInstancia.DtGafete().getJSONObject(0).getString("Password"));

                            obj.put("version", getString(R.string.app_version));
                            aux.put(obj);
                            op = evento.iniciarSession;

                            Iniciar(this, Entorno.getInstance().Liga() + "ConsultaGenerica", aux.toString(), "sptabletConsultaUsuarios");
                        }


                        else if(nInstancia.DtGafete().getJSONObject(0).getInt("exito")==0){
                            Entorno.MostrarMensajeCorto(Entorno.Mensajes.get("MSGQUERY16"), MainActivity.this);
                            click=false;
                        }

                        else if(nInstancia.DtGafete().getJSONObject(0).getInt("exito") < 0){
                            Entorno.MostrarMensajeCorto(nInstancia.DtGafete().getJSONObject(0).getString("mensaje"), MainActivity.this);
                            click=false;
                        }


                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }else
                    click=false;

                }


            }else
                click=false;


        }
    }

    //endregion

    //region Métodos

    private void showpop(){

        popConfirmacionOperacion.setContentView(R.layout.popconfiguracion);
        popConfirmacionOperacion.setCanceledOnTouchOutside(false);
        popConfirmacionOperacion.setCancelable(false);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        btnSi=popConfirmacionOperacion.findViewById(R.id.btnsi);
        btnSi.setOnClickListener(this);
        btnNo=popConfirmacionOperacion.findViewById(R.id.btnno);
        btnNo.setOnClickListener(this);
        int maxLength = 9;
        InputFilter[] fArray = new InputFilter[1];
        fArray[0] = new InputFilter.LengthFilter(maxLength);


        lp.copyFrom(popConfirmacionOperacion.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        popConfirmacionOperacion.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popConfirmacionOperacion.show();
        click=false;
        popConfirmacionOperacion.getWindow().setAttributes(lp);

    }

    public void InicializarDatos(){
        try {
            if(nInstancia.DsDatos()!= null) {

                JSONObject obj = nInstancia.DsDatos().getJSONObject(0);
                idUsuario = obj.getInt("idUsuario");
                if (idUsuario > 0) {


                    op=evento.iniciarSession;
                    nInstancia.IdUsuario(idUsuario);
                    nInstancia.IdPlanta(obj.getInt("idPlanta"));
                    nInstancia.Usuario(obj.getString("usuario"));
                    nInstancia.Planta(obj.getString("planta"));


                    JSONArray param= new JSONArray();
                    JSONObject dato= new JSONObject();
                    dato.put("parametro",5033);
                    param.put(dato);

                    Consulta(nInstancia.Liga()+"ConsultaGenerica", param.toString(),"sptabletConsultaParameterValue",MainActivity.this);


                }
                else {

                    nInstancia.MostrarMensajeCorto(Entorno.Mensajes.get("MSGSAVE1"),getApplicationContext());
                    click=false;
                    if(pd.isShowing()) {
                        pd.dismiss();
                        //   mThread.interrupt();
                    }

                }

            }else
            {
                if(nInstancia.Message() != null){
                    nInstancia.MostrarMensajeCorto(nInstancia.Message(),getApplicationContext());
                }

                click=false;

                if(pd.isShowing()) {
                    pd.dismiss();
                    //   mThread.interrupt();
                }

            }


        } catch (JSONException e) {
            e.printStackTrace();

            if(pd != null) {
                if (pd.isShowing()) {
                    pd.dismiss();
                    //   mThread.interrupt();
                }
            }
            click=false;
        }


    }

    public void onClick(View view) {

        try {

            if(view==findViewById(R.id.btnInicioSeccion)) {

               if(txtUsuario.getText().toString().equals("") || txtpassword.getText().toString().equals("")){


               }

               else {

                   if (click == false) {

                       click = true;
                       aux = new JSONArray();
                       JSONObject obj = new JSONObject();
                       obj.put("usuario", txtUsuario.getText().toString());
                       obj.put("pass", txtpassword.getText().toString());
                       obj.put("version", getString(R.string.app_version));
                       aux.put(obj);
                       op = evento.iniciarSession;

                       Iniciar(this, Entorno.getInstance().Liga() + "ConsultaGenerica", aux.toString(), "sptabletConsultaUsuarios");

                   }
               }

            }

            else if(view==findViewById(R.id.btnAutorizar)) {

                Entorno.getInstance();
                op=evento.gafete;
                nInstancia.TagButton("btnGafete");
                if(click==false) {
                    click = true;
                    Intent i = new Intent(this, Autorizacion.class);
                    i.putExtra("mostrarPantalla", false);
                    startActivityForResult(i, 2);
                }
            }

            else if(view==findViewById(R.id.btnConf)){

                Entorno.getInstance();
                String archivo;
                archivo=Entorno.LeerJson(MainActivity.this,"configuracionPrensas.json");

                if(archivo != null) {
                    if(!archivo.isEmpty()) {
                        if (!click) {
                            click = true;
                            showpop();
                        }
                    }

                    else{
                        popConfirmacionOperacion.dismiss();
                        Intent pop = new Intent(MainActivity.this, configurarserver.class);
                        startActivity(pop);
                    }
                }
                else
                {
                    popConfirmacionOperacion.dismiss();
                    Intent pop = new Intent(MainActivity.this, configurarserver.class);
                    startActivity(pop);
                }
            }

            else if(view==btnSi){

                try {
                    Entorno.getInstance();
                    op=evento.configurarServer;
                    aux = new JSONArray();
                    JSONObject obj = new JSONObject();
                    obj.put("usuario", ((EditText)popConfirmacionOperacion.findViewById(R.id.txtUsuario)).getText().toString() );
                    obj.put("pass", ((EditText)popConfirmacionOperacion.findViewById(R.id.txtContraseña)).getText().toString());
                    obj.put("version", getString(R.string.app_version));
                    aux.put(obj);

                    ConsultaPerfil(nInstancia.Liga() + "ConsultaGenerica", aux.toString(),"sptabletConsultaPerfilUsuario",MainActivity.this);
                }
                catch (JSONException ex){}

            }

            else if(view==btnNo){

                click=false;
                popConfirmacionOperacion.dismiss();

            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

    }


    //endregion

}
