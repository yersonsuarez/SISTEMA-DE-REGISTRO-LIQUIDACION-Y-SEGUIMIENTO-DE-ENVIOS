package controlador;

import java.sql.SQLException;
import java.util.ArrayList;
import modelo.Consultas;
import modelo.Opcion;

/** Atiende las acciones del formulario de clientes. */
public class ControladorClientes {
    public ArrayList<Opcion> clientes() throws SQLException { return Consultas.clientes(); }
    public void agregarCliente(String documento, String nombre, String telefono, String direccion) throws SQLException {
        Consultas.agregarCliente(documento, nombre, telefono, direccion);
    }
}
