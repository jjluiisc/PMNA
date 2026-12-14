package mx.com.quezada.web.to;

import java.util.Date;

public class ProductoTO {
    public String compania = "";
    public String codigo = "";
    public String descripcion = "";
    //public String linea = "";
    public String unidadmedida = "";
    public Double unidadesempaque = 0.0;
    public Double reservada = 0.0;
    public Double existencia = 0.0;
    public Double costopromedio = 0.0;
    public Double ultimocosto = 0.0;
    public String status = "";
    public String clasificacion = "";
    public Double peso = 0.0;
    public Double volumen = 0.0;
    public Date modificacion = new Date(0);
    
    public Double minimo = 0.0;
    public Double maximo = 0.0;
    public String marca = "";
    public Date fechaalta = new Date(0);
    public Date feultmovimiento = new Date(0);
}
