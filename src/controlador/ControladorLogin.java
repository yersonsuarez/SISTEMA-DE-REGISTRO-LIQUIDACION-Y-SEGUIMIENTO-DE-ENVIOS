package controlador;

import java.sql.SQLException;
import modelo.Consultas;
import modelo.Sesion;

/** Coordina la validación de credenciales del formulario de acceso. */
public final class ControladorLogin {
    public Sesion autenticar(String usuario, char[] clave) throws SQLException {
        String usuarioLimpio = usuario == null ? "" : usuario.trim();
        if (usuarioLimpio.isEmpty() || clave == null || clave.length == 0) {
            throw new IllegalArgumentException("Ingrese el usuario y la contraseña.");
        }
        return Consultas.autenticar(usuarioLimpio, clave);
    }
}
