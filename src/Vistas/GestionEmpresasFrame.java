package Vistas;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GestionEmpresasFrame extends JFrame {

    // === Componentes (mismos nombres) ===
    private JTable tablaEmpresas;
    private JComboBox<String> cmbTipoEmpresa;
    private JComboBox<String> cmbAreaInteres;
    private JComboBox<String> cmbUbicacion;
    private JComboBox<String> cmbCarrera;
    private JButton btnBuscar;
    private JButton btnVerDetalle;
    private JButton btnActivarDesactivar;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnCerrar;

    // Columna de Estatus en el modelo (0-based)
    // OJO: con Folio y ID(oculta) al inicio, "Estatus" es índice 11
    private static final int COL_ESTATUS = 11;

    // ===== Paleta de colores =====
    private static final Color PRIMARY       = new Color(0x006C4D);
    private static final Color PRIMARY_DARK  = new Color(0x005A40);
    private static final Color PRIMARY_LIGHT = new Color(0x008C65);
    private static final Color WARNING       = new Color(0xF6C23E);
    private static final Color AMBER         = new Color(0xF4A742);
    private static final Color DANGER        = new Color(0xDC3545);
    private static final Color INFO          = new Color(0x3C8DBC); // Azul informativo
    private static final Color NEUTRAL       = new Color(0x6C757D); // Gris neutro
    private static final Color CORAL         = new Color(0xFF6F61); // Coral para Buscar

    public GestionEmpresasFrame() {
        setTitle("Gestión de Empresas");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setBackground(new Color(240,240,240));

        construirUI();
        estilizarTabla();
        prepararOrdenPorEstatus();
    }

    private void construirUI() {
        // ====== BARRA SUPERIOR ======
        JPanel barra = new JPanel(new BorderLayout(10, 0)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(PRIMARY);
                g.fillRect(0,0,getWidth(),getHeight());
            }
        };
        barra.setOpaque(true);
        barra.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        add(barra, BorderLayout.NORTH);

        // Panel central de filtros con GridBag (los combos se estiran)
        JPanel filtros = new JPanel(new GridBagLayout());
        filtros.setOpaque(false);
        barra.add(filtros, BorderLayout.CENTER);

        // Panel derecha para el botón Buscar
        btnBuscar = new JButton("Buscar");
        pintaBotonModerno(btnBuscar, CORAL, 120, 36);
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        derecha.setOpaque(false);
        derecha.add(btnBuscar);
        barra.add(derecha, BorderLayout.EAST);

        // Labels
        JLabel lTipo = labelFiltro("Tipo de Empresa:");
        JLabel lArea = labelFiltro("Área de Interés:");
        JLabel lUbic = labelFiltro("Ubicación:");
        JLabel lCarr = labelFiltro("Carrera:");

        // Combos (sin ancho fijo; se estiran con GridBag)
        cmbTipoEmpresa = comboFiltro(new String[]{"Todos"});
        cmbAreaInteres = comboFiltro(new String[]{"Todos"});
        cmbUbicacion   = comboFiltro(new String[]{"Todos"});
        cmbCarrera     = comboFiltro(new String[]{"Todos"});

        // GridBag: etiqueta (weightx 0) + combo (weightx 1) repetido 4 veces
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int col = 0;

        gbc.gridx = col++; gbc.weightx = 0; filtros.add(lTipo, gbc);
        gbc.gridx = col++; gbc.weightx = 1; filtros.add(cmbTipoEmpresa, gbc);

        gbc.gridx = col++; gbc.weightx = 0; filtros.add(lArea, gbc);
        gbc.gridx = col++; gbc.weightx = 1; filtros.add(cmbAreaInteres, gbc);

        gbc.gridx = col++; gbc.weightx = 0; filtros.add(lUbic, gbc);
        gbc.gridx = col++; gbc.weightx = 1; filtros.add(cmbUbicacion, gbc);

        gbc.gridx = col++; gbc.weightx = 0; filtros.add(lCarr, gbc);
        gbc.gridx = col++; gbc.weightx = 1; filtros.add(cmbCarrera, gbc);

        // ====== TABLA ======
        tablaEmpresas = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{
                        "Folio", "ID (oculta)",                    // <--- Nuevo
                        "Nombre Empresa", "Tipo Empresa", "Área Interés", "Ubicación",
                        "Carreras", "Representante", "Teléfono 1", "Teléfono 2",
                        "Correo", "Estatus", "Calle", "Número", "Colonia", "C.P.", "Ciudad"
                }
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        JScrollPane scroll = new JScrollPane(tablaEmpresas);
        add(scroll, BorderLayout.CENTER);

        // ====== BARRA INFERIOR ======
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(PRIMARY_DARK);
                g.fillRect(0,0,getWidth(),getHeight());
                g.setColor(new Color(255, 255, 255, 25));
                int diameter = 30;
                for (int x = 10; x < getWidth(); x += 50) {
                    for (int y = 5; y < getHeight(); y += 40) {
                        g.fillOval(x, y, diameter, diameter);
                    }
                }
            }
        };
        bottom.setOpaque(true);

        btnVerDetalle        = new JButton("Ver Detalle");
        btnActivarDesactivar = new JButton("Activar/Inactivar");
        btnEditar            = new JButton("Editar");
        btnEliminar          = new JButton("Eliminar");
        btnCerrar            = new JButton("Cerrar");

        pintaBotonModerno(btnVerDetalle, INFO);
        pintaBotonModerno(btnActivarDesactivar, AMBER);
        pintaBotonModerno(btnEditar, PRIMARY_LIGHT);
        pintaBotonModerno(btnEliminar, DANGER);
        pintaBotonModerno(btnCerrar, NEUTRAL);

        bottom.add(btnVerDetalle);
        bottom.add(btnActivarDesactivar);
        bottom.add(btnEditar);
        bottom.add(btnEliminar);
        bottom.add(btnCerrar);

        add(bottom, BorderLayout.SOUTH);
    }

    // === Helper para crear labels de filtros ===
    private JLabel labelFiltro(String txt) {
        JLabel l = new JLabel(txt);
        l.setForeground(Color.WHITE);
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        return l;
    }

    // === Helper para combos estirables con tooltip y popup ancho ===
    private JComboBox<String> comboFiltro(String[] data) {
        JComboBox<String> cb = new JComboBox<>(data);
        cb.setMaximumRowCount(12);
        cb.setPrototypeDisplayValue("XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX");
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (c instanceof JComponent jc) {
                    jc.setToolTipText(value == null ? "" : value.toString());
                }
                return c;
            }
        });
        cb.addActionListener(e -> cb.setToolTipText(String.valueOf(cb.getSelectedItem())));
        cb.setPreferredSize(new Dimension(10, 26));
        return cb;
    }

    private void pintaBotonModerno(JButton btn, Color colorBase) {
        pintaBotonModerno(btn, colorBase, 140, 40);
    }

    private void pintaBotonModerno(JButton btn, Color colorBase, int width, int height) {
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(btn.getFont().deriveFont(Font.BOLD, 14f));
        btn.setPreferredSize(new Dimension(width, height));
        btn.setUI(new RoundedButtonUI(colorBase));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            Color originalColor = colorBase;
            Color hoverColor = colorBase.darker();
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setUI(new RoundedButtonUI(hoverColor));
                btn.repaint();
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setUI(new RoundedButtonUI(originalColor));
                btn.repaint();
            }
        });
    }

    private class RoundedButtonUI extends javax.swing.plaf.basic.BasicButtonUI {
        private Color backgroundColor;
        public RoundedButtonUI(Color backgroundColor) {
            this.backgroundColor = backgroundColor;
        }
        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(backgroundColor);
            g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 20, 20);
            FontMetrics fm = g2.getFontMetrics();
            Rectangle stringBounds = fm.getStringBounds(b.getText(), g2).getBounds();
            int textX = (c.getWidth() - stringBounds.width) / 2;
            int textY = (c.getHeight() - stringBounds.height) / 2 + fm.getAscent();
            g2.setColor(c.getForeground());
            g2.drawString(b.getText(), textX, textY);
            g2.dispose();
        }
        @Override
        public Dimension getPreferredSize(JComponent c) {
            return new Dimension(140, 40);
        }
    }

    private void estilizarTabla() {
        JTableHeader h = tablaEmpresas.getTableHeader();
        h.setReorderingAllowed(false);
        h.setFont(h.getFont().deriveFont(Font.BOLD));
        tablaEmpresas.setRowHeight(26);
        tablaEmpresas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaEmpresas.setAutoCreateRowSorter(true);

        DefaultTableCellRenderer rend = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value,
                                                                     boolean isSelected, boolean hasFocus,
                                                                     int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground((row % 2 == 0) ? new Color(246,246,246) : Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
                try {
                    int modelRow = table.convertRowIndexToModel(row);
                    Object est = table.getModel().getValueAt(modelRow, COL_ESTATUS);
                    boolean inact = est != null && "Inactivo".equalsIgnoreCase(est.toString());
                    if (inact && !isSelected) {
                        c.setBackground(new Color(230,230,230));
                        c.setForeground(new Color(80,80,80));
                    }
                    if (c instanceof JComponent jc) jc.setOpaque(true);
                } catch (Exception ignore) {}
                return c;
            }
        };
        tablaEmpresas.setDefaultRenderer(Object.class, rend);

        // Anchos sugeridos: 17 columnas
        int[] widths = {55, 0, 160, 120, 140, 140, 220, 140, 95, 95, 160, 80, 140, 70, 140, 70, 140};
        TableColumnModel cm = tablaEmpresas.getColumnModel();
        for (int i = 0; i < Math.min(widths.length, cm.getColumnCount()); i++) {
            cm.getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private void prepararOrdenPorEstatus() {
        RowSorter<? extends TableModel> sorter = tablaEmpresas.getRowSorter();
        if (!(sorter instanceof DefaultRowSorter<?, ?> rs)) return;
        Comparator<String> estatusComp = (a, b) -> Integer.compare(val(a), val(b));
        rs.setComparator(COL_ESTATUS, estatusComp);
        List<RowSorter.SortKey> keys = new ArrayList<>();
        keys.add(new RowSorter.SortKey(COL_ESTATUS, SortOrder.ASCENDING)); // Activo(0) primero
        rs.setSortKeys(keys);
        rs.sort();
    }

    private int val(String s) { return (s != null && s.equalsIgnoreCase("Activo")) ? 0 : 1; }

    // ====== Getters para controlador ======
    public JTable getTablaEmpresas() { return tablaEmpresas; }
    public JComboBox<String> getCmbTipoEmpresa() { return cmbTipoEmpresa; }
    public JComboBox<String> getCmbAreaInteres() { return cmbAreaInteres; }
    public JComboBox<String> getCmbUbicacion() { return cmbUbicacion; }
    public JComboBox<String> getCmbCarrera() { return cmbCarrera; }
    public JButton getBtnBuscar() { return btnBuscar; }
    public JButton getBtnVerDetalle() { return btnVerDetalle; }
    public JButton getBtnActivarDesactivar() { return btnActivarDesactivar; }
    public JButton getBtnEditar() { return btnEditar; }
    public JButton getBtnEliminar() { return btnEliminar; }
    public JButton getBtnCerrar() { return btnCerrar; }
}
