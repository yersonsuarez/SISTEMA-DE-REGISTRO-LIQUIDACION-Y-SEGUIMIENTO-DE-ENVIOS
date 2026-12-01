package vista;

import controlador.ControladorMenu;
import modelo.Sesion;

/** Menú principal actualizado con sesión e informe de la tercera entrega. */
public class FrmMenu extends javax.swing.JFrame {
    private final ControladorMenu controlador = new ControladorMenu();
    private final Sesion sesion;

    public FrmMenu() {
        this(null);
    }

    public FrmMenu(Sesion sesion) {
        this.sesion = sesion;
        initComponents();
        setLocationRelativeTo(null);
        if (java.beans.Beans.isDesignTime()) return;
        if (sesion == null) lblUsuario.setText("Sesión no iniciada");
        else lblUsuario.setText("Usuario: " + sesion.getNombre() + "  |  Rol: " + sesion.getRol());
        configurarPermisos();
        verificarConexion();
    }

    private void configurarPermisos() {
        if (sesion != null && sesion.esAdministrador()) {
            lblOpciones.setText("Administración general, tarifas e informes");
            btnTarifas.setText("Tarifas (administrar)");
            return;
        }
        if (sesion != null && sesion.esOperador()) {
            lblOpciones.setText("Operación diaria: clientes, envíos y seguimiento");
            btnTarifas.setText("Tarifas (solo consulta)");
            btnInformes.setEnabled(false);
            btnInformes.setToolTipText("Disponible únicamente para el administrador");
            return;
        }
        if (sesion != null && sesion.esCliente()) {
            lblOpciones.setText("Consulte solamente los envíos asociados a su cuenta");
            btnEnvios.setEnabled(false); btnClientes.setEnabled(false);
            btnTarifas.setEnabled(false); btnInformes.setEnabled(false);
            btnSeguimiento.setText("Mis envíos y seguimiento");
            return;
        }
        btnEnvios.setEnabled(false); btnClientes.setEnabled(false);
        btnTarifas.setEnabled(false); btnSeguimiento.setEnabled(false); btnInformes.setEnabled(false);
    }

    private void verificarConexion() {
        try {
            int cantidad = controlador.contarEnvios(sesion);
            String etiqueta = sesion != null && sesion.esCliente()
                    ? "Envíos asociados a su cuenta: " : "Envíos registrados: ";
            lblConexion.setText("SQLite conectado  |  " + etiqueta + cantidad);
        } catch (Exception ex) {
            lblConexion.setText("No se pudo conectar a SQLite.");
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(), "Revisar conexión",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            btnEnvios.setEnabled(false); btnClientes.setEnabled(false);
            btnTarifas.setEnabled(false); btnSeguimiento.setEnabled(false);
            btnInformes.setEnabled(false);
        }
    }

