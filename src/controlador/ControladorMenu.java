package controlador;

import java.sql.SQLException;
import modelo.Consultas;
import modelo.Sesion;
import vista.FrmClientes;
import vista.FrmEnvios;
import vista.FrmInformes;
import vista.FrmSeguimiento;
import vista.FrmTarifas;

/** El menú solicita al controlador la navegación y el estado de la base. */
public class ControladorMenu {
    public int contarEnvios(Sesion sesion) throws SQLException {
        if (sesion == null) return 0;
        if (sesion != null && sesion.esCliente()) {
            return sesion.getClienteId() == null
                    ? 0 : Consultas.contarEnviosCliente(sesion.getClienteId().intValue());
        }
        return Consultas.contarEnvios();
    }
    public void abrirEnvios(Sesion sesion) {
        validarPersonal(sesion);
        new FrmEnvios(sesion).setVisible(true);
    }
    public void abrirClientes(Sesion sesion) {
        validarPersonal(sesion);
        new FrmClientes().setVisible(true);
    }
    public void abrirTarifas(Sesion sesion) {
        validarPersonal(sesion);
        new FrmTarifas(sesion).setVisible(true);
    }
    public void abrirSeguimiento(Sesion sesion) {
        if (sesion == null) throw new SecurityException("Debe iniciar sesión para consultar el seguimiento.");
        new FrmSeguimiento(sesion).setVisible(true);
    }
    public void abrirInformes(Sesion sesion) {
        if (sesion == null || !sesion.esAdministrador()) {
            throw new SecurityException("Solo el administrador puede abrir los informes gerenciales.");
        }
        new FrmInformes().setVisible(true);
    }
    private void validarPersonal(Sesion sesion) {
        if (sesion == null || sesion.esCliente()) {
            throw new SecurityException("Esta opción está disponible únicamente para el personal interno.");
        }
    }
    public void cerrarAplicacion() { System.exit(0); }
}
