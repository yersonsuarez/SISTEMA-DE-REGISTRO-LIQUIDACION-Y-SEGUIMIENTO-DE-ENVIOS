package modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;

/** Métodos de consulta, cálculo y guardado. Cada método cierra su conexión. */
public class Consultas {
    /** Cada unidad paga una tarifa base que incluye hasta 30 kg. */
    public static final int KILOS_INCLUIDOS_POR_UNIDAD = 30;
    private static final String[] ESTADOS = Envio.ESTADOS;
    private static final String SELECT_ENVIOS = "SELECT e.*, r.nombre AS remitente, "
            + "d.nombre AS destinatario, c.ciudad AS ciudad, t.nombre AS tipo "
            + "FROM envios e JOIN clientes r ON r.id=e.remitente_id "
            + "JOIN clientes d ON d.id=e.destinatario_id "
            + "JOIN destinos c ON c.id=e.destino_id "
            + "JOIN tipos_mercancia t ON t.id=e.tipo_mercancia_id ";

    public static ArrayList<Opcion> clientes() throws SQLException {
        ArrayList<Opcion> lista = new ArrayList<Opcion>();
        try (Connection c = Conexion.abrir(); Statement s = c.createStatement();
                ResultSet r = s.executeQuery("SELECT * FROM clientes ORDER BY nombre")) {
            while (r.next()) {
                Opcion opcion = new Opcion(r.getInt("id"), r.getString("nombre"));
                opcion.documento = r.getString("documento");
                opcion.telefono = r.getString("telefono");
                opcion.direccion = r.getString("direccion");
                lista.add(opcion);
            }
        }
        return lista;
    }

    public static ArrayList<Opcion> destinos() throws SQLException {
        ArrayList<Opcion> lista = new ArrayList<Opcion>();
        try (Connection c = Conexion.abrir(); Statement s = c.createStatement();
                ResultSet r = s.executeQuery("SELECT * FROM destinos ORDER BY ciudad")) {
            while (r.next()) {
                Opcion opcion = new Opcion(r.getInt("id"), r.getString("ciudad"));
                opcion.tarifaBaseCentavos = r.getLong("tarifa_base_centavos");
                opcion.tarifaKgCentavos = r.getLong("tarifa_kg_centavos");
                lista.add(opcion);
            }
        }
        return lista;
    }

    public static ArrayList<Opcion> tipos() throws SQLException {
        ArrayList<Opcion> lista = new ArrayList<Opcion>();
        try (Connection c = Conexion.abrir(); Statement s = c.createStatement();
                ResultSet r = s.executeQuery("SELECT * FROM tipos_mercancia ORDER BY id")) {
            while (r.next()) {
                Opcion opcion = new Opcion(r.getInt("id"), r.getString("nombre"));
                opcion.recargoPorcentaje = r.getInt("recargo_porcentaje");
                lista.add(opcion);
            }
        }
        return lista;
    }

