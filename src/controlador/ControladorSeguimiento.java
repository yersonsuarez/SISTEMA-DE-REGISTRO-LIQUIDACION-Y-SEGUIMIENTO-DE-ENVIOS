package controlador;

import java.sql.SQLException;
import java.util.ArrayList;
import modelo.Consultas;
import modelo.Envio;
import modelo.EstadoEnvio;
import modelo.Sesion;

public class ControladorSeguimiento {
    private final Sesion sesion;

    public ControladorSeguimiento() { this(null); }

    public ControladorSeguimiento(Sesion sesion) { this.sesion = sesion; }

    public Envio buscarGuia(String guia) throws SQLException {
        if (guia == null || guia.trim().isEmpty()) throw new IllegalArgumentException("Ingrese el número de guía.");
        if (sesion != null && sesion.esCliente()) {
            if (sesion.getClienteId() == null) return null;
            return Consultas.buscarGuiaCliente(guia, sesion.getClienteId().intValue());
        }
        return Consultas.buscarGuia(guia);
    }
    public ArrayList<EstadoEnvio> historial(long id) throws SQLException {
        if (sesion != null && sesion.esCliente()) {
            if (sesion.getClienteId() == null) return new ArrayList<EstadoEnvio>();
            return Consultas.historialCliente(id, sesion.getClienteId().intValue());
        }
        return Consultas.historial(id);
    }
}
