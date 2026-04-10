package ui;

import javax.swing.*;

public final class FlatLafSetup {
    public static void init() {
        try {
            // Look and feel Nimbus (viene con el JDK)
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) { /* Si falla, quedará el L&F por defecto */ }

        // Bordes redondeados suaves
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc"   , 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("ScrollBar.thumbArc", 12);
    }

    private FlatLafSetup() { }  // utilitario, no instanciable
}
