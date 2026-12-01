package vista;

import controlador.ControladorLogin;
import java.util.Arrays;
import modelo.DbBootstrap;
import modelo.Sesion;

/** Formulario de acceso incorporado en la tercera entrega. */
public class FrmLogin extends javax.swing.JFrame {
    private final ControladorLogin controlador = new ControladorLogin();
    private int intentosFallidos = 0;

    public FrmLogin() {
        initComponents();
        setLocationRelativeTo(null);
        if (java.beans.Beans.isDesignTime()) return;
        prepararBase();
        txtUsuario.requestFocusInWindow();
    }

    private void prepararBase() {
        try {
            DbBootstrap.inicializar();
            lblEstado.setText("Base de datos disponible");
        } catch (Exception ex) {
            lblEstado.setText("No se pudo abrir la base de datos");
            btnIngresar.setEnabled(false);
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Revisar conexión", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ingresar() {
        char[] clave = txtClave.getPassword();
        try {
            Sesion sesion = controlador.autenticar(txtUsuario.getText(), clave);
            if (sesion == null) {
                intentosFallidos++;
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Usuario o contraseña incorrectos.", "Acceso no autorizado",
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                txtClave.setText("");
                txtClave.requestFocusInWindow();
                if (intentosFallidos >= 3) {
                    txtUsuario.setText("");
                    intentosFallidos = 0;
                    txtUsuario.requestFocusInWindow();
                }
                return;
            }
            dispose();
            new FrmMenu(sesion).setVisible(true);
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Revisar acceso", javax.swing.JOptionPane.WARNING_MESSAGE);
        } finally {
            Arrays.fill(clave, '\0');
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlEncabezado = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        lblAcceso = new javax.swing.JLabel();
        lblUsuario = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JTextField();
        lblClave = new javax.swing.JLabel();
        txtClave = new javax.swing.JPasswordField();
        chkMostrar = new javax.swing.JCheckBox();
        btnIngresar = new javax.swing.JButton();
        lblAyuda = new javax.swing.JLabel();
        lblEstado = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Acceso al sistema de envíos");
        setPreferredSize(new java.awt.Dimension(520, 490));
        setResizable(false);
        getContentPane().setBackground(new java.awt.Color(246, 248, 251));
        getContentPane().setLayout(null);

        pnlEncabezado.setBackground(new java.awt.Color(24, 54, 93));
        pnlEncabezado.setLayout(null);

        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/vista/logo_envios.png"))); // NOI18N
        pnlEncabezado.add(lblLogo);
        lblLogo.setBounds(22, 20, 180, 52);

        lblTitulo.setFont(new java.awt.Font("Dialog", 1, 19)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setText("Acceso al sistema");
        pnlEncabezado.add(lblTitulo);
        lblTitulo.setBounds(220, 18, 275, 28);

        lblSubtitulo.setForeground(new java.awt.Color(214, 226, 239));
        lblSubtitulo.setText("Registro y seguimiento de envíos");
        pnlEncabezado.add(lblSubtitulo);
        lblSubtitulo.setBounds(220, 48, 275, 24);

        getContentPane().add(pnlEncabezado);
        pnlEncabezado.setBounds(0, 0, 520, 95);

        lblAcceso.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        lblAcceso.setForeground(new java.awt.Color(24, 54, 93));
        lblAcceso.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblAcceso.setText("INICIO DE SESIÓN");
        getContentPane().add(lblAcceso);
        lblAcceso.setBounds(70, 118, 380, 30);

        lblUsuario.setText("Usuario");
        getContentPane().add(lblUsuario);
        lblUsuario.setBounds(90, 165, 340, 22);

        txtUsuario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtUsuarioActionPerformed(evt);
            }
        });
        getContentPane().add(txtUsuario);
        txtUsuario.setBounds(90, 188, 340, 32);

        lblClave.setText("Contraseña");
        getContentPane().add(lblClave);
        lblClave.setBounds(90, 236, 340, 22);

        txtClave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtClaveActionPerformed(evt);
            }
        });
        getContentPane().add(txtClave);
        txtClave.setBounds(90, 259, 340, 32);

        chkMostrar.setBackground(new java.awt.Color(246, 248, 251));
        chkMostrar.setText("Mostrar contraseña");
        chkMostrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkMostrarActionPerformed(evt);
            }
        });
        getContentPane().add(chkMostrar);
        chkMostrar.setBounds(90, 298, 200, 24);

        btnIngresar.setBackground(new java.awt.Color(0, 132, 128));
        btnIngresar.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        btnIngresar.setForeground(new java.awt.Color(255, 255, 255));
        btnIngresar.setText("INGRESAR");
        btnIngresar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIngresarActionPerformed(evt);
            }
        });
        getContentPane().add(btnIngresar);
        btnIngresar.setBounds(90, 336, 340, 42);

        lblAyuda.setForeground(new java.awt.Color(82, 95, 111));
        lblAyuda.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblAyuda.setText("Demostración: admin / admin123");
        getContentPane().add(lblAyuda);
        lblAyuda.setBounds(70, 388, 380, 22);

        lblEstado.setForeground(new java.awt.Color(82, 95, 111));
        lblEstado.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblEstado.setText("Comprobando base de datos...");
        getContentPane().add(lblEstado);
        lblEstado.setBounds(70, 415, 380, 22);

        getRootPane().setDefaultButton(btnIngresar);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUsuarioActionPerformed
        txtClave.requestFocusInWindow();
    }//GEN-LAST:event_txtUsuarioActionPerformed

    private void txtClaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtClaveActionPerformed
        ingresar();
    }//GEN-LAST:event_txtClaveActionPerformed

    private void chkMostrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkMostrarActionPerformed
        txtClave.setEchoChar(chkMostrar.isSelected() ? (char) 0 : '\u2022');
    }//GEN-LAST:event_chkMostrarActionPerformed

    private void btnIngresarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIngresarActionPerformed
        ingresar();
    }//GEN-LAST:event_btnIngresarActionPerformed

    public static void main(String args[]) {
        try { javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ex) { /* Se conserva la apariencia estándar. */ }
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override public void run() { new FrmLogin().setVisible(true); }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnIngresar;
    private javax.swing.JCheckBox chkMostrar;
    private javax.swing.JLabel lblAcceso;
    private javax.swing.JLabel lblAyuda;
    private javax.swing.JLabel lblClave;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPasswordField txtClave;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
