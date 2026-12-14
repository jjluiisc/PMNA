package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseServices;
import java.util.ArrayList;
import java.util.HashMap;
import mx.com.quezada.web.bussines.entity.SubePedidoCifras;
import mx.com.quezada.web.bussines.entity.SubePedidoInconsistencia;
import mx.com.quezada.web.bussines.entity.SubePedidoValidatorInterface;
import mx.com.quezada.web.dao.entity.ClaveAlternaDAO;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.ListaPrecioDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.dao.entity.SubePedidoDAO;
import org.apache.log4j.Logger;

/**
 *
 * @author joelbecerram
 */
public class SubePedidoValidator extends WorkbookReader implements SubePedidoValidatorInterface {
    static Logger log = Logger.getLogger(SubePedidoValidator.class);
    public SubePedidoCifras cifras;
    public ArrayList<SubePedidoInconsistencia> inconsistencias;
    public ArrayList pedidos;
    public DatabaseServices ds;
    public DatabaseServices dsA;

    @Override
    public void setDatabaseServices(DatabaseServices ds, DatabaseServices dsA) {
        this.ds = ds;
        this.dsA = dsA;
    }

    public HashMap<String, ClaveAlternaDAO> getClavesAlternas(String compania) throws Exception {
        HashMap<String, ClaveAlternaDAO> claves = new HashMap<>();

        ArrayList<ClaveAlternaDAO> array = ds.select(new ClaveAlternaDAO(), "compania = '"+compania+"'");
        for(ClaveAlternaDAO claveAlternaDAO : array) {
            claves.put(claveAlternaDAO.clave, claveAlternaDAO);
        }

        return claves;
    }

    public HashMap<String, ProductoDAO> getProductos(String compania) throws Exception {
        HashMap<String, ProductoDAO> productos = new HashMap<>();

        ArrayList<ProductoDAO> array = ds.select(new ProductoDAO(), "compania = '"+compania+"'");
        for(ProductoDAO productoDAO : array) {
            productos.put(productoDAO.codigo, productoDAO);
        }

        return productos;
    }

    public HashMap<String, ListaPrecioDAO> getPrecios(ClienteDAO clienteDAO) throws Exception {
        HashMap<String, ListaPrecioDAO> precios = new HashMap<>();

        ArrayList<ListaPrecioDAO> array = ds.select(new ListaPrecioDAO(), "compania = '"+clienteDAO.compania+"' AND listaprecio = "+clienteDAO.listaprecio);
        for(ListaPrecioDAO listaPrecioDAO : array) {
            precios.put(listaPrecioDAO.codigo, listaPrecioDAO);
        }

        return precios;
    }

    @Override
    public ArrayList getPedidos() {
        return pedidos;
    }

    @Override
    public SubePedidoCifras getCifras() {
        return cifras;
    }

    @Override
    public ArrayList<SubePedidoInconsistencia> getInconsistencias() {
        return inconsistencias;
    }

    @Override
    public void validate(SubePedidoDAO subePedidoDAO) throws Exception {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
