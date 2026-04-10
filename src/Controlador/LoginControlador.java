package Controlador;
import Vistas.*;
import modelo.LoginModelo;
import main.Main;
import javax.swing.*;

public class LoginControlador {
    private final LoginFrame view;
    private final LoginModelo modelo;
    
    public LoginControlador(LoginFrame view) {
        this.view = view;
        this.modelo = new LoginModelo();
        initControlador();
    }
    
    private void initControlador() {
        // Configurar evento del botón login
        view.getBtnLogin().addActionListener(e -> autenticar());
        
        // Configurar evento Enter en el campo de contraseña
        view.getTxtPassword().addActionListener(e -> autenticar());
    }
    
    private void autenticar() {
        // Obtener contraseña del campo
        String password = new String(view.getTxtPassword().getPassword()).trim();
        
        // Validación básica
        if (password.isEmpty()) {
            view.mostrarMensaje("Por favor ingresa tu contraseña", true);
            return;
        }
        
        // Limpiar mensaje anterior
        view.ocultarMensaje();
        
        try {
            // Validar contraseña del administrador contra la base de datos
            if (modelo.autenticarAdministrador(password)) {
                String nombreAdmin = modelo.obtenerNombreAdministrador();
                
                JOptionPane.showMessageDialog(view, 
                    "¡Bienvenido, " + nombreAdmin + "!\nAcceso concedido al sistema.", 
                    "Login Exitoso", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Crear y mostrar ventana principal del administrador
                try {
                    MainWindow root = new MainWindow();
                    root.mostrar("encargada");
                    root.setVisible(true);
                    view.dispose();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(view, 
                        "Error al acceder al sistema: " + e.getMessage(), 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } else {
                mostrarErrorAutenticacion();
            }
        } catch (Exception e) {
            view.mostrarMensaje("✗ Error de conexión a la base de datos", true);
            System.err.println("Error en autenticación: " + e.getMessage());
            e.printStackTrace(); // ← AGREGADO para debugging
        }
        
        // Limpiar campo de contraseña por seguridad
        view.getTxtPassword().setText("");
    }
    
    private void mostrarErrorAutenticacion() {
        view.mostrarMensaje("❌ Contraseña incorrecta", true);
        
        // Ocultar mensaje de error automáticamente después de 3 segundos
        Timer timer = new Timer(3000, e -> view.ocultarMensaje());
        timer.setRepeats(false);
        timer.start();
    }
    
    public void iniciar() {
        view.setVisible(true);
    }
}