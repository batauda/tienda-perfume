package com.perfumeria.dao;

import com.perfumeria.exception.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Centraliza los parámetros de conexión a MySQL y la creación del esquema. */
public final class ConexionBD {

    private static final String URL_SERVIDOR = "jdbc:mysql://localhost:3306/";
    private static final String NOMBRE_BD = "perfumeria";
    private static final String PARAMETROS = "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws PersistenciaException {
        try {
            return DriverManager.getConnection(URL_SERVIDOR + NOMBRE_BD + PARAMETROS, USUARIO, CLAVE);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo conectar a MySQL: " + e.getMessage(), e);
        }
    }

    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }

    /** Ejecuta schema.sql para crear la base y las tablas si todavía no existen. */
    public static void inicializarEsquema() throws PersistenciaException {
        try (InputStream in = ConexionBD.class.getResourceAsStream("/schema.sql")) {
            if (in == null) {
                throw new PersistenciaException("No se encontró el archivo schema.sql.");
            }
            String script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            try (Connection conexion = DriverManager.getConnection(URL_SERVIDOR + PARAMETROS, USUARIO, CLAVE);
                 Statement sentencia = conexion.createStatement()) {
                for (String instruccion : script.split(";")) {
                    if (!instruccion.isBlank()) {
                        sentencia.execute(instruccion.trim());
                    }
                }
            }
        } catch (SQLException | IOException e) {
            throw new PersistenciaException("No se pudo inicializar la base de datos: " + e.getMessage(), e);
        }
    }
}
