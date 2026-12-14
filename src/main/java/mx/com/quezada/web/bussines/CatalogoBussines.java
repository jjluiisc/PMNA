package mx.com.quezada.web.bussines;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.net.PostResponse;
import com.atcloud.net.URLRequests;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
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
import net.schmizz.sshj.SSHClient;
import net.schmizz.sshj.sftp.SFTPClient;
import org.apache.log4j.Level;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;
import org.json.simple.JSONObject;

public class CatalogoBussines {
    static Logger log = Logger.getLogger(CatalogoBussines.class);
    private File dataDir = null;
    private ArrayList<File> files = new ArrayList<>();
    public boolean actualizaClientes = false;
    public boolean actualizaCuentaPorCobrar = false;
    public boolean actualizaProductos = false;
    public boolean actualizaExistencias = false;
    public boolean actualizaProveedores = false;
    public boolean actualizaOrdenesCompra = false;

    public void parseArgs(String[] args) {
        for(int indx=0; indx<args.length; indx++) {
            if (args[indx].compareTo("--todos")==0) {
                actualizaClientes = true;
                actualizaCuentaPorCobrar = true;
                actualizaProductos = true;
                actualizaExistencias = true;
                actualizaProveedores = true;
                actualizaOrdenesCompra = true;
            }
            else if (args[indx].compareTo("--actualizaClientes")==0) {
                actualizaClientes = true;
            }
            else if (args[indx].compareTo("--actualizaCuentaPorCobrar")==0) {
                actualizaCuentaPorCobrar = true;
            }
            else if (args[indx].compareTo("--actualizaProductos")==0) {
                actualizaProductos = true;
            }
            else if (args[indx].compareTo("--actualizaExistencias")==0) {
                actualizaExistencias = true;
            }
            else if (args[indx].compareTo("--actualizaProveedores")==0) {
                actualizaProveedores = true;
            }
            else if(args[indx].compareTo("--actualizaOrdenesCompra")==0){
                actualizaOrdenesCompra = true;
            }
        }
    }

    public void setDataDir(File dataDir) {
        this.dataDir = dataDir;
    }

    public void actualizaCatalogos(String compania, String catalogos) throws Exception {
        if (actualizaClientes)
            actualizaCatalogosClientes(compania, catalogos);
        if (actualizaCuentaPorCobrar)
            actualizaCuentaPorCobrar(compania, catalogos);
        if (actualizaProductos)
            actualizaCatalogosProductos(compania, catalogos);
        if (actualizaExistencias)
            actualizaExistencias(compania, catalogos);
        if (actualizaProveedores)
            actualizaCatalogosProveedores(compania, catalogos);
        if (actualizaOrdenesCompra)
            actualizaOrdenesCompra(compania, catalogos);
    }

    public void actualizaExistencias(String compania, String catalogos) throws Exception {
        log.debug("Conectando a base de datos ["+compania+"] ... ");

        DatabaseDataSource databaseDataSource1 = new DatabaseDataSource("quezada");
        Connection connection1 = databaseDataSource1.getConnection();
        DatabaseServices ds = new DatabaseServices(connection1);

        //
        // Existencias Reservadas de Pedidos
        //
        HashMap<String, Double> reservadas = new HashMap<>();

        log.debug("Existencias Reservadas en Pedidos ...");
        String sql = "SELECT pd.codigo, SUM(pd.cantidad) AS cantidad "
                +"FROM Pedido p INNER JOIN PedidoDetalle pd ON pd.compania = p.compania AND pd.flpedido = p.flpedido "
                +"WHERE p.compania = '"+compania+"' AND p.status NOT IN ('CA','BO') "
                +"GROUP BY pd.compania, pd.codigo";
        ArrayList<DatabaseRecordEntity> pedidos = ds.collection(sql);
        for(DatabaseRecordEntity record : pedidos) {
            String codigo = record.getString("codigo");
            Double cantidad = record.getDouble("cantidad");

            reservadas.put(codigo, cantidad);
        }

        connection1.close();
        databaseDataSource1.close();

        //
        DatabaseDataSource databaseDataSource = new DatabaseDataSource(compania);
        Connection connection = databaseDataSource.getConnection();
        DatabaseServices dsA = new DatabaseServices(connection);
        
        //
        // Existencias Multialmacenes
        //
        String almacenes = null;
        if (compania.equals("01"))
            almacenes = "1,5,6,18,19,15";
        else if (compania.equals("02"))
            almacenes = "1,5,14,15";
        else if (compania.equals("03"))
            almacenes = "1,3";
        
        HashMap<String, Double> multialmacenes = new HashMap<>();

        if (almacenes!=null) {
            log.debug("Existencias de Almacenes ...");

            sql = "SELECT CVE_ART, SUM(EXIST) AS EXIST "
                    +"FROM MULT"+catalogos+" "
                    +"WHERE CVE_ALM IN ("+almacenes+") "
                    +"GROUP BY CVE_ART";
            log.debug(sql);
            ArrayList<DatabaseRecordEntity> existenciasM = dsA.collection(sql);

            log.debug("Son ["+existenciasM.size()+"] Existencias de Almacenes ...");

            for(DatabaseRecordEntity record : existenciasM) {
                String codigo = record.getString("CVE_ART");
                Double existencia = record.getDouble("EXIST");

                multialmacenes.put(codigo, existencia);
            }
        }        
        
        //
        // Existencias
        //
        log.debug("Subiendo Existencias ...");

        sql = "SELECT CVE_ART, EXIST "
                +"FROM INVE"+catalogos;
        log.debug(sql);
        ArrayList<DatabaseRecordEntity> existencias = dsA.collection(sql);

        log.debug("Son ["+existencias.size()+"] Existencias ...");

        log.debug("Cargo Existencias ...");
        File outFile = new File(dataDir, compania+".existencias.data");
        log.debug(outFile.getAbsolutePath());
        FileOutputStream out = new FileOutputStream(outFile);
        PrintStream ps = new PrintStream(out);

        int count = 0;
        for(DatabaseRecordEntity record : existencias) {
            count++;
            if ((count%100)==0) System.out.print(".");
            if ((count%1000)==0) log.debug(count);

            JSONObject json = new JSONObject();

            String codigo = record.getString("CVE_ART");
            Double existencia = multialmacenes.get(codigo);
            if (existencia==null)
                existencia = 0.0;

            Double reservada = reservadas.get(codigo);
            if (reservada==null)
                reservada = 0.0;
            
            json.put("codigo", codigo);
            json.put("existencia", existencia);
            json.put("reservada", reservada);

            ps.print(json.toString());
            ps.println();
        }

        ps.close();
        out.close();
        files.add(outFile);

        //
        //
        //
        log.debug("Fin conexion.");

        connection.close();
        databaseDataSource.close();
    }

