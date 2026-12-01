package controlador;

import java.sql.SQLException;
import java.util.ArrayList;
import modelo.Consultas;
import modelo.Envio;
import modelo.Opcion;
import modelo.Sesion;

/** Recibe las acciones de FrmEnvios y coordina el cálculo y el guardado. */
public class ControladorEnvios {
    private final Sesion sesion;

    public ControladorEnvios() { this(null); }

    public ControladorEnvios(Sesion sesion) { this.sesion = sesion; }

    private void validarPersonal() {
        if (sesion != null && sesion.esCliente()) {
            throw new SecurityException("El usuario cliente no puede acceder a la gestión interna de envíos.");
        }
    }

    public ArrayList<Opcion> clientes() throws SQLException { validarPersonal(); return Consultas.clientes(); }
    public ArrayList<Opcion> destinos() throws SQLException { validarPersonal(); return Consultas.destinos(); }
    public ArrayList<Opcion> tipos() throws SQLException { validarPersonal(); return Consultas.tipos(); }
    public ArrayList<Envio> listarEnvios(String filtro) throws SQLException {
        validarPersonal();
        return Consultas.listarEnvios(filtro);
    }

    public Envio preparar(Envio envio, String unidades, String peso, String declarado) throws SQLException {
        validarPersonal();
        envio.unidades = Consultas.leerUnidades(unidades);
        envio.pesoGramos = Consultas.leerPeso(peso);
        envio.declaradoCentavos = Consultas.leerDeclarado(declarado);
        recalcular(envio);
        return envio;
    }

    private Opcion encontrar(ArrayList<Opcion> opciones, int id) {
        for (int i = 0; i < opciones.size(); i++) {
            if (opciones.get(i).id == id) return opciones.get(i);
        }
        throw new IllegalArgumentException("La opción seleccionada ya no existe. Vuelva a abrir el formulario.");
    }

    private void recalcular(Envio envio) throws SQLException {
        Opcion destino = encontrar(Consultas.destinos(), envio.destinoId);
        Opcion tipo = encontrar(Consultas.tipos(), envio.tipoId);
        Consultas.calcular(envio, destino, tipo);
    }

    public String agregarEnvio(Envio envio) throws SQLException {
        validarPersonal();
        // Todo envío nuevo comienza en Registrado. El modelo crea la guía y el historial.
        envio.estado = Envio.ESTADOS[0];
        recalcular(envio);
        return Consultas.agregarEnvio(envio);
    }

    public void actualizarEnvio(Envio envio) throws SQLException {
        validarPersonal();
        recalcular(envio);
        Consultas.actualizarEnvio(envio);
    }

    public void eliminarEnvio(long id) throws SQLException {
        if (sesion != null && !sesion.esAdministrador()) {
            throw new SecurityException("Solo el administrador puede eliminar envíos.");
        }
        if (id <= 0) throw new IllegalArgumentException("Seleccione un envío.");
        Consultas.eliminarEnvio(id);
    }
}
