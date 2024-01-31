package com.example.eziprensas.service;

import android.util.Base64;


import com.example.eziprensas.BuildConfig;

import java.nio.charset.StandardCharsets;

public class KeySecurity {
//Poner en base 32 el token
    public String encrypt(String data){
        String var = Base64.encodeToString(BuildConfig.ACCESS_TOKEN.getBytes(StandardCharsets.UTF_8), Base64.DEFAULT)+ Base64.encodeToString(data.getBytes(StandardCharsets.UTF_8), Base64.DEFAULT)+"";
        String encrypt="";
        for (int x=var.length()-1;x>=0;x--)
            encrypt+=var.charAt(x);
        return encrypt;
    }
    public String decrypt(String data){
        String decrypt="";
        for (int x = data.length()- Base64.encodeToString(BuildConfig.ACCESS_TOKEN.getBytes(StandardCharsets.UTF_8), Base64.DEFAULT).length(); x>=0; x--)
            decrypt+=data.charAt(x);
        return decrypt;
    }
    public String GetJsonBase (String data){
        return Base64.encodeToString(data.getBytes(StandardCharsets.UTF_8), Base64.DEFAULT);
    }
}
