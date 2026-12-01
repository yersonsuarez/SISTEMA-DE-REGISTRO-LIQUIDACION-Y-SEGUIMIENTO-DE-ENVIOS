package vista;

import controlador.ControladorInformes;
import java.io.File;
import java.util.ArrayList;
import modelo.Envio;
import modelo.Opcion;

/** Informe consolidado agregado en la tercera entrega. */
public class FrmInformes extends javax.swing.JFrame {
    private final ControladorInformes controlador = new ControladorInformes();
    private ArrayList<Opcion> destinos = new ArrayList<Opcion>();
    private ControladorInformes.Resultado resultadoActual;

    public FrmInformes() {
        initComponents();
        setLocationRelativeTo(null);
        if (java.beans.Beans.isDesignTime()) return;
        cargarDestinos();
        consultar();
    }

    private void cargarDestinos() {
        try {
            destinos = controlador.destinos();
            cbDestino.removeAllItems();
            cbDestino.addItem("Todos los destinos");
            for (int i = 0; i < destinos.size(); i++) cbDestino.addItem(destinos.get(i).nombre);
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void consultar() {
        try {
            int iEstado = cbEstado.getSelectedIndex();
            String estado = iEstado <= 0 ? "" : Envio.ESTADOS[iEstado - 1];
            int iDestino = cbDestino.getSelectedIndex();
            int destinoId = iDestino <= 0 ? 0 : destinos.get(iDestino - 1).id;
            resultadoActual = controlador.consultar(estado, destinoId);

            javax.swing.table.DefaultTableModel modelo = Formato.modelo(
                    new String[]{"Guía", "Fecha", "Remitente", "Destinatario", "Unidades", "Destino", "Estado", "Total COP"});
            for (int i = 0; i < resultadoActual.envios.size(); i++) {
                Envio e = resultadoActual.envios.get(i);
                modelo.addRow(new Object[]{e.guia, e.fecha.replace('T', ' '), e.remitente,
                    e.destinatario, e.unidades, e.ciudad, Formato.textoEstado(e.estado), Formato.dinero(e.totalCentavos)});
            }
            tblInforme.setModel(modelo);
            tblInforme.setAutoCreateRowSorter(true);
            tblInforme.setRowHeight(24);
            int[] anchos = {100, 135, 165, 165, 70, 100, 100, 120};
            for (int i = 0; i < anchos.length; i++) {
                tblInforme.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
            }
            actualizarIndicador(lblCantidad,
                    resultadoActual.cantidad + " / " + resultadoActual.unidades,
                    "Envíos / unidades");
            actualizarIndicador(lblEntregados, String.valueOf(resultadoActual.entregados), "Entregados");
            actualizarIndicador(lblPendientes, String.valueOf(resultadoActual.pendientes()), "Pendientes");
            actualizarIndicador(lblValor, Formato.dinero(resultadoActual.totalCentavos), "Valor total");
            lblResultado.setText("Resultados mostrados: " + resultadoActual.cantidad);
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void actualizarIndicador(javax.swing.JLabel etiqueta, String valor, String titulo) {
        etiqueta.setText("<html><div style='text-align:center'><b style='font-size:16px'>"
                + valor + "</b><br>" + titulo + "</div></html>");
    }

    private void exportar() {
        if (resultadoActual == null || resultadoActual.envios.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "No hay registros para exportar.");
            return;
        }
        javax.swing.JFileChooser selector = new javax.swing.JFileChooser();
        selector.setDialogTitle("Guardar informe de envíos");
        selector.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivo CSV", "csv"));
        selector.setSelectedFile(new File("informe_envios.csv"));
        if (selector.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) return;
        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".csv")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".csv");
        }
        try {
            controlador.exportarCsv(archivo, resultadoActual.envios);
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Informe exportado correctamente en:\n" + archivo.getAbsolutePath());
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void mostrarError(Exception ex) {
        javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Revisar informe", javax.swing.JOptionPane.WARNING_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        lblEstado = new javax.swing.JLabel();
        cbEstado = new javax.swing.JComboBox<String>();
        lblDestino = new javax.swing.JLabel();
        cbDestino = new javax.swing.JComboBox<String>();
        btnAplicar = new javax.swing.JButton();
        btnExportar = new javax.swing.JButton();
        lblCantidad = new javax.swing.JLabel();
        lblEntregados = new javax.swing.JLabel();
        lblPendientes = new javax.swing.JLabel();
        lblValor = new javax.swing.JLabel();
        scrollInforme = new javax.swing.JScrollPane();
        tblInforme = new javax.swing.JTable();
        lblResultado = new javax.swing.JLabel();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Informe consolidado de envíos");
        setPreferredSize(new java.awt.Dimension(1100, 700));
        setResizable(false);
        getContentPane().setBackground(new java.awt.Color(246, 248, 251));
        getContentPane().setLayout(null);

        lblTitulo.setFont(new java.awt.Font("Dialog", 1, 21)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(24, 54, 93));
        lblTitulo.setText("Informe consolidado de envíos");
        getContentPane().add(lblTitulo);
        lblTitulo.setBounds(22, 14, 700, 30);

        lblSubtitulo.setForeground(new java.awt.Color(72, 87, 104));
        lblSubtitulo.setText("Filtre la operación por estado y destino y exporte los resultados a CSV");
        getContentPane().add(lblSubtitulo);
        lblSubtitulo.setBounds(22, 43, 800, 22);

        lblEstado.setText("Estado");
        getContentPane().add(lblEstado);
        lblEstado.setBounds(22, 79, 70, 26);

        cbEstado.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[] { "Todos los estados", "Registrado", "En tránsito", "En reparto", "Entregado" }));
        getContentPane().add(cbEstado);
        cbEstado.setBounds(88, 79, 175, 28);

        lblDestino.setText("Destino");
        getContentPane().add(lblDestino);
        lblDestino.setBounds(283, 79, 70, 26);

        cbDestino.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[] { "Todos los destinos" }));
        getContentPane().add(cbDestino);
        cbDestino.setBounds(350, 79, 185, 28);

        btnAplicar.setBackground(new java.awt.Color(0, 132, 128));
        btnAplicar.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnAplicar.setForeground(new java.awt.Color(255, 255, 255));
        btnAplicar.setText("Aplicar filtros");
        btnAplicar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAplicarActionPerformed(evt);
            }
        });
        getContentPane().add(btnAplicar);
        btnAplicar.setBounds(555, 78, 150, 30);

        btnExportar.setText("Exportar CSV");
        btnExportar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportarActionPerformed(evt);
            }
        });
        getContentPane().add(btnExportar);
        btnExportar.setBounds(720, 78, 150, 30);

        lblCantidad.setBackground(new java.awt.Color(231, 240, 248));
        lblCantidad.setForeground(new java.awt.Color(24, 54, 93));
        lblCantidad.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCantidad.setOpaque(true);
        lblCantidad.setText("0 Envíos");
        getContentPane().add(lblCantidad);
        lblCantidad.setBounds(22, 126, 245, 64);

        lblEntregados.setBackground(new java.awt.Color(231, 240, 248));
        lblEntregados.setForeground(new java.awt.Color(24, 54, 93));
        lblEntregados.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblEntregados.setOpaque(true);
        lblEntregados.setText("0 Entregados");
        getContentPane().add(lblEntregados);
        lblEntregados.setBounds(285, 126, 245, 64);

        lblPendientes.setBackground(new java.awt.Color(231, 240, 248));
        lblPendientes.setForeground(new java.awt.Color(24, 54, 93));
        lblPendientes.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPendientes.setOpaque(true);
        lblPendientes.setText("0 Pendientes");
        getContentPane().add(lblPendientes);
        lblPendientes.setBounds(548, 126, 245, 64);

        lblValor.setBackground(new java.awt.Color(231, 240, 248));
        lblValor.setForeground(new java.awt.Color(24, 54, 93));
        lblValor.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblValor.setOpaque(true);
        lblValor.setText("$ 0 Valor total");
        getContentPane().add(lblValor);
        lblValor.setBounds(811, 126, 245, 64);

        tblInforme.setModel(Formato.modelo(new String[]{"Guía", "Fecha", "Remitente", "Destinatario", "Unidades", "Destino", "Estado", "Total COP"}));
        scrollInforme.setViewportView(tblInforme);
        getContentPane().add(scrollInforme);
        scrollInforme.setBounds(22, 208, 1034, 390);

        lblResultado.setText("Resultados mostrados: 0");
        getContentPane().add(lblResultado);
        lblResultado.setBounds(22, 612, 500, 28);

        btnVolver.setText("Volver al menú");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });
        getContentPane().add(btnVolver);
        btnVolver.setBounds(896, 612, 160, 32);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAplicarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAplicarActionPerformed
        consultar();
    }//GEN-LAST:event_btnAplicarActionPerformed

    private void btnExportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarActionPerformed
        exportar();
    }//GEN-LAST:event_btnExportarActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        dispose();
    }//GEN-LAST:event_btnVolverActionPerformed

    public static void main(String args[]) {
        try { javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ex) { /* Se conserva la apariencia estándar. */ }
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override public void run() { new FrmInformes().setVisible(true); }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAplicar;
    private javax.swing.JButton btnExportar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cbDestino;
    private javax.swing.JComboBox<String> cbEstado;
    private javax.swing.JLabel lblCantidad;
    private javax.swing.JLabel lblDestino;
    private javax.swing.JLabel lblEntregados;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblPendientes;
    private javax.swing.JLabel lblResultado;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblValor;
    private javax.swing.JScrollPane scrollInforme;
    private javax.swing.JTable tblInforme;
    // End of variables declaration//GEN-END:variables
}
