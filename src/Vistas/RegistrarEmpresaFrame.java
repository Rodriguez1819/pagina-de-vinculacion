package Vistas;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;

import modelo.Empresa;

public class RegistrarEmpresaFrame extends JFrame {
    // Campos
    private JTextField txtNombreEmpresa, txtCalle, txtNumero, txtColoniaBarrio, txtCP,
            txtCiudad, txtTelefono1, txtTelefono2, txtCorreoElectronico, txtRepresentante;
    private JComboBox<String> comboTipoEmpresa, comboAreaInteres, comboUbicacion;
    private MultiSelectComboBox comboCarrerasAplicables;

    // Botonera principal
    private JButton btnGuardarEmpresa, btnRegresar;
    // Navegación por tabs
    private JButton btnSiguiente, btnAnterior;

    private JTabbedPane tabbedPane;

    // ===== SOPORTE EDICIÓN =====
    private boolean modoEdicion = false;
    private Integer idEmpresa = null;

    public boolean isModoEdicion() { return modoEdicion; }
    public void setModoEdicion(boolean modoEdicion) {
        this.modoEdicion = modoEdicion;
        btnGuardarEmpresa.setText(modoEdicion ? "Guardar Cambios" : "Guardar Empresa");
        setTitle(modoEdicion ? "Editar Empresa" : "Registrar Nueva Empresa");
    }
    public Integer getIdEmpresa() { return idEmpresa; }

    public void setEmpresa(Empresa e) {
        if (e == null) return;
        this.idEmpresa = e.getId();
        txtNombreEmpresa.setText(n(e.getNombreEmpresa()));
        txtCalle.setText(n(e.getCalle()));
        txtNumero.setText(n(e.getNumero()));
        txtColoniaBarrio.setText(n(e.getColonia()));
        txtCP.setText(n(e.getCp()));
        txtCiudad.setText(n(e.getCiudad()));
        txtTelefono1.setText(n(e.getTelefono1()));
        txtTelefono2.setText(n(e.getTelefono2()));
        txtCorreoElectronico.setText(n(e.getCorreoElectronico()));
        txtRepresentante.setText(n(e.getRepresentante()));
        comboTipoEmpresa.setSelectedItem(n(e.getTipoEmpresa()));
        comboAreaInteres.setSelectedItem(n(e.getAreaInteres()));
        comboUbicacion.setSelectedItem(n(e.getUbicacion()));
        if (e.getCarrerasAplicables() != null) {
            comboCarrerasAplicables.setSelectedItems(e.getCarrerasAplicables());
        }
    }

    public Empresa getFormEmpresa() {
        Empresa emp = new Empresa(
                idEmpresa == null ? 0 : idEmpresa,
                txtNombreEmpresa.getText().trim(),
                txtCalle.getText().trim(),
                txtNumero.getText().trim(),
                txtColoniaBarrio.getText().trim(),
                txtCP.getText().trim(),
                txtCiudad.getText().trim(),
                txtTelefono1.getText().trim(),
                txtTelefono2.getText().trim(),
                txtCorreoElectronico.getText().trim(),
                txtRepresentante.getText().trim(),
                "Activo",
                comboTipoEmpresa.getSelectedItem() == null ? "" : comboTipoEmpresa.getSelectedItem().toString(),
                comboAreaInteres.getSelectedItem() == null ? "" : comboAreaInteres.getSelectedItem().toString(),
                comboUbicacion.getSelectedItem() == null ? "" : comboUbicacion.getSelectedItem().toString()
        );
        emp.setCarrerasAplicables(getSelectedCareers());
        return emp;
    }
    private String n(String s){ return s==null? "": s; }

    private static final Color VERDE_FONDO_CLARO = new Color(0x009c74);
    private static final Color VERDE_FONDO_OSCURO = new Color(0x004B3B);
    private static final Color VERDE_BORDE = new Color(0x008c65);
    private static final Color VERDE_ETIQUETA = new Color(0x006c4d);
    private static final Color GRIS_DESHABILITADO = new Color(0xB0B0B0);

    private JFrame parentFrame;