    public static void agregarCliente(String documento, String nombre, String telefono, String direccion) throws SQLException {
        validarTexto(documento, 3, 20, "Documento");
        validarTexto(nombre, 3, 100, "Nombre");
        validarTexto(telefono, 7, 20, "Teléfono");
        validarTexto(direccion, 5, 160, "Dirección");
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO clientes(documento,nombre,telefono,direccion) VALUES(?,?,?,?)")) {
            p.setString(1, documento.trim());
            p.setString(2, nombre.trim());
            p.setString(3, telefono.trim());
            p.setString(4, direccion.trim());
            p.executeUpdate();
        }
    }

    public static ArrayList<Envio> listarEnvios(String filtro) throws SQLException {
        ArrayList<Envio> lista = new ArrayList<Envio>();
        String buscar = "%" + filtro.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
        String sql = SELECT_ENVIOS + "WHERE e.guia LIKE ? ESCAPE '\\' OR r.nombre LIKE ? ESCAPE '\\' "
                + "OR d.nombre LIKE ? ESCAPE '\\' ORDER BY e.id DESC LIMIT 500";
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, buscar); p.setString(2, buscar); p.setString(3, buscar);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) lista.add(leerEnvio(r));
            }
        }
        return lista;
    }

    public static Envio buscarGuia(String guia) throws SQLException {
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(
                SELECT_ENVIOS + "WHERE e.guia=? COLLATE NOCASE")) {
            p.setString(1, guia.trim());
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) return leerEnvio(r);
            }
        }
        return null;
    }

    /** Consulta una guía únicamente cuando pertenece al cliente autenticado. */
    public static Envio buscarGuiaCliente(String guia, int clienteId) throws SQLException {
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(
                SELECT_ENVIOS + "WHERE e.guia=? COLLATE NOCASE "
                + "AND (e.remitente_id=? OR e.destinatario_id=?)")) {
            p.setString(1, guia.trim());
            p.setInt(2, clienteId);
            p.setInt(3, clienteId);
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) return leerEnvio(r);
            }
        }
        return null;
    }

    /** Valida las credenciales y devuelve los datos de la sesión activa. */
    public static Sesion autenticar(String usuario, char[] clave) throws SQLException {
        String sql = "SELECT id,usuario,sal,clave_hash,nombre,rol,cliente_id FROM usuarios "
                + "WHERE usuario=? COLLATE NOCASE AND activo=1";
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, usuario);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next() || !Seguridad.verificar(clave, r.getString("sal"), r.getString("clave_hash"))) {
                    return null;
                }
                Integer clienteId = r.getObject("cliente_id") == null
                        ? null : Integer.valueOf(r.getInt("cliente_id"));
                Sesion sesion = new Sesion(r.getInt("id"), r.getString("usuario"),
                        r.getString("nombre"), r.getString("rol"), clienteId);
                try (PreparedStatement acceso = c.prepareStatement(
                        "UPDATE usuarios SET ultimo_acceso=? WHERE id=?")) {
                    acceso.setString(1, ahora());
                    acceso.setInt(2, sesion.getId());
                    acceso.executeUpdate();
                }
                return sesion;
            }
        }
    }

    /** Devuelve las filas del informe filtradas por estado y destino. */
    public static ArrayList<Envio> informe(String estado, int destinoId) throws SQLException {
        ArrayList<Envio> lista = new ArrayList<Envio>();
        String estadoSeguro = estado == null ? "" : estado.trim();
        String sql = SELECT_ENVIOS
                + "WHERE (?='' OR e.estado=?) AND (?=0 OR e.destino_id=?) "
                + "ORDER BY e.fecha_registro DESC,e.id DESC";
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, estadoSeguro);
            p.setString(2, estadoSeguro);
            p.setInt(3, destinoId);
            p.setInt(4, destinoId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) lista.add(leerEnvio(r));
            }
        }
        return lista;
    }

    private static Envio leerEnvio(ResultSet r) throws SQLException {
        Envio e = new Envio();
        e.id = r.getLong("id"); e.guia = r.getString("guia"); e.fecha = r.getString("fecha_registro");
        e.remitenteId = r.getInt("remitente_id"); e.destinatarioId = r.getInt("destinatario_id");
        e.destinoId = r.getInt("destino_id"); e.tipoId = r.getInt("tipo_mercancia_id");
        e.unidades = r.getInt("unidades"); e.pesoGramos = r.getLong("peso_gramos");
        e.declaradoCentavos = r.getLong("valor_declarado_centavos");
        e.direccion = r.getString("direccion_entrega"); e.estado = r.getString("estado");
        e.fleteCentavos = r.getLong("flete_centavos"); e.seguroCentavos = r.getLong("seguro_centavos");
        e.totalCentavos = r.getLong("total_centavos"); e.observaciones = r.getString("observaciones");
        e.remitente = r.getString("remitente"); e.destinatario = r.getString("destinatario");
        e.ciudad = r.getString("ciudad"); e.tipo = r.getString("tipo");
        return e;
    }

    // C: crear un envío y su primer evento en la misma transacción.
    public static String agregarEnvio(Envio e) throws SQLException {
        validarEnvio(e);
        String sql = "INSERT INTO envios(guia,fecha_registro,remitente_id,destinatario_id,destino_id,"
                + "tipo_mercancia_id,unidades,peso_gramos,valor_declarado_centavos,direccion_entrega,estado,"
                + "flete_centavos,seguro_centavos,total_centavos,observaciones) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = Conexion.abrir()) {
            c.setAutoCommit(false);
            try {
                long id;
                try (PreparedStatement p = c.prepareStatement(sql)) {
                    p.setString(1, "TMP-" + UUID.randomUUID().toString());
                    p.setString(2, ahora());
                    ponerDatos(p, 3, e);
                    p.executeUpdate();
                }
                try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT last_insert_rowid()")) {
                    r.next(); id = r.getLong(1);
                }
                String guia = String.format(Locale.ROOT, "ENV-%06d", id);
                try (PreparedStatement p = c.prepareStatement("UPDATE envios SET guia=? WHERE id=?")) {
                    p.setString(1, guia); p.setLong(2, id); p.executeUpdate();
                }
                registrarEstado(c, id, e.estado, "Registro inicial del envío");
                c.commit();
                return guia;
            } catch (SQLException ex) { c.rollback(); throw ex; }
        }
    }

    // U: actualizar conserva la guía y la fecha de creación.
    public static void actualizarEnvio(Envio e) throws SQLException {
        validarEnvio(e);
        String sql = "UPDATE envios SET remitente_id=?,destinatario_id=?,destino_id=?,tipo_mercancia_id=?,"
                + "unidades=?,peso_gramos=?,valor_declarado_centavos=?,direccion_entrega=?,estado=?,"
                + "flete_centavos=?,seguro_centavos=?,total_centavos=?,observaciones=? WHERE id=?";
        try (Connection c = Conexion.abrir()) {
            c.setAutoCommit(false);
            try {
                String anterior;
                try (PreparedStatement p = c.prepareStatement("SELECT estado FROM envios WHERE id=?")) {
                    p.setLong(1, e.id);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) throw new SQLException("El envío ya no existe. Actualiza la tabla.");
                        anterior = r.getString(1);
                    }
                }
                try (PreparedStatement p = c.prepareStatement(sql)) {
                    ponerDatos(p, 1, e); p.setLong(14, e.id); p.executeUpdate();
                }
                if (!anterior.equals(e.estado)) registrarEstado(c, e.id, e.estado, "Estado actualizado desde el formulario");
                c.commit();
            } catch (SQLException ex) { c.rollback(); throw ex; }
        }
    }

    // D: la clave foránea elimina también el historial del envío.
    public static void eliminarEnvio(long id) throws SQLException {
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement("DELETE FROM envios WHERE id=?")) {
            p.setLong(1, id);
            if (p.executeUpdate() == 0) throw new SQLException("El envío ya no existe.");
        }
    }

    private static void ponerDatos(PreparedStatement p, int i, Envio e) throws SQLException {
        p.setInt(i++, e.remitenteId); p.setInt(i++, e.destinatarioId);
        p.setInt(i++, e.destinoId); p.setInt(i++, e.tipoId);
        p.setInt(i++, e.unidades); p.setLong(i++, e.pesoGramos); p.setLong(i++, e.declaradoCentavos);
        p.setString(i++, e.direccion.trim()); p.setString(i++, e.estado);
        p.setLong(i++, e.fleteCentavos); p.setLong(i++, e.seguroCentavos); p.setLong(i++, e.totalCentavos);
        p.setString(i, e.observaciones.trim());
    }

    private static void registrarEstado(Connection c, long id, String estado, String observacion) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("INSERT INTO historial_estados(envio_id,estado,fecha,observacion) VALUES(?,?,?,?)")) {
            p.setLong(1, id); p.setString(2, estado); p.setString(3, ahora()); p.setString(4, observacion); p.executeUpdate();
        }
    }

    public static ArrayList<EstadoEnvio> historial(long id) throws SQLException {
        ArrayList<EstadoEnvio> lista = new ArrayList<EstadoEnvio>();
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(
                "SELECT fecha,estado,observacion FROM historial_estados WHERE envio_id=? ORDER BY id")) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    EstadoEnvio evento = new EstadoEnvio();
                    evento.fecha = r.getString("fecha");
                    evento.estado = r.getString("estado");
                    evento.observacion = r.getString("observacion");
                    lista.add(evento);
                }
            }
        }
        return lista;
    }

    /** Historial protegido para que un cliente no consulte envíos ajenos por ID. */
    public static ArrayList<EstadoEnvio> historialCliente(long id, int clienteId) throws SQLException {
        ArrayList<EstadoEnvio> lista = new ArrayList<EstadoEnvio>();
        String sql = "SELECT h.fecha,h.estado,h.observacion FROM historial_estados h "
                + "JOIN envios e ON e.id=h.envio_id WHERE h.envio_id=? "
                + "AND (e.remitente_id=? OR e.destinatario_id=?) ORDER BY h.id";
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id); p.setInt(2, clienteId); p.setInt(3, clienteId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    EstadoEnvio evento = new EstadoEnvio();
                    evento.fecha = r.getString("fecha");
                    evento.estado = r.getString("estado");
                    evento.observacion = r.getString("observacion");
                    lista.add(evento);
                }
            }
        }
        return lista;
    }

    public static int contarEnvios() throws SQLException {
        try (Connection c = Conexion.abrir(); Statement s = c.createStatement();
                ResultSet r = s.executeQuery("SELECT COUNT(*) FROM envios")) {
            r.next();
            return r.getInt(1);
        }
    }

    public static int contarEnviosCliente(int clienteId) throws SQLException {
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(
                "SELECT COUNT(*) FROM envios WHERE remitente_id=? OR destinatario_id=?")) {
            p.setInt(1, clienteId); p.setInt(2, clienteId);
            try (ResultSet r = p.executeQuery()) { r.next(); return r.getInt(1); }
        }
    }

    /** Guarda todo el tarifario en una sola transacción. */
    public static void actualizarTarifas(ArrayList<Opcion> destinos, ArrayList<Opcion> tipos) throws SQLException {
        try (Connection c = Conexion.abrir()) {
            c.setAutoCommit(false);
            try (PreparedStatement pd = c.prepareStatement(
                        "UPDATE destinos SET tarifa_base_centavos=?,tarifa_kg_centavos=? WHERE id=?");
                    PreparedStatement pt = c.prepareStatement(
                        "UPDATE tipos_mercancia SET recargo_porcentaje=? WHERE id=?")) {
                for (int i = 0; i < destinos.size(); i++) {
                    Opcion d = destinos.get(i);
                    pd.setLong(1, d.tarifaBaseCentavos); pd.setLong(2, d.tarifaKgCentavos); pd.setInt(3, d.id);
                    if (pd.executeUpdate() != 1) throw new SQLException("No se encontró el destino " + d.nombre + ".");
                }
                for (int i = 0; i < tipos.size(); i++) {
                    Opcion t = tipos.get(i);
                    pt.setInt(1, t.recargoPorcentaje); pt.setInt(2, t.id);
                    if (pt.executeUpdate() != 1) throw new SQLException("No se encontró el tipo " + t.nombre + ".");
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public static void calcular(Envio e, Opcion destino, Opcion tipo) {
        validarEnvio(e);
        e.fleteCentavos = calcularFleteCentavos(e.unidades, e.pesoGramos,
                destino.tarifaBaseCentavos, destino.tarifaKgCentavos,
                tipo.recargoPorcentaje);
        e.seguroCentavos = calcularSeguroCentavos(e.declaradoCentavos);
        e.totalCentavos = e.fleteCentavos + e.seguroCentavos;
    }

    /**
     * Liquida una tarifa base por unidad. Cada base cubre hasta 30 kg de esa
     * unidad; solo el peso total que exceda unidades x 30 paga valor por kg.
     */
    public static long calcularFleteCentavos(int unidades, long pesoGramos,
            long tarifaBaseCentavos, long tarifaKgCentavos, int recargoPorcentaje) {
        if (unidades < 1 || unidades > 9999) {
            throw new IllegalArgumentException("Las unidades deben estar entre 1 y 9999.");
        }
        if (pesoGramos <= 0 || pesoGramos > 100000000L) {
            throw new IllegalArgumentException("El peso está fuera del rango permitido.");
        }
        if (tarifaBaseCentavos < 0 || tarifaKgCentavos < 0
                || recargoPorcentaje < 0 || recargoPorcentaje > 100) {
            throw new IllegalArgumentException("La tarifa o el recargo no son válidos.");
        }

        // BigDecimal conserva los centavos y permite pesos con hasta tres decimales.
        BigDecimal pesoTotalKg = BigDecimal.valueOf(pesoGramos, 3);
        BigDecimal kilosIncluidos = BigDecimal.valueOf(
                (long) unidades * KILOS_INCLUIDOS_POR_UNIDAD);
        BigDecimal kilosAdicionales = pesoTotalKg.subtract(kilosIncluidos);
        if (kilosAdicionales.signum() < 0) kilosAdicionales = BigDecimal.ZERO;

        BigDecimal basePorUnidades = BigDecimal.valueOf(tarifaBaseCentavos, 2)
                .multiply(BigDecimal.valueOf(unidades));
        BigDecimal valorAdicional = kilosAdicionales
                .multiply(BigDecimal.valueOf(tarifaKgCentavos, 2));
        BigDecimal factorRecargo = BigDecimal.valueOf(100 + recargoPorcentaje, 2);
        BigDecimal flete = basePorUnidades.add(valorAdicional)
                .multiply(factorRecargo).setScale(2, RoundingMode.HALF_UP);
        return flete.movePointRight(2).longValueExact();
    }

    public static long calcularSeguroCentavos(long declaradoCentavos) {
        if (declaradoCentavos < 0 || declaradoCentavos > 1000000000000L) {
            throw new IllegalArgumentException("El valor declarado está fuera del rango permitido.");
        }
        BigDecimal seguro = BigDecimal.valueOf(declaradoCentavos, 2)
                .multiply(new BigDecimal("0.01")).setScale(2, RoundingMode.HALF_UP);
        return seguro.movePointRight(2).longValueExact();
    }

    public static long leerPeso(String texto) {
        BigDecimal n = numero(texto, "Peso");
        if (n.signum() <= 0 || n.compareTo(new BigDecimal("100000")) > 0 || n.stripTrailingZeros().scale() > 3)
            throw new IllegalArgumentException("Peso: ingresa entre 0,001 y 100000 kg, con máximo tres decimales.");
        return n.movePointRight(3).longValueExact();
    }

    public static int leerUnidades(String texto) {
        String valor = texto == null ? "" : texto.trim();
        if (!valor.matches("[0-9]+")) {
            throw new IllegalArgumentException("Unidades: ingresa un número entero entre 1 y 9999.");
        }
        try {
            int unidades = Integer.parseInt(valor);
            if (unidades < 1 || unidades > 9999) {
                throw new IllegalArgumentException("Unidades: ingresa un número entero entre 1 y 9999.");
            }
            return unidades;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Unidades: ingresa un número entero entre 1 y 9999.");
        }
    }

    public static long leerDeclarado(String texto) {
        BigDecimal n = numero(texto, "Valor declarado");
        if (n.signum() < 0 || n.compareTo(new BigDecimal("10000000000")) > 0 || n.stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("Valor declarado: ingresa un valor de 0 a 10000000000 COP, con máximo dos decimales.");
        return n.movePointRight(2).longValueExact();
    }

    private static BigDecimal numero(String texto, String campo) {
        texto = texto.trim();
        if (!texto.matches("[0-9]+([.,][0-9]+)?")) throw new IllegalArgumentException(campo + ": usa números sin separadores de miles.");
        return new BigDecimal(texto.replace(',', '.'));
    }

    private static void validarEnvio(Envio e) {
        if (e.remitenteId <= 0 || e.destinatarioId <= 0 || e.destinoId <= 0 || e.tipoId <= 0)
            throw new IllegalArgumentException("Selecciona los datos de los catálogos.");
        if (e.remitenteId == e.destinatarioId) throw new IllegalArgumentException("El remitente y el destinatario deben ser diferentes.");
        if (e.unidades < 1 || e.unidades > 9999) throw new IllegalArgumentException("Las unidades deben estar entre 1 y 9999.");
        if (e.pesoGramos <= 0 || e.pesoGramos > 100000000) throw new IllegalArgumentException("El peso está fuera del rango permitido.");
        if (e.declaradoCentavos < 0 || e.declaradoCentavos > 1000000000000L) throw new IllegalArgumentException("El valor declarado está fuera del rango permitido.");
        validarTexto(e.direccion, 5, 160, "Dirección de entrega");
        if (e.observaciones == null || e.observaciones.trim().length() > 255) throw new IllegalArgumentException("Observaciones: máximo 255 caracteres.");
        boolean valido = false;
        for (int i = 0; i < ESTADOS.length; i++) if (ESTADOS[i].equals(e.estado)) valido = true;
        if (!valido) throw new IllegalArgumentException("Selecciona un estado válido.");
    }

    private static void validarTexto(String valor, int minimo, int maximo, String campo) {
        if (valor == null || valor.trim().length() < minimo || valor.trim().length() > maximo)
            throw new IllegalArgumentException(campo + ": ingresa entre " + minimo + " y " + maximo + " caracteres.");
    }

    private static String ahora() {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
        f.setTimeZone(TimeZone.getTimeZone("America/Bogota"));
        return f.format(new Date());
    }
}
