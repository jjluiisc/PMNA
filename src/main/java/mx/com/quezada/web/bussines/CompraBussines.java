package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.dao.entity.CompraDAO;
import mx.com.quezada.web.dao.entity.CompraDetalleDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.to.CalculoCompraDetalleTO;
import mx.com.quezada.web.util.Constantes;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import mx.com.quezada.web.dao.entity.PaqueteDAO;
import mx.com.quezada.web.dao.entity.PaqueteKardexDAO;
import org.apache.log4j.Logger;

public class CompraBussines {
    static Logger log = Logger.getLogger(CompraBussines.class.getName());

    public CompraDAO agregaCompra(DatabaseServices ds, String proveedor, String compania, String usuario,
            String calculo, String productos, String cproductos) throws Exception {
        int folio = GenericDAO.obtenerSiguienteFolio(ds, compania, Constantes.FOLIO_COMPRA);

        CompraDAO compraDAO = new CompraDAO();
        compraDAO.compania = compania;
        compraDAO.flcompra = folio;
        compraDAO.proveedor = proveedor;
        compraDAO.fecreacion = new Date();
        compraDAO.status = Constantes.ESTADO_PENDIENTE;
        compraDAO.femodificacion = new Date();
        compraDAO.usuario = usuario;
        compraDAO.compradas = 0.0;
        compraDAO.recibidas = 0.0;

        ds.insert(compraDAO);

        ArrayList detalles = null;

        switch(calculo) {
            case "LI":
                break;
            case "MM":
                detalles = calculoMaximosMinimos(ds, compraDAO);
                break;
            case "VD":
                detalles = calculoReposicionVenta(ds, compraDAO);
                break;
        }

        agregaDetallesCompra(ds, compraDAO, detalles, productos, cproductos);

        return compraDAO;
    }

    private ArrayList calculoMaximosMinimos(DatabaseServices ds, CompraDAO compraDAO) throws Exception {
        log.debug("calculoMaximosMinimos() ...");

        CompaniaDAO companiaDAO = new CompaniaDAO(compraDAO.compania);
        if (!ds.exists(companiaDAO))
            throw new WebException("No existe esta Compania ["+companiaDAO+"]");

        ArrayList detalles = ds.collection(new CalculoCompraDetalleTO(),
                "SELECT compania, codigo, descripcion, "
                +"(maximo - existencia) AS cantidad "
                +"FROM Producto WHERE compania = '"+compraDAO.compania+"' AND existencia <= minimo");

        return detalles;
    }

    private ArrayList calculoReposicionVenta(DatabaseServices ds, CompraDAO compraDAO) throws Exception {
        log.debug("calculoReposicionVenta() ...");

        CompaniaDAO companiaDAO = new CompaniaDAO(compraDAO.compania);
        if (!ds.exists(companiaDAO))
            throw new WebException("No existe esta Compania ["+companiaDAO+"]");

        ArrayList detalles = ds.collection(new CalculoCompraDetalleTO(),
                "SELECT compania, codigo, descripcion, "
                +"SUM(cantidad) AS cantidad "
                +"FROM PedidoDetalle "
                +"WHERE compania = '"+compraDAO.compania+"' "
                +"AND femodificacion > NOW() "
                +"GROUP BY compania, codigo, descripcion");

        return detalles;
    }

