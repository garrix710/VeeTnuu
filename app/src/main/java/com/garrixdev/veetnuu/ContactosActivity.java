package com.garrixdev.veetnuu;

import android.animation.ObjectAnimator;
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

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class ContactosActivity extends AppCompatActivity {

    // ── Vistas principales ──────────────────────────────────────────────────
    private LinearLayout contenedorLista, layoutVacio;
    private TextView tvContador;
    private ExtendedFloatingActionButton fabAgregar;

    // ── Bottom sheet ────────────────────────────────────────────────────────
    private MaterialCardView bottomSheet;
    private View overlayFondo;
    private TextView tvTituloSheet;
    private TextInputLayout tilNombreSheet, tilParentescoSheet, tilTelefonoSheet;
    private TextInputEditText etNombreSheet, etTelefonoSheet;
    private AutoCompleteTextView etParentescoSheet;

    // ── Estado ──────────────────────────────────────────────────────────────
    private final List<Contacto> listaContactos = new ArrayList<>();
    private int indiceEditando = -1; // -1 = modo agregar, >= 0 = modo editar
    private static final int MAX_CONTACTOS = 5;

    private final String[] opcionesParentesco = {
            "Madre", "Padre", "Hermano/a", "Esposo/a",
            "Pareja", "Hijo/a", "Abuelo/a", "Tío/a",
            "Primo/a", "Amigo/a", "Otro"
    };

    // ── Modelo simple de contacto ───────────────────────────────────────────
    static class Contacto {
        String nombre, parentesco, telefono;
        Contacto(String nombre, String parentesco, String telefono) {
            this.nombre = nombre;
            this.parentesco = parentesco;
            this.telefono = telefono;
        }
    }

    // ───────────────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_contactos);

        initViews();
        setupParentescoDropdown();
        setupListeners();

        // Datos de ejemplo para previsualizar la pantalla
        listaContactos.add(new Contacto("María García", "Madre", "5512345678"));
        listaContactos.add(new Contacto("Carlos López", "Padre", "5598765432"));
        refrescarLista();
    }

    private void initViews() {
        contenedorLista  = findViewById(R.id.contenedorLista);
        layoutVacio      = findViewById(R.id.layoutVacio);
        tvContador       = findViewById(R.id.tvContador);
        fabAgregar       = findViewById(R.id.fabAgregar);

        bottomSheet          = findViewById(R.id.bottomSheet);
        overlayFondo         = findViewById(R.id.overlayFondo);
        tvTituloSheet        = findViewById(R.id.tvTituloSheet);
        tilNombreSheet       = findViewById(R.id.tilNombreSheet);
        tilParentescoSheet   = findViewById(R.id.tilParentescoSheet);
        tilTelefonoSheet     = findViewById(R.id.tilTelefonoSheet);
        etNombreSheet        = findViewById(R.id.etNombreSheet);
        etParentescoSheet    = findViewById(R.id.etParentescoSheet);
        etTelefonoSheet      = findViewById(R.id.etTelefonoSheet);
    }

    private void setupParentescoDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, opcionesParentesco);
        etParentescoSheet.setAdapter(adapter);
        etParentescoSheet.setOnClickListener(v -> etParentescoSheet.showDropDown());
        etParentescoSheet.setOnItemClickListener((p, v, pos, id) ->
                tilParentescoSheet.setError(null));
    }

    private void setupListeners() {
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        // FAB: abrir sheet en modo agregar
        fabAgregar.setOnClickListener(v -> {
            if (listaContactos.size() >= MAX_CONTACTOS) {
                Toast.makeText(this, "Máximo " + MAX_CONTACTOS + " contactos permitidos",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            abrirSheetAgregar();
        });

        // Cerrar sheet
        findViewById(R.id.btnCerrarSheet).setOnClickListener(v -> cerrarSheet());
        overlayFondo.setOnClickListener(v -> cerrarSheet());

        // Guardar
        findViewById(R.id.btnGuardarSheet).setOnClickListener(v -> {
            if (validarSheet()) {
                guardarContacto();
            }
        });

        // Eliminar (solo en modo edición)
        findViewById(R.id.btnEliminarSheet).setOnClickListener(v -> eliminarContacto());

        // Limpiar errores al escribir
        etNombreSheet.setOnFocusChangeListener((v, f) -> { if (f) tilNombreSheet.setError(null); });
        etTelefonoSheet.setOnFocusChangeListener((v, f) -> { if (f) tilTelefonoSheet.setError(null); });
    }

    // ── Bottom sheet ────────────────────────────────────────────────────────

    private void abrirSheetAgregar() {
        indiceEditando = -1;
        tvTituloSheet.setText("Nuevo contacto");
        limpiarSheet();
        findViewById(R.id.btnEliminarSheet).setVisibility(View.GONE);
        mostrarSheet();
    }

    private void abrirSheetEditar(int indice) {
        indiceEditando = indice;
        Contacto c = listaContactos.get(indice);
        tvTituloSheet.setText("Editar contacto");

        etNombreSheet.setText(c.nombre);
        etParentescoSheet.setText(c.parentesco, false);
        etTelefonoSheet.setText(c.telefono);

        tilNombreSheet.setError(null);
        tilParentescoSheet.setError(null);
        tilTelefonoSheet.setError(null);

        findViewById(R.id.btnEliminarSheet).setVisibility(View.VISIBLE);
        mostrarSheet();
    }

    private void mostrarSheet() {
        overlayFondo.setVisibility(View.VISIBLE);
        bottomSheet.setVisibility(View.VISIBLE);
        // Animación slide up
        ObjectAnimator.ofFloat(bottomSheet, "translationY", 600f, 0f)
                .setDuration(300).start();
    }

    private void cerrarSheet() {
        // Animación slide down
        ObjectAnimator anim = ObjectAnimator.ofFloat(bottomSheet, "translationY", 0f, 600f);
        anim.setDuration(250);
        anim.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                bottomSheet.setVisibility(View.GONE);
                overlayFondo.setVisibility(View.GONE);
            }
        });
        anim.start();
    }

    private void limpiarSheet() {
        etNombreSheet.setText("");
        etParentescoSheet.setText("");
        etTelefonoSheet.setText("");
        tilNombreSheet.setError(null);
        tilParentescoSheet.setError(null);
        tilTelefonoSheet.setError(null);
    }

    // ── CRUD ────────────────────────────────────────────────────────────────

    private boolean validarSheet() {
        boolean valido = true;

        String nombre    = getText(etNombreSheet);
        String parentesco = etParentescoSheet.getText().toString().trim();
        String telefono  = getText(etTelefonoSheet);

        if (TextUtils.isEmpty(nombre)) {
            tilNombreSheet.setError("Ingresa el nombre");
            valido = false;
        } else {
            tilNombreSheet.setError(null);
        }

        if (TextUtils.isEmpty(parentesco)) {
            tilParentescoSheet.setError("Selecciona el parentesco");
            valido = false;
        } else {
            tilParentescoSheet.setError(null);
        }

        if (TextUtils.isEmpty(telefono)) {
            tilTelefonoSheet.setError("Ingresa el teléfono");
            valido = false;
        } else if (telefono.length() != 10) {
            tilTelefonoSheet.setError("Debe tener 10 dígitos");
            valido = false;
        } else {
            tilTelefonoSheet.setError(null);
        }

        return valido;
    }

    private void guardarContacto() {
        String nombre     = getText(etNombreSheet);
        String parentesco = etParentescoSheet.getText().toString().trim();
        String telefono   = getText(etTelefonoSheet);

        if (indiceEditando == -1) {
            // Agregar nuevo
            listaContactos.add(new Contacto(nombre, parentesco, telefono));
            Toast.makeText(this, "Contacto agregado", Toast.LENGTH_SHORT).show();
        } else {
            // Editar existente
            Contacto c = listaContactos.get(indiceEditando);
            c.nombre = nombre;
            c.parentesco = parentesco;
            c.telefono = telefono;
            Toast.makeText(this, "Contacto actualizado", Toast.LENGTH_SHORT).show();
        }

        // --- Aquí sincronizarías con tu API o Firebase ---
        // tuViewModel.guardarContacto(contacto);

        cerrarSheet();
        refrescarLista();
    }

    private void eliminarContacto() {
        if (indiceEditando >= 0 && indiceEditando < listaContactos.size()) {
            String nombre = listaContactos.get(indiceEditando).nombre;
            listaContactos.remove(indiceEditando);
            cerrarSheet();
            refrescarLista();
            Toast.makeText(this, nombre + " eliminado", Toast.LENGTH_SHORT).show();
        }
    }

    // ── Lista ───────────────────────────────────────────────────────────────

    /**
     * Reconstruye la lista de tarjetas desde cero.
     * Para un proyecto mayor conviene usar RecyclerView con un Adapter.
     */
    private void refrescarLista() {
        contenedorLista.removeAllViews();

        if (listaContactos.isEmpty()) {
            layoutVacio.setVisibility(View.VISIBLE);
        } else {
            layoutVacio.setVisibility(View.GONE);
            for (int i = 0; i < listaContactos.size(); i++) {
                agregarTarjetaALista(listaContactos.get(i), i);
            }
        }

        // Actualizar contador
        int total = listaContactos.size();
        tvContador.setText(total + " / " + MAX_CONTACTOS + " contactos");

        // Ocultar FAB si se alcanzó el límite
        fabAgregar.setVisibility(total >= MAX_CONTACTOS ? View.GONE : View.VISIBLE);
    }

    private void agregarTarjetaALista(Contacto contacto, int indice) {
        View item = LayoutInflater.from(this)
                .inflate(R.layout.item_contacto, contenedorLista, false);

        // Inicial del nombre (primera letra)
        TextView tvInicial = item.findViewById(R.id.tvInicial);
        tvInicial.setText(contacto.nombre.isEmpty()
                ? "?" : String.valueOf(contacto.nombre.charAt(0)).toUpperCase());

        ((TextView) item.findViewById(R.id.tvNombreItem)).setText(contacto.nombre);
        ((TextView) item.findViewById(R.id.tvParentescoItem)).setText(contacto.parentesco);
        ((TextView) item.findViewById(R.id.tvTelefonoItem)).setText(
                formatearTelefono(contacto.telefono));

        // Color del avatar según índice para variedad visual
        int[] colores = { 0xFF2F3A5A, 0xFF388E3C, 0xFFE65100, 0xFF1565C0, 0xFF6A1B9A };
        tvInicial.setBackgroundColor(colores[indice % colores.length]);

        // Botón editar
        item.findViewById(R.id.btnEditarItem).setOnClickListener(v ->
                abrirSheetEditar(indice));

        contenedorLista.addView(item);
    }

    /** Formatea 10 dígitos como "55 1234 5678" */
    private String formatearTelefono(String tel) {
        if (tel.length() == 10) {
            return tel.substring(0, 2) + " " + tel.substring(2, 6) + " " + tel.substring(6);
        }
        return tel;
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    /** Cierra el sheet al presionar atrás si está abierto */
    @Override
    public void onBackPressed() {
        if (bottomSheet.getVisibility() == View.VISIBLE) {
            cerrarSheet();
        } else {
            super.onBackPressed();
        }
    }
}