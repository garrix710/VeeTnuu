package com.garrixdev.veetnuu;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegistroActivity extends AppCompatActivity {

    // Campos del formulario
    private TextInputLayout tilNombres, tilApellidoPaterno, tilApellidoMaterno,
            tilTelefono, tilCorreo, tilPassword, tilConfirmarPassword;

    private TextInputEditText etNombres, etApellidoPaterno, etApellidoMaterno,
            etTelefono, etCorreo, etPassword, etConfirmarPassword;

    private MaterialButton btnSiguiente;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro);

        initViews();
        setupListeners();
    }

    private void initViews() {
        // TextInputLayouts (para mostrar errores)
        tilNombres            = findViewById(R.id.tilNombres);
        tilApellidoPaterno    = findViewById(R.id.tilApellidoPaterno);
        tilApellidoMaterno    = findViewById(R.id.tilApellidoMaterno);
        tilTelefono           = findViewById(R.id.tilTelefono);
        tilCorreo             = findViewById(R.id.tilCorreo);
        tilPassword           = findViewById(R.id.tilPassword);
        tilConfirmarPassword  = findViewById(R.id.tilConfirmarPassword);

        // EditTexts (para leer valores)
        etNombres            = findViewById(R.id.etNombres);
        etApellidoPaterno    = findViewById(R.id.etApellidoPaterno);
        etApellidoMaterno    = findViewById(R.id.etApellidoMaterno);
        etTelefono           = findViewById(R.id.etTelefono);
        etCorreo             = findViewById(R.id.etCorreo);
        etPassword           = findViewById(R.id.etPassword);
        etConfirmarPassword  = findViewById(R.id.etConfirmarPassword);

        btnSiguiente = findViewById(R.id.btnSiguiente);
    }

    private void setupListeners() {
        // Botón atrás
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        // Limpiar errores al escribir
        etNombres.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) tilNombres.setError(null); });
        etApellidoPaterno.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) tilApellidoPaterno.setError(null); });
        etApellidoMaterno.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) tilApellidoMaterno.setError(null); });
        etTelefono.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) tilTelefono.setError(null); });
        etCorreo.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) tilCorreo.setError(null); });
        etPassword.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) tilPassword.setError(null); });
        etConfirmarPassword.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) tilConfirmarPassword.setError(null); });

        // Botón siguiente
        btnSiguiente.setOnClickListener(v -> {
            if (validarFormulario()) {
                pasarAContactoEmergencia();
            }
        });
    }

    /**
     * Valida todos los campos del formulario.
     * Retorna true si todo está correcto, false si hay algún error.
     */
    private boolean validarFormulario() {
        boolean valido = true;

        String nombres           = getText(etNombres);
        String apellidoPaterno   = getText(etApellidoPaterno);
        String apellidoMaterno   = getText(etApellidoMaterno);
        String telefono          = getText(etTelefono);
        String correo            = getText(etCorreo);
        String password          = getText(etPassword);
        String confirmarPassword = getText(etConfirmarPassword);

        // Nombres
        if (TextUtils.isEmpty(nombres)) {
            tilNombres.setError("Ingresa tu nombre");
            valido = false;
        } else if (nombres.length() < 2) {
            tilNombres.setError("Nombre demasiado corto");
            valido = false;
        }

        // Apellido paterno
        if (TextUtils.isEmpty(apellidoPaterno)) {
            tilApellidoPaterno.setError("Ingresa tu apellido paterno");
            valido = false;
        }

        // Apellido materno
        if (TextUtils.isEmpty(apellidoMaterno)) {
            tilApellidoMaterno.setError("Ingresa tu apellido materno");
            valido = false;
        }

        // Teléfono
        if (TextUtils.isEmpty(telefono)) {
            tilTelefono.setError("Ingresa tu número de teléfono");
            valido = false;
        } else if (telefono.length() != 10) {
            tilTelefono.setError("El número debe tener 10 dígitos");
            valido = false;
        }

        // Correo
        if (TextUtils.isEmpty(correo)) {
            tilCorreo.setError("Ingresa tu correo electrónico");
            valido = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            tilCorreo.setError("Correo electrónico inválido");
            valido = false;
        }

        // Contraseña
        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Ingresa una contraseña");
            valido = false;
        } else if (password.length() < 8) {
            tilPassword.setError("La contraseña debe tener al menos 8 caracteres");
            valido = false;
        }

        // Confirmar contraseña
        if (TextUtils.isEmpty(confirmarPassword)) {
            tilConfirmarPassword.setError("Confirma tu contraseña");
            valido = false;
        } else if (!password.equals(confirmarPassword)) {
            tilConfirmarPassword.setError("Las contraseñas no coinciden");
            valido = false;
        }

        return valido;
    }

    /**
     * Navega a ContactoEmergenciaActivity pasando los datos del usuario.
     */
    private void pasarAContactoEmergencia() {
        Intent intent = new Intent(this, ContactoEmergenciaActivity.class);

        // Pasamos los datos para usarlos al guardar el registro completo
        intent.putExtra("nombres",          getText(etNombres));
        intent.putExtra("apellidoPaterno",  getText(etApellidoPaterno));
        intent.putExtra("apellidoMaterno",  getText(etApellidoMaterno));
        intent.putExtra("telefono",         getText(etTelefono));
        intent.putExtra("correo",           getText(etCorreo));
        intent.putExtra("password",         getText(etPassword));

        startActivity(intent);
    }

    /** Helper para obtener texto limpio de un EditText */
    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}