    private void agregaDetallesCompra(DatabaseServices ds, CompraDAO compraDAO, ArrayList detalles, String productos, String cproductos) throws Exception {
        // Puede que llegue NULL cuando el calculo es LI
        if (detalles==null)
            return;

        HashMap<String, Boolean> clasificaciones = new HashMap<>();
        String[] tokens = cproductos.split(";");
        for(String token : tokens) {
            if (token.isEmpty())
                continue;
            clasificaciones.put(token, true);
        }

        for(Object object : detalles) {
            CalculoCompraDetalleTO calculoCompraDetalleTO = (CalculoCompraDetalleTO)object;

            CompraDetalleDAO compraDetalleDAO = new CompraDetalleDAO();
            Reflector.copyAllFields(calculoCompraDetalleTO, compraDetalleDAO);

            if (compraDetalleDAO.cantidad <= 0.0)
                continue;

            compraDetalleDAO.compania = compraDAO.compania;
            compraDetalleDAO.flcompra = compraDAO.flcompra;

            ProductoDAO productoDAO = new ProductoDAO(compraDetalleDAO.compania, compraDetalleDAO.codigo);
            if (!ds.exists(productoDAO))
                throw new WebException("No existe este Producto ["+productoDAO+"]");

            //
            boolean pass;

            switch(productos) {
                default:
                case "T":
                    pass = true;
                    break;
                case "L":
                    pass = clasificaciones.containsKey(productoDAO.clavelinea);
                    break;
                case "M":
                    pass = clasificaciones.containsKey(productoDAO.marca);
                    break;
            }

            if (!pass)
                continue;
            //

            compraDetalleDAO.costo = productoDAO.costopromedio;
            compraDetalleDAO.prdescuento = 0.0d;
            compraDetalleDAO.existencia = productoDAO.existencia;
            compraDetalleDAO.prieps = productoDAO.ieps;
            compraDetalleDAO.priva = productoDAO.iva;

            compraDetalleDAO.calculaNota();

            ds.insert(compraDetalleDAO);
        }
    }

    public CompraDAO guardaCompra(DatabaseServices ds, CompraDAO compraDAO) throws Exception {
        compraDAO.femodificacion = new Date();

        ds.save(compraDAO);

        return compraDAO;
    }

    public void borraCompra(DatabaseServices ds, CompraDAO compraDAO) throws Exception {
        compraDAO.status = Constantes.ESTADO_BORRADO;
        compraDAO.femodificacion = new Date();

        ds.update(compraDAO, new String[] {"status", "femodificacion", "usuario"});
    }

