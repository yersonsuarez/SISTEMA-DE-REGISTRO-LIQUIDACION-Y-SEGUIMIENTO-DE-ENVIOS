package vista;

import controlador.ControladorEnvios;
import modelo.Envio;
import modelo.Opcion;
import modelo.EstadoEnvio;

/** Formulario JFrame editable en la pestaña Diseño de Apache NetBeans. */
public class FrmEnvios extends javax.swing.JFrame {
    private final ControladorEnvios controlador;
    private final modelo.Sesion sesion;
    private java.util.ArrayList<Opcion> clientes;
    private java.util.ArrayList<Opcion> destinos;
    private java.util.ArrayList<Opcion> tipos;
    private java.util.ArrayList<Envio> listado;
    private long idSeleccionado = 0;

    public FrmEnvios() {
        this(null);
    }

    public FrmEnvios(modelo.Sesion sesion) {
        this.sesion = sesion;
        this.controlador = new ControladorEnvios(sesion);
        initComponents();
        setLocationRelativeTo(null);
        if (java.beans.Beans.isDesignTime()) return;
        try {
            cargarCatalogos();
            limpiar();
            cargarTabla();
        } catch (Exception ex) {
            mostrarError(ex);
            btnAgregar.setEnabled(false);
        }
    }

    // 1. Cargar las opciones de la base de datos en los JComboBox.
    private void cargarCatalogos() throws java.sql.SQLException {
        clientes = controlador.clientes(); destinos = controlador.destinos(); tipos = controlador.tipos();
        cbRemitente.removeAllItems(); cbDestinatario.removeAllItems();
        cbDestino.removeAllItems(); cbTipo.removeAllItems();
        for (int i = 0; i < clientes.size(); i++) {
            Opcion c = clientes.get(i);
            cbRemitente.addItem(c.nombre + " - " + c.documento);
            cbDestinatario.addItem(c.nombre + " - " + c.documento);
        }
        for (int i = 0; i < destinos.size(); i++) cbDestino.addItem(destinos.get(i).nombre);
        for (int i = 0; i < tipos.size(); i++) cbTipo.addItem(tipos.get(i).nombre);
    }

    // 2. Consultar y mostrar los envíos en la JTable.
    private void cargarTabla() throws java.sql.SQLException {
        listado = controlador.listarEnvios(txtBuscar.getText());
        javax.swing.table.DefaultTableModel modelo = Formato.modelo(
            new String[]{"ID", "Guía", "Remitente", "Destinatario", "Unidades", "Destino", "Estado", "Total COP"});
        int totalUnidades = 0;
        for (int i = 0; i < listado.size(); i++) {
            Envio e = listado.get(i);
            totalUnidades += e.unidades;
            modelo.addRow(new Object[]{e.id, e.guia, e.remitente, e.destinatario,
                e.unidades, e.ciudad, Formato.textoEstado(e.estado), Formato.dinero(e.totalCentavos)});
        }
        tblEnvios.setModel(modelo);
        tblEnvios.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        int[] anchos = {35, 100, 170, 170, 70, 100, 105, 120};
        for (int i = 0; i < anchos.length; i++) tblEnvios.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        lblCantidad.setText("Envíos mostrados: " + listado.size() + " | Unidades: "
                + totalUnidades + " (hasta 500 envíos). Seleccione una fila para editar.");
    }

    private void limpiar() {
        idSeleccionado = 0;
        txtGuia.setText("Se genera al agregar"); txtUnidades.setText("1");
        txtPeso.setText("1"); txtDeclarado.setText("0");
        txtObservaciones.setText("");
        if (cbRemitente.getItemCount() > 0) cbRemitente.setSelectedIndex(0);
        if (cbDestinatario.getItemCount() > 0) cbDestinatario.setSelectedIndex(cbDestinatario.getItemCount() > 1 ? 1 : 0);
        if (cbDestino.getItemCount() > 0) cbDestino.setSelectedIndex(0);
        if (cbTipo.getItemCount() > 0) cbTipo.setSelectedIndex(0);
        cbEstado.setSelectedIndex(0); cbEstado.setEnabled(false);
        actualizarDireccion();
        lblFlete.setText(Formato.dinero(0)); lblSeguro.setText(Formato.dinero(0)); lblTotal.setText(Formato.dinero(0));
        btnAgregar.setEnabled(true); btnActualizar.setEnabled(false); btnEliminar.setEnabled(false);
        tblEnvios.clearSelection();
    }

