package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Reflector;
import com.atcloud.util.ServletUtilities;
import com.atcloud.web.WebException;
import java.text.SimpleDateFormat;
import java.util.Date;
import mx.com.quezada.web.bussines.ValidarDatosBussines;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class ProductoDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public String codigo = "";
    public String descripcion = "";
    public String descripcioncorta = "";
    public String clavealterna = "";
    public String clavealternados = "";
    public String clavelinea = "";
    public String unidadmedida = "";
    public Double unidadventa = 0.0;
    public String status = "";
    public String ubicacionpricipal = "";
    public Double peso = 0.0;
    public Double volumen = 0.0;
    public Double existencia = 0.0;
    public Double costopromedio = 0.0;
    public Double ultimocosto = 0.0;
    public String tipoproducto = "";
    public Double iva = 0.0;
    public Double ieps = 0.0;
    public String claveunidadsat = "";
    public String claveproductoservicio = "";
    public String materialpeligroso = "";
    public String clavematerialpeligroso = "";
    public String embalaje = "";
    public String descrpcionembalaje = "";
    public Date modificacion = new Date(0);
    public Date fechaalta = new Date(0);
    
    public Double minimo = 0.0;
    public Double maximo = 0.0;
    public Double reservada = 0.0;
    //public double priva = 0.0d;
    //public String linea = "";
    public String marca = "";
    public Date feultmovimiento = new Date(0);
    public String clasificacion = "V";
    
    public int idproducto = 0;
    public Double precio = 0.0;
    public String rfid = "";


    public ProductoDAO() {
    }

    public ProductoDAO(String compania, String codigo) {
        this.compania = compania;
        this.codigo = codigo;
    }

    @Override
    public String getTable() {
        return "Producto";
    }

    @Override
    public String getOrder() {
        return "compania, codigo";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND codigo = '"+codigo+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND codigo > '"+codigo+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND codigo < '"+codigo+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, codigo";
    }

    @Override
    public String getOrderLast() {
        return "compania, codigo DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        codigo = values[1];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        codigo = values[1];
    }

    @Override
    public String toString() {
        return compania+";"+codigo+";"+descripcion;
    }
    
    public void add(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.codigo = (String)json.get("codigo");
        
        Integer max = (Integer)ds.aggregate(this, "MAX", "idproducto", "1 = 1");
        if (max==null)
            max = 0;
        
        int nuevo = max + 1;
        
        String idnuevo = String.format("%08d", nuevo);
        
        String primer = idnuevo.substring(0, 1);
        String segundo = idnuevo.substring(1, 2);
        String tercer = idnuevo.substring(2, 3);
        String cuarto = idnuevo.substring(3, 4);
        String quinto = idnuevo.substring(4, 5);
        String sexto = idnuevo.substring(5, 6);
        String septimo = idnuevo.substring(6, 7);
        String octavo = idnuevo.substring(7, 8);
        int sumapares = Integer.parseInt(segundo) + Integer.parseInt(cuarto) + Integer.parseInt(sexto) + Integer.parseInt(octavo);
        int sumaimpares = (Integer.parseInt(primer) * 3) + (Integer.parseInt(tercer) * 3) + (Integer.parseInt(quinto) * 3) + (Integer.parseInt(septimo) * 3);
        int sumadatos = sumapares + sumaimpares;
        
        String cadena = Integer.toString(sumadatos);
        int ultimodigito = cadena.length() - 1;
        int verificador = 0;
        
        String digito = cadena.substring(ultimodigito, cadena.length());
        
        if (digito != "0"){
            verificador = 10 - Integer.parseInt(digito);
        }else{
            verificador = 0;
        }

        this.idproducto = nuevo;

        this.codigo = idnuevo + "" + verificador;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = ((String)json.get("compania"));
        this.codigo = ((String)json.get("codigo"));
        
        String d = this.descripcion;
        d = d.replace("\n","");
        d = d.replace("\rn","");
        this.descripcion = d;
        
        this.descripcioncorta = ((String)json.get("descripcioncorta"));
        this.clavealterna = ((String)json.get("clavealterna"));
        this.clavealternados = ((String)json.get("clavealternados"));
        this.clavelinea = ((String)json.get("clavelinea"));
        this.unidadmedida = ((String)json.get("unidadmedida"));
        this.unidadventa = Double.parseDouble(json.get("unidadventa").toString());
        this.status = ((String)json.get("status"));
        this.ubicacionpricipal = ((String)json.get("ubicacionpricipal"));
        this.peso = Double.parseDouble(json.get("peso").toString());
        this.volumen = Double.parseDouble(json.get("volumen").toString());
        this.existencia = Double.parseDouble(json.get("existencia").toString());
        this.costopromedio = Double.parseDouble(json.get("costopromedio").toString());
        this.ultimocosto = Double.parseDouble(json.get("ultimocosto").toString());
        this.tipoproducto = ((String)json.get("tipoproducto"));
        this.iva = Double.parseDouble(json.get("iva").toString());
        this.ieps = Double.parseDouble(json.get("ieps").toString());
        this.claveunidadsat = ((String)json.get("claveunidadsat"));
        this.claveproductoservicio = ((String)json.get("claveproductoservicio"));

        ServletUtilities.fromJSON(this, json);
        if(this.materialpeligroso.equals("1"))
            if(this.clavematerialpeligroso.isBlank() || this.clavematerialpeligroso.isEmpty())
                throw new WebException("Este producto ["+this+"] requiere clave de material peligroso.");
        
        this.embalaje = ((String)json.get("embalaje"));
        this.descrpcionembalaje = ((String)json.get("descrpcionembalaje"));
        this.modificacion = new Date();
        this.fechaalta = new Date();
        this.minimo = Double.parseDouble(json.get("minimo").toString());
        this.maximo = Double.parseDouble(json.get("maximo").toString());
        this.reservada = Double.parseDouble(json.get("reservada").toString());
        this.marca = ((String)json.get("marca"));
        this.feultmovimiento = new Date();
        this.clasificacion = ((String)json.get("clasificacion"));
        this.idproducto = Integer.parseInt(json.get("idproducto").toString());
        
        ValidarDatosBussines validarDatosBussines = new ValidarDatosBussines();
        ProductoDAO productoDAO = validarDatosBussines.guardaproducto(ds, this.compania, this.codigo, this.descripcion, this.descripcioncorta, this.clavealterna, this.clavealternados, 
                this.clavelinea, this.unidadmedida, this.unidadventa, this.status, this.ubicacionpricipal, this.peso, this.volumen, this.existencia, this.costopromedio, this.ultimocosto, 
                this.tipoproducto, this.iva, this.ieps, this.claveunidadsat, this.claveproductoservicio, this.materialpeligroso, this.clavematerialpeligroso, this.embalaje, this.descrpcionembalaje, 
                this.modificacion, this.fechaalta, this.minimo, this.maximo, this.reservada, this.marca, this.feultmovimiento, this.clasificacion, this.idproducto);
        
        Reflector.copyAllFields(productoDAO, this);
        
        //if (existe) {
        //    ds.update(this);
        //} else {            
        //    this.clasificacion = "V";
        //    this.reservada = 0.0;
        //    ds.insert(this);
        //}
    }

    public void delete(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = ((String)json.get("compania"));
        this.codigo = ((String)json.get("codigo"));
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
