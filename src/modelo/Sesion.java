package modelo;

/** Datos del usuario autenticado durante la ejecución de la aplicación. */
public final class Sesion {
    private final int id;
    private final String usuario;
    private final String nombre;
    private final String rol;
    private final Integer clienteId;

    public Sesion(int id, String usuario, String nombre, String rol) {
        this(id, usuario, nombre, rol, null);
    }

    public Sesion(int id, String usuario, String nombre, String rol, Integer clienteId) {
        this.id = id;
        this.usuario = usuario;
        this.nombre = nombre;
        this.rol = rol;
        this.clienteId = clienteId;
    }

    public int getId() { return id; }
    public String getUsuario() { return usuario; }
    public String getNombre() { return nombre; }
    public String getRol() { return rol; }
    public Integer getClienteId() { return clienteId; }

    public boolean esAdministrador() {
        return "ADMIN".equalsIgnoreCase(rol);
    }

    public boolean esOperador() {
        return "OPERADOR".equalsIgnoreCase(rol);
    }

    public boolean esCliente() {
        return "CLIENTE".equalsIgnoreCase(rol);
    }
}
