package Vistas;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import Controlador.RecuperarPasswordControlador;
import main.Main;

/**
 * Vista para el formulario de recuperación de contraseña
 */
public class RecuperarPasswordVista extends JFrame {
    
    // Componentes del formulario - CAMPOS DE RESPUESTA CAMBIADOS A JPasswordField
    private JPasswordField txtRespuesta1;
    private JPasswordField txtRespuesta2;
    private JPasswordField txtNuevaPassword;
    private JPasswordField txtRepetirPassword;
    private JButton btnValidarRespuestas;
    private JButton btnCambiarPassword;
    private JButton btnRegresar;
    private JLabel lblMensaje;
    private JLabel lblPregunta1;
    private JLabel lblPregunta2;

    // Controlador y estado
    private RecuperarPasswordControlador controlador;
    private boolean desdeEncargada;

    /**
     * Constructor por defecto para la recuperación de contraseña normal.
     */
    public RecuperarPasswordVista() {
        this(false, null); // Por defecto, no es desde encargada
    }

    /**
     * Constructor para la recuperación de contraseña normal.
     * @param desdeEncargada true si el usuario es una encargada.
     */
    public RecuperarPasswordVista(boolean desdeEncargada) {
        this(desdeEncargada, null);
    }
    
    /**
     * Constructor principal para la vista de recuperación de contraseña.
     * @param desdeEncargada Indica si la vista se abre desde el menú de una encargada.
     * @param menuEncargada La instancia del menú principal de la encargada, si aplica.
     */
    public RecuperarPasswordVista(boolean desdeEncargada, MenuPrincipalEncargada menuEncargada) {
        super("Sistema de Vinculación - Cambiar Contraseña");
        this.desdeEncargada = desdeEncargada;
        
        // Inicializar componentes ANTES de crear el controlador
        inicializarComponentes();
        
        // Crear el controlador DESPUÉS de los componentes, pasándole la referencia al menú
        this.controlador = new RecuperarPasswordControlador(this, desdeEncargada, menuEncargada);
        
        // Inicializar controlador al final para cargar datos
        SwingUtilities.invokeLater(() -> {
            controlador.inicializar();
        });
    }

    private void inicializarComponentes() {
        /* --- Configuración de ventana --- */
        setSize(1000, 700); 
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        // MODIFICACIÓN: Maximizar la ventana al ingresar
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        System.out.println("Inicializando componentes de RecuperarPasswordVista...");

        /* --- Panel de fondo con degradado --- */
        JPanel fondo = new JPanel(new BorderLayout()) {
            @Override 
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color arriba = new Color(0x004B3B);
                Color abajo  = new Color(0x009c74);
                g2.setPaint(new GradientPaint(0, 0, arriba, 0, getHeight(), abajo));
                g2.fillRect(0, 0, getWidth(), getHeight());
                
                // Efectos decorativos
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
                g2.setColor(Color.WHITE);
                
                g2.fillOval(-100, -100, 300, 300); 
                g2.fillOval(getWidth() - 200, -100, 300, 300);
                g2.fillOval(-100, getHeight() - 200, 300, 300);
                g2.fillOval(getWidth() - 200, getHeight() - 200, 300, 300);
                
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
                g2.fillOval(getWidth()/4, getHeight()/6, 150, 150);
                g2.fillOval(3*getWidth()/4 - 75, 2*getHeight()/3, 150, 150);
                
                g2.dispose();
            }
        };
        add(fondo);
        
        /* --- Título del sistema --- */
        JLabel tituloSistema = new JLabel("SISTEMA DE VINCULACIÓN UARM", SwingConstants.CENTER);
        tituloSistema.setFont(new Font("Arial", Font.BOLD, 24));
        tituloSistema.setForeground(Color.WHITE);
        tituloSistema.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        fondo.add(tituloSistema, BorderLayout.NORTH);
        
