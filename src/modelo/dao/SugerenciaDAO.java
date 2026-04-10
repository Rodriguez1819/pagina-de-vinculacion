package modelo.dao;

import modelo.Sugerencia;
import modelo.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SugerenciaDAO {

    public Sugerencia obtenerPorId(int id) {
        String sql = """
            SELECT s.id, s.usuario_id, s.nombre_empresa, s.direccion, s.telefonos, 
                   s.correo_electronico, s.representante, s.fecha_registro, s.estatus,
                   te.nombre AS tipo_empresa, ai.nombre AS area_interes, u.nombre AS ubicacion,
                   s.sugerida_por, s.carrera_sugerida  -- Nuevos campos añadidos
            FROM sugerencia s
            LEFT JOIN tipo_empresa te ON s.tipo_empresa_id = te.id
            LEFT JOIN area_interes ai ON s.area_interes_id = ai.id  
            LEFT JOIN ubicacion u ON s.ubicacion_id = u.id
            WHERE s.id = ?
            """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Sugerencia s = new Sugerencia(
                            rs.getInt("id"),
                            rs.getInt("usuario_id"),
                            rs.getString("nombre_empresa"),
                            rs.getString("direccion"),
                            rs.getString("telefonos"),
                            rs.getString("correo_electronico"),
                            rs.getString("representante"),
                            rs.getString("tipo_empresa"),
                            rs.getString("ubicacion"),
                            rs.getString("area_interes"),
                            rs.getTimestamp("fecha_registro").toLocalDateTime(),
                            new ArrayList<>(),
                            rs.getString("sugerida_por"),        // Nuevo campo
                            rs.getString("carrera_sugerida")     // Nuevo campo
                    );
                    s.setAprobada(rs.getString("estatus"));

                    List<Integer> carreras = obtenerCarrerasPorSugerencia(id, conn);
                    s.getCarrerasIds().addAll(carreras);
                    return s;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener sugerencia: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public void aprobar(int id) { actualizarEstadoAprobacion(id, "Aprobada"); }
    public void desaprobar(int id) { actualizarEstadoAprobacion(id, "Desaprobada"); }

    public List<Sugerencia> listarPendientes() {
        List<Sugerencia> lista = new ArrayList<>();
        String sql = """
            SELECT s.id, s.usuario_id, s.nombre_empresa, s.direccion, s.telefonos, 
                   s.correo_electronico, s.representante, s.fecha_registro, s.estatus,
                   te.nombre AS tipo_empresa, ai.nombre AS area_interes, u.nombre AS ubicacion,
                   s.sugerida_por, s.carrera_sugerida  -- Nuevos campos añadidos
            FROM sugerencia s
            LEFT JOIN tipo_empresa te ON s.tipo_empresa_id = te.id
            LEFT JOIN area_interes ai ON s.area_interes_id = ai.id  
            LEFT JOIN ubicacion u ON s.ubicacion_id = u.id
            WHERE s.estatus = 'Pendiente'
            """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                Sugerencia s = new Sugerencia(
                        id,
                        rs.getInt("usuario_id"),
                        rs.getString("nombre_empresa"),
                        rs.getString("direccion"),
                        rs.getString("telefonos"),
                        rs.getString("correo_electronico"),
                        rs.getString("representante"),
                        rs.getString("tipo_empresa"),
                        rs.getString("ubicacion"),
                        rs.getString("area_interes"),
                        rs.getTimestamp("fecha_registro").toLocalDateTime(),
                        new ArrayList<>(),
                        rs.getString("sugerida_por"),        // Nuevo campo
                        rs.getString("carrera_sugerida")     // Nuevo campo
                );
                List<Integer> carreras = obtenerCarrerasPorSugerencia(id, conn);
                s.getCarrerasIds().addAll(carreras);
                lista.add(s);
            }

        } catch (SQLException e) {
            System.err.println("Error al listar sugerencias: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    /** Inserta sugerencia + carreras. */
    public boolean insertar(Sugerencia s) throws SQLException {
        String sqlSugerencia = """
            INSERT INTO sugerencia 
            (usuario_id, nombre_empresa, direccion, telefonos, correo_electronico, representante,
             tipo_empresa_id, area_interes_id, ubicacion_id, fecha_registro, estatus,
             sugerida_por, carrera_sugerida)  -- Nuevos campos añadidos
            VALUES (?, ?, ?, ?, ?, ?,
                    (SELECT id FROM tipo_empresa WHERE nombre = ?),
                    (SELECT id FROM area_interes WHERE nombre = ?),
                    (SELECT id FROM ubicacion WHERE nombre = ?),
                    ?, 'Pendiente', ?, ?)
            """;

        Connection conn = ConexionBD.getConnection();
        if (conn == null) return false;

        try {
            conn.setAutoCommit(false);

            int idGenerado;
            try (PreparedStatement stmt = conn.prepareStatement(sqlSugerencia, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, s.getIdUsuario());
                stmt.setString(2, s.getNombreEmpresa());
                stmt.setString(3, s.getDireccion());
                stmt.setString(4, s.getTelefonos());
                stmt.setString(5, s.getCorreoElectronico());
                stmt.setString(6, s.getRepresentante());
                stmt.setString(7, s.getTipoEmpresa());
                stmt.setString(8, s.getAreaInteres());
                stmt.setString(9, s.getUbicacion());
                stmt.setTimestamp(10, Timestamp.valueOf(s.getFechaRegistro()));
                stmt.setString(11, s.getSugeridaPor());        // Nuevo campo
                stmt.setString(12, s.getCarreraSugerida());    // Nuevo campo

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    conn.rollback();
                    throw new SQLException("No se pudo insertar la sugerencia");
                }

                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        idGenerado = keys.getInt(1);
                        s.setIdSugerencia(idGenerado);
                    } else {
                        conn.rollback();
                        throw new SQLException("No se obtuvo id generado");
                    }
                }
            }

            if (s.getCarrerasIds() != null && !s.getCarrerasIds().isEmpty()) {
                String sqlCarr = "INSERT INTO sugerencia_carrera (sugerencia_id, carrera_id) VALUES (?, ?)";
                try (PreparedStatement stmtCarr = conn.prepareStatement(sqlCarr)) {
                    for (Integer idCarrera : s.getCarrerasIds()) {
                        stmtCarr.setInt(1, idGenerado);
                        stmtCarr.setInt(2, idCarrera);
                        stmtCarr.addBatch();
                    }
                    stmtCarr.executeBatch();
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            conn.rollback();
            System.err.println("Error al insertar sugerencia: " + e.getMessage());
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    public boolean actualizarEstadoAprobacion(int idSugerencia, String nuevoEstado) {
        String sql = "UPDATE sugerencia SET estatus = ? WHERE id = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nuevoEstado);
            stmt.setInt(2, idSugerencia);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado: " + e.getMessage());
            return false;
        }
    }

    /* ========= relaciones sugerencia <-> carreras ========= */

    // IDs de carrera para la sugerencia
    private List<Integer> obtenerCarrerasPorSugerencia(int idSugerencia, Connection conn) throws SQLException {
        List<Integer> carreras = new ArrayList<>();
        String sql = "SELECT carrera_id FROM sugerencia_carrera WHERE sugerencia_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idSugerencia);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) carreras.add(rs.getInt(1));
            }
        }
        return carreras;
    }

    // Nombres de carreras (para mostrar en "Ver detalle")
    public List<String> obtenerCarrerasNombresPorSugerencia(int idSugerencia) {
        List<String> nombres = new ArrayList<>();
        String sql = """
            SELECT c.nombre
            FROM sugerencia_carrera sc
            JOIN carrera c ON c.id = sc.carrera_id
            WHERE sc.sugerencia_id = ?
            ORDER BY c.nombre
            """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSugerencia);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) nombres.add(rs.getString(1));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener nombres de carreras: " + e.getMessage());
        }
        return nombres;
    }

    /** Helper público para convertir nombre de carrera → id real. */
    public int obtenerIdCarreraPorNombre(String nombreCarrera) {
        String sql = "SELECT id FROM carrera WHERE nombre = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombreCarrera);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo id de carrera: " + e.getMessage());
        }
        return -1;
    }
}