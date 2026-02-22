package com.garrixdev.veetnuu;

public class AlertaItem {
    private String nombre, mensaje, hora, tipo;

    public AlertaItem(String nombre, String mensaje, String hora, String tipo) {
        this.nombre  = nombre;
        this.mensaje = mensaje;
        this.hora    = hora;
        this.tipo    = tipo;
    }

    public String getNombre()  { return nombre; }
    public String getMensaje() { return mensaje; }
    public String getHora()    { return hora; }
    public String getTipo()    { return tipo; }
}