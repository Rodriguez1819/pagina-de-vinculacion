package ui;

import javax.swing.*;
import java.awt.*;

public class GradientSidebar extends JPanel {
    private final Color top = new Color(0x002e24);     // verde oscuro
    private final Color bottom = new Color(0x008c65);  // verde claro

    @Override 
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        
        g2.setPaint(new GradientPaint(0, 0, top, 0, getHeight(), bottom));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}