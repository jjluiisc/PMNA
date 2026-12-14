package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class EmpledoDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    static Logger log = Logger.getLogger(EmpledoDAO.class.getName());
    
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

    public EmpledoDAO() {
    }

    public EmpledoDAO(String numero) {
        this.numero = numero;
    }

    @Override
    public String getTable() {
        return "empleado";
    }

    @Override
    public String getOrder() {
        return "numero";
    }

    @Override
    public String getWhere() {
        return "numero = '"+numero+"'";
    }

    @Override
    public String getWhereFirst() {
        return "numero = '"+numero+"'";
    }

    @Override
    public String getWhereNext() {
        return "numero > "+numero;
    }

    @Override
    public String getWherePrev() {
        return "numero < "+numero;
    }

    @Override
    public String getWhereLast() {
        return "numero > "+numero;
    }

    @Override
    public String getOrderFirst() {
        return "numero";
    }

    @Override
    public String getOrderLast() {
        return "numero DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        numero = values[0];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        numero = values[0];
    }

    @Override
    public String toString() {
        return numero+";"+nombre+";";
    }
    
    public void add(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.fechanacimiento = new Date();
        this.altaimss = new Date();
        this.salario = 0.0;
        this.prestamomonto = 0.0;
        this.prestamofaltante = 0.0;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);
        
        log.debug("AltaImss ["+(String)json.get("altaimss")+"] ... ");
        DateFormat simpleDateFormat=new SimpleDateFormat("yyyy-MM-dd");
        
        this.numero = (String)json.get("numero");
        this.altaimss = (Date)simpleDateFormat.parse((String)json.get("altaimss"));
        this.estado = (String)json.get("estado");
        this.servicio = (String)json.get("servicio");
        this.planta = (String)json.get("planta");
        this.turno = (String)json.get("turno");
        this.area = (String)json.get("area");
        this.nombre = (String)json.get("nombre");
        this.puesto = (String)json.get("puesto");
        this.tipopuesto = (String)json.get("tipopuesto");
        this.caet = (String)json.get("caet");
        this.salario = Double.parseDouble(json.get("salario").toString());
        this.prestamomonto = Double.parseDouble(json.get("prestamomonto").toString());
        this.prestamofaltante = Double.parseDouble(json.get("prestamofaltante").toString());
        this.curp = (String)json.get("curp");
        this.rfc = (String)json.get("rfc");
        this.fechanacimiento = (Date)simpleDateFormat.parse((String)json.get("fechanacimiento"));
        this.nss = (String)json.get("nss");
        this.domicilio = (String)json.get("domicilio");
        this.ultimogradoestudios = (String)json.get("ultimogradoestudios");
        this.titulo = (String)json.get("titulo");
        this.cedula = (String)json.get("cedula");
        this.cartillamilitar = (String)json.get("cartillamilitar");
        this.constanciaantecedentes = (String)json.get("constanciaantecedentes");
        this.licenciamanejo = (String)json.get("licenciamanejo");
        this.licenciaportacion = (String)json.get("licenciaportacion");
        this.pertenecelicenciaempresa = (String)json.get("pertenecelicenciaempresa");
        this.tipolicenciaempresa = (String)json.get("tipolicenciaempresa");
        this.retenciones = (String)json.get("retenciones");
        this.certificadomedico = (String)json.get("certificadomedico");
        this.tiposangre = (String)json.get("tiposangre");
        this.banco = (String)json.get("banco");
        this.cuenta = (String)json.get("cuenta");
        this.claveinterbancaria = (String)json.get("claveinterbancaria");
        this.telefono = (String)json.get("telefono");
        this.correo = (String)json.get("correo");
        this.alergias = (String)json.get("alergias");
        this.enfermedades = (String)json.get("enfermedades");
        this.contactoemergencia = (String)json.get("contactoemergencia");
        this.nombrecontactoemergencia = (String)json.get("nombrecontactoemergencia");
        this.parentescoprimercontacto = (String)json.get("parentescoprimercontacto");
        this.segundocontactoemergencia = (String)json.get("segundocontactoemergencia");
        this.nombresegundocontactoemergencia = (String)json.get("nombresegundocontactoemergencia");
        this.parentescosegundocontacto = (String)json.get("parentescosegundocontacto");
        this.expediente = (String)json.get("expediente");

        
        EmpledoDAO empledoDAO = new EmpledoDAO(this.numero);
        boolean existe = ds.exists(empledoDAO);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.update(this);
        } else {
            ds.insert(this);
        }
    }

    public void delete(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.numero = ((String)json.get("numero"));
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
