package com.example.eziprensas.recycler;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eziprensas.R;
import com.example.eziprensas.modelo.MCheckList;
import java.util.List;

public class AdapterCheckList extends RecyclerView.Adapter<AdapterCheckList.MyViewHolder> {

    Context context;
    List<MCheckList> list;


    public AdapterCheckList(Context contex,List<MCheckList> list) {
        this.context = contex;
        this.list = list;
    }


    @NonNull
    @Override
    public AdapterCheckList.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        final View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.modelochecklist, parent, false);
        final AdapterCheckList.MyViewHolder vHolder = new AdapterCheckList.MyViewHolder(view);
        return vHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull AdapterCheckList.MyViewHolder holder, @SuppressLint("RecyclerView") int position) {

        if(list.get(position).getidTipoCheck()==1){
           holder.Respuesta.setVisibility(View.GONE);
        }
        else {
            holder.chk.setVisibility(View.GONE);
        }
        holder.pregunta.setText(list.get(position).getdescripcion());



        holder.Respuesta.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                float valor;
                try {
                    valor = Float.parseFloat(s.toString());
                    if (valor >= list.get(position).getvalorMinimo() && valor <= list.get(position).getvalorMaximo()){
                        holder.lay.setBackgroundColor(Color.parseColor("#94cf7d"));
                    }
                    else {
                        holder.lay.setBackgroundColor(Color.parseColor("#ff7777"));
                    }
                }
                catch(Exception ex) {
                    holder.lay.setBackgroundColor(Color.TRANSPARENT);
                }

                list.get(position).setrespuesta(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {

            }

        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView pregunta;
        EditText Respuesta;
        CheckBox chk;
        LinearLayout lay;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            pregunta=itemView.findViewById(R.id.pregunta);
            Respuesta=itemView.findViewById(R.id.txtRespuesta);
            chk=itemView.findViewById(R.id.chk);
            lay=itemView.findViewById(R.id.layPregunta);
        }



    }

    public boolean validaDatos() {



        boolean valido=false;
        String respuesta;
        float valor;

        if(list!=null) {
            for (int i = 0; i < list.size(); i++) {
                MCheckList dat = list.get(i);
                if(dat.getidTipoCheck()==2){
                    respuesta=dat.getrespuesta();
                    try {
                        valor = Float.parseFloat(respuesta);
                        if (valor >= dat.getvalorMinimo() && valor <= dat.getvalorMaximo()){
                            valido=true;
                        }
                        else {
                            valido=false;
                            dat.setrespuesta("");
                        }
                    }
                    catch(Exception ex) {
                        valido=false;
                        dat.setrespuesta("");
                    }
                }
            }
        }

        return valido;
    }
}

