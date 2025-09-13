package gui;

import implementaciones.Tabula;
import java.util.function.DoubleUnaryOperator;

public class FrmTabula extends javax.swing.JFrame {
    
    // === THEME / PALETTE =========================================================
private Palette P = Palettes.SKY_LIGHT;   // <- cambia aquí para usar otro tema

private static final class Palette {
    final java.awt.Color bg, panel, text, subtleText, border, stripe,
            headerBg, headerFg, selBg, selFg, accent, secondary, statusBg, statusFg;
    Palette(java.awt.Color bg, java.awt.Color panel, java.awt.Color text, java.awt.Color subtleText,
            java.awt.Color border, java.awt.Color stripe, java.awt.Color headerBg, java.awt.Color headerFg,
            java.awt.Color selBg, java.awt.Color selFg, java.awt.Color accent, java.awt.Color secondary,
            java.awt.Color statusBg, java.awt.Color statusFg) {
        this.bg = bg; this.panel = panel; this.text = text; this.subtleText = subtleText; this.border = border;
        this.stripe = stripe; this.headerBg = headerBg; this.headerFg = headerFg; this.selBg = selBg; this.selFg = selFg;
        this.accent = accent; this.secondary = secondary; this.statusBg = statusBg; this.statusFg = statusFg;
    }
}
private static final class Palettes {
    // Claro azulado (actual)
    static final Palette SKY_LIGHT = new Palette(
        c(0xF9FAFB), c(0xFFFFFF), c(0x111827), c(0x6B7280), c(0xE5E7EB), c(0xF3F4F6),
        c(0x1F2937), c(0xFFFFFF), c(0x3B82F6), c(0xFFFFFF), c(0x2563EB), c(0x6B7280),
        c(0x111827), c(0xE5E7EB)
    );
    // Claro esmeralda
    static final Palette EMERALD_LIGHT = new Palette(
        c(0xF8FAF9), c(0xFFFFFF), c(0x0B1F17), c(0x5B7066), c(0xDDE5E1), c(0xF0F4F2),
        c(0x0B1F17), c(0xFFFFFF), c(0x10B981), c(0xFFFFFF), c(0x059669), c(0x6B7280),
        c(0x0B1F17), c(0xDDE5E1)
    );
    // Oscuro grafito
    static final Palette GRAPHITE_DARK = new Palette(
        c(0x0F172A), c(0x111827), c(0xE5E7EB), c(0x9CA3AF), c(0x1F2937), c(0x0B1220),
        c(0x0B1220), c(0xE5E7EB), c(0x3B82F6), c(0xFFFFFF), c(0x60A5FA), c(0x4B5563),
        c(0x0B1220), c(0x9CA3AF)
    );
    private static java.awt.Color c(int hex) { return new java.awt.Color(hex); }
}


    
    public FrmTabula() {
        initComponents();
        personalizaUI();
        wireEvents();
    }
    
    // ===== Campos auxiliares =====
private javax.swing.table.DefaultTableModel model;
private double ymax, ymin, xmax, xmin;

// ===== Renderer numérico (6 decimales, alineado a la derecha) =====
static class DecimalRenderer extends javax.swing.table.DefaultTableCellRenderer {
    private final java.text.DecimalFormat df = new java.text.DecimalFormat("0.000000");
    private final Palette p;
    DecimalRenderer(Palette p) { this.p = p; setHorizontalAlignment(RIGHT); setBorder(
        javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)); }
    @Override
    public java.awt.Component getTableCellRendererComponent(
            javax.swing.JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {
        var cpt = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (isSelected) {
            cpt.setBackground(p.selBg); cpt.setForeground(p.selFg);
        } else {
            cpt.setBackground((row % 2 == 0) ? p.panel : p.stripe);
            cpt.setForeground(p.text);
        }
        if (value instanceof Number n) setText(df.format(n.doubleValue()));
        else if (value == null) { setText("—"); cpt.setBackground(p.border); setHorizontalAlignment(CENTER); }
        return cpt;
    }
}



// ===== Personalización visual y defaults =====
private void personalizaUI() {
    setTitle("Tabulación de Funciones");
    setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);

