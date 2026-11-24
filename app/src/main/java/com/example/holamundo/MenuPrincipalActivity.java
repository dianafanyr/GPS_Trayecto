package com.example.holamundo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MenuPrincipalActivity extends AppCompatActivity {
    private ListView listaDeTrayectos;
    private String[] modulos;
    private String usuarioLogueado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        // CORREGIDO: Apuntar al layout correcto de MenuPrincipalActivity
        setContentView(R.layout.activity_menu_principal);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Recibir el usuario enviado desde LoginActivity
        usuarioLogueado = getIntent().getStringExtra("USUARIO_LOGUEADO");
        if (usuarioLogueado == null || usuarioLogueado.isEmpty()) {
            usuarioLogueado = "invitado";
        }

        listaDeTrayectos = findViewById(R.id.lista_trayecto);

        modulos = new String[]{"Captura trayecto", "Lista de trayectos"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, modulos);
        listaDeTrayectos.setAdapter(adapter);

        listaDeTrayectos.setOnItemClickListener((parent, view, position, id) -> {
            if (position == 0) {
                // Abre pantalla de captura pasando el usuario autenticado
                Intent intent = new Intent(MenuPrincipalActivity.this, MainActivity.class);
                intent.putExtra("USUARIO_LOGUEADO", usuarioLogueado);
                startActivity(intent);
            } else if (position == 1) {
                // Abre la lista de trayectos pasando el usuario autenticado
                Intent intent = new Intent(MenuPrincipalActivity.this, ListaTrayectosActivity.class);
                intent.putExtra("usuario", usuarioLogueado);
                startActivity(intent);
            }
        });
    }
}


