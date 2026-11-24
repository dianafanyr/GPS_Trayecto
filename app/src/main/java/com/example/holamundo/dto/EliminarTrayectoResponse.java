package com.example.holamundo.dto;
import com.google.gson.annotations.SerializedName;
public class EliminarTrayectoResponse {




        @SerializedName("eliminado")
        private boolean eliminado;

        @SerializedName("mensaje")
        private String mensaje;

        public boolean isEliminado() {
            return eliminado;
        }

        public String getMensaje() {
            return mensaje;
        }
    }

