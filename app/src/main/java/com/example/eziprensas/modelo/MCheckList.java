package com.example.eziprensas.modelo;

public class MCheckList {

    private String idMaterial,idCheckList,descripcion,respuesta;
    private float valorMinimo,valorMaximo;
    private  int idTipoCheck;

    public MCheckList( int idTipoCheck, String idMaterial, String idCheckList, String descripcion,float valorMinimo,float valorMaximo,String respuesta) {

        this.idTipoCheck = idTipoCheck;
        this.idMaterial = idMaterial;
        this.idCheckList = idCheckList;
        this.descripcion = descripcion;
        this.respuesta=respuesta;
        this.valorMaximo=valorMaximo;
        this.valorMinimo=valorMinimo;

    }

    public float getvalorMaximo() {
        return valorMaximo;
    }

    public void setvalorMaximo(float valorMaximo) {
        this.valorMaximo = valorMaximo;
    }


    public float getvalorMinimo() {
        return valorMinimo;
    }

    public void setvalorMinimo(float valorMinimo) {
        this.valorMinimo = valorMinimo;
    }

    public int getidTipoCheck() {
        return idTipoCheck;
    }

    public void setidTipoCheck(int idTipoCheck) {
        this.idTipoCheck = idTipoCheck;
    }

    public String getidMaterial() {
        return idMaterial;
    }

    public void setidMaterial(String idMaterial) {
        this.idMaterial = idMaterial;
    }

    public String getidCheckList() {
        return idCheckList;
    }

    public void setidCheckList(String idCheckList) {
        this.idCheckList = idCheckList;
    }

    public String getdescripcion() {
        return descripcion;
    }

    public void setdescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getrespuesta() {
        return respuesta;
    }

    public void setrespuesta(String respuesta) {
        this.respuesta = respuesta;
    }




}
