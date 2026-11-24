package com.example.holamundo;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import dto.CoordenadaResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.example.holamundo.ws.WebApiAdapter;

public class MainActivity extends AppCompatActivity {

    private static final long INTERVALO_MS = 10000; // Envío cada 10 segundos

    // Componentes visuales
    private EditText etTrayecto;
    private Button btnComenzar;
    private TextView tvEstado;
    private TextView tvUltimaCoordenada;

    // GPS y control
    private FusedLocationProviderClient clienteUbicacion;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;
    private boolean capturando = false;
    private String usuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Enlace con la interfaz XML
        etTrayecto = findViewById(R.id.etTrayecto);
        btnComenzar = findViewById(R.id.btnComenzar);
        tvEstado = findViewById(R.id.textView4);
        tvUltimaCoordenada = findViewById(R.id.textView6);

        // 2. Obtener usuario (por defecto 'invitado' si no proviene de Login)
        usuario = getIntent().getStringExtra("usuario");
        if (usuario == null || usuario.isEmpty()) {
            usuario = "invitado";
        }

        // 3. Inicializar el sensor de GPS
        clienteUbicacion = LocationServices.getFusedLocationProviderClient(this);

        locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, INTERVALO_MS)
                .setMinUpdateIntervalMillis(INTERVALO_MS / 2)
                .build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location ubicacion = locationResult.getLastLocation();
                if (ubicacion != null) {
                    double lat = ubicacion.getLatitude();
                    double lng = ubicacion.getLongitude();

                    tvUltimaCoordenada.setText("Lat: " + lat + " | Lng: " + lng);
                    enviarCoordenada(lat, lng);


                }


            }

        };

        // 4. Acción del botón Comenzar/Detener
        btnComenzar.setOnClickListener(v -> {
            if (capturando) {
                detenerCaptura();
            } else {
                validarYComenzar();
            }
        });
        // Dentro de onCreate() en tu ActivityTrayecto.java
        String usuarioLogueado = getIntent().getStringExtra("USUARIO_LOGUEADO");

        if (usuarioLogueado != null && !usuarioLogueado.isEmpty()) {
            this.usuario = usuarioLogueado; // Asigna el usuario a tu variable global
        } else {
            this.usuario = "invitado"; // Valor por defecto en caso de prueba
        }

        // 5. Prevenir la salida accidental de la app mientras se rastrea
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (capturando) {
                    Toast.makeText(MainActivity.this, "No cierres la app o el trayecto se cancelará", Toast.LENGTH_LONG).show();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void validarYComenzar() {
        String nombreTrayecto = etTrayecto.getText().toString().trim();
        if (nombreTrayecto.isEmpty()) {
            Toast.makeText(this, "Por favor escribe el nombre del trayecto", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }

        iniciarCaptura();
    }

    private void iniciarCaptura() {
        try {
            clienteUbicacion.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
            capturando = true;
            btnComenzar.setText("Detener Captura");
            etTrayecto.setEnabled(false);
            tvEstado.setText("Estado: Capturando ubicación...");
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    private void detenerCaptura() {
        clienteUbicacion.removeLocationUpdates(locationCallback);
        capturando = false;
        btnComenzar.setText("Comenzar");
        etTrayecto.setEnabled(true);
        tvEstado.setText("Estado: Captura detenida");
    }

    private void enviarCoordenada(double latitud, double longitud) {
        String trayecto = etTrayecto.getText().toString().trim();

        Call<CoordenadaResponse> call = WebApiAdapter.getApiService().guardarCoordenada(usuario, trayecto, latitud, longitud);

        call.enqueue(new Callback<CoordenadaResponse>() {
            @Override
            public void onResponse(Call<CoordenadaResponse> call, Response<CoordenadaResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    CoordenadaResponse res = response.body();
                    if (res.isGuardado()) {
                        tvEstado.setText("Guardado en HostGator (ID: " + res.getTrayectoId() + ")");
                    } else {
                        tvEstado.setText("Mensaje: " + res.getMensaje());
                    }
                } else {
                    tvEstado.setText("Error en respuesta del servidor");
                }
            }

            @Override
            public void onFailure(Call<CoordenadaResponse> call, Throwable t) {
                tvEstado.setText("Error de red: " + t.getMessage());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (capturando) {
            clienteUbicacion.removeLocationUpdates(locationCallback);
        }
    }
}