    private void mostrarAcerca() {
        javax.swing.JOptionPane.showMessageDialog(this,
            "Sistema de Registro, Liquidación y Seguimiento de Envíos\n"
            + "Unidades Tecnológicas de Santander. II semestre 2026.\n\n"
            + "Tercera entrega: tres roles, tarifas administrables e informe consolidado.\n"
            + "ADMIN: control total. OPERADOR: operación sin tarifas ni informes.\n"
            + "CLIENTE: seguimiento exclusivo de sus propias guías.\n"
            + "Java SE, Swing, JDBC, SQLite y patrón MVC.\n\n"
            + "Profesor: Mag. Carlos Adolfo Beltrán Castro\n"
            + "Yerson Suárez Blanco. C.C. 1095935530\n"
            + "Daniela García Carvajal. C.C. 1005298104",
            "Acerca del proyecto", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    private void cerrarSesion() {
        int respuesta = javax.swing.JOptionPane.showConfirmDialog(this,
            "¿Desea cerrar la sesión actual?", "Cerrar sesión", javax.swing.JOptionPane.YES_NO_OPTION);
        if (respuesta == javax.swing.JOptionPane.YES_OPTION) {
            dispose();
            new FrmLogin().setVisible(true);
        }
    }

    private void salir() {
        int respuesta = javax.swing.JOptionPane.showConfirmDialog(this,
            "¿Desea salir del sistema?", "Salir", javax.swing.JOptionPane.YES_NO_OPTION);
        if (respuesta == javax.swing.JOptionPane.YES_OPTION) controlador.cerrarAplicacion();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblLogo = new javax.swing.JLabel();
        lblTitulo = new javax.swing.JLabel();
        lblUsuario = new javax.swing.JLabel();
        lblOpciones = new javax.swing.JLabel();
        btnEnvios = new javax.swing.JButton();
        btnClientes = new javax.swing.JButton();
        btnTarifas = new javax.swing.JButton();
        btnSeguimiento = new javax.swing.JButton();
        btnInformes = new javax.swing.JButton();
        btnAcerca = new javax.swing.JButton();
        btnCerrarSesion = new javax.swing.JButton();
        btnSalir = new javax.swing.JButton();
        lblConexion = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("Menú principal del proyecto de envíos");
        setPreferredSize(new java.awt.Dimension(650, 545));
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });
        getContentPane().setBackground(new java.awt.Color(246, 248, 251));
        getContentPane().setLayout(null);

        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/vista/logo_envios.png"))); // NOI18N
        getContentPane().add(lblLogo);
        lblLogo.setBounds(25, 18, 180, 52);

        lblTitulo.setFont(new java.awt.Font("Dialog", 1, 20)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(24, 54, 93));
        lblTitulo.setText("Sistema de gestión de envíos");
        getContentPane().add(lblTitulo);
        lblTitulo.setBounds(225, 18, 390, 30);

        lblUsuario.setForeground(new java.awt.Color(72, 87, 104));
        lblUsuario.setText("Usuario:");
        getContentPane().add(lblUsuario);
        lblUsuario.setBounds(225, 49, 390, 24);

        lblOpciones.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        lblOpciones.setText("Seleccione una opción del menú");
        getContentPane().add(lblOpciones);
        lblOpciones.setBounds(30, 92, 570, 24);

        btnEnvios.setText("Gestión de envíos");
        btnEnvios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnEnviosActionPerformed(evt); }
        });
        getContentPane().add(btnEnvios);
        btnEnvios.setBounds(30, 128, 280, 42);

        btnClientes.setText("Clientes");
        btnClientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnClientesActionPerformed(evt); }
        });
        getContentPane().add(btnClientes);
        btnClientes.setBounds(335, 128, 280, 42);

        btnTarifas.setText("Tarifas");
        btnTarifas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnTarifasActionPerformed(evt); }
        });
        getContentPane().add(btnTarifas);
        btnTarifas.setBounds(30, 184, 280, 42);

        btnSeguimiento.setText("Seguimiento");
        btnSeguimiento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnSeguimientoActionPerformed(evt); }
        });
        getContentPane().add(btnSeguimiento);
        btnSeguimiento.setBounds(335, 184, 280, 42);

        btnInformes.setBackground(new java.awt.Color(0, 132, 128));
        btnInformes.setFont(new java.awt.Font("Dialog", 1, 13)); // NOI18N
        btnInformes.setForeground(new java.awt.Color(255, 255, 255));
        btnInformes.setText("Informes");
        btnInformes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnInformesActionPerformed(evt); }
        });
        getContentPane().add(btnInformes);
        btnInformes.setBounds(30, 240, 280, 42);

        btnAcerca.setText("Acerca del proyecto");
        btnAcerca.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnAcercaActionPerformed(evt); }
        });
        getContentPane().add(btnAcerca);
        btnAcerca.setBounds(335, 240, 280, 42);

        btnCerrarSesion.setText("Cerrar sesión");
        btnCerrarSesion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnCerrarSesionActionPerformed(evt); }
        });
        getContentPane().add(btnCerrarSesion);
        btnCerrarSesion.setBounds(30, 296, 280, 42);

        btnSalir.setText("Salir");
        btnSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnSalirActionPerformed(evt); }
        });
        getContentPane().add(btnSalir);
        btnSalir.setBounds(335, 296, 280, 42);

        lblConexion.setText("Comprobando conexión...");
        getContentPane().add(lblConexion);
        lblConexion.setBounds(30, 365, 585, 24);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnEnviosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEnviosActionPerformed
        controlador.abrirEnvios(sesion);
    }//GEN-LAST:event_btnEnviosActionPerformed

    private void btnClientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClientesActionPerformed
        controlador.abrirClientes(sesion);
    }//GEN-LAST:event_btnClientesActionPerformed

    private void btnTarifasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTarifasActionPerformed
        controlador.abrirTarifas(sesion);
    }//GEN-LAST:event_btnTarifasActionPerformed

    private void btnSeguimientoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSeguimientoActionPerformed
        controlador.abrirSeguimiento(sesion);
    }//GEN-LAST:event_btnSeguimientoActionPerformed

    private void btnInformesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInformesActionPerformed
        controlador.abrirInformes(sesion);
    }//GEN-LAST:event_btnInformesActionPerformed

    private void btnAcercaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAcercaActionPerformed
        mostrarAcerca();
    }//GEN-LAST:event_btnAcercaActionPerformed

    private void btnCerrarSesionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarSesionActionPerformed
        cerrarSesion();
    }//GEN-LAST:event_btnCerrarSesionActionPerformed

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalirActionPerformed
        salir();
    }//GEN-LAST:event_btnSalirActionPerformed

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        salir();
    }//GEN-LAST:event_formWindowClosing

    public static void main(String[] args) {
        FrmLogin.main(args);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAcerca;
    private javax.swing.JButton btnCerrarSesion;
    private javax.swing.JButton btnClientes;
    private javax.swing.JButton btnEnvios;
    private javax.swing.JButton btnInformes;
    private javax.swing.JButton btnSalir;
    private javax.swing.JButton btnSeguimiento;
    private javax.swing.JButton btnTarifas;
    private javax.swing.JLabel lblConexion;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblOpciones;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUsuario;
    // End of variables declaration//GEN-END:variables
}
