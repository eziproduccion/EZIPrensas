package com.example.eziprensas.interfaces;

public interface VolleyCallback {

    <T> T onSuccess(String message);

    void onError(String error);

}
