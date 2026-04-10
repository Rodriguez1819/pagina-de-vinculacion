package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ModernButton extends JButton {
    private Color colTop = new Color(0x0abf89);     // Verde claro por defecto
    private Color colBottom = new Color(0x008c65);  // Verde medio por defecto
    private Color colHover;                         // Hover calculado
    private boolean hovered = false;
    private boolean pressed = false;               
    
    public ModernButton(String text) {
        super(text);
        initButton();
        calculateHoverColor();
        addMouseListeners();
    }
    
    private void initButton() {
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        
        setFont(getFont().deriveFont(Font.BOLD, 14f));
    }
    
    private void addMouseListeners() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                pressed = false;  // Reset pressed when leaving
                repaint();
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                repaint();
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }
    
    @Override
    public void setBackground(Color bg) {
        super.setBackground(bg);
        if (bg != null) {
            colBottom = bg;
            colTop = brighten(bg, 0.2f);
            calculateHoverColor();
            repaint();
        }
    }
    
    private void calculateHoverColor() {
        colHover = brighten(colTop, 0.15f);
    }
    
    private Color brighten(Color color, float factor) {
        int r = Math.min(255, (int)(color.getRed() * (1 + factor)));
        int g = Math.min(255, (int)(color.getGreen() * (1 + factor)));
        int b = Math.min(255, (int)(color.getBlue() * (1 + factor)));
        return new Color(r, g, b);
    }
    
    private Color darken(Color color, float factor) {
        int r = Math.max(0, (int)(color.getRed() * (1 - factor)));
        int g = Math.max(0, (int)(color.getGreen() * (1 - factor)));
        int b = Math.max(0, (int)(color.getBlue() * (1 - factor)));
        return new Color(r, g, b);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        
        Color top, bottom;
        if (pressed) {
            top = darken(colBottom, 0.1f);
            bottom = darken(colBottom, 0.2f);
        } else if (hovered) {
            top = colHover;
            bottom = colHover.darker();
        } else {
            top = colTop;
            bottom = colBottom;
        }
        
       
        if (!pressed) {
            g2.setColor(new Color(0, 0, 0, 30));
            g2.fillRoundRect(2, 2, getWidth()-2, getHeight()-2, 25, 25);
        }
        
        g2.setPaint(new GradientPaint(0, 0, top, 0, getHeight(), bottom));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
        
        
        FontMetrics fm = g2.getFontMetrics();
        int tx = (getWidth() - fm.stringWidth(getText())) / 2;
        int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        
       
        if (pressed) {
            tx += 1;
            ty += 1;
        }
        
        g2.setColor(getForeground());
        g2.drawString(getText(), tx, ty);
        g2.dispose();
    }
    
    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
       
        return new Dimension(Math.max(d.width + 20, 120), Math.max(d.height + 10, 40));
    }
}
