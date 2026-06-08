package util;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Sistema de diseño centralizado.
 * Paleta: azul marino corporativo + índigo.
 */
public class Estilos {

    // ── Paleta ─────────────────────────────────────────────────────────────────
    public static final Color COLOR_PRIMARIO      = new Color(15,  23,  42);
    public static final Color COLOR_SECUNDARIO    = new Color(30,  41,  59);
    public static final Color COLOR_ACENTO        = new Color(99, 102, 241);
    public static final Color COLOR_ACENTO_HOVER  = new Color(79,  70, 229);
    public static final Color COLOR_FONDO         = new Color(248, 250, 252);
    public static final Color COLOR_TEXTO_CLARO   = new Color(248, 250, 252);
    public static final Color COLOR_TEXTO_OSCURO  = new Color(15,  23,  42);
    public static final Color COLOR_TEXTO_MUTED   = new Color(100, 116, 139);
    public static final Color COLOR_BORDE         = new Color(226, 232, 240);
    public static final Color COLOR_HOVER_FILA    = new Color(238, 242, 255);
    public static final Color COLOR_SELECCION     = new Color(67,  56, 202);   // índigo sólido — contrasta con texto blanco

    // Estados
    public static final Color COLOR_PENDIENTE  = new Color(251, 191,  36);
    public static final Color COLOR_APROBADO   = new Color( 34, 197,  94);
    public static final Color COLOR_RECHAZADO  = new Color(239,  68,  68);
    public static final Color COLOR_INFO       = new Color( 59, 130, 246);

    // ── Tipografía ─────────────────────────────────────────────────────────────
    public static final Font FUENTE_TITULO     = new Font("Segoe UI", Font.BOLD,  20);
    public static final Font FUENTE_SUBTITULO  = new Font("Segoe UI", Font.BOLD,  14);
    public static final Font FUENTE_CUERPO     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_PEQUEÑA    = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FUENTE_TABLA_HEAD = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font FUENTE_TABLA_BODY = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FUENTE_BOTON      = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font FUENTE_CAMPO      = new Font("Segoe UI", Font.PLAIN, 13);

    // ── Helpers ────────────────────────────────────────────────────────────────

    public static void estiloBtnPrimario(JButton btn) {
        btn.setBackground(COLOR_ACENTO);
        btn.setForeground(COLOR_TEXTO_CLARO);
        btn.setFont(FUENTE_BOTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(COLOR_ACENTO_HOVER); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(COLOR_ACENTO);       }
        });
    }

    public static void estiloBtnPeligro(JButton btn) {
        btn.setBackground(COLOR_RECHAZADO);
        btn.setForeground(Color.WHITE);
        btn.setFont(FUENTE_BOTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
    }

    public static void estiloBtnSecundario(JButton btn) {
        btn.setBackground(Color.WHITE);
        btn.setForeground(COLOR_TEXTO_OSCURO);
        btn.setFont(FUENTE_BOTON);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
    }

    public static void estiloBtnExito(JButton btn) {
        btn.setBackground(COLOR_APROBADO);
        btn.setForeground(Color.WHITE);
        btn.setFont(FUENTE_BOTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
    }

    public static void estiloBtnWarning(JButton btn) {
        btn.setBackground(COLOR_PENDIENTE);
        btn.setForeground(COLOR_TEXTO_OSCURO);
        btn.setFont(FUENTE_BOTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
    }

    public static void aplicarEstiloCampo(JTextField campo) {
        campo.setFont(FUENTE_CAMPO);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDE, 1),
            new EmptyBorder(5, 9, 5, 9)
        ));
        campo.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                campo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_ACENTO, 2),
                    new EmptyBorder(4, 8, 4, 8)));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                campo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDE, 1),
                    new EmptyBorder(5, 9, 5, 9)));
            }
        });
    }

    public static Color colorEstadoPermiso(int idEstado) {
        return switch (idEstado) {
            case 1 -> COLOR_PENDIENTE;
            case 2 -> COLOR_APROBADO;
            case 3 -> COLOR_RECHAZADO;
            default -> COLOR_TEXTO_MUTED;
        };
    }

    public static Color colorEstadoAsistencia(int idEstado) {
        return switch (idEstado) {
            case 1 -> COLOR_APROBADO;   // Presente
            case 2 -> COLOR_PENDIENTE;  // Retardo
            case 3 -> COLOR_RECHAZADO;  // Falta
            case 4 -> COLOR_INFO;       // Justificada
            case 5 -> new Color(148, 163, 184); // Suspensión
            default -> COLOR_TEXTO_MUTED;
        };
    }

    /** Agrega campo con etiqueta a un panel BoxLayout vertical */
    public static void addField(JPanel panel, String label, JComponent comp) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(COLOR_TEXTO_OSCURO);
        lbl.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(4));
        panel.add(comp);
        panel.add(Box.createVerticalStrut(10));
    }
}
