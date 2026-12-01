package vista;

import controlador.ControladorClientes;
import modelo.Envio;
import modelo.Opcion;
import modelo.EstadoEnvio;

/** Formulario JFrame editable en la pestaña Diseño de Apache NetBeans. */
public class FrmClientes extends javax.swing.JFrame {
    private final ControladorClientes controlador = new ControladorClientes();


    public FrmClientes() {
        initComponents();
        setLocationRelativeTo(null);
        if (java.beans.Beans.isDesignTime()) return;
        cargarTabla();
    }

    private void cargarTabla() {
        try {
            java.util.ArrayList<Opcion> lista = controlador.clientes();
            javax.swing.table.DefaultTableModel modelo = Formato.modelo(new String[]{"Documento", "Nombre o razón social", "Teléfono", "Dirección"});
            for (int i = 0; i < lista.size(); i++) {
                Opcion c = lista.get(i);
                modelo.addRow(new Object[]{c.documento, c.nombre, c.telefono, c.direccion});
            }
            tblClientes.setModel(modelo); lblCantidad.setText("Clientes registrados: " + lista.size());
            tblClientes.getColumnModel().getColumn(1).setPreferredWidth(240);
            tblClientes.getColumnModel().getColumn(3).setPreferredWidth(230);
        } catch (Exception ex) { mostrarError(ex); }
    }

    private void agregarCliente() {
        try {
            controlador.agregarCliente(txtDocumento.getText(), txtNombre.getText(), txtTelefono.getText(), txtDireccion.getText());
            javax.swing.JOptionPane.showMessageDialog(this, "Cliente agregado correctamente.");
            limpiar(); cargarTabla();
        } catch (Exception ex) { mostrarError(ex); }
    }

    private void limpiar() {
        txtDocumento.setText(""); txtNombre.setText(""); txtTelefono.setText(""); txtDireccion.setText("");
        txtDocumento.requestFocusInWindow();
    }

    private void mostrarError(Exception ex) {
        String mensaje = ex.getMessage();
        if (mensaje != null && mensaje.contains("UNIQUE")) mensaje = "Ya existe un cliente con ese documento.";
        javax.swing.JOptionPane.showMessageDialog(this, mensaje, "Revisar información", javax.swing.JOptionPane.WARNING_MESSAGE);
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        lblDocumento = new javax.swing.JLabel();
        lblNombre = new javax.swing.JLabel();
        txtDocumento = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        lblTelefono = new javax.swing.JLabel();
        lblDireccion = new javax.swing.JLabel();
        txtTelefono = new javax.swing.JTextField();
        txtDireccion = new javax.swing.JTextField();
        btnAgregar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();
        tblClientes = new javax.swing.JTable();
        scrolltblClientes = new javax.swing.JScrollPane();
        lblCantidad = new javax.swing.JLabel();
        lblNota = new javax.swing.JLabel();

        setDefaultCloseOperation(2);
        setTitle("Clientes");
        setPreferredSize(new java.awt.Dimension(780, 520));
        setResizable(false);
        getContentPane().setLayout(null);
        lblTitulo.setName("lblTitulo");
        lblTitulo.setText("Datos de los clientes");
        lblTitulo.setFont(new java.awt.Font("Dialog", 1, 18));
        getContentPane().add(lblTitulo);
        lblTitulo.setBounds(20, 12, 730, 28);
        lblDocumento.setName("lblDocumento");
        lblDocumento.setText("Documento o NIT");
        getContentPane().add(lblDocumento);
        lblDocumento.setBounds(20, 52, 240, 20);
        lblNombre.setName("lblNombre");
        lblNombre.setText("Nombre completo o razón social");
        getContentPane().add(lblNombre);
        lblNombre.setBounds(285, 52, 465, 20);
        txtDocumento.setName("txtDocumento");
        getContentPane().add(txtDocumento);
        txtDocumento.setBounds(20, 74, 240, 28);
        txtNombre.setName("txtNombre");
        getContentPane().add(txtNombre);
        txtNombre.setBounds(285, 74, 465, 28);
        lblTelefono.setName("lblTelefono");
        lblTelefono.setText("Teléfono");
        getContentPane().add(lblTelefono);
        lblTelefono.setBounds(20, 113, 240, 20);
        lblDireccion.setName("lblDireccion");
        lblDireccion.setText("Dirección");
        getContentPane().add(lblDireccion);
        lblDireccion.setBounds(285, 113, 465, 20);
        txtTelefono.setName("txtTelefono");
        getContentPane().add(txtTelefono);
        txtTelefono.setBounds(20, 135, 240, 28);
        txtDireccion.setName("txtDireccion");
        getContentPane().add(txtDireccion);
        txtDireccion.setBounds(285, 135, 465, 28);
        btnAgregar.setName("btnAgregar");
        btnAgregar.setText("Agregar cliente");
        btnAgregar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarActionPerformed(evt);
            }
        });
        getContentPane().add(btnAgregar);
        btnAgregar.setBounds(20, 183, 150, 32);
        btnLimpiar.setName("btnLimpiar");
        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });
        getContentPane().add(btnLimpiar);
        btnLimpiar.setBounds(190, 183, 150, 32);
        btnActualizar.setName("btnActualizar");
        btnActualizar.setText("Actualizar lista");
        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarActionPerformed(evt);
            }
        });
        getContentPane().add(btnActualizar);
        btnActualizar.setBounds(360, 183, 160, 32);
        btnVolver.setName("btnVolver");
        btnVolver.setText("Volver al menú");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });
        getContentPane().add(btnVolver);
        btnVolver.setBounds(590, 183, 160, 32);
        tblClientes.setName("tblClientes");
        tblClientes.setModel(Formato.modelo(new String[]{"Documento", "Nombre o razón social", "Teléfono", "Dirección"}));
        scrolltblClientes.setViewportView(tblClientes);
        getContentPane().add(scrolltblClientes);
        scrolltblClientes.setBounds(20, 235, 730, 190);
        lblCantidad.setName("lblCantidad");
        lblCantidad.setText("Clientes: 0");
        getContentPane().add(lblCantidad);
        lblCantidad.setBounds(20, 437, 730, 22);
        lblNota.setName("lblNota");
        lblNota.setText("Catálogo de registro y consulta. El CRUD completo de esta entrega está en Envíos.");
        lblNota.setFont(new java.awt.Font("Dialog", 0, 11));
        getContentPane().add(lblNota);
        lblNota.setBounds(20, 463, 730, 20);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        agregarCliente();
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        cargarTabla();
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        dispose();
    }//GEN-LAST:event_btnVolverActionPerformed

    /** Ejecutar archivo también permite probar este JFrame por separado. */
    public static void main(String[] args) {
        try { javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ex) { /* Se conserva la apariencia estándar. */ }
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override public void run() {
                new FrmClientes().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JLabel lblCantidad;
    private javax.swing.JLabel lblDireccion;
    private javax.swing.JLabel lblDocumento;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblNota;
    private javax.swing.JLabel lblTelefono;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JScrollPane scrolltblClientes;
    private javax.swing.JTable tblClientes;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtDocumento;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}