        /* --- Panel central para centrar la tarjeta --- */
        JPanel panelCentral = new JPanel(new GridBagLayout());
        panelCentral.setOpaque(false);
        fondo.add(panelCentral, BorderLayout.CENTER);
        
        /* --- Contenedor de la tarjeta con sombra --- */
        JPanel cardContainer = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 50));
                g2.fillRoundRect(8, 8, getWidth() - 8, getHeight() - 8, 20, 20);
                g2.dispose();
            }
        };
        cardContainer.setOpaque(false);
        cardContainer.setLayout(new BorderLayout());
        
        /* --- Tarjeta principal --- */
        JPanel card = crearTarjetaPrincipal();
        cardContainer.add(card);
        
        GridBagConstraints gbc = new GridBagConstraints();
        panelCentral.add(cardContainer, gbc);
        
        /* --- Pie de página --- */
        JLabel piePagina = new JLabel("Universidad Tecnológica - Sistema Seguro", SwingConstants.CENTER);
        piePagina.setFont(new Font("Arial", Font.ITALIC, 12));
        piePagina.setForeground(Color.WHITE);
        piePagina.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        fondo.add(piePagina, BorderLayout.SOUTH);
        
        System.out.println("Componentes inicializados correctamente.");
    }
    
    private JPanel crearTarjetaPrincipal() {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                // Borde verde
                g2.setColor(new Color(0x008c65));
                g2.setStroke(new BasicStroke(3));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 20, 20);
                
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(500, desdeEncargada ? 500 : 600));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel contenidoPrincipal = new JPanel(new GridBagLayout());
        contenidoPrincipal.setOpaque(false);
        contenidoPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.weightx = 1.0;
        
        // Título y subtítulo
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 10, 0);
        JLabel lblTitulo = new JLabel("Cambiar Contraseña", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(0x008c65));
        contenidoPrincipal.add(lblTitulo, gbc);
        
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 30, 0);
        String instruccion = desdeEncargada ? "Ingresa tu nueva contraseña" : "Responde las preguntas correctamente";
        JLabel lblInstruccion = new JLabel(instruccion, SwingConstants.CENTER);
        lblInstruccion.setFont(new Font("Arial", Font.PLAIN, 14));
        lblInstruccion.setForeground(new Color(0x666666));
        contenidoPrincipal.add(lblInstruccion, gbc);
        
        int currentGridY = 2;
        
        // Pregunta 1 (solo si no es desde encargada) - USANDO crearCampoRespuesta()
        if (!desdeEncargada) {
            gbc.gridy = currentGridY++;
            gbc.insets = new Insets(10, 0, 5, 0);
            lblPregunta1 = new JLabel("Cargando pregunta 1...");
            lblPregunta1.setFont(new Font("Arial", Font.BOLD, 14));
            lblPregunta1.setForeground(new Color(0x333333));
            contenidoPrincipal.add(lblPregunta1, gbc);
            
            gbc.gridy = currentGridY++;
            gbc.insets = new Insets(0, 0, 20, 0);
            txtRespuesta1 = crearCampoRespuesta(); // CAMBIO: usar nuevo método
            contenidoPrincipal.add(txtRespuesta1, gbc);
        }
        
        // Pregunta 2 (solo si no es desde encargada) - USANDO crearCampoRespuesta()
        if (!desdeEncargada) {
            gbc.gridy = currentGridY++;
            gbc.insets = new Insets(10, 0, 5, 0);
            lblPregunta2 = new JLabel("Cargando pregunta 2...");
            lblPregunta2.setFont(new Font("Arial", Font.BOLD, 14));
            lblPregunta2.setForeground(new Color(0x333333));
            contenidoPrincipal.add(lblPregunta2, gbc);
            
            gbc.gridy = currentGridY++;
            gbc.insets = new Insets(0, 0, 20, 0);
            txtRespuesta2 = crearCampoRespuesta(); // CAMBIO: usar nuevo método
            contenidoPrincipal.add(txtRespuesta2, gbc);
        }
        
        // Mensaje de estado
        gbc.gridy = currentGridY++;
        gbc.insets = new Insets(0, 0, 10, 0);
        lblMensaje = new JLabel("", SwingConstants.CENTER);
        lblMensaje.setFont(new Font("Arial", Font.BOLD, 12));
        lblMensaje.setVisible(false);
        contenidoPrincipal.add(lblMensaje, gbc);
        
        // Botón Validar Respuestas (solo si no es desde encargada)
        if (!desdeEncargada) {
            gbc.gridy = currentGridY++;
            gbc.insets = new Insets(0, 0, 30, 0);
            btnValidarRespuestas = crearBotonPersonalizado("Validar Respuestas");
            contenidoPrincipal.add(btnValidarRespuestas, gbc);
            btnValidarRespuestas.addActionListener(e -> {
                if (controlador != null) {
                    controlador.validarRespuestas();
                }
            });
        }
        
        // Nueva Contraseña
        gbc.gridy = currentGridY++;
        gbc.insets = new Insets(10, 0, 5, 0);
        JLabel lblNuevaPassword = new JLabel("Nueva Contraseña");
        lblNuevaPassword.setFont(new Font("Arial", Font.BOLD, 14));
        lblNuevaPassword.setForeground(new Color(0x333333));
        contenidoPrincipal.add(lblNuevaPassword, gbc);
        
        gbc.gridy = currentGridY++;
        gbc.insets = new Insets(0, 0, 15, 0);
        txtNuevaPassword = crearCampoPassword(desdeEncargada); // Habilitado si es desde encargada
        contenidoPrincipal.add(txtNuevaPassword, gbc);
        
        // Repetir Contraseña
        gbc.gridy = currentGridY++;
        gbc.insets = new Insets(10, 0, 5, 0);
        JLabel lblRepetirPassword = new JLabel("Repetir Nueva Contraseña");
        lblRepetirPassword.setFont(new Font("Arial", Font.BOLD, 14));
        lblRepetirPassword.setForeground(new Color(0x333333));
        contenidoPrincipal.add(lblRepetirPassword, gbc);
        
        gbc.gridy = currentGridY++;
        gbc.insets = new Insets(0, 0, 20, 0);
        txtRepetirPassword = crearCampoPassword(desdeEncargada); // Habilitado si es desde encargada
        contenidoPrincipal.add(txtRepetirPassword, gbc);
        
        // Botón Cambiar Contraseña
        gbc.gridy = currentGridY++;
        gbc.insets = new Insets(0, 0, 20, 0);
        btnCambiarPassword = crearBotonPersonalizado("Cambiar Contraseña");
        btnCambiarPassword.setEnabled(desdeEncargada); // Habilitado si es desde encargada
        contenidoPrincipal.add(btnCambiarPassword, gbc);
        btnCambiarPassword.addActionListener(e -> {
            if (controlador != null) {
                controlador.cambiarPassword();
            }
        });
        
        // Botón Regresar - MODIFICADO
        gbc.gridy = currentGridY++;
        gbc.insets = new Insets(0, 0, 0, 0);
        String textoBotonRegresar = desdeEncargada ? "Regresar al Menú" : "Regresar al Login";
        btnRegresar = new JButton(textoBotonRegresar);
        btnRegresar.setFont(new Font("Arial", Font.PLAIN, 12));
        btnRegresar.setForeground(new Color(0x666666));
        btnRegresar.setContentAreaFilled(false);
        btnRegresar.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        btnRegresar.setFocusPainted(false);
        btnRegresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        contenidoPrincipal.add(btnRegresar, gbc);
        
        btnRegresar.addActionListener(e -> {
            if (controlador != null) {
                if (desdeEncargada) {
                    controlador.regresarAlMenuEncargada();
                } else {
                    controlador.regresarAlLogin();
                }
            } else {
                // Fallback si no hay controlador. Esto es una medida de contingencia.
                if (desdeEncargada) {
                    System.err.println("❌ Error: Controlador nulo. Intentando regresar al menú de la encargada.");
                    dispose();
                    new MenuPrincipalEncargada().setVisible(true); // Esta línea podría causar problemas de estado.
                } else {
                    System.err.println("❌ Error: Controlador nulo. Intentando regresar al login.");
                    dispose();
                    new LoginFrame().setVisible(true);
                }
            }
        });
        
        // Efecto hover para botón regresar
        btnRegresar.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                btnRegresar.setForeground(new Color(0x008c65));
            }
            public void mouseExited(MouseEvent evt) {
                btnRegresar.setForeground(new Color(0x666666));
            }
        });
        
        card.add(contenidoPrincipal, BorderLayout.CENTER);
        
        return card;
    }
    
    // MÉTODO AGREGADO: crearCampoRespuesta() para los campos de respuestas de seguridad
    private JPasswordField crearCampoRespuesta() {
        JPasswordField campo = new JPasswordField();
        campo.setFont(new Font("Arial", Font.PLAIN, 14));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x008c65), 2),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        campo.setPreferredSize(new Dimension(400, 35));
        
        // Usar puntos en lugar de asteriscos para las respuestas
        campo.setEchoChar('•');
        
        return campo;
    }
    
    private JTextField crearCampoTexto() {
        JTextField campo = new JTextField();
        campo.setFont(new Font("Arial", Font.PLAIN, 14));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x008c65), 2),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        campo.setPreferredSize(new Dimension(400, 35));
        return campo;
    }
    
    private JPasswordField crearCampoPassword(boolean habilitado) {
        JPasswordField campo = new JPasswordField();
        campo.setFont(new Font("Arial", Font.PLAIN, 14));
        campo.setPreferredSize(new Dimension(400, 35));
        
        if (habilitado) {
            campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x008c65), 2),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            campo.setBackground(Color.WHITE);
            campo.setEnabled(true);
        } else {
            campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCCCCCC), 2),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            campo.setBackground(new Color(0xF0F0F0));
            campo.setEnabled(false);
        }
        
        return campo;
    }
    
    private JButton crearBotonPersonalizado(String texto) {
        JButton boton = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color bgColor;
                if (!isEnabled()) {
                    bgColor = new Color(0xCCCCCC);
                } else if (getModel().isPressed()) {
                    bgColor = new Color(0x006B4F);
                } else if (getModel().isRollover()) {
                    bgColor = new Color(0x009c74);
                } else {
                    bgColor = new Color(0x008c65);
                }
                
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(isEnabled() ? Color.WHITE : new Color(0x888888));
                g2.setFont(getFont());
                
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(getText());
                int textHeight = fm.getAscent();
                int x = (getWidth() - textWidth) / 2;
                int y = (getHeight() + textHeight) / 2 - 2;
                
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        
        boton.setFont(new Font("Arial", Font.BOLD, 16));
        boton.setForeground(Color.WHITE);
        boton.setBorder(null);
        boton.setContentAreaFilled(false);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(200, 40));
        boton.setMaximumSize(new Dimension(200, 40));
        
        return boton;
    }
    
    // MÉTODOS GETTER MODIFICADOS - usando getPassword() para los JPasswordField
    
    public String getRespuesta1() {
        return txtRespuesta1 != null ? new String(txtRespuesta1.getPassword()).trim() : "";
    }
    
    public String getRespuesta2() {
        return txtRespuesta2 != null ? new String(txtRespuesta2.getPassword()).trim() : "";
    }
    
    public String getNuevaPassword() {
        return txtNuevaPassword != null ? new String(txtNuevaPassword.getPassword()) : "";
    }
    
    public String getRepetirPassword() {
        return txtRepetirPassword != null ? new String(txtRepetirPassword.getPassword()) : "";
    }
    
    public void establecerPregunta1(String pregunta) {
        if (lblPregunta1 != null) {
            SwingUtilities.invokeLater(() -> lblPregunta1.setText(pregunta));
        }
    }
    
    public void establecerPregunta2(String pregunta) {
        if (lblPregunta2 != null) {
            SwingUtilities.invokeLater(() -> lblPregunta2.setText(pregunta));
        }
    }
    
    public void mostrarMensaje(String mensaje, boolean esError) {
        if (lblMensaje != null) {
            SwingUtilities.invokeLater(() -> {
                lblMensaje.setText(mensaje);
                lblMensaje.setForeground(esError ? new Color(0xE74C3C) : new Color(0x27AE60));
                lblMensaje.setVisible(true);
                
                if (!esError) {
                    Timer timer = new Timer(5000, e -> lblMensaje.setVisible(false));
                    timer.setRepeats(false);
                    timer.start();
                }
            });
        }
    }
    
    public void ocultarMensaje() {
        if (lblMensaje != null) {
            SwingUtilities.invokeLater(() -> lblMensaje.setVisible(false));
        }
    }
    
    // MÉTODO habilitarCamposPassword() MODIFICADO - con bordes actualizados
    public void habilitarCamposPassword() {
        SwingUtilities.invokeLater(() -> {
            if (txtNuevaPassword != null && txtRepetirPassword != null && btnCambiarPassword != null && btnValidarRespuestas != null) {
                // Deshabilitar campos de respuesta de seguridad
                if (txtRespuesta1 != null) {
                    txtRespuesta1.setEnabled(false);
                    txtRespuesta1.setBackground(new Color(0xF0F0F0));
                    // Actualizar borde para campo deshabilitado
                    txtRespuesta1.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(0xCCCCCC), 2),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                    ));
                }
                if (txtRespuesta2 != null) {
                    txtRespuesta2.setEnabled(false);
                    txtRespuesta2.setBackground(new Color(0xF0F0F0));
                    // Actualizar borde para campo deshabilitado
                    txtRespuesta2.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(0xCCCCCC), 2),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                    ));
                }

                // Habilitar campos de nueva contraseña
                txtNuevaPassword.setEnabled(true);
                txtRepetirPassword.setEnabled(true);
                txtNuevaPassword.setBackground(Color.WHITE);
                txtRepetirPassword.setBackground(Color.WHITE);
                
                // Actualizar bordes
                txtNuevaPassword.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0x008c65), 2),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));
                txtRepetirPassword.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0x008c65), 2),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));
                
                // Habilitar botón de cambio de contraseña y deshabilitar el de validar
                btnCambiarPassword.setEnabled(true);
                if (btnValidarRespuestas != null) {
                    btnValidarRespuestas.setText("✓ Validado");
                    btnValidarRespuestas.setEnabled(false);
                }
                
                // Enfocar el primer campo
                txtNuevaPassword.requestFocus();
            }
        });
    }
    
    // MÉTODO limpiarFormulario() MODIFICADO - usando setText("") para JPasswordField
    public void limpiarFormulario() {
        SwingUtilities.invokeLater(() -> {
            if (txtRespuesta1 != null) txtRespuesta1.setText("");
            if (txtRespuesta2 != null) txtRespuesta2.setText("");
            if (txtNuevaPassword != null) txtNuevaPassword.setText("");
            if (txtRepetirPassword != null) txtRepetirPassword.setText("");
            ocultarMensaje();
        });
    }
    
    public void mostrarDialogoExito(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Éxito",
                JOptionPane.INFORMATION_MESSAGE
            );
        });
    }
    
    public void cerrarVentana() {
        SwingUtilities.invokeLater(() -> dispose());
    }
    
    public boolean esDesdeEncargada() {
        return desdeEncargada;
    }
}