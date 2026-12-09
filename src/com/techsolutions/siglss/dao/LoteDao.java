package com.techsolutions.siglss.dao;

import com.techsolutions.siglss.config.ConexionPostgresql;
import com.techsolutions.siglss.modelo.Lote;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementa operaciones CRUD y consulta FEFO en JDBC sobre la tabla lote.
 */
public class LoteDao {

    private static final String SQL_INSERTAR =
        "INSERT INTO lote (producto_id, numero_lote, fecha_fabricacion, fecha_vencimiento, estado) "
            + "VALUES (?, ?, ?, ?, ?) RETURNING lote_id";
    private static final String SQL_CONSULTAR_CLAVE =
        "SELECT lote_id, producto_id, numero_lote, fecha_fabricacion, fecha_vencimiento, estado "
            + "FROM lote WHERE producto_id = ? AND numero_lote = ?";
    private static final String SQL_LISTAR_FEFO =
        "SELECT lote_id, producto_id, numero_lote, fecha_fabricacion, fecha_vencimiento, estado "
            + "FROM lote WHERE producto_id = ? AND estado = 'ACTIVO' AND fecha_vencimiento >= CURRENT_DATE "
            + "ORDER BY fecha_vencimiento ASC, lote_id ASC";
    private static final String SQL_ACTUALIZAR_ESTADO =
        "UPDATE lote SET fecha_vencimiento = ?, estado = ? WHERE producto_id = ? AND numero_lote = ?";
    private static final String SQL_ELIMINAR =
        "DELETE FROM lote WHERE producto_id = ? AND numero_lote = ?";

    /**
     * Inserta un nuevo lote respetando la unicidad de (producto_id, numero_lote).
     */
    public int crear(Lote lote) throws SQLException {
        try (
            Connection conexion = ConexionPostgresql.obtenerConexion();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR)
        ) {
            sentencia.setInt(1, lote.getProductoId());
            sentencia.setString(2, lote.getNumeroLote());
            sentencia.setDate(3, Date.valueOf(lote.getFechaFabricacion()));
            sentencia.setDate(4, Date.valueOf(lote.getFechaVencimiento()));
            sentencia.setString(5, lote.getEstado());

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    int idGenerado = resultado.getInt("lote_id");
                    lote.setLoteId(idGenerado);
                    return idGenerado;
                }
                throw new SQLException("No se generó identificador para el lote.");
            }
        } catch (SQLException ex) {
            throw new SQLException("Error al registrar el lote " + lote.getNumeroLote(), ex);
        }
    }

    /**
     * Consulta un lote por su identidad compuesta (producto_id, numero_lote).
     */
    public Lote buscarPorProductoYLote(int productoId, String numeroLote) throws SQLException {
        try (
            Connection conexion = ConexionPostgresql.obtenerConexion();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_CONSULTAR_CLAVE)
        ) {
            sentencia.setInt(1, productoId);
            sentencia.setString(2, numeroLote);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return mapearLote(resultado);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new SQLException("Error al buscar lote " + numeroLote, ex);
        }
    }

    /**
     * Consulta lotes vigentes y activos ordenados bajo criterio FEFO (menor fecha de vencimiento primero).
     */
    public List<Lote> listarVigentesFefo(int productoId) throws SQLException {
        List<Lote> lotes = new ArrayList<>();
        try (
            Connection conexion = ConexionPostgresql.obtenerConexion();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_FEFO)
        ) {
            sentencia.setInt(1, productoId);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lotes.add(mapearLote(resultado));
                }
            }
            return lotes;
        } catch (SQLException ex) {
            throw new SQLException("Error al consultar lotes FEFO del producto " + productoId, ex);
        }
    }

    /**
     * Actualiza la fecha de vencimiento y el estado operativo de un lote.
     */
    public boolean actualizarEstadoYFecha(Lote lote) throws SQLException {
        try (
            Connection conexion = ConexionPostgresql.obtenerConexion();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_ESTADO)
        ) {
            sentencia.setDate(1, Date.valueOf(lote.getFechaVencimiento()));
            sentencia.setString(2, lote.getEstado());
            sentencia.setInt(3, lote.getProductoId());
            sentencia.setString(4, lote.getNumeroLote());
            return sentencia.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new SQLException("Error al actualizar el lote " + lote.getNumeroLote(), ex);
        }
    }

    /**
     * Elimina un lote sin existencias ni movimientos asociados.
     */
    public boolean eliminar(int productoId, String numeroLote) throws SQLException {
        try (
            Connection conexion = ConexionPostgresql.obtenerConexion();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)
        ) {
            sentencia.setInt(1, productoId);
            sentencia.setString(2, numeroLote);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new SQLException("Error al eliminar el lote " + numeroLote, ex);
        }
    }

    private Lote mapearLote(ResultSet resultado) throws SQLException {
        Lote lote = new Lote();
        lote.setLoteId(resultado.getInt("lote_id"));
        lote.setProductoId(resultado.getInt("producto_id"));
        lote.setNumeroLote(resultado.getString("numero_lote"));
        lote.setFechaFabricacion(resultado.getDate("fecha_fabricacion").toLocalDate());
        lote.setFechaVencimiento(resultado.getDate("fecha_vencimiento").toLocalDate());
        lote.setEstado(resultado.getString("estado"));
        return lote;
    }
}