package Vistas;

import ui.*;
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
public class MainWindow extends JFrame {
    private final CardLayout cards    = new CardLayout();
    private final JPanel     cardPane = new JPanel(cards);
    private final HashMap<String, JComponent> pantallas = new HashMap<>();
    public MainWindow() {
        FlatLafSetup.init();                    
        setTitle("Sistema Vinculación – UTRNG");    
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        // Maximiza la ventana principal al inicio
        setExtendedState(JFrame.MAXIMIZED_BOTH); 
        
        // --- CAMBIO CLAVE AQUÍ: Establece un tamaño mínimo para la ventana ---
        // Esto asegura que, al restaurar o redimensionar, la ventana no se haga más pequeña que este tamaño.
        setMinimumSize(new Dimension(1024, 768)); // Puedes ajustar estos valores según tu preferencia
        
        setLayout(new BorderLayout());

        // add(buildSidebar(), BorderLayout.WEST); // Comentado en tu código original
        add(cardPane,         BorderLayout.CENTER);

        addCard("login"    , cont(new LoginFrame()));
        addCard("alumno"  , cont(new MenuPrincipalAlumno()));
        addCard("encargada", new MenuPrincipalEncargada());    // JPanel directo

        mostrar("login");
    }
    private JComponent cont(JFrame f){ return (JComponent) f.getContentPane(); }

    private GradientSidebar buildSidebar() {
        GradientSidebar bar = new GradientSidebar();
        bar.setPreferredSize(new Dimension(200, getHeight()));
        bar.setLayout(new GridLayout(0,1,0,10));
        return bar;
    }
    private void addCard(String key, JComponent comp){
        cardPane.add(comp, key);
        pantallas.put(key, comp);
    }
    public void mostrar(String key){ cards.show(cardPane, key); }
    private static String cap(String s){ return s.substring(0,1).toUpperCase()+s.substring(1); }
    }
