package Vistas;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import main.Main;

public class LoginFrame extends JFrame {
    private final JPasswordField txtPassword;
    private final JButton btnLogin;
    private final JButton btnRegresar;
    private final JLabel lblMensajeError;
    private final JLabel lblOlvidoPassword;

    // ===================== Componente "Hero" para el título =====================
    /** Dibuja un bloque tipográfico bonito y centrado para el encabezado UT. */
    private static class HeroTituloUT extends JComponent {
        private final String linea1 = "UNIVERSIDAD TECNOLÓGICA";
        private final String linea2 = "DE LA REGIÓN NORTE DE GUERRERO";
        private final String linea3 = "UNIDAD ACADÉMICA EN LA REGIÓN DE LA MONTAÑA";

        // Tamaños de letra (ajusta si quieres más grande/pequeño)
        private final Font f1 = new Font("Arial", Font.BOLD, 36);
        private final Font f2 = new Font("Arial", Font.BOLD, 24);
        private final Font f3 = new Font("Arial", Font.BOLD, 20);

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(700, 260); // ancho alto sugeridos
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int y = 10;

            // Color principal (blanco) + sombra suave para destacar sobre el degradado
            Color sombra = new Color(0, 0, 0, 90);
            Color texto = Color.WHITE;

            // Línea 1 (más grande)
            g2.setFont(f1);
            FontMetrics m1 = g2.getFontMetrics();
            int x1 = (w - m1.stringWidth(linea1)) / 2;
            // sombra
            g2.setColor(sombra);
            g2.drawString(linea1, x1 + 2, y + m1.getAscent() + 2);
            // texto
            g2.setColor(texto);
            g2.drawString(linea1, x1, y + m1.getAscent());
            y += m1.getHeight() + 6;

            // Separador sutil (línea fina)
            g2.setColor(new Color(255, 255, 255, 110));
            int sepW = (int)(w * 0.55);
            int sepX = (w - sepW) / 2;
            g2.fillRoundRect(sepX, y, sepW, 2, 2, 2);
            y += 16;

            // Línea 2
            g2.setFont(f2);
            FontMetrics m2 = g2.getFontMetrics();
            int x2 = (w - m2.stringWidth(linea2)) / 2;
            g2.setColor(sombra);
            g2.drawString(linea2, x2 + 2, y + m2.getAscent() + 2);
            g2.setColor(texto);
            g2.drawString(linea2, x2, y + m2.getAscent());
            y += m2.getHeight() + 2;

            // Línea 3
            g2.setFont(f3);
            FontMetrics m3 = g2.getFontMetrics();
            int x3 = (w - m3.stringWidth(linea3)) / 2;
            g2.setColor(sombra);
            g2.drawString(linea3, x3 + 2, y + m3.getAscent() + 2);
            g2.setColor(texto);
            g2.drawString(linea3, x3, y + m3.getAscent());
            y += m3.getHeight();

