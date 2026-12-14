package mx.com.quezada.web.to;

public class MovimientosInventarioTO implements java.io.Serializable {
    public String compania = "";
    public String codigo = "";
    public String descripcion = "";
    public double costopromedio = 0.0;
    public double existenciaInicial = 0.0;
    public double existencia = 0.0;
    public double ajustes = 0.0;
    public double compras = 0.0;
    public double ventas = 0.0;
    public double devoluciones = 0.0;
    public double mermas = 0.0;
    public double traspasos = 0.0;
    public String linea = "";
    public String descripcionlinea = "";

    public void calcula() {
        existenciaInicial = existencia - ajustes - compras + ventas + devoluciones + mermas - traspasos;
    }
}
