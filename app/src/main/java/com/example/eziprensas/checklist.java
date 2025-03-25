package com.example.eziprensas;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import com.example.eziprensas.modelo.MCheckList;
import com.example.eziprensas.recycler.AdapterCheckList;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class checklist extends AppCompatActivity {

    JSONArray checklist = new JSONArray();

    private ArrayList<MCheckList> listCampos;
    private AdapterCheckList adapterCheckList;
    private RecyclerView rvItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checklist);


        try {
            checklist = new JSONArray(getIntent().getExtras().getString("check"));
           } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        cargaChecks();

    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent();
        setResult(0,intent);
        finish();
    }

    private void cargaChecks(){


        listCampos = new ArrayList<>();
        rvItem=findViewById(R.id.RVCheck);
        rvItem.setLayoutManager(new LinearLayoutManager(checklist.this));
        JSONObject item;
        try {

        for (int i = 0; i < checklist.length(); i++) {

            item = new JSONObject(checklist.getJSONObject(i).toString());
            listCampos.add(new MCheckList(
                    item.getInt("idTipoCheck"),
                    (item.getString("IdMaterial")),
                    (item.getString("idCheckList")),
                    (item.getString("Descripcion")),
                    (Float.parseFloat(item.getString("ValorMinimo"))),
                    (Float.parseFloat(item.getString("ValorMaximo"))),
                    item.getString("respuesta")));
        }

        adapterCheckList = new AdapterCheckList(getApplicationContext(),listCampos);
        rvItem.setAdapter(adapterCheckList);

        } catch (JSONException e) {
            Log.e("BadEZI", "Error JSON: TRYCATCH-TRAZABILIDAD");
            finish();
        }


    }

    public void onClick(View view) {

        if(adapterCheckList.validaDatos()){

            try {

            JSONObject obj;

            for (int aux=0; aux < checklist.length();aux++){
                obj= checklist.getJSONObject(aux);
                obj.put("respuesta",listCampos.get(aux).getrespuesta());
              }
            }catch (JSONException ex){
                finish();
            }

            Intent intent=new Intent();
            intent.putExtra("code",checklist.toString());
            setResult(1,intent);
            finish();
        }


    }
}