package com.techsolutions.siglss.modelo;

/**
 * Representa un insumo o producto logístico del catálogo SIGL-SS.
 */
public class Producto {

    private int productoId;
    private String codigoInterno;
    private String nombre;
    private String unidadMedida;
    private boolean requiereRegistroSanitario;
    private String estado;

    public Producto() {
    }

    public Producto(
        int productoId,
        String codigoInterno,
        String nombre,
        String unidadMedida,
        boolean requiereRegistroSanitario,
        String estado
    ) {
        this.productoId = productoId;
        this.codigoInterno = codigoInterno;
        this.nombre = nombre;
        this.unidadMedida = unidadMedida;
        this.requiereRegistroSanitario = requiereRegistroSanitario;
        this.estado = estado;
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public String getCodigoInterno() {
        return codigoInterno;
    }

    public void setCodigoInterno(String codigoInterno) {
        this.codigoInterno = codigoInterno;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    public boolean isRequiereRegistroSanitario() {
        return requiereRegistroSanitario;
    }

    public void setRequiereRegistroSanitario(boolean requiereRegistroSanitario) {
        this.requiereRegistroSanitario = requiereRegistroSanitario;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}