    private void actualizarDireccion() {
        int i = cbDestinatario.getSelectedIndex();
        if (clientes != null && i >= 0 && i < clientes.size()) txtDireccion.setText(clientes.get(i).direccion);
    }

    private Envio leerFormulario() throws java.sql.SQLException {
        if (cbRemitente.getSelectedIndex() < 0 || cbDestinatario.getSelectedIndex() < 0
                || cbDestino.getSelectedIndex() < 0 || cbTipo.getSelectedIndex() < 0) {
            throw new IllegalArgumentException("Faltan datos de los catálogos. Revise el script 02.");
        }
        Envio e = new Envio();
        e.id = idSeleccionado;
        e.remitenteId = clientes.get(cbRemitente.getSelectedIndex()).id;
        e.destinatarioId = clientes.get(cbDestinatario.getSelectedIndex()).id;
        e.destinoId = destinos.get(cbDestino.getSelectedIndex()).id;
        e.tipoId = tipos.get(cbTipo.getSelectedIndex()).id;
        e.direccion = txtDireccion.getText(); e.observaciones = txtObservaciones.getText();
        e.estado = Envio.ESTADOS[cbEstado.getSelectedIndex()];
        // La vista lee campos; el controlador convierte, valida y coordina el cálculo.
        return controlador.preparar(e, txtUnidades.getText(), txtPeso.getText(), txtDeclarado.getText());
    }

    private void mostrarValores(Envio e) {
        lblFlete.setText(Formato.dinero(e.fleteCentavos));
        lblSeguro.setText(Formato.dinero(e.seguroCentavos));
        lblTotal.setText(Formato.dinero(e.totalCentavos));
    }

    private void calcular() {
        try { mostrarValores(leerFormulario()); }
        catch (Exception ex) { mostrarError(ex); }
    }

    // C del CRUD: Agregar usa INSERT.
    private void agregar() {
        try {
            String guia = controlador.agregarEnvio(leerFormulario());
            javax.swing.JOptionPane.showMessageDialog(this, "Envío " + guia + " agregado correctamente.");
            txtBuscar.setText(""); cargarTabla(); limpiar();
        } catch (Exception ex) { mostrarError(ex); }
    }

    // U del CRUD: Actualizar usa UPDATE sobre el ID de la fila seleccionada.
    private void actualizar() {
        if (idSeleccionado == 0) { javax.swing.JOptionPane.showMessageDialog(this, "Seleccione un envío."); return; }
        try {
            controlador.actualizarEnvio(leerFormulario());
            javax.swing.JOptionPane.showMessageDialog(this, "Envío actualizado correctamente.");
            cargarTabla(); limpiar();
        } catch (Exception ex) { mostrarError(ex); }
    }

    // D del CRUD: Eliminar solicita confirmación antes del DELETE.
    private void eliminar() {
        if (idSeleccionado == 0) { javax.swing.JOptionPane.showMessageDialog(this, "Seleccione un envío."); return; }
        int respuesta = javax.swing.JOptionPane.showConfirmDialog(this,
            "¿Eliminar " + txtGuia.getText() + " y su historial?", "Eliminar envío",
            javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.WARNING_MESSAGE);
        if (respuesta != javax.swing.JOptionPane.YES_OPTION) return;
        try {
            controlador.eliminarEnvio(idSeleccionado); cargarTabla(); limpiar();
            javax.swing.JOptionPane.showMessageDialog(this, "Envío eliminado correctamente.");
        } catch (Exception ex) { mostrarError(ex); }
    }

