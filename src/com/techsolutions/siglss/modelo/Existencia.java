package com.techsolutions.siglss.modelo;

/**
 * Representa la existencia física de un lote en una bodega según (bodegaId,
 * loteId).
 */
public class Existencia {
    private int bodegaId;
    private int loteId;
    private int cantidad;

    public Existencia() {
    }

    public Existencia(int bodegaId, int loteId, int cantidad) {
        this.bodegaId = bodegaId;
        this.loteId = loteId;
        this.cantidad = cantidad;
    }

    public int getBodegaId() {
        return bodegaId;
    }

    public void setBodegaId(int bodegaId) {
        this.bodegaId = bodegaId;
    }

    public int getLoteId() {
        return loteId;
    }

    public void setLoteId(int loteId) {
        this.loteId = loteId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}
