package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.web.WebException;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class CompraDetalleDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public int flcompra = 0;
    public String codigo = "";
    public String descripcion = "";
    public double existencia = 0.0d;
    public double maximo = 0.0d;
    public double minimo = 0.0d;
    public double cantidad = 0.0d;
    public double costo = 0.0d;
    public double importe = 0.0d;
    public double prdescuento = 0.0d;
    public double descuento = 0.0d;
    public double prieps = 0.0d;
    public double ieps = 0.0d;
    public double priva = 0.0d;
    public double iva = 0.0d;
    public double total = 0.0d;
    public Date femodificacion = null;
    public int partida = 0;

    public CompraDetalleDAO() {
    }

    public CompraDetalleDAO(String compania, int flcompra, String codigo) {
        this.compania = compania;
        this.flcompra = flcompra;
        this.codigo = codigo;
    }

    @Override
    public String getTable() {
        return "CompraDetalle";
    }

    @Override
    public String getOrder() {
        return "compania, flcompra, codigo";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flcompra = "+flcompra+" AND codigo = '"+codigo+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND flcompra = "+flcompra;
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND flcompra = "+flcompra+" AND codigo > '"+codigo+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND flcompra = "+flcompra+" AND codigo < '"+codigo+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND flcompra = "+flcompra;
    }

    @Override
    public String getOrderFirst() {
        return "compania, flcompra, codigo";
    }

    @Override
    public String getOrderLast() {
        return "compania, flcompra, codigo DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        flcompra = Integer.parseInt(values[1]);
        codigo = values[2];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        flcompra = Integer.parseInt(values[1]);
        codigo = values[2];
    }

    @Override
    public String toString() {
        return compania+";"+flcompra+";"+codigo;
    }

    public void guarda(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flcompra = Integer.parseInt(json.get("flcompra").toString());
        this.codigo = (String)json.get("codigo");

        boolean existe = ds.exists(this);

        ProductoDAO productoDAO = new ProductoDAO();
        productoDAO.compania = this.compania;
        productoDAO.codigo = this.codigo;

        if (!ds.exists(productoDAO))
            throw new WebException("No existe este Producto ["+productoDAO+"].");

        this.descripcion = (String)json.get("descripcion");
        this.cantidad = Double.parseDouble(json.get("cantidad").toString());
        this.costo = Double.parseDouble(json.get("costo").toString());
        this.prdescuento = Double.parseDouble(json.get("prdescuento").toString());
        this.femodificacion = new Date();

        if (this.prdescuento > 1.0)
            this.prdescuento = Numero.redondea2(this.prdescuento / 100.0);

        this.existencia = productoDAO.existencia;
        this.maximo = productoDAO.maximo;
        this.minimo = productoDAO.minimo;
        this.prieps = productoDAO.ieps;
        this.priva = productoDAO.iva;

        this.calculaNota();

        if (existe) {
            ds.update(this);
        } else {
            ds.insert(this);
        }
    }

    public void borra(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flcompra = Integer.parseInt(json.get("flcompra").toString());
        this.codigo = (String)json.get("codigo");
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Esta Compra Detalle ["+this+"] no existe.");

        ds.delete(this);
    }

    public void calculaNota() {
        cantidad = Numero.redondea2(cantidad);
        costo = Numero.redondea(costo);
        importe = Numero.redondea(costo * cantidad);
        descuento = Numero.redondea(importe * prdescuento);
        ieps = Numero.redondea((importe - descuento) * prieps);
        iva = Numero.redondea((importe - descuento) * priva);
        total = Numero.redondea(importe - descuento + ieps + iva);
    }
}
