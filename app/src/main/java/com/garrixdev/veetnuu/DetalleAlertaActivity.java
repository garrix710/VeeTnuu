package com.garrixdev.veetnuu;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class DetalleAlertaActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Recibir datos del Intent
        String nombre  = getIntent().getStringExtra("nombre");
        String mensaje = getIntent().getStringExtra("mensaje");
        String hora    = getIntent().getStringExtra("hora");
        String tipo    = getIntent().getStringExtra("tipo");

        // Por ahora solo mostramos un texto simple
        // Cuando me pidas la vista completa la desarrollamos aqui
        TextView tv = new TextView(this);
        tv.setText("Detalle de: " + nombre);
        tv.setTextSize(20f);
        tv.setPadding(40, 80, 40, 40);
        setContentView(tv);
    }
}