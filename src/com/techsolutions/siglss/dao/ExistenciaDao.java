package com.techsolutions.siglss.dao;

import com.techsolutions.siglss.config.ConexionPostgresql;
import com.techsolutions.siglss.modelo.Existencia;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementa operaciones CRUD en JDBC sobre la tabla existencia con clave (bodega_id, lote_id).
 */
public class ExistenciaDao {

    private static final String SQL_INSERTAR =
        "INSERT INTO existencia (bodega_id, lote_id, cantidad) VALUES (?, ?, ?)";
    private static final String SQL_CONSULTAR =
        "SELECT bodega_id, lote_id, cantidad FROM existencia WHERE bodega_id = ? AND lote_id = ?";
    private static final String SQL_LISTAR_POR_BODEGA =
        "SELECT bodega_id, lote_id, cantidad FROM existencia WHERE bodega_id = ? ORDER BY lote_id";
    private static final String SQL_ACTUALIZAR_CANTIDAD =
        "UPDATE existencia SET cantidad = ? WHERE bodega_id = ? AND lote_id = ?";
    private static final String SQL_ELIMINAR =
        "DELETE FROM existencia WHERE bodega_id = ? AND lote_id = ?";

    /**
     * Inserta un registro de existencia inicial para un lote en una bodega.
     */
    public boolean crear(Existencia existencia) throws SQLException {
        if (existencia.getCantidad() < 0) {
            throw new SQLException("La cantidad en existencia no puede ser negativa.");
        }
        try (
            Connection conexion = ConexionPostgresql.obtenerConexion();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR)
        ) {
            sentencia.setInt(1, existencia.getBodegaId());
            sentencia.setInt(2, existencia.getLoteId());
            sentencia.setInt(3, existencia.getCantidad());
            return sentencia.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new SQLException("Error al crear existencia en bodega " + existencia.getBodegaId(), ex);
        }
    }

    /**
     * Consulta la existencia por clave compuesta (bodega_id, lote_id).
     */
    public Existencia buscarPorBodegaYLote(int bodegaId, int loteId) throws SQLException {
        try (
            Connection conexion = ConexionPostgresql.obtenerConexion();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_CONSULTAR)
        ) {
            sentencia.setInt(1, bodegaId);
            sentencia.setInt(2, loteId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return new Existencia(
                        resultado.getInt("bodega_id"),
                        resultado.getInt("lote_id"),
                        resultado.getInt("cantidad")
                    );
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new SQLException("Error al consultar existencia para lote " + loteId, ex);
        }
    }

    /**
     * Lista todas las existencias registradas en una bodega específica.
     */
    public List<Existencia> listarPorBodega(int bodegaId) throws SQLException {
        List<Existencia> existencias = new ArrayList<>();
        try (
            Connection conexion = ConexionPostgresql.obtenerConexion();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_POR_BODEGA)
        ) {
            sentencia.setInt(1, bodegaId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    existencias.add(
                        new Existencia(
                            resultado.getInt("bodega_id"),
                            resultado.getInt("lote_id"),
                            resultado.getInt("cantidad")
                        )
                    );
                }
            }
            return existencias;
        } catch (SQLException ex) {
            throw new SQLException("Error al listar existencias de la bodega " + bodegaId, ex);
        }
    }

    /**
     * Actualiza la cantidad física garantizando que el saldo nunca sea negativo.
     */
    public boolean actualizarCantidad(int bodegaId, int loteId, int nuevaCantidad) throws SQLException {
        if (nuevaCantidad < 0) {
            throw new SQLException("Saldo inválido: la cantidad en existencia no puede ser menor a 0.");
        }
        try (
            Connection conexion = ConexionPostgresql.obtenerConexion();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_CANTIDAD)
        ) {
            sentencia.setInt(1, nuevaCantidad);
            sentencia.setInt(2, bodegaId);
            sentencia.setInt(3, loteId);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new SQLException("Error al actualizar cantidad de existencia para lote " + loteId, ex);
        }
    }

    /**
     * Elimina el registro de existencia cuando el saldo es cero o se depura un registro de prueba.
     */
    public boolean eliminar(int bodegaId, int loteId) throws SQLException {
        try (
            Connection conexion = ConexionPostgresql.obtenerConexion();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)
        ) {
            sentencia.setInt(1, bodegaId);
            sentencia.setInt(2, loteId);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new SQLException("Error al eliminar existencia del lote " + loteId, ex);
        }
    }
}