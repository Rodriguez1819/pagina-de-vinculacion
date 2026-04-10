package modelo;

import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import util.SecurityUtil;

public class RespuestasSeguridadModelo {

    private static final String URL_BD = "jdbc:mysql://localhost:3306/vinculacion";
    private static final String USUARIO_BD = "root";
    private static final String PASSWORD_BD = "";

    /**
     * Clase interna para representar las respuestas de seguridad
     */
    public static class RespuestasSeguridad {

        private String pregunta1;
        private String respuesta1;
        private String pregunta2;
        private String respuesta2;

        public RespuestasSeguridad(String pregunta1, String respuesta1, String pregunta2, String respuesta2) {
            this.pregunta1 = pregunta1;
            this.respuesta1 = respuesta1;
            this.pregunta2 = pregunta2;
            this.respuesta2 = respuesta2;
        }

        // Getters
        public String getPregunta1() {
            return pregunta1;
        }

        public String getRespuesta1() {
            return respuesta1;
        }

        public String getPregunta2() {
            return pregunta2;
        }

        public String getRespuesta2() {
            return respuesta2;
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
     * Obtiene las preguntas Y respuestas de seguridad del administrador (usuario_id = 1)
     * AHORA obtiene las preguntas dinámicamente de la base de datos
     *
     * @return RespuestasSeguridad o null si no se encuentran
     */
    public RespuestasSeguridad obtenerRespuestasSeguridad() {
        try (Connection conn = obtenerConexion()) {
            String sql = "SELECT pregunta_1, respuesta_1, pregunta_2, respuesta_2 "
                    + "FROM respuestas_seguridad WHERE usuario_id = 1";

            try (PreparedStatement stmt = conn.prepareStatement(sql); 
                 ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return new RespuestasSeguridad(
                            rs.getString("pregunta_1"),
                            rs.getString("respuesta_1"),
                            rs.getString("pregunta_2"),
                            rs.getString("respuesta_2")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener respuestas de seguridad: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Obtiene solo las preguntas de seguridad (para mostrar en la vista)
     * @return Array con las dos preguntas, o null si no se encuentran
     */
    public String[] obtenerPreguntasSeguridad() {
        RespuestasSeguridad data = obtenerRespuestasSeguridad();
        if (data != null) {
            return new String[]{data.getPregunta1(), data.getPregunta2()};
        }
        return null;
    }

    /**
     * Valida las respuestas proporcionadas por el usuario
     *
     * @param respuestaUsuario1 Primera respuesta del usuario
     * @param respuestaUsuario2 Segunda respuesta del usuario
     * @return true si ambas respuestas son correctas
     */
    public boolean validarRespuestas(String respuestaUsuario1, String respuestaUsuario2) {
        RespuestasSeguridad respuestasCorrectas = obtenerRespuestasSeguridad();

        if (respuestasCorrectas == null) {
            return false;
        }

        // Comparación case-insensitive y sin espacios extra
        String resp1Limpia = respuestaUsuario1.trim().toLowerCase();
        String resp2Limpia = respuestaUsuario2.trim().toLowerCase();
        String correcta1Limpia = respuestasCorrectas.getRespuesta1().trim().toLowerCase();
        String correcta2Limpia = respuestasCorrectas.getRespuesta2().trim().toLowerCase();

        return resp1Limpia.equals(correcta1Limpia) && resp2Limpia.equals(correcta2Limpia);
    }

    /**
     * Actualiza la contraseña del administrador en la base de datos CON HASH
     * SHA-256
     *
     * @param nuevaPassword Nueva contraseña en texto plano
     * @return true si la actualización fue exitosa
     */
    public boolean actualizarPassword(String nuevaPassword) {
        try (Connection conn = obtenerConexion()) {
            String sql = "UPDATE usuario SET password_hash = ? WHERE id = 1";

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                // Usar SecurityUtil en lugar del método local
                String hash = SecurityUtil.hashPassword(nuevaPassword);
                stmt.setString(1, hash);

                int filasAfectadas = stmt.executeUpdate();
                System.out.println("DEBUG - Contraseña actualizada: " + (filasAfectadas > 0));
                return filasAfectadas > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al actualizar contraseña: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean existenRespuestasConfiguradas() {
        RespuestasSeguridad respuestas = obtenerRespuestasSeguridad();
        return respuestas != null;
    }

    /**
     * Obtiene información del usuario administrador
     *
     * @return String con el nombre del usuario o null si no existe
     */
    public String obtenerNombreUsuario() {
        try (Connection conn = obtenerConexion()) {
            String sql = "SELECT CONCAT(nombre, ' ', apellido) as nombre_completo "
                    + "FROM usuario WHERE id = 1";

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