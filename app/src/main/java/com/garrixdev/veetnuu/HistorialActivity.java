package com.garrixdev.veetnuu;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class HistorialActivity extends AppCompatActivity {

    private RecyclerView rvAlertasRecibidas, rvAlertasEnviadas;
    private View layoutVacioRecibidas, layoutVacioEnviadas;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        inicializarVistas();
        configurarBottomNavigation();
        cargarHistorial();
    }

    private void inicializarVistas() {
        rvAlertasRecibidas   = findViewById(R.id.rvAlertasRecibidas);
        rvAlertasEnviadas    = findViewById(R.id.rvAlertasEnviadas);
        layoutVacioRecibidas = findViewById(R.id.layoutVacioRecibidas);
        layoutVacioEnviadas  = findViewById(R.id.layoutVacioEnviadas);
        bottomNavigation     = findViewById(R.id.bottomNavigation);

        rvAlertasRecibidas.setLayoutManager(new LinearLayoutManager(this));
        rvAlertasEnviadas.setLayoutManager(new LinearLayoutManager(this));
    }

    private void cargarHistorial() {
        // ── Alertas recibidas ──────────────────────────────────────────────
        // Reemplaza con tu llamada real a la API o Firebase
        List<AlertaItem> recibidas = new ArrayList<>();
        recibidas.add(new AlertaItem("Maria Lopez", "Necesito tu ayuda", "Hace 5 min", "recibida"));
        recibidas.add(new AlertaItem("Carlos Ruiz", "Necesito tu ayuda", "Hace 12 min", "recibida"));

        if (recibidas.isEmpty()) {
            layoutVacioRecibidas.setVisibility(View.VISIBLE);
            rvAlertasRecibidas.setVisibility(View.GONE);
        } else {
            layoutVacioRecibidas.setVisibility(View.GONE);
            rvAlertasRecibidas.setVisibility(View.VISIBLE);
            rvAlertasRecibidas.setAdapter(new AlertaAdapter(recibidas, item -> {
                Intent intent = new Intent(this, DetalleAlertaActivity.class);
                intent.putExtra("nombre",  item.getNombre());
                intent.putExtra("mensaje", item.getMensaje());
                intent.putExtra("hora",    item.getHora());
                intent.putExtra("tipo",    item.getTipo());
                startActivity(intent);
            }));
        }

        // ── Alertas enviadas ───────────────────────────────────────────────
        List<AlertaItem> enviadas = new ArrayList<>();
        enviadas.add(new AlertaItem("Yo", "Enviaste una alerta", "Hace 1 hora", "enviada"));

        if (enviadas.isEmpty()) {
            layoutVacioEnviadas.setVisibility(View.VISIBLE);
            rvAlertasEnviadas.setVisibility(View.GONE);
        } else {
            layoutVacioEnviadas.setVisibility(View.GONE);
            rvAlertasEnviadas.setVisibility(View.VISIBLE);
            rvAlertasEnviadas.setAdapter(new AlertaAdapter(enviadas, item -> {
                Intent intent = new Intent(this, DetalleAlertaActivity.class);
                intent.putExtra("nombre",  item.getNombre());
                intent.putExtra("mensaje", item.getMensaje());
                intent.putExtra("hora",    item.getHora());
                intent.putExtra("tipo",    item.getTipo());
                startActivity(intent);
            }));
        }
    }

    private void configurarBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_history);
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
                return true;//Ya estás en esta vista
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, PerfilActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}