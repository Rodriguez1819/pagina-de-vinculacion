package Vistas;

import util.Catalogos;
import modelo.dao.CarreraDAO;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdministrarCarrerasFrame extends JFrame {

    private JTable tabla;
    private DefaultTableModel modelo;
    private JButton btnAgregar, btnEditar, btnEliminar, btnRegresar;

    public AdministrarCarrerasFrame() {
        super("Administrar Carreras");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(850, 600);
        setMinimumSize(new Dimension(700, 500));
        setLocationRelativeTo(null);
        initComponents();

        // Cargar datos al abrir
        cargarTablaCarreras();

        // Si la ventana recupera el foco, recargar por si hubo cambios desde otra pantalla
        this.addWindowFocusListener(new java.awt.event.WindowAdapter() {
            @Override public void windowGainedFocus(java.awt.event.WindowEvent e) { cargarTablaCarreras(); }
        });

        // Listeners de botones (funcionalidad integrada)
        btnAgregar.addActionListener(e -> onAgregar());
        btnEditar.addActionListener(e -> onEditar());
        btnEliminar.addActionListener(e -> onEliminar());
        btnRegresar.addActionListener(e -> dispose());
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Panel principal con fondo decorativo
        JPanel panelPrincipal = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(new Color(0x006c4d));
                g2d.fillRect(0, 0, getWidth(), getHeight());

                g2d.setColor(new Color(255, 255, 255, 30));
                g2d.fillOval(-50, -50, 200, 200);
                g2d.fillOval(getWidth() - 150, -50, 200, 200);
                g2d.fillOval(-50, getHeight() - 150, 200, 200);
                g2d.fillOval(getWidth() - 150, getHeight() - 150, 200, 200);

                g2d.setColor(new Color(255, 255, 255, 20));
                g2d.fillOval(getWidth() / 4, 100, 120, 120);
                g2d.fillOval(getWidth() * 3 / 4 - 60, getHeight() - 200, 100, 100);
                g2d.fillOval(100, getHeight() / 2, 80, 80);
                g2d.fillOval(getWidth() - 200, getHeight() / 3, 90, 90);

                g2d.setColor(new Color(255, 255, 255, 15));
                for (int i = 0; i < 15; i++) {
                    int x = (int) (Math.random() * getWidth());
                    int y = (int) (Math.random() * getHeight());
                    int size = 20 + (int) (Math.random() * 40);
                    g2d.fillOval(x, y, size, size);
                }

                g2d.setColor(new Color(255, 255, 255, 25));
                g2d.setStroke(new BasicStroke(2));
                for (int i = 0; i < 8; i++) {
                    int startX = i * 200;
                    g2d.drawLine(startX, 0, startX + 100, getHeight());
                }

                g2d.setColor(new Color(0, 0, 0, 10));
                int[] hexX = {50, 80, 110, 110, 80, 50};
                int[] hexY = {150, 130, 150, 190, 210, 190};
                g2d.fillPolygon(hexX, hexY, 6);

                int[] hexX2 = {getWidth() - 150, getWidth() - 120, getWidth() - 90,
                        getWidth() - 90, getWidth() - 120, getWidth() - 150};
                int[] hexY2 = {getHeight() - 300, getHeight() - 320, getHeight() - 300,
                        getHeight() - 260, getHeight() - 240, getHeight() - 260};
                g2d.fillPolygon(hexX2, hexY2, 6);
            }
        };
        panelPrincipal.setBackground(new Color(0x006c4d));
        setContentPane(panelPrincipal);

        // Panel superior con título
        JLabel lbl = new JLabel("Catálogo de Carreras", SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 32));
        lbl.setForeground(Color.WHITE);
        lbl.setOpaque(false);

        JPanel panelTitulo = new JPanel(new BorderLayout());
        panelTitulo.setBackground(new Color(0x004d39));
        panelTitulo.setBorder(new EmptyBorder(15, 10, 15, 10));
        panelTitulo.setOpaque(false);
        panelTitulo.add(lbl, BorderLayout.CENTER);
        panelPrincipal.add(panelTitulo, BorderLayout.NORTH);

        // Tabla con modelo (sin filas mock; no editable)
        modelo = new DefaultTableModel(new String[]{"ID", "NombreCarrera"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) { return c == 0 ? Integer.class : String.class; }
        };

        tabla = new JTable(modelo);
        tabla.setFillsViewportHeight(true);
        tabla.setRowHeight(28);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabla.setGridColor(new Color(220, 220, 220));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane sc = new JScrollPane(tabla);
        sc.setBorder(new LineBorder(new Color(200, 200, 200), 1));

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(Color.WHITE);
        panelTabla.setBorder(new CompoundBorder(
                new EmptyBorder(15, 15, 15, 15),
                new CompoundBorder(
                        new LineBorder(new Color(180, 180, 180), 1, true),
                        new EmptyBorder(15, 15, 15, 15)
                )
        ));
        panelTabla.add(sc, BorderLayout.CENTER);

        // Panel para los botones dentro del panel blanco
        JPanel panelBotonesEnPanelTabla = new JPanel();
        panelBotonesEnPanelTabla.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 5));
        panelBotonesEnPanelTabla.setOpaque(false);

        // Define los colores de los botones con tonos más oscuros
        Color darkGreen = new Color(27, 137, 72);
        Color darkBlue  = new Color(30, 106, 168);
        Color darkRed   = new Color(178, 49, 44);
        Color darkDelete= new Color(200, 60, 60);

        btnAgregar  = createRoundedButton("Agregar",  darkGreen);
        btnEditar   = createRoundedButton("Editar",   darkBlue);
        btnEliminar = createRoundedButton("Eliminar", darkDelete); // <— nuevo
        btnRegresar = createRoundedButton("Regresar", darkRed);

        panelBotonesEnPanelTabla.add(btnAgregar);
        panelBotonesEnPanelTabla.add(btnEditar);
        panelBotonesEnPanelTabla.add(btnEliminar); // <— nuevo
        panelBotonesEnPanelTabla.add(btnRegresar);

        panelTabla.add(panelBotonesEnPanelTabla, BorderLayout.SOUTH);

        JPanel panelCentro = new JPanel(new BorderLayout());
        panelCentro.setOpaque(false);
        panelCentro.setBorder(new EmptyBorder(15, 15, 15, 15));
        panelCentro.add(panelTabla, BorderLayout.CENTER);
        panelPrincipal.add(panelCentro, BorderLayout.CENTER);
    }

    // ================= LÓGICA =================

    private void cargarTablaCarreras() {
        modelo.setRowCount(0);
        List<CarreraDAO.Item> data = new CarreraDAO().listar();
        for (CarreraDAO.Item it : data) {
            modelo.addRow(new Object[]{ it.id, it.nombre });
        }
    }

    private void onAgregar() {
        String nombre = JOptionPane.showInputDialog(this, "Nuevo nombre de carrera:");
        if (nombre == null) return;
        nombre = nombre.trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre no puede ir vacío.");
            return;
        }
        CarreraDAO dao = new CarreraDAO();
        if (dao.existeNombre(nombre, null)) {
            JOptionPane.showMessageDialog(this, "Ya existe una carrera con ese nombre.");
            return;
        }
        int nuevoId = dao.insertar(nombre);
        if (nuevoId > 0) {
            Catalogos.refreshCache(); // refrescar combos del sistema
            cargarTablaCarreras();
            JOptionPane.showMessageDialog(this, "Carrera agregada.");
        } else {
            JOptionPane.showMessageDialog(this, "No fue posible agregar.");
        }
    }

    private void onEditar() {
        int row = tabla.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una carrera primero.");
            return;
        }
        int modelRow = tabla.convertRowIndexToModel(row);
        int id = (int) modelo.getValueAt(modelRow, 0);
        String actual = String.valueOf(modelo.getValueAt(modelRow, 1));

        String nuevo = JOptionPane.showInputDialog(this, "Editar nombre:", actual);
        if (nuevo == null) return;
        nuevo = nuevo.trim();
        if (nuevo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre no puede ir vacío.");
            return;
        }
        CarreraDAO dao = new CarreraDAO();
        if (dao.existeNombre(nuevo, id)) {
            JOptionPane.showMessageDialog(this, "Ya existe otra carrera con ese nombre.");
            return;
        }
        if (dao.actualizar(id, nuevo)) {
            Catalogos.refreshCache(); // refrescar combos del sistema
            cargarTablaCarreras();
            JOptionPane.showMessageDialog(this, "Carrera actualizada.");
        } else {
            JOptionPane.showMessageDialog(this, "No fue posible actualizar.");
        }
    }

    private void onEliminar() {
        int row = tabla.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una carrera primero.");
            return;
        }
        int modelRow = tabla.convertRowIndexToModel(row);
        int id = (int) modelo.getValueAt(modelRow, 0);
        String nombre = String.valueOf(modelo.getValueAt(modelRow, 1));

        int op = JOptionPane.showConfirmDialog(
                this,
                "¿Eliminar la carrera \"" + nombre + "\"?\n" +
                "Se quitará de las empresas asociadas, pero las empresas NO se borrarán.",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
        );
        if (op != JOptionPane.YES_OPTION) return;

        CarreraDAO dao = new CarreraDAO();
        if (dao.eliminar(id)) {
            Catalogos.refreshCache(); // actualiza todos los combos del sistema
            cargarTablaCarreras();    // refresca la tabla
            JOptionPane.showMessageDialog(this, "Carrera eliminada.");
        } else {
            JOptionPane.showMessageDialog(this, "No fue posible eliminar.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Botón redondeado (igual que tu diseño)
    private JButton createRoundedButton(String text, Color baseColor) {
        JButton btn = new JButton(text) {
            private final int cornerRadius = 25;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isPressed() ? baseColor.darker() : baseColor;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(getText(), textX, textY);
                g2.dispose();
            }

            @Override public Dimension getPreferredSize() { return new Dimension(130, 40); }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ===== Getters por si los necesitas desde fuera =====
    public JTable getTabla() { return tabla; }
    public DefaultTableModel getModelo() { return modelo; }
    public JButton getBtnAgregar() { return btnAgregar; }
    public JButton getBtnEditar() { return btnEditar; }
    public JButton getBtnEliminar() { return btnEliminar; }
    public JButton getBtnRegresar() { return btnRegresar; }
}
