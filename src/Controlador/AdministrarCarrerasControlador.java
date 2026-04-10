package Controlador;

import Vistas.AdministrarCarrerasFrame;
import modelo.dao.CarreraDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class AdministrarCarrerasControlador {

    private final AdministrarCarrerasFrame view;
    private final CarreraDAO carreraDAO = new CarreraDAO();

    public AdministrarCarrerasControlador(AdministrarCarrerasFrame view) {
        this.view = view;
        init();
        cargarTabla();
    }

    public void mostrar() { view.setVisible(true); }

    private void init() {
        view.getBtnAgregar().addActionListener(e -> onAgregar());
        view.getBtnEditar().addActionListener(e -> onEditar());
        view.getBtnRegresar().addActionListener(e -> view.dispose());

        // Cada vez que la ventana recobra foco, recarga (por si hubo cambios desde otra pantalla)
        view.addWindowFocusListener(new java.awt.event.WindowAdapter() {
            @Override public void windowGainedFocus(java.awt.event.WindowEvent e) { cargarTabla(); }
        });
    }

    private void cargarTabla() {
        List<CarreraDAO.Item> data = carreraDAO.listar();
        DefaultTableModel m = view.getModelo();
        m.setRowCount(0);
        for (CarreraDAO.Item it : data) {
            m.addRow(new Object[]{ it.id, it.nombre });
        }
    }

    private void onAgregar() {
        String nombre = JOptionPane.showInputDialog(view, "Nuevo nombre de carrera:");
        if (nombre == null) return;
        nombre = nombre.trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(view, "El nombre no puede ir vacío.");
            return;
        }
        if (carreraDAO.existeNombre(nombre, null)) {
            JOptionPane.showMessageDialog(view, "Ya existe una carrera con ese nombre.");
            return;
        }
        int nuevoId = carreraDAO.insertar(nombre);
        if (nuevoId > 0) {
            cargarTabla();
            JOptionPane.showMessageDialog(view, "Carrera agregada.");
        } else {
            JOptionPane.showMessageDialog(view, "No fue posible agregar.");
        }
    }

    private void onEditar() {
        int row = view.getTabla().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Selecciona una carrera.");
            return;
        }
        int modelRow = view.getTabla().convertRowIndexToModel(row);
        int id = (int) view.getModelo().getValueAt(modelRow, 0);
        String actual = String.valueOf(view.getModelo().getValueAt(modelRow, 1));

        String nuevo = JOptionPane.showInputDialog(view, "Editar nombre:", actual);
        if (nuevo == null) return;
        nuevo = nuevo.trim();
        if (nuevo.isEmpty()) {
            JOptionPane.showMessageDialog(view, "El nombre no puede ir vacío.");
            return;
        }
        if (carreraDAO.existeNombre(nuevo, id)) {
            JOptionPane.showMessageDialog(view, "Ya existe otra carrera con ese nombre.");
            return;
        }
        if (carreraDAO.actualizar(id, nuevo)) {
            cargarTabla();
            JOptionPane.showMessageDialog(view, "Carrera actualizada.");
        } else {
            JOptionPane.showMessageDialog(view, "No fue posible actualizar.");
        }
    }
}
