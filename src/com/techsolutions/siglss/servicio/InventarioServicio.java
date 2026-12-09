package com.techsolutions.siglss.servicio;

import com.techsolutions.siglss.dao.ExistenciaDao;
import com.techsolutions.siglss.dao.LoteDao;
import com.techsolutions.siglss.dao.ProductoDao;
import com.techsolutions.siglss.modelo.Existencia;
import com.techsolutions.siglss.modelo.Lote;
import com.techsolutions.siglss.modelo.Producto;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Aplica reglas logísticas del dominio SIGL-SS sobre productos, lotes y existencias.
 */
public class InventarioServicio {
    private final ProductoDao productoDao;
    private final LoteDao loteDao;
    private final ExistenciaDao existenciaDao;
    public InventarioServicio() {
        this.productoDao = new ProductoDao();
        this.loteDao = new LoteDao();
        this.existenciaDao = new ExistenciaDao();
    }
    /**
     * Registra un producto validando código interno obligatorio y estado inicial.
     */
    public int registrarProducto(Producto producto) throws SQLException {
        if (producto == null || producto.getCodigoInterno() == null || producto.getCodigoInterno().isBlank()) {
            throw new SQLException("El código interno del producto es obligatorio.");
        }
        if (producto.getEstado() == null || producto.getEstado().isBlank()) {
            producto.setEstado("ACTIVO");
        }
        return productoDao.crear(producto);
    }
    /**
     * Registra un lote validando coherencia de fechas y bloqueando lotes vencidos.
     */
    public int registrarLote(Lote lote) throws SQLException {
        validarFechasLote(lote);
        return loteDao.crear(lote);
    }
    /**
     * Ajusta existencias en bodega impidiendo saldos negativos o uso de lotes vencidos/bloqueados.
     */
    public boolean ajustarExistencia(int bodegaId, int productoId, String numeroLote, int deltaCantidad)
        throws SQLException {
        Lote lote = loteDao.buscarPorProductoYLote(productoId, numeroLote);
        if (lote == null) {
            throw new SQLException("El lote indicado no existe para el producto.");
        }
        if ("VENCIDO".equalsIgnoreCase(lote.getEstado()) || lote.getFechaVencimiento().isBefore(LocalDate.now())) {
            throw new SQLException("Operación bloqueada: el lote se encuentra vencido.");
        }
        Existencia actual = existenciaDao.buscarPorBodegaYLote(bodegaId, lote.getLoteId());
        if (actual == null) {
            if (deltaCantidad < 0) {
                throw new SQLException("No hay existencia previa para descontar unidades.");
            }
            return existenciaDao.crear(new Existencia(bodegaId, lote.getLoteId(), deltaCantidad));
        }
        int nuevoSaldo = actual.getCantidad() + deltaCantidad;
        if (nuevoSaldo < 0) {
            throw new SQLException("Saldo insuficiente: la existencia resultante sería negativa.");
        }
        return existenciaDao.actualizarCantidad(bodegaId, lote.getLoteId(), nuevoSaldo);
    }
    public List<Lote> obtenerLotesFefo(int productoId) throws SQLException {
        return loteDao.listarVigentesFefo(productoId);
    }
    private void validarFechasLote(Lote lote) throws SQLException {
        if (lote.getFechaVencimiento().isBefore(lote.getFechaFabricacion())) {
            throw new SQLException("La fecha de vencimiento no puede ser anterior a la de fabricación.");
        }
        if (lote.getFechaVencimiento().isBefore(LocalDate.now())) {
            lote.setEstado("VENCIDO");
            throw new SQLException("No se permite habilitar un lote ya vencido para operación.");
        }
        if (lote.getEstado() == null || lote.getEstado().isBlank()) {
            lote.setEstado("ACTIVO");
        }
    }
}