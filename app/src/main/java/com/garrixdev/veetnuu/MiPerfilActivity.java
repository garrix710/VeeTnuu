package com.garrixdev.veetnuu;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MiPerfilActivity extends AppCompatActivity {

    // ── Modo lectura (TextViews) ──
    private TextView tvNombreDisplay, tvNombres, tvApellidoPaterno, tvApellidoMaterno, tvTelefono;

    // ── Modo edición (TextInputLayouts + EditTexts) ──
    private TextInputLayout tilNombres, tilApellidoPaterno, tilApellidoMaterno, tilTelefono;
    private TextInputEditText etNombres, etApellidoPaterno, etApellidoMaterno, etTelefono;

    // ── Cambiar contraseña ──
    private MaterialCardView cardCambiarPassword;
    private TextInputLayout tilPasswordActual, tilPasswordNueva, tilPasswordConfirmar;
    private TextInputEditText etPasswordActual, etPasswordNueva, etPasswordConfirmar;

    // ── Botones ──
    private MaterialButton btnEditarInfo, btnGuardar;

    private boolean modoEdicion = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mi_perfil);

        initViews();
        cargarDatos();
        setupListeners();
    }

    private void initViews() {
        // Lectura
        tvNombreDisplay    = findViewById(R.id.tvNombreDisplay);
        tvNombres          = findViewById(R.id.tvNombres);
        tvApellidoPaterno  = findViewById(R.id.tvApellidoPaterno);
        tvApellidoMaterno  = findViewById(R.id.tvApellidoMaterno);
        tvTelefono         = findViewById(R.id.tvTelefono);

        // Edición
        tilNombres         = findViewById(R.id.tilNombres);
        tilApellidoPaterno = findViewById(R.id.tilApellidoPaterno);
        tilApellidoMaterno = findViewById(R.id.tilApellidoMaterno);
        tilTelefono        = findViewById(R.id.tilTelefono);

        etNombres          = findViewById(R.id.etNombres);
        etApellidoPaterno  = findViewById(R.id.etApellidoPaterno);
        etApellidoMaterno  = findViewById(R.id.etApellidoMaterno);
        etTelefono         = findViewById(R.id.etTelefono);

        // Contraseña
        cardCambiarPassword  = findViewById(R.id.cardCambiarPassword);
        tilPasswordActual    = findViewById(R.id.tilPasswordActual);
        tilPasswordNueva     = findViewById(R.id.tilPasswordNueva);
        tilPasswordConfirmar = findViewById(R.id.tilPasswordConfirmar);
        etPasswordActual     = findViewById(R.id.etPasswordActual);
        etPasswordNueva      = findViewById(R.id.etPasswordNueva);
        etPasswordConfirmar  = findViewById(R.id.etPasswordConfirmar);

        // Botones
        btnEditarInfo = findViewById(R.id.btnEditarInfo);
        btnGuardar    = findViewById(R.id.btnGuardar);
    }

    /**
     * Simula cargar datos del usuario (aquí conectarías con tu BD o ViewModel).
     */
    private void cargarDatos() {
        String nombre   = "Abigail";
        String paterno  = "Cano";
        String materno  = "Cortes";
        String telefono = "9541857556";

        tvNombreDisplay.setText(nombre);
        tvNombres.setText(nombre);
        tvApellidoPaterno.setText(paterno);
        tvApellidoMaterno.setText(materno);
        tvTelefono.setText(telefono);

        // Precarga los EditTexts para que al activar edición ya tengan el valor
        etNombres.setText(nombre);
        etApellidoPaterno.setText(paterno);
        etApellidoMaterno.setText(materno);
        etTelefono.setText(telefono);
    }

    private void setupListeners() {
        // Atrás
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        // Activar / desactivar edición
        btnEditarInfo.setOnClickListener(v -> {
            if (!modoEdicion) {
                activarModoEdicion();
            }
        });

        // Guardar cambios desde toolbar
        btnGuardar.setOnClickListener(v -> {
            if (validarCamposInfo()) {
                guardarCambiosInfo();
            }
        });

        // Mostrar / ocultar sección cambiar contraseña
        findViewById(R.id.itemCambiarPassword).setOnClickListener(v -> {
            boolean visible = cardCambiarPassword.getVisibility() == View.VISIBLE;
            cardCambiarPassword.setVisibility(visible ? View.GONE : View.VISIBLE);
        });

        // Cancelar cambio de contraseña
        findViewById(R.id.btnCancelarPassword).setOnClickListener(v -> {
            cardCambiarPassword.setVisibility(View.GONE);
            limpiarCamposPassword();
        });

        // Actualizar contraseña
        findViewById(R.id.btnActualizarPassword).setOnClickListener(v -> {
            if (validarCambioPassword()) {
                actualizarPassword();
            }
        });

        // Limpiar errores al escribir
        etNombres.setOnFocusChangeListener((v, f) -> { if (f) tilNombres.setError(null); });
        etApellidoPaterno.setOnFocusChangeListener((v, f) -> { if (f) tilApellidoPaterno.setError(null); });
        etApellidoMaterno.setOnFocusChangeListener((v, f) -> { if (f) tilApellidoMaterno.setError(null); });
        etTelefono.setOnFocusChangeListener((v, f) -> { if (f) tilTelefono.setError(null); });
        etPasswordActual.setOnFocusChangeListener((v, f) -> { if (f) tilPasswordActual.setError(null); });
        etPasswordNueva.setOnFocusChangeListener((v, f) -> { if (f) tilPasswordNueva.setError(null); });
        etPasswordConfirmar.setOnFocusChangeListener((v, f) -> { if (f) tilPasswordConfirmar.setError(null); });
    }

    /** Muestra los inputs y oculta los TextViews */
    private void activarModoEdicion() {
        modoEdicion = true;
        btnEditarInfo.setText("Cancelar");
        btnGuardar.setVisibility(View.VISIBLE);

        // Campos de nombre — alternar tv/input
        mostrarInput(tvNombres, tilNombres);
        mostrarInput(tvApellidoPaterno, tilApellidoPaterno);
        mostrarInput(tvApellidoMaterno, tilApellidoMaterno);
        mostrarInput(tvTelefono, tilTelefono);

        // Si vuelve a tocar "Cancelar"
        btnEditarInfo.setOnClickListener(v -> cancelarEdicion());
    }

    /** Revierte al modo lectura sin guardar */
    private void cancelarEdicion() {
        modoEdicion = false;
        btnEditarInfo.setText("Editar");
        btnGuardar.setVisibility(View.GONE);

        ocultarInput(tvNombres, tilNombres);
        ocultarInput(tvApellidoPaterno, tilApellidoPaterno);
        ocultarInput(tvApellidoMaterno, tilApellidoMaterno);
        ocultarInput(tvTelefono, tilTelefono);

        // Restaurar listener original
        btnEditarInfo.setOnClickListener(v -> activarModoEdicion());
    }

    private boolean validarCamposInfo() {
        boolean valido = true;

        String nombres  = getText(etNombres);
        String paterno  = getText(etApellidoPaterno);
        String materno  = getText(etApellidoMaterno);
        String telefono = getText(etTelefono);

        if (TextUtils.isEmpty(nombres)) {
            tilNombres.setError("Campo requerido");
            valido = false;
        }
        if (TextUtils.isEmpty(paterno)) {
            tilApellidoPaterno.setError("Campo requerido");
            valido = false;
        }
        if (TextUtils.isEmpty(materno)) {
            tilApellidoMaterno.setError("Campo requerido");
            valido = false;
        }
        if (TextUtils.isEmpty(telefono)) {
            tilTelefono.setError("Campo requerido");
            valido = false;
        } else if (telefono.length() != 10) {
            tilTelefono.setError("Debe tener 10 dígitos");
            valido = false;
        }

        return valido;
    }

    private void guardarCambiosInfo() {
        String nombres  = getText(etNombres);
        String paterno  = getText(etApellidoPaterno);
        String materno  = getText(etApellidoMaterno);
        String telefono = getText(etTelefono);

        // Actualizar TextViews y encabezado
        tvNombreDisplay.setText(nombres);
        tvNombres.setText(nombres);
        tvApellidoPaterno.setText(paterno);
        tvApellidoMaterno.setText(materno);
        tvTelefono.setText(telefono);

        // --- Aquí llamarías a tu API o Firebase para persistir ---
        // tuViewModel.actualizarPerfil(nombres, paterno, materno, telefono);

        cancelarEdicion();
        Toast.makeText(this, "Información actualizada", Toast.LENGTH_SHORT).show();
    }

    private boolean validarCambioPassword() {
        boolean valido = true;

        String actual    = getText(etPasswordActual);
        String nueva     = getText(etPasswordNueva);
        String confirmar = getText(etPasswordConfirmar);

        if (TextUtils.isEmpty(actual)) {
            tilPasswordActual.setError("Ingresa tu contraseña actual");
            valido = false;
        }
        if (TextUtils.isEmpty(nueva)) {
            tilPasswordNueva.setError("Ingresa la nueva contraseña");
            valido = false;
        } else if (nueva.length() < 8) {
            tilPasswordNueva.setError("Mínimo 8 caracteres");
            valido = false;
        }
        if (TextUtils.isEmpty(confirmar)) {
            tilPasswordConfirmar.setError("Confirma la nueva contraseña");
            valido = false;
        } else if (!nueva.equals(confirmar)) {
            tilPasswordConfirmar.setError("Las contraseñas no coinciden");
            valido = false;
        }

        return valido;
    }

    private void actualizarPassword() {
        // --- Aquí verificarías la contraseña actual con tu backend ---
        // tuViewModel.cambiarPassword(getText(etPasswordActual), getText(etPasswordNueva));

        limpiarCamposPassword();
        cardCambiarPassword.setVisibility(View.GONE);
        Toast.makeText(this, "Contraseña actualizada correctamente", Toast.LENGTH_SHORT).show();
    }

    private void limpiarCamposPassword() {
        etPasswordActual.setText("");
        etPasswordNueva.setText("");
        etPasswordConfirmar.setText("");
        tilPasswordActual.setError(null);
        tilPasswordNueva.setError(null);
        tilPasswordConfirmar.setError(null);
    }

    // ── Helpers de visibilidad ──────────────────────

    private void mostrarInput(TextView tv, TextInputLayout til) {
        tv.setVisibility(View.GONE);
        til.setVisibility(View.VISIBLE);
    }

    private void ocultarInput(TextView tv, TextInputLayout til) {
        tv.setVisibility(View.VISIBLE);
        til.setVisibility(View.GONE);
        til.setError(null);
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}