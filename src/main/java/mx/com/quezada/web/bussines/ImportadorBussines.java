package mx.com.quezada.web.bussines;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.sql.Connection;
import java.util.Date;
import mx.com.quezada.web.dao.engine.DatabaseDataSource;
import mx.com.quezada.web.dao.entity.AlmacenDAO;
import mx.com.quezada.web.dao.entity.ClaveAlternaDAO;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.CompraDAO;
import mx.com.quezada.web.dao.entity.CompraDetalleDAO;
import mx.com.quezada.web.dao.entity.CuentaPorCobrarDAO;
import mx.com.quezada.web.dao.entity.LineaDAO;
import mx.com.quezada.web.dao.entity.ListaPrecioDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.dao.entity.ProveedorDAO;
import mx.com.quezada.web.dao.entity.VendedorDAO;
import mx.com.quezada.web.util.Configuracion;
import org.apache.log4j.Level;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author joelbecerram
 */
public class ImportadorBussines {
    static Logger log = Logger.getLogger(ImportadorBussines.class.getName());

    public void importa() throws Exception {
        log.debug("Importa");

        String dir = Configuracion.getInstance().getProperty("importador.dir");
        if (dir==null)
            throw new WebException("No existe el directorio ["+dir+"]");

        String[] companias = {
            "02"
        };
        for(String compania : companias) {
            importaCatalogo(new ClienteDAO(), compania, new File(dir, compania+".clientes.data"));
            importaCatalogo(new VendedorDAO(), compania, new File(dir, compania+".vendedores.data"));
            importaCatalogo(new ProductoDAO(), compania, new File(dir, compania+".productos.data"));
            importaCatalogo(new ClaveAlternaDAO(), compania, new File(dir, compania+".clavesalternas.data"));
            importaCatalogo(new LineaDAO(), compania, new File(dir, compania+".lineas.data"));
            importaCatalogo(new AlmacenDAO(), compania, new File(dir, compania+".almacenes.data"));
            importaCatalogo(new ListaPrecioDAO(), compania, new File(dir, compania+".listaprecio.data"));
            importaCatalogo(new CuentaPorCobrarDAO(), compania, new File(dir, compania+".cuentaporcobrar.data"));
            importaCatalogo(new ProveedorDAO(), compania, new File(dir, compania+".proveedores.data"));
            importaOperaciones(new CompraDAO(), compania, new File(dir, compania+".compras.data"));
            importaOperaciones(new CompraDetalleDAO(), compania, new File(dir, compania+".compradetalles.data"));
            importaExistencias(compania, new File(dir, compania+".existencias.data"));
            ejecutaLimpieza(compania);
        }
    }

    private void ejecutaLimpieza(String compania) throws Exception {
        String basedatos = "quezada";
        log.debug("Conectando a base de datos ["+basedatos+"] ... ");

        log.debug("Ejecuto limpieza de datos ...");

        DatabaseDataSource databaseDataSource = new DatabaseDataSource(basedatos);
        Connection connection = databaseDataSource.getConnection();
        DatabaseServices ds = new DatabaseServices(connection);

        try {
            ds.update("UPDATE Cliente SET email = REGEXP_REPLACE(email,'[\\\\x00-\\\\x1F]','');");
            //ds.update("UPDATE Cliente SET calle = REPLACE(calle, '\\\\', '/');");
        } catch(Exception e) {
            log.error(e.getMessage(), e);
        }

        connection.close();
        databaseDataSource.close();
    }

    private void importaExistencias(String compania, File file) throws Exception {
        if (!file.exists())
            return;

        String basedatos = "quezada";
        log.debug("Conectando a base de datos ["+basedatos+"] ... ");

        DatabaseDataSource databaseDataSource = new DatabaseDataSource(basedatos);
        Connection connection = databaseDataSource.getConnection();
        DatabaseServices ds = new DatabaseServices(connection);

        try {
            log.debug("Importando Archivo ["+file.getAbsolutePath()+"] ...");
            BufferedReader in = new BufferedReader(new FileReader(file));

            int count = 0;

            String line = null;
            while((line=in.readLine())!=null) {
                count++;
                if ((count%100)==0) System.out.print(".");
                if ((count%1000)==0) log.debug(count);

                JSONObject json = (JSONObject)JSONValue.parse(line);

                try {
                    ProductoDAO productoDAO = (ProductoDAO)ds.first(new ProductoDAO(), "compania = '"+compania+"' AND codigo = '"+json.get("codigo")+"'");
                    if (productoDAO==null)
                        continue;

                    double reservada = nullOrDouble(json.get("reservada"), 0.0d);
                    double existencia = nullOrDouble(json.get("existencia"), 0.0d);
                    if (productoDAO.reservada!=reservada||productoDAO.existencia!=existencia) {
                        productoDAO.reservada = reservada;
                        productoDAO.existencia = existencia;
                        productoDAO.modificacion = new Date();
                        ds.update(productoDAO, new String[] {"reservada", "existencia", "modificacion"});
                    }
                } catch(Exception ex) {
                    log.error(ex.getMessage(), ex);
                }
            }

            log.debug(count);

            in.close();
            file.delete();

        } catch(Exception e) {
            log.error(e.getMessage(), e);
        }

        connection.close();
        databaseDataSource.close();
    }

