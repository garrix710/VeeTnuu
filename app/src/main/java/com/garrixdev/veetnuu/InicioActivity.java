package com.garrixdev.veetnuu;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.List;
import java.util.Locale;

public class InicioActivity extends AppCompatActivity {

    private static final int PERMISO_UBICACION = 1001;

    // Vistas
    private MapView mapView;
    private TextView tvUbicacion;
    private MaterialToolbar toolbar;
    private BottomNavigationView bottomNavigation;

    // Ubicacion
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private Marker marcadorActual;
    private Location ultimaUbicacion;

    // ── Ciclo de vida ─────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // IMPORTANTE: configurar OSMDroid antes de setContentView
        Configuration.getInstance().load(
                this,
                getSharedPreferences("osm_prefs", MODE_PRIVATE)
        );
        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_inicio);
        Log.d("TEST", "InicioActivity cargado");

        inicializarVistas();
        configurarToolbar();
        configurarMapa();
        configurarLocationCallback();
        pedirPermisoYEmpezar();


        MaterialToolbar toolbar = findViewById(R.id.toolbarInicio);
        setSupportActionBar(toolbar);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {

                return true; //Ya estás en esta vista

            } else if (id == R.id.nav_profile) {

                Log.d("TEST", "CLICK EN PERFIL");
                startActivity(new Intent(this, PerfilActivity.class));
                finish();
                return true;

            } else if (id == R.id.nav_history) {

                startActivity(new Intent(this, HistorialActivity.class));
                finish();
                return true;

            } else if (id == R.id.nav_alerts) {

                startActivity(new Intent(this, AlertasActivity.class));
                finish();
                return true;
            }

            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
        if (tienePermisoUbicacion()) iniciarUbicacion();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
        fusedLocationClient.removeLocationUpdates(locationCallback);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mapView.onDetach();
    }

    // ── Inicializacion ────────────────────────────────────────────────────────

    private void inicializarVistas() {
        mapView          = findViewById(R.id.mapView);
        tvUbicacion      = findViewById(R.id.tvUbicacion);
        toolbar          = findViewById(R.id.toolbarInicio);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
    }

    private void configurarToolbar() {
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v ->
                Toast.makeText(this, "Perfil", Toast.LENGTH_SHORT).show()
        );
    }

    private void configurarMapa() {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(17.0);
        mapView.getZoomController().setVisibility(
                org.osmdroid.views.CustomZoomButtonsController.Visibility.SHOW_AND_FADEOUT
        );
    }



    private void configurarLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult result) {
                Location location = result.getLastLocation();
                if (location == null) return;
                ultimaUbicacion = location;
                actualizarMapa(location);
                actualizarEtiqueta(location);
            }
        };
    }

    // ── Mapa y etiqueta ───────────────────────────────────────────────────────

    private void actualizarMapa(Location location) {
        GeoPoint punto = new GeoPoint(location.getLatitude(), location.getLongitude());

        mapView.getController().animateTo(punto);

        if (marcadorActual != null) {
            mapView.getOverlays().remove(marcadorActual);
        }

        marcadorActual = new Marker(mapView);
        marcadorActual.setPosition(punto);
        marcadorActual.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marcadorActual.setTitle("Estoy aqui");

        mapView.getOverlays().add(marcadorActual);
        mapView.invalidate();
    }

    private void actualizarEtiqueta(Location location) {
        new Thread(() -> {
            try {
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                List<Address> lista = geocoder.getFromLocation(
                        location.getLatitude(), location.getLongitude(), 1
                );

                String texto;
                if (lista != null && !lista.isEmpty()) {
                    Address dir = lista.get(0);
                    String thoroughfare = dir.getThoroughfare() != null ? dir.getThoroughfare() : "";
                    String subThoroughfare = dir.getSubThoroughfare() != null ? dir.getSubThoroughfare() : "";
                    String calle = (thoroughfare + " " + subThoroughfare).trim();
                    String subLocality = dir.getSubLocality() != null ? dir.getSubLocality() : "";
                    String locality = dir.getLocality() != null ? dir.getLocality() : "";
                    String colonia = !subLocality.isEmpty() ? subLocality : locality;

                    texto = !calle.isEmpty()
                            ? calle + ", " + colonia
                            : String.format(Locale.getDefault(), "%.5f, %.5f",
                            location.getLatitude(), location.getLongitude());
                } else {
                    texto = String.format(Locale.getDefault(), "%.5f, %.5f",
                            location.getLatitude(), location.getLongitude());
                }

                String finalTexto = texto;
                runOnUiThread(() -> tvUbicacion.setText(finalTexto));

            } catch (Exception e) {
                String coords = String.format(Locale.getDefault(), "%.5f, %.5f",
                        location.getLatitude(), location.getLongitude());
                runOnUiThread(() -> tvUbicacion.setText(coords));
            }
        }).start();
    }

    // ── Emergencia ────────────────────────────────────────────────────────────

    public void enviarUbicacionEmergencia() {
        if (ultimaUbicacion == null) {
            Toast.makeText(this, "Aun no se obtiene tu ubicacion", Toast.LENGTH_SHORT).show();
            return;
        }

        String url     = "https://maps.google.com/?q=" + ultimaUbicacion.getLatitude()
                + "," + ultimaUbicacion.getLongitude();
        String mensaje = "Necesito ayuda. Mi ubicacion actual: " + url;

        String[] contactos = {"+521234567890", "+529876543210"};

        try {
            android.telephony.SmsManager smsManager = android.telephony.SmsManager.getDefault();
            for (String numero : contactos) {
                smsManager.sendTextMessage(numero, null, mensaje, null, null);
            }
            Toast.makeText(this, "Ubicacion enviada a tus contactos", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error al enviar SMS: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // ── Permisos ──────────────────────────────────────────────────────────────

    private void pedirPermisoYEmpezar() {
        if (!tienePermisoUbicacion()) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    PERMISO_UBICACION
            );
        } else {
            iniciarUbicacion();
        }
    }

    private void iniciarUbicacion() {
        LocationRequest request = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 4000L)
                .setMinUpdateIntervalMillis(2000L)
                .build();

        if (tienePermisoUbicacion()) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return;
            }
            fusedLocationClient.requestLocationUpdates(request, locationCallback, getMainLooper());
        }
    }

    private boolean tienePermisoUbicacion() {
        return ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISO_UBICACION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                iniciarUbicacion();
            } else {
                Toast.makeText(
                        this,
                        "Se necesita permiso de ubicacion para continuar",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }


}