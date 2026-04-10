package Vistas;

import Controlador.GestionEmpresasControlador;
import Controlador.LoginControlador;
import Controlador.ValidarSugerenciasControlador;
import Controlador.RegistrarEmpresaControlador;
import Controlador.RecuperarPasswordControlador;
import ui.ModernButton;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

public class MenuPrincipalEncargada extends JPanel {

    private final ModernButton btnValidarSugerencias;
    private final ModernButton btnRegistrarEmpresa;
    private final ModernButton btnAdministrarCarreras;
    private final ModernButton btnGestionEmpresas;
    private final ModernButton btnCambiarPassword;
    private final ModernButton btnCambiarPreguntas; // NUEVO BOTÓN
    private final ModernButton btnCerrarSesion;

    // Colores de la paleta
    private static final Color GREEN            = new Color(0x006c4d);
    private static final Color LIGHT_GREEN      = new Color(0x008c65);

    // Verde del botón “Registrar Empresa” (usado para todos los demás)
    private static final Color DARK_GREEN_BUTTON = new Color(0x1F8158);
    // Único botón que queda gris (Cambiar Contraseña)
    private static final Color GRAY_BUTTON       = new Color(0x5E6B7A);

    public MenuPrincipalEncargada() {
        setBackground(GREEN);
        setLayout(new GridBagLayout());

        // -------- Panel blanco central --------
        JPanel panelBlanco = new JPanel();
        panelBlanco.setBackground(Color.WHITE);
        panelBlanco.setLayout(new BoxLayout(panelBlanco, BoxLayout.Y_AXIS));
        panelBlanco.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GREEN, 3),
                BorderFactory.createEmptyBorder(40, 60, 40, 60)
        ));

        // Título
        JLabel titulo = new JLabel("Panel Administrativo - Sistema de catálogo para empresas", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setForeground(GREEN);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelBlanco.add(titulo);
        panelBlanco.add(Box.createVerticalStrut(40));

        // ==== Botones (todos verdes excepto Cambiar Contraseña) ====
        btnValidarSugerencias   = boton("Validar Sugerencias",                DARK_GREEN_BUTTON);
        btnRegistrarEmpresa     = boton("Registrar Empresa",                  DARK_GREEN_BUTTON);
        btnAdministrarCarreras  = boton("Administrar Carreras",               DARK_GREEN_BUTTON);
        btnGestionEmpresas      = boton("Gestionar Empresas",                 DARK_GREEN_BUTTON);
        btnCambiarPassword      = boton("Cambiar Contraseña",                 GRAY_BUTTON);       // ÚNICO gris
        btnCambiarPreguntas     = boton("Cambiar Preguntas de Seguridad",     DARK_GREEN_BUTTON);
        btnCerrarSesion         = boton("Cerrar Sesión",                      DARK_GREEN_BUTTON);

        panelBlanco.add(btnValidarSugerencias);
        panelBlanco.add(Box.createVerticalStrut(20));
        panelBlanco.add(btnRegistrarEmpresa);
        panelBlanco.add(Box.createVerticalStrut(20));
        panelBlanco.add(btnAdministrarCarreras);
        panelBlanco.add(Box.createVerticalStrut(20));
        panelBlanco.add(btnGestionEmpresas);
        panelBlanco.add(Box.createVerticalStrut(20));
        panelBlanco.add(btnCambiarPassword);
        panelBlanco.add(Box.createVerticalStrut(20));
        panelBlanco.add(btnCambiarPreguntas);
        panelBlanco.add(Box.createVerticalStrut(30));
        panelBlanco.add(btnCerrarSesion);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx  = 0;
        gbc.gridy  = 0;
        gbc.insets = new Insets(50, 50, 50, 50);
        gbc.anchor = GridBagConstraints.CENTER;
        add(panelBlanco, gbc);

        // -------- Listeners --------
        btnValidarSugerencias.addActionListener(e -> {
            ValidarSugerenciasFrame v = new ValidarSugerenciasFrame();
            new ValidarSugerenciasControlador(v);
            maximizar(v);
            v.setVisible(true);
        });

        btnRegistrarEmpresa.addActionListener(e -> {
            RegistrarEmpresaFrame f = new RegistrarEmpresaFrame();
            new RegistrarEmpresaControlador(f);
            maximizar(f);
            f.setVisible(true);
        });

        btnAdministrarCarreras.addActionListener(e -> {
            AdministrarCarrerasFrame f = new AdministrarCarrerasFrame();
            // Si luego agregas controlador, instáncialo aquí.
            maximizar(f);
            f.setVisible(true);
        });

        btnGestionEmpresas.addActionListener(e -> {
            GestionEmpresasFrame f = new GestionEmpresasFrame();
            // El constructor del controlador ya carga la tabla (buscar()).
            new GestionEmpresasControlador(f);
            maximizar(f);
            f.setVisible(true);
        });

        // Listener para el botón de Cambiar Contraseña (gris)
        btnCambiarPassword.addActionListener(e -> {
            RecuperarPasswordVista recuperarVista = new RecuperarPasswordVista(true, null); // true = desde encargada
            recuperarVista.setVisible(true);

            // Ocultar (no cerrar) la ventana actual
            Window top = SwingUtilities.getWindowAncestor(this);
            if (top != null) top.setVisible(false);
        });

        // NUEVO LISTENER para el botón de Cambiar Preguntas de Seguridad
        btnCambiarPreguntas.addActionListener(e -> {
            CambiarPreguntasSeguridadFrame cambiarPreguntasFrame = new CambiarPreguntasSeguridadFrame();
            maximizar(cambiarPreguntasFrame);
            cambiarPreguntasFrame.setVisible(true);

            // Ocultar (no cerrar) la ventana actual
            Window top = SwingUtilities.getWindowAncestor(this);
            if (top != null) top.setVisible(false);
        });

        btnCerrarSesion.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(
                    this,
                    "¿Deseas cerrar sesión?",
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION
            ) == JOptionPane.YES_OPTION) {

                // Cerrar la ventana que contiene este panel (si existe)
                Window top = SwingUtilities.getWindowAncestor(this);
                if (top != null) top.dispose();

                // Volver al login
                LoginFrame login = new LoginFrame();
                LoginControlador ctrl = new LoginControlador(login);
                ctrl.iniciar();
            }
        });
    }

    // ---------- Pintado decorativo del fondo del panel ----------
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, GREEN, w, h, LIGHT_GREEN));
        g2.fillRect(0, 0, w, h);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));
        g2.setColor(Color.WHITE);
        g2.fillOval(-100, -100, 300, 300);
        g2.fillOval(w - 200, h - 200, 300, 300);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f));
        g2.fillOval(w - 150, -50, 200, 200);
        g2.fillOval(-50, h - 150, 200, 200);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f));
        g2.setStroke(new BasicStroke(3f));
        Path2D.Double curva1 = new Path2D.Double();
        curva1.moveTo(0, h / 4.0);
        curva1.curveTo(w / 4.0, h / 4.0 - 50, 3 * w / 4.0, h / 4.0 + 30, w, h / 4.0 - 20);
        g2.draw(curva1);

        Path2D.Double curva2 = new Path2D.Double();
        curva2.moveTo(0, 3 * h / 4.0 + 20);
        curva2.curveTo(w / 4.0, 3 * h / 4.0 + 60, 3 * w / 4.0, 3 * h / 4.0 - 10, w, 3 * h / 4.0 + 40);
        g2.draw(curva2);

        g2.dispose();
    }

    // ---------- Helpers ----------
    private ModernButton boton(String txt, Color base) {
        ModernButton b = new ModernButton(txt);
        b.setMaximumSize(new Dimension(400, 50));
        b.setPreferredSize(new Dimension(400, 50));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setBackground(base);
        return b;
    }

    private void maximizar(JFrame f) {
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setLocationRelativeTo(null);
    }
}
