package modelo;

import java.sql.*;
import util.SecurityUtil;

public class CambiarPreguntasSeguridadModelo {

    private static final String URL_BD = "jdbc:mysql://localhost:3306/vinculacion";
    private static final String USUARIO_BD = "root";
    private static final String PASSWORD_BD = "";

    /**
     * Clase interna para representar las preguntas de seguridad
     */
    public static class PreguntasSeguridad {
        private String pregunta1;
        private String pregunta2;

        public PreguntasSeguridad(String pregunta1, String pregunta2) {
            this.pregunta1 = pregunta1;
            this.pregunta2 = pregunta2;
        }

        public String getPregunta1() {
            return pregunta1;
        }

        public String getPregunta2() {
            return pregunta2;
        }
    }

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
     * Valida la contraseña actual del administrador
     * @param passwordActual Contraseña a validar
     * @return true si la contraseña es correcta
     */
    public boolean validarPasswordActual(String passwordActual) {
        try (Connection conn = obtenerConexion()) {
            String sql = "SELECT password_hash FROM usuario WHERE id = 1";
            
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                
                if (rs.next()) {
                    String hashAlmacenado = rs.getString("password_hash");
                    String hashIngresado = SecurityUtil.hashPassword(passwordActual);
                    
                    return hashAlmacenado.equals(hashIngresado);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al validar contraseña: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Obtiene las preguntas actuales de seguridad
     * @return PreguntasSeguridad o null si no existen
     */
    public PreguntasSeguridad obtenerPreguntasActuales() {
        try (Connection conn = obtenerConexion()) {
            String sql = "SELECT pregunta_1, pregunta_2 FROM respuestas_seguridad WHERE usuario_id = 1";
            
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                
                if (rs.next()) {
                    return new PreguntasSeguridad(
                        rs.getString("pregunta_1"),
                        rs.getString("pregunta_2")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener preguntas actuales: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Actualiza las preguntas y respuestas de seguridad
     * @param pregunta1 Nueva pregunta 1
     * @param respuesta1 Nueva respuesta 1
     * @param pregunta2 Nueva pregunta 2
     * @param respuesta2 Nueva respuesta 2
     * @return true si se actualizó correctamente
     */
    public boolean actualizarPreguntasSeguridad(String pregunta1, String respuesta1, 
                                               String pregunta2, String respuesta2) {
        try (Connection conn = obtenerConexion()) {
            // Verificar si ya existe un registro
            String sqlVerificar = "SELECT id FROM respuestas_seguridad WHERE usuario_id = 1";
            boolean existeRegistro = false;
            
            try (PreparedStatement stmtVerificar = conn.prepareStatement(sqlVerificar);
                 ResultSet rs = stmtVerificar.executeQuery()) {
                existeRegistro = rs.next();
            }
            
            String sql;
            if (existeRegistro) {
                // Actualizar registro existente
                sql = "UPDATE respuestas_seguridad SET " +
                      "pregunta_1 = ?, respuesta_1 = ?, " +
                      "pregunta_2 = ?, respuesta_2 = ?, " +
                      "fecha_actualizacion = CURRENT_TIMESTAMP " +
                      "WHERE usuario_id = 1";
            } else {
                // Crear nuevo registro
                sql = "INSERT INTO respuestas_seguridad " +
                      "(usuario_id, pregunta_1, respuesta_1, pregunta_2, respuesta_2, " +
                      "fecha_creacion, fecha_actualizacion) " +
                      "VALUES (1, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";
            }
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, pregunta1.trim());
                stmt.setString(2, respuesta1.trim().toLowerCase()); // Guardar respuestas en minúsculas
                stmt.setString(3, pregunta2.trim());
                stmt.setString(4, respuesta2.trim().toLowerCase()); // Guardar respuestas en minúsculas
                
                int filasAfectadas = stmt.executeUpdate();
                System.out.println("DEBUG - Preguntas de seguridad " + 
                                 (existeRegistro ? "actualizadas" : "creadas") + 
                                 ": " + (filasAfectadas > 0));
                return filasAfectadas > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error al actualizar preguntas de seguridad: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Verifica si existen preguntas de seguridad configuradas
     * @return true si existen preguntas configuradas
     */
    public boolean existenPreguntasConfiguradas() {
        try (Connection conn = obtenerConexion()) {
            String sql = "SELECT COUNT(*) as total FROM respuestas_seguridad WHERE usuario_id = 1";
            
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar preguntas configuradas: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Obtiene información del usuario administrador
     * @return String con el nombre del usuario o null si no existe
     */
    public String obtenerNombreUsuario() {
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
            System.err.println("Error al obtener nombre de usuario: " + e.getMessage());
        }
        return null;
    }
}