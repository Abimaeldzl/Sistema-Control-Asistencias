package vistas;

import AccesoADatos.DAPermiso;
import AccesoADatos.DAUsuario;
import modelo.Permiso;
import modelo.Usuario;
import util.Estilos;
import util.Sesion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * CRUD de permisos y licencias.
 *
 * estado INT: 0 = Rechazado, 1 = Autorizado, 2 = Pendiente
 * tipo: String libre con opciones predefinidas
 */
public class FrmPermisos extends JInternalFrame {

    private static final String[] TIPOS_PERMISO = {
        "Médico", "Personal", "Urgente", "Comisión",
        "Trámite Escolar", "Licencia de Tiempo", "Otro"
    };
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final DAPermiso daoP = new DAPermiso();
    private final DAUsuario daoU = new DAUsuario();

    private JTable             tabla;
    private DefaultTableModel  modelo;

    // Formulario
    private JSpinner           spnFecha, spnFechaFin;
    private JComboBox<String>  cmbTipo;
    private JComboBox<Object>  cmbUsuario;
    private JLabel             lblEstado;
    private JButton            btnGuardar, btnAprobar, btnRechazar, btnEliminar;

    private int idSeleccionado = -1;

    public FrmPermisos() {
        super("Gestión de Permisos y Licencias", true, true, true, true);
        setSize(1060, 640);
        initUI();
        cargarTabla();
    }

    public void mostrarPendientes() {
        cargarListaEnTabla(daoP.listarPendientes());
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Estilos.COLOR_FONDO);
        root.add(crearEncabezado(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            crearPanelTabla(), crearPanelFormulario());
        split.setDividerLocation(640);
        split.setBorder(null);
        split.setDividerSize(4);
        root.add(split, BorderLayout.CENTER);
        setContentPane(root);
    }

    // ── Encabezado ─────────────────────────────────────────────────────────────

