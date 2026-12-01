package vista;

import controlador.ControladorSeguimiento;
import modelo.Envio;
import modelo.EstadoEnvio;
import modelo.Sesion;

/** Formulario JFrame editable en la pestaña Diseño de Apache NetBeans. */
public class FrmSeguimiento extends javax.swing.JFrame {
    private final ControladorSeguimiento controlador;
    private final Sesion sesion;

    public FrmSeguimiento() {
        this(null);
    }

    public FrmSeguimiento(Sesion sesion) {
        this.sesion = sesion;
        this.controlador = new ControladorSeguimiento(sesion);
        initComponents();
        setLocationRelativeTo(null);
        if (java.beans.Beans.isDesignTime()) return;
        if (sesion != null && sesion.esCliente()) {
            setTitle("Seguimiento de mis envíos");
            lblTitulo.setText("Consultar mis envíos");
        }
    }

    private void consultar() {
        try {
            if (txtGuia.getText().trim().isEmpty()) throw new IllegalArgumentException("Ingrese el número de guía.");
            Envio e = controlador.buscarGuia(txtGuia.getText());
            if (e == null) {
                limpiarResultados();
                String mensaje = sesion != null && sesion.esCliente()
                        ? "No se encontró esa guía entre los envíos asociados a su cuenta."
                        : "No se encontró esa guía.";
                javax.swing.JOptionPane.showMessageDialog(this, mensaje);
                return;
            }
            lblEstado.setText("Estado: " + Formato.textoEstado(e.estado) + " - " + e.guia);
            lblDetalle.setText("Remitente: " + e.remitente + "   Destinatario: " + e.destinatario);
            lblDestino.setText("Destino: " + e.ciudad + "   Unidades: " + e.unidades
                    + "   Peso total: " + Formato.peso(e.pesoGramos) + " kg   Total: "
                    + Formato.dinero(e.totalCentavos) + " COP");
            java.util.ArrayList<EstadoEnvio> eventos = controlador.historial(e.id);
            javax.swing.table.DefaultTableModel tabla = Formato.modelo(new String[]{"Fecha y hora Colombia", "Estado", "Observación"});
            for (int i = 0; i < eventos.size(); i++) {
                EstadoEnvio evento = eventos.get(i);
                tabla.addRow(new Object[]{evento.fecha.replace('T', ' '), Formato.textoEstado(evento.estado), evento.observacion});
            }
            tblHistorial.setModel(tabla);
            tblHistorial.getColumnModel().getColumn(0).setPreferredWidth(185);
            tblHistorial.getColumnModel().getColumn(2).setPreferredWidth(390);
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(), "Revisar guía", javax.swing.JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limpiarResultados() {
        lblEstado.setText("Estado:"); lblDetalle.setText("Remitente y destinatario:");
        lblDestino.setText("Destino, unidades, peso y valor:");
        tblHistorial.setModel(Formato.modelo(new String[]{"Fecha y hora Colombia", "Estado", "Observación"}));
    }

    private void limpiar() { txtGuia.setText(""); limpiarResultados(); txtGuia.requestFocusInWindow(); }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        lblGuia = new javax.swing.JLabel();
        txtGuia = new javax.swing.JTextField();
        btnConsultar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        lblEstado = new javax.swing.JLabel();
        lblDetalle = new javax.swing.JLabel();
        lblDestino = new javax.swing.JLabel();
        lblHistorial = new javax.swing.JLabel();
        tblHistorial = new javax.swing.JTable();
        scrolltblHistorial = new javax.swing.JScrollPane();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(2);
        setTitle("Seguimiento de envíos");
        setPreferredSize(new java.awt.Dimension(850, 530));
        setResizable(false);
        getContentPane().setLayout(null);
        lblTitulo.setName("lblTitulo");
        lblTitulo.setText("Consultar una guía");
        lblTitulo.setFont(new java.awt.Font("Dialog", 1, 18));
        getContentPane().add(lblTitulo);
        lblTitulo.setBounds(20, 12, 800, 28);
        lblGuia.setName("lblGuia");
        lblGuia.setText("Número de guía:");
        getContentPane().add(lblGuia);
        lblGuia.setBounds(20, 57, 135, 26);
        txtGuia.setName("txtGuia");
        txtGuia.setText("ENV-000001");
        txtGuia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtGuiaActionPerformed(evt);
            }
        });
        getContentPane().add(txtGuia);
        txtGuia.setBounds(160, 57, 340, 28);
        btnConsultar.setName("btnConsultar");
        btnConsultar.setText("Consultar");
        btnConsultar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConsultarActionPerformed(evt);
            }
        });
        getContentPane().add(btnConsultar);
        btnConsultar.setBounds(520, 57, 140, 28);
        btnLimpiar.setName("btnLimpiar");
        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });
        getContentPane().add(btnLimpiar);
        btnLimpiar.setBounds(680, 57, 140, 28);
        lblEstado.setName("lblEstado");
        lblEstado.setText("Estado:");
        getContentPane().add(lblEstado);
        lblEstado.setBounds(20, 103, 800, 24);
        lblDetalle.setName("lblDetalle");
        lblDetalle.setText("Remitente y destinatario:");
        getContentPane().add(lblDetalle);
        lblDetalle.setBounds(20, 135, 800, 24);
        lblDestino.setName("lblDestino");
        lblDestino.setText("Destino, unidades, peso y valor:");
        getContentPane().add(lblDestino);
        lblDestino.setBounds(20, 167, 800, 24);
        lblHistorial.setName("lblHistorial");
        lblHistorial.setText("Historial de estados");
        lblHistorial.setFont(new java.awt.Font("Dialog", 1, 14));
        getContentPane().add(lblHistorial);
        lblHistorial.setBounds(20, 208, 800, 24);
        tblHistorial.setName("tblHistorial");
        tblHistorial.setModel(Formato.modelo(new String[]{"Fecha y hora Colombia", "Estado", "Observación"}));
        scrolltblHistorial.setViewportView(tblHistorial);
        getContentPane().add(scrolltblHistorial);
        scrolltblHistorial.setBounds(20, 242, 800, 180);
        btnVolver.setName("btnVolver");
        btnVolver.setText("Volver al menú");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });
        getContentPane().add(btnVolver);
        btnVolver.setBounds(660, 452, 160, 32);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtGuiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtGuiaActionPerformed
        consultar();
    }//GEN-LAST:event_txtGuiaActionPerformed

    private void btnConsultarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConsultarActionPerformed
        consultar();
    }//GEN-LAST:event_btnConsultarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        dispose();
    }//GEN-LAST:event_btnVolverActionPerformed

    /** Ejecutar archivo también permite probar este JFrame por separado. */
    public static void main(String[] args) {
        try { javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ex) { /* Se conserva la apariencia estándar. */ }
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override public void run() {
                new FrmSeguimiento().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnConsultar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JLabel lblDestino;
    private javax.swing.JLabel lblDetalle;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblGuia;
    private javax.swing.JLabel lblHistorial;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JScrollPane scrolltblHistorial;
    private javax.swing.JTable tblHistorial;
    private javax.swing.JTextField txtGuia;
    // End of variables declaration//GEN-END:variables
}
