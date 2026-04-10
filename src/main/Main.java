package main;
import Vistas.*;
import Controlador.*;
import modelo.ConexionBD;
import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
public class Main {
    public static void main(String[] args) {
        // Configurar Look and Feel nativo del sistema
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("No se pudo establecer el Look and Feel: " + e.getMessage());
        }
        
        SwingUtilities.invokeLater(() -> {
            // Intentar conectar a la base de datos
            Connection conn = ConexionBD.getConnection();
            if (conn == null) {
                JOptionPane.showMessageDialog(null,
                        "No se pudo conectar a la base de datos.\nVerifique la conexión.",
                        "Error de Conexión",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            
            // Migrar contraseñas automáticamente si es necesario
            migrarPasswordsAutomaticamente();
            
            // Mostrar ventana de selección de rol
            mostrarSelectorRol();
        });
    }
    
    /**
     * Método para migrar contraseñas automáticamente
     */
    private static void migrarPasswordsAutomaticamente() {
        try (Connection conn = ConexionBD.getConnection()) {
            // Verificar si hay contraseñas que necesitan migración
            String sqlCheck = "SELECT COUNT(*) as count FROM usuario WHERE LENGTH(password_hash) < 64";
            
            try (PreparedStatement stmt = conn.prepareStatement(sqlCheck);
                 ResultSet rs = stmt.executeQuery()) {
                
                if (rs.next() && rs.getInt("count") > 0) {
                    System.out.println("Migrando contraseñas a formato hash...");
                    
                    // Migrar contraseñas usando función SHA2 de MySQL
                    String sqlMigrate = "UPDATE usuario SET password_hash = SHA2(password_hash, 256) " +
                                      "WHERE LENGTH(password_hash) < 64";
                    
                    try (PreparedStatement migrateStmt = conn.prepareStatement(sqlMigrate)) {
                        int filasAfectadas = migrateStmt.executeUpdate();
                        System.out.println("Contraseñas migradas: " + filasAfectadas);
                        
                        if (filasAfectadas > 0) {
                            JOptionPane.showMessageDialog(null,
                                "Se migraron " + filasAfectadas + " contraseñas a formato seguro.\n" +
                                "El sistema ahora usa encriptación SHA-256.",
                                "Migración Completada",
                                JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                } else {
                    System.out.println("Las contraseñas ya están en formato hash.");
                }
            }
        } catch (Exception e) {
            System.err.println("Error durante la migración: " + e.getMessage());
            JOptionPane.showMessageDialog(null,
                "Error al migrar contraseñas: " + e.getMessage() +
                "\nPor favor, ejecute manualmente: UPDATE usuario SET password_hash = SHA2(password_hash, 256)",
                "Error de Migración",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static void mostrarSelectorRol() {
        RolSelectorFrame selector = new RolSelectorFrame(new RolSelectorFrame.RolSeleccionadoCallback() {
            @Override
            public void onRolSeleccionado(String rol) {
                if ("Administrador".equals(rol)) {
                    abrirLoginAdministrador();
                } else if ("Alumno".equals(rol)) {
                    abrirMenuAlumno();
                }
            }
        });
        
        selector.setVisible(true);
    }
    
    private static void abrirLoginAdministrador() {
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            LoginControlador ctrl = new LoginControlador(login);
            ctrl.iniciar();
        });
    }
    
    private static void abrirMenuAlumno() {
        SwingUtilities.invokeLater(() -> {
            MenuPrincipalAlumno menuAlumno = new MenuPrincipalAlumno();
            menuAlumno.setVisible(true);
        });
    }
}