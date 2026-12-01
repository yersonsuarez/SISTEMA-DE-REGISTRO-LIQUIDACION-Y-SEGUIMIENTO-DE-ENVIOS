package modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;

/** Crea o migra de forma idempotente la tabla y los usuarios de demostración. */
public final class DbBootstrap {
    private DbBootstrap() { }

    public static void inicializar() throws SQLException {
        migrarUnidadesEnvios();
        migrarUsuarios();
        migrarLiquidacionMinimoPorUnidad();
        crearUsuarioSiNoExiste("admin", "admin123", "Administrador del sistema", "ADMIN", null);
        crearUsuarioSiNoExiste("operador", "uts2026", "Operador de envíos", "OPERADOR", null);
        crearUsuarioSiNoExiste("cliente", "cliente123", "Comercial Andina", "CLIENTE", Integer.valueOf(1));
        try (Connection c = Conexion.abrir(); Statement s = c.createStatement()) {
            s.execute("PRAGMA user_version = 5");
        }
    }

    /** Agrega la cantidad de unidades sin perder los envíos ya registrados. */
    private static void migrarUnidadesEnvios() throws SQLException {
        try (Connection c = Conexion.abrir()) {
            boolean existeEnvios = false;
            boolean tieneUnidades = false;

            try (PreparedStatement p = c.prepareStatement(
                    "SELECT 1 FROM sqlite_master WHERE type='table' AND name='envios'");
                    ResultSet r = p.executeQuery()) {
                existeEnvios = r.next();
            }

            if (!existeEnvios) return;

            try (Statement s = c.createStatement();
                    ResultSet r = s.executeQuery("PRAGMA table_info(envios)")) {
                while (r.next()) {
                    if ("unidades".equalsIgnoreCase(r.getString("name"))) {
                        tieneUnidades = true;
                        break;
                    }
                }
            }

            if (!tieneUnidades) {
                try (Statement s = c.createStatement()) {
                    s.execute("ALTER TABLE envios ADD COLUMN unidades INTEGER NOT NULL DEFAULT 1 "
                            + "CHECK (typeof(unidades)='integer' AND unidades BETWEEN 1 AND 9999)");
                }
            }
        }
    }

