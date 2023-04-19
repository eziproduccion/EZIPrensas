package com.example.eziprensas;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.LinearLayout;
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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class PlanTrabajo extends Entorno implements View.OnFocusChangeListener, Chronometer.OnChronometerTickListener {

    //region Atributos
    private  TextView lblTitulo;
    private int index,primerRegistro;
    private Chronometer cronometro;
    private boolean selecionado,permitirSeleccion=true;
    private TableLayout tblResultados;
    private JSONArray dtPlanTrabajo,dtRegistroProduccion;
    private EditText txtOperador,txtEstacion,txtPlan,txtReal;

    @Override
    public void onChronometerTick(Chronometer chronometer) {
        try {


            if (dtPlanTrabajo != null) {
                String StringFecha = dtPlanTrabajo.getJSONObject(0).getString("FechaFin");
                //Date mydate =Calendar.getInstance().getTime();

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date fecha = sdf.parse(StringFecha);


                long milliseconds1 = System.currentTimeMillis();
                long milliseconds2 = fecha.getTime();
                long diff = milliseconds2 - milliseconds1;
                long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
                if (diff < 0)
                    lblTitulo.setBackgroundResource(R.color.rojo);
                else if (minutes <= 20)
                    lblTitulo.setBackgroundResource(R.color.amarillo);

            }

            } catch(JSONException e){
                e.printStackTrace();
            } catch(ParseException e){
                e.printStackTrace();
            }

    }

    private enum evento{

        ConsultaPlanTrabajo,
        iniciarSetup,
        cerrarSession,
        finTurno,
        confirmacion,
        Regresar,
        Autorizacion,
        validarPlan


    }
    private evento op;

    //endregion

    //region Metodos y funciones

    private void CargaDatos(){

        try{

            JSONObject obj= dtPlanTrabajo.getJSONObject(0);
            txtOperador.setText(obj.getString("nombreUsuario"));
            txtEstacion.setText(obj.getString("EstacionDescripcion"));
            txtPlan.setText(obj.getString("IdPlanProduccion"));


        }catch (JSONException ex){

            Entorno.MostrarMensajeCorto(ex.getMessage(),this);
        }


    }

    private void limpiarRows(TableLayout tabla){
        int count = tabla.getChildCount();

        if (count > 1) {
            tabla.removeViews(1, count - 1);
        }

    }

    private void crearTabla() {
        try
        {
            TableRow tr;
            limpiarRows(tblResultados);
            int textSize=12;

            TextView secuencia,cantidad,material,tiempo,estatus;

            if(dtPlanTrabajo != null) {

                dtPlanTrabajo=getSortedList(dtPlanTrabajo);

                for (int i = 0; i < dtPlanTrabajo.length(); i++) {


                    JSONObject obj = dtPlanTrabajo.getJSONObject(i);

                    int id=obj.getInt("id");
                    String Secuencia = obj.getString("SecuenciaProduccion");
                    String ClaveMaterial = obj.getString("ClaveMaterial");
                    String Cantidad = obj.getString("Cantidad");
                    String Tiempo = obj.getString("tiempo");
                    String Estatus=obj.getString("estatus");

                    tr = new TableRow(this);

                    tr.setId(id);

                    if(i==0)
                        tr.setTag(1);
                    else
                        tr.setTag(0);


                    tr.setFocusableInTouchMode(true);
                    tr.setFocusable(true);
                    tr.setBackgroundResource(R.drawable.selector);


                    if(permitirSeleccion) {
                        tr.setOnClickListener(this);
                        tr.setOnFocusChangeListener(this);
                    }

                    secuencia = new TextView(this);
                    secuencia.setText(Secuencia);
                    secuencia.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    secuencia.setPadding(5, 5, 5, 5);
                    secuencia.setTextSize(textSize);
                    secuencia.setGravity(Gravity.CENTER);
                    tr.addView(secuencia);

                    cantidad = new TextView(this);
                    cantidad.setText(Cantidad);
                    cantidad.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    cantidad.setPadding(5, 5, 5, 5);
                    cantidad.setTextSize(textSize);
                    cantidad.setGravity(Gravity.CENTER);
                    tr.addView(cantidad);  // Adding textView to tablerow.

                    material = new TextView(this);
                    material.setText(ClaveMaterial);
                    material.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    material.setPadding(5, 5, 5, 5);
                    material.setTextSize(textSize);
                    material.setGravity(Gravity.CENTER);
                    tr.addView(material);  // Adding textView to tablerow.

                    tiempo = new TextView(this);
                    tiempo.setText(Tiempo);
                    tiempo.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    tiempo.setPadding(5, 5, 5, 5);
                    tiempo.setTextSize(textSize);
                    tiempo.setGravity(Gravity.CENTER);
                    tr.addView(tiempo);  // Adding textView to tablerow.

                    estatus = new TextView(this);
                    estatus.setText(Estatus);
                    estatus.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    estatus.setPadding(5, 5, 5, 5);
                    estatus.setTextSize(textSize);
                    estatus.setGravity(Gravity.CENTER);
                    tr.addView(estatus);  // Adding textView to tablerow.


                    tblResultados.addView(tr, new TableLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

                }
            }




        }
        catch(Exception e){
            e.printStackTrace();
        }

    }

    private void inicializarDatos(){
        permitirSeleccion=true;
        tblResultados=findViewById(R.id.datosProduccion);
        txtOperador=findViewById(R.id.txtOperador);
        txtEstacion=findViewById(R.id.txtEstacion);
        txtPlan=findViewById(R.id.txtPlan);
        txtReal=findViewById(R.id.txtReal);
        cronometro=findViewById(R.id.cronometro);
        cronometro.setOnChronometerTickListener(this);
        cronometro.start();

        ConsultaPlan();

        if (nInstancia.Pantalla() != null){
          if (nInstancia.Pantalla().equals(OpcionPantalla.SUP.toString())
            || nInstancia.Pantalla().equals(OpcionPantalla.IC.toString())
            || nInstancia.Pantalla().equals(OpcionPantalla.PRC.toString())
              )
            {

                    permitirSeleccion=false;
                    findViewById(R.id.btnIniciar).setVisibility(View.GONE);
                    findViewById(R.id.btnFinTurno).setVisibility(View.GONE);
                    findViewById(R.id.btnparo).setVisibility(View.GONE);

            }
        }

        if(vista==2){
            ((Button)findViewById(R.id.btnFinTurno)).setText("REGRESAR");
            ((Button)findViewById(R.id.btnNuevaLinea)).setVisibility(View.VISIBLE);
        }


    }

    private void ConsultaPlan(){

        try{

            op=evento.ConsultaPlanTrabajo;
            JSONArray param= new JSONArray();
            JSONObject dato= new JSONObject();
            dato.put("idEstacionRuta",nInstancia.IdEstacionRuta());
            dato.put("idUsuario",nInstancia.IdUsuario());
            param.put(dato);

            detallePlan(nInstancia.Liga()+"ConsultaGenerica", param.toString(),"Produccion.spConsultaPlanTrabajo",PlanTrabajo.this);

        }
        catch (JSONException ex){
            nInstancia.Exito(false);
            nInstancia.Message(ex.getMessage());
        }


    }

    private void validarPlan(){

        try{

            op=evento.validarPlan;
            JSONArray param= new JSONArray();
            JSONObject dato= new JSONObject();
            dato.put("idEstacionRuta",nInstancia.IdEstacionRuta());
            dato.put("IdPlanProducion",nInstancia.IdPlanProducion());
            dato.put("SecuenciaPlan",nInstancia.SecuenciaPlan());
            dato.put("idMaterial",nInstancia.IdMaterial());
            dato.put("idUsuario",nInstancia.IdUsuario());
            param.put(dato);

            Consulta(nInstancia.Liga()+"ConsultaGenerica", param.toString(),"sptabletConsultaPlanActivo",PlanTrabajo.this);

        }
        catch (JSONException ex){
            nInstancia.Exito(false);
            nInstancia.Message(ex.getMessage());
        }

    }

    public void detallePlan(final String url,final String param,final String storeProcedure,final Context context){

        nInstancia.Exito(false);
        pd = new ProgressDialog(context);
        pd.setMessage("Cargando ...");
        pd.setTitle("Consultando información");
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

                                dtPlanTrabajo=response;
                                    nInstancia.Exito(true);

                            }else{
                                nInstancia.Exito(false);
                                nInstancia.Message(Mensajes.get("MSGQUERY1"));
                            }

                        }else{

                            nInstancia.Exito(false);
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

    private void GuardaRegistroProduccion(){

        try{

            JSONArray param= new JSONArray();
            JSONObject dato= new JSONObject();
            dato.put("idPlanProduccion",0);
            dato.put("idEstacionRuta",nInstancia.IdEstacionRuta());
            dato.put("secuenciaProduccion",0);
            dato.put("idRegistroTurno",nInstancia.IdRegistroTurno());
            dato.put("idRegistroProduccion",0);
            dato.put("idTipoRegistro",5);
            dato.put("idUsuario",nInstancia.IdUsuario());
            dato.put("tipoFecha","INICIO");
            param.put(dato);

            Registrar(nInstancia.Liga()+"ConsultaGenerica",param.toString(),"sptabletRegistrarProduccion");


        }catch (JSONException ex){
            nInstancia.Message(ex.getMessage());
            nInstancia.Exito(false);

        }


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


                        op = evento.iniciarSetup;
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
            };

           mThread.start();

    }

    public static JSONArray getSortedList(JSONArray array) throws JSONException {
        List<JSONObject> list = new ArrayList<JSONObject>();
        for (int i = 0; i < array.length(); i++) {
            list.add(array.getJSONObject(i));
        }
        Collections.sort(list, new SortJsonArray());
        JSONArray resultArray = new JSONArray(list);
        return resultArray;
    }

    //endregion

    //region Eventos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTitle(Entorno.title);
        setTheme(Entorno.theme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plan_trabajo);
        lblTitulo=findViewById(R.id.lbltitulo);
        lblTitulo.setBackgroundResource(R.color.green);
        inicializarDatos();

    }

    public void onClick(View view) {

        if(view==findViewById(R.id.btnIniciar)){

            if(selecionado){

                validarPlan();
                /*
                if(index==1)
                GuardaRegistroFin();
                else{

                    op= evento.Autorizacion;
                    nInstancia.TagButton("ProcesoUsuario");
                    nInstancia.BuscarParametro("brincarSecuencia");
                    Intent pop = new Intent(PlanTrabajo.this, Autorizacion.class);
                    pop.putExtra("mostrarPantalla", false);
                    startActivityForResult(pop,2);
                }*/

            }
            else{

                Entorno.MostrarMensajeCorto(Entorno.Mensajes.get("MSGQUERY2"),this);

            }

        }

        else if(view==findViewById(R.id.btnActualizar)){

            ConsultaPlan();

        }

        else  if(view==findViewById(R.id.btnparo)){
            nInstancia.Pantalla(OpcionPantalla.PLN.toString());
            Intent pop = new Intent(PlanTrabajo.this, RegistrarParo.class);
            startActivity(pop);
        }

        else  if(view==findViewById(R.id.btnNuevaLinea)){
            nInstancia.Pantalla(OpcionPantalla.NUEVAlINEA.toString());
            Intent pop = new Intent(PlanTrabajo.this, NuevaLinea.class);
            startActivityForResult(pop,1);
        }

        else if(view==findViewById(R.id.btnFinTurno)){

            op = evento.cerrarSession;
            String mensaje;

            if(vista==1) {
                op = evento.cerrarSession;
                mensaje = "Estas seguro que deseas finalizar el turno, ¿Desea continuar?";
            }

            else{

                op = evento.confirmacion;
                mensaje ="Estas seguro que deseas regresar, ¿Desea continuar?";
            }

            showpop(mensaje);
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

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        if( v!= null){

            if(hasFocus) {

                try{

                    selecionado=true;
                    TableRow row = (TableRow) v;
                    index=row.getId();

                    if(row.getTag() != null)
                       primerRegistro= (int) row.getTag();

                    JSONObject obj;

                    for (int i=0;i < dtPlanTrabajo.length();i++){

                        obj=dtPlanTrabajo.getJSONObject(i);

                        if(obj.getInt("id")==index){


                            nInstancia.IdPlanProducion(obj.getInt("IdPlanProduccion"));
                            nInstancia.IdMaterial(obj.getInt("idMaterial"));
                            nInstancia.SecuenciaPlan(obj.getInt("SecuenciaProduccion"));
                            nInstancia.IdRegistroProduccion(obj.getInt("idRegistroProduccion"));
                            nInstancia.RowEstatusProduccion(obj);

                            break;
                        }
                    }



                } catch (JSONException e) {
                    e.printStackTrace();
                    selecionado=false;
                }

            }else {
                selecionado=false;
            }

        }
    }

    @Override
    public void onDismiss(final DialogInterface dialog) {
        super.onDismiss(dialog);
        final Activity activity = MainActivity.getInstance();
        if (activity instanceof DialogInterface.OnDismissListener) {
            ((DialogInterface.OnDismissListener) activity).onDismiss(dialog);

            if(op == evento.ConsultaPlanTrabajo){

                if(!nInstancia.Exito()){

                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                }

                else
                {
                    dtRegistroProduccion=nInstancia.DsDatos();
                    crearTabla();
                    CargaDatos();
                }


            }

            else if(op==evento.iniciarSetup){
                if(!nInstancia.Exito()){

                    Entorno.MostrarMensajeCorto(nInstancia.Message(),this);
                }

                else
                {
                    finish();
                    Intent pop = new Intent(PlanTrabajo.this, Setup.class);
                    startActivity(pop);
                }


            }

            else if(op==evento.cerrarSession){

                if(nInstancia.Exito()){

                    try {

                        op = evento.finTurno;
                        JSONArray param = new JSONArray();
                        JSONObject dato = new JSONObject();
                        dato.put("idRegistroTurno", nInstancia.IdRegistroTurno());
                        dato.put("idRegistroProduccion",nInstancia.IdRegistroProduccion());
                        param.put(dato);

                        Consulta(nInstancia.Liga() + "ConsultaGenerica", param.toString(), "sptabletFinTurno", PlanTrabajo.this);


                    } catch (JSONException e) {
                        e.printStackTrace();
                    }


                }

            }

            else if(op==evento.finTurno){

                if(nInstancia.Exito()){



                    finishAffinity();
                }
            }

            else if(op==evento.confirmacion){
                if(nInstancia.Exito()) {
                    pd = new ProgressDialog(this);
                    pd.setMessage("Cargando ...");
                    pd.setTitle("Consultando información");
                    pd.setOnDismissListener(this);
                    pd.setCancelable(false);
                    pd.show();
                    mThread = new Thread() {
                        @Override
                        public void run() {

                            op = evento.Regresar;
                            Regresar("PRINCIPAL");
                        }

                    };
                    mThread.start();
                }

            }

            else if(op==evento.Regresar){

                    Intent intent = new Intent();
                    setResult(2, intent);
                    finish();

            }

            else  if(op==evento.validarPlan){

                try {


                if(nInstancia.DsDatos() != null){


                        if(nInstancia.DsDatos().getJSONObject(0).getInt("exito")==1){

                            if(primerRegistro==1)
                                GuardaRegistroFin();
                            else{

                                op= evento.Autorizacion;
                                nInstancia.TagButton("ProcesoUsuario");
                                nInstancia.BuscarParametro("brincarSecuencia");
                                Intent pop = new Intent(PlanTrabajo.this, Autorizacion.class);
                                pop.putExtra("mostrarPantalla", false);
                                startActivityForResult(pop,2);
                            }

                        }else{

                            Entorno.MostrarMensajeCorto(nInstancia.DsDatos().getJSONObject(0).getString("mensaje"),this);
                        }


                }


                } catch (JSONException e) {
                    e.printStackTrace();
                }



            }

        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(op==evento.Autorizacion){
            if(resultCode > 0){

                GuardaRegistroFin();
            }

            else{

                Entorno.MostrarMensajeCorto(Mensajes.get("MSGQUERY15"),this);

            }
        }
        else if (nInstancia.Pantalla().equals(OpcionPantalla.NUEVAlINEA.toString())) {
            if(resultCode > 0){
                ConsultaPlan();
            }
        }

    }

    @Override
    public void onBackPressed() {


        if (nInstancia.Pantalla() != null){
            if (nInstancia.Pantalla().equals(OpcionPantalla.SUP.toString())
                    || nInstancia.Pantalla().equals(OpcionPantalla.IC.toString())
                    || nInstancia.Pantalla().equals(OpcionPantalla.PRC.toString())
                    || nInstancia.Pantalla().equals(OpcionPantalla.NUEVAlINEA.toString())
            )
            {
                Intent intent=new Intent();
                setResult(0,intent);
                finish();
            }
        }

       // super.onBackPressed();
    }

    //endregion

}
