package com.example.holamundo.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class DetalleTrayectoResponse {
    @SerializedName("exito")
    private boolean exito;

    @SerializedName("coordenadas")
    private List<Coordenada> coordenadas;

    public DetalleTrayectoResponse() {}

    public boolean isExito() { return exito; }
    public List<Coordenada> getCoordenadas() { return coordenadas; }
}