    public RegistrarEmpresaFrame(JFrame parentFrame) {
        super("Registrar Nueva Empresa");
        this.parentFrame = parentFrame;

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int halfWidth = screenSize.width / 2;
        int halfHeight = screenSize.height / 2;

        setSize(halfWidth, halfHeight);
        setLocationRelativeTo(null);

        int minComponentWidth = 280;
        int minLabelWidth = 100;
        int minPadding = 20;
        int formPanelPadding = 60;
        int calculatedMinWidth = (minLabelWidth + minComponentWidth + minPadding) * 2 + formPanelPadding;
        int calculatedMinHeight = (int) (screenSize.height * 0.6);
        setMinimumSize(new Dimension(calculatedMinWidth, calculatedMinHeight));

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) { if (parentFrame != null) parentFrame.setVisible(true); }
            @Override public void windowIconified(WindowEvent e) { if (parentFrame != null) parentFrame.setVisible(true); }
            @Override public void windowDeiconified(WindowEvent e) { if (parentFrame != null) parentFrame.setVisible(false); revalidate(); repaint(); }
            @Override public void windowGainedFocus(WindowEvent e) { recargarCombosDesdeBD(); }
        });

        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setResizable(true);
        initComponents();
        addListeners();
        recargarCombosDesdeBD();
        configurarPestanasIniciales();
        actualizarEstadoBotones();
    }
    public RegistrarEmpresaFrame() { this(null); }

    private void initComponents() {
        JPanel fondo = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, VERDE_FONDO_OSCURO, 0, getHeight(), VERDE_FONDO_CLARO));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
                g2.setColor(Color.WHITE);
                g2.fillOval(-100, -100, 300, 300);
                g2.fillOval(getWidth() - 200, -100, 300, 300);
                g2.fillOval(-100, getHeight() - 200, 300, 300);
                g2.fillOval(getWidth() - 200, getHeight() - 200, 300, 300);
                g2.dispose();
            }
        };
        setContentPane(fondo);

        JLabel titulo = new JLabel("REGISTRO DE EMPRESAS", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 34));
        titulo.setForeground(Color.WHITE);
        titulo.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JPanel containerPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 50));
                g2.fillRoundRect(8, 8, getWidth() - 8, getHeight() - 8, 20, 20);
                g2.dispose();
            }
        };
        containerPanel.setOpaque(false);
        containerPanel.setLayout(new BorderLayout());

        // --- TabbedPane con bloqueo de clic (solo por navegación) ---
        tabbedPane = new JTabbedPane(JTabbedPane.TOP) {
            @Override
            public void setSelectedIndex(int index) {
                if (isEnabledAt(index)) {
                    super.setSelectedIndex(index);
                }
            }
        };
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 16));
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setForeground(VERDE_ETIQUETA);
        tabbedPane.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                                         int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (!tabbedPane.isEnabledAt(tabIndex)) {
                    g2.setColor(GRIS_DESHABILITADO);
                    g2.setStroke(new BasicStroke(1));
                } else if (isSelected) {
                    g2.setColor(VERDE_BORDE);
                    g2.setStroke(new BasicStroke(2));
                } else {
                    g2.setColor(Color.GRAY);
                    g2.setStroke(new BasicStroke(1));
                }
                g2.drawRoundRect(x, y, w - 1, h - 1, 8, 8);
                g2.dispose();
            }
            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                                              int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (!tabbedPane.isEnabledAt(tabIndex)) {
                    g2.setColor(new Color(220, 220, 220));
                } else if (isSelected) {
                    g2.setPaint(new GradientPaint(x, y, VERDE_FONDO_CLARO, x, y + h, Color.WHITE));
                } else {
                    g2.setColor(new Color(240, 240, 240));
                }
                g2.fillRoundRect(x, y, w, h, 8, 8);
                g2.dispose();
            }
            @Override
            protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics,
                                     int tabIndex, String title, Rectangle textRect, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setFont(font);
                g2.setColor(!tabbedPane.isEnabledAt(tabIndex) ? GRIS_DESHABILITADO
                        : (isSelected ? VERDE_ETIQUETA : Color.GRAY));
                g2.drawString(title, textRect.x, textRect.y + metrics.getAscent());
                g2.dispose();
            }
            @Override
            protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects,
                                               int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {
                if (tabbedPane.isEnabledAt(tabIndex)) {
                    super.paintFocusIndicator(g, tabPlacement, rects, tabIndex, iconRect, textRect, isSelected);
                }
            }
            @Override
            protected MouseListener createMouseListener() {
                return new MouseHandler() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        int tabIndex = tabForCoordinate(tabbedPane, e.getX(), e.getY());
                        if (tabIndex >= 0 && tabbedPane.isEnabledAt(tabIndex)) {
                            super.mousePressed(e);
                        }
                    }
                };
            }
        });

        // Tabs
        JPanel tabBasica        = createTabBasica();
        JPanel tabContacto      = createTabContacto();
        JPanel tabClasificacion = createTabClasificacion();

        tabbedPane.addTab("1. Información Básica", tabBasica);
        tabbedPane.addTab("2. Información de Contacto", tabContacto);
        tabbedPane.addTab("3. Clasificación Empresarial", tabClasificacion);

        // Panel de botones (navegación izquierda, acciones derecha)
        JPanel panelBotones = createPanelBotones();

        containerPanel.add(tabbedPane, BorderLayout.CENTER);
        containerPanel.add(panelBotones, BorderLayout.SOUTH);

        GridBagConstraints gbcFondo = new GridBagConstraints();
        gbcFondo.gridx = 0; gbcFondo.gridy = 0; gbcFondo.weightx = 1.0; gbcFondo.anchor = GridBagConstraints.CENTER;
        gbcFondo.insets = new Insets(10, 0, 0, 0);
        fondo.add(titulo, gbcFondo);
        gbcFondo.gridy = 1; gbcFondo.weighty = 1.0; gbcFondo.fill = GridBagConstraints.BOTH;
        gbcFondo.insets = new Insets(0, 30, 30, 30);
        fondo.add(containerPanel, gbcFondo);
    }

    private void configurarPestanasIniciales() {
        tabbedPane.setEnabledAt(0, true);
        tabbedPane.setEnabledAt(1, false);
        tabbedPane.setEnabledAt(2, false);
        tabbedPane.setSelectedIndex(0);
    }

    private JPanel createTabBasica() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);
        JPanel panel = createStyledPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 25, 20, 25);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        int row = 0;

        // Empresa
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0.2;
        panel.add(createStyledLabel("Nombre de la Empresa:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 0.8;
        txtNombreEmpresa = createLargeTextField();
        panel.add(txtNombreEmpresa, gbc);

        // Calle / Número
        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.15;
        panel.add(createStyledLabel("Calle:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 1; gbc.weightx = 0.35;
        txtCalle = createLargeTextField(); panel.add(txtCalle, gbc);
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.15; gbc.insets = new Insets(20, 35, 20, 15);
        panel.add(createStyledLabel("Número:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.35; gbc.insets = new Insets(20, 0, 20, 25);
        txtNumero = createLargeTextField(); panel.add(txtNumero, gbc);

        // Colonia / C.P.
        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.15; gbc.insets = new Insets(20, 25, 20, 25);
        panel.add(createStyledLabel("Colonia/Barrio:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 1; gbc.weightx = 0.35; txtColoniaBarrio = createLargeTextField(); panel.add(txtColoniaBarrio, gbc);
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.15; gbc.insets = new Insets(20, 35, 20, 15);
        panel.add(createStyledLabel("C.P.:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.35; gbc.insets = new Insets(20, 0, 20, 25);
        txtCP = createLargeTextField(); panel.add(txtCP, gbc);

        // Ciudad
        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.2; gbc.insets = new Insets(20, 25, 20, 25);
        panel.add(createStyledLabel("Ciudad:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 0.8; txtCiudad = createLargeTextField(); panel.add(txtCiudad, gbc);

        // Spacer
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 4; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH;
        panel.add(new JPanel() {{ setOpaque(false); }}, gbc);

        mainPanel.add(panel, BorderLayout.CENTER);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return mainPanel;
    }

    private JPanel createTabContacto() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);
        JPanel panel = createStyledPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 25, 20, 25);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        int row = 0;

        // Teléfonos
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0.2;
        panel.add(createStyledLabel("Teléfono Principal:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 1; gbc.weightx = 0.3; txtTelefono1 = createLargeTextField(); panel.add(txtTelefono1, gbc);
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.2; gbc.insets = new Insets(20, 35, 20, 15);
        panel.add(createStyledLabel("Teléfono Secundario:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.3; gbc.insets = new Insets(20, 0, 20, 25);
        txtTelefono2 = createLargeTextField(); panel.add(txtTelefono2, gbc);

        // Correo
        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.2; gbc.insets = new Insets(20, 25, 20, 25);
        panel.add(createStyledLabel("Correo Electrónico:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 0.8; txtCorreoElectronico = createLargeTextField(); panel.add(txtCorreoElectronico, gbc);

        // Representante
        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.2; panel.add(createStyledLabel("Representante Legal:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 0.8; txtRepresentante = createLargeTextField(); panel.add(txtRepresentante, gbc);

        // Spacer
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 4; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH;
        panel.add(new JPanel() {{ setOpaque(false); }}, gbc);

        mainPanel.add(panel, BorderLayout.CENTER);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return mainPanel;
    }

    private JPanel createTabClasificacion() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);
        JPanel panel = createStyledPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 25, 20, 25);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        int row = 0;

        // Tipo / Área
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0.2;
        panel.add(createStyledLabel("Tipo de Empresa:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 1; gbc.weightx = 0.3;
        comboTipoEmpresa = createLargeComboBox(util.Catalogos.getTIPOS_EMPRESA());
        widenComboPopup(comboTipoEmpresa);
        panel.add(comboTipoEmpresa, gbc);
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.2; gbc.insets = new Insets(20, 35, 20, 15);
        panel.add(createStyledLabel("Área de Interés:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.3; gbc.insets = new Insets(20, 0, 20, 25);
        comboAreaInteres = createLargeComboBox(util.Catalogos.getAREAS_INTERES());
        widenComboPopup(comboAreaInteres);
        panel.add(comboAreaInteres, gbc);

        // Ubicación / Carreras (multiselección)
        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.2; gbc.insets = new Insets(20, 25, 20, 25);
        panel.add(createStyledLabel("Ubicación (Estado):"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 1; gbc.weightx = 0.3;
        comboUbicacion = createLargeComboBox(util.Catalogos.getUBICACIONES());
        widenComboPopup(comboUbicacion);
        panel.add(comboUbicacion, gbc);

        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.2; gbc.insets = new Insets(20, 35, 20, 15);
        panel.add(createStyledLabel("Carreras Aplicables:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.3; gbc.insets = new Insets(20, 0, 20, 25);
        comboCarrerasAplicables = new MultiSelectComboBox(util.Catalogos.getCARRERAS());
        // NUEVO: refrescar botones cuando cambie la multiselección
        comboCarrerasAplicables.addSelectionChangeListener(this::actualizarEstadoBotones);
        panel.add(comboCarrerasAplicables, gbc);

        // Spacer
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 4; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH;
        panel.add(new JPanel() {{ setOpaque(false); }}, gbc);

        mainPanel.add(panel, BorderLayout.CENTER);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return mainPanel;
    }

    private JPanel createPanelBotones() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 25, 25, 25));

        // Navegación
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        navPanel.setOpaque(false);
        btnAnterior  = createNavigationButton("← Anterior");
        btnSiguiente = createNavigationButton("Siguiente →");
        navPanel.add(btnAnterior);
        navPanel.add(btnSiguiente);

        // Acciones
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        actionPanel.setOpaque(false);
        btnGuardarEmpresa = createStyledButton(modoEdicion ? "Guardar Cambios" : "Guardar Empresa");
        btnRegresar       = createRedButton("Regresar");
        actionPanel.add(btnGuardarEmpresa);
        actionPanel.add(btnRegresar);

        panel.add(navPanel, BorderLayout.WEST);
        panel.add(actionPanel, BorderLayout.EAST);
        return panel;
    }

    private JPanel createStyledPanel() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 15, 15));
                g2.setColor(VERDE_BORDE);
                g2.setStroke(new BasicStroke(1));
                g2.draw(new RoundRectangle2D.Double(1, 1, getWidth() - 3, getHeight() - 3, 15, 15));
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return panel;
    }

    private void addListeners() {
        btnRegresar.addActionListener(e -> dispose());

        // Navegación entre tabs
        btnSiguiente.addActionListener(e -> siguientePestana());
        btnAnterior.addActionListener(e -> anteriorPestana());

        // Cambios de pestaña → actualizar botones
        tabbedPane.addChangeListener(e -> actualizarEstadoBotones());

        // Validaciones “en vivo”
        addFieldValidationListeners();
    }

    private void addFieldValidationListeners() {
        java.awt.event.KeyAdapter keyListener = new java.awt.event.KeyAdapter() {
            @Override public void keyReleased(java.awt.event.KeyEvent evt) { actualizarEstadoBotones(); }
        };
        txtNombreEmpresa.addKeyListener(keyListener);
        txtCalle.addKeyListener(keyListener);
        txtNumero.addKeyListener(keyListener);
        txtColoniaBarrio.addKeyListener(keyListener);
        txtCP.addKeyListener(keyListener);
        txtCiudad.addKeyListener(keyListener);

        txtTelefono1.addKeyListener(keyListener);
        txtTelefono2.addKeyListener(keyListener);
        txtCorreoElectronico.addKeyListener(keyListener);
        txtRepresentante.addKeyListener(keyListener);

        java.awt.event.ActionListener comboListener = e -> actualizarEstadoBotones();
        if (comboTipoEmpresa != null) comboTipoEmpresa.addActionListener(comboListener);
        if (comboAreaInteres != null)  comboAreaInteres.addActionListener(comboListener);
        if (comboUbicacion != null)    comboUbicacion.addActionListener(comboListener);

        // NUEVO: escuchar cambios de la multiselección también desde aquí
        if (comboCarrerasAplicables != null) {
            comboCarrerasAplicables.addSelectionChangeListener(this::actualizarEstadoBotones);
        }
    }

    private void siguientePestana() {
        int currentIndex = tabbedPane.getSelectedIndex();

        if (currentIndex == 0 && !validarPrimerasPestana()) {
            JOptionPane.showMessageDialog(this,
                    "Completa los datos básicos antes de continuar.",
                    "Campos requeridos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (currentIndex == 1 && !validarSegundaPestana()) {
            JOptionPane.showMessageDialog(this,
                    "Completa los datos de contacto antes de continuar.",
                    "Campos requeridos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (currentIndex < tabbedPane.getTabCount() - 1) {
            int next = currentIndex + 1;
            tabbedPane.setEnabledAt(next, true);
            tabbedPane.setSelectedIndex(next);
        }
    }

    private void anteriorPestana() {
        int idx = tabbedPane.getSelectedIndex();
        if (idx > 0) tabbedPane.setSelectedIndex(idx - 1);
    }

    private void actualizarEstadoBotones() {
        int idx = tabbedPane.getSelectedIndex();
        int total = tabbedPane.getTabCount();

        btnAnterior.setEnabled(idx > 0);

        if (idx == 0) {
            btnSiguiente.setEnabled(validarPrimerasPestana());
        } else if (idx == 1) {
            btnSiguiente.setEnabled(validarSegundaPestana());
        } else {
            btnSiguiente.setEnabled(false);
        }

        btnGuardarEmpresa.setEnabled(idx == total - 1 && validarTerceraPestana());
    }

    private boolean validarPrimerasPestana() {
        return !txtNombreEmpresa.getText().trim().isEmpty() &&
               !txtCalle.getText().trim().isEmpty() &&
               !txtNumero.getText().trim().isEmpty() &&
               !txtColoniaBarrio.getText().trim().isEmpty() &&
               !txtCP.getText().trim().isEmpty() &&
               !txtCiudad.getText().trim().isEmpty();
    }

    private boolean validarSegundaPestana() {
        return !txtTelefono1.getText().trim().isEmpty() &&
               !txtCorreoElectronico.getText().trim().isEmpty() &&
               !txtRepresentante.getText().trim().isEmpty();
    }

    private boolean validarTerceraPestana() {
        // Basta con que haya al menos 1 carrera seleccionada
        return comboTipoEmpresa != null && comboTipoEmpresa.getSelectedIndex() > 0 &&
               comboAreaInteres != null && comboAreaInteres.getSelectedIndex() > 0 &&
               comboUbicacion != null && comboUbicacion.getSelectedIndex() > 0 &&
               !getSelectedCareers().isEmpty();
    }

    // ===== Recarga "viva" desde BD / caché =====
    private void recargarCombosDesdeBD() {
        if (comboTipoEmpresa != null) comboTipoEmpresa.setModel(new DefaultComboBoxModel<>(util.Catalogos.getTIPOS_EMPRESA()));
        if (comboAreaInteres != null) comboAreaInteres.setModel(new DefaultComboBoxModel<>(util.Catalogos.getAREAS_INTERES()));
        if (comboUbicacion != null) comboUbicacion.setModel(new DefaultComboBoxModel<>(util.Catalogos.getUBICACIONES()));
        if (comboCarrerasAplicables != null) comboCarrerasAplicables.setItems(util.Catalogos.getCARRERAS());
        // NUEVO: re-evaluar botones tras recargar catálogos
        actualizarEstadoBotones();
    }

    // ===== Getters =====
    public JTextField getTxtNombreEmpresa() { return txtNombreEmpresa; }
    public JTextField getTxtCalle() { return txtCalle; }
    public JTextField getTxtNumero() { return txtNumero; }
    public JTextField getTxtColoniaBarrio() { return txtColoniaBarrio; }
    public JTextField getTxtCP() { return txtCP; }
    public JTextField getTxtCiudad() { return txtCiudad; }
    public JTextField getTxtTelefono1() { return txtTelefono1; }
    public JTextField getTxtTelefono2() { return txtTelefono2; }
    public JTextField getTxtCorreoElectronico() { return txtCorreoElectronico; }
    public JTextField getTxtRepresentante() { return txtRepresentante; }
    public JComboBox<String> getComboTipoEmpresa() { return comboTipoEmpresa; }
    public JComboBox<String> getComboAreaInteres() { return comboAreaInteres; }
    public JComboBox<String> getComboUbicacion() { return comboUbicacion; }
    public JButton getBtnGuardarEmpresa() { return btnGuardarEmpresa; }
    public JButton getBtnRegresar() { return btnRegresar; }
    public JButton getBtnSiguiente() { return btnSiguiente; }
    public JButton getBtnAnterior() { return btnAnterior; }

    public List<String> getSelectedCareers() {
        List<String> sel = comboCarrerasAplicables.getSelectedItems();
        if (sel.contains("Todos")) {
            List<String> all = new ArrayList<>();
            for (String c : util.Catalogos.getCARRERAS()) if (!"Todos".equals(c)) all.add(c);
            return all;
        }
        return sel;
    }
    public void resetCarrerasAplicables() { comboCarrerasAplicables.setSelectedItems(new ArrayList<String>()); }

    // Navegación pública para el controlador
    public int getSelectedTabIndex() { return tabbedPane.getSelectedIndex(); }
    public void setSelectedTab(int index) {
        if (index >= 0 && index < tabbedPane.getTabCount() && tabbedPane.isEnabledAt(index)) {
            tabbedPane.setSelectedIndex(index);
        }
    }
    public void enableTab(int index, boolean enabled) {
        if (index >= 0 && index < tabbedPane.getTabCount()) {
            tabbedPane.setEnabledAt(index, enabled);
        }
    }
    public void updateNavigationButtons() { actualizarEstadoBotones(); }

    // Ancho popup + tooltips para combos
    private void widenComboPopup(JComboBox<String> cb) {
        cb.setMaximumRowCount(12);
        cb.setPrototypeDisplayValue("XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX");
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (c instanceof JComponent jc) jc.setToolTipText(value == null ? "" : value.toString());
                return c;
            }
        });
        cb.setToolTipText(String.valueOf(cb.getSelectedItem()));
        cb.addActionListener(e -> cb.setToolTipText(String.valueOf(cb.getSelectedItem())));
    }

    // --- Componentes estilizados ---
    private JLabel createStyledLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", Font.BOLD, 14));
        lbl.setForeground(VERDE_ETIQUETA);
        return lbl;
    }
    private JTextField createLargeTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Arial", Font.PLAIN, 14));
        tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(VERDE_BORDE, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        tf.setPreferredSize(new Dimension(280, 38));
        return tf;
    }
    private JComboBox<String> createLargeComboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("Arial", Font.PLAIN, 14));
        cb.setBorder(BorderFactory.createLineBorder(VERDE_BORDE, 1));
        cb.setPreferredSize(new Dimension(280, 38));
        return cb;
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c1, c2;
                if (!isEnabled()) { c1 = Color.LIGHT_GRAY; c2 = Color.GRAY; }
                else { c1 = getModel().isPressed() ? VERDE_FONDO_OSCURO : VERDE_FONDO_CLARO;
                       c2 = getModel().isPressed() ? VERDE_BORDE : VERDE_FONDO_OSCURO; }
                g2.setPaint(new GradientPaint(0, 0, c1, 0, getHeight(), c2));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(isEnabled() ? Color.WHITE : Color.DARK_GRAY);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(180, 45));
        return btn;
    }

    private JButton createNavigationButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c1, c2;
                if (!isEnabled()) { c1 = new Color(220, 220, 220); c2 = new Color(200, 200, 200); }
                else { c1 = getModel().isPressed() ? new Color(0x4A90E2) : new Color(0x5BA3F5);
                       c2 = getModel().isPressed() ? new Color(0x357ABD) : new Color(0x4A90E2); }
                g2.setPaint(new GradientPaint(0, 0, c1, 0, getHeight(), c2));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(isEnabled() ? Color.WHITE : Color.GRAY);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(150, 40));
        return btn;
    }

    private JButton createRedButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c1 = getModel().isPressed() ? new Color(0xB22222) : new Color(0xFF4C4C);
                Color c2 = getModel().isPressed() ? new Color(0x8B0000) : new Color(0xFF0000);
                g2.setPaint(new GradientPaint(0, 0, c1, 0, getHeight(), c2));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 45));
        return btn;
    }

    // ====== MultiSelect ======
    private class MultiSelectComboBox extends JPanel {
        private JButton displayButton;
        private JPopupMenu popup;
        private java.util.List<JCheckBox> checkBoxes = new ArrayList<>();
        private String[] items;
        private java.util.List<String> selectedItems = new ArrayList<>();
        // NUEVO: listeners para notificar cambios de selección
        private final java.util.List<Runnable> changeListeners = new java.util.ArrayList<>();

        public MultiSelectComboBox(String[] items) {
            this.items = items;
            setLayout(new BorderLayout());
            displayButton = new JButton("Todos");
            displayButton.setFont(new Font("Arial", Font.PLAIN, 14));
            displayButton.setBorder(BorderFactory.createLineBorder(VERDE_BORDE, 2));
            displayButton.setHorizontalAlignment(SwingConstants.LEFT);
            displayButton.setBackground(Color.WHITE);
            displayButton.setPreferredSize(new Dimension(250, 40));

            popup = new JPopupMenu();
            rebuildPopup(null);

            displayButton.addActionListener(e -> {
                setItems(util.Catalogos.getCARRERAS());
                popup.show(displayButton, 0, displayButton.getHeight());
            });

            add(displayButton, BorderLayout.CENTER);
        }

        public void setItems(String[] items) {
            this.items = items;
            rebuildPopup(selectedItems);
        }

        private void rebuildPopup(java.util.List<String> preSelected) {
            popup.removeAll();
            checkBoxes.clear();

            // “Todos”
            JCheckBox all = new JCheckBox("Todos");
            all.setSelected(preSelected == null || preSelected.isEmpty() || preSelected.contains("Todos"));
            all.addActionListener(e -> {
                boolean sel = all.isSelected();
                for (JCheckBox cb : checkBoxes) cb.setSelected(sel);
                updateSelected();
            });
            popup.add(all);
            popup.addSeparator();

            for (String item : items) {
                if ("Todos".equals(item)) continue;
                JCheckBox cb = new JCheckBox(item);
                if (preSelected != null) cb.setSelected(preSelected.contains(item));
                cb.addActionListener(e -> {
                    updateSelected();
                    // Si se desmarca alguno, “Todos” se desmarca
                    all.setSelected(checkBoxes.stream().allMatch(AbstractButton::isSelected));
                });
                checkBoxes.add(cb);
                popup.add(cb);
            }
            updateSelected();
        }

        private void updateSelected() {
            selectedItems.clear();
            for (JCheckBox cb : checkBoxes) if (cb.isSelected()) selectedItems.add(cb.getText());
            if (selectedItems.size() == checkBoxes.size()) {
                displayButton.setText("Todos");
                if (!selectedItems.contains("Todos")) selectedItems.add("Todos");
            } else if (selectedItems.isEmpty()) {
                displayButton.setText("Seleccione...");
            } else {
                displayButton.setText(String.join(", ", selectedItems));
                selectedItems.remove("Todos");
            }
            // NUEVO: notificar a quien escuche que cambió la selección
            fireChange();
        }

        public List<String> getSelectedItems() { return new ArrayList<>(selectedItems); }
        public void setSelectedItems(List<String> items) { rebuildPopup(items); }

        // ===== NUEVO: API de listeners =====
        public void addSelectionChangeListener(Runnable r) {
            if (r != null) changeListeners.add(r);
        }
        private void fireChange() {
            for (Runnable r : changeListeners) try { r.run(); } catch (Exception ignored) {}
        }
    }
}
