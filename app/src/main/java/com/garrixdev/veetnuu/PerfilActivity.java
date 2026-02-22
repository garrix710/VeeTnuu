package com.garrixdev.veetnuu;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class PerfilActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        configurarBottomNavigation();

        // Flecha → Mi Perfil
        findViewById(R.id.btnMiPerfil).setOnClickListener(v ->
                startActivity(new Intent(this, MiPerfilActivity.class)));

        // Flecha → Contactos de Emergencia
        findViewById(R.id.btnContactos).setOnClickListener(v ->
                startActivity(new Intent(this, ContactosActivity.class)));

        // Flecha → Preferencias
        findViewById(R.id.btnPreferencias).setOnClickListener(v ->
                startActivity(new Intent(this, PreferenciasActivity.class)));

        // Cerrar sesion (toolbar)
        findViewById(R.id.btnCerrarSesion).setOnClickListener(v -> cerrarSesion());

        // Cerrar sesion (boton inferior)
        findViewById(R.id.btnLogout).setOnClickListener(v -> cerrarSesion());
    }

    private void configurarBottomNavigation() {
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);

        // Seleccionar el icono de perfil al entrar
        bottomNavigation.setSelectedItemId(R.id.nav_profile);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, InicioActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_alerts) {
                startActivity(new Intent(this, AlertasActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_history) {
                startActivity(new Intent(this, HistorialActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                return true;
            }
            return false;
        });
    }

    private void cerrarSesion() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}