    // Icono (opcional)
    try { setIconImage(java.awt.Toolkit.getDefaultToolkit().createImage("icon.png")); } catch (Exception ignored) {}

    // ===== Fondo y contenedores principales (paleta) =====
    getContentPane().setBackground(P.bg);
    getRootPane().setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

    JPanelTodoElCodigo.setBackground(P.panel);
    JPanelTodoElCodigo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
        javax.swing.BorderFactory.createLineBorder(P.border, 1),
        javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16)
    ));

    // ===== Título y etiquetas =====
    jLabel5.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
    jLabel5.setForeground(P.text);
    for (var lbl : new javax.swing.JLabel[]{jLabel1, jLabel2, jLabel3, jLabel4}) {
        lbl.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 18));
        lbl.setForeground(P.statusFg);      // claro sobre fondo oscuro
        lbl.setOpaque(false);
        lbl.setForeground(P.subtleText);
    }

    // ===== Combo de funciones =====
    cmbFunciones.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{
        "f(x) = 4x³ - 6x² + 7x - 2.3",
        "g(x) = x |cos(x)| - 5"
    }));
    cmbFunciones.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
    cmbFunciones.setForeground(P.text);
    cmbFunciones.setBackground(P.panel);
    cmbFunciones.setBorder(javax.swing.BorderFactory.createLineBorder(P.border, 1));
    cmbFunciones.setToolTipText("Selecciona la función a tabular");

    // ===== TextFields: estilo + focus =====
    for (var campo : new javax.swing.JTextField[]{txtXi, txtXf, txtIncx}) {
        campo.setFont(new java.awt.Font("Consolas", java.awt.Font.PLAIN, 13));
        campo.setForeground(P.text);
        campo.setBackground(P.panel);
        campo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(P.border, 1),
            javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                campo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(P.accent, 2),
                    javax.swing.BorderFactory.createEmptyBorder(7, 11, 7, 11)
                ));
            }
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                campo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(P.border, 1),
                    javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)
                ));
            }
        });
    }

    // ===== Botones =====
    estilizarBoton(btnTabular, P.accent, java.awt.Color.WHITE, "Tabular");
    estilizarBoton(btnLimpiar, P.secondary, java.awt.Color.WHITE, "Limpiar");

    // ===== Checkbox =====
    ckbRangos.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 18));
    ckbRangos.setForeground(P.subtleText);
    ckbRangos.setBackground(P.panel);
    ckbRangos.setText("Usar rangos sugeridos para g(x)");

    // ===== Tabla =====
    // 🚫 ¡NO configurar aquí! (modelo, header, renderers, ni scroll)
    //    Deja toda la config de la tabla dentro de configurarTablaModerna():
    configurarTablaModerna();

    // ===== Barra de estado =====
    lblEstado.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 24));
    lblEstado.setForeground(P.text);          // texto oscuro visible en fondo claro
    lblEstado.setOpaque(false);               // no necesitamos fondo propio
    lblEstado.setEnabled(true);               // por si acaso estaba deshabilitada
    lblEstado.setText("Listo para tabular funciones");


    // ===== Valores por defecto =====
    txtXi.setText("0.0");
    txtXf.setText("1.0");
    txtIncx.setText("0.1");
    
    btnLimpiar.setEnabled(false);

    // Enter dispara Tabular
    getRootPane().setDefaultButton(btnTabular);

    // Tamaño y centrado
    setSize(800, 600);
    setLocationRelativeTo(null);
}

private void estilizarBoton(javax.swing.JButton boton, java.awt.Color bgColor, 
                               java.awt.Color fgColor, String texto) {
        if (boton == null) return;
        
        boton.setText(texto);
        boton.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        boton.setBackground(bgColor);
        boton.setForeground(fgColor);
        boton.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 20, 12, 20));
        boton.setFocusPainted(false);
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        
        // Efectos hover
        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                boton.setBackground(bgColor.brighter());
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                boton.setBackground(bgColor);
            }
        });
    }

