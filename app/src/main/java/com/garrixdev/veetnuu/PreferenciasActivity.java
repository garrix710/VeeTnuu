package com.garrixdev.veetnuu;

import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.switchmaterial.SwitchMaterial;

public class PreferenciasActivity extends AppCompatActivity {

    private SwitchMaterial switchUbicacion, switchUbicacionFondo,
            switchAlertas, switchNotificaciones;

    private CardView dialogPoliticas;
    private TextView tvDialogTitulo, tvContenidoDialog, tvVersion;

    // ── Textos legales ───────────────────────────────────────────────────────

    private static final String TEXTO_POLITICAS =
            "POLÍTICA DE PRIVACIDAD\n\n" +
                    "Última actualización: enero 2025\n\n" +
                    "1. INFORMACIÓN QUE RECOPILAMOS\n\n" +
                    "VeeTnu recopila los siguientes datos para brindar el servicio:\n\n" +
                    "• Nombre completo y datos de contacto.\n" +
                    "• Número de teléfono.\n" +
                    "• Dirección de correo electrónico.\n" +
                    "• Datos de ubicación en tiempo real (GPS).\n" +
                    "• Información de contactos de emergencia registrados.\n\n" +
                    "2. USO DE LA UBICACIÓN\n\n" +
                    "VeeTnu accede a tu ubicación geográfica con los siguientes fines:\n\n" +
                    "• Detectar automáticamente situaciones de emergencia.\n" +
                    "• Compartir tu posición con tus contactos de emergencia cuando se active una alerta.\n" +
                    "• Registrar rutas de seguridad cuando el usuario lo solicite.\n\n" +
                    "La ubicación puede ser recopilada incluso cuando la app está en segundo plano, " +
                    "únicamente si el usuario ha otorgado explícitamente este permiso. Puedes " +
                    "revocar este acceso en cualquier momento desde Ajustes de tu dispositivo.\n\n" +
                    "3. COMPARTIR INFORMACIÓN\n\n" +
                    "No vendemos ni compartimos tu información personal con terceros, excepto:\n\n" +
                    "• Con tus contactos de emergencia registrados, al activarse una alerta.\n" +
                    "• Con autoridades competentes cuando la ley lo requiera.\n\n" +
                    "4. SEGURIDAD\n\n" +
                    "Implementamos medidas de seguridad técnicas y organizativas para proteger " +
                    "tu información contra accesos no autorizados, pérdida o alteración.\n\n" +
                    "5. TUS DERECHOS\n\n" +
                    "Tienes derecho a acceder, rectificar y eliminar tus datos personales " +
                    "en cualquier momento desde la sección Mi Perfil o contactándonos.\n\n" +
                    "6. CONTACTO\n\n" +
                    "Para cualquier duda sobre esta política escríbenos a: privacidad@veetnuu.com";

    private static final String TEXTO_TERMINOS =
            "TÉRMINOS Y CONDICIONES\n\n" +
                    "Última actualización: enero 2025\n\n" +
                    "1. ACEPTACIÓN\n\n" +
                    "Al usar VeeTnu aceptas estos términos. Si no estás de acuerdo, " +
                    "por favor no utilices la aplicación.\n\n" +
                    "2. USO DEL SERVICIO\n\n" +
                    "VeeTnu es una aplicación de seguridad personal. Te comprometes a:\n\n" +
                    "• Proporcionar información veraz al registrarte.\n" +
                    "• No usar la app para fines ilegales o fraudulentos.\n" +
                    "• No generar alertas de emergencia falsas de forma intencional.\n" +
                    "• Mantener seguras tus credenciales de acceso.\n\n" +
                    "3. PERMISOS REQUERIDOS\n\n" +
                    "Para el correcto funcionamiento de VeeTnu necesitamos:\n\n" +
                    "• Permiso de ubicación precisa (GPS).\n" +
                    "• Permiso de ubicación en segundo plano (opcional, para detección automática).\n" +
                    "• Permiso de notificaciones para alertas de emergencia.\n" +
                    "• Permiso de llamadas para contactar a emergencias.\n\n" +
                    "4. LIMITACIÓN DE RESPONSABILIDAD\n\n" +
                    "VeeTnu es una herramienta de apoyo a la seguridad personal. No garantizamos " +
                    "tiempos de respuesta de autoridades ni la disponibilidad continua del servicio " +
                    "en zonas sin cobertura de datos.\n\n" +
                    "5. MODIFICACIONES\n\n" +
                    "Podemos actualizar estos términos en cualquier momento. Te notificaremos " +
                    "dentro de la app cuando haya cambios importantes.\n\n" +
                    "6. CONTACTO\n\n" +
                    "¿Tienes preguntas? Escríbenos a: soporte@veetnuu.com";