    /**
     * Recalcula una sola vez los importes guardados con la regla operativa:
     * cada unidad paga una tarifa base que incluye hasta 30 kg y únicamente el
     * excedente sobre unidades x 30 kg paga el valor por kilogramo adicional.
     */
    private static void migrarLiquidacionMinimoPorUnidad() throws SQLException {
        try (Connection c = Conexion.abrir()) {
            int version;
            try (Statement s = c.createStatement();
                    ResultSet r = s.executeQuery("PRAGMA user_version")) {
                version = r.next() ? r.getInt(1) : 0;
            }
            if (version >= 5) return;

            int tablas;
            try (PreparedStatement p = c.prepareStatement(
                    "SELECT COUNT(*) FROM sqlite_master WHERE type='table' "
                    + "AND name IN ('envios','destinos','tipos_mercancia')");
                    ResultSet r = p.executeQuery()) {
                tablas = r.next() ? r.getInt(1) : 0;
            }
            if (tablas != 3) return;

            ArrayList<long[]> importes = new ArrayList<long[]>();
            String sql = "SELECT e.id,e.unidades,e.peso_gramos,e.valor_declarado_centavos,"
                    + "d.tarifa_base_centavos,d.tarifa_kg_centavos,t.recargo_porcentaje "
                    + "FROM envios e JOIN destinos d ON d.id=e.destino_id "
                    + "JOIN tipos_mercancia t ON t.id=e.tipo_mercancia_id";
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
                while (r.next()) {
                    long flete = Consultas.calcularFleteCentavos(r.getInt("unidades"),
                            r.getLong("peso_gramos"), r.getLong("tarifa_base_centavos"),
                            r.getLong("tarifa_kg_centavos"), r.getInt("recargo_porcentaje"));
                    long seguro = Consultas.calcularSeguroCentavos(
                            r.getLong("valor_declarado_centavos"));
                    importes.add(new long[]{r.getLong("id"), flete, seguro, flete + seguro});
                }
            }

            c.setAutoCommit(false);
            try (PreparedStatement p = c.prepareStatement(
                    "UPDATE envios SET flete_centavos=?,seguro_centavos=?,total_centavos=? WHERE id=?")) {
                for (int i = 0; i < importes.size(); i++) {
                    long[] importe = importes.get(i);
                    p.setLong(1, importe[1]);
                    p.setLong(2, importe[2]);
                    p.setLong(3, importe[3]);
                    p.setLong(4, importe[0]);
                    p.addBatch();
                }
                p.executeBatch();
                try (Statement s = c.createStatement()) {
                    s.execute("PRAGMA user_version = 5");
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

    private static String crearTabla(String nombre) {
        return "CREATE TABLE " + nombre + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "usuario TEXT NOT NULL UNIQUE COLLATE NOCASE,"
                + "sal TEXT NOT NULL,"
                + "clave_hash TEXT NOT NULL,"
                + "nombre TEXT NOT NULL,"
                + "rol TEXT NOT NULL CHECK (rol IN ('ADMIN','OPERADOR','CLIENTE')),"
                + "cliente_id INTEGER REFERENCES clientes(id) ON DELETE RESTRICT,"
                + "activo INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0,1)),"
                + "ultimo_acceso TEXT,"
                + "CHECK ((rol='CLIENTE' AND cliente_id IS NOT NULL) OR (rol<>'CLIENTE' AND cliente_id IS NULL))"
                + ")";
    }

    private static void migrarUsuarios() throws SQLException {
        try (Connection c = Conexion.abrir()) {
            boolean existe = false;
            boolean tieneClienteId = false;
            String definicion = "";
            try (PreparedStatement p = c.prepareStatement(
                    "SELECT sql FROM sqlite_master WHERE type='table' AND name='usuarios'");
                    ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    existe = true;
                    definicion = r.getString(1) == null ? "" : r.getString(1);
                }
            }
            if (existe) {
                try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("PRAGMA table_info(usuarios)")) {
                    while (r.next()) if ("cliente_id".equalsIgnoreCase(r.getString("name"))) tieneClienteId = true;
                }
            }
            if (!existe) {
                try (Statement s = c.createStatement()) { s.execute(crearTabla("usuarios")); }
                return;
            }
            if (tieneClienteId && definicion.toUpperCase().contains("'CLIENTE'")) return;

            try (Statement s = c.createStatement()) { s.execute("PRAGMA foreign_keys = OFF"); }
            c.setAutoCommit(false);
            try (Statement s = c.createStatement()) {
                s.execute("DROP TABLE IF EXISTS usuarios_v3");
                s.execute(crearTabla("usuarios_v3"));
                s.execute("INSERT INTO usuarios_v3(id,usuario,sal,clave_hash,nombre,rol,cliente_id,activo,ultimo_acceso) "
                        + "SELECT id,usuario,sal,clave_hash,nombre,rol,NULL,activo,ultimo_acceso FROM usuarios");
                s.execute("DROP TABLE usuarios");
                s.execute("ALTER TABLE usuarios_v3 RENAME TO usuarios");
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
                try (Statement s = c.createStatement()) { s.execute("PRAGMA foreign_keys = ON"); }
            }
        }
    }

    private static void crearUsuarioSiNoExiste(String usuario, String clave,
            String nombre, String rol, Integer clienteId) throws SQLException {
        try (Connection c = Conexion.abrir(); PreparedStatement buscar = c.prepareStatement(
                "SELECT id FROM usuarios WHERE usuario=? COLLATE NOCASE")) {
            buscar.setString(1, usuario);
            try (ResultSet r = buscar.executeQuery()) {
                if (r.next()) return;
            }
        }

        char[] caracteres = clave.toCharArray();
        String sal = Seguridad.generarSal();
        try (Connection c = Conexion.abrir(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO usuarios(usuario,sal,clave_hash,nombre,rol,cliente_id,activo) VALUES(?,?,?,?,?,?,1)")) {
            p.setString(1, usuario);
            p.setString(2, sal);
            p.setString(3, Seguridad.hash(caracteres, sal));
            p.setString(4, nombre);
            p.setString(5, rol);
            if (clienteId == null) p.setNull(6, java.sql.Types.INTEGER);
            else p.setInt(6, clienteId.intValue());
            p.executeUpdate();
        } finally {
            Arrays.fill(caracteres, '\0');
        }
    }
}
