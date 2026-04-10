package modelo;

import modelo.ConexionBD;
import modelo.Usuario;
import java.sql.*;
import java.time.LocalDateTime;

public class UsuarioDAO {
    
    public Usuario validar(String correoOUsuario, String password) {
        // Primero intentamos con los usuarios hardcodeados para mantener compatibilidad
        if ("Alumnos".equalsIgnoreCase(correoOUsuario) && "1234".equals(password)) {
            return new Usuario("alumnos@sistema.edu", "1234", "Alumno");
        }
        if ("Encargada".equalsIgnoreCase(correoOUsuario) && "admin".equals(password)) {
            return new Usuario("encargada@sistema.edu", "admin", "Encargada");
        }
        
        // Consulta a base de datos
        String sql = "SELECT id, nombre, apellido, correo, password_hash, rol, estatus, fecha_creacion " +
                    "FROM usuario WHERE (correo = ? OR nombre = ?) AND password_hash = ? AND estatus = 'Activo'";
        
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, correoOUsuario);
            ps.setString(2, correoOUsuario);
            ps.setString(3, password);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("correo"),
                        rs.getString("password_hash"),
                        rs.getString("rol"),
                        rs.getString("estatus"),
                        rs.getTimestamp("fecha_creacion").toLocalDateTime()
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al validar usuario: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean insertar(Usuario usuario) {
        String sql = "INSERT INTO usuario (nombre, apellido, correo, password_hash, rol, estatus) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getApellido());
            ps.setString(3, usuario.getCorreo());
            ps.setString(4, usuario.getPasswordHash());
            ps.setString(5, usuario.getRol());
            ps.setString(6, usuario.getEstatus());
            
            int rowsAffected = ps.executeUpdate();
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        usuario.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error al insertar usuario: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
}