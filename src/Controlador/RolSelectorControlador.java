package Controlador;
import Vistas.*;
import javax.swing.*;

public class RolSelectorControlador {
    private final RolSelectorFrame view;
    
    public RolSelectorControlador(RolSelectorFrame view) {
        this.view = view;
        initControlador();
    }
    
    private void initControlador() {
        // Administrador
        view.getBtnAdministrador().addActionListener(e -> {
            abrirLoginAdministrador();
        });
        
        // Alumno/Docente
        view.getBtnAlumno().addActionListener(e -> {
            abrirMenuAlumno();
        });
        
        // Salir del sistema
        view.getBtnSalir().addActionListener(e -> {
            salirDelSistema();
        });
    }
    
    private void abrirLoginAdministrador() {
        // Cerrar la ventana de selección
        view.dispose();
        
        // Crear y mostrar la ventana de login
        LoginFrame loginFrame = new LoginFrame();
        LoginControlador loginController = new LoginControlador(loginFrame);
        loginController.iniciar();
    }
    
    private void abrirMenuAlumno() {
        // Cerrar completamente la ventana de selección
        view.setVisible(false);
        view.dispose();
        
        // Asegurar que se liberen los recursos
        System.gc();
        
        // Crear y mostrar el menú de alumno
        SwingUtilities.invokeLater(() -> {
            MenuPrincipalAlumno menuAlumno = new MenuPrincipalAlumno();
            menuAlumno.setVisible(true);
        });
    }
    
    private void salirDelSistema() {
        int confirmacion = JOptionPane.showConfirmDialog(
            view,
            "¿Está seguro que desea salir del sistema?",
            "Confirmar salida",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
    
    public void iniciar() {
        view.setVisible(true);
    }
}