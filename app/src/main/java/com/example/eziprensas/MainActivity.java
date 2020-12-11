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
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.NumberPicker;
import android.widget.Space;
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

public class MainActivity extends Entorno implements View.OnClickListener, AdapterView.OnItemSelectedListener {

    //region Atributos

    private int idUsuario,idEstacionRuta;
    boolean click=false;
    private JSONArray aux= new JSONArray(),dtEstacionRuta;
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
    private Spinner cboEstacionRuta;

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
        cboEstacionRuta=findViewById(R.id.cboEstacionRuta);
        cboEstacionRuta.setOnItemSelectedListener(this);
        InicializarDatos();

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

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        try {

            if (view != null) {
                ((TextView) view).setTextColor(Color.BLACK);
                ((TextView) view).setTextSize(16);
            }

            if(view != null && parent==cboEstacionRuta && dtEstacionRuta != null){

                idEstacionRuta=dtEstacionRuta.getJSONObject(position).getInt("id");

                if(idEstacionRuta>0) {
                    JSONObject obj;
                    nInstancia.IdEstacionRuta(idEstacionRuta);
                    nInstancia.DtConfiguracion().getJSONObject(0).put("idEstacionRuta", idEstacionRuta);
                    Entorno.CreateJson(MainActivity.this,nInstancia.DtConfiguracion().toString(),"configuracionPrensas.json");

                }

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
          if (nInstancia.DtConfiguracion() != null) {

              if (nInstancia.DtConfiguracion().getJSONObject(0).getInt("idEstacionRuta") == 0) {
                  findViewById(R.id.layEstacionTrabajo).setVisibility(View.GONE);
              }else {

                  JSONArray aux = new JSONArray();
                  JSONObject obj = new JSONObject();
                  obj.put("idPlanta",  nInstancia.DtConfiguracion().getJSONObject(0).getInt("idPlanta"));
                  obj.put("idProceso",nInstancia.DtConfiguracion().getJSONObject(0).getInt("idProceso"));
                  aux.put(obj);

                  ConsultaEstacionRuta(nInstancia.Liga() + "ConsultaGenerica", aux.toString(),"sptabletConsultaEstacionRutaTrabajo");


              }
          }
          else{
              findViewById(R.id.layEstacionTrabajo).setVisibility(View.GONE);
          }
      }catch (JSONException ex){}

    }

    public void onClick(View view) {

        try {

            if(view==findViewById(R.id.btnInicioSeccion)) {


               if(txtUsuario.getText().toString().equals("") || txtpassword.getText().toString().equals("")){

                   Entorno.MostrarMensajeCorto("Debe de llenar usuario y contraseña para continuar",MainActivity.this);
               }

               else {


                   if(findViewById(R.id.layEstacionTrabajo).getVisibility()==View.VISIBLE) {
                       if(idEstacionRuta == 0){
                           Entorno.MostrarMensajeCorto("Debe seleccionar una estación de trabajo para continuar",MainActivity.this);
                           return;
                       }
                   }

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

               if(findViewById(R.id.layEstacionTrabajo).getVisibility()==View.VISIBLE) {
                   if(idEstacionRuta == 0){
                       Entorno.MostrarMensajeCorto("Debe seleccionar una estación de trabajo para continuar",MainActivity.this);
                       return;
                   }
               }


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

    private void ConsultaEstacionRuta(String url,String arr,String storeProcedure){


        final ArrayList<combo> world = new ArrayList<combo>();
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

                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {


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