            g2.dispose();
        }
    }
    // ===========================================================================

    public LoginFrame() {
        super("Sistema de Vinculación - Acceso Seguro");

        // Configuración de ventana
        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Panel principal con fondo degradado
        JPanel fondo = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color arriba = new Color(0x004B3B);
                Color abajo = new Color(0x009c74);
                g2.setPaint(new GradientPaint(0, 0, arriba, 0, getHeight(), abajo));
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Efectos decorativos
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
                g2.setColor(Color.WHITE);
                int ovalSize = 200;
                g2.fillOval(-ovalSize/2, -ovalSize/2, ovalSize, ovalSize);
                g2.fillOval(getWidth() - ovalSize/2, -ovalSize/2, ovalSize, ovalSize);
                g2.fillOval(-ovalSize/2, getHeight() - ovalSize/2, ovalSize, ovalSize);
                g2.fillOval(getWidth() - ovalSize/2, getHeight() - ovalSize/2, ovalSize, ovalSize);

                g2.dispose();
            }
        };
        add(fondo);

        // Panel principal horizontal
        JPanel panelHorizontal = new JPanel(new GridLayout(1, 2));
        panelHorizontal.setOpaque(false);
        fondo.add(panelHorizontal, BorderLayout.CENTER);

        // ================== Panel izquierdo (institucional) ==================
        JPanel panelIzquierdo = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f));
                g2.setPaint(new GradientPaint(0, 0, new Color(0, 75, 59, 150),
                        getWidth(), getHeight(), new Color(0, 156, 116, 150)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        panelIzquierdo.setOpaque(false);
        panelIzquierdo.setPreferredSize(new Dimension(650, 600)); // un poco más ancho visual

        JPanel contenidoIzquierdo = new JPanel();
        contenidoIzquierdo.setOpaque(false);
        contenidoIzquierdo.setLayout(new BoxLayout(contenidoIzquierdo, BoxLayout.Y_AXIS));
        contenidoIzquierdo.setBorder(BorderFactory.createEmptyBorder(40, 30, 40, 30));

        // Contenedor del logo con fondo blanco circular
        JPanel logoContainer = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int diameter = 140;
                int x = (getWidth() - diameter) / 2;
                int y = (getHeight() - diameter) / 2;

                g2.setColor(new Color(0, 0, 0, 80));
                g2.fillOval(x + 4, y + 4, diameter, diameter);

                g2.setColor(Color.WHITE);
                g2.fillOval(x, y, diameter, diameter);

                g2.setColor(new Color(180, 180, 180, 150));
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(x, y, diameter, diameter);

                g2.setColor(new Color(255, 255, 255, 100));
                g2.fillOval(x + 10, y + 5, diameter - 40, diameter/3);

                g2.dispose();
            }
        };
        logoContainer.setOpaque(false);
        logoContainer.setPreferredSize(new Dimension(190, 190));
        logoContainer.setMaximumSize(new Dimension(190, 190));
        logoContainer.setMinimumSize(new Dimension(190, 190));
        logoContainer.setLayout(new GridBagLayout());
        logoContainer.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Logo
        JLabel logoUniversidad = new JLabel();
        try {
            ImageIcon iconoOriginal = new ImageIcon("test/Imagenes/IconoUT.png");
            Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            logoUniversidad.setIcon(new ImageIcon(imagenEscalada));
        } catch (Exception e) {
            logoUniversidad.setText("UT");
            logoUniversidad.setFont(new Font("Arial", Font.BOLD, 48));
            logoUniversidad.setForeground(new Color(0x008c65));
            System.out.println("No se pudo cargar la imagen: " + e.getMessage());
        }
        logoUniversidad.setHorizontalAlignment(SwingConstants.CENTER);
        logoUniversidad.setVerticalAlignment(SwingConstants.CENTER);
        logoContainer.add(logoUniversidad);

        // ----- Nuevo bloque "hero" que ocupa todo el área roja -----
        HeroTituloUT tituloHero = new HeroTituloUT();
        tituloHero.setAlignmentX(Component.CENTER_ALIGNMENT);
        tituloHero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        contenidoIzquierdo.add(logoContainer);
        contenidoIzquierdo.add(Box.createVerticalStrut(18));
        contenidoIzquierdo.add(tituloHero);
        contenidoIzquierdo.add(Box.createVerticalGlue());

        panelIzquierdo.add(contenidoIzquierdo);
        panelHorizontal.add(panelIzquierdo);

        // ================== Panel derecho (login) ==================
        JPanel panelDerecho = new JPanel(new GridBagLayout());
        panelDerecho.setOpaque(false);
        panelDerecho.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                g2.setColor(new Color(0, 0, 0, 20));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);

                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(450, 500));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel iconoSeguridad = new JLabel("🔒") {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 140, 101, 20));
                g2.fillOval(getWidth()/2 - 40, getHeight()/2 - 40, 80, 80);
                g2.dispose();
            }
        };
        iconoSeguridad.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
        iconoSeguridad.setAlignmentX(Component.CENTER_ALIGNMENT);
        iconoSeguridad.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JLabel lblTitulo = new JLabel("Acceso Administrativo");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitulo.setForeground(new Color(0x008c65));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel("Ingresa tu contraseña para continuar");
        lblSubtitulo.setFont(new Font("Arial", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(0x666666));
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSubtitulo.setBorder(BorderFactory.createEmptyBorder(5, 0, 30, 0));

        JPanel passwordPanel = new JPanel(new BorderLayout(10, 0));
        passwordPanel.setOpaque(false);
        passwordPanel.setMaximumSize(new Dimension(350, 50));
        passwordPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel iconoCandado = new JLabel("🔑");
        iconoCandado.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        iconoCandado.setPreferredSize(new Dimension(40, 50));
        iconoCandado.setHorizontalAlignment(SwingConstants.CENTER);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 16));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xDDDDDD), 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        txtPassword.setBackground(new Color(0xFAFAFA));

        passwordPanel.add(iconoCandado, BorderLayout.WEST);
        passwordPanel.add(txtPassword, BorderLayout.CENTER);

        lblOlvidoPassword = new JLabel("<html><u>¿Se te olvidó la contraseña?</u></html>");
        lblOlvidoPassword.setFont(new Font("Arial", Font.PLAIN, 12));
        lblOlvidoPassword.setForeground(new Color(0x008c65));
        lblOlvidoPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblOlvidoPassword.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblOlvidoPassword.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        lblOlvidoPassword.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                dispose();
                SwingUtilities.invokeLater(() -> {
                    try {
                        new RecuperarPasswordVista().setVisible(true);
                    } catch (Exception e) {
                        System.err.println("Error al abrir la ventana de recuperación de contraseña: " + e.getMessage());
                        JOptionPane.showMessageDialog(null,
                                "Error al abrir la ventana de recuperación. Inténtalo de nuevo.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                });
            }
            @Override public void mouseEntered(MouseEvent evt) { lblOlvidoPassword.setForeground(new Color(0x004B3B)); }
            @Override public void mouseExited (MouseEvent evt) { lblOlvidoPassword.setForeground(new Color(0x008c65)); }
        });

        lblMensajeError = new JLabel("", SwingConstants.CENTER);
        lblMensajeError.setFont(new Font("Arial", Font.BOLD, 12));
        lblMensajeError.setForeground(new Color(0xE74C3C));
        lblMensajeError.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblMensajeError.setVisible(false);
        lblMensajeError.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        btnLogin = new JButton("ACCEDER AL SISTEMA") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bgColor = getModel().isPressed() ? new Color(0x1E8449)
                        : getModel().isRollover() ? new Color(0x27AE60)
                        : new Color(0x2ECC71);
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(getForeground());
                FontMetrics fm = g2.getFontMetrics(getFont());
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(getText(), textX, textY);
                g2.dispose();
            }
        };
        btnLogin.setFont(new Font("Arial", Font.BOLD, 16));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setOpaque(false);
        btnLogin.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(300, 50));

        btnRegresar = new JButton("Regresar al Selector");
        btnRegresar.setFont(new Font("Arial", Font.PLAIN, 12));
        btnRegresar.setForeground(new Color(0x666666));
        btnRegresar.setContentAreaFilled(false);
        btnRegresar.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        btnRegresar.setFocusPainted(false);
        btnRegresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegresar.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnRegresar.addActionListener(e -> {
            dispose();
            Main.mostrarSelectorRol();
        });
        btnRegresar.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) { btnRegresar.setForeground(new Color(0x008c65)); }
            public void mouseExited (MouseEvent evt) { btnRegresar.setForeground(new Color(0x666666)); }
        });

        card.add(iconoSeguridad);
        card.add(lblTitulo);
        card.add(lblSubtitulo);
        card.add(Box.createVerticalStrut(10));
        card.add(passwordPanel);
        card.add(lblOlvidoPassword);
        card.add(lblMensajeError);
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(15));
        card.add(btnRegresar);

        panelDerecho.add(card);
        panelHorizontal.add(panelDerecho);

        // Pie de página
        JLabel piePagina = new JLabel("© 2024 Universidad Tecnológica - Todos los derechos reservados", SwingConstants.CENTER);
        piePagina.setFont(new Font("Arial", Font.ITALIC, 12));
        piePagina.setForeground(new Color(255, 255, 255, 150));
        piePagina.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        fondo.add(piePagina, BorderLayout.SOUTH);

        // WindowListener (opcional)
        this.addWindowListener(new WindowListener() {
            @Override public void windowOpened(WindowEvent e) {}
            @Override public void windowClosing(WindowEvent e) {}
            @Override public void windowClosed(WindowEvent e) {}
            @Override public void windowIconified(WindowEvent e) { System.out.println("Ventana minimizada."); }
            @Override public void windowDeiconified(WindowEvent e) { System.out.println("Ventana restaurada."); }
            @Override public void windowActivated(WindowEvent e) {}
            @Override public void windowDeactivated(WindowEvent e) {}
        });
    }

    // Métodos públicos para acceso desde otras clases
    public JPasswordField getTxtPassword() { return txtPassword; }
    public JButton getBtnLogin() { return btnLogin; }
    public JButton getBtnRegresar() { return btnRegresar; }
    public JLabel getLblOlvidoPassword() { return lblOlvidoPassword; }

    public void mostrarMensaje(String mensaje, boolean esError) {
        lblMensajeError.setText(mensaje);
        lblMensajeError.setForeground(esError ? new Color(0xE74C3C) : new Color(0x27AE60));
        lblMensajeError.setVisible(true);
    }

    public void ocultarMensaje() { lblMensajeError.setVisible(false); }

    public void limpiarFormulario() {
        txtPassword.setText("");
        ocultarMensaje();
    }
}
