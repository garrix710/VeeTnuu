package com.garrixdev.veetnuu;

import android.content.Intent;
import android.location.Geocoder;
import android.location.Address;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONObject;

public class AlertasActivity extends AppCompatActivity {

    // Vistas
    private MapView mapView;
    private TextView tvNombreUsuario, tvHoraAlerta, tvUbicacionAlerta;
    private ImageView imgPerfil;
    private BottomNavigationView bottomNavigation;

    // Mapa
    private Marker marcadorUsuario;
    private Polyline rutaPolyline;
    private List<GeoPoint> puntosRuta = new ArrayList<>();

    // Datos de la alerta — estos llegan desde el Intent o Firebase
    private String usuarioId;
    private String nombreUsuario;
    private String fotoUrl;

    // Timer para polling de ubicacion a tu API
    private Timer timerUbicacion;

    private static final String TAG = "AlertasActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().load(
                this,
                getSharedPreferences("osm_prefs", MODE_PRIVATE)
        );
        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_alertas);

        // Recibir datos de la notificacion push
        usuarioId   = getIntent().getStringExtra("usuarioId");
        nombreUsuario = getIntent().getStringExtra("nombreUsuario");
        fotoUrl     = getIntent().getStringExtra("fotoUrl");

        inicializarVistas();
        configurarToolbar();
        configurarMapa();
        configurarBottomNavigation();
        cargarDatosPerfil();
        iniciarSeguimientoUbicacion();
    }

    // ── Inicializacion ────────────────────────────────────────────────────────

    private void inicializarVistas() {
        mapView            = findViewById(R.id.mapViewAlerta);
        tvNombreUsuario    = findViewById(R.id.tvNombreUsuario);
        tvHoraAlerta       = findViewById(R.id.tvHoraAlerta);
        tvUbicacionAlerta  = findViewById(R.id.tvUbicacionAlerta);
        imgPerfil          = findViewById(R.id.imgPerfil);
        bottomNavigation   = findViewById(R.id.bottomNavigation);
    }

    private void configurarToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbarAlertas);
        setSupportActionBar(toolbar);
    }

    private void configurarMapa() {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(17.0);
        mapView.getZoomController().setVisibility(
                org.osmdroid.views.CustomZoomButtonsController.Visibility.SHOW_AND_FADEOUT
        );

        // Inicializar la polyline de ruta
        rutaPolyline = new Polyline();
        rutaPolyline.getOutlinePaint().setColor(android.graphics.Color.parseColor("#E53935"));
        rutaPolyline.getOutlinePaint().setStrokeWidth(8f);
        mapView.getOverlays().add(rutaPolyline);
    }

    private void configurarBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_alerts);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, InicioActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_alerts) {
                return true;
            } else if (id == R.id.nav_history) {
                startActivity(new Intent(this, HistorialActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, PerfilActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }

    // ── Perfil del usuario ────────────────────────────────────────────────────

    private void cargarDatosPerfil() {
        // Mostrar hora de la alerta
        String hora = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
        tvHoraAlerta.setText("Alerta recibida a las " + hora);

        // Si llegaron datos por Intent los usamos directamente
        if (nombreUsuario != null && !nombreUsuario.isEmpty()) {
            tvNombreUsuario.setText(nombreUsuario);
        }

        if (fotoUrl != null && !fotoUrl.isEmpty()) {
            // Cargar foto con Glide (agrega la dependencia si no la tienes)
            Glide.with(this)
                    .load(fotoUrl)
                    .circleCrop()
                    .placeholder(R.drawable.user_icon)
                    .into(imgPerfil);
        } else if (usuarioId != null) {
            // Buscar foto en Firebase Storage
            cargarFotoDesdeFirebase();
        }

        // Si no llego el nombre, buscarlo en Firestore
        if (nombreUsuario == null && usuarioId != null) {
            cargarNombreDesdeFirestore();
        }
    }

    private void cargarFotoDesdeFirebase() {
        StorageReference ref = FirebaseStorage.getInstance()
                .getReference("perfiles/" + usuarioId + ".jpg");
        ref.getDownloadUrl().addOnSuccessListener(uri ->
                Glide.with(this)
                        .load(uri)
                        .circleCrop()
                        .placeholder(R.drawable.user_icon)
                        .into(imgPerfil)
        ).addOnFailureListener(e ->
                Log.e(TAG, "No se encontro foto: " + e.getMessage())
        );
    }

    private void cargarNombreDesdeFirestore() {
        FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(usuarioId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String nombre = doc.getString("nombre");
                        if (nombre != null) tvNombreUsuario.setText(nombre);
                    }
                });
    }

    // ── Ubicacion en tiempo real con tu API ───────────────────────────────────

    private void iniciarSeguimientoUbicacion() {
        timerUbicacion = new Timer();
        timerUbicacion.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                consultarUbicacionDesdeApi();
            }
        }, 0, 4000); // cada 4 segundos
    }

    private void consultarUbicacionDesdeApi() {
        new Thread(() -> {
            try {
                // Cambia esta URL por la de tu API real
                String url = "https://tu-api.com/ubicacion/" + usuarioId;

                OkHttpClient client = new OkHttpClient();
                Request request = new Request.Builder().url(url).build();
                Response response = client.newCall(request).execute();

                if (response.isSuccessful() && response.body() != null) {
                    String json = response.body().string();
                    JSONObject obj = new JSONObject(json);

                    double lat = obj.getDouble("lat");
                    double lng = obj.getDouble("lng");

                    runOnUiThread(() -> actualizarPosicion(lat, lng));
                }

            } catch (Exception e) {
                Log.e(TAG, "Error al consultar API: " + e.getMessage());
            }
        }).start();
    }

    private void actualizarPosicion(double lat, double lng) {
        GeoPoint punto = new GeoPoint(lat, lng);

        // Mover camara
        mapView.getController().animateTo(punto);

        // Actualizar marcador
        if (marcadorUsuario != null) {
            mapView.getOverlays().remove(marcadorUsuario);
        }
        marcadorUsuario = new Marker(mapView);
        marcadorUsuario.setPosition(punto);
        marcadorUsuario.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marcadorUsuario.setTitle(nombreUsuario != null ? nombreUsuario : "Usuario");
        mapView.getOverlays().add(marcadorUsuario);

        // Agregar punto a la ruta
        puntosRuta.add(punto);
        rutaPolyline.setPoints(puntosRuta);

        mapView.invalidate();

        // Actualizar etiqueta de ubicacion
        actualizarEtiqueta(lat, lng);
    }

    private void actualizarEtiqueta(double lat, double lng) {
        new Thread(() -> {
            try {
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                List<Address> lista = geocoder.getFromLocation(lat, lng, 1);
                String texto;
                if (lista != null && !lista.isEmpty()) {
                    Address dir = lista.get(0);
                    String calle = ((dir.getThoroughfare() != null ? dir.getThoroughfare() : "")
                            + " " + (dir.getSubThoroughfare() != null ? dir.getSubThoroughfare() : "")).trim();
                    String colonia = dir.getSubLocality() != null ? dir.getSubLocality() : dir.getLocality() != null ? dir.getLocality() : "";
                    texto = !calle.isEmpty() ? calle + ", " + colonia
                            : String.format(Locale.getDefault(), "%.5f, %.5f", lat, lng);
                } else {
                    texto = String.format(Locale.getDefault(), "%.5f, %.5f", lat, lng);
                }
                String finalTexto = texto;
                runOnUiThread(() -> tvUbicacionAlerta.setText(finalTexto));
            } catch (Exception e) {
                runOnUiThread(() -> tvUbicacionAlerta.setText(
                        String.format(Locale.getDefault(), "%.5f, %.5f", lat, lng)));
            }
        }).start();
    }

    // ── Ciclo de vida ─────────────────────────────────────────────────────────

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timerUbicacion != null) timerUbicacion.cancel();
        mapView.onDetach();
    }
}