    public void actualizaCatalogosProductos(String compania, String catalogos) throws Exception {
        log.debug("Conectando a base de datos ["+compania+"] ... ");

        DatabaseDataSource databaseDataSource = new DatabaseDataSource(compania);
        Connection connection = databaseDataSource.getConnection();
        DatabaseServices dsA = new DatabaseServices(connection);

        //
        // Productos
        //
        log.debug("Subiendo Productos ...");

        String sql = "SELECT i.CVE_ART, i.DESCR, i.LIN_PROD, i.UNI_MED, i.UNI_EMP, "
                +"ml.EXIST, i.COSTO_PROM, i.ULT_COSTO, i.STATUS, i.PESO, i.VOLUMEN, i.VERSION_SINC, i.TIPO_ELE, "
                +"ic.CAMPLIB6  AS PRECIO,  ic.CAMPLIB12 AS RFID, ii.IMPUESTO4 "
                +"FROM INVE"+catalogos+" i "
                +"LEFT JOIN INVE_CLIB"+catalogos+" ic ON ic.CVE_PROD = i.CVE_ART "
                +"LEFT JOIN MULT"+catalogos+" ml ON ml.CVE_ART = i.CVE_ART AND ml.CVE_ALM = 1 "
                +"INNER JOIN IMPU02 ii ON i.CVE_ESQIMPU = ii.CVE_ESQIMPU "
                +"WHERE i.STATUS = 'A' ";
        log.debug(sql);
        ArrayList<DatabaseRecordEntity> productos = dsA.collection(sql);

        log.debug("Son ["+productos.size()+"] Productos ...");

        log.debug("Cargo Productos ...");

        File outFile = new File(dataDir, compania+".productos.data");
        log.debug(outFile.getAbsolutePath());
        FileOutputStream out = new FileOutputStream(outFile);
        PrintStream ps = new PrintStream(out);

        int count = 0;
        for(DatabaseRecordEntity record : productos) {
            count++;
            if ((count%100)==0) System.out.print(".");
            if ((count%1000)==0) log.debug(count);

            ProductoDAO productoDAO = new ProductoDAO();
            productoDAO.compania = compania;
            productoDAO.codigo = record.getString("CVE_ART");
            productoDAO.descripcion = record.getString("DESCR");
            productoDAO.clavelinea = record.getString("LIN_PROD");
            productoDAO.unidadmedida = record.getString("UNI_MED");
            //productoDAO.unidadesempaque = nullOrDouble(record.get("UNI_EMP"));
            productoDAO.reservada = 0.0d;
            productoDAO.existencia = nullOrDouble(record.get("EXIST"), 0.0d);
            productoDAO.costopromedio = nullOrDouble(record.get("COSTO_PROM"));
            productoDAO.ultimocosto = nullOrDouble(record.get("ULT_COSTO"));
            productoDAO.precio = nullOrDouble(record.get("PRECIO"), 0.0d);
            productoDAO.rfid = record.getString("RFID");
            //productoDAO.ultimocostocalculado = nullOrDouble(record.get("ULTIMOCOSTOCALCULADO"));
            productoDAO.status = record.getString("STATUS");
            //if (record.getString("CAMPLIB7")==null||record.getString("CAMPLIB7").isBlank()){
            //    productoDAO.clasificacion = "V";
            //}else{
            //    productoDAO.clasificacion = record.getString("CAMPLIB7");
            //}
            productoDAO.peso = nullOrDouble(record.get("PESO"));
            productoDAO.volumen = nullOrDouble(record.get("VOLUMEN"));
            productoDAO.iva = nullOrDouble(record.get("IMPUESTO4"))/100;
            productoDAO.modificacion = record.getDate("VERSION_SINC");
            productoDAO.tipoproducto = record.getString("TIPO_ELE");
            
            //log.debug(Reflector.toStringAllFields(productoDAO));

            JSONObject json = JSON.jsonObject(productoDAO);
            ps.print(json.toString());
            ps.println();
        }

        ps.close();
        out.close();
        files.add(outFile);

        //
        // Claves Alternas
        //
        log.debug("Subiendo Claves Alternas ...");

        sql = "SELECT CVE_ART, CVE_ALTER "
                +"FROM CVES_ALTER"+catalogos;
        log.debug(sql);
        ArrayList<DatabaseRecordEntity> clavesalternas = dsA.collection(sql);

        log.debug("Son ["+clavesalternas.size()+"] Claves Alternas ...");

        log.debug("Cargo Claves Alternas ...");

        outFile = new File(dataDir, compania+".clavesalternas.data");
        log.debug(outFile.getAbsolutePath());
        out = new FileOutputStream(outFile);
        ps = new PrintStream(out);

        count = 0;
        for(DatabaseRecordEntity record : clavesalternas) {
            count++;
            if ((count%100)==0) System.out.print(".");
            if ((count%1000)==0) log.debug(count);

            ClaveAlternaDAO claveAlternaDAO = new ClaveAlternaDAO();
            claveAlternaDAO.compania = compania;
            claveAlternaDAO.codigo = record.getString("CVE_ART");
            claveAlternaDAO.clave = record.getString("CVE_ALTER");
            claveAlternaDAO.modificacion = new Date();

            //log.debug(Reflector.toStringAllFields(claveAlternaDAO));

            JSONObject json = JSON.jsonObject(claveAlternaDAO);
            ps.print(json.toString());
            ps.println();
        }

        ps.close();
        out.close();
        files.add(outFile);

        //
        // Lineas
        //
        log.debug("Subiendo Lineas ...");

        sql = "SELECT CVE_LIN, DESC_LIN "
                +"FROM CLIN"+catalogos;
        log.debug(sql);
        ArrayList<DatabaseRecordEntity> lineas = dsA.collection(sql);

        log.debug("Son ["+lineas.size()+"] Lineas ...");

        log.debug("Cargo Lineas ...");

        outFile = new File(dataDir, compania+".lineas.data");
        log.debug(outFile.getAbsolutePath());
        out = new FileOutputStream(outFile);
        ps = new PrintStream(out);

        count = 0;
        for(DatabaseRecordEntity record : lineas) {
            count++;
            if ((count%100)==0) System.out.print(".");
            if ((count%1000)==0) log.debug(count);

            LineaDAO lineaDAO = new LineaDAO();
            lineaDAO.compania = compania;
            lineaDAO.linea = record.getString("CVE_LIN");
            lineaDAO.descripcion = record.getString("DESC_LIN");

            //log.debug(Reflector.toStringAllFields(lineaDAO));

            JSONObject json = JSON.jsonObject(lineaDAO);
            ps.print(json.toString());
            ps.println();
        }

        ps.close();
        out.close();
        files.add(outFile);

        //
        // Almacenes
        //
        log.debug("Leyendo Almacenes ...");

        sql = "SELECT CVE_ALM, DESCR "
                +"FROM ALMACENES"+catalogos;
        log.debug(sql);
        ArrayList<DatabaseRecordEntity> bodegas = dsA.collection(sql);

        log.debug("Son ["+bodegas.size()+"] Almacenes ...");

        log.debug("Cargo Almacenes ...");

        outFile = new File(dataDir, compania+".almacenes.data");
        log.debug(outFile.getAbsolutePath());
        out = new FileOutputStream(outFile);
        ps = new PrintStream(out);

        count = 0;
        for(DatabaseRecordEntity record : bodegas) {
            count++;
            if ((count%100)==0) System.out.print(".");
            if ((count%1000)==0) log.debug(count);

            AlmacenDAO almacenDAO = new AlmacenDAO();
            almacenDAO.compania = compania;
            almacenDAO.almacen = record.getInt("CVE_ALM");
            almacenDAO.descripcion = record.getString("DESCR");

            //log.debug(Reflector.toStringAllFields(almacenDAO));

            JSONObject json = JSON.jsonObject(almacenDAO);
            ps.print(json.toString());
            ps.println();
        }

        ps.close();
        out.close();
        files.add(outFile);

        //
        // Listas de Precio
        //
        log.debug("Subiendo Listas de Precio ...");

        sql = "SELECT DISTINCT LISTA_PREC "
                +"FROM CLIE"+catalogos;
        log.debug(sql);
        ArrayList<DatabaseRecordEntity> alistas = dsA.collection(sql);

        ArrayList<Integer> listasprecio = new ArrayList<>();
        for(DatabaseRecordEntity record : alistas) {
            Integer listaprecio = nullOrInteger(record.get("LISTA_PREC"));
            if (listaprecio!=null)
                listasprecio.add(listaprecio);
        }
        if (listasprecio.isEmpty())
            listasprecio.add(1);

        StringBuilder slistasprecio = new StringBuilder();
        listasprecio.forEach(listaprecio -> {
            slistasprecio.append(listaprecio).append(",");
        });
        slistasprecio.deleteCharAt(slistasprecio.length() - 1);

        sql = "SELECT CVE_ART, CVE_PRECIO, PRECIO, VERSION_SINC "
                +"FROM PRECIO_X_PROD"+catalogos+" "
                +"WHERE CVE_PRECIO IN ("+slistasprecio.toString()+")";
        log.debug(sql);
        ArrayList<DatabaseRecordEntity> clasificaciones = dsA.collection(sql);

        log.debug("Son ["+clasificaciones.size()+"] Listas de Precio ...");

        outFile = new File(dataDir, compania+".listaprecio.data");
        log.debug(outFile.getAbsolutePath());
        out = new FileOutputStream(outFile);
        ps = new PrintStream(out);

        for(DatabaseRecordEntity record : clasificaciones) {
            ListaPrecioDAO listaPrecioDAO = new ListaPrecioDAO();
            listaPrecioDAO.compania = compania;
            listaPrecioDAO.codigo = record.getString("CVE_ART");
            listaPrecioDAO.listaprecio = nullOrInteger(record.get("CVE_PRECIO"));
            listaPrecioDAO.precio = nullOrDouble(record.get("PRECIO"));
            listaPrecioDAO.modificacion = record.getDate("VERSION_SINC");

            //log.debug(Reflector.toStringAllFields(productoDAO));

            JSONObject json = JSON.jsonObject(listaPrecioDAO);
            ps.print(json.toString());
            ps.println();
        }

        ps.close();
        out.close();
        files.add(outFile);

        //
        //
        //
        log.debug("Fin conexion.");

        connection.close();
        databaseDataSource.close();
    }