    private void importaCatalogo(DatabaseRecord record, String compania, File file) throws Exception {
        if (!file.exists())
            return;

        String basedatos = "quezada";
        log.debug("Conectando a base de datos ["+basedatos+"] ... ");

        DatabaseDataSource databaseDataSource = new DatabaseDataSource(basedatos);
        Connection connection = databaseDataSource.getConnection();
        DatabaseServices ds = new DatabaseServices(connection);

        try {
            log.debug("Importando Archivo ["+file.getAbsolutePath()+"] ...");
            BufferedReader in = new BufferedReader(new FileReader(file));

            log.debug("Limpiando tabla ["+record.getTable()+"] ...");
            try {
                ds.delete(record, compania==null ? null : "compania = '"+compania+"'");
            } catch(Exception ex) {
                log.error(ex.toString());
            }

            log.debug("Cargo tabla ["+record.getTable()+"] ...");
            int count = 0;

            String line = null;
            while((line=in.readLine())!=null) {
                count++;
                if ((count%100)==0) System.out.print(".");
                if ((count%1000)==0) log.debug(count);

                JSONObject json = (JSONObject)JSONValue.parse(line);

                JSON.fromJson(json, record);

                //log.debug(Reflector.toStringAllFields(record));
                try {
                    ds.insert(record);
                } catch(Exception ex) {
                    //log.error(ex.toString());
                    try {
                        ds.update(record);
                    } catch(Exception eex) {
                        log.error(eex.toString());
                    }
                }
            }
            
            if(count == 0){
                VendedorDAO vendedorDAO = new VendedorDAO();
                vendedorDAO.compania = compania;
                vendedorDAO.vendedor = "VD00001";
                vendedorDAO.nombre = "MOSTRADOR";
                vendedorDAO.status = "A";
                vendedorDAO.idvendedor = 1;
                
                if(!ds.exists(vendedorDAO))
                    ds.insert(vendedorDAO);
                else
                    ds.update(vendedorDAO);
            }

            log.debug(count);

            in.close();
            file.delete();

        } catch(Exception e) {
            log.error(e.getMessage(), e);
        }

        connection.close();
        databaseDataSource.close();
    }
    
    private void importaOperaciones(DatabaseRecord record, String compania, File file) throws Exception {
        if (!file.exists())
            return;

        String basedatos = "quezada";
        log.debug("Conectando a base de datos ["+basedatos+"] ... ");

        DatabaseDataSource databaseDataSource = new DatabaseDataSource(basedatos);
        Connection connection = databaseDataSource.getConnection();
        DatabaseServices ds = new DatabaseServices(connection);

        try {
            log.debug("Importando Archivo ["+file.getAbsolutePath()+"] ...");
            BufferedReader in = new BufferedReader(new FileReader(file));

            /*log.debug("Limpiando tabla ["+record.getTable()+"] ...");
            try {
                ds.delete(record, compania==null ? null : "compania = '"+compania+"'");
            } catch(Exception ex) {
                log.error(ex.toString());
            }*/

            log.debug("Cargo tabla ["+record.getTable()+"] ...");
            int count = 0;

            String line = null;
            while((line=in.readLine())!=null) {
                count++;
                if ((count%100)==0) System.out.print(".");
                if ((count%1000)==0) log.debug(count);

                JSONObject json = (JSONObject)JSONValue.parse(line);

                JSON.fromJson(json, record);

                //log.debug(Reflector.toStringAllFields(record));
                try {
                    ds.insert(record);
                } catch(Exception ex) {
                    //log.error(ex.toString());
                    try {
                        //log.debug("Update");
                        ds.update(record);
                    } catch(Exception eex) {
                        log.error(eex.toString());
                    }
                }
            }

            log.debug(count);

            in.close();
            file.delete();

        } catch(Exception e) {
            log.error(e.getMessage(), e);
        }

        connection.close();
        databaseDataSource.close();
    }

    private Double nullOrDouble(Object value, Double defValue) {
        return value==null ? defValue : (Double)value;
    }

    public static void main(String[] args) throws Exception {
        String log4jProp = System.getProperty("log4j");
        System.out.println("Initializing log4j with: "+log4jProp);
        PropertyConfigurator.configure(log4jProp);

        LogManager.getLogger("com.atcloud").setLevel(Level.INFO);
        LogManager.getLogger("mx.com.quezada").setLevel(Level.DEBUG);

        try {
            ImportadorBussines importadorBussines = new ImportadorBussines();
            importadorBussines.importa();

        } catch(Exception e) {
            log.error(e.getMessage(), e);
        }
    }
}