    // R del CRUD: Buscar usa SELECT. La tabla no se edita directamente.
    private void buscar() {
        try { cargarTabla(); limpiar(); }
        catch (Exception ex) { mostrarError(ex); }
    }

    private void seleccionarFila() {
        int fila = tblEnvios.getSelectedRow();
        if (fila < 0) return;
        Envio e = listado.get(tblEnvios.convertRowIndexToModel(fila));
        idSeleccionado = e.id; txtGuia.setText(e.guia);
        for (int i = 0; i < clientes.size(); i++) {
            if (clientes.get(i).id == e.remitenteId) cbRemitente.setSelectedIndex(i);
            if (clientes.get(i).id == e.destinatarioId) cbDestinatario.setSelectedIndex(i);
        }
        for (int i = 0; i < destinos.size(); i++) if (destinos.get(i).id == e.destinoId) cbDestino.setSelectedIndex(i);
        for (int i = 0; i < tipos.size(); i++) if (tipos.get(i).id == e.tipoId) cbTipo.setSelectedIndex(i);
        txtUnidades.setText(String.valueOf(e.unidades));
        txtPeso.setText(Formato.peso(e.pesoGramos)); txtDeclarado.setText(Formato.declarado(e.declaradoCentavos));
        txtDireccion.setText(e.direccion); txtObservaciones.setText(e.observaciones);
        for (int i = 0; i < Envio.ESTADOS.length; i++) if (Envio.ESTADOS[i].equals(e.estado)) cbEstado.setSelectedIndex(i);
        cbEstado.setEnabled(true); mostrarValores(e);
        btnAgregar.setEnabled(false); btnActualizar.setEnabled(true);
        btnEliminar.setEnabled(sesion != null && sesion.esAdministrador());
    }

    private void mostrarError(Exception ex) {
        javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(), "Revisar información", javax.swing.JOptionPane.WARNING_MESSAGE);
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        lblRemitente = new javax.swing.JLabel();
        lblDestinatario = new javax.swing.JLabel();
        cbRemitente = new javax.swing.JComboBox<String>();
        cbDestinatario = new javax.swing.JComboBox<String>();
        lblDestino = new javax.swing.JLabel();
        lblTipo = new javax.swing.JLabel();
        lblEstado = new javax.swing.JLabel();
        lblGuia = new javax.swing.JLabel();
        cbDestino = new javax.swing.JComboBox<String>();
        cbTipo = new javax.swing.JComboBox<String>();
        cbEstado = new javax.swing.JComboBox<String>();
        txtGuia = new javax.swing.JTextField();
        lblUnidades = new javax.swing.JLabel();
        lblPeso = new javax.swing.JLabel();
        lblDeclarado = new javax.swing.JLabel();
        lblDireccion = new javax.swing.JLabel();
        txtUnidades = new javax.swing.JTextField();
        txtPeso = new javax.swing.JTextField();
        txtDeclarado = new javax.swing.JTextField();
        txtDireccion = new javax.swing.JTextField();
        lblObservaciones = new javax.swing.JLabel();
        txtObservaciones = new javax.swing.JTextField();
        lblTituloFlete = new javax.swing.JLabel();
        lblFlete = new javax.swing.JLabel();
        lblTituloSeguro = new javax.swing.JLabel();
        lblSeguro = new javax.swing.JLabel();
        lblTituloTotal = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        btnCalcular = new javax.swing.JButton();
        btnAgregar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();
        lblBuscar = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        btnTodos = new javax.swing.JButton();
        tblEnvios = new javax.swing.JTable();
        scrolltblEnvios = new javax.swing.JScrollPane();
        lblCantidad = new javax.swing.JLabel();
        lblNota = new javax.swing.JLabel();

