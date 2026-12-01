package vista;

import controlador.ControladorTarifas;
import modelo.Opcion;
import modelo.Sesion;

/** Formulario JFrame editable en la pestaña Diseño de Apache NetBeans. */
public class FrmTarifas extends javax.swing.JFrame {
    private final ControladorTarifas controlador = new ControladorTarifas();
    private final Sesion sesion;
    private java.util.ArrayList<Opcion> destinos;
    private java.util.ArrayList<Opcion> tipos;

    public FrmTarifas() {
        this(null);
    }

    public FrmTarifas(Sesion sesion) {
        this.sesion = sesion;
        initComponents();
        setLocationRelativeTo(null);
        if (java.beans.Beans.isDesignTime()) return;
        boolean administrador = sesion != null && sesion.esAdministrador();
        btnGuardar.setEnabled(administrador);
        lblTitulo.setText(administrador ? "Administración de tarifas" : "Tarifas y recargos");
        lblAviso.setText(administrador
                ? "Edite las celdas numéricas y pulse Guardar cambios. Valores académicos en COP."
                : "Modo consulta: solo el administrador puede modificar las tarifas.");
        cargarTarifas();
    }

    private void cargarTarifas() {
        try {
            final boolean editable = sesion != null && sesion.esAdministrador();
            javax.swing.table.DefaultTableModel ciudades = new javax.swing.table.DefaultTableModel(
                    new String[]{"Ciudad", "Tarifa base por unidad COP", "Kilo adicional COP"}, 0) {
                @Override public boolean isCellEditable(int fila, int columna) { return editable && columna > 0; }
            };
            destinos = controlador.destinos();
            for (int i = 0; i < destinos.size(); i++) {
                Opcion d = destinos.get(i);
                ciudades.addRow(new Object[]{d.nombre, Formato.declarado(d.tarifaBaseCentavos), Formato.declarado(d.tarifaKgCentavos)});
            }
            tblDestinos.setModel(ciudades);
            javax.swing.table.DefaultTableModel clases = new javax.swing.table.DefaultTableModel(
                    new String[]{"Tipo de mercancía", "Recargo %"}, 0) {
                @Override public boolean isCellEditable(int fila, int columna) { return editable && columna == 1; }
            };
            tipos = controlador.tipos();
            for (int i = 0; i < tipos.size(); i++) clases.addRow(new Object[]{tipos.get(i).nombre, tipos.get(i).recargoPorcentaje});
            tblTipos.setModel(clases);
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(), "Revisar tarifas", javax.swing.JOptionPane.WARNING_MESSAGE);
        }
    }

    private void guardarCambios() {
        try {
            if (tblDestinos.isEditing()) tblDestinos.getCellEditor().stopCellEditing();
            if (tblTipos.isEditing()) tblTipos.getCellEditor().stopCellEditing();
            java.util.ArrayList<Opcion> nuevosDestinos = new java.util.ArrayList<Opcion>();
            for (int i = 0; i < destinos.size(); i++) {
                Opcion actual = destinos.get(i);
                Opcion nuevo = new Opcion(actual.id, actual.nombre);
                nuevo.tarifaBaseCentavos = controlador.leerValorCop(
                        tblDestinos.getValueAt(i, 1), "Tarifa base de " + actual.nombre);
                nuevo.tarifaKgCentavos = controlador.leerValorCop(
                        tblDestinos.getValueAt(i, 2), "Kilo adicional de " + actual.nombre);
                nuevosDestinos.add(nuevo);
            }
            java.util.ArrayList<Opcion> nuevosTipos = new java.util.ArrayList<Opcion>();
            for (int i = 0; i < tipos.size(); i++) {
                Opcion actual = tipos.get(i);
                Opcion nuevo = new Opcion(actual.id, actual.nombre);
                nuevo.recargoPorcentaje = controlador.leerPorcentaje(
                        tblTipos.getValueAt(i, 1), "Recargo de " + actual.nombre);
                nuevosTipos.add(nuevo);
            }
            controlador.actualizar(sesion, nuevosDestinos, nuevosTipos);
            cargarTarifas();
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Las tarifas y los recargos se guardaron correctamente.",
                    "Tarifas actualizadas", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se guardaron los cambios", javax.swing.JOptionPane.WARNING_MESSAGE);
        }
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        lblAviso = new javax.swing.JLabel();
        lblDestinos = new javax.swing.JLabel();
        tblDestinos = new javax.swing.JTable();
        scrolltblDestinos = new javax.swing.JScrollPane();
        lblTipos = new javax.swing.JLabel();
        tblTipos = new javax.swing.JTable();
        scrolltblTipos = new javax.swing.JScrollPane();
        lblFormula1 = new javax.swing.JLabel();
        lblFormula2 = new javax.swing.JLabel();
        btnGuardar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(2);
        setTitle("Administración de tarifas");
        setPreferredSize(new java.awt.Dimension(780, 570));
        setResizable(false);
        getContentPane().setLayout(null);
        lblTitulo.setName("lblTitulo");
        lblTitulo.setText("Administración de tarifas");
        lblTitulo.setFont(new java.awt.Font("Dialog", 1, 18));
        getContentPane().add(lblTitulo);
        lblTitulo.setBounds(20, 12, 730, 28);
        lblAviso.setName("lblAviso");
        lblAviso.setText("El administrador puede editar los valores académicos de este tarifario.");
        getContentPane().add(lblAviso);
        lblAviso.setBounds(20, 49, 730, 22);
        lblDestinos.setName("lblDestinos");
        lblDestinos.setText("Tarifa base por unidad y valor del kilo adicional");
        lblDestinos.setFont(new java.awt.Font("Dialog", 1, 14));
        getContentPane().add(lblDestinos);
        lblDestinos.setBounds(20, 81, 730, 22);
        tblDestinos.setName("tblDestinos");
        tblDestinos.setModel(Formato.modelo(new String[]{"Ciudad", "Tarifa base por unidad COP", "Kilo adicional COP"}));
        scrolltblDestinos.setViewportView(tblDestinos);
        getContentPane().add(scrolltblDestinos);
        scrolltblDestinos.setBounds(20, 111, 730, 125);
        lblTipos.setName("lblTipos");
        lblTipos.setText("Recargo según tipo de mercancía");
        lblTipos.setFont(new java.awt.Font("Dialog", 1, 14));
        getContentPane().add(lblTipos);
        lblTipos.setBounds(20, 252, 730, 22);
        tblTipos.setName("tblTipos");
        tblTipos.setModel(Formato.modelo(new String[]{"Tipo de mercancía", "Recargo sobre el flete"}));
        scrolltblTipos.setViewportView(tblTipos);
        getContentPane().add(scrolltblTipos);
        scrolltblTipos.setBounds(20, 282, 730, 105);
        lblFormula1.setName("lblFormula1");
        lblFormula1.setText("Cada unidad cubre 30 kg. Excedente = máx(0, peso total - unidades × 30 kg).");
        getContentPane().add(lblFormula1);
        lblFormula1.setBounds(20, 402, 730, 22);
        lblFormula2.setName("lblFormula2");
        lblFormula2.setText("Flete = (unidades × base + excedente × kilo adicional) × recargo. Seguro = 1 %.");
        getContentPane().add(lblFormula2);
        lblFormula2.setBounds(20, 430, 730, 22);
        btnGuardar.setName("btnGuardar");
        btnGuardar.setText("Guardar cambios");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });
        getContentPane().add(btnGuardar);
        btnGuardar.setBounds(20, 479, 220, 32);
        btnVolver.setName("btnVolver");
        btnVolver.setText("Volver al menú");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });
        getContentPane().add(btnVolver);
        btnVolver.setBounds(590, 479, 160, 32);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        dispose();
    }//GEN-LAST:event_btnVolverActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardarCambios();
    }//GEN-LAST:event_btnGuardarActionPerformed

    /** Ejecutar archivo también permite probar este JFrame por separado. */
    public static void main(String[] args) {
        try { javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ex) { /* Se conserva la apariencia estándar. */ }
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override public void run() {
                new FrmTarifas().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JLabel lblAviso;
    private javax.swing.JLabel lblDestinos;
    private javax.swing.JLabel lblFormula1;
    private javax.swing.JLabel lblFormula2;
    private javax.swing.JLabel lblTipos;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JScrollPane scrolltblDestinos;
    private javax.swing.JScrollPane scrolltblTipos;
    private javax.swing.JTable tblDestinos;
    private javax.swing.JTable tblTipos;
    // End of variables declaration//GEN-END:variables
}
