package com.example.holamundo.dto;

import com.google.gson.annotations.SerializedName;

import java.util.Date;

public class Trayecto {
    @SerializedName("id")
    private int id;

    @SerializedName("usuario")
    private String usuario;

    @SerializedName("nombre")
    private String nombre;

    @SerializedName("creado_en")
    private String creadoEn;

    public Trayecto() {}

    public int getId() { return id; }
    public String getUsuario() { return usuario; }
    public String getNombre() { return nombre; }
    public String getCreadoEn() { return creadoEn; }
}