    public void actualizaCuentaPorCobrar(String compania, String catalogos) throws Exception {
        log.debug("Conectando a base de datos ["+compania+"] ... ");

        DatabaseDataSource databaseDataSource = new DatabaseDataSource(compania);
        Connection connection = databaseDataSource.getConnection();
        DatabaseServices dsA = new DatabaseServices(connection);

        //
        // Cuenta Por Cobrar
        //
        log.debug("Subiendo Cuenta Por Cobrar ...");

        String sql = "SELECT cc.CVE_CLIE, cc.REFER, cc.NUM_CPTO, cc.NUM_CARGO, cc.DOCTO, cc.FECHA_APLI, cc.FECHA_VENC, "
                +"cc.IMPORTE, COALESCE(SUM(ccd.IMPORTE * cc.SIGNO * ccd.SIGNO), 0) AS PAGOS "
                +"FROM CUEN_M"+catalogos+" cc LEFT JOIN CUEN_DET"+catalogos+" ccd "
                +"ON cc.CVE_CLIE = ccd.CVE_CLIE AND cc.REFER = ccd.REFER AND cc.NUM_CARGO = ccd.NUM_CARGO AND cc.NUM_CPTO = ccd.ID_MOV "
                +"GROUP BY cc.CVE_CLIE, cc.REFER, cc.NUM_CPTO, cc.NUM_CARGO, cc.DOCTO, cc.FECHA_APLI, cc.FECHA_VENC, cc.IMPORTE";
        log.debug(sql);
        ArrayList<DatabaseRecordEntity> cxc = dsA.collection(sql);

        log.debug("Son ["+cxc.size()+"] Cuenta Por Cobrar ...");

        File outFile = new File(dataDir, compania+".cuentaporcobrar.data");
        log.debug(outFile.getAbsolutePath());
        FileOutputStream out = new FileOutputStream(outFile);
        PrintStream ps = new PrintStream(out);

        log.debug("Cargo Cuenta Por Cobrar ...");

        int count = 0;
        for(DatabaseRecordEntity record : cxc) {
            count++;
            if ((count%100)==0) System.out.print(".");
            if ((count%1000)==0) log.debug(count);

            CuentaPorCobrarDAO cuentaPorCobrarDAO = new CuentaPorCobrarDAO();
            cuentaPorCobrarDAO.compania = compania;
            cuentaPorCobrarDAO.cliente = record.getString("CVE_CLIE");
            cuentaPorCobrarDAO.documento = record.getString("REFER");
            cuentaPorCobrarDAO.documento = record.getString("DOCTO");
            cuentaPorCobrarDAO.fecha = record.getDate("FECHA_APLI");
            cuentaPorCobrarDAO.vencimiento = record.getDate("FECHA_VENC");
            cuentaPorCobrarDAO.total = nullOrDouble(record.get("IMPORTE"));
            cuentaPorCobrarDAO.pagado = nullOrDouble(record.get("PAGOS"));
            cuentaPorCobrarDAO.saldo = Numero.redondea(
                    (cuentaPorCobrarDAO.total!=null ? cuentaPorCobrarDAO.total : 0.0d)
                    + (cuentaPorCobrarDAO.pagado!=null ? cuentaPorCobrarDAO.pagado : 0.0d));

            // Solo con saldo
            if (cuentaPorCobrarDAO.saldo==0)
                continue;

            //log.debug(Reflector.toStringAllFields(cuentaPorCobrarDAO));

            JSONObject json = JSON.jsonObject(cuentaPorCobrarDAO);
            ps.print(json.toString());
            ps.println();
        }

        ps.close();
        out.close();
        files.add(outFile);

        //
        //
        //
        log.debug("Fin conexion.");

        connection.close();
        databaseDataSource.close();
    }

