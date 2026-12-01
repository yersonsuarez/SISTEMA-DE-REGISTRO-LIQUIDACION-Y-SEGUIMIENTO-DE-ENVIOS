package controlador;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import modelo.Consultas;
import modelo.Opcion;
import modelo.Sesion;

public class ControladorTarifas {
    public ArrayList<Opcion> destinos() throws SQLException { return Consultas.destinos(); }
    public ArrayList<Opcion> tipos() throws SQLException { return Consultas.tipos(); }

    public long leerValorCop(Object valor, String campo) {
        String texto = valor == null ? "" : valor.toString().trim();
        if (!texto.matches("[0-9]+([.,][0-9]{1,2})?")) {
            throw new IllegalArgumentException(campo + ": usa un número sin separadores de miles y máximo dos decimales.");
        }
        BigDecimal numero = new BigDecimal(texto.replace(',', '.'));
        if (numero.signum() < 0 || numero.compareTo(new BigDecimal("100000000")) > 0) {
            throw new IllegalArgumentException(campo + ": el valor debe estar entre 0 y 100000000 COP.");
        }
        return numero.movePointRight(2).longValueExact();
    }

    public int leerPorcentaje(Object valor, String campo) {
        String texto = valor == null ? "" : valor.toString().trim();
        if (!texto.matches("[0-9]{1,3}")) {
            throw new IllegalArgumentException(campo + ": usa un porcentaje entero entre 0 y 100.");
        }
        int numero = Integer.parseInt(texto);
        if (numero < 0 || numero > 100) {
            throw new IllegalArgumentException(campo + ": usa un porcentaje entero entre 0 y 100.");
        }
        return numero;
    }

    public void actualizar(Sesion sesion, ArrayList<Opcion> destinos, ArrayList<Opcion> tipos) throws SQLException {
        if (sesion == null || !sesion.esAdministrador()) {
            throw new SecurityException("Solo el administrador puede modificar las tarifas.");
        }
        if (destinos == null || destinos.isEmpty() || tipos == null || tipos.isEmpty()) {
            throw new IllegalArgumentException("No hay tarifas para guardar.");
        }
        Consultas.actualizarTarifas(destinos, tipos);
    }
}
