package com.techsolutions.siglss.dao;

import com.techsolutions.siglss.config.ConexionPostgresql;
import com.techsolutions.siglss.modelo.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementa operaciones CRUD en JDBC sobre la tabla producto de PostgreSQL.
 */
public class ProductoDao {

    private static final String SQL_INSERTAR =
        "INSERT INTO producto (codigo_interno, nombre, unidad_medida, requiere_registro_sanitario, estado) "
            + "VALUES (?, ?, ?, ?, ?) RETURNING producto_id";
    private static final String SQL_CONSULTAR_POR_CODIGO =
        "SELECT producto_id, codigo_interno, nombre, unidad_medida, requiere_registro_sanitario, estado "
            + "FROM producto WHERE codigo_interno = ?";
    private static final String SQL_LISTAR_TODOS =
        "SELECT producto_id, codigo_interno, nombre, unidad_medida, requiere_registro_sanitario, estado "
            + "FROM producto ORDER BY producto_id";
    private static final String SQL_ACTUALIZAR =
        "UPDATE producto SET nombre = ?, unidad_medida = ?, requiere_registro_sanitario = ?, estado = ? "
            + "WHERE codigo_interno = ?";
    private static final String SQL_ELIMINAR =
        "DELETE FROM producto WHERE codigo_interno = ?";

    /**
     * Inserta un nuevo producto y asigna el identificador generado por PostgreSQL.
     */
    public int crear(Producto producto) throws SQLException {
        try (
            Connection conexion = ConexionPostgresql.obtenerConexion();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR)
        ) {
            sentencia.setString(1, producto.getCodigoInterno());
            sentencia.setString(2, producto.getNombre());
            sentencia.setString(3, producto.getUnidadMedida());
            sentencia.setBoolean(4, producto.isRequiereRegistroSanitario());
            sentencia.setString(5, producto.getEstado());

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    int idGenerado = resultado.getInt("producto_id");
                    producto.setProductoId(idGenerado);
                    return idGenerado;
                }
                throw new SQLException("No se obtuvo el identificador del producto insertado.");
            }
        } catch (SQLException ex) {
            throw new SQLException("Error al crear el producto con código: " + producto.getCodigoInterno(), ex);
        }
    }

    /**
     * Consulta un producto por su código interno único.
     */
    public Producto buscarPorCodigoInterno(String codigoInterno) throws SQLException {
        try (
            Connection conexion = ConexionPostgresql.obtenerConexion();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_CONSULTAR_POR_CODIGO)
        ) {
            sentencia.setString(1, codigoInterno);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return mapearProducto(resultado);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new SQLException("Error al consultar el producto con código: " + codigoInterno, ex);
        }
    }

    /**
     * Lista todos los productos registrados en el catálogo.
     */
    public List<Producto> listarTodos() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        try (
            Connection conexion = ConexionPostgresql.obtenerConexion();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_TODOS);
            ResultSet resultado = sentencia.executeQuery()
        ) {
            while (resultado.next()) {
                productos.add(mapearProducto(resultado));
            }
            return productos;
        } catch (SQLException ex) {
            throw new SQLException("Error al listar los productos de SIGL-SS.", ex);
        }
    }

    /**
     * Actualiza los datos editables de un producto existente identificado por código interno.
     */
    public boolean actualizar(Producto producto) throws SQLException {
        try (
            Connection conexion = ConexionPostgresql.obtenerConexion();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)
        ) {
            sentencia.setString(1, producto.getNombre());
            sentencia.setString(2, producto.getUnidadMedida());
            sentencia.setBoolean(3, producto.isRequiereRegistroSanitario());
            sentencia.setString(4, producto.getEstado());
            sentencia.setString(5, producto.getCodigoInterno());
            return sentencia.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new SQLException("Error al actualizar el producto: " + producto.getCodigoInterno(), ex);
        }
    }

    /**
     * Elimina un producto por código interno cuando no tiene lotes o movimientos asociados.
     */
    public boolean eliminarPorCodigoInterno(String codigoInterno) throws SQLException {
        try (
            Connection conexion = ConexionPostgresql.obtenerConexion();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)
        ) {
            sentencia.setString(1, codigoInterno);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new SQLException("Error al eliminar el producto: " + codigoInterno, ex);
        }
    }

    private Producto mapearProducto(ResultSet resultado) throws SQLException {
        Producto producto = new Producto();
        producto.setProductoId(resultado.getInt("producto_id"));
        producto.setCodigoInterno(resultado.getString("codigo_interno"));
        producto.setNombre(resultado.getString("nombre"));
        producto.setUnidadMedida(resultado.getString("unidad_medida"));
        producto.setRequiereRegistroSanitario(resultado.getBoolean("requiere_registro_sanitario"));
        producto.setEstado(resultado.getString("estado"));
        return producto;
    }
}
