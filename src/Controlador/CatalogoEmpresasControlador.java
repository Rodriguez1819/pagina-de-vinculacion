package Controlador;

import modelo.Empresa;
import modelo.dao.EmpresaDAO;
import Vistas.CatalogoEmpresasFrame;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class CatalogoEmpresasControlador {
    private final CatalogoEmpresasFrame view;
    private final EmpresaDAO dao;
    private List<Empresa> ultimaConsulta;

    public CatalogoEmpresasControlador(CatalogoEmpresasFrame view) {
        this.view = view;
        this.dao  = new EmpresaDAO();
        initController();
    }

    public void mostrar() { view.setVisible(true); }

    private void initController() {
        view.getBtnBuscar()    .addActionListener(e -> { cargar(); ocultarColumnaId(); });
        view.getBtnVerDetalle().addActionListener(e -> mostrarDetalle());
        view.getBtnRegresar()  .addActionListener(e -> view.dispose());
        cargar();
        ocultarColumnaId();
    }

    /** Carga y muestra únicamente empresas activas según filtros */
    private void cargar() {
        String tipo    = String.valueOf(view.getComboTipoEmpresa().getSelectedItem());
        String area    = String.valueOf(view.getComboAreaInteres().getSelectedItem());
        String ubic    = String.valueOf(view.getComboUbicacion().getSelectedItem());
        String carrera = String.valueOf(view.getComboCarrera().getSelectedItem());

        try {
            // 1) todas según filtros
            List<Empresa> todas = dao.listarConFiltros(tipo, area, ubic, carrera);
            // 2) solo activas
            ultimaConsulta = todas.stream()
                    .filter(e -> "Activo".equalsIgnoreCase(e.getEstatus()))
                    .collect(Collectors.toList());

            // 3) tabla con Folio + ID oculto
            DefaultTableModel m = view.getModeloTabla();
            m.setRowCount(0);

            int folio = 1;
            for (Empresa e : ultimaConsulta) {
                String carr = e.getCarrerasAplicables() != null
                        ? String.join(", ", e.getCarrerasAplicables())
                        : "";
                m.addRow(new Object[]{
                        folio++,               // Folio
                        e.getId(),             // ID real (oculto)
                        ns(e.getNombreEmpresa()),
                        ns(e.getTipoEmpresa()),
                        ns(e.getAreaInteres()),
                        ns(e.getUbicacion()),
                        carr,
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
            JOptionPane.showMessageDialog(view,
                    "Error al consultar empresas: " + ex.getMessage(),
                    "BD", JOptionPane.ERROR_MESSAGE);
        }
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

    /** Cuadro de detalle completo (desglosado) */
    private void mostrarDetalle() {
        int vRow = view.getTablaEmpresas().getSelectedRow();
        if (vRow < 0) {
            JOptionPane.showMessageDialog(view,"Selecciona una empresa primero.",
                    "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = view.getTablaEmpresas().convertRowIndexToModel(vRow);
        Empresa e = ultimaConsulta.get(modelRow);

        String info = new StringBuilder()
                .append("ID: ").append(e.getId()).append("\n")
                .append("Empresa: ").append(ns(e.getNombreEmpresa())).append("\n")
                .append("Tipo de Empresa: ").append(ns(e.getTipoEmpresa())).append("\n")
                .append("Área de Interés: ").append(ns(e.getAreaInteres())).append("\n")
                .append("Ubicación (Estado): ").append(ns(e.getUbicacion())).append("\n")
                .append("Carrera(s): ").append(
                        e.getCarrerasAplicables()!=null ? String.join(", ", e.getCarrerasAplicables()) : ""
                ).append("\n\n")
                .append("Dirección:\n")
                .append("  Calle: ").append(ns(e.getCalle()))
                .append("   No.: ").append(ns(e.getNumero())).append("\n")
                .append("  Colonia/Barrio: ").append(ns(e.getColonia())).append("\n")
                .append("  C.P.: ").append(ns(e.getCp()))
                .append("   Ciudad: ").append(ns(e.getCiudad())).append("\n\n")
                .append("Representante: ").append(ns(e.getRepresentante())).append("\n")
                .append("Teléfono Principal: ").append(ns(e.getTelefono1())).append("\n")
                .append("Teléfono Secundario: ").append(ns(e.getTelefono2())).append("\n")
                .append("Correo: ").append(ns(e.getCorreoElectronico())).append("\n")
                .append("Estatus: ").append(ns(e.getEstatus()))
                .toString();

        JOptionPane.showMessageDialog(view, info, "Detalle de Empresa", JOptionPane.INFORMATION_MESSAGE);
    }

    private String ns(String s) { return s == null ? "" : s; }
}
