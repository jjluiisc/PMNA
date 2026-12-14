package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Fecha;
import com.atcloud.util.Numero;
import com.atcloud.web.WebException;
import java.io.Serializable;
import java.util.Date;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.util.Constantes;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class PromocionDAO implements DatabaseRecord, DatabaseRecordABC, Serializable {
    public String compania = "";
    public int flpromocion = 0;
    public Date fecreacion = null;
    public String status = "";
    public Date femodificacion = null;
    public String codigo = "";
    public String descripcion = "";
    public String usuario = "";
    public Date feiniciovigencia = null;
    public Date fefinvigencia = null;
    public String cliente = "";
    public String nombre = "";
    public String tipo = "";
    public double escala = 0.0d;
    public double precio = 0.0d;
    public double prdescuento = 0.0d;

    public PromocionDAO() {
    }

    public PromocionDAO(String compania, int flpromocion) {
        this.compania = compania;
        this.flpromocion = flpromocion;
    }

    @Override
    public String getTable() {
        return "Promocion";
    }

    @Override
    public String getOrder() {
        return "compania, flpromocion";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flpromocion = "+flpromocion;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND flpromocion > "+flpromocion;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND flpromocion < "+flpromocion;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, flpromocion";
    }

    @Override
    public String getOrderLast() {
        return "compania, flpromocion DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        flpromocion = Integer.parseInt(values[1]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        flpromocion = Integer.parseInt(values[1]);
    }

    @Override
    public String toString() {
        return compania+";"+flpromocion;
    }

    public void guarda(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flpromocion = Numero.getIntFromString(json.get("flpromocion").toString());

        boolean existe = false;
        if (this.flpromocion!=0)
            existe = ds.exists(this);

        if (!existe) {
            this.flpromocion = GenericDAO.obtenerSiguienteFolio(ds, compania, Constantes.FOLIO_PROMOCION);
            this.fecreacion = new Date();
            this.status = "PE";
            this.codigo = (String)json.get("codigo");
            this.descripcion = (String)json.get("descripcion");
        }

        this.femodificacion = new Date();
        this.usuario = (String)json.get("usuario");
        this.feiniciovigencia = Fecha.getFecha((String)json.get("feiniciovigencia"));
        String _fefinvigencia = (String)json.get("fefinvigencia");
        this.fefinvigencia = _fefinvigencia.isEmpty() ? null : Fecha.getFecha(_fefinvigencia);
        String _cliente = (String)json.get("cliente");
        this.cliente = _cliente.isEmpty() ? null : _cliente;
        String _nombre = (String)json.get("nombre");
        this.nombre = _nombre.isEmpty() ? null : _nombre;
        this.tipo = (String)json.get("tipo");
        this.escala = Double.parseDouble(json.get("escala").toString());
        this.precio = Double.parseDouble(json.get("precio").toString());
        this.prdescuento = Double.parseDouble(json.get("prdescuento").toString());

        if (this.prdescuento > 1.0)
            this.prdescuento = Numero.getBigDecimal2(this.prdescuento / 100.0, 8).doubleValue();

        if (this.fefinvigencia!=null) {
            if (this.feiniciovigencia.after(this.fefinvigencia))
                throw new WebException("La Fecha de Fin de Vigencia debe de ser mayor a la Fecha de Inicio de Vigencia.");
        }

        if (existe) {
            ds.update(this);
            if (this.fefinvigencia==null)
                ds.updateNULL(this, "fefinvigencia");
        } else {
            ds.insert(this);
        }
    }

    public void borra(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flpromocion = Integer.parseInt(json.get("flpromocion").toString());
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Esta Promocion ["+this+"] no existe.");

        this.status = Constantes.ESTADO_BORRADO;

        ds.update(this, new String[] {"status"});
    }
}
