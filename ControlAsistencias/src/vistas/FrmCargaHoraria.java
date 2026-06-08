package vistas; // cambia a tu paquete real

public class FrmCargaHoraria extends javax.swing.JInternalFrame {

    // ── Campos de instancia (FUERA del constructor) ───────────────────────
    private final java.util.Map<String, javax.swing.JCheckBox>  chkDia        = new java.util.LinkedHashMap<>();
    private final java.util.Map<String, javax.swing.JTextField> txtHoraInicio = new java.util.LinkedHashMap<>();
    private final java.util.Map<String, javax.swing.JTextField> txtHoraFin    = new java.util.LinkedHashMap<>();
    private int idSeleccionado = -1;
    private javax.swing.DefaultListModel<String> modeloTodos     = new javax.swing.DefaultListModel<>();
    private javax.swing.DefaultListModel<String> modeloInscritos = new javax.swing.DefaultListModel<>();

    // ── Constructor (solo UNO) ────────────────────────────────────────────
    public FrmCargaHoraria() {
        initComponents();

        setSize(1100, 620);
        setTitle("Asignaturas e Inscripciones");
        setClosable(true);
        setMaximizable(true);
        setIconifiable(true);
        setResizable(true);

        // Renombrar pestaña que creó el designer
        tabsMain.setTitleAt(0, "📚 Asignaturas y Horarios");

        // Header de la tabla
        tblAsignaturas.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        tblAsignaturas.getTableHeader().setBackground(new java.awt.Color(15, 23, 42));
        tblAsignaturas.getTableHeader().setForeground(java.awt.Color.WHITE);
        tblAsignaturas.getColumnModel().getColumn(1).setMaxWidth(80);

        // Renderer de filas
        tblAsignaturas.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                java.awt.Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (sel) {
                    c.setBackground(new java.awt.Color(67, 56, 202));
                    c.setForeground(java.awt.Color.WHITE);
                } else {
                    c.setBackground(row % 2 == 0 ? java.awt.Color.WHITE : new java.awt.Color(248, 250, 252));
                    c.setForeground(new java.awt.Color(15, 23, 42));
                    if (col == 2) {
                        c.setForeground(new java.awt.Color(99, 102, 241));
                        ((javax.swing.JLabel) c).setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
                    }
                }
                return c;
            }
        });

        // Focus txtNombre
        txtNombre.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                txtNombre.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(new java.awt.Color(99, 102, 241), 2),
                    new javax.swing.border.EmptyBorder(4, 8, 4, 8)));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                txtNombre.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240), 1),
                    new javax.swing.border.EmptyBorder(5, 9, 5, 9)));
            }
        });

        // Focus txtGrupo
        txtGrupo.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                txtGrupo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(new java.awt.Color(99, 102, 241), 2),
                    new javax.swing.border.EmptyBorder(4, 8, 4, 8)));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                txtGrupo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240), 1),
                    new javax.swing.border.EmptyBorder(5, 9, 5, 9)));
            }
        });

        // Filas de días
        pnlHeaderDias.setLayout(new javax.swing.BoxLayout(pnlHeaderDias, javax.swing.BoxLayout.Y_AXIS));
        pnlHeaderDias.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 300));

        javax.swing.JPanel headerCols = new javax.swing.JPanel(new java.awt.GridLayout(1, 4, 6, 0));
        headerCols.setOpaque(false);
        headerCols.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 22));
        headerCols.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        for (String h : new String[]{"Día", "¿Clase?", "Inicio", "Fin"}) {
            javax.swing.JLabel lh = new javax.swing.JLabel(h);
            lh.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 11));
            lh.setForeground(new java.awt.Color(100, 116, 139));
            headerCols.add(lh);
        }
        pnlHeaderDias.add(headerCols);
        pnlHeaderDias.add(javax.swing.Box.createVerticalStrut(4));

        for (String dia : new String[]{"LUN", "MAR", "MIE", "JUE", "VIE", "SAB"}) {
            javax.swing.JCheckBox chk = new javax.swing.JCheckBox("Sí");
            chk.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 11));
            chk.setForeground(new java.awt.Color(15, 23, 42));
            chk.setBackground(java.awt.Color.WHITE);
            chk.setOpaque(true);

            javax.swing.JTextField ini = new javax.swing.JTextField();
            javax.swing.JTextField fin = new javax.swing.JTextField();
            ini.putClientProperty("JTextField.placeholderText", "HH:mm");
            fin.putClientProperty("JTextField.placeholderText", "HH:mm");
            aplicarEstiloCampo(ini);
            aplicarEstiloCampo(fin);
            ini.setEnabled(false);
            fin.setEnabled(false);

            chk.addItemListener(e -> {
                boolean sel = chk.isSelected();
                ini.setEnabled(sel);
                fin.setEnabled(sel);
                if (!sel) { ini.setText(""); fin.setText(""); }
                chk.setBackground(sel ? new java.awt.Color(238, 242, 255) : java.awt.Color.WHITE);
                chk.setForeground(sel ? new java.awt.Color(99, 102, 241) : new java.awt.Color(15, 23, 42));
            });

            chkDia.put(dia, chk);
            txtHoraInicio.put(dia, ini);
            txtHoraFin.put(dia, fin);

            javax.swing.JPanel fila = new javax.swing.JPanel(new java.awt.GridLayout(1, 4, 6, 0));
            fila.setOpaque(false);
            fila.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 34));
            fila.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

            javax.swing.JLabel lblDia = new javax.swing.JLabel(dia);
            lblDia.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
            lblDia.setForeground(new java.awt.Color(15, 23, 42));

            fila.add(lblDia);
            fila.add(chk);
            fila.add(ini);
            fila.add(fin);
            pnlHeaderDias.add(fila);
            pnlHeaderDias.add(javax.swing.Box.createVerticalStrut(4));
        }

        // Listener selección tabla
        tblAsignaturas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) seleccionarFila();
        });

        // Botones
        btnNuevaAsignatura.addActionListener(e -> limpiarFormulario());
        btnGuardar.addActionListener(e -> guardar());
        btnEliminar.addActionListener(e -> eliminar());
        
        // ── Conectar modelos a las listas ─────────────────────────────
