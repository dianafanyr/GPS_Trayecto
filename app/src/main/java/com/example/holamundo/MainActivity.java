package com.example.holamundo;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText etTrayecto;
    private Button btnComenzar;
    private TextView tvEstado;
    private TextView tvUltimaCoordenada;

    private boolean capturando = false;
    private String usuario;

    private final ActivityResultLauncher<String[]> permisosLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    (Map<String, Boolean> resultado) -> {
                        if (tienePermisoUbicacion()) {
                            arrancarServicio();
                        } else {
                            Toast.makeText(this,
                                    "Debes conceder el permiso de ubicación para iniciar el trayecto",
                                    Toast.LENGTH_LONG).show();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etTrayecto = findViewById(R.id.etTrayecto);
        btnComenzar = findViewById(R.id.btnComenzar);
        tvEstado = findViewById(R.id.textView4);
        tvUltimaCoordenada = findViewById(R.id.textView6);

        String usuarioLogueado = getIntent().getStringExtra("USUARIO_LOGUEADO");
        String usuarioExtra = getIntent().getStringExtra("usuario");

        if (usuarioLogueado != null && !usuarioLogueado.trim().isEmpty()) {
            usuario = usuarioLogueado.trim();
        } else if (usuarioExtra != null && !usuarioExtra.trim().isEmpty()) {
            usuario = usuarioExtra.trim();
        } else {
            usuario = "invitado";
        }

        btnComenzar.setOnClickListener(v -> {
            if (capturando) {
                detenerServicio();
            } else {
                validarPermisosEIniciar();
            }
        });
    }

    private boolean tienePermisoUbicacion() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean tienePermisoNotificaciones() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true;
        }
        return ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void validarPermisosEIniciar() {
        String nombreTrayecto = etTrayecto.getText().toString().trim();
        if (nombreTrayecto.isEmpty()) {
            Toast.makeText(this, "Por favor escribe el nombre del trayecto", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> permisosFaltantes = new ArrayList<>();
        if (!tienePermisoUbicacion()) {
            permisosFaltantes.add(Manifest.permission.ACCESS_FINE_LOCATION);
            permisosFaltantes.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        }
        if (!tienePermisoNotificaciones()) {
            permisosFaltantes.add(Manifest.permission.POST_NOTIFICATIONS);
        }

        if (!permisosFaltantes.isEmpty()) {
            permisosLauncher.launch(permisosFaltantes.toArray(new String[0]));
        } else {
            arrancarServicio();
        }
    }

    private void arrancarServicio() {
        String nombreTrayecto = etTrayecto.getText().toString().trim();

        Intent intent = new Intent(this, CapturaService.class);
        intent.putExtra(CapturaService.EXTRA_USUARIO, usuario);
        intent.putExtra(CapturaService.EXTRA_TRAYECTO, nombreTrayecto);

        ContextCompat.startForegroundService(this, intent);

        capturando = true;
        btnComenzar.setText("Detener Captura");
        etTrayecto.setEnabled(false);
        tvEstado.setText("Estado: Capturando en segundo plano...");
        tvUltimaCoordenada.setText("Revisa la notificación para ver los puntos enviados");
    }

    private void detenerServicio() {
        stopService(new Intent(this, CapturaService.class));

        capturando = false;
        btnComenzar.setText("Comenzar");
        etTrayecto.setEnabled(true);
        tvEstado.setText("Estado: Captura detenida");
    }
}