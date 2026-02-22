package com.garrixdev.veetnuu;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class ContactoEmergenciaActivity extends AppCompatActivity {

    private LinearLayout contenedorContactos;
    private MaterialButton btnAgregarContacto, btnFinalizar;
    private TextView tvSaltar;

    // Lista que guarda las vistas de cada tarjeta de contacto
    private final List<View> tarjetasContacto = new ArrayList<>();

    // Datos del usuario recibidos desde RegistroActivity
    private String nombres, apellidoPaterno, apellidoMaterno, telefono, correo, password;

    private final String[] opcionesParentesco = {
            "Madre", "Padre", "Hermano/a", "Esposo/a",
            "Pareja", "Hijo/a", "Abuelo/a", "Tío/a",
            "Primo/a", "Amigo/a", "Otro"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_contacto_emergencia);

        recibirDatos();
        initViews();
        setupListeners();

        // Agregamos una tarjeta inicial vacía para que el usuario
        // vea el formulario de inmediato sin tener que pulsar el botón
        agregarTarjetaContacto();
    }

    private void recibirDatos() {
        Intent intent = getIntent();
        nombres         = intent.getStringExtra("nombres");
        apellidoPaterno = intent.getStringExtra("apellidoPaterno");
        apellidoMaterno = intent.getStringExtra("apellidoMaterno");
        telefono        = intent.getStringExtra("telefono");
        correo          = intent.getStringExtra("correo");
        password        = intent.getStringExtra("password");
    }

    private void initViews() {
        contenedorContactos = findViewById(R.id.contenedorContactos);
        btnAgregarContacto  = findViewById(R.id.btnAgregarContacto);
        btnFinalizar        = findViewById(R.id.btnFinalizar);
        tvSaltar            = findViewById(R.id.tvSaltar);
    }

    private void setupListeners() {
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        btnAgregarContacto.setOnClickListener(v -> agregarTarjetaContacto());

        btnFinalizar.setOnClickListener(v -> {
            if (validarTodosLosContactos()) {
                finalizarRegistro();
            }
        });

        // Saltar: navega sin guardar contactos
        tvSaltar.setOnClickListener(v -> finalizarRegistro());
    }

    /**
     * Infla una nueva tarjeta de contacto y la agrega al contenedor dinámico.
     * Cada tarjeta tiene: Nombre, Parentesco (dropdown) y Teléfono.
     * Si hay más de una tarjeta, muestra el botón de eliminar.
     */
    private void agregarTarjetaContacto() {
        // Inflamos la tarjeta desde el layout reutilizable
        View tarjeta = LayoutInflater.from(this)
                .inflate(R.layout.item_contacto_emergencia, contenedorContactos, false);

        // Número de contacto para el título (Contacto 1, Contacto 2, etc.)
        int numero = tarjetasContacto.size() + 1;
        TextView tvNumeroContacto = tarjeta.findViewById(R.id.tvNumeroContacto);
        tvNumeroContacto.setText("Contacto " + numero);

        // Configurar dropdown de parentesco
        AutoCompleteTextView etParentesco = tarjeta.findViewById(R.id.etParentesco);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, opcionesParentesco);
        etParentesco.setAdapter(adapter);
        etParentesco.setOnClickListener(v -> etParentesco.showDropDown());
        etParentesco.setOnItemClickListener((parent, view, position, id) -> {
            TextInputLayout til = tarjeta.findViewById(R.id.tilParentesco);
            til.setError(null);
        });

        // Botón eliminar esta tarjeta
        MaterialButton btnEliminar = tarjeta.findViewById(R.id.btnEliminarContacto);
        btnEliminar.setOnClickListener(v -> eliminarTarjeta(tarjeta));

        // Agregar al contenedor y a la lista
        contenedorContactos.addView(tarjeta);
        tarjetasContacto.add(tarjeta);

        // Actualizar visibilidad del botón eliminar en todas las tarjetas
        actualizarBotonesEliminar();
    }

    /**
     * Elimina una tarjeta del contenedor y la lista,
     * luego renumera los títulos restantes.
     */
    private void eliminarTarjeta(View tarjeta) {
        contenedorContactos.removeView(tarjeta);
        tarjetasContacto.remove(tarjeta);
        renumerarTarjetas();
        actualizarBotonesEliminar();
    }

    /** Renumera los títulos "Contacto 1", "Contacto 2"... tras eliminar una tarjeta */
    private void renumerarTarjetas() {
        for (int i = 0; i < tarjetasContacto.size(); i++) {
            TextView tv = tarjetasContacto.get(i).findViewById(R.id.tvNumeroContacto);
            tv.setText("Contacto " + (i + 1));
        }
    }

    /**
     * El botón eliminar solo es visible cuando hay más de una tarjeta,
     * para evitar que el usuario elimine todas.
     */
    private void actualizarBotonesEliminar() {
        boolean mostrar = tarjetasContacto.size() > 1;
        for (View tarjeta : tarjetasContacto) {
            MaterialButton btn = tarjeta.findViewById(R.id.btnEliminarContacto);
            btn.setVisibility(mostrar ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * Recorre todas las tarjetas y valida sus campos.
     * Si alguna tarjeta tiene todos los campos vacíos, la ignora (es opcional).
     * Si una tarjeta está parcialmente llena, marca el error.
     */
    private boolean validarTodosLosContactos() {
        boolean hayAlMenosUnoValido = false;
        boolean hayErrores = false;

        for (View tarjeta : tarjetasContacto) {
            TextInputEditText etNombre   = tarjeta.findViewById(R.id.etNombreContacto);
            AutoCompleteTextView etParentesco = tarjeta.findViewById(R.id.etParentesco);
            TextInputEditText etTelefono = tarjeta.findViewById(R.id.etTelefonoContacto);

            TextInputLayout tilNombre    = tarjeta.findViewById(R.id.tilNombreContacto);
            TextInputLayout tilParentesco = tarjeta.findViewById(R.id.tilParentesco);
            TextInputLayout tilTelefono  = tarjeta.findViewById(R.id.tilTelefonoContacto);

            String nombre    = etNombre.getText() != null ? etNombre.getText().toString().trim() : "";
            String parentesco = etParentesco.getText().toString().trim();
            String tel       = etTelefono.getText() != null ? etTelefono.getText().toString().trim() : "";

            boolean todosVacios = nombre.isEmpty() && parentesco.isEmpty() && tel.isEmpty();

            // Si todos vacíos → se ignora esta tarjeta (opcional)
            if (todosVacios) continue;

            // Si tiene algo escrito → validamos que estén todos completos
            boolean tarjetaValida = true;

            if (nombre.isEmpty()) {
                tilNombre.setError("Ingresa el nombre");
                tarjetaValida = false;
            } else {
                tilNombre.setError(null);
            }

            if (parentesco.isEmpty()) {
                tilParentesco.setError("Selecciona el parentesco");
                tarjetaValida = false;
            } else {
                tilParentesco.setError(null);
            }

            if (tel.isEmpty()) {
                tilTelefono.setError("Ingresa el teléfono");
                tarjetaValida = false;
            } else if (tel.length() != 10) {
                tilTelefono.setError("Debe tener 10 dígitos");
                tarjetaValida = false;
            } else {
                tilTelefono.setError(null);
            }

            if (tarjetaValida) {
                hayAlMenosUnoValido = true;
            } else {
                hayErrores = true;
            }
        }

        if (hayErrores) {
            Toast.makeText(this, "Corrige los campos marcados", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true; // Puede ser que no haya ninguno (todos vacíos) → también válido
    }

    /**
     * Recopila todos los contactos válidos y los prepara para enviar al backend.
     */
    private void finalizarRegistro() {
        List<String[]> contactosValidos = new ArrayList<>();

        for (View tarjeta : tarjetasContacto) {
            TextInputEditText etNombre   = tarjeta.findViewById(R.id.etNombreContacto);
            AutoCompleteTextView etParentesco = tarjeta.findViewById(R.id.etParentesco);
            TextInputEditText etTelefono = tarjeta.findViewById(R.id.etTelefonoContacto);

            String nombre    = etNombre.getText() != null ? etNombre.getText().toString().trim() : "";
            String parentesco = etParentesco.getText().toString().trim();
            String tel       = etTelefono.getText() != null ? etTelefono.getText().toString().trim() : "";

            if (!nombre.isEmpty() && !parentesco.isEmpty() && !tel.isEmpty()) {
                contactosValidos.add(new String[]{nombre, parentesco, tel});
            }
        }

        // --- Aquí enviarías los datos a tu API o Firebase ---
        // tuViewModel.registrar(usuario, contactosValidos);

        String mensaje = contactosValidos.isEmpty()
                ? "Registro completado sin contactos de emergencia"
                : "Registro completado con " + contactosValidos.size() + " contacto(s)";

        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();

        // Regresa al Login limpiando el stack
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}