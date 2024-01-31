package com.example.eziprensas.controller.dialogs;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.eziprensas.R;
import com.example.eziprensas.service.MainService;

public class DialogNotificacion extends DialogFragment  {
    private MainService service;
    private Context context;
    private String mns;

    public DialogNotificacion(String mns) {
        this.mns = mns;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_bad_server, container);
        getDialog().requestWindowFeature(Window.FEATURE_NO_TITLE);
        getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.GRAY));
        getDialog().setCancelable(true);

        TextView textView = view.findViewById(R.id.TVmnsD);
        textView.setText(mns);
        ImageView img = view.findViewById(R.id.imIcon);
        img.setImageResource(R.drawable.ic_notificacion);
        Button aceptar = view.findViewById(R.id.btnAceptar);
        aceptar.setVisibility(View.VISIBLE);
        aceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        return view;
    }

    @Override
    public void onAttach(Context context) {
        // TODO Auto-generated method stub
        super.onAttach(context);
        this.context = context;
    }
}