    public void actualizaCatalogosClientes(String compania, String catalogos) throws Exception {
        log.debug("Conectando a base de datos ["+compania+"] ... ");

        DatabaseDataSource databaseDataSource = new DatabaseDataSource(compania);
        Connection connection = databaseDataSource.getConnection();
        DatabaseServices dsA = new DatabaseServices(connection);

        //
        // Clientes
        //
        log.debug("Subiendo Clientes ...");

        String sql = "SELECT c.CLAVE, c.NOMBRE, c.RFC, c.STATUS, c.CALLE, c.NUMINT, c.NUMEXT, "
                +"c.COLONIA, c.LOCALIDAD, c.MUNICIPIO, c.ESTADO, c.PAIS, c.CODIGO, c.TELEFONO, c.EMAILPRED, "
                +"c.CON_CREDITO, c.DIASCRED, c.LIMCRED, c.SALDO, c.DESCUENTO, c.CVE_VEND, c.LISTA_PREC, "
                +"c.LAT_GENERAL, c.LON_GENERAL, c.CVE_PAIS_SAT, c.VERSION_SINC "
                +"FROM CLIE"+catalogos+" c "
                +"LEFT JOIN CLIE_CLIB"+catalogos+" cl ON c.CLAVE = cl.CVE_CLIE ";
        log.debug(sql);
        ArrayList<DatabaseRecordEntity> clientes = dsA.collection(sql);

        log.debug("Son ["+clientes.size()+"] Clientes ...");

        File outFile = new File(dataDir, compania+".clientes.data");
        log.debug(outFile.getAbsolutePath());
        FileOutputStream out = new FileOutputStream(outFile);
        PrintStream ps = new PrintStream(out);

        log.debug("Cargo Clientes ...");

        int count = 0;
        for(DatabaseRecordEntity record : clientes) {
            count++;
            if ((count%100)==0) System.out.print(".");
            if ((count%1000)==0) log.debug(count);

            ClienteDAO clienteDAO = new ClienteDAO();
            clienteDAO.compania = compania;
            clienteDAO.cliente = record.getString("CLAVE");
            clienteDAO.nombre = record.getString("NOMBRE");
            clienteDAO.rfc = (String)record.get("RFC");
            clienteDAO.status = (String)record.get("STATUS");
            clienteDAO.telefono = (String)record.get("TELEFONO");
            clienteDAO.email = (String)record.get("EMAILPRED");
            clienteDAO.credito = (String)record.get("CON_CREDITO");
            clienteDAO.plazo = nullOrInteger(record.get("DIASCRED"));
            clienteDAO.limitecredito = nullOrDouble(record.get("LIMCRED"));
            clienteDAO.saldo = nullOrDouble(record.get("SALDO"));
            clienteDAO.prdescuento = nullOrDouble(record.get("DESCUENTO"));
            clienteDAO.vendedor = ((String)record.get("CVE_VEND") == null ? "VD00001":(String)record.get("CVE_VEND"));
            clienteDAO.listaprecio = nullOrInteger(record.get("LISTA_PREC"));
            //clienteDAO.latitud = nullOrDouble(record.get("LAT_GENERAL"));
            //clienteDAO.longitud = nullOrDouble(record.get("LON_GENERAL"));
            clienteDAO.clavepais = (String)record.get("CVE_PAIS_SAT");           
            clienteDAO.modificacion = record.getDate("VERSION_SINC");

            //log.debug(Reflector.toStringAllFields(clienteDAO));

            JSONObject json = JSON.jsonObject(clienteDAO);
            ps.print(json.toString());
            ps.println();
        }

        ps.close();
        out.close();
        files.add(outFile);

        //
        // Vendedores
        //
        log.debug("Subiendo Vendedores ...");

        sql = "SELECT CVE_VEND, STATUS, NOMBRE, CLASIFIC, COMI, VERSION_SINC "
                +"FROM VEND"+catalogos;
        log.debug(sql);
        ArrayList<DatabaseRecordEntity> vendedores = dsA.collection(sql);

        log.debug("Son ["+vendedores.size()+"] Vendedores ...");

        outFile = new File(dataDir, compania+".vendedores.data");
        log.debug(outFile.getAbsolutePath());
        out = new FileOutputStream(outFile);
        ps = new PrintStream(out);

        for(DatabaseRecordEntity record : vendedores) {
            VendedorDAO vendedorDAO = new VendedorDAO();
            vendedorDAO.compania = compania;
            vendedorDAO.vendedor = record.getString("CVE_VEND");
            vendedorDAO.status = record.getString("STATUS");
            vendedorDAO.nombre = record.getString("NOMBRE");
            vendedorDAO.modificacion = record.getDate("VERSION_SINC");

            //log.debug(Reflector.toStringAllFields(vendedorDAO));

            JSONObject json = JSON.jsonObject(vendedorDAO);
            ps.print(json.toString());
            ps.println();
        }

        ps.close();
        out.close();
        files.add(outFile);

        //
        //
        //
        log.debug("Fin conexion.");

        connection.close();
        databaseDataSource.close();
    }
    
