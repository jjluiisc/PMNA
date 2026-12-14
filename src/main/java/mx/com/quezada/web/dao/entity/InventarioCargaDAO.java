package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import mx.com.quezada.web.bussines.InventarioBussines;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 * Misma accion de carga de inventario, con el conteo de registros nuevos.
 * El campo registros no es columna de la tabla, por eso esta clase no se
 * usa en exists, select ni insert.
 */
public class InventarioCargaDAO extends InventarioDAO {
    public int registros = 0;
    public String mensaje = "";

    public void cargaProductos(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        InventarioDAO inventarioDAO = new InventarioDAO();
        inventarioDAO.compania = (String)json.get("compania");
        inventarioDAO.flinventario = Integer.parseInt(json.get("flinventario").toString());
        if (!ds.exists(inventarioDAO))
            throw new WebException("Este Inventario ["+inventarioDAO+"] no existe.");

        InventarioBussines inventarioBussines = new InventarioBussines();
        int agregados = inventarioBussines.cargaProductosInventario(ds, inventarioDAO, soloConExistencia(json));

        Reflector.copyAllFields(inventarioDAO, this);
        this.registros = agregados;
        this.mensaje = inventarioBussines.getAvisoCarga();
    }

    public void cargaProductosLinea(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        InventarioDAO inventarioDAO = new InventarioDAO();
        inventarioDAO.compania = (String)json.get("compania");
        inventarioDAO.flinventario = Integer.parseInt(json.get("flinventario").toString());
        if (!ds.exists(inventarioDAO))
            throw new WebException("Este Inventario ["+inventarioDAO+"] no existe.");

        String linea = json.get("linea")==null ? "" : json.get("linea").toString();

        InventarioBussines inventarioBussines = new InventarioBussines();
        int agregados = inventarioBussines.cargaProductosLineaInventario(ds, inventarioDAO, linea, soloConExistencia(json));

        Reflector.copyAllFields(inventarioDAO, this);
        this.registros = agregados;
        this.mensaje = inventarioBussines.getAvisoCarga();
    }

    private boolean soloConExistencia(JSONObject json) {
        Object valor = json.get("soloExistencia");
        if (valor==null)
            return false;
        if (valor instanceof Boolean)
            return ((Boolean)valor).booleanValue();
        String texto = valor.toString();
        return "true".equalsIgnoreCase(texto) || "1".equals(texto);
    }
}
