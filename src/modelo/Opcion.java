package modelo;

/** Datos sencillos para relacionar cada opción del JComboBox con su ID. */
public class Opcion {
    public int id;
    public String nombre;
    public String documento = "";
    public String telefono = "";
    public String direccion = "";
    public long tarifaBaseCentavos;
    public long tarifaKgCentavos;
    public int recargoPorcentaje;

    public Opcion(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }
}