private void configurarTablaModerna() {
    // 1) Modelo con encabezados X y Y (no editable)
    model = new javax.swing.table.DefaultTableModel(new Object[]{"X", "Y"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
        @Override public Class<?> getColumnClass(int col) { return Double.class; }
    };

    // 2) Crear columnas DESDE el modelo (clave si NetBeans dejó el model vacío)
    tblTabulacionFunciones.setAutoCreateColumnsFromModel(true);
    tblTabulacionFunciones.setModel(model);
    tblTabulacionFunciones.createDefaultColumnsFromModel();

    // 3) Apariencia general (usa la paleta P)
    tblTabulacionFunciones.setRowHeight(36);
    tblTabulacionFunciones.setShowVerticalLines(false);
    tblTabulacionFunciones.setShowHorizontalLines(true);
    tblTabulacionFunciones.setGridColor(P.border);
    tblTabulacionFunciones.setIntercellSpacing(new java.awt.Dimension(0, 1));
    tblTabulacionFunciones.setFillsViewportHeight(true);
    tblTabulacionFunciones.setSelectionBackground(P.selBg);
    tblTabulacionFunciones.setSelectionForeground(P.selFg);
    tblTabulacionFunciones.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

    // 4) CABECERA: renderer propio (opaco) para que SIEMPRE se vea el texto
    javax.swing.table.JTableHeader th = tblTabulacionFunciones.getTableHeader();
    th.setReorderingAllowed(false);
    th.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
        {   // config estática del renderer
            setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            setOpaque(true);
            setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, P.border));
            setFont(getFont().deriveFont(java.awt.Font.BOLD, 13f));
        }
        @Override
        public java.awt.Component getTableCellRendererComponent(
                javax.swing.JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setText(value == null ? "" : value.toString());
            setBackground(P.headerBg);    // <- pintamos el fondo (Nimbus ya no lo “borra”)
            setForeground(P.headerFg);    // <- y el color del texto
            return this;
        }
    });

    // 5) Columnas: anchos + renderer de celdas (zebra + 6 decimales)
    var cm = tblTabulacionFunciones.getColumnModel();
    cm.getColumn(0).setPreferredWidth(140); // X
    cm.getColumn(1).setPreferredWidth(140); // Y
    var bodyRenderer = new DecimalRenderer(P);
    cm.getColumn(0).setCellRenderer(bodyRenderer);
    cm.getColumn(1).setCellRenderer(bodyRenderer);

    // 6) ScrollPane (borde y fondo)
    jScrollPane1.setViewportView(tblTabulacionFunciones);
    jScrollPane1.setColumnHeaderView(th);
    jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(P.border));
    jScrollPane1.getViewport().setBackground(P.panel);

    // 7) Refrescar por si el GUI builder dejó algo raro
    th.revalidate();
    th.repaint();
}

// ===== Eventos =====
private void wireEvents() {
    btnTabular.addActionListener(e -> tabularActual());
        btnLimpiar.addActionListener(e -> limpiar());

        cmbFunciones.addActionListener(e -> {
            boolean esG = cmbFunciones.getSelectedIndex() == 1;
            ckbRangos.setEnabled(esG);
            if (!esG) { // f(x)
                ckbRangos.setSelected(false);
                habilitaCampos(true);
                txtXi.setText("0.0"); txtXf.setText("1.0"); txtIncx.setText("0.1");
            } else { // g(x)
                if (ckbRangos.isSelected()) setRangosSugeridosG();
            }
        });
        
        ckbRangos.addActionListener(e -> {
            if (ckbRangos.isSelected()) {
                setRangosSugeridosG();
                habilitaCampos(false);
                txtIncx.setEnabled(true);
            } else {
                habilitaCampos(true);
            }
        });
}

private void habilitaCampos(boolean enabled) {
    txtXi.setEnabled(enabled);
    txtXf.setEnabled(enabled);
    txtIncx.setEnabled(true);
}

