package com.techsolutions.siglss.principal;

import com.techsolutions.siglss.dao.ExistenciaDao;
import com.techsolutions.siglss.dao.LoteDao;
import com.techsolutions.siglss.dao.ProductoDao;
import com.techsolutions.siglss.modelo.Existencia;
import com.techsolutions.siglss.modelo.Lote;
import com.techsolutions.siglss.modelo.Producto;
import com.techsolutions.siglss.servicio.InventarioServicio;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Ejecuta pruebas básicas de integración JDBC (Crear, Consultar, Actualizar, Eliminar) en SIGL-SS.
 */
public class PruebaModuloInventario {

    public static void main(String[] args) {
        InventarioServicio servicio = new InventarioServicio();
        int bodegaPruebaId = 1;

        try {
            // 1. Crear producto
            Producto producto = new Producto(
                0,
                "INS-MED-001",
                "Insumo médico de prueba SIGL-SS",
                "UNIDAD",
                true,
                "ACTIVO"
            );
            int productoId = servicio.registrarProducto(producto);
            System.out.println("1. Producto creado con id: " + productoId);

            // 2. Crear lote vigente y ajustar existencia positiva
            Lote lote = new Lote(
                0,
                productoId,
                "LT-2026-A01",
                LocalDate.now().minusDays(15),
                LocalDate.now().plusMonths(6),
                "ACTIVO"
            );
            servicio.registrarLote(lote);
            servicio.ajustarExistencia(bodegaPruebaId, productoId, "LT-2026-A01", 50);
            System.out.println("2. Lote creado y existencia inicial de 50 unidades.");

            // 3. Actualizar existencia (descuento válido)
            servicio.ajustarExistencia(bodegaPruebaId, productoId, "LT-2026-A01", -10);
            System.out.println("3. Descuento de 10 unidades aplicado.");

            // 4. Consultar (Read): existencia y lotes FEFO
            int loteId = new LoteDao().buscarPorProductoYLote(productoId, "LT-2026-A01").getLoteId();
            Existencia saldo = new ExistenciaDao().buscarPorBodegaYLote(bodegaPruebaId, loteId);
            System.out.println("4. Saldo esperado 40 -> actual: " + saldo.getCantidad());

            List<Lote> fefo = servicio.obtenerLotesFefo(productoId);
            System.out.println("   Lotes vigentes FEFO: " + fefo.size());

            // 5. Eliminar (Delete): orden inverso a las dependencias (FK)
            new ExistenciaDao().eliminar(bodegaPruebaId, loteId);
            new LoteDao().eliminar(productoId, "LT-2026-A01");
            new ProductoDao().eliminarPorCodigoInterno("INS-MED-001");
            System.out.println("5. Prueba CRUD completa: crear, consultar, actualizar y eliminar.");
        } catch (SQLException ex) {
            System.err.println("Error durante la prueba JDBC: " + ex.getMessage());
            if (ex.getCause() != null) {
                System.err.println("Causa: " + ex.getCause().getMessage());
            }
        }
    }
}