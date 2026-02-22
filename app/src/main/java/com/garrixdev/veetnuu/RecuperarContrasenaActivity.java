package com.garrixdev.veetnuu;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RecuperarContrasenaActivity extends AppCompatActivity {

    // ── Cards de cada paso ──────────────────────────────────────────────────
    private MaterialCardView cardPaso1, cardPaso2, cardPaso3;

    // ── Paso 1: correo ──────────────────────────────────────────────────────
    private TextInputLayout tilCorreo;
    private TextInputEditText etCorreo;

    // ── Paso 2: código ──────────────────────────────────────────────────────
    private TextInputLayout tilCodigo;
    private TextInputEditText etCodigo;
    private TextView tvCorreoEnviado, tvReenviar;
    private CountDownTimer countDownTimer;
    private boolean puedeReenviar = false;

    // ── Paso 3: nueva contraseña ────────────────────────────────────────────
    private TextInputLayout tilNuevaPassword, tilConfirmarPassword;
    private TextInputEditText etNuevaPassword, etConfirmarPassword;

    // ── Indicadores de paso ─────────────────────────────────────────────────
    private View dot1, dot2, dot3;

    // Código generado (simulado — en producción viene del backend)
    private String codigoSimulado = "123456";
    private String correoIngresado = "";

    // ───────────────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_recuperar_contrasena);

        initViews();
        setupListeners();
    }

    private void initViews() {
        cardPaso1 = findViewById(R.id.cardPaso1);
        cardPaso2 = findViewById(R.id.cardPaso2);
        cardPaso3 = findViewById(R.id.cardPaso3);

        tilCorreo    = findViewById(R.id.tilCorreo);
        etCorreo     = findViewById(R.id.etCorreo);

        tilCodigo        = findViewById(R.id.tilCodigo);
        etCodigo         = findViewById(R.id.etCodigo);
        tvCorreoEnviado  = findViewById(R.id.tvCorreoEnviado);
        tvReenviar       = findViewById(R.id.tvReenviar);

        tilNuevaPassword    = findViewById(R.id.tilNuevaPassword);
        tilConfirmarPassword = findViewById(R.id.tilConfirmarPassword);
        etNuevaPassword     = findViewById(R.id.etNuevaPassword);
        etConfirmarPassword = findViewById(R.id.etConfirmarPassword);

        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);
    }

    private void setupListeners() {
        // Atrás
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        // Limpiar errores al escribir
        etCorreo.setOnFocusChangeListener((v, f) -> { if (f) tilCorreo.setError(null); });
        etCodigo.setOnFocusChangeListener((v, f) -> { if (f) tilCodigo.setError(null); });
        etNuevaPassword.setOnFocusChangeListener((v, f) -> { if (f) tilNuevaPassword.setError(null); });
        etConfirmarPassword.setOnFocusChangeListener((v, f) -> { if (f) tilConfirmarPassword.setError(null); });

        // Paso 1 → enviar código
        findViewById(R.id.btnEnviarCodigo).setOnClickListener(v -> {
            if (validarCorreo()) {
                enviarCodigo();
            }
        });

        // Paso 2 → verificar código
        findViewById(R.id.btnVerificarCodigo).setOnClickListener(v -> {
            if (validarCodigo()) {
                irAPaso3();
            }
        });

        // Reenviar código
        tvReenviar.setOnClickListener(v -> {
            if (puedeReenviar) {
                enviarCodigo();
                Toast.makeText(this, "Código reenviado a " + correoIngresado,
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Paso 3 → restablecer contraseña
        findViewById(R.id.btnRestablecerPassword).setOnClickListener(v -> {
            if (validarNuevaPassword()) {
                restablecerPassword();
            }
        });
    }

    // ── Validaciones ────────────────────────────────────────────────────────

    private boolean validarCorreo() {
        String correo = getText(etCorreo);
        if (TextUtils.isEmpty(correo)) {
            tilCorreo.setError("Ingresa tu correo electrónico");
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            tilCorreo.setError("Correo electrónico inválido");
            return false;
        }
        tilCorreo.setError(null);
        return true;
    }

    private boolean validarCodigo() {
        String codigo = getText(etCodigo);
        if (TextUtils.isEmpty(codigo)) {
            tilCodigo.setError("Ingresa el código recibido");
            return false;
        }
        if (codigo.length() != 6) {
            tilCodigo.setError("El código debe tener 6 dígitos");
            return false;
        }
        // Verificación simulada — en producción validas contra el backend
        if (!codigo.equals(codigoSimulado)) {
            tilCodigo.setError("Código incorrecto, inténtalo de nuevo");
            return false;
        }
        tilCodigo.setError(null);
        return true;
    }

    private boolean validarNuevaPassword() {
        boolean valido = true;
        String nueva     = getText(etNuevaPassword);
        String confirmar = getText(etConfirmarPassword);

        if (TextUtils.isEmpty(nueva)) {
            tilNuevaPassword.setError("Ingresa tu nueva contraseña");
            valido = false;
        } else if (nueva.length() < 8) {
            tilNuevaPassword.setError("Mínimo 8 caracteres");
            valido = false;
        } else {
            tilNuevaPassword.setError(null);
        }

        if (TextUtils.isEmpty(confirmar)) {
            tilConfirmarPassword.setError("Confirma tu nueva contraseña");
            valido = false;
        } else if (!nueva.equals(confirmar)) {
            tilConfirmarPassword.setError("Las contraseñas no coinciden");
            valido = false;
        } else {
            tilConfirmarPassword.setError(null);
        }

        return valido;
    }

    // ── Flujo de pasos ──────────────────────────────────────────────────────

    private void enviarCodigo() {
        correoIngresado = getText(etCorreo);

        // --- Aquí llamarías a tu API para enviar el código real ---
        // tuViewModel.enviarCodigoRecuperacion(correoIngresado);

        // Actualizar texto informativo
        tvCorreoEnviado.setText("Código enviado a " + correoIngresado);

        // Mostrar paso 2
        cardPaso2.setVisibility(View.VISIBLE);
        actualizarIndicador(2);
        iniciarContadorReenvio();

        Toast.makeText(this, "Código enviado (simulado: 123456)", Toast.LENGTH_LONG).show();
    }

    private void irAPaso3() {
        // Cancelar el contador si sigue corriendo
        if (countDownTimer != null) countDownTimer.cancel();

        cardPaso3.setVisibility(View.VISIBLE);
        actualizarIndicador(3);

        // Ocultar el teclado del campo de código
        etCodigo.clearFocus();
    }

    private void restablecerPassword() {
        // --- Aquí enviarías la nueva contraseña al backend con el token del código ---
        // tuViewModel.restablecerPassword(getText(etNuevaPassword));

        Toast.makeText(this, "¡Contraseña restablecida con éxito!", Toast.LENGTH_SHORT).show();

        // Regresar al Login
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    // ── Contador de reenvío ─────────────────────────────────────────────────

    private void iniciarContadorReenvio() {
        puedeReenviar = false;
        tvReenviar.setTextColor(getResources().getColor(android.R.color.darker_gray, null));

        if (countDownTimer != null) countDownTimer.cancel();

        countDownTimer = new CountDownTimer(60_000, 1_000) {
            @Override
            public void onTick(long msRestantes) {
                long segundos = msRestantes / 1_000;
                tvReenviar.setText("Reenviar (" + segundos + "s)");
            }

            @Override
            public void onFinish() {
                puedeReenviar = true;
                tvReenviar.setText("Reenviar código");
                tvReenviar.setTextColor(0xFF2F3A5A);
            }
        }.start();
    }

    // ── Indicador de pasos ──────────────────────────────────────────────────

    /**
     * Actualiza los dots: el paso activo se alarga (24dp), los demás quedan pequeños (6dp).
     */
    private void actualizarIndicador(int paso) {
        resetDot(dot1);
        resetDot(dot2);
        resetDot(dot3);

        View dotActivo = paso == 1 ? dot1 : paso == 2 ? dot2 : dot3;
        dotActivo.getLayoutParams().width = dpToPx(24);
        dotActivo.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFF2F3A5A));
        dotActivo.requestLayout();
    }

    private void resetDot(View dot) {
        dot.getLayoutParams().width = dpToPx(6);
        dot.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFFBDBDBD));
        dot.requestLayout();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}