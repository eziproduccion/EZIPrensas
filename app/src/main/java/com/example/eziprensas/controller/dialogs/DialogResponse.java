package com.example.eziprensas.controller.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.DialogFragment;

import com.example.eziprensas.R;
import com.example.eziprensas.service.MainService;


public class DialogResponse extends DialogFragment {
    private static final int LOADING = 1;
    private static final int OK = 2;
    private static final int ERROR = 3;
    private static final int PING = 4;
    private static final int OK_R = 5;
    public Dialog dialog;
    private Handler handlerDialog;
    private Runnable timeOffLoadig;
    Context context;

    public DialogResponse(Context context) {
        this.context = context;
        dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        timeOffLoadig = new Runnable() {
            public void run()
            {
                if (null != dialog && dialog.isShowing()) {
                    cancel();
                    update(true, ERROR, "Ya se tardo .... :( \n Intenta más tarde");
                }
            }
        };
        handlerDialog = new Handler();
    }

    public void update(Boolean Cancelable, final int tipo, String txtResponse) {//1:loading 2:Good 3:Bad 4:Ping
        dialog.setCancelable(Cancelable);
        try {
            switch (tipo) {
                case LOADING:
                    dialog.setContentView(R.layout.dialog_wait_server);
                    handlerDialog.postDelayed(timeOffLoadig, MainService.MY_TIMEOUT);
                    break;
                case OK:
                    dialog.setContentView(R.layout.dialog_ok_server);
                    final TextView txt = dialog.findViewById(R.id.TVmnsD);
                    txt.setText(txtResponse);
                    handlerDialog.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (null != dialog && dialog.isShowing()) {
                                cancel();
                                ((Activity) context).finish();
                            }
                        }
                    }, 3000);
                    break;
                case OK_R:
                    dialog.setContentView(R.layout.dialog_ok_server);
                    final TextView tx = dialog.findViewById(R.id.TVmnsD);
                    tx.setText(txtResponse);
                    handlerDialog.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (null != dialog && dialog.isShowing()) {
                                cancel();
                            }
                        }
                    }, 3000);
                    break;
                case ERROR:
                    dialog.setContentView(R.layout.dialog_bad_server);
                    final Button btn = dialog.findViewById(R.id.btnAceptar);
                    final TextView text = dialog.findViewById(R.id.TVmnsD);
                    btn.setVisibility(View.VISIBLE);
                    text.setText(txtResponse);
                    btn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            cancel();
                        }
                    });
                    break;
                case PING:
                    if (txtResponse.equals("1")) {
                        dialog.setContentView(R.layout.dialog_ok_server);
                        final TextView texts = dialog.findViewById(R.id.TVmnsD);
                        texts.setText("Ping Successful");
                    } else if (txtResponse.equals("0")) {
                        dialog.setContentView(R.layout.dialog_bad_server);
                        final TextView texts = dialog.findViewById(R.id.TVmnsD);
                        texts.setText("Ping Fail");
                    }
                    handlerDialog.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (null != dialog && dialog.isShowing())
                                cancel();
                        }
                    }, 4000);
                    break;
            }
            dialog.show();
        } catch (Exception e) {
           Toast.makeText(context, "Bad Dialog response", Toast.LENGTH_LONG).show();
        }

    }

    public void cancel() {
        try {
            handlerDialog.removeCallbacks(timeOffLoadig);
            dialog.dismiss();
        }catch (Exception e){
            Toast.makeText(context, "Error Cerrar Dialog", Toast.LENGTH_LONG).show();
        }
    }
}