    public void actualizaCatalogosProveedores(String compania, String catalogos) throws Exception {
        log.debug("Conectando a base de datos ["+compania+"] ... ");

        DatabaseDataSource databaseDataSource = new DatabaseDataSource(compania);
        Connection connection = databaseDataSource.getConnection();
        DatabaseServices dsA = new DatabaseServices(connection);

        //
        // Proveedores
        //
        log.debug("Subiendo Proveedores ...");
                
        String sql = "SELECT p.CLAVE, p.STATUS, p.NOMBRE, p.RFC, p.CALLE, p.NUMINT, p.NUMEXT, p.COLONIA, p.CODIGO, p.LOCALIDAD, "
                +"p.MUNICIPIO, p.ESTADO, p.CVE_PAIS, p.NACIONALIDAD, p.TELEFONO, p.CLASIFIC, p.FAX, p.PAG_WEB, p.CURP,  "
                +"p.CVE_ZONA, p.CON_CREDITO, p.DIASCRED, p.LIMCRED, p.SALDO, p.FORMA_PAGO, p.MAIL "
                +"FROM PROV"+catalogos+" p ";
                
        log.debug(sql);
        ArrayList<DatabaseRecordEntity> proveedores = dsA.collection(sql);

        log.debug("Son ["+proveedores.size()+"] Proveedores ...");

        File outFile = new File(dataDir, compania+".proveedores.data");
        log.debug(outFile.getAbsolutePath());
        FileOutputStream out = new FileOutputStream(outFile);
        PrintStream ps = new PrintStream(out);

        log.debug("Cargo Proveedores ...");

        int count = 0;
        for(DatabaseRecordEntity record : proveedores) {
            count++;
            if ((count%100)==0) System.out.print(".");
            if ((count%1000)==0) log.debug(count);

            ProveedorDAO proveedorDAO = new ProveedorDAO();
            proveedorDAO.compania = compania;
            proveedorDAO.proveedor = record.getString("CLAVE");
            proveedorDAO.razonsocial = record.getString("NOMBRE");
            proveedorDAO.rfc = (String)record.get("RFC");
            
            proveedorDAO.calle = (String)record.get("CALLE");
            proveedorDAO.interior = (String)record.get("NUMINT");
            proveedorDAO.exterior = (String)record.get("NUMEXT");
            proveedorDAO.colonia = (String)record.get("COLONIA");
            proveedorDAO.localidad = (String)record.get("LOCALIDAD");
            proveedorDAO.poblacion = (String)record.get("MUNICIPIO");
            proveedorDAO.entidadfederativa = (String)record.get("ESTADO");
            proveedorDAO.pais = (String)record.get("CVE_PAIS");
            proveedorDAO.codigopostal = (String)record.get("CODIGO");
            proveedorDAO.telefono = (String)record.get("TELEFONO");            
            proveedorDAO.email = (String)record.get("MAIL");
            proveedorDAO.credito = (String)record.get("CON_CREDITO");
            
            proveedorDAO.diasplazo = nullOrInteger(record.get("DIASCRED"));
            proveedorDAO.saldo = nullOrDouble(record.get("SALDO"));
            proveedorDAO.limitecredito = nullOrDouble(record.get("LIMCRED"));
            
            //log.debug(Reflector.toStringAllFields(proveedorDAO));

            JSONObject json = JSON.jsonObject(proveedorDAO);
            ps.print(json.toString());
            ps.println();
        }

        ps.close();
        out.close();
        files.add(outFile);
        
        //
        
        //
        //
        //

        log.debug("Fin conexion.");

        connection.close();
        databaseDataSource.close();
    }
    
