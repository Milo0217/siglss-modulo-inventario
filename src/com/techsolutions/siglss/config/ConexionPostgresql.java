package com.techsolutions.siglss.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gestiona la apertura de conexiones JDBC hacia PostgreSQL para el módulo SIGL-SS.
 */
public final class ConexionPostgresql {

    private static final String DRIVER_POSTGRESQL = "org.postgresql.Driver";
    private static final String URL_CONEXION = "jdbc:postgresql://localhost:5432/siglss";
    // Las credenciales se leen del entorno para no exponer contraseñas en el repositorio.
    private static final String USUARIO_DB = System.getenv().getOrDefault("SIGLSS_DB_USER", "postgres");
    private static final String PASSWORD_DB = System.getenv().getOrDefault("SIGLSS_DB_PASS", "");

    private ConexionPostgresql() {
        // Evita instanciación de clase utilitaria.
    }

    /**
     * Obtiene una conexión activa hacia PostgreSQL validando la carga del driver JDBC.
     */
    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName(DRIVER_POSTGRESQL);
            return DriverManager.getConnection(URL_CONEXION, USUARIO_DB, PASSWORD_DB);
        } catch (ClassNotFoundException ex) {
            throw new SQLException("No se encontró el driver JDBC de PostgreSQL.", ex);
        } catch (SQLException ex) {
            throw new SQLException("Error al conectar con la base de datos PostgreSQL de SIGL-SS.", ex);
        }
    }
}