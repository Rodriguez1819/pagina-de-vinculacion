package Vistas;

import Controlador.CatalogoEmpresasControlador;
import Controlador.RealizarSugerenciaControlador;
import main.Main;

import javax.swing.*;
import java.awt.*;

public class MenuPrincipalAlumno extends JFrame {

    private final JButton btnConsultarEmpresas;
    private final JButton btnRealizarSugerencia;
    private final JButton btnCerrarSesion;

    public MenuPrincipalAlumno() {
        super("Menú Principal - Alumno");

        setSize(1000, 700);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        // Permitir maximizar la ventana
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Panel de fondo
        JPanel fondo = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                     RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(
                    0,0, new Color(0x004B3B),
                    0,getHeight(), new Color(0x00b88a)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255,255,255,30));
                g2.fillOval(-50,-50,200,200);
                g2.fillOval(getWidth()-150,-50,200,200);
                g2.fillOval(-100,getHeight()-150,200,200);
                g2.fillOval(getWidth()-100,getHeight()-150,200,200);
                g2.setColor(new Color(255,255,255,20));
                g2.fillOval(150,50,120,120);
                g2.fillOval(getWidth()-270,80,120,120);
                g2.fillOval(80,getHeight()-200,120,120);
                g2.fillOval(getWidth()-200,getHeight()-230,120,120);
                g2.setColor(new Color(255,255,255,15));
                g2.fillOval(300,120,80,80);
                g2.fillOval(getWidth()-380,150,80,80);
                g2.fillOval(200,getHeight()-280,80,80);
                g2.fillOval(getWidth()-280,getHeight()-320,80,80);
                g2.fillOval(50,getHeight()/2,60,60);
                g2.fillOval(getWidth()-110,getHeight()/2-30,60,60);
                g2.dispose();
            }
        };
        setContentPane(fondo);

        // Panel blanco (tarjeta)
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        card.setMaximumSize(new Dimension(600, 500));

        JLabel lblTitulo = new JLabel("Panel del Alumno - Sistema de catálogo para empresas", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(0x007558));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0,0,30,0));

        // Botones con el color actualizado para el primer botón
        btnConsultarEmpresas  = botonGrande("Consultar Empresas",   new Color(0x1F618D)); // Azul oscuro
        btnRealizarSugerencia = botonGrande("Realizar Sugerencia",   new Color(0x009D79));
        btnCerrarSesion       = botonGrande("Cerrar Sesión",          new Color(0xE53E3E));

        card.add(lblTitulo);
        card.add(btnConsultarEmpresas);
        card.add(Box.createVerticalStrut(20));
        card.add(btnRealizarSugerencia);
        card.add(Box.createVerticalStrut(20));
        card.add(btnCerrarSesion);

        fondo.add(card);

        // Listeners
        btnConsultarEmpresas.addActionListener(e -> {
            CatalogoEmpresasFrame vista = new CatalogoEmpresasFrame();
            new CatalogoEmpresasControlador(vista).mostrar();
        });
        btnRealizarSugerencia.addActionListener(e -> {
            RealizarSugerenciaFrame vista = new RealizarSugerenciaFrame(MenuPrincipalAlumno.this);
            new RealizarSugerenciaControlador(vista, MenuPrincipalAlumno.this).mostrar();
        });
        btnCerrarSesion.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(
                        this,
                        "¿Cerrar sesión?",
                        "Confirmar",
                        JOptionPane.YES_NO_OPTION
                    ) == JOptionPane.YES_OPTION
            ) {
                // Cerrar completamente esta ventana y todas sus referencias
                setVisible(false);
                dispose();
                
                // Asegurar que se liberen los recursos
                System.gc();
                
                // Volver al selector de roles
                Main.mostrarSelectorRol();
            }
        });
    }

    private JButton botonGrande(String texto, Color color) {
        JButton b = new JButton(texto) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                     RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0,0,getWidth(),getHeight(),15,15);
                g2.setColor(getForeground());
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth()-fm.stringWidth(getText()))/2;
                int y = (getHeight()+fm.getAscent()-fm.getDescent())/2;
                g2.drawString(getText(),x,y);
                g2.dispose();
            }
        };
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setPreferredSize(new Dimension(400,50));
        b.setMaximumSize(new Dimension(400,50));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial",Font.BOLD,16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setOpaque(false);
        b.addMouseListener(new java.awt.event.MouseAdapter(){
            @Override public void mouseEntered(java.awt.event.MouseEvent e){
                b.setBackground(color.darker());
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e){
                b.setBackground(color);
            }
        });
        return b;
    }
}