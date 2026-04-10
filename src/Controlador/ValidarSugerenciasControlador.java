package Controlador;

import modelo.Empresa;
import modelo.Sugerencia;
import modelo.dao.EmpresaDAO;
import modelo.dao.SugerenciaDAO;
import Vistas.MenuPrincipalEncargada;
import Vistas.ValidarSugerenciasFrame;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.List;

public class ValidarSugerenciasControlador {
    private final ValidarSugerenciasFrame view;
    private final SugerenciaDAO sugerenciaDAO;
    private final EmpresaDAO empresaDAO;

    public ValidarSugerenciasControlador(ValidarSugerenciasFrame view) {
        this.view          = view;
        this.sugerenciaDAO = new SugerenciaDAO();
        this.empresaDAO    = new EmpresaDAO();
        initController();
        cargarSugerencias();
    }

    private void initController() {
        view.getBtnAprobar().addActionListener(e -> aprobarSugerencia());
        view.getBtnDesaprobar().addActionListener(e -> desaprobarSugerencia());
        view.getBtnVerDetalle().addActionListener(e -> verDetalle());
        view.getBtnRegresar().addActionListener(e -> {
            view.dispose();
            new MenuPrincipalEncargada().setVisible(true);
        });
    }

    private void cargarSugerencias() {
        DefaultTableModel m = (DefaultTableModel) view.getTablaSugerencias().getModel();
        m.setRowCount(0);
        for (Sugerencia s : sugerenciaDAO.listarPendientes()) {
            m.addRow(new Object[]{
                s.getIdSugerencia(),
                s.getNombreEmpresa(),
                s.getFechaRegistro().toLocalDate(),
                "Pendiente"
            });
        }
    }

    /* ========================= VER DETALLE ========================= */
    private void verDetalle() {
        int row = view.getTablaSugerencias().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Selecciona una sugerencia primero.");
            return;
        }
        int id = (int) view.getTablaSugerencias().getValueAt(row, 0);

        // Cargamos la sugerencia
        Sugerencia s = sugerenciaDAO.obtenerPorId(id);
        if (s == null) {
            JOptionPane.showMessageDialog(view, "No se pudo cargar la sugerencia.");
            return;
        }

        // Carreras por NOMBRE (no ids)
        List<String> carrerasNombres = sugerenciaDAO.obtenerCarrerasNombresPorSugerencia(id);
        String carrerasTxt = (carrerasNombres == null || carrerasNombres.isEmpty())
                ? "" : String.join(", ", carrerasNombres);

        // Parseo de dirección y teléfonos SOLO para mostrar
        Dir dir = parseDireccion(s.getDireccion());
        Tel tel = parseTelefonos(s.getTelefonos());

        // Mismo formato que el "Detalle de Empresa" con los nuevos campos
        String detalle =
                "ID: " + s.getIdSugerencia() + "\n" +
                "Empresa: " + ns(s.getNombreEmpresa()) + "\n\n" +

                // Nuevos campos añadidos
                "Sugerida por: " + ns(s.getSugeridaPor()) + "\n" +
                "Carrera del sugerente: " + ns(s.getCarreraSugerida()) + "\n\n" +

                "Tipo de Empresa: " + ns(s.getTipoEmpresa()) + "\n" +
                "Área de Interés: " + ns(s.getAreaInteres()) + "\n" +
                "Ubicación (Estado): " + ns(s.getUbicacion()) + "\n" +
                "Carrera(s): " + ns(carrerasTxt) + "\n\n" +

                "Dirección:\n" +
                "  Calle: " + ns(dir.calle) + "    No.: " + ns(dir.numero) + "\n" +
                "  Colonia/Barrio: " + ns(dir.colonia) + "\n" +
                "  C.P.: " + ns(dir.cp) + "    Ciudad: " + ns(dir.ciudad) + "\n\n" +

                "Representante: " + ns(s.getRepresentante()) + "\n" +
                "Teléfono Principal: " + ns(tel.principal) + "\n" +
                "Teléfono Secundario: " + ns(tel.secundario) + "\n" +
                "Correo: " + ns(s.getCorreoElectronico());

