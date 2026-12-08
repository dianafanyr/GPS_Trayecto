package com.example.holamundo;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.location.Location;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

import com.example.holamundo.ws.WebApiAdapter;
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

public class CapturaService extends Service {

    public static final String EXTRA_USUARIO = "extra_usuario";
    public static final String EXTRA_TRAYECTO = "extra_trayecto";

    private static final String CANAL_ID = "canal_gps360";
    private static final int NOTIFICACION_ID = 101;
    private static final long INTERVALO_MS = 10000; // Envío cada 10 segundos

    private NotificationManager manager;
    private FusedLocationProviderClient clienteUbicacion;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;

    private String usuario = "invitado";
    private String trayecto = "Trayecto";
    private int puntosEnviados = 0;
    private boolean capturando = false;

    @Override
    public void onCreate() {
        super.onCreate();
        manager = getSystemService(NotificationManager.class);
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
                    enviarCoordenada(lat, lng);
                }
            }
        };

        crearCanal();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String u = intent.getStringExtra(EXTRA_USUARIO);
            String t = intent.getStringExtra(EXTRA_TRAYECTO);
            if (u != null && !u.trim().isEmpty()) {
                usuario = u.trim();
            }
            if (t != null && !t.trim().isEmpty()) {
                trayecto = t.trim();
            }
        }

        Notification notificacion = crearNotificacion();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICACION_ID, notificacion,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
        } else {
            startForeground(NOTIFICACION_ID, notificacion);
        }

        iniciarCaptura();
        return START_STICKY;
    }

    private void iniciarCaptura() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            Log.e("GPS360", "Permiso de ubicación no concedido. Se detiene el servicio.");
            stopSelf();
            return;
        }

        if (capturando) {
            clienteUbicacion.removeLocationUpdates(locationCallback);
        }

        try {
            clienteUbicacion.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
            capturando = true;
        } catch (SecurityException e) {
            Log.e("GPS360", "Error de permisos al solicitar ubicación", e);
            stopSelf();
        }
    }

    private void enviarCoordenada(double latitud, double longitud) {
        Call<CoordenadaResponse> call = WebApiAdapter.getApiService()
                .guardarCoordenada(usuario, trayecto, latitud, longitud);

        call.enqueue(new Callback<CoordenadaResponse>() {
            @Override
            public void onResponse(Call<CoordenadaResponse> call, Response<CoordenadaResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    CoordenadaResponse res = response.body();
                    if (res.isGuardado()) {
                        puntosEnviados++;
                        manager.notify(NOTIFICACION_ID, crearNotificacion());
                        Log.d("GPS360", trayecto + " · " + puntosEnviados + " puntos enviados (ID: " + res.getTrayectoId() + ")");
                    } else {
                        Log.w("GPS360", "Respuesta del servidor: " + res.getMensaje());
                    }
                } else {
                    Log.e("GPS360", "Error en respuesta del servidor");
                }
            }

            @Override
            public void onFailure(Call<CoordenadaResponse> call, Throwable t) {
                Log.e("GPS360", "Error de red: " + t.getMessage(), t);
            }
        });
    }

    @Override
    public void onDestroy() {
        if (clienteUbicacion != null && locationCallback != null) {
            clienteUbicacion.removeLocationUpdates(locationCallback);
        }
        capturando = false;
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void crearCanal() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    CANAL_ID, "GPS 360", NotificationManager.IMPORTANCE_LOW);
            canal.setDescription("Captura de ubicación en segundo plano");
            manager.createNotificationChannel(canal);
        }
    }

    private Notification crearNotificacion() {
        Intent abrir = new Intent(this, MainActivity.class);
        PendingIntent pendiente = PendingIntent.getActivity(
                this, 0, abrir, PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CANAL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setContentTitle("GPS 360 activo")
                .setContentText(trayecto + " · " + puntosEnviados + " puntos enviados")
                .setContentIntent(pendiente)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .build();
    }
}