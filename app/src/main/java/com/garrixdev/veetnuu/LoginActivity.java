package com.garrixdev.veetnuu;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class LoginActivity extends AppCompatActivity {

    Button ingresar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ingresar = findViewById(R.id.btnIngresar);

        ingresar.setOnClickListener(v -> {

            Intent intent = new Intent(LoginActivity.this, PerfilActivity.class);
            startActivity(intent);

            // Para que no regrese al login al presionar atrás
            finish();
        });

        // Olvidaste tu contrasena
        TextView tvOlvidePassword = findViewById(R.id.tvOlvidePassword);
        tvOlvidePassword.setOnClickListener(v -> {
            // Aqui abres la vista de recuperar contrasena
            startActivity(new Intent(this, RecuperarContrasenaActivity.class));
        });

// Registrarse
        MaterialButton btnRegistrarse = findViewById(R.id.btnRegistrarse);
        btnRegistrarse.setOnClickListener(v -> {
            startActivity(new Intent(this, RegistroActivity.class));
        });
    }
}