listaTodosAlumnos.setModel(modeloTodos);
listaInscritos.setModel(modeloInscritos);

// ── Datos de prueba ───────────────────────────────────────────
modeloTodos.addElement("Juan Pérez [Alumno]");
modeloTodos.addElement("Ana López [Alumno]");
modeloInscritos.addElement("Victor Angeles [Alumno]");
modeloInscritos.addElement("Diego Zaraut [Alumno]");

// ── Lógica Inscribir ──────────────────────────────────────────
btnInscribir.addActionListener(e -> {
    for (String u : listaTodosAlumnos.getSelectedValuesList()) {
        modeloInscritos.addElement(u);
        modeloTodos.removeElement(u);
    }
});

// ── Lógica Quitar ─────────────────────────────────────────────
btnQuitar.addActionListener(e -> {
    for (String u : listaInscritos.getSelectedValuesList()) {
        modeloTodos.addElement(u);
        modeloInscritos.removeElement(u);
    }
});
    }

    // ── Métodos auxiliares ────────────────────────────────────────────────

    private void aplicarEstiloCampo(javax.swing.JTextField campo) {
        campo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240), 1),
            new javax.swing.border.EmptyBorder(5, 9, 5, 9)));
        campo.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 34));
        campo.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                campo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(new java.awt.Color(99, 102, 241), 2),
                    new javax.swing.border.EmptyBorder(4, 8, 4, 8)));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                campo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240), 1),
                    new javax.swing.border.EmptyBorder(5, 9, 5, 9)));
            }
        });
    }

    private void seleccionarFila() {
        int fila = tblAsignaturas.getSelectedRow();
        if (fila < 0) return;
        idSeleccionado = fila;
    }

    private void limpiarFormulario() {
        idSeleccionado = -1;
        tblAsignaturas.clearSelection();
        txtNombre.setText("");
        txtGrupo.setText("");
        for (String dia : chkDia.keySet()) {
            chkDia.get(dia).setSelected(false);
            txtHoraInicio.get(dia).setText("");
            txtHoraFin.get(dia).setText("");
        }
    }

    private void guardar() {
        String nombre = txtNombre.getText().trim();
        String grupo  = txtGrupo.getText().trim();
        if (nombre.isEmpty() || grupo.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Nombre y grupo son obligatorios.", "Validación",
                javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        // TODO: daoA.insertar() o daoA.actualizar()
        javax.swing.JOptionPane.showMessageDialog(this, "Guardado: " + nombre + " (" + grupo + ")");
        limpiarFormulario();
    }

    private void eliminar() {
        if (idSeleccionado < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona una asignatura primero.");
            return;
        }
        int op = javax.swing.JOptionPane.showConfirmDialog(this,
            "¿Eliminar esta asignatura?", "Confirmar",
            javax.swing.JOptionPane.YES_NO_OPTION);
        if (op == javax.swing.JOptionPane.YES_OPTION) {
            // TODO: daoA.eliminar(idSeleccionado)
            limpiarFormulario();
        }
    }
    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlRoot = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        pnlHeaderDer = new javax.swing.JPanel();
        btnNuevaAsignatura = new javax.swing.JButton();
        tabsMain = new javax.swing.JTabbedPane();
        splitHorarios = new javax.swing.JSplitPane();
        scrollTabla = new javax.swing.JScrollPane();
        tblAsignaturas = new javax.swing.JTable();
        pnlFormulario = new javax.swing.JPanel();
        lblDatosAsignatura = new javax.swing.JLabel();
        lblNombre = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        txtNombre.putClientProperty("JTextField.placeholderText", "Ej: Matemáticas");
        lblGrupo = new javax.swing.JLabel();
        txtGrupo = new javax.swing.JTextField();
        txtGrupo.putClientProperty("JTextField.placeholderText", "Ej: 4A");
        sepHorario = new javax.swing.JSeparator();
        lblHorarioPorDia = new javax.swing.JLabel();
        pnlHeaderDias = new javax.swing.JPanel();
        pnlBotonesFormulario = new javax.swing.JPanel();
        btnGuardar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        pnlInscripciones = new javax.swing.JPanel();
        lblAsignatura = new javax.swing.JLabel();
        cmbAsignatura = new javax.swing.JComboBox<>();
        lblCiclo = new javax.swing.JLabel();
        txtCiclo = new javax.swing.JTextField();
        btnCargar = new javax.swing.JButton();
        lblTodosAlumnos = new javax.swing.JLabel();
        scrollTodos = new javax.swing.JScrollPane();
        listaTodosAlumnos = new javax.swing.JList<>();
        btnInscribir = new javax.swing.JButton();
        btnQuitar = new javax.swing.JButton();
        lblInscritos = new javax.swing.JLabel();
        scrollInscritos = new javax.swing.JScrollPane();
        listaInscritos = new javax.swing.JList<>();

        pnlRoot.setBackground(new java.awt.Color(248, 250, 252));
        pnlRoot.setLayout(new java.awt.BorderLayout());

        pnlHeader.setBackground(new java.awt.Color(255, 255, 255));
        pnlHeader.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(14, 20, 14, 20), javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(226, 232, 240))));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblTitulo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/vistas/agregar-usuario.png"))); // NOI18N
        lblTitulo.setText("Asignaturas e Inscripciones");

        pnlHeaderDer.setOpaque(false);
        pnlHeaderDer.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));

        btnNuevaAsignatura.setBackground(new java.awt.Color(99, 102, 255));
        btnNuevaAsignatura.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnNuevaAsignatura.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevaAsignatura.setText("Nueva Asignatura");
        btnNuevaAsignatura.setBorderPainted(false);
        btnNuevaAsignatura.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnNuevaAsignatura.setFocusPainted(false);
        btnNuevaAsignatura.setOpaque(true);
        pnlHeaderDer.add(btnNuevaAsignatura);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(112, 112, 112)
                .addComponent(lblTitulo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 417, Short.MAX_VALUE)
                .addComponent(pnlHeaderDer, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addComponent(lblTitulo)
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(pnlHeaderDer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pnlRoot.add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        tabsMain.setBackground(new java.awt.Color(255, 255, 255));
        tabsMain.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        splitHorarios.setDividerLocation(560);
        splitHorarios.setDividerSize(4);

        scrollTabla.setBorder(null);

        tblAsignaturas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Asignatura", "Grupo", "Días", "Horarios"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblAsignaturas.setGridColor(new java.awt.Color(226, 232, 240));
        tblAsignaturas.setRowHeight(30);
        tblAsignaturas.setSelectionBackground(new java.awt.Color(67, 56, 202));
        tblAsignaturas.setSelectionForeground(new java.awt.Color(255, 255, 255));
        tblAsignaturas.setShowGrid(true);
        scrollTabla.setViewportView(tblAsignaturas);

        splitHorarios.setLeftComponent(scrollTabla);

        pnlFormulario.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormulario.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        pnlFormulario.setForeground(new java.awt.Color(99, 102, 241));
        pnlFormulario.setMaximumSize(new java.awt.Dimension(2147483647, 36));
        pnlFormulario.setPreferredSize(new java.awt.Dimension(460, 0));
        pnlFormulario.setLayout(new javax.swing.BoxLayout(pnlFormulario, javax.swing.BoxLayout.Y_AXIS));

        lblDatosAsignatura.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDatosAsignatura.setForeground(new java.awt.Color(15, 23, 42));
        lblDatosAsignatura.setText("Datos de la Asignatura");
        pnlFormulario.add(lblDatosAsignatura);

        lblNombre.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblNombre.setForeground(new java.awt.Color(15, 23, 42));
        lblNombre.setText("Nombre *");
        pnlFormulario.add(lblNombre);

        txtNombre.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtNombre.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(5, 9, 5, 9), javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240))));
        txtNombre.setMaximumSize(new java.awt.Dimension(900, 36));
        pnlFormulario.add(txtNombre);

        lblGrupo.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblGrupo.setForeground(new java.awt.Color(15, 23, 42));
        lblGrupo.setText("Grupo *");
        pnlFormulario.add(lblGrupo);

        txtGrupo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtGrupo.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(5, 9, 5, 9), javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240))));
        txtGrupo.setMaximumSize(new java.awt.Dimension(900, 36));
        txtGrupo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtGrupoActionPerformed(evt);
            }
        });
        pnlFormulario.add(txtGrupo);

        sepHorario.setForeground(new java.awt.Color(226, 232, 240));
        sepHorario.setMaximumSize(new java.awt.Dimension(32767, 1));
        pnlFormulario.add(sepHorario);

        lblHorarioPorDia.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblHorarioPorDia.setText("Horario por día  (deja en blanco los días sin clase)");
        pnlFormulario.add(lblHorarioPorDia);

        pnlHeaderDias.setMaximumSize(new java.awt.Dimension(32767, 22));
        pnlHeaderDias.setOpaque(false);
        pnlHeaderDias.setLayout(new java.awt.GridLayout(6, 1, 4, 0));
        pnlFormulario.add(pnlHeaderDias);

        pnlBotonesFormulario.setMaximumSize(new java.awt.Dimension(32767, 39));
        pnlBotonesFormulario.setLayout(new java.awt.GridLayout(0, 2));

        btnGuardar.setBackground(new java.awt.Color(99, 102, 241));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("Guardar");
        btnGuardar.setBorderPainted(false);
        btnGuardar.setCursor(new java.awt.Cursor(java.awt.Cursor.MOVE_CURSOR));
        btnGuardar.setFocusPainted(false);
        btnGuardar.setOpaque(true);
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });
        pnlBotonesFormulario.add(btnGuardar);

        btnEliminar.setBackground(new java.awt.Color(239, 68, 68));
        btnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnEliminar.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminar.setText("Eliminar");
        btnEliminar.setBorderPainted(false);
        btnEliminar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEliminar.setFocusPainted(false);
        btnEliminar.setOpaque(true);
        pnlBotonesFormulario.add(btnEliminar);

        pnlFormulario.add(pnlBotonesFormulario);

        splitHorarios.setRightComponent(pnlFormulario);

        tabsMain.addTab("tab1", splitHorarios);

        pnlInscripciones.setBackground(new java.awt.Color(255, 255, 255));
        pnlInscripciones.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        pnlInscripciones.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblAsignatura.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblAsignatura.setText("Asignatura:");
        pnlInscripciones.add(lblAsignatura, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, 80, 30));

        cmbAsignatura.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbAsignatura.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Matemáticas (4A)", "Matemáticas (4B)" }));
        cmbAsignatura.setPreferredSize(new java.awt.Dimension(240, 32));
        pnlInscripciones.add(cmbAsignatura, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 20, -1, -1));

        lblCiclo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblCiclo.setText("Ciclo escolar:");
        pnlInscripciones.add(lblCiclo, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 20, -1, -1));

        txtCiclo.setColumns(8);
        txtCiclo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtCiclo.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(5, 9, 5, 9), javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240))));
        pnlInscripciones.add(txtCiclo, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 20, -1, -1));

        btnCargar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCargar.setForeground(new java.awt.Color(15, 23, 42));
        btnCargar.setText("Cargar");
        btnCargar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        btnCargar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCargar.setFocusPainted(false);
        pnlInscripciones.add(btnCargar, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 20, 50, 20));

        lblTodosAlumnos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTodosAlumnos.setForeground(new java.awt.Color(15, 23, 42));
        lblTodosAlumnos.setText("Todos los alumnos");
        pnlInscripciones.add(lblTodosAlumnos, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 70, -1, -1));

        scrollTodos.setViewportView(listaTodosAlumnos);

        pnlInscripciones.add(scrollTodos, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, 340, 390));

        btnInscribir.setBackground(new java.awt.Color(99, 102, 241));
        btnInscribir.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnInscribir.setForeground(new java.awt.Color(255, 255, 255));
        btnInscribir.setText("Inscribir →");
        btnInscribir.setBorderPainted(false);
        btnInscribir.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnInscribir.setFocusPainted(false);
        btnInscribir.setOpaque(true);
        btnInscribir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInscribirActionPerformed(evt);
            }
        });
        pnlInscripciones.add(btnInscribir, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 230, 110, -1));

        btnQuitar.setBackground(new java.awt.Color(239, 68, 68));
        btnQuitar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnQuitar.setForeground(new java.awt.Color(255, 255, 255));
        btnQuitar.setText("← Quitar");
        btnQuitar.setBorderPainted(false);
        btnQuitar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnQuitar.setFocusPainted(false);
        btnQuitar.setOpaque(true);
        pnlInscripciones.add(btnQuitar, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 270, 110, -1));

        lblInscritos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblInscritos.setForeground(new java.awt.Color(15, 23, 42));
        lblInscritos.setText("Inscritos en esta asignatura");
        pnlInscripciones.add(lblInscritos, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 70, -1, -1));

        scrollInscritos.setViewportView(listaInscritos);

        pnlInscripciones.add(scrollInscritos, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 90, 370, 400));

        tabsMain.addTab("tab2", pnlInscripciones);

        pnlRoot.add(tabsMain, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlRoot, javax.swing.GroupLayout.PREFERRED_SIZE, 1123, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(24, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlRoot, javax.swing.GroupLayout.PREFERRED_SIZE, 637, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtGrupoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtGrupoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtGrupoActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnInscribirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInscribirActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnInscribirActionPerformed

    
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCargar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnInscribir;
    private javax.swing.JButton btnNuevaAsignatura;
    private javax.swing.JButton btnQuitar;
    private javax.swing.JComboBox<String> cmbAsignatura;
    private javax.swing.JLabel lblAsignatura;
    private javax.swing.JLabel lblCiclo;
    private javax.swing.JLabel lblDatosAsignatura;
    private javax.swing.JLabel lblGrupo;
    private javax.swing.JLabel lblHorarioPorDia;
    private javax.swing.JLabel lblInscritos;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTodosAlumnos;
    private javax.swing.JList<String> listaInscritos;
    private javax.swing.JList<String> listaTodosAlumnos;
    private javax.swing.JPanel pnlBotonesFormulario;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHeaderDer;
    private javax.swing.JPanel pnlHeaderDias;
    private javax.swing.JPanel pnlInscripciones;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JScrollPane scrollInscritos;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JScrollPane scrollTodos;
    private javax.swing.JSeparator sepHorario;
    private javax.swing.JSplitPane splitHorarios;
    private javax.swing.JTabbedPane tabsMain;
    private javax.swing.JTable tblAsignaturas;
    private javax.swing.JTextField txtCiclo;
    private javax.swing.JTextField txtGrupo;
    private javax.swing.JTextField txtNombre;
    // End of variables declaration//GEN-END:variables
}