private void setRangosSugeridosG() {
    // Primer tramo por defecto
    txtXi.setText("-3.0");
    txtXf.setText("-2.0");
    txtIncx.setText("0.1");
}

// ===== Lógica de tabulación =====
private void tabularActual() {
    // Feedback visual de inicio
        btnTabular.setText("Calculando...");
        btnTabular.setEnabled(false);
        lblEstado.setText("Procesando función...");

        // Timer para simular procesamiento (opcional, para UX)
        javax.swing.Timer timer = new javax.swing.Timer(100, null);
        timer.addActionListener(e -> {
            timer.stop();
            ejecutarTabulacion();
            btnTabular.setText("Tabular");
            btnTabular.setEnabled(true);
        });
        timer.start();
}

private void ejecutarTabulacion() {
        // Limpiar estado/tabla
        model.setRowCount(0);
        ymax = -Double.MAX_VALUE; ymin = Double.MAX_VALUE;
        xmax = 0.0; xmin = 0.0;

        java.util.function.DoubleUnaryOperator f;
        boolean esG = (cmbFunciones.getSelectedIndex() == 1);
        if (esG) {
            f = (x) -> x * Math.abs(Math.cos(x)) - 5;
        } else {
            f = (x) -> 4*Math.pow(x,3) - 6*Math.pow(x,2) + 7*x - 2.3;
        }

        try {
            if (esG && ckbRangos.isSelected()) {
                // Tabula dos tramos: [-3,-2] y [2,3]
                agregaTramo(f, -3.0, -2.0, 0.1);
                agregaSeparador();
                agregaTramo(f,  2.0,  3.0, 0.1);
            } else {
                double xi  = Double.parseDouble(txtXi.getText().trim());
                double xf  = Double.parseDouble(txtXf.getText().trim());
                double inc = Double.parseDouble(txtIncx.getText().trim());
                if (inc <= 0 || xi > xf) {
                    mostrarError("Error en parámetros", 
                               "Verifica que X Incremento > 0 y que X Inicial ≤ X Final.");
                    return;
                }
                agregaTramo(f, xi, xf, inc);
            }

            // Estado final con emojis y formato mejorado
            int totalPuntos = model.getRowCount();
            lblEstado.setText(String.format(
                "%d puntos |Máx: (%.3f, %.3f) | Mín: (%.3f, %.3f)",
                totalPuntos, xmax, ymax, xmin, ymin
            ));
            
        } catch (NumberFormatException ex) {
            mostrarError("Error de formato", 
                       "Introduce valores numéricos válidos (usa punto decimal).");
        }
        
        btnLimpiar.setEnabled(model.getRowCount() > 0);
        
        autoAjustarColumnas(tblTabulacionFunciones, 16);

    }

private void autoAjustarColumnas(javax.swing.JTable table, int margin) {
    var cm = table.getColumnModel();
    for (int col = 0; col < table.getColumnCount(); col++) {
        int width = table.getTableHeader().getDefaultRenderer()
            .getTableCellRendererComponent(table, table.getColumnName(col), false, false, -1, col)
            .getPreferredSize().width;
        for (int row = 0; row < table.getRowCount(); row++) {
            var r = table.getCellRenderer(row, col);
            var c = r.getTableCellRendererComponent(table, table.getValueAt(row, col), false, false, row, col);
            width = Math.max(width, c.getPreferredSize().width);
        }
        width += margin;
        cm.getColumn(col).setPreferredWidth(width);
    }
}


private void mostrarError(String titulo, String mensaje) {
        javax.swing.JOptionPane.showMessageDialog(this, mensaje, titulo, 
                                                javax.swing.JOptionPane.ERROR_MESSAGE);
        lblEstado.setText("Error en los datos ingresados");
    }

private void agregaTramo(java.util.function.DoubleUnaryOperator f, double xi, double xf, double inc) {
    for (double x = xi; x <= xf + 1e-12; x += inc) {
            double y = f.applyAsDouble(x);
            model.addRow(new Object[]{x, y});
            if (y > ymax) { ymax = y; xmax = x; }
            if (y < ymin) { ymin = y; xmin = x; }
        }
}

