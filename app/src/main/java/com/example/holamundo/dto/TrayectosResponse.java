package com.example.holamundo.dto;

import com.google.gson.annotations.SerializedName;
import com.google.android.gms.common.api.Result;

import java.util.List;

public class TrayectosResponse {

    @SerializedName("exito")
    private boolean exito;

    @SerializedName("trayectos")
    private List<Trayecto> trayectos;

    public TrayectosResponse() {}

    public boolean isExito() { return exito; }
    public List<Trayecto> getTrayectos() { return trayectos; }
}
