package modelo;

import java.sql.*;
import util.SecurityUtil; // ← Importar la clase utilitaria

public class LoginModelo {
    
    private static final String URL_BD = "jdbc:mysql://localhost:3306/vinculacion";
    private static final String USUARIO_BD = "root";
    private static final String PASSWORD_BD = "";
    
    /**
     * Obtiene una conexión a la base de datos
     */
    private Connection obtenerConexion() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL_BD, USUARIO_BD, PASSWORD_BD);
        } catch (ClassNotFoundException e) {
            System.err.println("Driver MySQL no encontrado: " + e.getMessage());
            throw new SQLException("Driver MySQL no disponible", e);
        }
    }
    
    /**
     * Autentica al administrador contra la base de datos con hash SHA-256
     */
    public boolean autenticarAdministrador(String password) {
        try (Connection conn = obtenerConexion()) {
            String sql = "SELECT id, password_hash FROM usuario WHERE id = 1";
            
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                
                if (rs.next()) {
                    String hashAlmacenado = rs.getString("password_hash");
                    // Usar SecurityUtil en lugar del método local
                    String hashIngresado = SecurityUtil.hashPassword(password);
                    
                    // Debug: verificar hashes
                    System.out.println("DEBUG - Hash almacenado: " + hashAlmacenado);
                    System.out.println("DEBUG - Hash ingresado: " + hashIngresado);
                    System.out.println("DEBUG - Coinciden: " + hashIngresado.equals(hashAlmacenado));
                    
                    return hashIngresado.equals(hashAlmacenado);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al autenticar administrador: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    // ⚠️ ELIMINA este método para evitar duplicación
    // private String hashPassword(String password) { ... }
    
    /**
     * Obtiene información del usuario administrador
     */
    public String obtenerNombreAdministrador() {
        try (Connection conn = obtenerConexion()) {
            String sql = "SELECT CONCAT(nombre, ' ', apellido) as nombre_completo " +
                        "FROM usuario WHERE id = 1";
            
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                
                if (rs.next()) {
                    return rs.getString("nombre_completo");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener nombre de administrador: " + e.getMessage());
        }
        return "Administrador";
    }
}   