        JOptionPane.showMessageDialog(view, detalle, "Detalle de Empresa", JOptionPane.INFORMATION_MESSAGE);
    }

    /* ========================= APROBAR ========================= */
    private void aprobarSugerencia() {
        int row = view.getTablaSugerencias().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Selecciona una sugerencia primero.");
            return;
        }

        int idSug = (int) view.getTablaSugerencias().getValueAt(row, 0);
        Sugerencia s = sugerenciaDAO.obtenerPorId(idSug);
        if (s == null) {
            JOptionPane.showMessageDialog(view, "No se pudo cargar la sugerencia.");
            return;
        }

        // Parseo robusto desde la cadena direccion/telefonos
        Dir dir = parseDireccion(s.getDireccion());
        Tel tel = parseTelefonos(s.getTelefonos());

        // Crear empresa con campos completos (sin tocar la lógica existente)
        Empresa e = new Empresa(
            0,
            s.getNombreEmpresa(),
            dir.calle, dir.numero, dir.colonia, dir.cp, dir.ciudad,
            tel.principal, tel.secundario,
            s.getCorreoElectronico(),
            s.getRepresentante(),
            "Activo",
            s.getTipoEmpresa(),
            s.getAreaInteres(),
            s.getUbicacion()
        );

        try {
            empresaDAO.insertarConCarreraIds(e, s.getCarrerasIds());
            sugerenciaDAO.aprobar(idSug);
            cargarSugerencias();
            JOptionPane.showMessageDialog(view, "Sugerencia aprobada y convertida en empresa:\n" + e.getNombreEmpresa());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Error al insertar empresa: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void desaprobarSugerencia() {
        int row = view.getTablaSugerencias().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Selecciona una sugerencia primero.");
            return;
        }
        int idSug = (int) view.getTablaSugerencias().getValueAt(row, 0);
        sugerenciaDAO.desaprobar(idSug);
        cargarSugerencias();
        JOptionPane.showMessageDialog(view, "Sugerencia desaprobada.");
    }

    /* ========================= HELPERS ========================= */
    private String ns(String v) { return v == null ? "" : v; }

    private static class Dir {
        String calle="", numero="", colonia="", cp="", ciudad="";
    }
    private static class Tel {
        String principal="", secundario="";
    }

    // Acepta formatos como:
    // "Calle 24 52, San José, Chilpancingo, C.P. 54565"
    // o con etiquetas: "Calle: X #123, Colonia: Y, Ciudad: Z, C.P. 50000"
    private Dir parseDireccion(String d) {
        Dir r = new Dir();
        if (d == null) return r;
        String s = d.trim();

        // Normaliza y quita etiquetas
        s = s.replace("Calle:", "")
             .replace("Colonia:", "")
             .replace("Barrio:", "")
             .replace("Colonia/Barrio:", "")
             .replace("Ciudad:", "")
             .replace("#", "")
             .trim();

        String[] parts = s.split(",");
        for (int i=0;i<parts.length;i++) parts[i] = parts[i].trim();

        // C.P.
        for (String p : parts) {
            if (p.toUpperCase().contains("C.P")) {
                r.cp = p.replaceAll("[^0-9]", "");
            }
        }

        // Calle + número (primer segmento)
        if (parts.length > 0) {
            String calleNum = parts[0];
            int lastSpace = calleNum.lastIndexOf(' ');
            if (lastSpace > 0) {
                r.calle  = calleNum.substring(0, lastSpace).trim();
                r.numero = calleNum.substring(lastSpace + 1).trim();
            } else {
                r.calle = calleNum;
            }
        }

        // Colonia (segundo segmento si no es C.P.)
        if (parts.length > 1 && !parts[1].toUpperCase().contains("C.P")) {
            r.colonia = parts[1];
        }

        // Ciudad (último segmento que no sea C.P. ni un puro CP)
        for (int i = parts.length - 1; i >= 0; i--) {
            String p = parts[i].toUpperCase();
            if (!p.contains("C.P") && !p.matches(".*\\d{5}.*")) {
                r.ciudad = parts[i];
                break;
            }
        }
        return r;
    }

    // Acepta "principal / secundario", o "principal;secundario", etc.
    private Tel parseTelefonos(String t) {
        Tel r = new Tel();
        if (t == null || t.isBlank()) return r;
        String[] arr = t.split("[/;|,]");
        r.principal = arr[0].trim();
        if (arr.length > 1) r.secundario = arr[1].trim();
        return r;
    }
}