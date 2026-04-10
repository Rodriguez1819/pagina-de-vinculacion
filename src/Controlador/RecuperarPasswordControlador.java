package Controlador;

import modelo.RespuestasSeguridadModelo;
import Vistas.RecuperarPasswordVista;
import Vistas.LoginFrame;
import Vistas.MenuPrincipalEncargada;
import Controlador.LoginControlador;
import javax.swing.*;
import java.awt.*;

/**
 * Controlador para la funcionalidad de recuperación de contraseña
 */
public class RecuperarPasswordControlador {

    private RecuperarPasswordVista vista;
    private RespuestasSeguridadModelo modelo;
    private boolean respuestasValidadas;
    private boolean desdeEncargada;
    private MenuPrincipalEncargada menuEncargada; // Referencia al menú

    // Constructor modificado para aceptar referencia al menú
    public RecuperarPasswordControlador(RecuperarPasswordVista vista, boolean desdeEncargada, MenuPrincipalEncargada menuEncargada) {
        this.vista = vista;
        this.modelo = new RespuestasSeguridadModelo();
        this.respuestasValidadas = false;
        this.desdeEncargada = desdeEncargada;
        this.menuEncargada = menuEncargada; // Guardar referencia
        this.inicializar(); // Llamar a inicializar desde el constructor
    }

    // Constructor alternativo para compatibilidad
    public RecuperarPasswordControlador(RecuperarPasswordVista vista, boolean desdeEncargada) {
        this(vista, desdeEncargada, null);
    }

    // Constructor alternativo para compatibilidad
    public RecuperarPasswordControlador(RecuperarPasswordVista vista) {
        this(vista, false, null);
    }

    /**
     * Inicializa el controlador y carga las preguntas de seguridad.
     */
    public void inicializar() {
        if (!desdeEncargada) {
            cargarPreguntasSeguridad();
        } else {
            // Si es desde encargada, habilitar campos de contraseña directamente
            vista.habilitarCamposPassword();
        }
    }

    /**
     * Carga las preguntas de seguridad DINÁMICAMENTE desde la base de datos.
     */
    private void cargarPreguntasSeguridad() {
        try {
            // Obtener preguntas dinámicamente de la base de datos
            String[] preguntas = modelo.obtenerPreguntasSeguridad();
            
            if (preguntas != null && preguntas.length == 2) {
                vista.establecerPregunta1(preguntas[0]);
                vista.establecerPregunta2(preguntas[1]);
                System.out.println("DEBUG - Preguntas cargadas: " + preguntas[0] + " | " + preguntas[1]);
            } else {
                vista.mostrarMensaje("✗ No se encontraron preguntas de seguridad configuradas en la base de datos", true);
            }

            if (!modelo.existenRespuestasConfiguradas()) {
                vista.mostrarMensaje("✗ No se encontraron respuestas de seguridad configuradas en la base de datos", true);
            }

        } catch (Exception e) {
            vista.mostrarMensaje("✗ Error al cargar las preguntas: " + e.getMessage(), true);
            System.err.println("Error al cargar preguntas: " + e.getMessage());
        }
    }

    /**
     * Valida las respuestas proporcionadas por el usuario contra la BD.
     */
    public void validarRespuestas() {
        if (desdeEncargada) {
            respuestasValidadas = true;
            vista.habilitarCamposPassword();
            return;
        }

        String respuesta1 = vista.getRespuesta1();
        String respuesta2 = vista.getRespuesta2();

        if (respuesta1.isEmpty() || respuesta2.isEmpty()) {
            vista.mostrarMensaje("✗ Por favor completa ambas respuestas", true);
            return;
        }

        if (respuesta1.length() < 2 || respuesta2.length() < 2) {
            vista.mostrarMensaje("✗ Las respuestas deben tener al menos 2 caracteres", true);
            return;
        }

        try {
            boolean sonCorrectas = modelo.validarRespuestas(respuesta1, respuesta2);

            if (sonCorrectas) {
                respuestasValidadas = true;
                vista.habilitarCamposPassword();
                vista.mostrarMensaje("✓ Respuestas correctas. Ahora puedes cambiar tu contraseña", false);
            } else {
                vista.mostrarMensaje("✗ Respuestas incorrectas. Verifica e intenta nuevamente", true);
            }

        } catch (Exception e) {
            vista.mostrarMensaje("✗ Error al validar respuestas: " + e.getMessage(), true);
            System.err.println("Error en validación: " + e.getMessage());
        }
    }

