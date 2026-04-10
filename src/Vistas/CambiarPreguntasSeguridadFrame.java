package Vistas;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import Controlador.CambiarPreguntasSeguridadControlador;

/**
 * Vista para cambiar las preguntas de seguridad
 */
public class CambiarPreguntasSeguridadFrame extends JFrame {
    
    private JPasswordField txtPasswordActual;
    private JTextField txtPregunta1;
    private JPasswordField txtRespuesta1;
    private JTextField txtPregunta2;
    private JPasswordField txtRespuesta2;
    private JButton btnValidarPassword;
    private JButton btnGuardarCambios;
    private JButton btnRegresar;
    private JLabel lblMensaje;
    
    private CambiarPreguntasSeguridadControlador controlador;
    private boolean passwordValidado = false;

    public CambiarPreguntasSeguridadFrame() {
        super("Sistema de Vinculación - Cambiar Preguntas de Seguridad");
        
        inicializarComponentes();
        this.controlador = new CambiarPreguntasSeguridadControlador(this);
    }

    private void inicializarComponentes() {
        setSize(1000, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Panel de fondo con degradado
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
        
        // Título del sistema
        JLabel tituloSistema = new JLabel("SISTEMA DE VINCULACIÓN UARM", SwingConstants.CENTER);
        tituloSistema.setFont(new Font("Arial", Font.BOLD, 24));
        tituloSistema.setForeground(Color.WHITE);
        tituloSistema.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        fondo.add(tituloSistema, BorderLayout.NORTH);
        
        // Panel central
        JPanel panelCentral = new JPanel(new GridBagLayout());
        panelCentral.setOpaque(false);
        fondo.add(panelCentral, BorderLayout.CENTER);
        
        // Contenedor de la tarjeta con sombra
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
        
        // Tarjeta principal
        JPanel card = crearTarjetaPrincipal();
        cardContainer.add(card);
        
        GridBagConstraints gbc = new GridBagConstraints();
        panelCentral.add(cardContainer, gbc);
        
        // Pie de página
        JLabel piePagina = new JLabel("Universidad Tecnológica - Sistema Seguro", SwingConstants.CENTER);
        piePagina.setFont(new Font("Arial", Font.ITALIC, 12));
        piePagina.setForeground(Color.WHITE);
        piePagina.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        fondo.add(piePagina, BorderLayout.SOUTH);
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
        card.setPreferredSize(new Dimension(600, 650));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel contenidoPrincipal = new JPanel(new GridBagLayout());
        contenidoPrincipal.setOpaque(false);
        contenidoPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.weightx = 1.0;
        
        // Título
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 10, 0);
        JLabel lblTitulo = new JLabel("Cambiar Preguntas de Seguridad", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(0x008c65));
        contenidoPrincipal.add(lblTitulo, gbc);
        
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 30, 0);
        JLabel lblInstruccion = new JLabel("Primero valida tu contraseña actual", SwingConstants.CENTER);
        lblInstruccion.setFont(new Font("Arial", Font.PLAIN, 14));
        lblInstruccion.setForeground(new Color(0x666666));
        contenidoPrincipal.add(lblInstruccion, gbc);
        