    // ────────────────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_preferencias);

        initViews();
        cargarVersion();
        setupListeners();
    }

    private void initViews() {
        switchUbicacion       = findViewById(R.id.switchUbicacion);
        switchUbicacionFondo  = findViewById(R.id.switchUbicacionFondo);
        switchAlertas         = findViewById(R.id.switchAlertas);
        switchNotificaciones  = findViewById(R.id.switchNotificaciones);

        dialogPoliticas      = findViewById(R.id.dialogPoliticas);
        tvDialogTitulo       = findViewById(R.id.tvDialogTitulo);
        tvContenidoDialog    = findViewById(R.id.tvContenidoDialog);
        tvVersion            = findViewById(R.id.tvVersion);
    }

    /** Obtiene la versión real del build automáticamente */
    private void cargarVersion() {
        try {
            String version = getPackageManager()
                    .getPackageInfo(getPackageName(), 0).versionName;
            tvVersion.setText(version);
        } catch (PackageManager.NameNotFoundException e) {
            tvVersion.setText("1.0.0");
        }
    }

    private void setupListeners() {
        // Atrás
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        // Si se desactiva ubicación principal, también desactivar segundo plano
        switchUbicacion.setOnCheckedChangeListener((btn, checked) -> {
            if (!checked) {
                switchUbicacionFondo.setChecked(false);
                switchUbicacionFondo.setEnabled(false);
            } else {
                switchUbicacionFondo.setEnabled(true);
            }
            // Aquí guardarías la preferencia: SharedPreferences o ViewModel
            // prefs.edit().putBoolean("ubicacion", checked).apply();
        });

        switchUbicacionFondo.setOnCheckedChangeListener((btn, checked) -> {
            // prefs.edit().putBoolean("ubicacion_fondo", checked).apply();
        });

        switchAlertas.setOnCheckedChangeListener((btn, checked) -> {
            // prefs.edit().putBoolean("alertas", checked).apply();
        });

        switchNotificaciones.setOnCheckedChangeListener((btn, checked) -> {
            // prefs.edit().putBoolean("notificaciones", checked).apply();
        });

        // Abrir política de privacidad
        findViewById(R.id.btnPoliticas).setOnClickListener(v ->
                mostrarDialog("Política de Privacidad", TEXTO_POLITICAS));

        // Abrir términos y condiciones
        findViewById(R.id.btnTerminos).setOnClickListener(v ->
                mostrarDialog("Términos y Condiciones", TEXTO_TERMINOS));

        // Cerrar dialog
        findViewById(R.id.btnCerrarDialog).setOnClickListener(v -> cerrarDialog());
        findViewById(R.id.btnAceptarDialog).setOnClickListener(v -> cerrarDialog());

        // Cerrar al tocar el fondo oscuro del overlay
        dialogPoliticas.setOnClickListener(v -> cerrarDialog());
    }

    private void mostrarDialog(String titulo, String contenido) {
        tvDialogTitulo.setText(titulo);
        tvContenidoDialog.setText(contenido);
        dialogPoliticas.setVisibility(View.VISIBLE);
    }

    private void cerrarDialog() {
        dialogPoliticas.setVisibility(View.GONE);
    }

    /** Cierra el dialog al presionar atrás en el dispositivo si está abierto */
    @Override
    public void onBackPressed() {
        if (dialogPoliticas.getVisibility() == View.VISIBLE) {
            cerrarDialog();
        } else {
            super.onBackPressed();
        }
    }
}