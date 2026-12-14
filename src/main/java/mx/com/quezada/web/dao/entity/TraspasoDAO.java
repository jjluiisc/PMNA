
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.util.ServletUtilities;
import com.atcloud.web.WebException;
import java.util.Date;
import mx.com.quezada.web.bussines.PedidoBussines;
import mx.com.quezada.web.bussines.TraspasoBussines;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author lenovo
 */
public class TraspasoDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public int fltraspaso = 0;
    public Date fecreacion = null;
    public Date femodificacion = null;
    public String status = "";
    public String usuario = "";
    public int numalmacenorigen = 0;
    public String almacenorigen = "";
    public int numalmacendestino = 0;
    public String almacendestino = "";
    

    public TraspasoDAO(){}
    
    public TraspasoDAO(String compania, int fltraspaso){
        this.compania = compania;
        this.fltraspaso = fltraspaso;
    }
    
    @Override
    public String getTable() {
        return "Traspaso";
    }

    @Override
    public String getOrder() {
        return "compania, fltraspaso";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND fltraspaso = "+fltraspaso;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND fltraspaso > "+fltraspaso;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND fltraspaso < "+fltraspaso;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, fltraspaso";
    }

    @Override
    public String getOrderLast() {
        return "compania, fltraspaso DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        fltraspaso = Numero.getIntFromString(values[1]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        fltraspaso = Numero.getIntFromString(values[1]);
    }

    @Override
    public String toString() {
        return compania+";"+fltraspaso;
    }
    
    public void guarda(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.fltraspaso = Numero.getIntFromString((String)json.get("fltraspaso"));
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        TraspasoBussines traspasoBussines = new TraspasoBussines();
        TraspasoDAO traspasoDAO = traspasoBussines.guardaTraspaso(ds, this);

        Reflector.copyAllFields(traspasoDAO, this);
    }
    
    public void agrega(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.usuario = (String)json.get("usuario");
        this.numalmacenorigen = Numero.getIntFromString(json.get("numalmacenorigen").toString());
        this.almacenorigen = (String)json.get("almacenorigen");
        this.numalmacendestino = Numero.getIntFromString(json.get("numalmacendestino").toString());
        this.almacendestino = (String)json.get("almacendestino");
        

        TraspasoBussines traspasoBussines = new TraspasoBussines();
        TraspasoDAO traspasoDAO = traspasoBussines.agregaTraspaso(ds, compania, usuario, numalmacenorigen, almacenorigen, numalmacendestino, almacendestino);

        Reflector.copyAllFields(traspasoDAO, this);
    }

    public void borra(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.fltraspaso = Integer.parseInt(json.get("fltraspaso").toString());
        String usuario = (String)json.get("usuario");
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Este Traspaso ["+this+"] no existe.");

        this.usuario = (String)json.get("usuario");

        TraspasoBussines traspasoBussines = new TraspasoBussines();
        traspasoBussines.borraTraspaso(ds, this, usuario);
    }
    
    public void finaliza(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.fltraspaso = Integer.parseInt(json.get("fltraspaso").toString());
        String usuario = (String)json.get("usuario");
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Esta Traspaso ["+this+"] no existe.");

        this.usuario = (String)json.get("usuario");

        //TraspasoBussines traspasoBussines = new TraspasoBussines();
        //traspasoBussines.finalizaTraspaso(ds, this, usuario);
    }
}
