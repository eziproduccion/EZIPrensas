package com.example.eziprensas;

public class DataModel {

    private int id;
    private String nombre;


    public DataModel(int id, String nombre) {
        this.id=id;
        this.nombre=nombre;
    }

    public void setId(int id){
        this.id=id;
    }

    public int getId(){
        return  id;
    }


    public void setNombre(String nombre){
        this.nombre=nombre;
    }

    public String getNombre(){
        return  nombre;
    }
}
