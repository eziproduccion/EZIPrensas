package com.example.eziprensas;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.InputFilter;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;


import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.example.eziprensas.controller.AutoUpDate;
import com.example.eziprensas.service.MainService;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


public class MainActivity extends Entorno implements View.OnClickListener {

    //region Atributos

    private int idUsuario,idEstacionRuta,idSupervisor=0,tipo;
    boolean click=false;
    private JSONArray aux= new JSONArray(),dtEstacionRuta;

    private EditText txtpassword;
    private Dialog popConfirmacionOperacion;
    private Button btnSi,btnNo;
    private TextInputEditText txtSupervisor,txtEstacion,txtUsuario,txtPassword;
    private TextInputLayout lblSupervisor,layEstacion,layUsuario,layPassword;
    private LinearLayout laySupervisor;

    FirebaseDatabase database;
    DatabaseReference myRef;

    private MainService service;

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
        laySupervisor=findViewById(R.id.laySupervisor);
        txtSupervisor=findViewById(R.id.txtSupervisor);
        lblSupervisor=findViewById(R.id.lblSupervisor);
        txtSupervisor.setOnClickListener(this);
        txtEstacion=findViewById(R.id.txtEstacion);
        layEstacion=findViewById(R.id.layEstacion);
        txtEstacion.setOnClickListener(this);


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
                            nInstancia.login(txtUsuario.getText().toString(),txtpassword.getText().toString());

                        }
                        else{
                            nInstancia.Usuario(nInstancia.DtGafete().getJSONObject(0).getString("usuarioLogin"));
                            nInstancia.Contraseña(nInstancia.DtGafete().getJSONObject(0).getString("Password"));
                            nInstancia.login(nInstancia.DtGafete().getJSONObject(0).getString("usuarioLogin"),nInstancia.DtGafete().getJSONObject(0).getString("Password"));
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

    @SuppressLint("SuspiciousIndentation")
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

        checkUpdates();

      try {
          if (nInstancia.DtConfiguracion() != null) {

              if (nInstancia.DtConfiguracion().getJSONObject(0).getInt("idEstacionRuta") == 0) {
                  findViewById(R.id.layEstacionTrabajo).setVisibility(View.GONE);
                  tipo=2;
              }

              else {
                  tipo = 1;
              }
          }
          else{
              tipo=2;
              findViewById(R.id.layEstacionTrabajo).setVisibility(View.GONE);
              String archivo = Entorno.LeerJson(MainActivity.this,"configuracionPrensas.json");
              if(archivo != null)
                  nInstancia.DtConfiguracion(new JSONArray(archivo));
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

                       tipo=1;

                       if(idEstacionRuta == 0){
                           Entorno.MostrarMensajeCorto("Debe seleccionar una estación de trabajo para continuar",MainActivity.this);
                           return;
                       }

                       if(idSupervisor== 0){
                           Entorno.MostrarMensajeCorto("Debe seleccionar el supervisor en turno",MainActivity.this);
                           return;
                       }
                   }

                   if (click == false) {

                       tipo=2;

                       click = true;
                       aux = new JSONArray();
                       JSONObject obj = new JSONObject();
                       obj.put("usuario", txtUsuario.getText().toString());
                       obj.put("pass", txtpassword.getText().toString());
                       obj.put("idProceso",nInstancia.DtConfiguracion().getJSONObject(0).getInt("idProceso"));
                       obj.put("idPlanta",nInstancia.DtConfiguracion().getJSONObject(0).getInt("idPlanta"));
                       obj.put("tipo", tipo);

                       aux.put(obj);
                       op = evento.iniciarSession;

                       Iniciar(this, Entorno.getInstance().Liga() + "ConsultaGenerica", aux.toString(), "Produccion.spValidarUsuarioProduccion");

                   }
               }

            }

            else if(view==findViewById(R.id.btnAutorizar)) {

               if(findViewById(R.id.layEstacionTrabajo).getVisibility()==View.VISIBLE) {

                   if(idEstacionRuta == 0){
                       Entorno.MostrarMensajeCorto("Debe seleccionar una estación de trabajo para continuar",MainActivity.this);
                       return;
                   }

                   if(idSupervisor== 0){
                       Entorno.MostrarMensajeCorto("Debe seleccionar el supervisor en turno",MainActivity.this);
                       return;
                   }

               }


                Entorno.getInstance();
                op=evento.gafete;
                nInstancia.TagButton("btnGafete");
                if(click==false) {
                    click = true;
                    Intent i = new Intent(this, Autorizacion.class);
                    i.putExtra("tipo", tipo);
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

                    aux.put(obj);

                    ConsultaPerfil(nInstancia.Liga() + "ConsultaGenerica", aux.toString(),"sptabletConsultaPerfilUsuario",MainActivity.this);
                }
                catch (JSONException ex){}

            }

            else if(view==btnNo){

                click=false;
                popConfirmacionOperacion.dismiss();

            }

            else if(view==txtEstacion){

                JSONArray aux = new JSONArray();
                JSONObject obj = new JSONObject();
                obj.put("idPlanta",  nInstancia.DtConfiguracion().getJSONObject(0).getInt("idPlanta"));
                obj.put("idProceso",nInstancia.DtConfiguracion().getJSONObject(0).getInt("idProceso"));
                aux.put(obj);

                ConsultaEstacionRuta(nInstancia.Liga() + "ConsultaGenerica", aux.toString(),"sptabletConsultaEstacionRutaTrabajo");

            }

            else if(view==txtSupervisor){

                JSONArray aux = new JSONArray();
                JSONObject obj = new JSONObject();
                obj.put("idEstacionRuta", idEstacionRuta);
                aux.put(obj);

                ConsultaSupervisor(nInstancia.Liga() + "ConsultaGenerica", aux.toString(),"Produccion.spConsultaSupervisor");

            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

    private void ConsultaEstacionRuta(String url,String arr,String storeProcedure){

        JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+arr+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                dtEstacionRuta=response;
                showList(response,txtEstacion,1);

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

    private void ConsultaSupervisor(String url,String arr,String storeProcedure){

        JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+arr+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                showList(response,txtSupervisor,2);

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

    private void showList(JSONArray JsonList, final TextInputEditText txt, final int opcion){
        try{

            final CharSequence[] opciones = new CharSequence[JsonList.length()];
            final String []nums = new String [JsonList.length()];
            for (int i=0;i<JsonList.length();i++) {
                nums[i] = (JsonList.getJSONObject(i).getString("id"));
                opciones[i]= (JsonList.getJSONObject(i).getString("nombre"));

            }
            final AlertDialog.Builder builder=new AlertDialog.Builder(this);
            builder.setTitle("- Elige una Opción -");
            builder.setItems(opciones, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int position) {

                    txt.setText(opciones[position].toString());


                    switch (opcion){

                        case 1:
                            idEstacionRuta= Integer.parseInt(nums[position]);
                            lblSupervisor.setError("");
                            laySupervisor.setVisibility(View.VISIBLE);

                            try {
                                nInstancia.IdEstacionRuta(idEstacionRuta);
                                nInstancia.DtConfiguracion().getJSONObject(0).put("idEstacionRuta", idEstacionRuta);
                                Entorno.CreateJson(MainActivity.this,nInstancia.DtConfiguracion().toString(),"configuracionPrensas.json");
                            }catch (JSONException ex){}

                            break;

                        case 2:

                            idSupervisor= Integer.parseInt(nums[position]);
                            nInstancia.IdSupervisor(idSupervisor);
                            lblSupervisor.setError("");
                            break;

                    }


                }
            });
            builder.show();
        }catch (JSONException e){
            Toast.makeText(this,"Mostrar Erros",Toast.LENGTH_LONG).show();
            Log.e("ERROR","tryCatch show Dialog Catalogos");
        }
    }

    private void checkUpdates(){
        database = FirebaseDatabase.getInstance("https://ezimetales.firebaseio.com/");
        myRef = database.getReference("Produccion");
        myRef.addValueEventListener(new ValueEventListener() {
            @Override
            public boolean equals(@Nullable Object obj) {
                //Toast.makeText(getApplicationContext()," ¡FIREBASE! -> VERSION CHANGE", Toast.LENGTH_LONG).show();
                return super.equals(obj);
            }

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                try {
                    if(snapshot.exists()){

                        String  version = snapshot.child("appVer").getValue().toString();
                        String url =  snapshot.child("app").getValue().toString();

                        if(!version.equals(BuildConfig.VERSION_NAME)){
                            Intent intent = new Intent(MainActivity.this, AutoUpDate.class);
                            intent.putExtra("vActual",version);
                            intent.putExtra("url",url);
                            startActivity(intent);
                        }

                    }
                }catch (Exception e){
                    Toast.makeText(getApplicationContext()," ¡FIREBASE! "+e.getMessage(), Toast.LENGTH_LONG).show();
                }

            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getApplicationContext(),"ERROR \n¡URGENTE! Comunica al Dpto. de Datos \n- FIREBASE -", Toast.LENGTH_LONG).show();
            }
        });

    }

    //endregion

}
