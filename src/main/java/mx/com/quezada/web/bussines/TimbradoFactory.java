
package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebException;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.HashMap;
import mx.com.quezada.web.cfdi.entity.TimbradoCFD;
import mx.com.quezada.web.dao.entity.PACDAO;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author BURGU
 */
public class TimbradoFactory {
    private static TimbradoFactory singleton = null;
    private HashMap<String, ArrayList<TimbradoCFD>> implementaciones = null;
    private HashMap<String, Integer> contador = null;

    private TimbradoFactory() {
        implementaciones = new HashMap<>();
        contador = new HashMap<>();
    }

    public static TimbradoFactory getInstance() {
        if (singleton==null)
            singleton = new TimbradoFactory();
        return singleton;
    }

    public void init(String compania) {
        implementaciones.remove(compania);
        contador.remove(compania);
    }

    public TimbradoCFD makeTimbradoCFD(DatabaseServices ds, String compania) throws Exception {
        synchronized(implementaciones) {
            ArrayList<TimbradoCFD> implementacionesCompania = implementaciones.get(compania);
            if (implementacionesCompania==null) {
                implementacionesCompania = makeImplementaciones(ds, compania);
                implementaciones.put(compania, implementacionesCompania);
                contador.put(compania, 0);
            }

            int index = contador.get(compania);
            if (index>=implementacionesCompania.size())
                index = 0;

            TimbradoCFD timbradoCFD = implementacionesCompania.get(index++);
            contador.put(compania, index);

            return timbradoCFD;
        }
    }

    private ArrayList<TimbradoCFD> makeImplementaciones(DatabaseServices ds, String compania) throws Exception {
        ArrayList<PACDAO> pacs = ds.select(new PACDAO(), "compania = '"+compania+"' AND activo = '1'");
        if (pacs.isEmpty())
            throw new WebException("No existe ningun PAC activo");

        ArrayList<TimbradoCFD> _implementaciones = new ArrayList<>();

        for(PACDAO pacDAO : pacs) {
            HashMap<String, String> propiedades = new HashMap<>();
            JSONArray arrayPropiedades = (JSONArray)JSONValue.parse(pacDAO.propiedades);
            for (int indx=0; indx<arrayPropiedades.size(); indx++) {
                JSONObject jsonPropiedad = (JSONObject)arrayPropiedades.get(indx);
                String propiedad = (String)jsonPropiedad.get("propiedad");
                String valor = (String)jsonPropiedad.get("valor");
                propiedades.put(propiedad, valor);
            }

            Class<?> clazz = Class.forName(pacDAO.implementacion);
            Constructor<?> ctor = clazz.getConstructor(propiedades.getClass());

            for(int i=0; i<pacDAO.peso; i++) {
                TimbradoCFD timbradoCFD = (TimbradoCFD)ctor.newInstance(new Object[] {propiedades});
                _implementaciones.add(timbradoCFD);
            }
        }

        return _implementaciones;
    }
}
