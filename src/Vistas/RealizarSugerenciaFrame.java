package Vistas;

import ui.ModernButton;
import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;

public class RealizarSugerenciaFrame extends JFrame {

    // Campos
    private JTextField txtNombreEmpresa, txtCalle, txtNumero, txtColonia, txtCP, txtCiudad,
            txtTelefono1, txtTelefono2, txtCorreoElectronico, txtRepresentante, txtRecomendadaPor;
    private JComboBox<String> comboTipoEmpresa, comboAreaInteres, comboUbicacion, comboCarrerasAplicables, comboCarreraSugerida;
    private JButton btnEnviar, btnRegresar, btnSiguiente, btnAnterior;
    private JTabbedPane tabbedPane;

    private static final Color VERDE_FONDO_CLARO = new Color(0x009c74);
    private static final Color VERDE_FONDO_OSCURO = new Color(0x004B3B);
    private static final Color VERDE_BORDE = new Color(0x008c65);
    private static final Color VERDE_ETIQUETA = new Color(0x006c4d);
    private static final Color GRIS_DESHABILITADO = new Color(0xB0B0B0);

    private JFrame parentFrame;

    public RealizarSugerenciaFrame(JFrame parentFrame) {
        super("Sugerencia de Empresas");
        this.parentFrame = parentFrame;

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) (screenSize.width * 0.9);
        int height = (int) (screenSize.height * 0.85);