    public void actualizaOrdenesCompra(String compania, String catalogos) throws Exception {
        log.debug("Conectando a base de datos ["+compania+"] ... ");

        DatabaseDataSource databaseDataSource = new DatabaseDataSource(compania);
        Connection connection = databaseDataSource.getConnection();
        DatabaseServices dsA = new DatabaseServices(connection);
        
        //
        // Compras
        //
        
        String claves = ""; 

        log.debug("Compras ...");

        String sql = "SELECT C.FECHAELAB, C.CVE_DOC, C.FOLIO, C.CVE_CLPV, C.STATUS, "
                +"(SELECT SUM(D.CANT) FROM PAR_COMPO"+catalogos+" D WHERE D.CVE_DOC = C.CVE_DOC) AS COMPRADAS "
                +"FROM COMPO"+catalogos+" C WHERE  C.FECHAELAB > DATEADD(MONTH, -3, CURRENT_DATE) ";
        
        log.debug(sql);
        
        ArrayList<DatabaseRecordEntity> compras = dsA.collection(sql);

        log.debug("Son ["+compras.size()+"] Ordenes de compra ...");

        File outFile = new File(dataDir, compania+".compras.data");
        log.debug(outFile.getAbsolutePath());
        FileOutputStream out = new FileOutputStream(outFile);
        PrintStream ps = new PrintStream(out);

        log.debug("Cargo Compras ...");

        int count = 0;
        for(DatabaseRecordEntity record : compras) {
            
            if(count == 0)
                claves = claves +"'"+record.getString("CVE_DOC")+"'";
            else
                claves = claves +",'"+record.getString("CVE_DOC")+"'";
            
            count++;
            if ((count%100)==0) System.out.print(".");
            if ((count%1000)==0) log.debug(count);

            CompraDAO compraDAO = new CompraDAO();
            compraDAO.compania = compania;
            compraDAO.flcompra = record.getInt("FOLIO");
            compraDAO.proveedor = record.getString("CVE_CLPV");
            compraDAO.fecreacion = record.getDate("FECHAELAB");            
            compraDAO.status = record.getString("STATUS");
            compraDAO.compradas = nullOrDouble(record.get("COMPRADAS"));
            compraDAO.recibidas = 0.0;
            compraDAO.usuario = "operador";
            compraDAO.femodificacion = new Date();
            compraDAO.documento = record.getString("CVE_DOC");
            
            //log.debug(Reflector.toStringAllFields(compraDAO));

            JSONObject json = JSON.jsonObject(compraDAO);
            ps.print(json.toString());
            ps.println();
        }

        ps.close();
        out.close();
        files.add(outFile);
        
        //
        // Compras detalles
        //
        log.debug("Subiendo Compras detalles ...");


        sql = "SELECT D.CVE_DOC, D.NUM_PAR, D.CVE_ART, D.CANT, D.PXR, D.PREC, D.COST, D.IMPU4, D.IMP4APLA, D.TOTIMP4, D.DESCU, "
            +"D.TOT_PARTIDA, D.MAN_IEPS, D.APL_MAN_IMP, D.CUOTA_IEPS, D.APL_MAN_IEPS, I.DESCR, D.NUM_PAR "
            +"FROM PAR_COMPO"+catalogos+" D INNER JOIN INVE"+catalogos+" I ON D.CVE_ART = I.CVE_ART "
            +"WHERE D.CVE_DOC IN ("+claves+")";
        
        log.debug(sql);
        ArrayList<DatabaseRecordEntity> detalles = dsA.collection(sql);

        log.debug("Son ["+detalles.size()+"] Compras detalles ...");

        outFile = new File(dataDir, compania+".compradetalles.data");
        log.debug(outFile.getAbsolutePath());
        out = new FileOutputStream(outFile);
        ps = new PrintStream(out);

        for(DatabaseRecordEntity record : detalles) {
            CompraDetalleDAO compraDetalleDAO = new CompraDetalleDAO();
            compraDetalleDAO.compania = compania;
            compraDetalleDAO.flcompra = Integer.parseInt(record.getString("CVE_DOC").trim());
            compraDetalleDAO.codigo = record.getString("CVE_ART");
            compraDetalleDAO.descripcion = record.getString("DESCR");
            compraDetalleDAO.existencia = 0.0;
            compraDetalleDAO.maximo = 0.0;
            compraDetalleDAO.minimo = 0.0;
            compraDetalleDAO.cantidad = nullOrDouble(record.get("CANT"));
            compraDetalleDAO.costo = nullOrDouble(record.get("COST"));
            compraDetalleDAO.importe = nullOrDouble(record.get("TOT_PARTIDA"));
            compraDetalleDAO.iva = nullOrDouble(record.get("TOTIMP4"));
            compraDetalleDAO.priva = (nullOrDouble(record.get("IMPU4")))/100;
            compraDetalleDAO.descuento = nullOrDouble(record.get("DESCU"));
            compraDetalleDAO.total = nullOrDouble(record.get("TOT_PARTIDA"));
            compraDetalleDAO.femodificacion = new Date();
            compraDetalleDAO.partida = record.getInt("NUM_PAR");

            //log.debug(Reflector.toStringAllFields(vendedorDAO));

            JSONObject json = JSON.jsonObject(compraDetalleDAO);
            ps.print(json.toString());
            ps.println();
        }

        ps.close();
        out.close();
        files.add(outFile);

        log.debug("Fin conexion.");

        connection.close();
        databaseDataSource.close();   
        
    }

