package Vistas;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class RolSelectorFrame extends JFrame {

    private final JButton btnAdministrador;
    private final JButton btnAlumno;
    private final JButton btnSalir;

    public interface RolSeleccionadoCallback {
        void onRolSeleccionado(String rol);
    }

    public RolSelectorFrame(RolSeleccionadoCallback callback) {
        super("Sistema de Vinculación - Selección de Usuario");

        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(800, 600));
                                                            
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
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
                g2.setColor(Color.WHITE);
                int ovalSize = Math.min(getWidth(), getHeight()) / 4;
                g2.fillOval(-ovalSize / 3, -ovalSize / 3, ovalSize, ovalSize);
                g2.fillOval(getWidth() - ovalSize * 2 / 3, -ovalSize / 3, ovalSize, ovalSize);
                g2.fillOval(-ovalSize / 3, getHeight() - ovalSize * 2 / 3, ovalSize, ovalSize);
                g2.fillOval(getWidth() - ovalSize * 2 / 3, getHeight() - ovalSize * 2 / 3, ovalSize, ovalSize);
                g2.dispose();
            }
        };
        add(fondo);

        JPanel panelCentral = new JPanel(new GridBagLayout());
        panelCentral.setOpaque(false);
        fondo.add(panelCentral, BorderLayout.CENTER);

        JPanel panelBlanco = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 40));
                g2.fillRoundRect(8, 8, getWidth() - 16, getHeight() - 16, 30, 30);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 16, getHeight() - 16, 30, 30);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panelBlanco.setOpaque(false);
        panelBlanco.setPreferredSize(new Dimension(500, 500)); // Aumentado para el botón extra
        panelBlanco.setLayout(new BorderLayout());

        JPanel contenidoPanel = new JPanel();
        contenidoPanel.setOpaque(false);
        contenidoPanel.setLayout(new BoxLayout(contenidoPanel, BoxLayout.Y_AXIS));
        contenidoPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        panelBlanco.add(contenidoPanel, BorderLayout.CENTER);

        JLabel titulo = new JLabel("Usuarios del Area", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 28));
        titulo.setForeground(new Color(50, 50, 50));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        contenidoPanel.add(titulo);
        contenidoPanel.add(Box.createVerticalStrut(10));

        JLabel subtitulo = new JLabel("Seleccione un usuario para ingresar al catálogo.", SwingConstants.CENTER);
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitulo.setForeground(new Color(100, 100, 100));
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        contenidoPanel.add(subtitulo);
        contenidoPanel.add(Box.createVerticalStrut(30));

        btnAdministrador = crearBotonRol(
                "ADMINISTRADOR",
                "Acceso del administrador",
                new Color(0x2c3e50),
                new Color(0x34495e),
                0xFFFFFFFF
        );
        btnAlumno = crearBotonRol(
                "ALUMNOS/DOCENTES",
                "Acceso para estudiantes/Docentes                                                                               ",
                new Color(0x27ae60),
                new Color(0x2ecc71),
                0xFFFFFFFF
        );
        
        // Botón de salir
        btnSalir = crearBotonSalir(
                "SALIR DEL SISTEMA",
                "Cerrar la aplicación",
                new Color(0xc0392b),
                new Color(0xe74c3c),
                0xFFFFFFFF
        );

        btnAdministrador.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnAlumno.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSalir.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Contenedor de opciones dentro del panel blanco
        JPanel opcionesPanel = new JPanel();
        opcionesPanel.setOpaque(false);
        opcionesPanel.setLayout(new BoxLayout(opcionesPanel, BoxLayout.Y_AXIS));

        opcionesPanel.add(btnAdministrador);
        opcionesPanel.add(Box.createVerticalStrut(20));
        opcionesPanel.add(btnAlumno);
        opcionesPanel.add(Box.createVerticalStrut(20));
        opcionesPanel.add(btnSalir);

        contenidoPanel.add(opcionesPanel);

        panelCentral.add(panelBlanco);

        JLabel piePagina = new JLabel("SISTEMA CATÁLOGO PARA EMPRESAS PROFESIONALES - UARM", SwingConstants.CENTER);
        piePagina.setFont(new Font("Arial", Font.ITALIC, 14));
        piePagina.setForeground(Color.WHITE);
        piePagina.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        fondo.add(piePagina, BorderLayout.SOUTH);

        btnAdministrador.addActionListener(e -> {
            dispose();
            if (callback != null) {
                callback.onRolSeleccionado("Administrador");
            }
        });

        btnAlumno.addActionListener(e -> {
            dispose();
            if (callback != null) {
                callback.onRolSeleccionado("Alumno");
            }
        });
        
        // Acción para el botón de salir
        btnSalir.addActionListener(e -> {
            salirDelSistema();
        });
    }

    private JButton crearBotonRol(String titulo, String descripcion, Color color1, Color color2, int iconColor) {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color c1 = getModel().isPressed() ? color1.darker() : color1;
                Color c2 = getModel().isPressed() ? color2.darker() : color2;
                g2.setPaint(new GradientPaint(0, 0, c1, 0, getHeight(), c2));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setLayout(new BorderLayout(15, 0));
        btn.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        btn.setPreferredSize(new Dimension(350, 90));
        btn.setMaximumSize(new Dimension(350, 90));

        JPanel iconoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawUserIcon(g, getWidth(), getHeight(), new Color(iconColor));
            }
        };
        iconoPanel.setOpaque(false);
        iconoPanel.setPreferredSize(new Dimension(60, 60));

        JPanel textoPanel = new JPanel();
        textoPanel.setOpaque(false);
        textoPanel.setLayout(new BoxLayout(textoPanel, BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDescripcion = new JLabel(descripcion);
        lblDescripcion.setFont(new Font("Arial", Font.PLAIN, 12));
        lblDescripcion.setForeground(new Color(255, 255, 255, 200));
        lblDescripcion.setAlignmentX(Component.LEFT_ALIGNMENT);

        textoPanel.add(lblTitulo);
        textoPanel.add(Box.createVerticalStrut(5));
        textoPanel.add(lblDescripcion);

        btn.add(iconoPanel, BorderLayout.WEST);
        btn.add(textoPanel, BorderLayout.CENTER);

        return btn;
    }
    
    private JButton crearBotonSalir(String titulo, String descripcion, Color color1, Color color2, int iconColor) {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color c1 = getModel().isPressed() ? color1.darker() : color1;
                Color c2 = getModel().isPressed() ? color2.darker() : color2;
                g2.setPaint(new GradientPaint(0, 0, c1, 0, getHeight(), c2));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setLayout(new BorderLayout(15, 0));
        btn.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        btn.setPreferredSize(new Dimension(350, 70));
        btn.setMaximumSize(new Dimension(350, 70));

        JPanel iconoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawExitIcon(g, getWidth(), getHeight(), new Color(iconColor));
            }
        };
        iconoPanel.setOpaque(false);
        iconoPanel.setPreferredSize(new Dimension(50, 50));

        JPanel textoPanel = new JPanel();
        textoPanel.setOpaque(false);
        textoPanel.setLayout(new BoxLayout(textoPanel, BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDescripcion = new JLabel(descripcion);
        lblDescripcion.setFont(new Font("Arial", Font.PLAIN, 12));
        lblDescripcion.setForeground(new Color(255, 255, 255, 200));
        lblDescripcion.setAlignmentX(Component.LEFT_ALIGNMENT);

        textoPanel.add(lblTitulo);
        textoPanel.add(Box.createVerticalStrut(5));
        textoPanel.add(lblDescripcion);

        btn.add(iconoPanel, BorderLayout.WEST);
        btn.add(textoPanel, BorderLayout.CENTER);

        return btn;
    }

    private void drawUserIcon(Graphics g, int width, int height, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);

        int iconSize = Math.min(width, height);
        int margin = (int) (iconSize * 0.1);
        int headSize = (int) (iconSize * 0.4);
        int bodyWidth = (int) (iconSize * 0.8);
        int bodyHeight = (int) (iconSize * 0.4);

        int headX = (width - headSize) / 2;
        int headY = (height - (headSize + bodyHeight)) / 2 + margin;

        g2.fill(new Ellipse2D.Double(headX, headY, headSize, headSize));

        int bodyX = (width - bodyWidth) / 2;
        int bodyY = headY + headSize - (int) (headSize * 0.15);

        g2.fill(new Arc2D.Double(bodyX, bodyY, bodyWidth, bodyHeight, 0, -180, Arc2D.CHORD));

        g2.dispose();
    }
    
    private void drawExitIcon(Graphics g, int width, int height, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int iconSize = Math.min(width, height) - 10;
        int x = (width - iconSize) / 2;
        int y = (height - iconSize) / 2;

        // Dibujar una "X" (icono de salida)
        g2.drawLine(x, y, x + iconSize, y + iconSize);
        g2.drawLine(x + iconSize, y, x, y + iconSize);

        g2.dispose();
    }
    
    private void salirDelSistema() {
        int confirmacion = JOptionPane.showConfirmDialog(
            this,
            "¿Está seguro que desea salir del sistema?",
            "Confirmar salida",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    public JButton getBtnAdministrador() {
        return btnAdministrador;
    }

    public JButton getBtnAlumno() {
        return btnAlumno;
    }
    
    public JButton getBtnSalir() {
        return btnSalir;
    }
}