package com.controlstock.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase utilitaria para gestionar la conexión JDBC con MySQL.
 * Proyecto: ControlStock - SENA Análisis y Desarrollo de Software
 */
public class ConexionDB {

    // ── Configuración de conexión ──────────────────────────────────────────
    private static final String URL      = "jdbc:mysql://localhost:3306/controlstock?useSSL=false&serverTimezone=America/Bogota";
    private static final String USUARIO  = "root";
    private static final String PASSWORD = "";          // Cambia si tienes contraseña en MySQL

    // Carga el driver una sola vez al iniciar la aplicación
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver MySQL no encontrado. Asegúrate de incluir mysql-connector-java en /WEB-INF/lib", e);
        }
    }

    /**
     * Retorna una nueva conexión a la base de datos.
     * Úsala con try-with-resources para cerrarla automáticamente.
     */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}
