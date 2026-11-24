package com.example.holamundo;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;


import com.example.holamundo.model.LoginResponse;
import com.example.holamundo.ws.WebApiAdapter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsuario, etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_login);

            etUsuario = findViewById(R.id.etUsuario);
            etPassword = findViewById(R.id.etPassword);
            btnLogin = findViewById(R.id.btnLogin);

            btnLogin.setOnClickListener(v -> realizarLogin());
        } catch (Exception e) {
            Toast.makeText(this, "Error al iniciar: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void realizarLogin() {
        String usuario = etUsuario.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (usuario.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        Call<LoginResponse> call = WebApiAdapter.getApiService().validarLogin(usuario, password);
        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse res = response.body();
                    Toast.makeText(LoginActivity.this, res.getMensaje(), Toast.LENGTH_SHORT).show();

                    if (res.isExito()) {
                        // Pasar a la pantalla principal enviando el usuario autenticado
                        Intent intent = new Intent(LoginActivity.this, MenuPrincipalActivity.class);
                        intent.putExtra("USUARIO_LOGUEADO", res.getUsuario());
                        startActivity(intent);
                        //finish(); // Cierra el login para no volver atrás
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "Error de respuesta del servidor", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Error de red o conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}