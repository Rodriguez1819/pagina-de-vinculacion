package Controlador;

import Vistas.RegistrarEmpresaFrame;
import modelo.Empresa;
import modelo.dao.EmpresaDAO;
import util.Catalogos;

import javax.swing.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RegistrarEmpresaControlador {

    private final RegistrarEmpresaFrame view;
    private final EmpresaDAO dao = new EmpresaDAO();
    private final Runnable onSaved; // para refrescar una tabla en Gestión (opcional)

    public RegistrarEmpresaControlador(RegistrarEmpresaFrame view, Runnable onSaved) {
        this.view = view;
        this.onSaved = onSaved;
        init();
    }

    public RegistrarEmpresaControlador(RegistrarEmpresaFrame view) {
        this(view, null);
    }

    private void init() {
        // Acciones principales
        view.getBtnGuardarEmpresa().addActionListener(e -> guardar());
        view.getBtnRegresar().addActionListener(e -> view.dispose());

        // Navegación por pestañas (igual que RealizarSugerenciaControlador)
        view.getBtnSiguiente().addActionListener(e -> siguientePestana());
        view.getBtnAnterior().addActionListener(e -> anteriorPestana());
    }

    private void siguientePestana() {
        int current = view.getSelectedTabIndex();

        if (current == 0 && !validarPrimerPaso()) {
            warn("Por favor completa todos los campos de información básica antes de continuar.");
            return;
        }
        if (current == 1 && !validarSegundoPaso()) {
            warn("Por favor completa los campos obligatorios de información de contacto.");
            return;
        }

        view.enableTab(current + 1, true);
        view.setSelectedTab(current + 1);
        view.updateNavigationButtons();
    }

    private void anteriorPestana() {
        int current = view.getSelectedTabIndex();
        if (current > 0) {
            view.setSelectedTab(current - 1);
            view.updateNavigationButtons();
        }
    }

    private boolean validarPrimerPaso() {
        return !view.getTxtNombreEmpresa().getText().trim().isEmpty() &&
               !view.getTxtCalle().getText().trim().isEmpty() &&
               !view.getTxtNumero().getText().trim().isEmpty() &&
               !view.getTxtColoniaBarrio().getText().trim().isEmpty() &&
               !view.getTxtCP().getText().trim().isEmpty() &&
               !view.getTxtCiudad().getText().trim().isEmpty();
    }

    private boolean validarSegundoPaso() {
        return !view.getTxtTelefono1().getText().trim().isEmpty() &&
               !view.getTxtCorreoElectronico().getText().trim().isEmpty() &&
               !view.getTxtRepresentante().getText().trim().isEmpty();
    }

    private boolean validarTercerPaso() {
        return view.getComboTipoEmpresa().getSelectedIndex() > 0 &&
               view.getComboAreaInteres().getSelectedIndex() > 0 &&
               view.getComboUbicacion().getSelectedIndex() > 0 &&
               !view.getSelectedCareers().isEmpty();
    }

    private boolean validarTodos() {
        // Paso 1
        if (!validarPrimerPaso()) {
            view.setSelectedTab(0);
            warn("Completa todos los campos de información básica.");
            return false;
        }
        // Paso 2
        if (!validarSegundoPaso()) {
            view.setSelectedTab(1);
            warn("Completa todos los campos obligatorios de información de contacto.");
            return false;
        }
        // Paso 3
        if (!validarTercerPaso()) {
            view.setSelectedTab(2);
            warn("Completa todos los campos de clasificación empresarial (incluye al menos una carrera aplicable).");
            return false;
        }

        // Email
        String email = view.getTxtCorreoElectronico().getText().trim();
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            view.setSelectedTab(1);
            warn("Ingresa un correo electrónico válido.");
            return false;
        }

        // CP
        String cp = view.getTxtCP().getText().trim();
        if (!cp.matches("\\d{5}")) {
            view.setSelectedTab(0);
            warn("El código postal debe tener exactamente 5 dígitos.");
            return false;
        }

        return true;
    }

    private void guardar() {
        if (!validarTodos()) return;

        Empresa emp = view.getFormEmpresa();
        List<String> carrerasSel = view.getSelectedCareers();
        emp.setCarrerasAplicables(carrerasSel);

        try {
            if (view.isModoEdicion()) {
                dao.actualizar(emp);
                info("Cambios guardados.");
            } else {
                dao.insertar(emp);
                info("Empresa registrada con éxito.");
            }

            // refrescar catálogos (por si algo cambió)
            Catalogos.refreshCache();

            if (onSaved != null) onSaved.run();
            view.dispose();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Error al guardar:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(view, msg, "Validación de datos", JOptionPane.WARNING_MESSAGE);
    }
    private void info(String msg) {
        JOptionPane.showMessageDialog(view, msg, "OK", JOptionPane.INFORMATION_MESSAGE);
    }
}
