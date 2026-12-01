package controlador;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import modelo.Consultas;
import modelo.Envio;
import modelo.Opcion;

/** Consulta y exporta el nuevo informe consolidado de la tercera entrega. */
public final class ControladorInformes {
    public static final class Resultado {
        public final ArrayList<Envio> envios = new ArrayList<Envio>();
        public int cantidad;
        public int unidades;
        public int entregados;
        public long totalCentavos;

        public int pendientes() { return cantidad - entregados; }
    }

    public ArrayList<Opcion> destinos() throws SQLException {
        return Consultas.destinos();
    }

    public Resultado consultar(String estado, int destinoId) throws SQLException {
        Resultado resultado = new Resultado();
        resultado.envios.addAll(Consultas.informe(estado, destinoId));
        resultado.cantidad = resultado.envios.size();
        for (int i = 0; i < resultado.envios.size(); i++) {
            Envio e = resultado.envios.get(i);
            resultado.unidades += e.unidades;
            if ("ENTREGADO".equals(e.estado)) resultado.entregados++;
            resultado.totalCentavos += e.totalCentavos;
        }
        return resultado;
    }

    public void exportarCsv(File archivo, ArrayList<Envio> envios) throws IOException {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8)) {
            w.write('\ufeff');
            w.write("Guía;Fecha;Remitente;Destinatario;Unidades;Peso kg;Destino;Estado;Total COP\n");
            for (int i = 0; i < envios.size(); i++) {
                Envio e = envios.get(i);
                escribir(w, e.guia); w.write(';');
                escribir(w, e.fecha.replace('T', ' ')); w.write(';');
                escribir(w, e.remitente); w.write(';');
                escribir(w, e.destinatario); w.write(';');
                escribir(w, String.valueOf(e.unidades)); w.write(';');
                escribir(w, BigDecimal.valueOf(e.pesoGramos, 3).stripTrailingZeros().toPlainString()); w.write(';');
                escribir(w, e.ciudad); w.write(';');
                escribir(w, e.estado); w.write(';');
                escribir(w, BigDecimal.valueOf(e.totalCentavos, 2).toPlainString());
                w.write('\n');
            }
        }
    }

    private void escribir(Writer w, String texto) throws IOException {
        String valor = texto == null ? "" : texto;
        if (valor.indexOf(';') >= 0 || valor.indexOf('"') >= 0 || valor.indexOf('\n') >= 0) {
            w.write('"');
            w.write(valor.replace("\"", "\"\""));
            w.write('"');
        } else {
            w.write(valor);
        }
    }
}