private void agregaSeparador() {
    model.addRow(new Object[]{null, null}); // fila en blanco entre tramos
}

private void limpiar() {
    model.setRowCount(0);
        lblEstado.setText("Tabla limpiada - Listo para nueva tabulacion");
        
        // Animación sutil de confirmación
        javax.swing.Timer timer = new javax.swing.Timer(2000, e -> 
            lblEstado.setText("Listo para tabular funciones"));
        timer.setRepeats(false);
        timer.start();
        btnLimpiar.setEnabled(false);

}


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        JPanelTodoElCodigo = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        cmbFunciones = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        txtXi = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtXf = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtIncx = new javax.swing.JTextField();
        btnTabular = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        ckbRangos = new javax.swing.JCheckBox();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTabulacionFunciones = new javax.swing.JTable();
        jLabel5 = new javax.swing.JLabel();
        lblEstado = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        JPanelTodoElCodigo.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel1.setText("Funcion");

        cmbFunciones.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "f(x) = 4x^3 - 6x^2 + 7x - 2.3", "g(x) = x |cos(x)| - 5", " " }));
        cmbFunciones.setToolTipText("Selecciona la función a tabular");
        cmbFunciones.setName(""); // NOI18N
        cmbFunciones.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFuncionesActionPerformed(evt);
            }
        });

        jLabel2.setText("X Inicial");

        txtXi.setText("jTextField1");

        jLabel3.setText("X Final");

        txtXf.setText("jTextField1");

        jLabel4.setText("X Incremento");

        txtIncx.setText("jTextField1");

        btnTabular.setMnemonic('T');
        btnTabular.setText("Tabular");
        btnTabular.setToolTipText("Genera la tabla con los parámetros actuales");

        btnLimpiar.setMnemonic('T');
        btnLimpiar.setText("Limpiar");
        btnLimpiar.setToolTipText("Limpia la tabla");

        ckbRangos.setText("Usar rangos sugeridos para g(x)");
        ckbRangos.setToolTipText("Tabula g(x) en tramos sugeridos [-3,-2] y [2,3]");

        tblTabulacionFunciones.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "X", "Y"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblTabulacionFunciones.setAlignmentX(120.0F);
        tblTabulacionFunciones.setAlignmentY(140.0F);
        tblTabulacionFunciones.setCellSelectionEnabled(true);
        jScrollPane1.setViewportView(tblTabulacionFunciones);

        jLabel5.setText("Tabulacion de funciones");

        lblEstado.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lblEstado.setText("Estado");

        javax.swing.GroupLayout JPanelTodoElCodigoLayout = new javax.swing.GroupLayout(JPanelTodoElCodigo);
        JPanelTodoElCodigo.setLayout(JPanelTodoElCodigoLayout);
        JPanelTodoElCodigoLayout.setHorizontalGroup(
            JPanelTodoElCodigoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(JPanelTodoElCodigoLayout.createSequentialGroup()
                .addGroup(JPanelTodoElCodigoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(JPanelTodoElCodigoLayout.createSequentialGroup()
                        .addGroup(JPanelTodoElCodigoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(JPanelTodoElCodigoLayout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(JPanelTodoElCodigoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel1)
                                    .addComponent(cmbFunciones, javax.swing.GroupLayout.PREFERRED_SIZE, 226, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(JPanelTodoElCodigoLayout.createSequentialGroup()
                                        .addGap(28, 28, 28)
                                        .addGroup(JPanelTodoElCodigoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(ckbRangos)
                                            .addGroup(JPanelTodoElCodigoLayout.createSequentialGroup()
                                                .addGroup(JPanelTodoElCodigoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                    .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addGroup(JPanelTodoElCodigoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                    .addComponent(txtXi, javax.swing.GroupLayout.Alignment.TRAILING)
                                                    .addComponent(txtIncx, javax.swing.GroupLayout.Alignment.TRAILING)
                                                    .addComponent(txtXf, javax.swing.GroupLayout.Alignment.TRAILING)))))))
                            .addGroup(JPanelTodoElCodigoLayout.createSequentialGroup()
                                .addGap(85, 85, 85)
                                .addGroup(JPanelTodoElCodigoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(btnLimpiar)
                                    .addComponent(btnTabular))))
                        .addGap(71, 71, 71)
                        .addGroup(JPanelTodoElCodigoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 353, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, JPanelTodoElCodigoLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(lblEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 920, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        JPanelTodoElCodigoLayout.setVerticalGroup(
            JPanelTodoElCodigoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(JPanelTodoElCodigoLayout.createSequentialGroup()
                .addGroup(JPanelTodoElCodigoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(JPanelTodoElCodigoLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 339, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(JPanelTodoElCodigoLayout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbFunciones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(JPanelTodoElCodigoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(txtXi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(JPanelTodoElCodigoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(txtXf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(JPanelTodoElCodigoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4)
                            .addComponent(txtIncx, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(btnTabular)
                        .addGap(18, 18, 18)
                        .addComponent(btnLimpiar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(ckbRangos, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(18, 18, 18)
                .addComponent(lblEstado)
                .addGap(74, 74, 74))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(JPanelTodoElCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 886, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(JPanelTodoElCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 488, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 112, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void cmbFuncionesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFuncionesActionPerformed

    }//GEN-LAST:event_cmbFuncionesActionPerformed

    
public static void main(String[] args) {
     Thread.setDefaultUncaughtExceptionHandler((t, e) -> showCrash(e));
    try {
        // Nimbus + UIManager que ya tenías
        for (javax.swing.UIManager.LookAndFeelInfo info :
                javax.swing.UIManager.getInstalledLookAndFeels()) {
            if ("Nimbus".equals(info.getName())) {
                javax.swing.UIManager.setLookAndFeel(info.getClassName());
                break;
            }
        }
        javax.swing.UIManager.put("control",                 new java.awt.Color(0xF9FAFB));
        javax.swing.UIManager.put("nimbusLightBackground",   java.awt.Color.WHITE);
        javax.swing.UIManager.put("nimbusBlueGrey",          new java.awt.Color(0xE5E7EB));
        javax.swing.UIManager.put("nimbusSelectionBackground", new java.awt.Color(0x3B82F6));
        javax.swing.UIManager.put("text",                    new java.awt.Color(0x374151));
        javax.swing.UIManager.put("nimbusBase",              new java.awt.Color(0x1F2937));
        javax.swing.UIManager.put("nimbusFocus",             new java.awt.Color(0x3B82F6));

        javax.swing.SwingUtilities.invokeLater(() -> new FrmTabula().setVisible(true));
    } catch (Throwable e) { showCrash(e); }
}

private static void showCrash(Throwable e) {
    e.printStackTrace(); // si hay consola
    try {
        var sw = new java.io.StringWriter();
        e.printStackTrace(new java.io.PrintWriter(sw));
        javax.swing.JOptionPane.showMessageDialog(
            null, sw.toString(), "Error al iniciar", javax.swing.JOptionPane.ERROR_MESSAGE
        );
    } catch (Throwable ignored) {}
}

// helper para fuente global (déjalo justo debajo del main)
private static void setUIFont(javax.swing.plaf.FontUIResource f) {
        var defaults = javax.swing.UIManager.getDefaults();
        var keys = defaults.keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = defaults.get(key);
            if (value instanceof javax.swing.plaf.FontUIResource) {
                javax.swing.UIManager.put(key, f);
            }
        }
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel JPanelTodoElCodigo;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnTabular;
    private javax.swing.JCheckBox ckbRangos;
    private javax.swing.JComboBox<String> cmbFunciones;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JTable tblTabulacionFunciones;
    private javax.swing.JTextField txtIncx;
    private javax.swing.JTextField txtXf;
    private javax.swing.JTextField txtXi;
    // End of variables declaration//GEN-END:variables
}
