package modelo;

/** Agrupa los datos de una fila de la tabla envios. No contiene controles Swing. */
public class Envio {
    public static final String[] ESTADOS = {"REGISTRADO", "EN_TRANSITO", "EN_REPARTO", "ENTREGADO"};

    public long id;
    public String guia;
    public String fecha;
    public int remitenteId;
    public int destinatarioId;
    public int destinoId;
    public int tipoId;
    public int unidades;
    public long pesoGramos;
    public long declaradoCentavos;
    public String direccion;
    public String estado;
    public long fleteCentavos;
    public long seguroCentavos;
    public long totalCentavos;
    public String observaciones;
    public String remitente;
    public String destinatario;
    public String ciudad;
    public String tipo;
}
