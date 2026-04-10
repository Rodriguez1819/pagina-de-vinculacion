package Vistas;

import util.Catalogos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import java.awt.*;

public class CatalogoEmpresasFrame extends JFrame {

    // Filtros
    private JComboBox<String> comboTipoEmpresa, comboAreaInteres, comboUbicacion, comboCarrera;
    // Botones
    private JButton btnBuscar, btnVerDetalle, btnRegresar;
    // Tabla
    private JTable tablaEmpresas;
    private DefaultTableModel modeloTabla;

    public CatalogoEmpresasFrame() {
        super("Catálogo de Empresas");
        setSize(1200, 700);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        initComponents();
    }

    private void initComponents() {
        // ====== Root con degradado ======
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x004B3B), 0, getHeight(), new Color(0x006c4d)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255,255,255,22));
                g2.fillOval(-30,-30,150,150);
                g2.fillOval(getWidth()-120,-30,150,150);
                g2.fillOval(-50,getHeight()-120,150,150);
                g2.fillOval(getWidth()-100,getHeight()-120,150,150);
                g2.dispose();
            }
        };
        setContentPane(root);

        // ====== WRAP centrado para la barra de filtros ======
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.X_AXIS));
        wrap.setBorder(BorderFactory.createEmptyBorder(10, 20, 6, 20));
        root.add(wrap, BorderLayout.NORTH);

        // Barra centrada
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        topBar.setPreferredSize(new Dimension(1280, 60));
        topBar.setMaximumSize(new Dimension(2000, 64));
        wrap.add(Box.createHorizontalGlue());
        wrap.add(topBar);
        wrap.add(Box.createHorizontalGlue());

        // ====== Panel de filtros ======
        JPanel filtros = new JPanel(new GridBagLayout());
        filtros.setOpaque(false);
        topBar.add(filtros, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Combos estirables + popup ancho + tooltip + refresco al abrir
        comboTipoEmpresa = createWideCombo(Catalogos.getTIPOS_EMPRESA());
        comboAreaInteres = createWideCombo(Catalogos.getAREAS_INTERES());
        comboUbicacion   = createWideCombo(Catalogos.getUBICACIONES());
        comboCarrera     = createWideCombo(Catalogos.getCARRERAS());

        addRefreshOnOpen(comboTipoEmpresa, () ->
                comboTipoEmpresa.setModel(new DefaultComboBoxModel<>(Catalogos.getTIPOS_EMPRESA())));
        addRefreshOnOpen(comboAreaInteres, () ->
                comboAreaInteres.setModel(new DefaultComboBoxModel<>(Catalogos.getAREAS_INTERES())));
        addRefreshOnOpen(comboUbicacion, () ->
                comboUbicacion.setModel(new DefaultComboBoxModel<>(Catalogos.getUBICACIONES())));
        addRefreshOnOpen(comboCarrera, () ->
                comboCarrera.setModel(new DefaultComboBoxModel<>(Catalogos.getCARRERAS())));

        // ====== Botones ======
        btnBuscar     = createButton("Buscar",     new Color(0x0BA37A));
        btnVerDetalle = createButton("Ver Detalle",new Color(0x2563EB));
        btnRegresar   = createButton("Regresar",   new Color(0xE53E3E));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(btnBuscar);
        right.add(btnVerDetalle);
        right.add(btnRegresar);
        topBar.add(right, BorderLayout.EAST);

        // ========= FILA 1 =========
        gbc.gridy = 0;

        gbc.gridx = 0; gbc.weightx = 0; filtros.add(createLabel("Tipo de Empresa:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; filtros.add(comboTipoEmpresa, gbc);

        gbc.gridx = 2; gbc.weightx = 0; filtros.add(createLabel("Área de Interés:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; filtros.add(comboAreaInteres, gbc);

        // ========= FILA 2 =========
        gbc.gridy = 1;

        gbc.gridx = 0; gbc.weightx = 0; filtros.add(createLabel("Ubicación:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; filtros.add(comboUbicacion, gbc);

        gbc.gridx = 2; gbc.weightx = 0; filtros.add(createLabel("Carrera:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; filtros.add(comboCarrera, gbc);

        // ====== Tabla ======
        String[] cols = {
            "Folio","ID (oculta)",              // <--- Nuevo
            "Empresa","Tipo de Empresa","Área de Interés","Ubicación","Carrera",
            "Representante","Teléfono Principal","Teléfono Secundario","Correo",
            "Estatus","Calle","Número","Colonia/Barrio","C.P.","Ciudad"
        };
        modeloTabla = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tablaEmpresas = new JTable(modeloTabla);
        tablaEmpresas.setRowHeight(26);
        JTableHeader header = tablaEmpresas.getTableHeader();
        header.setReorderingAllowed(false);
        header.setForeground(Color.BLACK);
        header.setBackground(new Color(235, 235, 235));
        header.setFont(new Font("Arial", Font.BOLD, 12));

        // Zebra
        tablaEmpresas.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            private final Color even = new Color(242, 246, 245);
            private final Color odd  = new Color(250, 252, 251);
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground((row % 2 == 0) ? even : odd);
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(
                tablaEmpresas,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        scroll.getViewport().setBackground(new Color(244, 247, 246));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0x007558), 1));

        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        card.add(scroll, BorderLayout.CENTER);

        root.add(card, BorderLayout.CENTER);

        // Listeners (se definen en el controlador real)
        btnBuscar.addActionListener(e -> {});
        btnVerDetalle.addActionListener(e -> {});
        btnRegresar.addActionListener(e -> dispose());

        // Anchos sugeridos (17 columnas)
        int[] widths = {55,0,160,120,140,120,260,120,110,110,160,80,120,70,150,70,120};
        TableColumnModel cm = tablaEmpresas.getColumnModel();
        for (int i = 0; i < Math.min(widths.length, cm.getColumnCount()); i++) {
            cm.getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    // ===== Getters =====
    public JComboBox<String> getComboTipoEmpresa() { return comboTipoEmpresa; }
    public JComboBox<String> getComboAreaInteres() { return comboAreaInteres; }
    public JComboBox<String> getComboUbicacion()   { return comboUbicacion; }
    public JComboBox<String> getComboCarrera()     { return comboCarrera; }
    public JButton getBtnBuscar()       { return btnBuscar; }
    public JButton getBtnVerDetalle()   { return btnVerDetalle; }
    public JButton getBtnRegresar()     { return btnRegresar; }
    public JTable getTablaEmpresas()    { return tablaEmpresas; }
    public DefaultTableModel getModeloTabla() { return modeloTabla; }

    // ===== Helpers UI =====
    private JLabel createLabel(String txt) {
        JLabel l = new JLabel(txt);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("Arial", Font.BOLD, 12));
        return l;
    }

    /** Combo estirable con popup ancho y tooltip del texto completo */
    private JComboBox<String> createWideCombo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(new Font("Arial", Font.PLAIN, 13));
        c.setBackground(Color.WHITE);
        c.setForeground(Color.BLACK);
        c.setMaximumRowCount(12);
        c.setPrototypeDisplayValue("XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX");
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                Component comp = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (comp instanceof JComponent jc) {
                    jc.setToolTipText(value == null ? "" : value.toString());
                }
                return comp;
            }
        });
        c.addActionListener(e -> c.setToolTipText(String.valueOf(c.getSelectedItem())));
        return c;
    }

    private void addRefreshOnOpen(JComboBox<String> combo, Runnable refreshAction) {
        combo.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) { refreshAction.run(); }
            @Override public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {}
            @Override public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {}
        });
    }

    private JButton createButton(String text, Color bg) {
        return new JButton(text) {
            private final Color hover = bg.darker();
            private final Color pressed = bg.darker().darker();

            {   setPreferredSize(new Dimension(110, 34));
                setBackground(bg);
                setForeground(Color.WHITE);
                setFont(new Font("Arial", Font.BOLD, 12));
                setContentAreaFilled(false);
                setBorderPainted(false);
                setOpaque(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color fill = getBackground();
                ButtonModel model = getModel();
                if (model.isPressed()) fill = pressed;
                else if (model.isRollover()) fill = hover;

                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                g2.setColor(getForeground());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
    }
}