        setSize(width, height);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 700));

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) { if (parentFrame != null) parentFrame.setVisible(true); }
            @Override public void windowIconified(WindowEvent e) { if (parentFrame != null) parentFrame.setVisible(true); }
            @Override public void windowDeiconified(WindowEvent e) { if (parentFrame != null) parentFrame.setVisible(false); revalidate(); repaint(); }
            @Override public void windowGainedFocus(WindowEvent e) { recargarCombosDesdeBD(); }
        });

        setResizable(true);
        initComponents();
        addListeners();
        recargarCombosDesdeBD();
        configurarPestanasIniciales();
        actualizarEstadoBotones();
    }

    public RealizarSugerenciaFrame() { 
        this(null); 
    }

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

        JLabel titulo = new JLabel("SUGERENCIA DE EMPRESAS", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 36));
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

        // Crear el JTabbedPane con navegación controlada
        tabbedPane = new JTabbedPane(JTabbedPane.TOP) {
            @Override
            public void setSelectedIndex(int index) {
                // Solo permitir cambiar de pestaña programáticamente, no por clic del usuario
                if (isEnabledAt(index)) {
                    super.setSelectedIndex(index);
                }
            }
        };

        tabbedPane.setFont(new Font("Arial", Font.BOLD, 16));
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setForeground(VERDE_ETIQUETA);

        // Personalizar las pestañas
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

                if (!tabbedPane.isEnabledAt(tabIndex)) {
                    g2.setColor(GRIS_DESHABILITADO);
                } else {
                    g2.setColor(isSelected ? VERDE_ETIQUETA : Color.GRAY);
                }

                g2.drawString(title, textRect.x, textRect.y + metrics.getAscent());
                g2.dispose();
            }

            @Override
            protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects,
                                             int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {
                // No pintar indicador de foco para pestañas deshabilitadas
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

        // Crear las pestañas
        JPanel tabBasica = createTabBasica();
        JPanel tabContacto = createTabContacto();
        JPanel tabClasificacion = createTabClasificacion();

        tabbedPane.addTab("1. Información Básica", tabBasica);
        tabbedPane.addTab("2. Información de Contacto", tabContacto);
        tabbedPane.addTab("3. Clasificación Empresarial", tabClasificacion);

        // Panel para botones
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
        // Solo la primera pestaña está habilitada inicialmente
        tabbedPane.setEnabledAt(0, true);  // Información Básica
        tabbedPane.setEnabledAt(1, false); // Información de Contacto
        tabbedPane.setEnabledAt(2, false); // Clasificación Empresarial
        tabbedPane.setSelectedIndex(0);
    }

    private JPanel createTabBasica() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);

        JPanel formPanel = createLargeFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 25, 15, 25);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Nombre de la Empresa - ocupa toda la fila
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0.2;
        formPanel.add(createStyledLabel("Nombre de la Empresa:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 0.8;
        txtNombreEmpresa = createLargeTextField();
        formPanel.add(txtNombreEmpresa, gbc);

        // Calle y Número en la misma fila
        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.15;
        formPanel.add(createStyledLabel("Calle:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 1; gbc.weightx = 0.35;
        txtCalle = createLargeTextField();
        formPanel.add(txtCalle, gbc);
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.15;
        gbc.insets = new Insets(15, 35, 15, 15);
        formPanel.add(createStyledLabel("Número:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.35;
        gbc.insets = new Insets(15, 0, 15, 25);
        txtNumero = createLargeTextField();
        formPanel.add(txtNumero, gbc);

        // Colonia y C.P. en la misma fila
        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.15;
        gbc.insets = new Insets(15, 25, 15, 25);
        formPanel.add(createStyledLabel("Colonia/Barrio:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 1; gbc.weightx = 0.35;
        txtColonia = createLargeTextField();
        formPanel.add(txtColonia, gbc);
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.15;
        gbc.insets = new Insets(15, 35, 15, 15);
        formPanel.add(createStyledLabel("C.P.:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.35;
        gbc.insets = new Insets(15, 0, 15, 25);
        txtCP = createLargeTextField();
        formPanel.add(txtCP, gbc);

        // Ciudad - ocupa toda la fila
        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.2;
        gbc.insets = new Insets(15, 25, 15, 25);
        formPanel.add(createStyledLabel("Ciudad:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 0.8;
        txtCiudad = createLargeTextField();
        formPanel.add(txtCiudad, gbc);

        // Ajustar el panel al centro con padding interno
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        return mainPanel;
    }

    private JPanel createTabContacto() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);

        JPanel formPanel = createLargeFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 25, 15, 25);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Teléfono Principal y Secundario
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0.2;
        formPanel.add(createStyledLabel("Teléfono Principal:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 1; gbc.weightx = 0.3;
        txtTelefono1 = createLargeTextField();
        formPanel.add(txtTelefono1, gbc);
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.2;
        gbc.insets = new Insets(15, 35, 15, 15);
        formPanel.add(createStyledLabel("Teléfono Secundario:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.3;
        gbc.insets = new Insets(15, 0, 15, 25);
        txtTelefono2 = createLargeTextField();
        formPanel.add(txtTelefono2, gbc);

        // Correo Electrónico - ocupa toda la fila
        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.2;
        gbc.insets = new Insets(15, 25, 15, 25);
        formPanel.add(createStyledLabel("Correo Electrónico:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 0.8;
        txtCorreoElectronico = createLargeTextField();
        formPanel.add(txtCorreoElectronico, gbc);

        // Representante Legal - ocupa toda la fila
        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.2;
        formPanel.add(createStyledLabel("Representante Legal:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 0.8;
        txtRepresentante = createLargeTextField();
        formPanel.add(txtRepresentante, gbc);

        // Ajustar el panel al centro con padding interno
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        return mainPanel;
    }

    private JPanel createTabClasificacion() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);

        JPanel formPanel = createLargeFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 25, 15, 25);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Tipo de Empresa y Área de Interés
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0.2;
        formPanel.add(createStyledLabel("Tipo de Empresa:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 1; gbc.weightx = 0.3;
        comboTipoEmpresa = createLargeComboBox(util.Catalogos.getTIPOS_EMPRESA());
        widenComboPopup(comboTipoEmpresa);
        formPanel.add(comboTipoEmpresa, gbc);
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.2;
        gbc.insets = new Insets(15, 35, 15, 15);
        formPanel.add(createStyledLabel("Área de Interés:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.3;
        gbc.insets = new Insets(15, 0, 15, 25);
        comboAreaInteres = createLargeComboBox(util.Catalogos.getAREAS_INTERES());
        widenComboPopup(comboAreaInteres);
        formPanel.add(comboAreaInteres, gbc);

        // Ubicación y Carreras Aplicables
        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.2;
        gbc.insets = new Insets(15, 25, 15, 25);
        formPanel.add(createStyledLabel("Ubicación (Estado):"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 1; gbc.weightx = 0.3;
        comboUbicacion = createLargeComboBox(util.Catalogos.getUBICACIONES());
        widenComboPopup(comboUbicacion);
        formPanel.add(comboUbicacion, gbc);
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.2;
        gbc.insets = new Insets(15, 35, 15, 15);
        formPanel.add(createStyledLabel("Carreras Aplicables:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.3;
        gbc.insets = new Insets(15, 0, 15, 25);
        comboCarrerasAplicables = createLargeComboBox(util.Catalogos.getCARRERAS());
        widenComboPopup(comboCarrerasAplicables);
        comboCarrerasAplicables.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                comboCarrerasAplicables.setModel(new DefaultComboBoxModel<>(util.Catalogos.getCARRERAS()));
            }
            @Override public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {}
            @Override public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {}
        });
        formPanel.add(comboCarrerasAplicables, gbc);

        // Sugerida por el alumno y De la carrera
        row++;
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.2;
        gbc.insets = new Insets(15, 25, 15, 25);
        formPanel.add(createStyledLabel("Sugerida por el alumno:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 1; gbc.weightx = 0.3;
        txtRecomendadaPor = createLargeTextField();
        formPanel.add(txtRecomendadaPor, gbc);
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.2;
        gbc.insets = new Insets(15, 35, 15, 15);
        formPanel.add(createStyledLabel("De la carrera:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.3;
        gbc.insets = new Insets(15, 0, 15, 25);
        comboCarreraSugerida = createLargeComboBox(util.Catalogos.getCARRERAS());
        widenComboPopup(comboCarreraSugerida);
        comboCarreraSugerida.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                comboCarreraSugerida.setModel(new DefaultComboBoxModel<>(util.Catalogos.getCARRERAS()));
            }
            @Override public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {}
            @Override public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {}
        });
        formPanel.add(comboCarreraSugerida, gbc);

        // Ajustar el panel al centro con padding interno
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        return mainPanel;
    }

    private JPanel createPanelBotones() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 25, 25, 25));

        // Panel izquierdo para navegación
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        navPanel.setOpaque(false);

        btnAnterior = createNavigationButton("← Anterior");
        btnSiguiente = createNavigationButton("Siguiente →");

        navPanel.add(btnAnterior);
        navPanel.add(btnSiguiente);

        // Panel derecho para acciones principales
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        actionPanel.setOpaque(false);

        btnEnviar = createStyledButton("Enviar Sugerencia");
        btnRegresar = createRedButton("Regresar");

        actionPanel.add(btnEnviar);
        actionPanel.add(btnRegresar);

        panel.add(navPanel, BorderLayout.WEST);
        panel.add(actionPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createLargeFormPanel() {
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
        panel.setBorder(BorderFactory.createEmptyBorder(35, 35, 35, 35));
        
        // Aumentar el tamaño del panel para que se ajuste mejor
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int panelWidth = Math.min((int)(screenSize.width * 0.75), 1200);
        int panelHeight = Math.min((int)(screenSize.height * 0.45), 500);
        panel.setPreferredSize(new Dimension(panelWidth, panelHeight));
        
        return panel;
    }

    private void addListeners() {
        btnRegresar.addActionListener(e -> dispose());

        // Listeners para navegación entre pestañas
        btnSiguiente.addActionListener(e -> siguientePestana());
        btnAnterior.addActionListener(e -> anteriorPestana());

        // Listener para cambios de pestaña (para actualizar botones)
        tabbedPane.addChangeListener(e -> actualizarEstadoBotones());

        // Listeners para validar campos y habilitar navegación
        addFieldValidationListeners();
    }

    private void addFieldValidationListeners() {
        // Agregar listeners a todos los campos de la primera pestaña
        java.awt.event.KeyAdapter keyListener = new java.awt.event.KeyAdapter() {
            @Override public void keyReleased(java.awt.event.KeyEvent evt) { actualizarEstadoBotones(); }
        };

        txtNombreEmpresa.addKeyListener(keyListener);
        txtCalle.addKeyListener(keyListener);
        txtNumero.addKeyListener(keyListener);
        txtColonia.addKeyListener(keyListener);
        txtCP.addKeyListener(keyListener);
        txtCiudad.addKeyListener(keyListener);
        txtTelefono1.addKeyListener(keyListener);
        txtTelefono2.addKeyListener(keyListener);
        txtCorreoElectronico.addKeyListener(keyListener);
        txtRepresentante.addKeyListener(keyListener);
        txtRecomendadaPor.addKeyListener(keyListener);

        // Listeners para comboboxes
        java.awt.event.ActionListener comboListener = e -> actualizarEstadoBotones();
        if (comboTipoEmpresa != null) comboTipoEmpresa.addActionListener(comboListener);
        if (comboAreaInteres != null) comboAreaInteres.addActionListener(comboListener);
        if (comboUbicacion != null) comboUbicacion.addActionListener(comboListener);
        if (comboCarrerasAplicables != null) comboCarrerasAplicables.addActionListener(comboListener);
        if (comboCarreraSugerida != null) comboCarreraSugerida.addActionListener(comboListener);
    }

    private void siguientePestana() {
        int currentIndex = tabbedPane.getSelectedIndex();

        // Validar la pestaña actual antes de avanzar
        if (currentIndex == 0 && !validarPrimerasPestana()) {
            JOptionPane.showMessageDialog(this,
                "Por favor completa todos los campos de información básica antes de continuar.",
                "Campos requeridos",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (currentIndex == 1 && !validarSegundaPestana()) {
            JOptionPane.showMessageDialog(this,
                "Por favor completa los campos obligatorios de información de contacto.",
                "Campos requeridos",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Habilitar y navegar a la siguiente pestaña
        if (currentIndex < tabbedPane.getTabCount() - 1) {
            int nextIndex = currentIndex + 1;
            tabbedPane.setEnabledAt(nextIndex, true);
            tabbedPane.setSelectedIndex(nextIndex);
        }
    }

    private void anteriorPestana() {
        int currentIndex = tabbedPane.getSelectedIndex();
        if (currentIndex > 0) {
            tabbedPane.setSelectedIndex(currentIndex - 1);
        }
    }

    private void actualizarEstadoBotones() {
        int currentIndex = tabbedPane.getSelectedIndex();
        int tabCount = tabbedPane.getTabCount();

        // Botón Anterior: habilitado si no está en la primera pestaña
        btnAnterior.setEnabled(currentIndex > 0);

        // Botón Siguiente: habilitado según la pestaña y validación
        if (currentIndex == 0) {
            // En la primera pestaña, validar que los campos básicos estén completos
            btnSiguiente.setEnabled(validarPrimerasPestana());
        } else if (currentIndex == 1) {
            // En la segunda pestaña, validar campos de contacto
            btnSiguiente.setEnabled(validarSegundaPestana());
        } else if (currentIndex < tabCount - 1) {
            btnSiguiente.setEnabled(true);
        } else {
            btnSiguiente.setEnabled(false);
        }

        // Botón Enviar: solo habilitado en la última pestaña y con todos los datos válidos
        btnEnviar.setEnabled(currentIndex == tabCount - 1 && validarTerceraPestana());
    }

    private boolean validarPrimerasPestana() {
        return !txtNombreEmpresa.getText().trim().isEmpty() &&
               !txtCalle.getText().trim().isEmpty() &&
               !txtNumero.getText().trim().isEmpty() &&
               !txtColonia.getText().trim().isEmpty() &&
               !txtCP.getText().trim().isEmpty() &&
               !txtCiudad.getText().trim().isEmpty();
    }

    private boolean validarSegundaPestana() {
        return !txtTelefono1.getText().trim().isEmpty() &&
               !txtCorreoElectronico.getText().trim().isEmpty() &&
               !txtRepresentante.getText().trim().isEmpty();
    }

    private boolean validarTerceraPestana() {
        String carrera = comboCarrerasAplicables != null && comboCarrerasAplicables.getSelectedItem() != null ? 
                        comboCarrerasAplicables.getSelectedItem().toString() : "";

        return comboTipoEmpresa != null && comboTipoEmpresa.getSelectedIndex() > 0 &&
               comboAreaInteres != null && comboAreaInteres.getSelectedIndex() > 0 &&
               comboUbicacion != null && comboUbicacion.getSelectedIndex() > 0 &&
               !carrera.equals("Todos") &&
               !carrera.equals("Seleccionar Carrera...") &&
               !txtRecomendadaPor.getText().trim().isEmpty() &&
               comboCarreraSugerida != null && comboCarreraSugerida.getSelectedIndex() > 0;
    }

    // ===== Recarga "viva" desde BD / caché =====
    private void recargarCombosDesdeBD() {
        if (comboTipoEmpresa != null) comboTipoEmpresa.setModel(new DefaultComboBoxModel<>(util.Catalogos.getTIPOS_EMPRESA()));
        if (comboAreaInteres != null) comboAreaInteres.setModel(new DefaultComboBoxModel<>(util.Catalogos.getAREAS_INTERES()));
        if (comboUbicacion != null) comboUbicacion.setModel(new DefaultComboBoxModel<>(util.Catalogos.getUBICACIONES()));
        if (comboCarrerasAplicables != null) comboCarrerasAplicables.setModel(new DefaultComboBoxModel<>(util.Catalogos.getCARRERAS()));
        if (comboCarreraSugerida != null) comboCarreraSugerida.setModel(new DefaultComboBoxModel<>(util.Catalogos.getCARRERAS()));
    }

    // ===== Getters =====
    public JTextField getTxtNombreEmpresa() { return txtNombreEmpresa; }
    public JTextField getTxtCalle() { return txtCalle; }
    public JTextField getTxtNumero() { return txtNumero; }
    public JTextField getTxtColonia() { return txtColonia; }
    public JTextField getTxtCP() { return txtCP; }
    public JTextField getTxtCiudad() { return txtCiudad; }
    public JTextField getTxtTelefono1() { return txtTelefono1; }
    public JTextField getTxtTelefono2() { return txtTelefono2; }
    public JTextField getTxtCorreoElectronico() { return txtCorreoElectronico; }
    public JTextField getTxtRepresentante() { return txtRepresentante; }
    public JTextField getTxtRecomendadaPor() { return txtRecomendadaPor; }
    public JComboBox<String> getComboTipoEmpresa() { return comboTipoEmpresa; }
    public JComboBox<String> getComboAreaInteres() { return comboAreaInteres; }
    public JComboBox<String> getComboUbicacion() { return comboUbicacion; }
    public JComboBox<String> getComboCarrerasAplicables() { return comboCarrerasAplicables; }
    public JComboBox<String> getComboCarreraSugerida() { return comboCarreraSugerida; }
    public JButton getBtnEnviar() { return btnEnviar; }
    public JButton getBtnRegresar() { return btnRegresar; }
    public JButton getBtnSiguiente() { return btnSiguiente; }
    public JButton getBtnAnterior() { return btnAnterior; }

    // Métodos adicionales para navegación de pestañas
    public int getSelectedTabIndex() { return tabbedPane.getSelectedIndex(); }
    public void setSelectedTab(int index) { 
        if (index >= 0 && index < tabbedPane.getTabCount() && tabbedPane.isEnabledAt(index)) {
            tabbedPane.setSelectedIndex(index); 
        }
    }

    // Método para actualizar botones desde el controlador
    public void updateNavigationButtons() { actualizarEstadoBotones(); }

    // Método para habilitar una pestaña específica
    public void enableTab(int index, boolean enabled) {
        if (index >= 0 && index < tabbedPane.getTabCount()) {
            tabbedPane.setEnabledAt(index, enabled);
        }
    }

    // Método para ampliar el popup de los combos y añadir tooltips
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

    private JTextField createStyledTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Arial", Font.PLAIN, 14));
        tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(VERDE_BORDE, 2),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        tf.setPreferredSize(new Dimension(250, 40));
        return tf;
    }

    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("Arial", Font.PLAIN, 14));
        cb.setBorder(BorderFactory.createLineBorder(VERDE_BORDE, 2));
        cb.setPreferredSize(new Dimension(250, 40));
        return cb;
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color color1, color2;
                if (!isEnabled()) {
                    color1 = Color.LIGHT_GRAY;
                    color2 = Color.GRAY;
                } else {
                    color1 = getModel().isPressed() ? VERDE_FONDO_OSCURO : VERDE_FONDO_CLARO;
                    color2 = getModel().isPressed() ? VERDE_BORDE : VERDE_FONDO_OSCURO;
                }

                g2.setPaint(new GradientPaint(0, 0, color1, 0, getHeight(), color2));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                g2.setColor(isEnabled() ? Color.WHITE : Color.DARK_GRAY);
                FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(getText(), textX, textY);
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

                Color color1, color2;
                if (!isEnabled()) {
                    color1 = new Color(220, 220, 220);
                    color2 = new Color(200, 200, 200);
                } else {
                    color1 = getModel().isPressed() ? new Color(0x4A90E2) : new Color(0x5BA3F5);
                    color2 = getModel().isPressed() ? new Color(0x357ABD) : new Color(0x4A90E2);
                }

                g2.setPaint(new GradientPaint(0, 0, color1, 0, getHeight(), color2));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                g2.setColor(isEnabled() ? Color.WHITE : Color.GRAY);
                FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(getText(), textX, textY);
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
                Color color1 = getModel().isPressed() ? new Color(0xB22222) : new Color(0xFF4C4C);
                Color color2 = getModel().isPressed() ? new Color(0x8B0000) : new Color(0xFF0000);
                g2.setPaint(new GradientPaint(0, 0, color1, 0, getHeight(), color2));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(getText(), textX, textY);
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
}