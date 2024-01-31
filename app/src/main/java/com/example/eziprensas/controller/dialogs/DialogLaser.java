package com.example.eziprensas.controller.dialogs;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.eziprensas.R;
import com.example.eziprensas.interfaces.ReturnQr;


public class DialogLaser extends DialogFragment {
    private Context context,scanner;
    ReturnQr interfaceDialog;

    @Override
    public void onAttach(Context context) {
        // TODO Auto-generated method stub
        super.onAttach(context);
        this.context = context;
    }

    public DialogLaser(Context scanner) {
        this.scanner = scanner;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        ((Activity) scanner).finish();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_laser, container);
        getDialog().requestWindowFeature(Window.FEATURE_NO_TITLE);
        getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        getDialog().setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                if(event.getAction()== KeyEvent.ACTION_MULTIPLE) {
                    interfaceDialog = (ReturnQr) context;
                    interfaceDialog.getLaser(event.getCharacters());
                    return true;
                }
                return false;
            }
        });
        return view;
    }

}
