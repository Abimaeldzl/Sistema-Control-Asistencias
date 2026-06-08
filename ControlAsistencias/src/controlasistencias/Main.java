package controlasistencias;

import com.formdev.flatlaf.FlatLightLaf;
import vistas.FrmLogin;
import javax.swing.*;

// admin@itsoeh.edu.mx      1234

public class Main {
    public static void main(String[] args) {
        
        
        try {
            FlatLightLaf.setup();
            UIManager.put("Button.arc",                  8);
            UIManager.put("Component.arc",               8);
            UIManager.put("TextComponent.arc",           6);
            UIManager.put("ScrollBar.thumbArc",          999);
            UIManager.put("ScrollBar.width",             10);
            UIManager.put("TabbedPane.showTabSeparators", true);
        } catch (Exception e) {
            System.err.println("FlatLaf no disponible, usando Look&Feel"
                    + " por defecto.");
        }
        SwingUtilities.invokeLater(() -> new FrmLogin().setVisible(true));
    }
}

