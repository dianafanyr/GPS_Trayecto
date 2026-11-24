package com.example.holamundo;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import com.example.holamundo.dto.Coordenada;
import com.example.holamundo.dto.DetalleTrayectoResponse;
import android.widget.Button;
import android.widget.Toast;
import com.example.holamundo.dto.EliminarTrayectoResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.holamundo.ws.WebApiAdapter;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.List;

// IMPORTACIÓN CORRECTA DE RETROFIT


public class MapaTrayecto extends AppCompatActivity {
    private MapView mapa;
    private TextView tvResumen;
    private String usuario;
    private String trayecto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 1. ASIGNAR USER AGENT PERSONALIZADO UNICO (OBLIGATORIO ANTES DE SETCONTENTVIEW)
        org.osmdroid.config.IConfigurationProvider config = Configuration.getInstance();
        config.setUserAgentValue("MiAppRutaPro/1.0 (Android OS)");

        // 2. FORZAR RUTA DE CACHÉ INTERNA LIMPIA
        config.setOsmdroidBasePath(getCacheDir());
        config.setOsmdroidTileCache(getCacheDir());

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mapa_trayecto);
        Button btnEliminar = findViewById(R.id.btnEliminar);
        btnEliminar.setOnClickListener(v -> eliminarTrayectoActual());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Recuperar parámetros pasados desde la lista o asignación por defecto
        if (getIntent().hasExtra("trayecto")) {
            trayecto = getIntent().getStringExtra("trayecto");
        } else {
            trayecto = "008";
        }

        if (getIntent().hasExtra("usuario")) {
            usuario = getIntent().getStringExtra("usuario");
        } else {
            usuario = "invitado";
        }

        TextView tvTitulo1 = findViewById(R.id.tvTitulo1);
        tvTitulo1.setText(trayecto);
        tvResumen = findViewById(R.id.tvResumen);

        // Inicialización del Mapa
        mapa = findViewById(R.id.mapa);
        mapa.setTileSource(TileSourceFactory.MAPNIK);
        mapa.setMultiTouchControls(true);
        mapa.getController().setZoom(15.0);

        GeoPoint centro = new GeoPoint(19.1645, -98.4025);
        mapa.getController().setCenter(centro);

        Marker marcador = new Marker(mapa);
        marcador.setPosition(centro);
        marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marcador.setTitle("Huejotzingo");
        marcador.setSnippet("Punto Inicial");
        mapa.getOverlays().add(marcador);
        mapa.invalidate();

        // LLAMADA AL MÉTODO PARA Cargar DATOS DE RETROFIT
        cargarCoordenadas();




    }

    private void eliminarTrayectoActual() {
        WebApiAdapter.getApiService()
                .eliminarTrayecto(usuario, trayecto)
                .enqueue(new Callback<EliminarTrayectoResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<EliminarTrayectoResponse> call,
                                           @NonNull Response<EliminarTrayectoResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isEliminado()) {
                            Toast.makeText(MapaTrayecto.this, "Trayecto eliminado", Toast.LENGTH_SHORT).show();
                            finish(); // Regresa a ListaTrayectosActivity
                        } else {
                            Toast.makeText(MapaTrayecto.this, "El trayecto no existe", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<EliminarTrayectoResponse> call, @NonNull Throwable t) {
                        Toast.makeText(MapaTrayecto.this, "Sin conexión con el servidor", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapa != null) mapa.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapa != null) mapa.onPause();
    }

    private void cargarCoordenadas() {
        WebApiAdapter.getApiService().ConsultaDetalleTrayecto(usuario, trayecto).enqueue(new Callback<DetalleTrayectoResponse>() {
            @Override
            public void onResponse(@NonNull Call<DetalleTrayectoResponse> call, @NonNull Response<DetalleTrayectoResponse> response) {
                DetalleTrayectoResponse body = response.body();

                // Validamos que la respuesta no sea nula y usando tu método isExito()
                if (body != null && body.isExito()) {
                    // Usamos el getter de tu DTO para obtener la lista de puntos
                    List<Coordenada> lista = body.getCoordenadas();

                    if (lista != null && !lista.isEmpty()) {
                        dibujarTrayecto(lista);
                    } else {
                        tvResumen.setText("Este trayecto no contiene coordenadas.");
                    }
                } else {
                    tvResumen.setText("Este trayecto no está disponible.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<DetalleTrayectoResponse> call, @NonNull Throwable t) {
                tvResumen.setText("Error al conectar: " + t.getMessage());
            }
        });
    }

    private void dibujarTrayecto(List<Coordenada> coord) {
        if (mapa == null || coord == null || coord.isEmpty()) return;

        // 1. Borra el marcador fijo inicial de Huejotzingo
        mapa.getOverlays().clear();

        // 2. Convierte las coordenadas recibidas a GeoPoint
        List<GeoPoint> puntos = new ArrayList<>();
        for (Coordenada c : coord) {
            puntos.add(new GeoPoint(c.getLatitud(), c.getLongitud()));
        }

        // 3. Dibuja la línea azul del trayecto
        Polyline linea = new Polyline();
        linea.setPoints(puntos);
        linea.getOutlinePaint().setColor(Color.parseColor("#1565c0"));
        linea.getOutlinePaint().setStrokeWidth(10f);
        mapa.getOverlays().add(linea);

        // 4. Marcador de INICIO en la primera coordenada
        GeoPoint puntoInicio = puntos.get(0);
        Marker marcadorInicio = new Marker(mapa);
        marcadorInicio.setPosition(puntoInicio);
        marcadorInicio.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marcadorInicio.setTitle("Inicio");
        marcadorInicio.setSnippet(trayecto);
        mapa.getOverlays().add(marcadorInicio);

        // 5. Marcador de FIN en la última coordenada (si hay más de un punto)
        if (puntos.size() > 1) {
            GeoPoint puntoFin = puntos.get(puntos.size() - 1);
            Marker marcadorFin = new Marker(mapa);
            marcadorFin.setPosition(puntoFin);
            marcadorFin.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marcadorFin.setTitle("Fin");
            marcadorFin.setSnippet(trayecto);
            mapa.getOverlays().add(marcadorFin);
        }

        // 6. Centra la cámara en el inicio de la ruta y refresca el mapa
        mapa.getController().setZoom(17.0);
        mapa.getController().setCenter(puntoInicio);
        mapa.invalidate();

        tvResumen.setText("Trayecto con " + coord.size() + " puntos cargados.");
    }

}


