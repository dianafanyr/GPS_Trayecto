package com.example.holamundo.model;


import com.google.gson.annotations.SerializedName;

public class LoginResponse {

    @SerializedName("exito")
    private boolean exito;

    @SerializedName("mensaje")
    private String mensaje;

    @SerializedName("usuario")
    private String usuario;

    public boolean isExito() { return exito; }
    public String getMensaje() { return mensaje; }
    public String getUsuario() { return usuario; }
}