        // Contraseña actual
        gbc.gridy = 2;
        gbc.insets = new Insets(10, 0, 5, 0);
        JLabel lblPasswordActual = new JLabel("Contraseña Actual");
        lblPasswordActual.setFont(new Font("Arial", Font.BOLD, 14));
        lblPasswordActual.setForeground(new Color(0x333333));
        contenidoPrincipal.add(lblPasswordActual, gbc);
        
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 15, 0);
        txtPasswordActual = crearCampoPassword(true);
        contenidoPrincipal.add(txtPasswordActual, gbc);
        
        // Mensaje de estado
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 10, 0);
        lblMensaje = new JLabel("", SwingConstants.CENTER);
        lblMensaje.setFont(new Font("Arial", Font.BOLD, 12));
        lblMensaje.setVisible(false);
        contenidoPrincipal.add(lblMensaje, gbc);
        
        // Botón Validar Contraseña
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 30, 0);
        btnValidarPassword = crearBotonPersonalizado("Validar Contraseña");
        contenidoPrincipal.add(btnValidarPassword, gbc);
        btnValidarPassword.addActionListener(e -> controlador.validarPassword());
        
        // Nueva Pregunta 1
        gbc.gridy = 6;
        gbc.insets = new Insets(10, 0, 5, 0);
        JLabel lblPregunta1 = new JLabel("Nueva Pregunta 1");
        lblPregunta1.setFont(new Font("Arial", Font.BOLD, 14));
        lblPregunta1.setForeground(new Color(0x333333));
        contenidoPrincipal.add(lblPregunta1, gbc);
        
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 10, 0);
        txtPregunta1 = crearCampoTexto(false);
        contenidoPrincipal.add(txtPregunta1, gbc);
        
        // Respuesta 1
        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 5, 0);
        JLabel lblRespuesta1 = new JLabel("Respuesta 1");
        lblRespuesta1.setFont(new Font("Arial", Font.BOLD, 14));
        lblRespuesta1.setForeground(new Color(0x333333));
        contenidoPrincipal.add(lblRespuesta1, gbc);
        
        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 20, 0);
        txtRespuesta1 = crearCampoPassword(false);
        contenidoPrincipal.add(txtRespuesta1, gbc);
        
        // Nueva Pregunta 2
        gbc.gridy = 10;
        gbc.insets = new Insets(10, 0, 5, 0);
        JLabel lblPregunta2 = new JLabel("Nueva Pregunta 2");
        lblPregunta2.setFont(new Font("Arial", Font.BOLD, 14));
        lblPregunta2.setForeground(new Color(0x333333));
        contenidoPrincipal.add(lblPregunta2, gbc);
        
        gbc.gridy = 11;
        gbc.insets = new Insets(0, 0, 10, 0);
        txtPregunta2 = crearCampoTexto(false);
        contenidoPrincipal.add(txtPregunta2, gbc);
        
        // Respuesta 2
        gbc.gridy = 12;
        gbc.insets = new Insets(0, 0, 5, 0);
        JLabel lblRespuesta2 = new JLabel("Respuesta 2");
        lblRespuesta2.setFont(new Font("Arial", Font.BOLD, 14));
        lblRespuesta2.setForeground(new Color(0x333333));
        contenidoPrincipal.add(lblRespuesta2, gbc);
        
        gbc.gridy = 13;
        gbc.insets = new Insets(0, 0, 20, 0);
        txtRespuesta2 = crearCampoPassword(false);
        contenidoPrincipal.add(txtRespuesta2, gbc);
        
        // Botón Guardar Cambios
        gbc.gridy = 14;
        gbc.insets = new Insets(0, 0, 20, 0);
        btnGuardarCambios = crearBotonPersonalizado("Guardar Cambios");
        btnGuardarCambios.setEnabled(false);
        contenidoPrincipal.add(btnGuardarCambios, gbc);
        btnGuardarCambios.addActionListener(e -> controlador.guardarCambios());
        
        // Botón Regresar
        gbc.gridy = 15;
        gbc.insets = new Insets(0, 0, 0, 0);
        btnRegresar = new JButton("Regresar al Menú");
        btnRegresar.setFont(new Font("Arial", Font.PLAIN, 12));
        btnRegresar.setForeground(new Color(0x666666));
        btnRegresar.setContentAreaFilled(false);
        btnRegresar.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        btnRegresar.setFocusPainted(false);
        btnRegresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        contenidoPrincipal.add(btnRegresar, gbc);
        
        btnRegresar.addActionListener(e -> controlador.regresarAlMenu());
        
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
    
    private JTextField crearCampoTexto(boolean habilitado) {
        JTextField campo = new JTextField();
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
    
    // Getters
    public String getPasswordActual() {
        return txtPasswordActual != null ? new String(txtPasswordActual.getPassword()) : "";
    }
    
    public String getPregunta1() {
        return txtPregunta1 != null ? txtPregunta1.getText().trim() : "";
    }
    
    public String getRespuesta1() {
        return txtRespuesta1 != null ? new String(txtRespuesta1.getPassword()).trim() : "";
    }
    
    public String getPregunta2() {
        return txtPregunta2 != null ? txtPregunta2.getText().trim() : "";
    }
    
    public String getRespuesta2() {
        return txtRespuesta2 != null ? new String(txtRespuesta2.getPassword()).trim() : "";
    }
    
    // Métodos para habilitar/deshabilitar campos
    public void habilitarCamposPreguntas() {
        SwingUtilities.invokeLater(() -> {
            // Deshabilitar campo de contraseña
            txtPasswordActual.setEnabled(false);
            txtPasswordActual.setBackground(new Color(0xF0F0F0));
            txtPasswordActual.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCCCCCC), 2),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            
            // Habilitar campos de preguntas
            habilitarCampo(txtPregunta1);
            habilitarCampo(txtPregunta2);
            habilitarCampoPassword(txtRespuesta1);
            habilitarCampoPassword(txtRespuesta2);
            
            // Actualizar botones
            btnValidarPassword.setText("✓ Validado");
            btnValidarPassword.setEnabled(false);
            btnGuardarCambios.setEnabled(true);
            
            // Enfocar primer campo
            txtPregunta1.requestFocus();
        });
    }
    
    private void habilitarCampo(JTextField campo) {
        campo.setEnabled(true);
        campo.setBackground(Color.WHITE);
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x008c65), 2),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }
    
    private void habilitarCampoPassword(JPasswordField campo) {
        campo.setEnabled(true);
        campo.setBackground(Color.WHITE);
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x008c65), 2),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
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
    
    public void limpiarFormulario() {
        SwingUtilities.invokeLater(() -> {
            if (txtPasswordActual != null) txtPasswordActual.setText("");
            if (txtPregunta1 != null) txtPregunta1.setText("");
            if (txtRespuesta1 != null) txtRespuesta1.setText("");
            if (txtPregunta2 != null) txtPregunta2.setText("");
            if (txtRespuesta2 != null) txtRespuesta2.setText("");
            ocultarMensaje();
        });
    }
    
    // Métodos adicionales para acceder a los campos directamente
    public JTextField getPregunta1Campo() {
        return txtPregunta1;
    }
    
    public JTextField getPregunta2Campo() {
        return txtPregunta2;
    }
}