    public void enviaArchivos() throws Exception {
        String servidor = Configuracion.getInstance().getProperty("sftp.servidor");
        if (servidor==null)
            return;

        log.info("Listado del servidor ["+servidor+"] ...");

        String verifier = Configuracion.getInstance().getProperty("sftp.verifier");

        log.info("new SSHClient() ...");
        SSHClient ssh = new SSHClient();
        log.info("verifier ["+verifier+"] ...");
        if (verifier!=null)
            ssh.addHostKeyVerifier(verifier);
        log.info("ssh.connect(server) ...");
        ssh.connect(servidor);

        try {
            log.info("Autentificando ...");
            String user = Configuracion.getInstance().getProperty("sftp.usuario");
            String password = Configuracion.getInstance().getProperty("sftp.password");
            ssh.authPassword(user, password);

            log.info("Obtengo SFTP ...");
            SFTPClient sftp = ssh.newSFTPClient();

            String directorio = Configuracion.getInstance().getProperty("sftp.directorio");

            for(File file : files) {
                String dest = directorio+"/"+file.getName();

                log.debug("Enviando ["+file.getAbsolutePath()+"] a ["+dest+"] ...");
                sftp.put(file.getAbsolutePath(), dest);

                file.delete();
            }

            log.info("Cierro SFTP ...");
            sftp.close();

        } catch(Exception e) {
            log.error(e.getMessage(), e);
        } finally {
            ssh.disconnect();
        }

        log.info("Fin");
    }