    private JPanel crearEncabezado() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Estilos.COLOR_BORDE),
            new EmptyBorder(14, 20, 14, 20)));

        JLabel lbl = new JLabel("📋 Gestión de Permisos y Licencias");
        lbl.setFont(Estilos.FUENTE_TITULO);
        lbl.setForeground(Estilos.COLOR_PRIMARIO);
        p.add(lbl, BorderLayout.WEST);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);

        JButton bTodos     = new JButton("📋 Todos");
        JButton bPendientes = new JButton("⏳ Pendientes");
        JButton bNuevo     = new JButton("➕ Nuevo");
        Estilos.estiloBtnSecundario(bTodos);
        Estilos.estiloBtnWarning(bPendientes);
        Estilos.estiloBtnPrimario(bNuevo);
        bTodos.addActionListener(e -> cargarTabla());
        bPendientes.addActionListener(e -> mostrarPendientes());
        bNuevo.addActionListener(e -> limpiarFormulario());
        botones.add(bTodos); botones.add(bPendientes); botones.add(bNuevo);
        p.add(botones, BorderLayout.EAST);
        return p;
    }

    // ── Tabla ──────────────────────────────────────────────────────────────────

    private JScrollPane crearPanelTabla() {
        String[] cols = {"ID", "Solicitante", "Rol", "Tipo", "Desde", "Hasta", "Estado", "Revisor"};
        modelo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setFont(Estilos.FUENTE_TABLA_BODY);
        tabla.setRowHeight(28);
        tabla.setSelectionBackground(Estilos.COLOR_SELECCION);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setGridColor(Estilos.COLOR_BORDE);
        tabla.setShowGrid(true);
        tabla.getTableHeader().setFont(Estilos.FUENTE_TABLA_HEAD);
        tabla.getTableHeader().setBackground(Estilos.COLOR_PRIMARIO);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);

        // Colorear columna Estado
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (sel) {
                    c.setBackground(Estilos.COLOR_SELECCION);
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Estilos.COLOR_TEXTO_OSCURO);
                    if (col == 6 && v != null) {
                        String est = v.toString();
                        Color clr = switch (est) {
                            case "Autorizado" -> Estilos.COLOR_APROBADO;
                            case "Rechazado"  -> Estilos.COLOR_RECHAZADO;
                            default           -> Estilos.COLOR_PENDIENTE;
                        };
                        c.setForeground(clr);
                        ((JLabel) c).setFont(new Font("Segoe UI", Font.BOLD, 12));
                    }
                }
                return c;
            }
        });

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) seleccionarFila();
        });

        JScrollPane sp = new JScrollPane(tabla);
        sp.setBorder(null);
        return sp;
    }

    // ── Formulario ─────────────────────────────────────────────────────────────

    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setPreferredSize(new Dimension(380, 0));

        JLabel titulo = new JLabel("Detalle del Permiso");
        titulo.setFont(Estilos.FUENTE_SUBTITULO);
        titulo.setForeground(Estilos.COLOR_PRIMARIO);
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(titulo);
        panel.add(Box.createVerticalStrut(14));

        // Solicitante
        cmbUsuario = new JComboBox<>();
        cmbUsuario.setFont(Estilos.FUENTE_CAMPO);
        cmbUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cmbUsuario.setAlignmentX(LEFT_ALIGNMENT);
        cargarComboUsuarios();
        Estilos.addField(panel, "Solicitante", cmbUsuario);

        // Tipo de permiso
        cmbTipo = new JComboBox<>(TIPOS_PERMISO);
        cmbTipo.setEditable(true);   // permite escribir tipo personalizado
        cmbTipo.setFont(Estilos.FUENTE_CAMPO);
        cmbTipo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cmbTipo.setAlignmentX(LEFT_ALIGNMENT);
        Estilos.addField(panel, "Tipo de Permiso / Licencia", cmbTipo);

        // Fechas
        spnFecha    = crearSpinner();
        spnFechaFin = crearSpinner();
        Estilos.addField(panel, "Fecha Inicio", spnFecha);
        Estilos.addField(panel, "Fecha Fin",    spnFechaFin);

        // Estado actual (solo lectura)
        lblEstado = new JLabel("—");
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblEstado.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lblEstadoTitulo = new JLabel("Estado actual:");
        lblEstadoTitulo.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblEstadoTitulo.setForeground(Estilos.COLOR_TEXTO_OSCURO);
        lblEstadoTitulo.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(lblEstadoTitulo);
        panel.add(Box.createVerticalStrut(4));
        panel.add(lblEstado);
        panel.add(Box.createVerticalStrut(16));

        // Botones CRUD
        JPanel rowCrud = new JPanel(new GridLayout(1, 2, 8, 0));
        rowCrud.setOpaque(false);
        rowCrud.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        rowCrud.setAlignmentX(LEFT_ALIGNMENT);
        btnGuardar  = new JButton("💾 Guardar");
        btnEliminar = new JButton("🗑 Eliminar");
        Estilos.estiloBtnPrimario(btnGuardar);
        Estilos.estiloBtnPeligro(btnEliminar);
        btnGuardar.addActionListener (e -> guardar());
        btnEliminar.addActionListener(e -> eliminar());
        rowCrud.add(btnGuardar); rowCrud.add(btnEliminar);
        panel.add(rowCrud);

        // Botones revisión (solo quienes pueden aprobar)
        if (Sesion.getInstance().puedeAprobar()) {
            panel.add(Box.createVerticalStrut(10));
            JPanel rowRev = new JPanel(new GridLayout(1, 2, 8, 0));
            rowRev.setOpaque(false);
            rowRev.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            rowRev.setAlignmentX(LEFT_ALIGNMENT);

            btnAprobar  = new JButton("✅ Autorizar");
            btnRechazar = new JButton("❌ Rechazar");
            Estilos.estiloBtnExito(btnAprobar);
            Estilos.estiloBtnPeligro(btnRechazar);
            btnAprobar.addActionListener (e -> cambiarEstado(1));
            btnRechazar.addActionListener(e -> cambiarEstado(0));
            rowRev.add(btnAprobar); rowRev.add(btnRechazar);
            panel.add(rowRev);

            JLabel nota = new JLabel("* Solo permisos en estado Pendiente pueden cambiarse.");
            nota.setFont(Estilos.FUENTE_PEQUEÑA);
            nota.setForeground(Estilos.COLOR_TEXTO_MUTED);
            nota.setAlignmentX(LEFT_ALIGNMENT);
            panel.add(Box.createVerticalStrut(8));
            panel.add(nota);
        }

        if (!Sesion.getInstance().puedeVerTodos()) {
            cmbUsuario.setEnabled(false);
        }

        return panel;
    }

    // ── Lógica ─────────────────────────────────────────────────────────────────

    private void cargarComboUsuarios() {
        cmbUsuario.removeAllItems();
        if (Sesion.getInstance().puedeVerTodos()) {
            for (Usuario u : daoU.listarActivos()) cmbUsuario.addItem(u);
        } else {
            cmbUsuario.addItem(Sesion.getInstance().getUsuarioActual());
        }
    }

    private void cargarTabla() {
        var sesion = Sesion.getInstance();
        List<Permiso> lista = sesion.puedeVerTodos()
            ? daoP.listarTodos()
            : daoP.listarPorUsuario(sesion.getUsuarioActual().getIdUsuario());
        cargarListaEnTabla(lista);
    }

    private void cargarListaEnTabla(List<Permiso> lista) {
        modelo.setRowCount(0);
        for (Permiso p : lista) {
            modelo.addRow(new Object[]{
                p.getIdPermiso(),
                p.getNombreUsuario(),
                p.getRolUsuario(),
                p.getTipo(),
                p.getFecha().format(FMT),
                p.getFechaFin() != null ? p.getFechaFin().format(FMT) : "—",
                p.getEstadoNombre(),
                p.getNombreRevisor() != null ? p.getNombreRevisor() : "—"
            });
        }
    }

    private void seleccionarFila() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        idSeleccionado = (int) modelo.getValueAt(fila, 0);

        Permiso p = daoP.buscarPorId(idSeleccionado);
        if (p == null) return;

        // Seleccionar usuario en combo
        for (int i = 0; i < cmbUsuario.getItemCount(); i++) {
            Object item = cmbUsuario.getItemAt(i);
            if (item instanceof Usuario u && u.getIdUsuario() == p.getIdUsuario()) {
                cmbUsuario.setSelectedIndex(i);
                break;
            }
        }

        cmbTipo.setSelectedItem(p.getTipo());
        spnFecha.setValue(java.sql.Date.valueOf(p.getFecha()));
        if (p.getFechaFin() != null) spnFechaFin.setValue(java.sql.Date.valueOf(p.getFechaFin()));

        lblEstado.setText(p.getEstadoNombre());
        lblEstado.setForeground(Estilos.colorEstadoPermiso(p.getEstado()));
    }

    private void guardar() {
        try {
            int idUsuario;
            Object usuObj = cmbUsuario.getSelectedItem();
            if (usuObj instanceof Usuario u) {
                idUsuario = u.getIdUsuario();
            } else {
                idUsuario = Sesion.getInstance().getUsuarioActual().getIdUsuario();
            }

            String tipo = cmbTipo.getSelectedItem() != null
                ? cmbTipo.getSelectedItem().toString().trim() : "";
            if (tipo.isBlank()) {
                JOptionPane.showMessageDialog(this, "Ingresa el tipo de permiso.");
                return;
            }

            LocalDate fechaI = toLocalDate((java.util.Date) spnFecha.getValue());
            LocalDate fechaF = toLocalDate((java.util.Date) spnFechaFin.getValue());

            Permiso p = new Permiso(0, idUsuario, fechaI, fechaF, tipo, 2, null, null);

            boolean ok;
            if (idSeleccionado < 0) {
                ok = daoP.insertar(p);
            } else {
                p.setIdPermiso(idSeleccionado);
                ok = daoP.actualizar(p);
            }

            if (ok) {
                JOptionPane.showMessageDialog(this, "✅ Permiso guardado correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ No se pudo guardar. Verifica que el permiso esté en estado Pendiente.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void cambiarEstado(int nuevoEstado) {
        if (idSeleccionado < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un permiso primero.");
            return;
        }
        String accion = nuevoEstado == 1 ? "AUTORIZAR" : "RECHAZAR";
        int op = JOptionPane.showConfirmDialog(this,
            "¿Confirmar " + accion + " este permiso?",
            "Confirmar revisión", JOptionPane.YES_NO_OPTION);
        if (op != JOptionPane.YES_OPTION) return;

        int idRevisor = Sesion.getInstance().getUsuarioActual().getIdUsuario();
        if (daoP.cambiarEstado(idSeleccionado, nuevoEstado, idRevisor)) {
            JOptionPane.showMessageDialog(this, "✅ Estado actualizado.");
            limpiarFormulario();
            cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this,
                "❌ No se pudo actualizar. El permiso puede no estar en estado Pendiente.");
        }
    }

    private void eliminar() {
        if (idSeleccionado < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un permiso primero.");
            return;
        }
        int op = JOptionPane.showConfirmDialog(this,
            "¿Eliminar este permiso? Solo se pueden eliminar permisos Pendientes.",
            "Confirmar", JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            if (daoP.eliminar(idSeleccionado)) {
                limpiarFormulario();
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this,
                    "No se pudo eliminar. Solo permisos Pendientes pueden eliminarse.");
            }
        }
    }

    private void limpiarFormulario() {
        idSeleccionado = -1;
        tabla.clearSelection();
        cmbTipo.setSelectedIndex(0);
        spnFecha.setValue(new java.util.Date());
        spnFechaFin.setValue(new java.util.Date());
        lblEstado.setText("—");
        lblEstado.setForeground(Estilos.COLOR_TEXTO_MUTED);
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private JSpinner crearSpinner() {
        SpinnerDateModel sdm = new SpinnerDateModel();
        JSpinner sp = new JSpinner(sdm);
        sp.setEditor(new JSpinner.DateEditor(sp, "dd/MM/yyyy"));
        sp.setFont(Estilos.FUENTE_CAMPO);
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        sp.setAlignmentX(LEFT_ALIGNMENT);
        return sp;
    }

    private LocalDate toLocalDate(java.util.Date d) {
        return d.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
    }
}
