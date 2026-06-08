package vistas;

import AccesoADatos.DAAsistencia;
import AccesoADatos.DAPermiso;
import AccesoADatos.DAUsuario;
import util.Estilos;
import util.Sesion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class FrmDashboard extends JInternalFrame {

    public FrmDashboard() {
        super("Panel Principal", true, true, true, true);
        setSize(860, 580);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(Estilos.COLOR_FONDO);
        root.setBorder(new EmptyBorder(24, 24, 24, 24));

        var u = Sesion.getInstance().getUsuarioActual();
        String fecha = LocalDate.now().format(
            DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy", new Locale("es", "MX")));

        JLabel lblHola = new JLabel("Hola, " + u.getNombre() + " 👋");
        lblHola.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblHola.setForeground(Estilos.COLOR_PRIMARIO);

        JLabel lblFecha = new JLabel(fecha);
        lblFecha.setFont(Estilos.FUENTE_PEQUEÑA);
        lblFecha.setForeground(Estilos.COLOR_TEXTO_MUTED);

        JLabel lblRol = new JLabel("Perfil: " + u.getRolNombre());
        lblRol.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRol.setForeground(Estilos.COLOR_ACENTO);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(lblHola);
        header.add(Box.createVerticalStrut(2));
        header.add(lblFecha);
        header.add(Box.createVerticalStrut(2));
        header.add(lblRol);
        header.add(Box.createVerticalStrut(20));
        root.add(header, BorderLayout.NORTH);

        // Tarjetas de estadísticas
        DAPermiso    daP = new DAPermiso();
        DAAsistencia daA = new DAAsistencia();
        DAUsuario    daU = new DAUsuario();

        JPanel cards = new JPanel(new GridLayout(2, 3, 16, 16));
        cards.setOpaque(false);

        int pendientes  = daP.listarPendientes().size();
        int totalUsers  = daU.listarActivos().size();
        int alumnos     = daU.listarAlumnos().size();

        // Para el usuario actual
        int misAsistencias = daA.contarTotalPorUsuario(u.getIdUsuario());
        int misRetardos    = daA.contarRetardosPorUsuario(u.getIdUsuario());
        int misFaltas      = daA.contarFaltasPorUsuario(u.getIdUsuario());

        cards.add(tarjeta("📅", "Mis Asistencias", String.valueOf(misAsistencias),
            Estilos.COLOR_ACENTO,    "Total registros"));
        cards.add(tarjeta("⏰", "Mis Retardos",    String.valueOf(misRetardos),
            Estilos.COLOR_PENDIENTE, "3 retardos = 1 falta"));
        cards.add(tarjeta("❌", "Mis Faltas",       String.valueOf(misFaltas),
            Estilos.COLOR_RECHAZADO, ">20% = sin derecho a examen"));

        if (Sesion.getInstance().puedeVerTodos()) {
            cards.add(tarjeta("⏳", "Permisos Pendientes", String.valueOf(pendientes),
                Estilos.COLOR_PENDIENTE, "Requieren revisión"));
            cards.add(tarjeta("👥", "Usuarios Activos", String.valueOf(totalUsers),
                Estilos.COLOR_APROBADO,  "En el sistema"));
            cards.add(tarjeta("🎓", "Alumnos", String.valueOf(alumnos),
                Estilos.COLOR_INFO, "Inscritos"));
        } else {
            // Regla 3 retardos = 1 falta
            int retardosEquivalentes = misRetardos / 3;
            int faltasEfectivas      = misFaltas + retardosEquivalentes;
            String aviso = faltasEfectivas > 0
                ? "⚠ " + faltasEfectivas + " falta(s) efectiva(s)"
                : "✓ Sin faltas acumuladas";
            cards.add(tarjeta("📊", "Faltas Efectivas", String.valueOf(faltasEfectivas),
                faltasEfectivas > 0 ? Estilos.COLOR_RECHAZADO : Estilos.COLOR_APROBADO, aviso));

            // Permisos propios
            int misPermisos = daP.listarPorUsuario(u.getIdUsuario()).size();
            cards.add(tarjeta("📋", "Mis Permisos", String.valueOf(misPermisos),
                Estilos.COLOR_INFO, "Solicitados"));
        }

        root.add(cards, BorderLayout.CENTER);

        // Panel inferior: condición académica para alumnos
        if (Sesion.getInstance().isAlumno()) {
            root.add(crearPanelCondicion(misFaltas, misRetardos), BorderLayout.SOUTH);
        }

        setContentPane(root);
    }

    private JPanel tarjeta(String icono, String titulo, String valor, Color color, String subtitulo) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                // borde izquierdo de color
                g2.setColor(color);
                g2.fill(new RoundRectangle2D.Double(0, 0, 6, getHeight(), 6, 6));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(18, 20, 18, 16));

        JLabel lblIcono = new JLabel(icono);
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblValor.setForeground(color);

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(Estilos.FUENTE_SUBTITULO);
        lblTitulo.setForeground(Estilos.COLOR_PRIMARIO);

        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setFont(Estilos.FUENTE_PEQUEÑA);
        lblSub.setForeground(Estilos.COLOR_TEXTO_MUTED);

        card.add(lblIcono);
        card.add(Box.createVerticalStrut(6));
        card.add(lblValor);
        card.add(Box.createVerticalStrut(2));
        card.add(lblTitulo);
        card.add(Box.createVerticalStrut(2));
        card.add(lblSub);
        return card;
    }

    private JPanel crearPanelCondicion(int faltas, int retardos) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Estilos.COLOR_BORDE),
            new EmptyBorder(8, 16, 8, 16)));

        int retEquiv = retardos / 3;
        int total    = faltas + retEquiv;

        JLabel titulo = new JLabel("📊 Condición Académica:  ");
        titulo.setFont(Estilos.FUENTE_SUBTITULO);
        titulo.setForeground(Estilos.COLOR_PRIMARIO);

        String msg;
        Color  col;
        if (total == 0) {
            msg = "✅ Sin incidencias — Derecho a examen garantizado";
            col = Estilos.COLOR_APROBADO;
        } else if (retardos >= 3 && retardos < 6) {
            msg = "⚠ " + retardos + " retardos acumulados (" + retEquiv + " falta equivalente)";
            col = Estilos.COLOR_PENDIENTE;
        } else if (total > 0) {
            msg = "⚠ " + total + " falta(s) efectiva(s). Más del 20% puede implicar SIN DERECHO A EXAMEN";
            col = Estilos.COLOR_RECHAZADO;
        } else {
            msg = "✅ Condición normal";
            col = Estilos.COLOR_APROBADO;
        }

        JLabel lblMsg = new JLabel(msg);
        lblMsg.setFont(Estilos.FUENTE_CUERPO);
        lblMsg.setForeground(col);

        p.add(titulo);
        p.add(lblMsg);
        return p;
    }
}