    public void ejecutaImportacion() throws Exception {
        String comando = Configuracion.getInstance().getProperty("importacion.comando");
        if (comando==null)
            return;

        log.info("Importacion Comando ["+comando+"] ...");

        URLRequests urlR = new URLRequests();
        PostResponse response = urlR.postService(comando, "");
        log.debug(Reflector.toStringAllFields(response));

        log.info("Fin");
    }

    private Double nullOrDouble(Object value) {
        return nullOrDouble(value, null);
    }

    private Double nullOrDouble(Object value, Double defValue) {
        return value==null ? defValue : (Double)value;
    }

    private Integer nullOrInteger(Object value) {
        return value==null ? null : (Integer)value;
    }

    public static void main(String[] args) throws Exception {
        String log4jProp = System.getProperty("log4j");
        System.out.println("Initializing log4j with: "+log4jProp);
        PropertyConfigurator.configure(log4jProp);

        LogManager.getLogger("com.atcloud").setLevel(Level.INFO);
        LogManager.getLogger("mx.com.unirefacciones").setLevel(Level.DEBUG);

        try {
            CatalogoBussines catalogoBussines = new CatalogoBussines();
            catalogoBussines.parseArgs(args);
            catalogoBussines.setDataDir(new File(Configuracion.getInstance().getProperty("data.dir")));

            String[] companias = {
                "02"
            };
            for(String compania : companias) {
                String catalogos = Configuracion.getInstance().getProperty(compania+".aspel.catalogos");
                if (catalogos==null)
                    catalogos = compania;

                log.debug("Actualizando Catalogos Compañia ["+compania+"] Catalogos ["+catalogos+"] ...");
                catalogoBussines.actualizaCatalogos(compania, catalogos);
            }

            catalogoBussines.enviaArchivos();
            catalogoBussines.ejecutaImportacion();

        } catch(Exception e) {
            log.error(e.getMessage(), e);
        }
    }
}
