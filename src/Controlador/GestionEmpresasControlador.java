package Controlador;

import Vistas.GestionEmpresasFrame;
import Vistas.RegistrarEmpresaFrame;
import modelo.Empresa;
import modelo.dao.EmpresaDAO;
import util.Catalogos;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class GestionEmpresasControlador {

    private final GestionEmpresasFrame view;
    private final EmpresaDAO empresaDAO = new EmpresaDAO();

    public GestionEmpresasControlador(GestionEmpresasFrame view) {
        this.view = view;
        init();
        cargarCombosDesdeBD();
        buscar();          // carga inicial
        ocultarColumnaId();// oculta "ID (oculta)" siempre
    }

    /* ================== eventos ==================== */
    private void init() {
        view.getBtnBuscar().addActionListener(e -> {
            buscar();
            ocultarColumnaId();
        });
        view.getBtnVerDetalle().addActionListener(e -> verDetalle());
        view.getBtnActivarDesactivar().addActionListener(e -> activarDesactivar());
        view.getBtnEliminar().addActionListener(e -> eliminar());
        view.getBtnEditar().addActionListener(e -> editar());
        view.getBtnCerrar().addActionListener(e -> view.dispose());

        configurarTabla();
    }

    /* ================== combos ==================== */
    private void rellenarCombo(JComboBox<String> cb, String[] datos, String primero) {
        DefaultComboBoxModel<String> m = new DefaultComboBoxModel<>();
        // Agregamos el valor inicial (p.ej. "Todos") una sola vez
        if (primero != null && !primero.isBlank()) {
            m.addElement(primero);
        }

        if (datos != null) {
            for (String s : datos) {
                if (s == null) continue;
                String t = s.trim();
                if (t.isBlank()) continue;

                // Evita volver a agregar "Todos" (o el valor inicial) si ya está
                if (primero != null && t.equalsIgnoreCase(primero)) continue;

                // Evita duplicados en general
                if (m.getIndexOf(t) == -1) m.addElement(t);
            }
        }
        cb.setModel(m);
    }

    private void cargarCombosDesdeBD() {
        rellenarCombo(view.getCmbTipoEmpresa(), Catalogos.getTIPOS_EMPRESA(), "Todos");
        rellenarCombo(view.getCmbAreaInteres(), Catalogos.getAREAS_INTERES(), "Todos");
        rellenarCombo(view.getCmbUbicacion(), Catalogos.getUBICACIONES(), "Todos");
        rellenarCombo(view.getCmbCarrera(), Catalogos.getCARRERAS(), "Todos");
    }

    /* ================== tabla ==================== */
    private void configurarTabla() {
        JTable tabla = view.getTablaEmpresas();
        DefaultTableModel m = (DefaultTableModel) tabla.getModel();

        // renderer que pinta inactivos en gris
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                // "Estatus" ahora es índice 11 (por Folio + ID oculto)
                int estatusModelIndex = 11;
                int modelRow = table.convertRowIndexToModel(row);
                String estatus = String.valueOf(m.getValueAt(modelRow, estatusModelIndex));
                boolean inactivo = estatus != null && estatus.equalsIgnoreCase("Inactivo");

                if (!isSelected) {
                    c.setForeground(inactivo ? Color.DARK_GRAY : Color.BLACK);
                    c.setBackground(inactivo ? new Color(245,245,245) : Color.WHITE);
                }
                return c;
            }
        };
        for (int i = 0; i < m.getColumnCount(); i++) tabla.getColumnModel().getColumn(i).setCellRenderer(renderer);

        // sorter
        tabla.setRowSorter(new TableRowSorter<>(m));
    }

    /** Oculta la columna 1 = "ID (oculta)" */
    private void ocultarColumnaId() {
        JTable t = view.getTablaEmpresas();
        if (t.getColumnCount() < 2) return;
        TableColumnModel cm = t.getColumnModel();
        cm.getColumn(1).setMinWidth(0);
        cm.getColumn(1).setMaxWidth(0);
        cm.getColumn(1).setPreferredWidth(0);
    }

    /* ================== acciones ==================== */
    private void buscar() {
        String tipo = sel(view.getCmbTipoEmpresa());
        String area = sel(view.getCmbAreaInteres());
        String ubic = sel(view.getCmbUbicacion());
        String carr = sel(view.getCmbCarrera());

        DefaultTableModel m = (DefaultTableModel) view.getTablaEmpresas().getModel();
        m.setRowCount(0);

        try {
            List<Empresa> lista = empresaDAO.listarConFiltros(tipo, area, ubic, carr);

            int folio = 1;
            for (Empresa e : lista) {
                m.addRow(new Object[]{
                        folio++,                   // Folio visible
                        e.getId(),                 // ID real (oculta)
                        ns(e.getNombreEmpresa()),
                        ns(e.getTipoEmpresa()),
                        ns(e.getAreaInteres()),
                        ns(e.getUbicacion()),
                        e.getCarrerasAplicables() == null ? "" : String.join(", ", e.getCarrerasAplicables()),
                        ns(e.getRepresentante()),
                        ns(e.getTelefono1()),
                        ns(e.getTelefono2()),
                        ns(e.getCorreoElectronico()),
                        ns(e.getEstatus()),
                        ns(e.getCalle()),
                        ns(e.getNumero()),
                        ns(e.getColonia()),
                        ns(e.getCp()),
                        ns(e.getCiudad())
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Error en búsqueda: " + ex.getMessage());
        }
    }

    private void verDetalle() {
        int r = view.getTablaEmpresas().getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(view, "Selecciona una empresa."); return; }
        int modelRow = view.getTablaEmpresas().convertRowIndexToModel(r);
        int id = (int) view.getTablaEmpresas().getModel().getValueAt(modelRow, 1); // ID real

        try {
            Empresa e = empresaDAO.obtenerPorId(id);
            if (e == null) { JOptionPane.showMessageDialog(view, "No se pudo obtener el detalle."); return; }

            String carreras = (e.getCarrerasAplicables() == null) ? "" : String.join(", ", e.getCarrerasAplicables());

            String det =
                    "ID: " + e.getId() + "\n" +
                    "Empresa: " + ns(e.getNombreEmpresa()) + "\n\n" +
                    "Tipo de Empresa: " + ns(e.getTipoEmpresa()) + "\n" +
                    "Área de Interés: " + ns(e.getAreaInteres()) + "\n" +
                    "Ubicación (Estado): " + ns(e.getUbicacion()) + "\n" +
                    "Carrera(s): " + carreras + "\n\n" +
                    "Dirección:\n" +
                    "  Calle: " + ns(e.getCalle()) + "   No.: " + ns(e.getNumero()) + "\n" +
                    "  Colonia/Barrio: " + ns(e.getColonia()) + "\n" +
                    "  C.P.: " + ns(e.getCp()) + "   Ciudad: " + ns(e.getCiudad()) + "\n\n" +
                    "Representante: " + ns(e.getRepresentante()) + "\n" +
                    "Teléfono Principal: " + ns(e.getTelefono1()) + "\n" +
                    "Teléfono Secundario: " + ns(e.getTelefono2()) + "\n" +
                    "Correo: " + ns(e.getCorreoElectronico()) + "\n" +
                    "Estatus: " + ns(e.getEstatus());

            JOptionPane.showMessageDialog(view, det, "Detalle de Empresa", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Error al cargar detalle: " + ex.getMessage());
        }
    }

    private void activarDesactivar() {
        int r = view.getTablaEmpresas().getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(view, "Selecciona una empresa."); return; }
        int modelRow = view.getTablaEmpresas().convertRowIndexToModel(r);
        int id = (int) view.getTablaEmpresas().getModel().getValueAt(modelRow, 1); // ID real
        String estatusActual = String.valueOf(view.getTablaEmpresas().getModel().getValueAt(modelRow, 11)); // Estatus
        String nuevo = "Activo".equalsIgnoreCase(estatusActual) ? "Inactivo" : "Activo";
        if (empresaDAO.updateEstatus(id, nuevo)) {
            buscar();
            ocultarColumnaId();
        }
    }

    private void eliminar() {
        int r = view.getTablaEmpresas().getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(view, "Selecciona una empresa."); return; }
        int modelRow = view.getTablaEmpresas().convertRowIndexToModel(r);
        int id = (int) view.getTablaEmpresas().getModel().getValueAt(modelRow, 1); // ID real
        if (JOptionPane.showConfirmDialog(view, "¿Eliminar la empresa seleccionada?", "Confirmar", JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) return;
        if (empresaDAO.eliminarSoloEmpresa(id)) {
            buscar();
            ocultarColumnaId();
        }
    }

    private void editar() {
        int r = view.getTablaEmpresas().getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(view, "Selecciona una empresa."); return; }
        int modelRow = view.getTablaEmpresas().convertRowIndexToModel(r);
        int id = (int) view.getTablaEmpresas().getModel().getValueAt(modelRow, 1); // ID real
        try {
            Empresa e = empresaDAO.obtenerPorId(id);
            if (e == null) { JOptionPane.showMessageDialog(view, "No se pudo cargar la empresa seleccionada."); return; }

            RegistrarEmpresaFrame f = new RegistrarEmpresaFrame(view);
            f.setModoEdicion(true);
            f.setEmpresa(e); // prellenado
            new RegistrarEmpresaControlador(f, () -> {
                buscar();
                ocultarColumnaId();
            });
            f.setTitle("Editar Empresa — ID " + id);
            f.setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Error al abrir edición: " + ex.getMessage());
        }
    }

    /* =============== helpers =============== */
    private String sel(JComboBox<String> cb) { Object o = cb.getSelectedItem(); return (o == null ? "Todos" : o.toString()); }
    private String ns(String v) { return v == null ? "" : v; }
}