    public void finalizaCompra(DatabaseServices ds, CompraDAO compraDAO) throws Exception {
        compraDAO.status = Constantes.ESTADO_FINALIZADO;
        compraDAO.femodificacion = new Date();
        
        String sqlIII ="SELECT IFNULL(SUM(ma.cantidad),0) AS compradas FROM compradetalle ma " +
                "WHERE ma.compania = '"+compraDAO.compania+"' AND ma.flcompra = '"+compraDAO.flcompra+"'";
        
        double cantcomp = 0.0;
        ArrayList<DatabaseRecordEntity> cantidadcomprada = ds.collection(sqlIII);
        for (DatabaseRecordEntity record : cantidadcomprada) {
            cantcomp = record.getDouble("compradas");
        }
            
        //ds.beginTransaction();
        
        log.debug("Cantidad Comprada ["+cantcomp+"] de la compra ["+compraDAO.flcompra+"]");
        
        compraDAO.compradas = cantcomp;

        // Impresion de etiquetas
        
        String sqlIV ="SELECT ma.codigo, ma.descripcion , ma.cantidad FROM compradetalle ma " +
                "WHERE ma.compania = '"+compraDAO.compania+"' AND ma.flcompra = '"+compraDAO.flcompra+"'";
        
        ArrayList<DatabaseRecordEntity> detalles = ds.collection(sqlIV);
        //ArrayList<Integer> paquetesAImprimir = new ArrayList<>();
        for (DatabaseRecordEntity record : detalles) {
            
            String codigo = record.getString("codigo");
            String descripcion = record.getString("descripcion");
            double cantidad = record.getDouble("cantidad");
            
            ProductoDAO productoDAO = new ProductoDAO();
            productoDAO.compania = compraDAO.compania;
            productoDAO.codigo = codigo;
            
            if (!ds.exists(productoDAO))
                throw new WebException("No existe este Producto ["+productoDAO+"]");
            
            if(productoDAO.rfid==null || productoDAO.rfid.isEmpty()){
                log.debug("Producto sin RFID ["+ productoDAO+"]");
            }else{
                String sqlV = "SELECT CONVERT(COUNT(p.idpaquete),DOUBLE) AS existencia FROM Paquete p " +
                        "INNER JOIN PaqueteKardex pk ON p.codigo =  pk.codigo  AND p.compania =  pk.compania AND p.idpaquete = pk.idpaquete " +
                        "WHERE pk.movimiento = 'CO' AND  p.codigo = '"+codigo+"' AND p.compania = '"+compraDAO.compania+"' AND pk.referencia = '"+compraDAO.documento+"'";

                double existencia = 0.0;
                ArrayList<DatabaseRecordEntity> paquetesExistentes = ds.collection(sqlV);
                for (DatabaseRecordEntity recordV : paquetesExistentes) {
                    existencia = recordV.getDouble("existencia");
                }

                double restante = cantidad - existencia;
                if(restante < 0)
                    restante = 0;

                for(double impresiones = 0.0; impresiones < restante; impresiones++){
                    // Busca ultimo folio
                    PaqueteDAO paqueteFolioDAO = new PaqueteDAO();
                    paqueteFolioDAO.compania = compraDAO.compania;

                    Integer max = (Integer)ds.aggregate(paqueteFolioDAO, "MAX", "idpaquete", "1 = 1");
                    if (max==null)
                        max = 0;

                    // Crea paquete
                    PaqueteDAO paqueteDAO = new PaqueteDAO();
                    paqueteDAO.compania = compraDAO.compania;
                    paqueteDAO.idpaquete = max + 1;
                    paqueteDAO.codigo = productoDAO.codigo;
                    paqueteDAO.clavelinea = productoDAO.clavelinea;
                    paqueteDAO.descripcion = descripcion;
                    paqueteDAO.precio = productoDAO.precio;
                    paqueteDAO.status = Constantes.MOVIMIENTO_COMPRA;
                    paqueteDAO.femodificacion = new Date();
                    paqueteDAO.usuario = compraDAO.usuario;
                    paqueteDAO.activo = "1";

                    ds.insert(paqueteDAO);

                    // Crea paquete karde
                    PaqueteKardexDAO paqueteKardexDAO = new PaqueteKardexDAO();
                    paqueteKardexDAO.compania = paqueteDAO.compania;
                    paqueteKardexDAO.idpaquete = paqueteDAO.idpaquete;
                    paqueteKardexDAO.codigo = paqueteDAO.codigo;
                    paqueteKardexDAO.clavelinea = paqueteDAO.clavelinea;
                    paqueteKardexDAO.movimiento = Constantes.MOVIMIENTO_COMPRA; 
                    paqueteKardexDAO.femovimiento = new Date();
                    paqueteKardexDAO.importe = productoDAO.precio;
                    paqueteKardexDAO.referencia = compraDAO.documento;
                    paqueteKardexDAO.usuario = compraDAO.usuario;
                    paqueteKardexDAO.activo = "1";

                    ds.insert(paqueteKardexDAO);

                    //////////////////////
                    //paquetesAImprimir.add(paqueteDAO.idpaquete);
                    //////////////////////
                }
            }
        }
        
        //
        //
        //
        /*
        try {
            ImpresionEtiquetasBusiness impresionEtiquetas = new ImpresionEtiquetasBusiness();
            impresionEtiquetas.setDatabaseServices(ds);
            impresionEtiquetas.makePrintJob(compraDAO.compania, paquetesAImprimir);

            Runnable runnable = new Runnable() {
                @Override
                public void run() {
                    impresionEtiquetas.print();
                }
            };

            Thread thread = new Thread(runnable);
            thread.start();
        } catch(Exception e) {
            log.error(e.getMessage(), e);
        }
        */    
        //
        //
        //
        
        ds.update(compraDAO, new String[] {"status", "femodificacion", "usuario", "compradas"});
        //ds.commit();
    }
}
