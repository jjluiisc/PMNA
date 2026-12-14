package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class ContenedorSurtidoDetalleDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public int flcontenedor = 0;
    public int fldcontenedor = 0;
    public String status = "";
    public String codigo = "";
    public String descripcion = "";
    public String ubicacion = "";
    public String contenedor = "";
    public double piezas = 0.0;
    public double surtidas = 0.0;
    public double precio = 0.0;
    public double total = 0.0;
    public double verificadas = 0.0;

    public ContenedorSurtidoDetalleDAO() {
    }

    public ContenedorSurtidoDetalleDAO(String compania, int flcontenedor, int fldcontenedor) {
        this.compania = compania;
        this.flcontenedor = flcontenedor;
        this.fldcontenedor = fldcontenedor;
    }

    @Override
    public String getTable() {
        return "ContenedorSurtidoDetalle";
    }

    @Override
    public String getOrder() {
        return "compania, flcontenedor, fldcontenedor";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flcontenedor = "+flcontenedor+" AND fldcontenedor = "+fldcontenedor;
    }

    @Override
    public String toString() {
        return compania+";"+flcontenedor+";"+fldcontenedor;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND flcontenedor = "+flcontenedor;
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND flcontenedor = "+flcontenedor+" AND fldcontenedor > "+fldcontenedor;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND flcontenedor = "+flcontenedor+" AND fldcontenedor < "+fldcontenedor;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND flcontenedor = "+flcontenedor;
    }

    @Override
    public String getOrderFirst() {
        return "compania, flcontenedor, fldcontenedor";
    }

    @Override
    public String getOrderLast() {
        return "compania, flcontenedor, fldcontenedor DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        flcontenedor = Numero.getIntFromString(values[1]);
        fldcontenedor = Numero.getIntFromString(values[2]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        flcontenedor = Numero.getIntFromString(values[1]);
        fldcontenedor = Numero.getIntFromString(values[2]);
    }

    public void verificadas(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flcontenedor = Integer.parseInt(json.get("flcontenedor").toString());
        this.fldcontenedor = Integer.parseInt(json.get("fldcontenedor").toString());

        if (!ds.exists(this))
            throw new WebException("No existe este Contenedor Surtido Detalle ["+this+"]");

        this.contenedor = (String)json.get("contenedor");
        this.verificadas = Double.parseDouble(json.get("verificadas").toString());

        ds.update(this, new String[] {"contenedor", "verificadas"});
    }

    public void agregaContenedor(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flcontenedor = Integer.parseInt(json.get("flcontenedor").toString());
        this.fldcontenedor = Integer.parseInt(json.get("fldcontenedor").toString());

        if (!ds.exists(this))
            throw new WebException("No existe este Contenedor Surtido Detalle ["+this+"]");

        if (this.contenedor==null||this.contenedor.isEmpty())
            throw new WebException("Debe de haber capturado por lo menos un Contenedor en el Detalle para agregar otro.");

        double piezasFaltantes = this.piezas - this.verificadas;
        double piezasPorVerificar = this.surtidas - this.verificadas;
        if (piezasPorVerificar==0.0)
            throw new WebException("Este Detalle de Contenedor ya se termino de verificar.");

        this.piezas = this.verificadas;
        this.surtidas = this.verificadas;
        this.total = Numero.redondea(this.surtidas * this.precio);
        ds.update(this, new String[] {"piezas", "surtidas", "total"});

        ContenedorSurtidoDetalleDAO contenedorSurtidoDetalleDAO1 = new ContenedorSurtidoDetalleDAO();
        Reflector.copyAllFields(this, contenedorSurtidoDetalleDAO1);

        Integer maxLinea = (Integer)ds.aggregate(this, "MAX", "fldcontenedor", "compania = '"+this.compania+"' AND flcontenedor = "+this.flcontenedor);

        contenedorSurtidoDetalleDAO1.fldcontenedor = maxLinea + 1;
        contenedorSurtidoDetalleDAO1.contenedor = "";
        contenedorSurtidoDetalleDAO1.piezas = piezasFaltantes;
        contenedorSurtidoDetalleDAO1.surtidas = piezasPorVerificar;
        contenedorSurtidoDetalleDAO1.total = Numero.redondea(contenedorSurtidoDetalleDAO1.surtidas * contenedorSurtidoDetalleDAO1.precio);
        contenedorSurtidoDetalleDAO1.verificadas = 0.0d;

        ds.insert(contenedorSurtidoDetalleDAO1);
    }
}