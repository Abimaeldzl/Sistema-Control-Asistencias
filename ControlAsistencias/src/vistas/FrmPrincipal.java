package vistas;

import util.Estilos;
import util.Sesion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * Ventana principal MDI con sidebar de navegación.
 * El menú se adapta según el rol del usuario autenticado.
 */
public class FrmPrincipal extends JFrame {

    private JDesktopPane desktop;

    public FrmPrincipal() {
        initComponents();
        setExtendedState(MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        SwingUtilities.invokeLater(() -> abrirInterno(new FrmDashboard()));
    }

    private void initComponents() {
        setTitle("Sistema de Control de Asistencias y Permisos");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Estilos.COLOR_FONDO);
        setContentPane(root);

        root.add(crearSidebar(), BorderLayout.WEST);

        desktop = new JDesktopPane();
        desktop.setBackground(new Color(241, 245, 249));

        JPanel area = new JPanel(new BorderLayout());
        area.add(crearTopBar(), BorderLayout.NORTH);
        area.add(desktop,       BorderLayout.CENTER);
        root.add(area, BorderLayout.CENTER);
    }

    // ── TopBar ─────────────────────────────────────────────────────────────────

    private JPanel crearTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Estilos.COLOR_BORDE),
            new EmptyBorder(10, 20, 10, 20)
        ));
        bar.setPreferredSize(new Dimension(0, 56));

        JLabel titulo = new JLabel("Sistema de Control de Asistencias y Permisos Educativos");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titulo.setForeground(Estilos.COLOR_PRIMARIO);
        bar.add(titulo, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);

        var u = Sesion.getInstance().getUsuarioActual();

        JLabel avatar = new JLabel(u.getNombre().substring(0, 1).toUpperCase());
        avatar.setPreferredSize(new Dimension(36, 36));
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        avatar.setForeground(Color.WHITE);
        avatar.setBackground(Estilos.COLOR_ACENTO);
        avatar.setOpaque(true);

        JPanel infoUser = new JPanel();
        infoUser.setOpaque(false);
        infoUser.setLayout(new BoxLayout(infoUser, BoxLayout.Y_AXIS));
        JLabel lblNombre = new JLabel(u.getNombreCompleto());
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblNombre.setForeground(Estilos.COLOR_PRIMARIO);
        JLabel lblRol = new JLabel(u.getRolNombre());
        lblRol.setFont(Estilos.FUENTE_PEQUEÑA);
        lblRol.setForeground(Estilos.COLOR_TEXTO_MUTED);
        infoUser.add(lblNombre);
        infoUser.add(lblRol);

        JButton btnCerrar = new JButton("Cerrar Sesión");
        Estilos.estiloBtnSecundario(btnCerrar);
        btnCerrar.setFont(Estilos.FUENTE_PEQUEÑA);
        btnCerrar.addActionListener(e -> cerrarSesion());

        right.add(avatar);
        right.add(infoUser);
        right.add(btnCerrar);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── Sidebar ────────────────────────────────────────────────────────────────

    private JPanel crearSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Estilos.COLOR_PRIMARIO);
        side.setPreferredSize(new Dimension(230, 0));

        JPanel logoPanel = new JPanel();
        logoPanel.setOpaque(false);
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setBorder(new EmptyBorder(24, 16, 24, 16));
        logoPanel.setMaximumSize(new Dimension(230, 110));

        JLabel iconoApp = new JLabel("🏫");
        iconoApp.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        iconoApp.setAlignmentX(CENTER_ALIGNMENT);

        JLabel tituloApp = new JLabel("Control Educativo");
        tituloApp.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tituloApp.setForeground(Color.WHITE);
        tituloApp.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subApp = new JLabel("Asistencias y Permisos");
        subApp.setFont(Estilos.FUENTE_PEQUEÑA);
        subApp.setForeground(new Color(148, 163, 184));
        subApp.setAlignmentX(CENTER_ALIGNMENT);

        logoPanel.add(iconoApp);
        logoPanel.add(Box.createVerticalStrut(4));
        logoPanel.add(tituloApp);
        logoPanel.add(subApp);
        side.add(logoPanel);
        side.add(separador());

        var sesion = Sesion.getInstance();

        side.add(seccion("PRINCIPAL"));
        side.add(btnMenu("🏠", "Panel Principal", () -> abrirInterno(new FrmDashboard())));

        side.add(Box.createVerticalStrut(4));
        side.add(seccion("ASISTENCIAS"));
        side.add(btnMenu("📅", "Registro Asistencias", () -> abrirInterno(new FrmAsistencias())));

        if (sesion.isAlumno()) {
            side.add(btnMenu("📚", "Mis Asignaturas", () -> abrirInterno(new FrmCargaHoraria())));
        }

        side.add(Box.createVerticalStrut(4));
        side.add(seccion("PERMISOS"));
        side.add(btnMenu("📋", "Permisos y Licencias", () -> abrirInterno(new FrmPermiso())));


        if (sesion.puedeVerTodos()) {
            side.add(Box.createVerticalStrut(4));
            side.add(seccion("ADMINISTRACIÓN"));
            side.add(btnMenu("👥", "Usuarios",    () -> abrirInterno(new FrmUsuarios())));
            side.add(btnMenu("📚", "Asignaturas", () -> abrirInterno(new FrmCargaHoraria())));
        }

        side.add(Box.createVerticalGlue());
        side.add(separador());

        JLabel ver = new JLabel("v2.0 — Institución Educativa", SwingConstants.CENTER);
        ver.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        ver.setForeground(new Color(71, 85, 105));
        ver.setAlignmentX(CENTER_ALIGNMENT);
        ver.setBorder(new EmptyBorder(8, 0, 12, 0));
        side.add(ver);

        return side;
    }

    private JPanel separador() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(230, 1));
        p.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)));
        return p;
    }

    private JLabel seccion(String texto) {
        JLabel lbl = new JLabel("  " + texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(new Color(100, 116, 139));
        lbl.setBorder(new EmptyBorder(12, 16, 4, 0));
        lbl.setMaximumSize(new Dimension(230, 30));
        return lbl;
    }

    private JButton btnMenu(String icono, String texto, Runnable accion) {
        JButton btn = new JButton(icono + "  " + texto);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(new Color(203, 213, 225));
        btn.setBackground(Estilos.COLOR_PRIMARIO);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(11, 20, 11, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(230, 44));
        btn.addActionListener(e -> accion.run());
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(Estilos.COLOR_SECUNDARIO);
                btn.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(Estilos.COLOR_PRIMARIO);
                btn.setForeground(new Color(203, 213, 225));
            }
        });
        return btn;
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    public void abrirInterno(JInternalFrame frm) {
        for (JInternalFrame f : desktop.getAllFrames()) {
            if (f.getClass().equals(frm.getClass())) {
                try { f.setSelected(true); f.setIcon(false); } catch (Exception ignored) { }
                return;
            }
        }
        desktop.add(frm);
        frm.setVisible(true);
        int offset = (desktop.getAllFrames().length - 1) * 24;
        frm.setLocation(offset % 180, offset % 90);
        try { frm.setSelected(true); } catch (Exception ignored) { }
    }

    private void cerrarSesion() {
        int op = JOptionPane.showConfirmDialog(this,
            "¿Estás seguro de que deseas cerrar sesión?",
            "Cerrar Sesión", JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            Sesion.getInstance().cerrarSesion();
            dispose();
            SwingUtilities.invokeLater(() -> new FrmLogin().setVisible(true));
        }
    }
}
