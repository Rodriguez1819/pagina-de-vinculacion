package Vistas;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class ValidarSugerenciasFrame extends JFrame {

    private JTable tablaSugerencias;
    private JButton btnAprobar;
    private JButton btnDesaprobar;
    private JButton btnVerDetalle;
    private JButton btnRegresar;

    private JFrame parentFrame;

    public ValidarSugerenciasFrame(JFrame parentFrame) {
        super("Validar Sugerencias de Empresa");
        this.parentFrame = parentFrame;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (ValidarSugerenciasFrame.this.parentFrame != null) {
                    ValidarSugerenciasFrame.this.parentFrame.setVisible(true);
                }
            }
        });

        setSize(940, 540);
        setMinimumSize(new Dimension(750, 450));
        setLocationRelativeTo(null);
        setResizable(true);
        initComponents();
    }

    public ValidarSugerenciasFrame() {
        this(null);
    }

    private void initComponents() {
        JPanel fondo = new FondoDecoradoPanel();
        fondo.setLayout(new GridBagLayout());
        fondo.setBackground(new Color(0x006c4d));
        setContentPane(fondo);

        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(Color.WHITE);
        panelPrincipal.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x006c4d), 2, true),
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));

        JLabel titulo = new JLabel("VALIDAR EMPRESAS", SwingConstants.CENTER);
        titulo.setForeground(new Color(0x006c4d));
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panelPrincipal.add(titulo, BorderLayout.NORTH);

        String[] columnas = {"ID", "Empresa", "Fecha de Registro", "Estado"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tablaSugerencias = new JTable(modelo);
        tablaSugerencias.setRowHeight(28);
        tablaSugerencias.setSelectionBackground(new Color(0x006c4d));
        tablaSugerencias.setSelectionForeground(Color.WHITE);
        tablaSugerencias.setGridColor(Color.LIGHT_GRAY);
        tablaSugerencias.setShowGrid(true);

        JTableHeader header = tablaSugerencias.getTableHeader();
        header.setBackground(Color.WHITE);
        header.setForeground(new Color(0x006c4d));
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane scroll = new JScrollPane(tablaSugerencias);
        scroll.getViewport().setBackground(Color.WHITE);
        panelPrincipal.add(scroll, BorderLayout.CENTER);

        JPanel botonesPanel = new JPanel();
        botonesPanel.setBackground(Color.WHITE);
        botonesPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        btnVerDetalle = crearBoton("Ver Detalle", new Color(0x0056b3));  // azul oscuro
        btnAprobar = crearBoton("Aprobar", new Color(0x1e7e34));          // verde oscuro
        btnDesaprobar = crearBoton("Desaprobar", new Color(0xa71d2a));    // rojo oscuro
        btnRegresar = crearBoton("Regresar", new Color(0x495057));        // gris oscuro

        botonesPanel.add(btnVerDetalle);
        botonesPanel.add(Box.createHorizontalStrut(10));
        botonesPanel.add(btnAprobar);
        botonesPanel.add(Box.createHorizontalStrut(10));
        botonesPanel.add(btnDesaprobar);
        botonesPanel.add(Box.createHorizontalStrut(10));
        botonesPanel.add(btnRegresar);

        panelPrincipal.add(botonesPanel, BorderLayout.SOUTH);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(60, 60, 60, 60);
        fondo.add(panelPrincipal, gbc);
    }

    private JButton crearBoton(String texto, Color colorFondo) {
        JButton b = new JButton(texto);
        b.setPreferredSize(new Dimension(130, 40));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setUI(new RoundedButtonUI(colorFondo));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            Color originalColor = colorFondo;
            Color hoverColor = colorFondo.darker();

            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                b.setUI(new RoundedButtonUI(hoverColor));
                b.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                b.setUI(new RoundedButtonUI(originalColor));
                b.repaint();
            }
        });
        return b;
    }

    // Clase para botón redondeado con color personalizado
    private static class RoundedButtonUI extends BasicButtonUI {
        private final Color backgroundColor;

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
            return new Dimension(130, 40);
        }
    }

    class FondoDecoradoPanel extends JPanel {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(255, 255, 255, 40));
            g2.fillOval(20, 20, 120, 120);
            g2.setColor(new Color(255, 255, 255, 50));
            g2.fillOval(getWidth() - 100, getHeight() - 100, 80, 80);
            g2.setColor(new Color(255, 255, 255, 30));
            g2.fillOval(50, getHeight() / 2 - 30, 60, 60);
            g2.dispose();
        }
    }

    public JTable getTablaSugerencias() { return tablaSugerencias; }
    public JButton getBtnAprobar() { return btnAprobar; }
    public JButton getBtnDesaprobar() { return btnDesaprobar; }
    public JButton getBtnVerDetalle() { return btnVerDetalle; }
    public JButton getBtnRegresar() { return btnRegresar; }
}
