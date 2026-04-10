package modelo.dao;

import modelo.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarreraDAO {

    public static class Item {
        public final int id; public final String nombre;
        public Item(int id, String nombre) { this.id = id; this.nombre = nombre; }
    }

    public List<Item> listar() {
        List<Item> out = new ArrayList<>();
        String sql = "SELECT id, nombre FROM carrera ORDER BY nombre ASC";
        try (Connection c = ConexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(new Item(rs.getInt("id"), rs.getString("nombre")));
        } catch (SQLException e) { System.err.println("CarreraDAO.listar: " + e.getMessage()); }
        return out;
    }

    public boolean existeNombre(String nombre, Integer excluirId) {
        String sql = "SELECT COUNT(*) FROM carrera WHERE UPPER(TRIM(nombre)) = UPPER(TRIM(?))";
        if (excluirId != null) sql += " AND id <> ?";
        try (Connection c = ConexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nombre);
            if (excluirId != null) ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("CarreraDAO.existeNombre: " + e.getMessage());
            return true;
        }
    }

    public int insertar(String nombre) {
        String sql = "INSERT INTO carrera (nombre) VALUES (?)";
        try (Connection c = ConexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            if (ps.executeUpdate() == 0) return -1;
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (SQLException e) {
            System.err.println("CarreraDAO.insertar: " + e.getMessage());
            return -1;
        }
    }

    public boolean actualizar(int id, String nuevoNombre) {
        String sql = "UPDATE carrera SET nombre=? WHERE id=?";
        try (Connection c = ConexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nuevoNombre);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("CarreraDAO.actualizar: " + e.getMessage());
            return false;
        }
    }

    /**
     * Elimina la carrera y, antes, borra sus vínculos en empresa_carrera.
     * No elimina empresas.
     */
    public boolean eliminar(int id) {
        try (Connection c = ConexionBD.getConnection()) {
            if (c == null) throw new SQLException("Sin conexión");
            boolean prevAuto = c.getAutoCommit();
            c.setAutoCommit(false);
            int rows;

            // 1) quitar relaciones con empresas
            try (PreparedStatement ps1 = c.prepareStatement(
                    "DELETE FROM empresa_carrera WHERE carrera_id = ?")) {
                ps1.setInt(1, id);
                ps1.executeUpdate(); // no importa cuántas se borren
            }

            // 2) borrar carrera
            try (PreparedStatement ps2 = c.prepareStatement(
                    "DELETE FROM carrera WHERE id = ?")) {
                ps2.setInt(1, id);
                rows = ps2.executeUpdate();
            }

            if (rows == 0) { c.rollback(); c.setAutoCommit(prevAuto); return false; }
            c.commit();
            c.setAutoCommit(prevAuto);
            return true;

        } catch (SQLException e) {
            System.err.println("CarreraDAO.eliminar: " + e.getMessage());
            return false;
        }
    }
}
