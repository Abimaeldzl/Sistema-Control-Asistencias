package vistas;

import AccesoADatos.DAUsuario;
import modelo.Usuario;
import util.Estilos;
import util.Sesion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class FrmLogin extends JFrame {

    private JTextField     txtCorreo;
    private JPasswordField txtContrasena;
    private JButton        btnEntrar;
    private JLabel         lblError;
    private JCheckBox      chkMostrar;

    public FrmLogin() {
        ImageIcon icon = new ImageIcon(getClass().getResource("/img/estudio.png"));
    setIconImage(icon.getImage());
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Sistema de Control de Asistencias y Permisos");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setUndecorated(true);
        setSize(480, 560);
        setBackground(new Color(0, 0, 0, 0));

        JPanel fondo = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                    0, 0, Estilos.COLOR_PRIMARIO,
                    getWidth(), getHeight(), new Color(30, 27, 75)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        fondo.setLayout(new GridBagLayout());
        setContentPane(fondo);

        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 248));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(390, 470));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(44, 44, 44, 44));

        JLabel icono = new JLabel("🏫", SwingConstants.CENTER);
        icono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        icono.setAlignmentX(CENTER_ALIGNMENT);

        JLabel titulo = new JLabel("Sistema Educativo", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(Estilos.COLOR_PRIMARIO);
        titulo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("Control de Asistencias y Permisos", SwingConstants.CENTER);
        subtitulo.setFont(Estilos.FUENTE_PEQUEÑA);
        subtitulo.setForeground(Estilos.COLOR_TEXTO_MUTED);
        subtitulo.setAlignmentX(CENTER_ALIGNMENT);

        txtCorreo     = new JTextField();
        txtContrasena = new JPasswordField();
        Estilos.aplicarEstiloCampo(txtCorreo);
        Estilos.aplicarEstiloCampo(txtContrasena);

        chkMostrar = new JCheckBox("Mostrar contraseña");
        chkMostrar.setFont(Estilos.FUENTE_PEQUEÑA);
        chkMostrar.setForeground(Estilos.COLOR_TEXTO_MUTED);
        chkMostrar.setOpaque(false);
        chkMostrar.setAlignmentX(LEFT_ALIGNMENT);
        chkMostrar.addActionListener(e ->
            txtContrasena.setEchoChar(chkMostrar.isSelected() ? '\0' : '•'));

        lblError = new JLabel(" ");
        lblError.setFont(Estilos.FUENTE_PEQUEÑA);
        lblError.setForeground(Estilos.COLOR_RECHAZADO);
        lblError.setAlignmentX(CENTER_ALIGNMENT);

        btnEntrar = new JButton("Iniciar Sesión");
        btnEntrar.setAlignmentX(CENTER_ALIGNMENT);
        btnEntrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        Estilos.estiloBtnPrimario(btnEntrar);
        btnEntrar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnEntrar.addActionListener(e -> autenticar());

        txtContrasena.addActionListener(e -> autenticar());
        txtCorreo.addActionListener(e -> txtContrasena.requestFocus());

        JLabel lblInst = new JLabel("Institución Educativa — Sistema Integral", SwingConstants.CENTER);
        lblInst.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblInst.setForeground(Estilos.COLOR_TEXTO_MUTED);
        lblInst.setAlignmentX(CENTER_ALIGNMENT);

        card.add(icono);
        card.add(Box.createVerticalStrut(6));
        card.add(titulo);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitulo);
        card.add(Box.createVerticalStrut(28));
        addLabel(card, "Correo electrónico");
        card.add(Box.createVerticalStrut(4));
        card.add(txtCorreo);
        card.add(Box.createVerticalStrut(14));
        addLabel(card, "Contraseña");
        card.add(Box.createVerticalStrut(4));
        card.add(txtContrasena);
        card.add(Box.createVerticalStrut(6));
        card.add(chkMostrar);
        card.add(Box.createVerticalStrut(8));
        card.add(lblError);
        card.add(Box.createVerticalStrut(16));
        card.add(btnEntrar);
        card.add(Box.createVerticalGlue());
        card.add(lblInst);

        fondo.add(card);

        addMouseMotionListener(new MouseMotionAdapter() {
            int px, py;
            public void mouseDragged(MouseEvent e) {
                setLocation(getX() + e.getX() - px, getY() + e.getY() - py);
            }
            public void mouseMoved(MouseEvent e) { px = e.getX(); py = e.getY(); }
        });

        getRootPane().registerKeyboardAction(
            e -> System.exit(0),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private void addLabel(JPanel p, String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(Estilos.COLOR_TEXTO_OSCURO);
        l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l);
    }

    private void autenticar() {
        String correo = txtCorreo.getText().trim();
        String pass   = new String(txtContrasena.getPassword());

        if (correo.isEmpty() || pass.isEmpty()) {
            lblError.setText("⚠ Completa todos los campos.");
            return;
        }

        Usuario u = new DAUsuario().login(correo, pass);
        if (u != null) {
            Sesion.getInstance().setUsuarioActual(u);
            dispose();
            SwingUtilities.invokeLater(() -> new FrmPrincipal().setVisible(true));
        } else {
            lblError.setText("✗ Correo o contraseña incorrectos.");
            txtContrasena.setText("");
            sacudirVentana();
        }
    }

    private void sacudirVentana() {
        final int[] pos = {getX()};
        final int[] cnt = {0};
        Timer t = new Timer(30, null);
        t.addActionListener(e -> {
            cnt[0]++;
            setLocation(pos[0] + (cnt[0] % 2 == 0 ? -6 : 6), getY());
            if (cnt[0] >= 8) { setLocation(pos[0], getY()); t.stop(); }
        });
        t.start();
    }
}