    /**
     * Procesa el cambio de contraseña.
     */
    public void cambiarPassword() {
        if (!desdeEncargada && !respuestasValidadas) {
            vista.mostrarMensaje("✗ Primero debes validar las respuestas de seguridad", true);
            return;
        }

        String nuevaPassword = vista.getNuevaPassword();
        String repetirPassword = vista.getRepetirPassword();

        if (!validarDatosPassword(nuevaPassword, repetirPassword)) {
            return;
        }

        try {
            boolean actualizada = modelo.actualizarPassword(nuevaPassword);

            if (actualizada) {
                vista.mostrarMensaje("✓ Contraseña actualizada exitosamente", false);

                SwingUtilities.invokeLater(() -> {
                    String mensaje = "¡Contraseña cambiada exitosamente!\n\n";

                    if (desdeEncargada) {
                        mensaje += "Tu contraseña ha sido actualizada correctamente.";
                        vista.mostrarDialogoExito(mensaje);

                        Timer timer = new Timer(1500, e -> regresarAlMenuEncargada());
                        timer.setRepeats(false);
                        timer.start();
                    } else {
                        mensaje += "Ahora serás redirigido al login para ingresar con tu nueva contraseña.";
                        vista.mostrarDialogoExito(mensaje);

                        Timer timer = new Timer(1500, e -> regresarAlLogin());
                        timer.setRepeats(false);
                        timer.start();
                    }
                });

            } else {
                vista.mostrarMensaje("✗ Error al actualizar la contraseña en la base de datos", true);
            }

        } catch (Exception e) {
            vista.mostrarMensaje("✗ Error interno: " + e.getMessage(), true);
            System.err.println("Error al cambiar contraseña: " + e.getMessage());
        }
    }

    /**
     * Regresa al menú de encargada.
     */
    public void regresarAlMenuEncargada() {
        try {
            System.out.println("🔄 Cerrando ventana de recuperación y regresando al menú de encargada...");
            vista.cerrarVentana();

            if (menuEncargada != null) {
                SwingUtilities.invokeLater(() -> {
                    Window menuWindow = SwingUtilities.getWindowAncestor(menuEncargada);
                    if (menuWindow != null) {
                        menuWindow.setVisible(true);
                        menuWindow.toFront();
                        menuWindow.requestFocus();
                        System.out.println("✅ Volviendo al menú principal existente");
                    } else {
                        crearNuevoMenuEncargada();
                    }
                });
            } else {
                crearNuevoMenuEncargada();
            }

        } catch (Exception e) {
            System.err.println("Error en regresarAlMenuEncargada: " + e.getMessage());
            e.printStackTrace();
            crearNuevoMenuEncargada();
        }
    }

    /**
     * Regresa al login principal.
     */
    public void regresarAlLogin() {
        try {
            System.out.println("🔄 Cerrando ventana de recuperación y regresando al login...");
            vista.cerrarVentana();
            
            SwingUtilities.invokeLater(() -> {
                try {
                    LoginFrame loginFrame = new LoginFrame();
                    // El constructor de LoginControlador ya inicializa los listeners
                    LoginControlador loginControlador = new LoginControlador(loginFrame);
                    // Llamar iniciar() para hacer visible la ventana
                    loginControlador.iniciar();
                    System.out.println("✅ Login abierto correctamente con controlador inicializado");
                } catch (Exception ex) {
                    System.err.println("❌ Error al abrir login: " + ex.getMessage());
                    ex.printStackTrace();
                    
                    // Fallback: intentar abrir login sin controlador
                    try {
                        LoginFrame fallbackLogin = new LoginFrame();
                        fallbackLogin.setVisible(true);
                        System.out.println("⚠️ Login abierto en modo fallback");
                    } catch (Exception ex2) {
                        JOptionPane.showMessageDialog(null,
                                "No se pudo abrir el login. La aplicación se cerrará.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        System.exit(1);
                    }
                }
            });
            
        } catch (Exception e) {
            System.err.println("Error en regresarAlLogin: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Método auxiliar para crear un nuevo menú de encargada.
     */
    private void crearNuevoMenuEncargada() {
        SwingUtilities.invokeLater(() -> {
            try {
                MenuPrincipalEncargada nuevoMenu = new MenuPrincipalEncargada();
                JFrame frame = new JFrame("Panel Administrativo - Área de Vinculación");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setContentPane(nuevoMenu);
                frame.pack();
                frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                System.out.println("✅ Nuevo menú de encargada creado");
            } catch (Exception ex) {
                System.err.println("❌ Error al crear nuevo menú: " + ex.getMessage());
                ex.printStackTrace();

                JOptionPane.showMessageDialog(null,
                        "No se pudo regresar al menú principal. La aplicación se cerrará.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }

    /**
     * Valida los datos de la nueva contraseña.
     * @param nuevaPassword Nueva contraseña
     * @param repetirPassword Confirmación de la nueva contraseña
     * @return true si los datos son válidos
     */
    private boolean validarDatosPassword(String nuevaPassword, String repetirPassword) {
        if (nuevaPassword.isEmpty() || repetirPassword.isEmpty()) {
            vista.mostrarMensaje("✗ Por favor completa ambos campos de contraseña", true);
            return false;
        }

        if (nuevaPassword.length() < 4) {
            vista.mostrarMensaje("✗ La contraseña debe tener al menos 4 caracteres", true);
            return false;
        }

        if (nuevaPassword.length() > 50) {
            vista.mostrarMensaje("✗ La contraseña no puede tener más de 50 caracteres", true);
            return false;
        }

        if (!nuevaPassword.equals(repetirPassword)) {
            vista.mostrarMensaje("✗ Las contraseñas no coinciden", true);
            return false;
        }

        if (nuevaPassword.trim().isEmpty()) {
            vista.mostrarMensaje("✗ La contraseña no puede contener solo espacios", true);
            return false;
        }

        return true;
    }
}