package com.perfumeria.dao;

import com.perfumeria.exception.PersistenciaException;
import com.perfumeria.model.Perfume;
import com.perfumeria.model.PerfumeFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Implementación JDBC del DAO: todas las sentencias son parametrizadas. */
public class PerfumeDAOImpl implements PerfumeDAO {

    private static final String SQL_LISTAR =
            "SELECT p.id, p.nombre, m.nombre AS marca, p.gama, p.mililitros, p.precio_base, p.stock "
                    + "FROM perfume p INNER JOIN marca m ON p.id_marca = m.id ORDER BY p.id";
    private static final String SQL_INSERTAR =
            "INSERT INTO perfume (nombre, id_marca, gama, mililitros, precio_base, stock) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE perfume SET nombre = ?, id_marca = ?, gama = ?, mililitros = ?, precio_base = ?, stock = ? WHERE id = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM perfume WHERE id = ?";
    private static final String SQL_BUSCAR_MARCA = "SELECT id FROM marca WHERE nombre = ?";
    private static final String SQL_INSERTAR_MARCA = "INSERT INTO marca (nombre) VALUES (?)";

    @Override
    public List<Perfume> listar() throws PersistenciaException {
        List<Perfume> perfumes = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                perfumes.add(PerfumeFactory.crear(
                        rs.getString("gama"),
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("marca"),
                        rs.getInt("mililitros"),
                        rs.getDouble("precio_base"),
                        rs.getInt("stock")));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron leer los perfumes: " + e.getMessage(), e);
        }
        return perfumes;
    }

    @Override
    public void insertar(Perfume perfume) throws PersistenciaException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            int idMarca = obtenerOCrearMarca(conexion, perfume.getMarca());
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, perfume.getNombre());
                ps.setInt(2, idMarca);
                ps.setString(3, perfume.getGama());
                ps.setInt(4, perfume.getMililitros());
                ps.setDouble(5, perfume.getPrecioBase());
                ps.setInt(6, perfume.getStock());
                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException("No se insertó el perfume.");
                }
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        perfume.setId(claves.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el perfume: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Perfume perfume) throws PersistenciaException {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            int idMarca = obtenerOCrearMarca(conexion, perfume.getMarca());
            try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)) {
                ps.setString(1, perfume.getNombre());
                ps.setInt(2, idMarca);
                ps.setString(3, perfume.getGama());
                ps.setInt(4, perfume.getMililitros());
                ps.setDouble(5, perfume.getPrecioBase());
                ps.setInt(6, perfume.getStock());
                ps.setInt(7, perfume.getId());
                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException("No se encontró el perfume a actualizar.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el perfume: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se encontró el perfume a eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el perfume: " + e.getMessage(), e);
        }
    }

    private int obtenerOCrearMarca(Connection conexion, String nombreMarca) throws SQLException {
        try (PreparedStatement buscar = conexion.prepareStatement(SQL_BUSCAR_MARCA)) {
            buscar.setString(1, nombreMarca);
            try (ResultSet rs = buscar.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        try (PreparedStatement crear = conexion.prepareStatement(SQL_INSERTAR_MARCA, Statement.RETURN_GENERATED_KEYS)) {
            crear.setString(1, nombreMarca);
            crear.executeUpdate();
            try (ResultSet claves = crear.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }
}
