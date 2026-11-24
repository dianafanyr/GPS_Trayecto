    package com.example.holamundo;

    import android.os.Bundle;

    import android.view.View;
    import android.widget.ProgressBar;
    import android.widget.TextView;
    import android.widget.Toast;

    import android.content.Intent;
    import androidx.activity.EdgeToEdge;
    import androidx.annotation.NonNull;
    import androidx.appcompat.app.AppCompatActivity;
    import androidx.core.graphics.Insets;
    import androidx.core.view.ViewCompat;
    import androidx.core.view.WindowInsetsCompat;
    import androidx.recyclerview.widget.DividerItemDecoration;
    import androidx.recyclerview.widget.LinearLayoutManager;
    import androidx.recyclerview.widget.RecyclerView;

    import com.example.holamundo.adapter.TrayectoAdapter;
    import com.example.holamundo.dto.Trayecto;
    import com.example.holamundo.dto.TrayectosResponse;
    import com.example.holamundo.ws.WebApiAdapter;


    import retrofit2.Call;
    import retrofit2.Callback;
    import retrofit2.Response;

    public class ListaTrayectosActivity extends AppCompatActivity {

        private RecyclerView rvTrayectos;
        private ProgressBar progress;
        private TextView tvMensaje;
        private String usuario;

        @Override
        protected void onCreate(Bundle savedInstanceState) {

            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_lista_trayectos);

            rvTrayectos = findViewById(R.id.rvTrayectos);
            progress = findViewById(R.id.progress);
            tvMensaje = findViewById(R.id.tvMensaje);

            rvTrayectos.setLayoutManager(new LinearLayoutManager(this));
            rvTrayectos.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

            usuario = getIntent().getStringExtra("usuario");
            if (usuario == null) usuario = "in" +
                    "vitado";

            cargarTrayectos();
        }

        private void cargarTrayectos() {
            WebApiAdapter.getApiService()
                    .consultarTrayectos(usuario)
                    .enqueue(new Callback<TrayectosResponse>() {
                        @Override
                        public void onResponse(@NonNull Call<TrayectosResponse> call,
                                               @NonNull Response<TrayectosResponse> response) {
                            progress.setVisibility(View.GONE);
                            TrayectosResponse body = response.body();

                            if (response.isSuccessful() && body != null && body.isExito()) {
                                rvTrayectos.setAdapter(new TrayectoAdapter(body.getTrayectos(),
                                        trayecto -> abrirTrayecto(trayecto)));
                            } else {
                                mostrarMensaje("Aún no tienes trayectos registrados");
                            }
                        }

                        @Override
                        public void onFailure(@NonNull Call<TrayectosResponse> call, @NonNull Throwable t) {
                            progress.setVisibility(View.GONE);
                            mostrarMensaje("Sin conexión con el servidor");
                        }
                    });
        }

        private void mostrarMensaje(String texto) {
            tvMensaje.setText(texto);
            tvMensaje.setVisibility(View.VISIBLE);
        }

        private void abrirTrayecto(Trayecto trayecto) {
            Intent intent = new Intent(ListaTrayectosActivity.this, MapaTrayecto.class);
            intent.putExtra("usuario", usuario);
            intent.putExtra("trayecto", trayecto.getNombre());
            startActivity(intent);
        }

        @Override
        protected void onResume() {
            super.onResume();
            cargarTrayectos();
        }
    }