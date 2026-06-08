package vistas;
 
import AccesoADatos.DAPermiso;
import AccesoADatos.DAUsuario;
import modelo.Permiso;
import modelo.Usuario;
import util.Sesion;
 
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
 
public class FrmPermiso extends javax.swing.JInternalFrame {
 
    // ── Constantes ─────────────────────────────────────────────────────────────
    private static final String[] TIPOS_PERMISO = {
        "Médico", "Personal", "Urgente", "Comisión",
        "Trámite Escolar", "Licencia de Tiempo", "Otro"
    };
    private static final String[] ESTADOS_NOMBRE = {"Rechazado", "Autorizado", "Pendiente"};
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
 
    // ── DAO ────────────────────────────────────────────────────────────────────
    private final DAPermiso daoP = new DAPermiso();
    private final DAUsuario daoU = new DAUsuario();
 
    // ── Estado selección ───────────────────────────────────────────────────────
    private int idSeleccionado = -1;
 
    // ── Modelo de tabla ────────────────────────────────────────────────────────
    private DefaultTableModel modeloTabla;
 
    // ══════════════════════════════════════════════════════════════════════════
    //  Constructor
    // ══════════════════════════════════════════════════════════════════════════
    public FrmPermiso() {
        initComponents();
        configurarComponentes();
        registrarEventos();
        cargarTabla();
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  Configuración inicial
    // ══════════════════════════════════════════════════════════════════════════
    private void configurarComponentes() {
        // ComboBox Tipo de Permiso
        cmbTipoPermiso.removeAllItems();
        for (String t : TIPOS_PERMISO) cmbTipoPermiso.addItem(t);
 
        // ComboBox Estado (solo lectura)
        cmbEstadoActual.removeAllItems();
        for (String e : ESTADOS_NOMBRE) cmbEstadoActual.addItem(e);
        cmbEstadoActual.setEnabled(false);
 
        // ComboBox Solicitante
        cargarComboSolicitante();
 
        // Spinners de fecha con formato
        spnFechaInicio.setModel(new SpinnerDateModel());
        spnFechaFin.setModel(new SpinnerDateModel());
        spnFechaInicio.setEditor(new JSpinner.DateEditor(spnFechaInicio, "dd/MM/yyyy"));
        spnFechaFin.setEditor(new JSpinner.DateEditor(spnFechaFin, "dd/MM/yyyy"));
 
        // Filtros del encabezado
        cmbTodo.removeAllItems();
        cmbTodo.addItem("📋 Todos");
 
        cmbPendientes.removeAllItems();
        cmbPendientes.addItem("⏳ Pendientes");
 
        // Tabla
        configurarTabla();
 
        // Visibilidad según rol
        boolean puedeAprobar = Sesion.getInstance().puedeAprobar();
        btnAutorizar.setVisible(puedeAprobar);
        btnRechazar.setVisible(puedeAprobar);
        btnEliminar.setEnabled(false);
        btnAutorizar.setEnabled(false);
        btnRechazar.setEnabled(false);
 
        if (!Sesion.getInstance().puedeVerTodos()) {
            cmbSolicitante.setEnabled(false);
        }
    }
 
    private void configurarTabla() {
        String[] columnas = {"ID", "Solicitante", "Rol", "Tipo", "Desde", "Hasta", "Estado", "Revisor"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        jTable1.setModel(modeloTabla);
        jTable1.setRowHeight(28);
        jTable1.setForeground(Color.BLACK);
        jTable1.setSelectionBackground(new Color(102, 0, 204));
        jTable1.setSelectionForeground(Color.WHITE);
        jTable1.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        jTable1.getTableHeader().setBackground(new Color(102, 0, 204));
        jTable1.getTableHeader().setForeground(Color.WHITE);
 
        // Ocultar columna ID
        jTable1.getColumnModel().getColumn(0).setMinWidth(0);
        jTable1.getColumnModel().getColumn(0).setMaxWidth(0);
        jTable1.getColumnModel().getColumn(0).setWidth(0);
 
        // Renderer con colores para columna Estado
        jTable1.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (sel) {
                    c.setBackground(new Color(102, 0, 204));
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                    if (col == 6 && v != null) {
                        String est = v.toString();
                        Color clr = switch (est) {
                            case "Autorizado" -> new Color(0, 153, 51);
                            case "Rechazado"  -> new Color(204, 0, 0);
                            default           -> new Color(153, 102, 0);
                        };
                        c.setForeground(clr);
                        ((JLabel) c).setFont(new Font("Segoe UI", Font.BOLD, 12));
                    }
                }
                return c;
            }
        });
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  Registro de eventos
    // ══════════════════════════════════════════════════════════════════════════
    private void registrarEventos() {
        btnGuardar.addActionListener(e -> guardar());
        btnEliminar.addActionListener(e -> eliminar());
        btnAutorizar.addActionListener(e -> cambiarEstado(1));
        btnRechazar.addActionListener(e -> cambiarEstado(0));
        jButton1.addActionListener(e -> limpiarFormulario());
 
        cmbTodo.addActionListener(e -> cargarTabla());
        cmbPendientes.addActionListener(e -> cargarListaEnTabla(daoP.listarPendientes()));
 
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) seleccionarFila();
        });
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  Lógica de negocio
    // ══════════════════════════════════════════════════════════════════════════
 
    private void cargarComboSolicitante() {
        DefaultComboBoxModel model = new DefaultComboBoxModel();
    
    if (Sesion.getInstance().puedeVerTodos()) {
        for (Usuario u : daoU.listarActivos()) {
            model.addElement(u); // agrega el objeto Usuario completo
        }
    } else {
        model.addElement(Sesion.getInstance().getUsuarioActual());
    }
    
    cmbSolicitante.setModel(model);
    }
 
    private void cargarTabla() {
        Sesion ses = Sesion.getInstance();
        List<Permiso> lista = ses.puedeVerTodos()
                ? daoP.listarTodos()
                : daoP.listarPorUsuario(ses.getUsuarioActual().getIdUsuario());
        cargarListaEnTabla(lista);
    }
 
    private void cargarListaEnTabla(List<Permiso> lista) {
        modeloTabla.setRowCount(0);
        for (Permiso p : lista) {
            modeloTabla.addRow(new Object[]{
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
        int fila = jTable1.getSelectedRow();
        if (fila < 0) return;
        idSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
 
        Permiso p = daoP.buscarPorId(idSeleccionado);
        if (p == null) return;
 
        // Solicitante
        for (int i = 0; i < cmbSolicitante.getItemCount(); i++) {
            Object item = cmbSolicitante.getItemAt(i);
            if (item instanceof Usuario u && u.getIdUsuario() == p.getIdUsuario()) {
                cmbSolicitante.setSelectedIndex(i);
                break;
            }
        }
 
        // Tipo
        cmbTipoPermiso.setSelectedItem(p.getTipo());
        if (cmbTipoPermiso.getSelectedIndex() < 0) cmbTipoPermiso.setSelectedIndex(0);
 
        // Fechas
        spnFechaInicio.setValue(java.sql.Date.valueOf(p.getFecha()));
        spnFechaFin.setValue(p.getFechaFin() != null
                ? java.sql.Date.valueOf(p.getFechaFin())
                : new java.util.Date());
 
        // Estado
        cmbEstadoActual.setSelectedItem(p.getEstadoNombre());
 
        // Habilitar botones según estado
        boolean esPendiente = p.isPendiente();
        boolean puedeAprobar = Sesion.getInstance().puedeAprobar();
        btnGuardar.setEnabled(esPendiente);
        btnEliminar.setEnabled(esPendiente);
        btnAutorizar.setEnabled(esPendiente && puedeAprobar);
        btnRechazar.setEnabled(esPendiente && puedeAprobar);
    }
 
    private void guardar() {
        try {
            int idUsuario;
            Object usuObj = cmbSolicitante.getSelectedItem();
            if (usuObj instanceof Usuario u) {
                idUsuario = u.getIdUsuario();
            } else {
                idUsuario = Sesion.getInstance().getUsuarioActual().getIdUsuario();
            }
 
            Object tipoObj = cmbTipoPermiso.getSelectedItem();
            String tipo = tipoObj != null ? tipoObj.toString().trim() : "";
            if (tipo.isBlank()) {
                JOptionPane.showMessageDialog(this, "Selecciona el tipo de permiso.",
                        "Campo requerido", JOptionPane.WARNING_MESSAGE);
                return;
            }
 
            LocalDate fechaI = toLocalDate((java.util.Date) spnFechaInicio.getValue());
            LocalDate fechaF = toLocalDate((java.util.Date) spnFechaFin.getValue());
 
            if (fechaF.isBefore(fechaI)) {
                JOptionPane.showMessageDialog(this,
                        "La fecha fin no puede ser anterior a la fecha inicio.",
                        "Fechas inválidas", JOptionPane.WARNING_MESSAGE);
                return;
            }
 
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
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
 
    private void cambiarEstado(int nuevoEstado) {
        if (idSeleccionado < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un permiso de la tabla primero.",
                    "Sin selección", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String accion = nuevoEstado == 1 ? "AUTORIZAR" : "RECHAZAR";
        int op = JOptionPane.showConfirmDialog(this,
                "¿Confirmar " + accion + " este permiso?",
                "Confirmar revisión", JOptionPane.YES_NO_OPTION);
        if (op != JOptionPane.YES_OPTION) return;
 
        int idRevisor = Sesion.getInstance().getUsuarioActual().getIdUsuario();
        if (daoP.cambiarEstado(idSeleccionado, nuevoEstado, idRevisor)) {
            JOptionPane.showMessageDialog(this, "✅ Estado actualizado correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this,
                    "❌ No se pudo actualizar. El permiso puede no estar en estado Pendiente.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
 
    private void eliminar() {
        if (idSeleccionado < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un permiso de la tabla primero.",
                    "Sin selección", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int op = JOptionPane.showConfirmDialog(this,
                "¿Eliminar este permiso? Solo se pueden eliminar permisos Pendientes.",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (op == JOptionPane.YES_OPTION) {
            if (daoP.eliminar(idSeleccionado)) {
                JOptionPane.showMessageDialog(this, "✅ Permiso eliminado.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this,
                        "❌ No se pudo eliminar. Solo permisos Pendientes pueden eliminarse.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
 
    private void limpiarFormulario() {
        idSeleccionado = -1;
        jTable1.clearSelection();
        if (cmbTipoPermiso.getItemCount() > 0) cmbTipoPermiso.setSelectedIndex(0);
        spnFechaInicio.setValue(new java.util.Date());
        spnFechaFin.setValue(new java.util.Date());
        cmbEstadoActual.setSelectedItem("Pendiente");
        btnGuardar.setEnabled(true);
        btnEliminar.setEnabled(false);
        btnAutorizar.setEnabled(false);
        btnRechazar.setEnabled(false);
    }
 
    private LocalDate toLocalDate(java.util.Date d) {
        return d.toInstant()
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate();
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTitulo = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        cmbTodo = new javax.swing.JComboBox<>();
        cmbPendientes = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        lblDetallePermiso = new javax.swing.JLabel();
        lblSolicitante = new javax.swing.JLabel();
        cmbSolicitante = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        cmbTipoPermiso = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        spnFechaInicio = new javax.swing.JSpinner();
        jLabel4 = new javax.swing.JLabel();
        spnFechaFin = new javax.swing.JSpinner();
        jLabel5 = new javax.swing.JLabel();
        cmbEstadoActual = new javax.swing.JComboBox<>();
        btnGuardar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnAutorizar = new javax.swing.JButton();
        btnRechazar = new javax.swing.JButton();
        pnlTablaPermiso = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);

        pnlTitulo.setBackground(new java.awt.Color(255, 255, 255));
        pnlTitulo.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        lblTitulo.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(0, 0, 0));
        lblTitulo.setText("Gestion de Permisos y Licencias");

        cmbTodo.setBackground(new java.awt.Color(153, 153, 153));

        cmbPendientes.setBackground(new java.awt.Color(204, 204, 0));

        jButton1.setBackground(new java.awt.Color(153, 0, 153));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Nuevo");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Todos");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setText("Pendientes");

        javax.swing.GroupLayout pnlTituloLayout = new javax.swing.GroupLayout(pnlTitulo);
        pnlTitulo.setLayout(pnlTituloLayout);
        pnlTituloLayout.setHorizontalGroup(
            pnlTituloLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTituloLayout.createSequentialGroup()
                .addGap(54, 54, 54)
                .addComponent(lblTitulo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(cmbTodo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addComponent(cmbPendientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addComponent(jButton1)
                .addGap(64, 64, 64))
        );
        pnlTituloLayout.setVerticalGroup(
            pnlTituloLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTituloLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(pnlTituloLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTitulo)
                    .addComponent(cmbTodo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbPendientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1)
                    .addComponent(jLabel1)
                    .addComponent(jLabel6))
                .addContainerGap(29, Short.MAX_VALUE))
        );

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jPanel1.setForeground(new java.awt.Color(0, 0, 0));

        lblDetallePermiso.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDetallePermiso.setForeground(new java.awt.Color(0, 0, 0));
        lblDetallePermiso.setText("Detalle del Permiso");

        lblSolicitante.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSolicitante.setForeground(new java.awt.Color(0, 0, 0));
        lblSolicitante.setText("Solicitante");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("Tipo de Permiso / Licencia}");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Fecha Inicio");

        spnFechaInicio.setModel(new javax.swing.SpinnerDateModel());

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("Fecha Fin");

        spnFechaFin.setModel(new javax.swing.SpinnerDateModel());

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setText("Estado Actual");

        btnGuardar.setBackground(new java.awt.Color(102, 0, 204));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("Guardar");
        btnGuardar.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        btnEliminar.setBackground(new java.awt.Color(255, 0, 0));
        btnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnEliminar.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminar.setText("Eliminar");
        btnEliminar.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        btnAutorizar.setBackground(new java.awt.Color(0, 204, 51));
        btnAutorizar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnAutorizar.setForeground(new java.awt.Color(255, 255, 255));
        btnAutorizar.setText("Autorizar");

        btnRechazar.setBackground(new java.awt.Color(204, 204, 0));
        btnRechazar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRechazar.setForeground(new java.awt.Color(255, 255, 255));
        btnRechazar.setText("Rechazar");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblSolicitante)
                            .addComponent(lblDetallePermiso)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel4)
                            .addComponent(jLabel3)
                            .addComponent(jLabel2)
                            .addComponent(cmbSolicitante, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbTipoPermiso, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(spnFechaFin, javax.swing.GroupLayout.DEFAULT_SIZE, 272, Short.MAX_VALUE)
                            .addComponent(jLabel5)
                            .addComponent(spnFechaInicio)
                            .addComponent(cmbEstadoActual, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnAutorizar, javax.swing.GroupLayout.DEFAULT_SIZE, 133, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 32, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnEliminar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnRechazar, javax.swing.GroupLayout.DEFAULT_SIZE, 120, Short.MAX_VALUE))
                .addGap(49, 49, 49))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblDetallePermiso)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblSolicitante)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbSolicitante, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbTipoPermiso, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(spnFechaInicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(spnFechaFin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addGap(18, 18, 18)
                .addComponent(cmbEstadoActual, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAutorizar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRechazar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlTablaPermiso.setBackground(new java.awt.Color(255, 255, 255));
        pnlTablaPermiso.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jTable1.setBackground(new java.awt.Color(255, 255, 255));
        jTable1.setForeground(new java.awt.Color(255, 255, 255));
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Solicitante", "Rol", "Tipo", "Desde", "Hasta", "Estado", "Revisor"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout pnlTablaPermisoLayout = new javax.swing.GroupLayout(pnlTablaPermiso);
        pnlTablaPermiso.setLayout(pnlTablaPermisoLayout);
        pnlTablaPermisoLayout.setHorizontalGroup(
            pnlTablaPermisoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTablaPermisoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 528, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlTablaPermisoLayout.setVerticalGroup(
            pnlTablaPermisoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTablaPermisoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 466, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlTitulo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlTablaPermiso, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(0, 0, 0)
                        .addComponent(pnlTablaPermiso, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAutorizar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnRechazar;
    private javax.swing.JComboBox<String> cmbEstadoActual;
    private javax.swing.JComboBox<String> cmbPendientes;
    private javax.swing.JComboBox<String> cmbSolicitante;
    private javax.swing.JComboBox<String> cmbTipoPermiso;
    private javax.swing.JComboBox<String> cmbTodo;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblDetallePermiso;
    private javax.swing.JLabel lblSolicitante;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlTablaPermiso;
    private javax.swing.JPanel pnlTitulo;
    private javax.swing.JSpinner spnFechaFin;
    private javax.swing.JSpinner spnFechaInicio;
    // End of variables declaration//GEN-END:variables
}
