package vistas;

import AccesoADatos.DAUsuario;
import modelo.Usuario;
import util.Estilos;
import util.Sesion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * CRUD completo de usuarios.
 * Visible solo para Admin / Directivo / Administrativo (nivel <= 3).
 * La nueva BDD no tiene RFC ni CURP — solo nombre, apellido, correo,
 * contraseña, matrícula, rol y activo.
 */
public class FrmUsuarios extends JInternalFrame {

    private static final String[] ROLES = {
        "Administrador", "Directivo", "Administrativo", "Docente", "Alumno"
    };

    private final DAUsuario dao = new DAUsuario();

    private JTable            tabla;
    private DefaultTableModel modelo;

    // Formulario
    private JTextField    txtNombre, txtApellido, txtCorreo, txtMatricula, txtRfc, txtCurp, txtBuscar;
    private JLabel        lblRfc, lblCurp, lblMatricula;
    private JPasswordField txtContrasena;
    private JComboBox<String> cmbRol;
    private JCheckBox     chkActivo;
    private int           idSeleccionado = -1;

    public FrmUsuarios() {
        super("Gestión de Usuarios", true, true, true, true);
        setSize(1020, 640);
        initUI();
        cargarTabla("");
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Estilos.COLOR_FONDO);
        root.add(crearEncabezado(), BorderLayout.NORTH);
        root.add(crearCuerpo(),     BorderLayout.CENTER);
        setContentPane(root);
    }

    // ── Encabezado ─────────────────────────────────────────────────────────────

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Estilos.COLOR_BORDE),
            new EmptyBorder(14, 20, 14, 20)));

        JLabel titulo = new JLabel("👥 Gestión de Usuarios");
        titulo.setFont(Estilos.FUENTE_TITULO);
        titulo.setForeground(Estilos.COLOR_PRIMARIO);
        panel.add(titulo, BorderLayout.WEST);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        der.setOpaque(false);

        // Filtro rápido por rol
        JComboBox<String> cmbFiltro = new JComboBox<>(
            new String[]{"Todos", "Administrador", "Directivo", "Administrativo", "Docente", "Alumno"});
        cmbFiltro.setFont(Estilos.FUENTE_CUERPO);
        cmbFiltro.addActionListener(e -> {
            int idx = cmbFiltro.getSelectedIndex();
            if (idx == 0) cargarTabla("");
            else          cargarTablaPorRol(idx);
        });

        txtBuscar = new JTextField(16);
        txtBuscar.setFont(Estilos.FUENTE_CAMPO);
        txtBuscar.putClientProperty("JTextField.placeholderText", "Buscar por nombre...");
        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { cargarTabla(txtBuscar.getText()); }
        });

        JButton btnTodos = new JButton("Todos");
        JButton btnNuevo = new JButton("➕ Nuevo");
        Estilos.estiloBtnSecundario(btnTodos);
        Estilos.estiloBtnPrimario(btnNuevo);
        btnTodos.addActionListener(e -> { cmbFiltro.setSelectedIndex(0); cargarTabla(""); });
        btnNuevo.addActionListener(e -> limpiarFormulario());

        der.add(new JLabel("Filtrar:"));
        der.add(cmbFiltro);
        der.add(txtBuscar);
        der.add(btnTodos);
        der.add(btnNuevo);
        panel.add(der, BorderLayout.EAST);
        return panel;
    }

    // ── Cuerpo: tabla + formulario ─────────────────────────────────────────────

    private JSplitPane crearCuerpo() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            crearPanelTabla(), crearPanelFormulario());
        split.setDividerLocation(620);
        split.setBorder(null);
        split.setDividerSize(4);
        return split;
    }

    // ── Tabla ──────────────────────────────────────────────────────────────────

    private JScrollPane crearPanelTabla() {
        String[] cols = {"ID", "Nombre", "Apellido", "Correo", "Matrícula", "Rol", "Activo"};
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
        tabla.getColumnModel().getColumn(6).setMaxWidth(70);

        // Colorear fila si inactivo
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (sel) {
                    c.setBackground(Estilos.COLOR_SELECCION);
                    c.setForeground(Color.WHITE);
                } else {
                    Object activo = t.getModel().getValueAt(row, 6);
                    boolean isActivo = "Sí".equals(activo);
                    c.setBackground(isActivo ? Color.WHITE : new Color(254, 242, 242));
                    c.setForeground(isActivo ? Estilos.COLOR_TEXTO_OSCURO : Estilos.COLOR_RECHAZADO);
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
        panel.setPreferredSize(new Dimension(370, 0));

        JLabel titulo = new JLabel("Datos del Usuario");
        titulo.setFont(Estilos.FUENTE_SUBTITULO);
        titulo.setForeground(Estilos.COLOR_PRIMARIO);
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(titulo);
        panel.add(Box.createVerticalStrut(14));

        // Campos base
        txtNombre   = campo(panel, "Nombre *");
        txtApellido = campo(panel, "Apellido *");
        txtCorreo   = campo(panel, "Correo electrónico *");

        // RFC — visible solo para personal (roles 1-4)
        lblRfc  = labelCampo("RFC");
        txtRfc  = new JTextField();
        Estilos.aplicarEstiloCampo(txtRfc);
        txtRfc.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(lblRfc);
        panel.add(Box.createVerticalStrut(4));
        panel.add(txtRfc);
        panel.add(Box.createVerticalStrut(10));

        // CURP — visible solo para alumnos (rol 5)
        lblCurp  = labelCampo("CURP");
        txtCurp  = new JTextField();
        Estilos.aplicarEstiloCampo(txtCurp);
        txtCurp.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(lblCurp);
        panel.add(Box.createVerticalStrut(4));
        panel.add(txtCurp);
        panel.add(Box.createVerticalStrut(10));

        // Matrícula — visible siempre (docentes usan clave, alumnos matrícula)
        lblMatricula = labelCampo("Matrícula / Clave");
        txtMatricula = new JTextField();
        Estilos.aplicarEstiloCampo(txtMatricula);
        txtMatricula.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(lblMatricula);
        panel.add(Box.createVerticalStrut(4));
        panel.add(txtMatricula);
        panel.add(Box.createVerticalStrut(10));

        // Contraseña
        txtContrasena = new JPasswordField();
        txtContrasena.setFont(Estilos.FUENTE_CAMPO);
        txtContrasena.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtContrasena.setAlignmentX(LEFT_ALIGNMENT);
        txtContrasena.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Estilos.COLOR_BORDE, 1),
            new EmptyBorder(5, 9, 5, 9)));
        Estilos.addField(panel, "Contraseña (dejar vacío = no cambiar)", txtContrasena);

        // Rol — al cambiar actualiza visibilidad de campos
        cmbRol = new JComboBox<>(ROLES);
        cmbRol.setFont(Estilos.FUENTE_CAMPO);
        cmbRol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cmbRol.setAlignmentX(LEFT_ALIGNMENT);
        cmbRol.addActionListener(e -> actualizarCamposPorRol());
        Estilos.addField(panel, "Rol", cmbRol);

        // Activo
        chkActivo = new JCheckBox("Usuario activo");
        chkActivo.setFont(Estilos.FUENTE_CUERPO);
        chkActivo.setForeground(Estilos.COLOR_TEXTO_OSCURO);
        chkActivo.setSelected(true);
        chkActivo.setOpaque(false);
        chkActivo.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(chkActivo);
        panel.add(Box.createVerticalStrut(16));

        // Botones
        JPanel rowBtns = new JPanel(new GridLayout(1, 2, 8, 0));
        rowBtns.setOpaque(false);
        rowBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        rowBtns.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnGuardar  = new JButton("💾 Guardar");
        JButton btnEliminar = new JButton("🗑 Desactivar");
        Estilos.estiloBtnPrimario(btnGuardar);
        Estilos.estiloBtnPeligro(btnEliminar);
        btnGuardar.addActionListener (e -> guardar());
        btnEliminar.addActionListener(e -> desactivar());
        rowBtns.add(btnGuardar);
        rowBtns.add(btnEliminar);
        panel.add(rowBtns);

        // Botón reactivar
        panel.add(Box.createVerticalStrut(8));
        JButton btnReactivar = new JButton("♻ Reactivar Usuario");
        Estilos.estiloBtnExito(btnReactivar);
        btnReactivar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnReactivar.setAlignmentX(LEFT_ALIGNMENT);
        btnReactivar.addActionListener(e -> reactivar());
        panel.add(btnReactivar);

        // Estado inicial: Alumno (índice 4) → solo CURP
        cmbRol.setSelectedIndex(4);
        actualizarCamposPorRol();

        return panel;
    }

    /** Muestra RFC para personal (roles 1-4) y CURP para alumnos (rol 5). */
    private void actualizarCamposPorRol() {
        boolean esAlumno = cmbRol.getSelectedIndex() == 4; // índice 4 = Alumno (idRol 5)
        lblRfc.setVisible(!esAlumno);
        txtRfc.setVisible(!esAlumno);
        lblCurp.setVisible(esAlumno);
        txtCurp.setVisible(esAlumno);
        lblMatricula.setText(esAlumno ? "Matrícula" : "Matrícula / Clave empleado");
    }

    private JLabel labelCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(Estilos.COLOR_TEXTO_OSCURO);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    // ── Helpers UI ─────────────────────────────────────────────────────────────

    /** Crea un JTextField con etiqueta y lo agrega al panel */
    private JTextField campo(JPanel panel, String label) {
        JTextField txt = new JTextField();
        Estilos.aplicarEstiloCampo(txt);
        Estilos.addField(panel, label, txt);
        return txt;
    }

    // ── Lógica ─────────────────────────────────────────────────────────────────

    private void cargarTabla(String filtro) {
        modelo.setRowCount(0);
        List<Usuario> lista = filtro.isBlank()
            ? dao.listarTodos()
            : dao.buscarPorNombre(filtro);
        poblarTabla(lista);
    }

    private void cargarTablaPorRol(int idRol) {
        modelo.setRowCount(0);
        poblarTabla(dao.listarPorRol(idRol));
    }

    private void poblarTabla(List<Usuario> lista) {
        for (Usuario u : lista) {
            modelo.addRow(new Object[]{
                u.getIdUsuario(),
                u.getNombre(),
                u.getApellido(),
                u.getCorreo(),
                u.getMatricula() != null ? u.getMatricula() : "—",
                u.getRolNombre(),
                u.isActivo() ? "Sí" : "No"
            });
        }
    }

    private void seleccionarFila() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        idSeleccionado = (int) modelo.getValueAt(fila, 0);

        Usuario u = dao.buscarPorId(idSeleccionado);
        if (u == null) return;

        txtNombre.setText(u.getNombre());
        txtApellido.setText(u.getApellido());
        txtCorreo.setText(u.getCorreo());
        txtRfc.setText(u.getRfc()  != null ? u.getRfc()  : "");
        txtCurp.setText(u.getCurp() != null ? u.getCurp() : "");
        txtMatricula.setText(u.getMatricula() != null ? u.getMatricula() : "");
        txtContrasena.setText("");  // No mostrar contraseña
        cmbRol.setSelectedIndex(u.getIdRol() - 1);
        chkActivo.setSelected(u.isActivo());
        actualizarCamposPorRol();
    }

    private void guardar() {
        String nombre   = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String correo   = txtCorreo.getText().trim();

        if (nombre.isEmpty() || apellido.isEmpty() || correo.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "⚠ Nombre, apellido y correo son obligatorios.",
                "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int    idRol      = cmbRol.getSelectedIndex() + 1;
        boolean esAlumno  = idRol == 5;
        String rfc        = (!esAlumno) ? txtRfc.getText().trim()  : null;
        String curp       = esAlumno    ? txtCurp.getText().trim() : null;
        String matricula  = txtMatricula.getText().trim();
        String contrasena = new String(txtContrasena.getPassword()).trim();
        boolean activo    = chkActivo.isSelected();

        if (idSeleccionado < 0) {
            // INSERT nuevo usuario
            if (contrasena.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "⚠ La contraseña es obligatoria para nuevos usuarios.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Usuario u = new Usuario(0, nombre, apellido, correo, contrasena,
                rfc   != null && !rfc.isEmpty()        ? rfc   : null,
                curp  != null && !curp.isEmpty()       ? curp  : null,
                matricula.isEmpty() ? null : matricula, idRol, activo);
            if (dao.insertar(u)) {
                JOptionPane.showMessageDialog(this, "✅ Usuario creado correctamente.");
                limpiarFormulario();
                cargarTabla("");
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ No se pudo crear el usuario. El correo puede ya existir.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            // UPDATE
            Usuario u = new Usuario(idSeleccionado, nombre, apellido, correo, contrasena,
                rfc   != null && !rfc.isEmpty()        ? rfc   : null,
                curp  != null && !curp.isEmpty()       ? curp  : null,
                matricula.isEmpty() ? null : matricula, idRol, activo);
            boolean ok = dao.actualizar(u);
            if (ok && !contrasena.isEmpty()) {
                dao.cambiarContrasena(idSeleccionado, contrasena);
            }
            if (ok) {
                JOptionPane.showMessageDialog(this, "✅ Usuario actualizado.");
                limpiarFormulario();
                cargarTabla("");
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ No se pudo actualizar el usuario.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void desactivar() {
        if (idSeleccionado < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un usuario primero.");
            return;
        }
        // No permitir desactivarse a sí mismo
        if (idSeleccionado == Sesion.getInstance().getUsuarioActual().getIdUsuario()) {
            JOptionPane.showMessageDialog(this, "⚠ No puedes desactivar tu propio usuario.");
            return;
        }
        int op = JOptionPane.showConfirmDialog(this,
            "¿Desactivar este usuario? No podrá iniciar sesión hasta que sea reactivado.",
            "Confirmar desactivación", JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            if (dao.desactivar(idSeleccionado)) {
                JOptionPane.showMessageDialog(this, "✅ Usuario desactivado.");
                limpiarFormulario();
                cargarTabla("");
            } else {
                JOptionPane.showMessageDialog(this, "❌ No se pudo desactivar.");
            }
        }
    }

    private void reactivar() {
        if (idSeleccionado < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un usuario primero.");
            return;
        }
        if (dao.reactivar(idSeleccionado)) {
            JOptionPane.showMessageDialog(this, "✅ Usuario reactivado.");
            limpiarFormulario();
            cargarTabla("");
        } else {
            JOptionPane.showMessageDialog(this, "❌ No se pudo reactivar.");
        }
    }

    private void limpiarFormulario() {
        idSeleccionado = -1;
        tabla.clearSelection();
        txtNombre.setText("");
        txtApellido.setText("");
        txtCorreo.setText("");
        txtRfc.setText("");
        txtCurp.setText("");
        txtMatricula.setText("");
        txtContrasena.setText("");
        cmbRol.setSelectedIndex(4); // Alumno por defecto
        chkActivo.setSelected(true);
        actualizarCamposPorRol();
    }
}
