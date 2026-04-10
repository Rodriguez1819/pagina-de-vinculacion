package Controlador;

import modelo.CambiarPreguntasSeguridadModelo;
import Vistas.CambiarPreguntasSeguridadFrame;
import Vistas.MenuPrincipalEncargada;
import javax.swing.*;
import java.awt.*;

/**
 * Controlador para cambiar las preguntas de seguridad
 */
public class CambiarPreguntasSeguridadControlador {
    
    private CambiarPreguntasSeguridadFrame vista;
    private CambiarPreguntasSeguridadModelo modelo;
    private boolean passwordValidado = false;

    public CambiarPreguntasSeguridadControlador(CambiarPreguntasSeguridadFrame vista) {
        this.vista = vista;
        this.modelo = new CambiarPreguntasSeguridadModelo();
    }

    /**
     * Valida la contraseña actual del administrador
     */
    public void validarPassword() {
        String passwordActual = vista.getPasswordActual();
        
        if (passwordActual.isEmpty()) {
            vista.mostrarMensaje("✗ Por favor ingresa tu contraseña actual", true);
            return;
        }
        
        if (passwordActual.length() < 4) {
            vista.mostrarMensaje("✗ La contraseña debe tener al menos 4 caracteres", true);
            return;
        }
        
        try {
            boolean esValida = modelo.validarPasswordActual(passwordActual);
            
            if (esValida) {
                passwordValidado = true;
                vista.habilitarCamposPreguntas();
                vista.mostrarMensaje("✓ Contraseña validada correctamente", false);
                
                // Cargar preguntas actuales
                cargarPreguntasActuales();
            } else {
                vista.mostrarMensaje("✗ Contraseña incorrecta", true);
            }
            
        } catch (Exception e) {
            vista.mostrarMensaje("✗ Error al validar contraseña: " + e.getMessage(), true);
            System.err.println("Error en validación de contraseña: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Carga las preguntas actuales en los campos de texto
     */
    private void cargarPreguntasActuales() {
        try {
            CambiarPreguntasSeguridadModelo.PreguntasSeguridad preguntasActuales = modelo.obtenerPreguntasActuales();
            
            if (preguntasActuales != null) {
                // Pre-llenar los campos con las preguntas actuales
                SwingUtilities.invokeLater(() -> {
                    vista.getPregunta1Campo().setText(preguntasActuales.getPregunta1());
                    vista.getPregunta2Campo().setText(preguntasActuales.getPregunta2());
                });
            }
        } catch (Exception e) {
            System.err.println("Error al cargar preguntas actuales: " + e.getMessage());
        }
    }

    /**
     * Guarda los cambios en las preguntas de seguridad
     */
    public void guardarCambios() {
        if (!passwordValidado) {
            vista.mostrarMensaje("✗ Primero debes validar tu contraseña", true);
            return;
        }
        
        String pregunta1 = vista.getPregunta1();
        String respuesta1 = vista.getRespuesta1();
        String pregunta2 = vista.getPregunta2();
        String respuesta2 = vista.getRespuesta2();
        
        // Validar campos
        if (!validarDatos(pregunta1, respuesta1, pregunta2, respuesta2)) {
            return;
        }
        
        try {
            boolean actualizado = modelo.actualizarPreguntasSeguridad(pregunta1, respuesta1, pregunta2, respuesta2);
            
            if (actualizado) {
                vista.mostrarMensaje("✓ Preguntas de seguridad actualizadas exitosamente", false);
                
                SwingUtilities.invokeLater(() -> {
                    String mensaje = "¡Preguntas de seguridad cambiadas exitosamente!\n\n" +
                                   "Las nuevas preguntas han sido guardadas correctamente.\n" +
                                   "Ahora regresarás al menú principal.";
                    vista.mostrarDialogoExito(mensaje);
                    
                    Timer timer = new Timer(1500, e -> regresarAlMenu());
                    timer.setRepeats(false);
                    timer.start();
                });
                
            } else {
                vista.mostrarMensaje("✗ Error al actualizar las preguntas en la base de datos", true);
            }
            
        } catch (Exception e) {
            vista.mostrarMensaje("✗ Error interno: " + e.getMessage(), true);
            System.err.println("Error al guardar cambios: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Valida los datos ingresados
     */
    private boolean validarDatos(String pregunta1, String respuesta1, String pregunta2, String respuesta2) {
        if (pregunta1.isEmpty() || respuesta1.isEmpty() || pregunta2.isEmpty() || respuesta2.isEmpty()) {
            vista.mostrarMensaje("✗ Por favor completa todos los campos", true);
            return false;
        }
        
        if (pregunta1.length() < 10) {
            vista.mostrarMensaje("✗ La pregunta 1 debe tener al menos 10 caracteres", true);
            return false;
        }
        
        if (pregunta2.length() < 10) {
            vista.mostrarMensaje("✗ La pregunta 2 debe tener al menos 10 caracteres", true);
            return false;
        }
        
        if (respuesta1.length() < 2) {
            vista.mostrarMensaje("✗ La respuesta 1 debe tener al menos 2 caracteres", true);
            return false;
        }
        
        if (respuesta2.length() < 2) {
            vista.mostrarMensaje("✗ La respuesta 2 debe tener al menos 2 caracteres", true);
            return false;
        }
        
        if (pregunta1.length() > 255) {
            vista.mostrarMensaje("✗ La pregunta 1 no puede tener más de 255 caracteres", true);
            return false;
        }
        
        if (pregunta2.length() > 255) {
            vista.mostrarMensaje("✗ La pregunta 2 no puede tener más de 255 caracteres", true);
            return false;
        }
        
        if (respuesta1.length() > 100) {
            vista.mostrarMensaje("✗ La respuesta 1 no puede tener más de 100 caracteres", true);
            return false;
        }
        
        if (respuesta2.length() > 100) {
            vista.mostrarMensaje("✗ La respuesta 2 no puede tener más de 100 caracteres", true);
            return false;
        }
        
        if (pregunta1.equals(pregunta2)) {
            vista.mostrarMensaje("✗ Las preguntas deben ser diferentes", true);
            return false;
        }
        
        if (respuesta1.toLowerCase().equals(respuesta2.toLowerCase())) {
            vista.mostrarMensaje("✗ Las respuestas deben ser diferentes", true);
            return false;
        }
        
        return true;
    }

    /**
     * Regresa al menú principal de la encargada
     */
    public void regresarAlMenu() {
        try {
            System.out.println("🔄 Cerrando ventana de cambio de preguntas y regresando al menú...");
            vista.cerrarVentana();
            
            SwingUtilities.invokeLater(() -> {
                try {
                    MenuPrincipalEncargada menu = new MenuPrincipalEncargada();
                    JFrame frame = new JFrame("Panel Administrativo - Área de Vinculación");
                    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    frame.setContentPane(menu);
                    frame.pack();
                    frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
                    frame.setLocationRelativeTo(null);
                    frame.setVisible(true);
                    System.out.println("✅ Menú de encargada abierto correctamente");
                } catch (Exception ex) {
                    System.err.println("❌ Error al abrir menú: " + ex.getMessage());
                    ex.printStackTrace();
                    
                    JOptionPane.showMessageDialog(null,
                            "No se pudo regresar al menú principal. La aplicación se cerrará.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            });
            
        } catch (Exception e) {
            System.err.println("Error en regresarAlMenu: " + e.getMessage());
            e.printStackTrace();
        }
    }
}