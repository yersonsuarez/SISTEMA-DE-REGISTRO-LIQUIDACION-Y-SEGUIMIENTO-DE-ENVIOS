package vista;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.table.DefaultTableModel;

/** Presentación de los datos en las ventanas; no abre conexiones ni ejecuta SQL. */
public class Formato {
    public static DefaultTableModel modelo(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        };
    }

    public static String dinero(long centavos) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
        return formato.format(BigDecimal.valueOf(centavos, 2));
    }

    public static String peso(long gramos) {
        return BigDecimal.valueOf(gramos, 3).stripTrailingZeros().toPlainString();
    }

    public static String declarado(long centavos) {
        return BigDecimal.valueOf(centavos, 2).toPlainString();
    }

    public static String textoEstado(String estado) {
        if ("EN_TRANSITO".equals(estado)) return "En tránsito";
        if ("EN_REPARTO".equals(estado)) return "En reparto";
        if ("ENTREGADO".equals(estado)) return "Entregado";
        return "Registrado";
    }

}
