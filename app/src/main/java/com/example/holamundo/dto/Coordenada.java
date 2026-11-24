package com.example.holamundo.dto;

import com.google.gson.annotations.SerializedName;

import java.util.Date;
import java.util.List;

public class Coordenada {
    @SerializedName("latitud")
    private double latitud;

    @SerializedName("longitud")
    private double longitud;

    @SerializedName("lat")
    private double lat;

    @SerializedName("lng")
    private double lng;

    public Coordenada() {}

    public double getLatitud() { return latitud; }
    public double getLongitud() { return longitud; }
    public double getLat() { return lat; }
    public double getLng() { return lng; }
}