        setDefaultCloseOperation(2);
        setTitle("Gestión de envíos");
        setPreferredSize(new java.awt.Dimension(1000, 700));
        setResizable(false);
        getContentPane().setLayout(null);
        lblTitulo.setName("lblTitulo");
        lblTitulo.setText("Datos del envío");
        lblTitulo.setFont(new java.awt.Font("Dialog", 1, 18));
        getContentPane().add(lblTitulo);
        lblTitulo.setBounds(20, 12, 950, 28);
        lblRemitente.setName("lblRemitente");
        lblRemitente.setText("Remitente");
        getContentPane().add(lblRemitente);
        lblRemitente.setBounds(20, 48, 450, 20);
        lblDestinatario.setName("lblDestinatario");
        lblDestinatario.setText("Destinatario");
        getContentPane().add(lblDestinatario);
        lblDestinatario.setBounds(510, 48, 450, 20);
        cbRemitente.setName("cbRemitente");
        cbRemitente.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{}));
        getContentPane().add(cbRemitente);
        cbRemitente.setBounds(20, 70, 450, 28);
        cbDestinatario.setName("cbDestinatario");
        cbDestinatario.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{}));
        cbDestinatario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbDestinatarioActionPerformed(evt);
            }
        });
        getContentPane().add(cbDestinatario);
        cbDestinatario.setBounds(510, 70, 450, 28);
        lblDestino.setName("lblDestino");
        lblDestino.setText("Ciudad de destino");
        getContentPane().add(lblDestino);
        lblDestino.setBounds(20, 109, 225, 20);
        lblTipo.setName("lblTipo");
        lblTipo.setText("Tipo de mercancía");
        getContentPane().add(lblTipo);
        lblTipo.setBounds(265, 109, 225, 20);
        lblEstado.setName("lblEstado");
        lblEstado.setText("Estado");
        getContentPane().add(lblEstado);
        lblEstado.setBounds(510, 109, 210, 20);
        lblGuia.setName("lblGuia");
        lblGuia.setText("Guía");
        getContentPane().add(lblGuia);
        lblGuia.setBounds(740, 109, 220, 20);
        cbDestino.setName("cbDestino");
        cbDestino.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{}));
        getContentPane().add(cbDestino);
        cbDestino.setBounds(20, 131, 225, 28);
        cbTipo.setName("cbTipo");
        cbTipo.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{}));
        getContentPane().add(cbTipo);
        cbTipo.setBounds(265, 131, 225, 28);
        cbEstado.setName("cbEstado");
        cbEstado.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{"Registrado", "En tránsito", "En reparto", "Entregado"}));
        getContentPane().add(cbEstado);
        cbEstado.setBounds(510, 131, 210, 28);
        txtGuia.setName("txtGuia");
        txtGuia.setEditable(false);
        getContentPane().add(txtGuia);
        txtGuia.setBounds(740, 131, 220, 28);
        lblUnidades.setName("lblUnidades");
        lblUnidades.setText("Unidades");
        getContentPane().add(lblUnidades);
        lblUnidades.setBounds(20, 171, 100, 20);
        lblPeso.setName("lblPeso");
        lblPeso.setText("Peso total en kg");
        getContentPane().add(lblPeso);
        lblPeso.setBounds(140, 171, 125, 20);
        lblDeclarado.setName("lblDeclarado");
        lblDeclarado.setText("Valor declarado en COP");
        getContentPane().add(lblDeclarado);
        lblDeclarado.setBounds(285, 171, 200, 20);
        lblDireccion.setName("lblDireccion");
        lblDireccion.setText("Dirección de entrega");
        getContentPane().add(lblDireccion);
        lblDireccion.setBounds(505, 171, 455, 20);
        txtUnidades.setName("txtUnidades");
        txtUnidades.setText("1");
        getContentPane().add(txtUnidades);
        txtUnidades.setBounds(20, 193, 100, 28);
        txtPeso.setName("txtPeso");
        txtPeso.setText("1");
        getContentPane().add(txtPeso);
        txtPeso.setBounds(140, 193, 125, 28);
        txtDeclarado.setName("txtDeclarado");
        txtDeclarado.setText("0");
        getContentPane().add(txtDeclarado);
        txtDeclarado.setBounds(285, 193, 200, 28);
        txtDireccion.setName("txtDireccion");
        getContentPane().add(txtDireccion);
        txtDireccion.setBounds(505, 193, 455, 28);
        lblObservaciones.setName("lblObservaciones");
        lblObservaciones.setText("Observaciones (opcional)");
        getContentPane().add(lblObservaciones);
        lblObservaciones.setBounds(20, 232, 940, 20);
        txtObservaciones.setName("txtObservaciones");
        getContentPane().add(txtObservaciones);
        txtObservaciones.setBounds(20, 254, 940, 28);
        lblTituloFlete.setName("lblTituloFlete");
        lblTituloFlete.setText("Flete:");
        getContentPane().add(lblTituloFlete);
        lblTituloFlete.setBounds(20, 297, 55, 24);
        lblFlete.setName("lblFlete");
        lblFlete.setText("$ 0,00");
        lblFlete.setFont(new java.awt.Font("Dialog", 1, 13));
        getContentPane().add(lblFlete);
        lblFlete.setBounds(75, 297, 170, 24);
        lblTituloSeguro.setName("lblTituloSeguro");
        lblTituloSeguro.setText("Seguro:");
        getContentPane().add(lblTituloSeguro);
        lblTituloSeguro.setBounds(270, 297, 65, 24);
        lblSeguro.setName("lblSeguro");
        lblSeguro.setText("$ 0,00");
        lblSeguro.setFont(new java.awt.Font("Dialog", 1, 13));
        getContentPane().add(lblSeguro);
        lblSeguro.setBounds(335, 297, 170, 24);
        lblTituloTotal.setName("lblTituloTotal");
        lblTituloTotal.setText("Total:");
        getContentPane().add(lblTituloTotal);
        lblTituloTotal.setBounds(540, 297, 55, 24);
        lblTotal.setName("lblTotal");
        lblTotal.setText("$ 0,00");
        lblTotal.setFont(new java.awt.Font("Dialog", 1, 14));
        getContentPane().add(lblTotal);
        lblTotal.setBounds(595, 297, 185, 24);
        btnCalcular.setName("btnCalcular");
        btnCalcular.setText("Calcular valor");
        btnCalcular.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCalcularActionPerformed(evt);
            }
        });
        getContentPane().add(btnCalcular);
        btnCalcular.setBounds(800, 293, 160, 30);
        btnAgregar.setName("btnAgregar");
        btnAgregar.setText("Agregar");
        btnAgregar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarActionPerformed(evt);
            }
        });
        getContentPane().add(btnAgregar);
        btnAgregar.setBounds(20, 337, 125, 32);
        btnActualizar.setName("btnActualizar");
        btnActualizar.setText("Actualizar");
        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarActionPerformed(evt);
            }
        });
        getContentPane().add(btnActualizar);
        btnActualizar.setBounds(160, 337, 125, 32);
        btnEliminar.setName("btnEliminar");
        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });
        getContentPane().add(btnEliminar);
        btnEliminar.setBounds(300, 337, 125, 32);
        btnLimpiar.setName("btnLimpiar");
        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });
        getContentPane().add(btnLimpiar);
        btnLimpiar.setBounds(440, 337, 125, 32);
        btnVolver.setName("btnVolver");
        btnVolver.setText("Volver al menú");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });
        getContentPane().add(btnVolver);
        btnVolver.setBounds(800, 337, 160, 32);
        lblBuscar.setName("lblBuscar");
        lblBuscar.setText("Buscar:");
        getContentPane().add(lblBuscar);
        lblBuscar.setBounds(20, 385, 62, 26);
        txtBuscar.setName("txtBuscar");
        txtBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBuscarActionPerformed(evt);
            }
        });
        getContentPane().add(txtBuscar);
        txtBuscar.setBounds(85, 385, 540, 28);
        btnBuscar.setName("btnBuscar");
        btnBuscar.setText("Buscar");
        btnBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarActionPerformed(evt);
            }
        });
        getContentPane().add(btnBuscar);
        btnBuscar.setBounds(640, 385, 145, 28);
        btnTodos.setName("btnTodos");
        btnTodos.setText("Mostrar todos");
        btnTodos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTodosActionPerformed(evt);
            }
        });
        getContentPane().add(btnTodos);
        btnTodos.setBounds(800, 385, 160, 28);
        tblEnvios.setName("tblEnvios");
        tblEnvios.setModel(Formato.modelo(new String[]{"ID", "Guía", "Remitente", "Destinatario", "Unidades", "Destino", "Estado", "Total COP"}));
        tblEnvios.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblEnviosMouseClicked(evt);
            }
        });
        scrolltblEnvios.setViewportView(tblEnvios);
        getContentPane().add(scrolltblEnvios);
        scrolltblEnvios.setBounds(20, 428, 940, 185);
        lblCantidad.setName("lblCantidad");
        lblCantidad.setText("Envíos mostrados: 0");
        getContentPane().add(lblCantidad);
        lblCantidad.setBounds(20, 624, 530, 22);
        lblNota.setName("lblNota");
        lblNota.setText("Liquidación: mínimo facturable de 30 kg por unidad.");
        lblNota.setFont(new java.awt.Font("Dialog", 0, 11));
        getContentPane().add(lblNota);
        lblNota.setBounds(555, 624, 405, 22);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cbDestinatarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbDestinatarioActionPerformed
        actualizarDireccion();
    }//GEN-LAST:event_cbDestinatarioActionPerformed

    private void btnCalcularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCalcularActionPerformed
        calcular();
    }//GEN-LAST:event_btnCalcularActionPerformed

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        agregar();
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        actualizar();
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminar();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        dispose();
    }//GEN-LAST:event_btnVolverActionPerformed

    private void txtBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarActionPerformed
        buscar();
    }//GEN-LAST:event_txtBuscarActionPerformed

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        buscar();
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnTodosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTodosActionPerformed
        txtBuscar.setText(""); buscar();
    }//GEN-LAST:event_btnTodosActionPerformed

    private void tblEnviosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblEnviosMouseClicked
        seleccionarFila();
    }//GEN-LAST:event_tblEnviosMouseClicked

    /** Ejecutar archivo también permite probar este JFrame por separado. */
    public static void main(String[] args) {
        try { javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ex) { /* Se conserva la apariencia estándar. */ }
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override public void run() {
                new FrmEnvios().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnCalcular;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnTodos;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cbDestinatario;
    private javax.swing.JComboBox<String> cbDestino;
    private javax.swing.JComboBox<String> cbEstado;
    private javax.swing.JComboBox<String> cbRemitente;
    private javax.swing.JComboBox<String> cbTipo;
    private javax.swing.JLabel lblBuscar;
    private javax.swing.JLabel lblCantidad;
    private javax.swing.JLabel lblDeclarado;
    private javax.swing.JLabel lblDestinatario;
    private javax.swing.JLabel lblDestino;
    private javax.swing.JLabel lblDireccion;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblFlete;
    private javax.swing.JLabel lblGuia;
    private javax.swing.JLabel lblNota;
    private javax.swing.JLabel lblObservaciones;
    private javax.swing.JLabel lblPeso;
    private javax.swing.JLabel lblRemitente;
    private javax.swing.JLabel lblSeguro;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTituloFlete;
    private javax.swing.JLabel lblTituloSeguro;
    private javax.swing.JLabel lblTituloTotal;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblUnidades;
    private javax.swing.JScrollPane scrolltblEnvios;
    private javax.swing.JTable tblEnvios;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtDeclarado;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtGuia;
    private javax.swing.JTextField txtObservaciones;
    private javax.swing.JTextField txtPeso;
    private javax.swing.JTextField txtUnidades;
    // End of variables declaration//GEN-END:variables
}
