package com.example.eziprensas;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;

import androidx.core.content.FileProvider;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Handler;
import android.os.Message;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.HurlStack;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class Entorno extends AppCompatActivity implements DialogInterface.OnDismissListener, View.OnClickListener {

    //----------------------------------INFORMACION USUARIO-----------------------------------------

    private String TOKEN, COD_LOGIN = "";
    private String urlAuthenticate = BuildConfig.ACCESS_AUTHENTICATE;
    public static final int  MY_TIMEOUT = 40000; //40 Segundos
    //region Atributos
    private String liga,ligaProduccion,planta,usuario,contraseña,nombreUsuario,message,tagbutton,folioCaptura,directorio2,pantalla,buscarParametro,anexo,nombreArchivo;
    private int idMaterial,idUsuario,idEstacionRuta,idPlanProducion,idRegistroTurno,idRegistroProduccion,secuenciaPlan,idPerfil,idPlanta,idSupervisor;
    public static int theme,title,pantallaParo,idParo,idTipoRegistroPendiente,vista;
    private JSONArray dtGenerico,dtSession,dtParametroValue,dtPermisos,dtConfiguracion,dsDatos,dtGafete,dsParos,dsMotivosParo,dtAutoriza;
    private boolean exito;
    private JSONObject rowEstatusProduccion;

    public static Toast mToast=null;
    static  ProgressDialog pd;
    Thread mThread;
    public static Entorno nInstancia;
    private Context context;
    private TextView lblMensaje;
    public Dialog popConfirmacionOperacion;
    public Button btnSi,btnNo;
    private EditText txtMensaje;
    private String urlCustomersDownload = BuildConfig.ACCESS_CUSTOMERS_DOWNLOAD;


    private KeySecurity keyS = new KeySecurity();

    public static final Map<String, String> Mensajes = new HashMap<String, String>(){{
        put("MSGSAVE", "El registro se guardó exitosamente");
        put("MSGSAVE1", "Usuario o contraseña invalida");
        put("MSGSAVE2", "El número de piezas a liberar excede el límite permitido");
        put("MSGSAVE3", "Debe de registrar piezas para liberar");
        put("MSGSAVE4", "Debe de registrar la ubicación destino o etiquetas que desea mover");
        put("MSGSAVE5", "El número de piezas a liberar debe ser igual a la cantidad de la etiqueta");
        put("MSGQUERY1", "No se encontraron resultados");
        put("MSGQUERY2", "Debe de seleccionar un registro para continuar");
        put("MSGQUERY3", "Favor de llenar todos los campos");
        put("MSGQUERY4", "No se encontró el dibujo cargado");
        put("MSGQUERY5", "Debe completar todas las cantidades de piezas requeridas");
        put("MSGQUERY6", "El proceso de ubicación es el mismo que el proceso siguiente");
        put("MSGQUERY7", "La cantidad es mayor a la demanda");
        put("MSGQUERY8", "La cantidad es mayor a las piezas de la etiqueta");
        put("MSGQUERY9", "El usuario no tiene suficientes permisos");
        put("MSGQUERY10", "El registro ya existe");
        put("MSGQUERY11", "La cantidad excede el límite de piezas ");
        put("MSGQUERY12", "Se detectaron caracteres invalidos en la captura");
        put("MSGQUERY13", "No está autorizado para realizar la siguiente operación");
        put("MSGQUERY14", "Debe de seleccionar una opción");
        put("MSGQUERY15", "No esta autorizado para continuar");
        put("SETUP_PARO", "Tiene que seleccionar un motivo de paro");
        put("SETUP_PAUSA", "Tiene que realizar un pausado antes de reanudar");
        put("MSGQUERY16", "Verifique que su gafete este activo en EPS");

    }};

    //endregion

    //region Propiedades

    public enum OpcionPantalla{
        SUP,
        IC,
        PLN,
        CAL,
        PRC
    }

    public JSONArray DtSession(){
        return this.dtSession;
    }

    public void DtSession(JSONArray dtSession){
        this.dtSession=dtSession;
    }

    public JSONArray DtAutoriza(){
        return this.dtAutoriza;
    }

    public void DtAutoriza(JSONArray dtAutoriza){
        this.dtAutoriza=dtAutoriza;
    }

    public JSONObject RowEstatusProduccion(){
        return this.rowEstatusProduccion;
    }

    public void RowEstatusProduccion(JSONObject rowEstatusProduccion){
        this.rowEstatusProduccion=rowEstatusProduccion;
    }

    public String BuscarParametro(){
        return this.buscarParametro;
    }

    public void BuscarParametro(String buscarParametro){
        this.buscarParametro=buscarParametro;
    }

    public Context Context(){
        return this.context;
    }

    public void Context(Context context){
        this.context=context;
    }

    public String Anexo(){
        return this.anexo;
    }

    public void Anexo(String anexo){
        this.anexo=anexo;
    }

    public String NombreArchivo(){
        return this.nombreArchivo;
    }

    public void NombreArchivo(String nombreArchivo){
        this.nombreArchivo=nombreArchivo;
    }

    public String Message(){
        return this.message;
    }

    public void Message(String message){
        this.message=message;
    }

    public String Directorio2(){
        return this.directorio2;
    }

    public void Directorio2(String directorio2){
        this.directorio2=directorio2;
    }

    public String Liga(){
        return this.liga;
    }

    public void Pantalla(String pantalla){
        this.pantalla=pantalla;
    }

    public String Pantalla(){
        return this.pantalla;
    }

    public void Liga(String liga){
        this.liga=liga;
    }

    public String LigaProduccion(){
        return this.ligaProduccion;
    }

    public void LigaProduccion(String ligaProduccion){
        this.ligaProduccion=ligaProduccion;
    }

    public String Planta(){
        return this.planta;
    }

    public void Planta(String planta){
        this.planta=planta;
    }

    public String Usuario(){
        return this.usuario;
    }

    public void Usuario(String usuario){
        this.usuario=usuario;
    }

    public String Contraseña(){
        return this.contraseña;
    }

    public void Contraseña(String contraseña){
        this.contraseña=contraseña;
    }

    public String NombreUsuario(){
        return this.nombreUsuario;
    }

    public void NombreUsuario(String nombreUsuario){
        this.nombreUsuario=nombreUsuario;
    }

    public int IdPlanta(){
        return this.idPlanta;
    }

    public void IdPlanta(int idPlanta){
        this.idPlanta=idPlanta;
    }


    public int IdSupervisor(){
        return this.idSupervisor;
    }

    public void IdSupervisor(int idSupervisor){
        this.idSupervisor=idSupervisor;
    }

    public int IdUsuario(){
        return this.idUsuario;
    }

    public void IdUsuario(int idUsuario){
        this.idUsuario=idUsuario;
    }

    public int Perfil(){
        return this.idPerfil;
    }

    public void Perfil(int idPerfil){
        this.idPerfil=idPerfil;
    }

    public int IdPlanProducion(){
        return this.idPlanProducion;
    }

    public void IdPlanProducion(int idPlanProducion){
        this.idPlanProducion=idPlanProducion;
    }

    public int SecuenciaPlan (){
        return this.secuenciaPlan;
    }

    public void SecuenciaPlan(int secuenciaPlan){
        this.secuenciaPlan=secuenciaPlan;
    }

    public int IdRegistroProduccion(){
        return this.idRegistroProduccion;
    }

    public void IdRegistroProduccion(int idRegistroProduccion){
        this.idRegistroProduccion=idRegistroProduccion;
    }

    public int IdMaterial(){
        return this.idMaterial;
    }

    public void IdMaterial(int idMaterial){
        this.idMaterial=idMaterial;
    }

    public int IdRegistroTurno(){
        return this.idRegistroTurno;
    }

    public void IdRegistroTurno(int idRegistroTurno){
        this.idRegistroTurno=idRegistroTurno;
    }

    public int IdEstacionRuta(){
        return this.idEstacionRuta;
    }

    public void IdEstacionRuta(int idEstacionRuta){
        this.idEstacionRuta=idEstacionRuta;
    }

    public JSONArray DtGenerico(){
        return this.dtGenerico;
    }

    public void DtGenerico(JSONArray dtGenerico){
        this.dtGenerico=dtGenerico;
    }

    public JSONArray DtParametroValue(){
        return this.dtParametroValue;
    }

    public void DtParametroValue(JSONArray dtParametroValue){
        this.dtParametroValue=dtParametroValue;
    }

    public JSONArray DtPermisos(){
        return this.dtPermisos;
    }

    public void DtPermisos(JSONArray dtPermisos){
        this.dtPermisos=dtPermisos;
    }

    public JSONArray DsMotivosParo(){
        return this.dsMotivosParo;
    }

    public void DsMotivosParo(JSONArray dsMotivosParo){
        this.dsMotivosParo=dsMotivosParo;
    }

    public JSONArray DtConfiguracion(){
        return this.dtConfiguracion;
    }

    public void DtConfiguracion(JSONArray dtConfiguracion){
        this.dtConfiguracion=dtConfiguracion;
    }

    public JSONArray DsDatos(){
        return this.dsDatos;
    }

    public void DsDatos(JSONArray dsDatos){
        this.dsDatos=dsDatos;
    }

    public JSONArray DtGafete(){
        return this.dtGafete;
    }

    public void DtGafete(JSONArray dtGafete){
        this.dtGafete=dtGafete;
    }

    public String TagButton(){
        return this.tagbutton;
    }

    public void TagButton(String tagbutton){
        this.tagbutton=tagbutton;
    }

    public String FolioCaptura(){
        return this.folioCaptura;
    }

    public void FolioCaptura(String folioCaptura){
        this.folioCaptura=folioCaptura;
    }

    public boolean Exito(){
        return this.exito;
    }

    public void Exito(boolean exito){
        this.exito=exito;
    }

    public JSONArray DsParos(){
        return this.dsParos;
    }

    public void DsParos(JSONArray dsParos){
        this.dsParos=dsParos;
    }

    //endregion

    //region Métodos

    public static void CargarConfiguracionLogin(Context context){

        try {String archivo;
            archivo=LeerJson(context,"configuracionPrensas.json");
            JSONObject obj;
            if(archivo != null){


                nInstancia.DtConfiguracion(new JSONArray(archivo));
                obj =  nInstancia.DtConfiguracion().getJSONObject(0);
                nInstancia.Liga(String.format("%1$s://%2$s/%3$s/%4$s/", obj.getString("protocolo"), obj.getString("ip"), obj.getString("directorio"), obj.getString("ServicioWeb")));
                nInstancia.LigaProduccion(String.format("%1$s://%2$s/%3$s/%4$s/", obj.getString("protocolo"), obj.getString("ip"), obj.getString("directorio"), "WebService1.asmx"));

                if(obj.getInt("Configuracion")==1){

                    theme = R.style.AppTheme;
                    title = R.string.app_name;
                }
                else if(obj.getInt("Configuracion")==2){

                    theme = R.style.AppTheme2;
                    title = R.string.app_namePruebas;
                }
                else if(obj.getInt("Configuracion")==3){

                    theme = R.style.AppTheme3;
                    title = R.string.app_nameLocal;
                }

            }

            else{
                theme = R.style.AppTheme;
                title = R.string.app_name;

            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public static String LeerJson(Context context, String fileName) {
        try {

            File f = new File(context.getFilesDir().getPath() + "/" + fileName);

            if(f.exists()) {
                FileInputStream is = new FileInputStream(f);
                int size = is.available();
                byte[] buffer = new byte[size];
                is.read(buffer);
                is.close();
                return new String(buffer);
            }else
                return null;


        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static synchronized Entorno getInstance() {
        if(nInstancia==null){

            nInstancia =  new Entorno();

        }

        return nInstancia;
    }

    public void InsertUpdate(final Context context, final String metodo,final String[] param,final String mensaje,final String storeProcedure){


        pd = new ProgressDialog(context);
        pd.setMessage("Cargando ...");
        pd.setTitle("Guardando información");
        pd.setOnDismissListener(this);
        pd.setCancelable(false);

        pd.show();


        mThread = new Thread() {
            @Override
            public void run() {


                Ejecutar(metodo, param[0], param[1], mensaje, context, storeProcedure);


            }

        };
        mThread.start();
    }

    public void Iniciar(final Context context, final String metodo, final String param, final String storeProcedure){


        pd = new ProgressDialog(context);
        pd.setMessage("Cargando ...");
        pd.setTitle("Consultando información");
        pd.setOnDismissListener(this);
        pd.setCancelable(false);

        pd.show();


        mThread = new Thread() {
            @Override
            public void run() {

                Session(context,metodo,param,storeProcedure);

            }

        };
        mThread.start();
    }

    public void Session( Context context,String url,String param,String storeProcedure){

        JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+param+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                  try {


                      nInstancia.dtSession=response;
                      JSONObject obj;


                      if(response.getJSONObject(0).getInt("exito")==1) {
                          obj = response.getJSONObject(0);
                          nInstancia.IdUsuario(obj.getInt("idUsuario"));
                          nInstancia.IdPlanta(obj.getInt("idPlanta"));

                          JSONArray param= new JSONArray();
                          JSONObject dato= new JSONObject();
                          dato.put("parametro",5033);
                          param.put(dato);

                          ConsultaParametros(nInstancia.Liga()+"ConsultaGenerica", param.toString());
                      }

                      else{

                          nInstancia.Exito(false);
                          nInstancia.Message(response.getJSONObject(0).getString("mensaje"));
                          if(pd.isShowing()) {
                              pd.dismiss();

                          }

                      }

                  }catch (JSONException e){

                      e.printStackTrace();
                      nInstancia.exito=false;
                      nInstancia.message=e.getMessage();
                      if(pd != null) {
                          if (pd.isShowing()) {
                              pd.dismiss();
                          }
                      }
                  }



            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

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

                nInstancia.dtSession=null;
                nInstancia.exito=false;
                nInstancia.message=message;

                if(pd != null){
                    if(pd.isShowing()){
                        pd.dismiss();
                    }
                }

               // Entorno.MostrarMensajeCorto(message,context);

            }
        }){
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 15,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


        ServicioJSON.getInstance().addToRequestQueue(sr);

    }

    public static void MostrarMensajeCorto(final String texto, final Context context) {


        if(mToast != null){
            mToast.cancel();
        }

        mToast = Toast.makeText(context, texto, Toast.LENGTH_SHORT);
        mToast.setGravity(Gravity.CENTER,0,0 );
        mToast.show();

    }

    public void conexion(final String cadenaConexion, final Context context){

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

                ConnectivityManager connectivity = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
                if (connectivity != null)
                {
                    NetworkInfo[] info = connectivity.getAllNetworkInfo();
                    if (info != null)
                        for (int i = 0; i < info.length; i++)
                            if (info[i].getState() == NetworkInfo.State.CONNECTED)
                            {
                                try
                                {
                                    HttpURLConnection urlc = (HttpURLConnection) (new URL(cadenaConexion).openConnection());
                                    urlc.setRequestProperty("User-Agent", "Test");
                                    urlc.setRequestProperty("Connection", "close");
                                    urlc.setConnectTimeout(500); //choose your own timeframe
                                    urlc.setReadTimeout(500); //choose your own timeframe
                                    urlc.connect();
                                    int networkcode2 = urlc.getResponseCode();
                                    if(urlc.getResponseCode() == 200){

                                        if(pd != null){
                                            if(pd.isShowing())
                                                pd.dismiss();
                                            nInstancia.Exito(true);
                                            nInstancia.message="Conexion establecida correctamente";
                                        }


                                    }
                                    else{

                                        if(pd != null){
                                            if(pd.isShowing())
                                                pd.dismiss();
                                        }

                                        nInstancia.message="No se logró establecer la conexión con el servidor. Favor de revisar la configuración";
                                        //    Entorno.MostrarMensaje("No se logró establecer la conexión con el servidor",configurarserver.this);
                                    }
                                }

                                catch (IOException e)
                                {

                                    if(pd != null){
                                        if(pd.isShowing())
                                            pd.dismiss();
                                    }

                                    nInstancia.message="Favor de revisar la configuración que acaba de ingresar";
                                    //  Entorno.MostrarMensaje("Favor de revisar la configuración que acaba de ingresar",configurarserver.this);
                                }
                            }


                }

                else {
                    if(pd != null){
                        if(pd.isShowing())
                            pd.dismiss();
                    }

                    nInstancia.message = "Favor de revisar la conexion del dispositivo";
                }

            }

        };
        mThread.start();


    }

    public void Ejecutar(String url, final String dato1, final String dato2, final String mensaje, final Context context, final String storeProcedure){

        StringRequest sr = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                String valor=response;
                String[] parts = response.split(";");

                if (parts[0].equals("1")) {


                    AlertDialog.Builder builder = new AlertDialog.Builder(context);
                    builder.setTitle("Resultado:");
                    builder.setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                            if(pd.isShowing()) {
                                pd.dismiss();
                                //   mThread.interrupt();
                            }

                        }
                    });

                    builder.setMessage(parts[1]);
                    AlertDialog alert1 = builder.create();
                    alert1.setCancelable(false);
                    alert1.setCanceledOnTouchOutside(false);
                    alert1.show();

                }
                else{
                    Entorno.MostrarMensajeCorto(parts[1],context);
                    if(pd.isShowing()) {
                        pd.dismiss();
                        //   mThread.interrupt();
                    }


                }



            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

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

                Entorno.MostrarMensajeCorto(message,context);
                if(pd.isShowing()) {
                    pd.dismiss();
                    //   mThread.interrupt();
                }


            }
        })
        {
            @Override
            public String getBodyContentType() {
                return "application/x-www-form-urlencoded; charset=UTF-8";
            }


            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<String, String>();
                params.put("dato1", dato1);
                params.put("dato2", dato2);
                params.put("storeProcedure",storeProcedure);
                return params;
            }
        };


        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 15,
                0,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        ServicioJSON.getInstance().addToRequestQueue(sr);
    }

    private void ConsultaParametros(String url,String datos){

        JsonArrayRequest sr = new JsonArrayRequest(url + "?storeProcedure="+"sptabletConsultaParameterValue"+"&dato="+datos, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                if (response.length() > 0) {

                    nInstancia.dtParametroValue=response;

                }
                else
                    nInstancia.dtParametroValue=null;

                ConsultarPermisos(nInstancia.liga+"consultaDatos", String.valueOf(nInstancia.idUsuario));

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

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
                if(pd != null){

                    if(pd.isShowing()){
                        pd.dismiss();
                    }
                }

                 nInstancia.message=message;
                 nInstancia.exito=false;
                //Entorno.MostrarMensaje(message,getApplicationContext());


            }
        }){
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 15,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


        ServicioJSON.getInstance().addToRequestQueue(sr);

    }

    private void ConsultarPermisos(String url,String datos){

        JsonArrayRequest sr = new JsonArrayRequest(url + "?dato1=&dato2="+datos+"&storeProcedure=sptabletConsultaAcceso", new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                if(response.length()>0) {

                    nInstancia.dtPermisos=response;
                    PreparaTurno();

                }

                else{

                    nInstancia.exito=false;
                    nInstancia.message="No tiene permisos asignados. \n" +
                            "Póngase en contacto con el departamento de gerencia de datos\n";


                    if(pd.isShowing()) {
                        pd.dismiss();
                        //   mThread.interrupt();
                    }

                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {


                VolleyLog.e("Error: ", error.getMessage());
                //click=false;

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
                nInstancia.exito=false;
                nInstancia.message=message;
                if(pd.isShowing()) {
                    pd.dismiss();
                    //   mThread.interrupt();
                }

             //   MostrarMensajeCorto(message,Login.this);
            }
        }){
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 2,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


        ServicioJSON.getInstance().addToRequestQueue(sr);



        /*
        Intent pop = new Intent(Login.this, menu.class);
        pop.putExtra("array",  ent.dsDatos.toString());
        startActivity(pop);
        click=false;
        */

    }

    private void PreparaTurno(){

        try{

            if(nInstancia.DtConfiguracion() == null)
                nInstancia.idEstacionRuta=0;
            else
                nInstancia.idEstacionRuta=nInstancia.dtConfiguracion.getJSONObject(0).getInt("idEstacionRuta");

            JSONArray datos = new JSONArray();
            JSONObject propiedades = new JSONObject();
            propiedades.put("idSupervisor",nInstancia.idSupervisor);
            propiedades.put("idUsuario",nInstancia.idUsuario);
            propiedades.put("idEstacionRuta",nInstancia.idEstacionRuta);
            datos.put(propiedades);
            Registrar(nInstancia.Liga()+ "ConsultaGenerica",datos.toString(),"sptabletRegistrarTurno");

        }

        catch (JSONException ex){
            nInstancia.Exito(false);
            nInstancia.Message(ex.getMessage());
        }


    }

    public void Registrar(String url, final String param, final String storeProcedure){

        JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+param+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                try {

                    if(response != null){
                        if (response.length() > 0){

                            JSONObject obj= response.getJSONObject(0);

                            if(obj.getInt("exito")==1){

                                nInstancia.exito=true;
                                nInstancia.IdRegistroProduccion(response.getJSONObject(0).getInt("idRegistroProduccion"));
                                nInstancia.DsDatos(response);


                            }
                            else{

                                nInstancia.dsDatos=null;
                                nInstancia.exito=false;
                                nInstancia.Message(obj.getString("mensaje"));

                            }




                        }
                        else{

                            nInstancia.dsDatos=null;
                            nInstancia.exito=false;
                            nInstancia.Message("No fue posible registrar el turno verifique su BD.");

                        }

                    }
                    else {
                        nInstancia.dsDatos=null;
                        nInstancia.exito=false;
                        nInstancia.Message("No fue posible registrar el turno verifique su BD.");
                    }



                   if(pd != null) {
                       if (pd.isShowing()) {
                           pd.dismiss();
                       }
                   }




                }catch (JSONException e){

                    if(pd != null) {
                        if (pd.isShowing()) {
                            pd.dismiss();
                        }
                    }
                    e.printStackTrace();
                    nInstancia.exito=false;
                    nInstancia.message=e.getMessage();

                }



            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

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

                nInstancia.dtSession=null;
                nInstancia.exito=false;
                nInstancia.message=message;

                if(pd != null){
                    if(pd.isShowing()){
                        pd.dismiss();
                    }
                }

                // Entorno.MostrarMensajeCorto(message,context);

            }
        }){
        };

        sr.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 2,
                0,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


        ServicioJSON.getInstance().addToRequestQueue(sr);

    }

    public void Consulta(final String url,final String param,final String storeProcedure,final Context context){

        nInstancia.exito=false;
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

                                nInstancia.DsDatos(response);
                                nInstancia.Exito(true);
                            }else{
                                nInstancia.Exito(false);
                                nInstancia.Message(Mensajes.get("MSGQUERY1"));
                                nInstancia.DsDatos(null);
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

        };
        mThread.start();



    }

    public void ConsultaSinProgreso(final String url,final String param,final String storeProcedure,final Context context){

                JsonArrayRequest sr = new JsonArrayRequest(url + "?dato="+param+"&storeProcedure="+storeProcedure, new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {

                        if(response !=null) {

                            if(response.length() > 0) {

                                nInstancia.DsDatos(response);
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

    public void ConsultaPerfil(final String url,final String param,final String storeProcedure,final Context context){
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

                        boolean permiso=false;
                        JSONObject obj;
                        try {

                            if (response.length() > 0) {

                                for (int i = 0; i < response.length(); i++) {

                                    obj = response.getJSONObject(i);
                                    if(obj.getInt("idGroup")==0){
                                        permiso=true;
                                        break;

                                    }
                                }

                                if(permiso){

                                    nInstancia.Exito(true);

                                }

                                else {
                                    nInstancia.Message("No tiene permisos para aceder a esta configuracion");

                                }
                            }else
                                nInstancia.Message(Entorno.Mensajes.get("MSGQUERY1"));
                        }catch (Exception e){
                            nInstancia.Message(Entorno.Mensajes.get("MSGQUERY1"));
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


                        if(pd != null){
                            if(pd.isShowing()){
                                pd.dismiss();
                            }
                        }
                        nInstancia.Exito(false);
                        nInstancia.Message(message);

                    }
                }){
                };

                sr.setRetryPolicy(new DefaultRetryPolicy(
                        DefaultRetryPolicy.DEFAULT_TIMEOUT_MS ,
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));


                ServicioJSON.getInstance().addToRequestQueue(sr);

            }

        };
        mThread.start();




    }

    public static void CreateJson(Context context, String mJsonResponse, String fileName) {
        try {

            File f = new File(context.getFilesDir().getPath() + "/" + fileName);

            if(f.exists())
                f.delete();

            FileWriter file = new FileWriter(context.getFilesDir().getPath() + "/" + fileName);
            file.write(mJsonResponse);
            file.flush();
            file.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /*
    public void GetPDF(final int idMaterial,final int tipoArcivo, final Context context,final String storeProcedure) {
        nInstancia.exito=false;
        pd = new ProgressDialog(context);
        pd.setMessage("Cargando ...");
        pd.setTitle("Consultando PDF");
        pd.setOnDismissListener(this);
        pd.setCancelable(false);

        pd.show();


        mThread = new Thread() {
            @Override
            public void run() {

                String mUrl = nInstancia.Liga()+"DownloadArchivoPDF"+"?idMaterial="+idMaterial+"&tipoArchivo="+tipoArcivo+"&storeProcedure="+storeProcedure;
                InputStreamVolleyRequest request = new InputStreamVolleyRequest(Request.Method.GET, mUrl,
                        new Response.Listener<byte[]>() {
                            @Override
                            public void onResponse(byte[] response) {
                                // TODO handle the response

                                try {
                                    if (response != null) {
                                        writeToFile(response);
                                    }
                                } catch (Exception e) {


                                    nInstancia.message=e.getMessage();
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
                        // TODO handle the error
                        if (error instanceof NetworkError) {
                            nInstancia.Message("No puede conectarse a internet...Por favor verifica la conexión!");
                        } else if (error instanceof ServerError) {
                            nInstancia.Message("No se encontro el archivo o el archivo esta dañado");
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
                }, null);

                RequestQueue mRequestQueue = Volley.newRequestQueue(getApplicationContext(), new HurlStack());
                mRequestQueue.add(request);


            }

        };
        mThread.start();






    }
    */

    public void writeToFile(byte[] data) throws IOException {

        File dir = new File(this.getFilesDir(), "/shared_pdf");
        dir.mkdir();
        File f = new File(dir,"dibujo"+".pdf");
        File[] files = dir.listFiles();
        if(files != null)
            for(File file : files) {
                file.delete();
            }
        FileOutputStream output = new FileOutputStream(f);
        output.write(data);
        output.close();

        String authority = this.getApplicationContext().getPackageName() + ".fileprovider";
        Uri uriToFile = FileProvider.getUriForFile(this, authority, f);

        Intent shareIntent = new Intent(Intent.ACTION_VIEW);
        shareIntent.setDataAndType(uriToFile, "application/pdf");
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if (shareIntent.resolveActivity(this.getPackageManager()) != null) {
            this.startActivity(shareIntent);
        }
        nInstancia.exito=true;
        if(pd != null){
            if(pd.isShowing()){
                pd.dismiss();
            }
        }

    }

    public void writeToFile(byte[] data,String archivo) throws IOException {



        File dir = new File(context.getFilesDir()+"/shared_pdf");
        dir.mkdir();
        File f = new File(dir,archivo);
        File[] files = dir.listFiles();
        if(files != null)
            for(File file : files) {
                file.delete();
            }
        FileOutputStream output = new FileOutputStream(f);
        output.write(data);
        output.close();


        nInstancia.exito=true;
        if(pd != null){
            if(pd.isShowing()){
                pd.dismiss();
            }
        }


    }

    public static String FormatoFecha(Date fecha){

        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy - HH:mm:ss");
        String formattedDateString = formatter.format(fecha);
        return formattedDateString;
    }

    public void showpop(String mensaje){

        popConfirmacionOperacion = new Dialog(this);
        popConfirmacionOperacion.setContentView(R.layout.popconfirmacion);
        popConfirmacionOperacion.setCanceledOnTouchOutside(false);
        popConfirmacionOperacion.setCancelable(false);
        popConfirmacionOperacion.setOnDismissListener(this);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        btnSi=popConfirmacionOperacion.findViewById(R.id.btnsi);
        btnSi.setOnClickListener(this);
        btnNo=popConfirmacionOperacion.findViewById(R.id.btnno);
        btnNo.setOnClickListener(this);
        txtMensaje=popConfirmacionOperacion.findViewById(R.id.txtMensaje);
        txtMensaje.setInputType(InputType.TYPE_CLASS_NUMBER);
        txtMensaje.setVisibility(View.GONE);
        lblMensaje=popConfirmacionOperacion.findViewById(R.id.lblMensaje);
        lblMensaje.setText(mensaje);
        lp.copyFrom(popConfirmacionOperacion.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        popConfirmacionOperacion.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popConfirmacionOperacion.show();
        popConfirmacionOperacion.getWindow().setAttributes(lp);

    }

    public void Regresar(String pantalla){

        try {

            JSONArray param = new JSONArray();
            JSONObject dato = new JSONObject();
            dato.put("idPlanProduccion", nInstancia.IdPlanProducion());
            dato.put("idEstacionRuta", nInstancia.IdEstacionRuta());
            dato.put("secuenciaProduccion", nInstancia.SecuenciaPlan());
            dato.put("idRegistroTurno", nInstancia.IdRegistroTurno());
            dato.put("idRegistroProduccion", nInstancia.IdRegistroProduccion());
            dato.put("idTipoRegistro", 1);
            dato.put("idUsuario", nInstancia.IdUsuario());
            dato.put("tipoFecha", "FIN");
            dato.put("pantallaRegresa", pantalla);
            param.put(dato);
            Registrar(nInstancia.Liga() + "ConsultaGenerica", param.toString(), "sptabletRegresarRegistroProduccion");

        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

    public void updateTokenn(){


        JSONObject jsonObj = new JSONObject();
        try {

            jsonObj.put("code", keyS.decrypt(COD_LOGIN));
            JsonArrayRequest JArray = new JsonArrayRequest
                    (Request.Method.POST, urlAuthenticate, new JSONArray().put(jsonObj), new Response.Listener<JSONArray>() {
                        @Override
                        public void onResponse(JSONArray response) {
                            try {

                                TOKEN = (response.getJSONObject(0)).getString("token");
                                Log.e("BadEZI","------------> Se Actualizo token");
                                getAnexo(anexo, nombreArchivo);

                            } catch (JSONException e) {
                                //Toast.makeText(context,"No eres tú, somos nosotros cierra sesión e intenta de nuevo",Toast.LENGTH_LONG).show();
                                Log.e("BadEZI","Error en el try del Server TOKEN");
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            String message = "";
                            NetworkResponse response = error.networkResponse;
                            if(response != null && response.data != null){
                                message += response.statusCode +  " ";
                            }
                            if (error instanceof NetworkError) {
                                message += "TOKEN -> Error. No puede conectarse a internet...Por favor verifica la conexión!";
                            } else if (error instanceof ServerError) {
                                message += "TOKEN -> Error. Por favor intentelo mas tarde!!";
                            } else if (error instanceof ParseError) {
                                message += "TOKEN -> Error. Fallo al enlazar la informacion! Por favor intentelo mas tarde!!";
                            } else if (error instanceof NoConnectionError) {
                                message += "TOKEN -> Error. No puede conectarse... Por favor verifica la conexión!!";
                            } else if (error instanceof TimeoutError) {
                                message += "TOKEN -> Error. Se agoto el tiempo de respuesta de servidor! Por favor verifica la conexión.";
                            }
                            nInstancia.exito=false;
                            nInstancia.Message(message);
                        }
                    });
            JArray.setRetryPolicy(new DefaultRetryPolicy(MY_TIMEOUT, 0,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            ServicioJSON.getInstance().addToRequestQueue(JArray);
        } catch (JSONException e) {
            Log.e("BadEZI","Error en el try inicial del Server TOKEN");
        }
    }

    private void getAnexo(String anexo,final String nombreArchivo) {
        String mUrl = "?anexo="+anexo+"&nombreArchivo="+nombreArchivo;
        getArchivo(mUrl,nombreArchivo);
    }

    public void login(String user,String pws){
            COD_LOGIN = "{\"sp_name\":\"SP_LoginWS\",\"user\":\""
                    +user+"\",\"pws\":\""
                    +pws+"\"}";
                JSONObject jsonObj = new JSONObject();
        try {
            jsonObj.put("code", keyS.GetJsonBase(COD_LOGIN));
            JsonArrayRequest JArray = new JsonArrayRequest
                    (Request.Method.POST, urlAuthenticate, new JSONArray().put(jsonObj), new Response.Listener<JSONArray>() {
                        @Override
                        public void onResponse(JSONArray response) {
                            try {
                                COD_LOGIN = keyS.encrypt(COD_LOGIN);
                                TOKEN = (response.getJSONObject(0)).getString("token");
                            } catch (JSONException e) {
                                Log.e("BadEZI","Error en el try del Server TOKEN");
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            NetworkResponse response = error.networkResponse;

                        }
                    });
            JArray.setRetryPolicy(new DefaultRetryPolicy(MY_TIMEOUT, 0,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            ServicioJSON.getInstance().addToRequestQueue(JArray);
        } catch (JSONException e) {
            Log.e("BadEZI","Error en el try inicial del Server TOKEN");
        }
    }

    /*
    public void getArchivo(final String url, final String nombreArchivo, final Context context){

        pd = new ProgressDialog(context);
        pd.setMessage("Cargando ...");
        pd.setTitle("Consultando PDF");
        pd.setOnDismissListener(this);
        pd.setCancelable(false);

        pd.show();
        InputStreamVolleyRequest request = new InputStreamVolleyRequest(Request.Method.GET, (urlCustomersDownload+url),
                new Response.Listener<byte[]>() {
                    @Override
                    public void onResponse(byte[] response) {
                        // TODO handle the response

                    }
                }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                // TODO handle the error
                if (error instanceof NetworkError) {
                    nInstancia.Message("No puede conectarse a internet...Por favor verifica la conexión!");
                } else if (error instanceof ServerError) {
                    nInstancia.Message("No se encontro el archivo o el archivo esta dañado");
                } else if (error instanceof AuthFailureError) {
                    nInstancia.Message("Fallo en la autenticación...Por favor verifica la conexión!");
                } else if (error instanceof ParseError) {
                    nInstancia.Message("Fallo al enlazar la informacion! Por favor intentelo mas tarde!!");
                } else if (error instanceof NoConnectionError) {
                    nInstancia.Message("No puede conectarse a internet...Por favor verifica la conexión!!");
                } else if (error instanceof TimeoutError) {
                    nInstancia.Message("Se agoto el tiempo de respuesta de servidor! Por favor verifica la conexión.");
                }

                nInstancia.Exito(false);
                if(pd != null){
                    if(pd.isShowing()){
                        pd.dismiss();
                    }
                }

            }
        }, null);

        // RequestQueue mRequestQueue = Volley.newRequestQueue(getApplicationContext(), new HurlStack());
        ServicioJSON.getInstance().addToRequestQueue(request);


    }
    */

    public void getArchivo(final String url, final String nombreArchivo){
        InputStreamVolleyRequest request = new InputStreamVolleyRequest(Request.Method.GET, (urlCustomersDownload+url),"",
                new Response.Listener<byte[]>() {
                    @Override
                    public void onResponse(byte[] response) {
                        Message mng = Message.obtain();

                        try {
                            if (response != null) {
                                writeToFile(response,nombreArchivo);
                            }
                        } catch (Exception e) {

                            nInstancia.Exito(false);
                            nInstancia.message=e.getMessage();
                            if(pd != null){
                                if(pd.isShowing()){
                                    pd.dismiss();
                                }
                            }
                        }
                    }
                } ,new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                String message = "";
                NetworkResponse response = error.networkResponse;
                if(response != null && response.data != null){
                    message += response.statusCode +  " ";
                }
                if (error instanceof NetworkError) {
                    message += "No puede conectarse a internet...Por favor verifica la conexión!";
                } else if (error instanceof ParseError) {
                    message += "Fallo al enlazar la informacion! Por favor intentelo mas tarde!!";
                } else if (error instanceof NoConnectionError) {
                    message += "No puede conectarse... Por favor verifica la conexión!!";
                } else if (error instanceof TimeoutError) {
                    message += "Se agoto el tiempo de respuesta de servidor! Por favor verifica la conexión.";
                }

                nInstancia.Exito(false);
                nInstancia.Message(message);
            }
        },null){
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                headers.put("Authorization", "Bearer " + TOKEN);
                return headers;
            }
        };
        ServicioJSON.getInstance().addToRequestQueue(request);
    }

    //endregion

    //region Eventos

    @Override
    public void onDismiss(final DialogInterface dialog) {
        //Fragment dialog had been dismissed
    }

    @Override
    public void onClick(View v) {

    }


    //endregion

}
