package com.example.holamundo.ws;

import  com.example.holamundo.dto.DetalleTrayectoResponse;
import com.example.holamundo.dto.EliminarTrayectoResponse;
import com.example.holamundo.dto.TrayectosResponse;
import com.example.holamundo.model.LoginResponse;

import dto.CoordenadaResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;



    public interface WebApiService {

        @FormUrlEncoded
        @POST("login.php")
        Call<LoginResponse> validarLogin(
                @Field("usuario") String usuario,
                @Field("password") String password
        );

            // Tus otros métodos (guardarCoordenada, etc.) continúan igual abajo...

        @GET("guardar_coordenada.php")
        Call<CoordenadaResponse> guardarCoordenada(
                @Query("usuario") String usuario,
                @Query("trayecto") String trayecto,
                @Query("latitud") double latitud,
                @Query("longitud") double longitud
        );

        // OP CION 1: Si vas a consultar pasando usuario y nombre del trayecto ("008")
        @GET("obtener_coordenadas.php")
        Call<DetalleTrayectoResponse> ConsultaDetalleTrayecto(
                @Query("usuario") String usuario,
                @Query("trayecto") String trayecto
        );
        @GET("listar_trayectos.php")
        Call<TrayectosResponse> consultarTrayectos(
                @Query("usuario") String usuario
        );
        @GET("eliminar_trayecto.php")
        Call<EliminarTrayectoResponse> eliminarTrayecto(
                @Query("usuario") String usuario,
                @Query("trayecto") String trayecto
        );

    }

