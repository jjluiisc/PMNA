package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author joelbecerram
 */
public class EmpleadosCollection implements CollectionRecord {
    public String numero = "";
    public Date altaimss = null;
    public String estado = "";
    public String servicio = "";
    public String planta = "";
    public String turno = "";
    public String area = "";
    public String nombre = "";
    public String puesto = "";
    public String tipopuesto = "";
    public String caet = "";
    public double salario = 0.0;
    public double prestamomonto = 0.0;
    public double prestamofaltante = 0.0;
    public String curp = "";
    public String rfc = "";
    public Date fechanacimiento = null;
    public String nss = "";
    public String domicilio = "";
    public String ultimogradoestudios = "";
    public String titulo = "";
    public String cedula = "";
    public String cartillamilitar = "";
    public String constanciaantecedentes = "";
    public String licenciamanejo = "";
    public String licenciaportacion = "";
    public String pertenecelicenciaempresa = "";
    public String tipolicenciaempresa = "";
    public String retenciones = "";
    public String certificadomedico = "";
    public String tiposangre = "";
    public String banco = "";
    public String cuenta = "";
    public String claveinterbancaria = "";
    public String telefono = "";
    public String correo = "";
    public String alergias = "";
    public String enfermedades = "";
    public String contactoemergencia = "";
    public String nombrecontactoemergencia = "";
    public String parentescoprimercontacto = "";
    public String segundocontactoemergencia = "";
    public String nombresegundocontactoemergencia = "";
    public String parentescosegundocontacto = "";
    public String expediente = "";

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * ")
            .append("FROM empleado ")
            .append("WHERE ").append(where).append(" ")
            .append("ORDER BY numero");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "numero = '"+numero+"' ";
    }
}
