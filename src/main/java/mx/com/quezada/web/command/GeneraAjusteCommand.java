/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.command;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.to.ErrorTO;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Date;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import mx.com.quezada.web.bussines.FacturaBussines;
import mx.com.quezada.web.dao.entity.AjusteInventarioBitacoraDAO;
import mx.com.quezada.web.dao.entity.AjusteInventarioDAO;
import mx.com.quezada.web.dao.entity.AjusteInventarioDetalleDAO;
import mx.com.quezada.web.dao.entity.AlmacenDAO;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.dao.entity.FolioDAO;
import mx.com.quezada.web.dao.entity.KardexProductoDAO;
import mx.com.quezada.web.dao.entity.MultialmacenDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.to.MensajeTO;
import org.apache.log4j.Logger;

/**
 *
 * @author lenovo
 */
public class GeneraAjusteCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(GeneraAjusteCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String idajuste = request.getParameter("idajuste");
            String motivo = request.getParameter("motivo");
            String cantidad = request.getParameter("cantidad");
            String codigo = request.getParameter("codigo");
            String almacen = request.getParameter("almacen");
            
            String errores = null;
            int numerrores = 0;

            //
            // Genera Ordenes Surtido
            //
            try {
                CompaniaDAO companiaDAO = new CompaniaDAO(compania);
                if (!ds.exists(companiaDAO)) {
                    numerrores = numerrores + 1;
                    throw new WebException("No existe esta Compania ["+compania+"].");
                }
                
                AjusteInventarioDAO ajusteInventarioDAO = new AjusteInventarioDAO();
                ajusteInventarioDAO.compania = compania;
                ajusteInventarioDAO.idajuste = Integer.parseInt(idajuste);
                ajusteInventarioDAO.tipo = "ajustes";
                ajusteInventarioDAO.status = "PE";
                ajusteInventarioDAO.usuario = usuario;
                ajusteInventarioDAO.fechaajuste = new Date();

                ds.insert(ajusteInventarioDAO);
                
                AlmacenDAO almacenDAO = new AlmacenDAO();
                almacenDAO.compania = compania;
                almacenDAO.almacen = Integer.parseInt(almacen);
                
                if (!ds.exists(almacenDAO)) {
                    numerrores = numerrores + 1;
                    errores = errores + " No existe el almacen " + almacen;
                    throw new WebException("No existe este almacen ["+almacen+"].");
                }
                
                ProductoDAO productoDAO = new ProductoDAO();
                productoDAO.compania = compania;
                productoDAO.codigo = codigo;
                
                if (!ds.exists(productoDAO)) {
                    numerrores = numerrores + 1;
                    errores = errores + " No existe este producto " + codigo;
                    throw new WebException("No existe este producto ["+codigo+"].");
                }
                
                String almacenII = String.format("%02d", Integer.parseInt(almacen));
                String ubicacion = almacenII + "P1A0101";
                    
                MultialmacenDAO multialmacenDAO = new MultialmacenDAO();
                multialmacenDAO.compania = compania;
                multialmacenDAO.codigo = productoDAO.codigo;
                multialmacenDAO.almacen = Integer.parseInt(almacen);
                
                if (!ds.exists(multialmacenDAO)){
                    MultialmacenDAO multialmacenDAO1 = new MultialmacenDAO();
                    multialmacenDAO1.compania = compania;
                    multialmacenDAO1.codigo = productoDAO.codigo;
                    multialmacenDAO1.almacen = Integer.parseInt(almacen);
                    multialmacenDAO1.existencia = 0.0;
                    multialmacenDAO1.ubicacion = ubicacion;
                    multialmacenDAO1.status = "A";
                    
                    ds.insert(multialmacenDAO1); 
                }
                
                String sql ="SELECT IFNULL(SUM(ma.existencia),0) AS existencia FROM multialmacen ma " +
                    "WHERE ma.compania = '"+compania+"' AND ma.codigo = '"+productoDAO.codigo+"' AND almacen NOT IN ('2')";

                double existenciatotal = 0.0d;
                ArrayList<DatabaseRecordEntity> multialmacenes = ds.collection(sql);
                for (DatabaseRecordEntity record : multialmacenes) {
                    existenciatotal = record.getDouble("existencia");
                }
                
                String sql2 ="SELECT IFNULL(SUM(ma.existencia),0) AS existencia FROM multialmacen ma " +
                    "WHERE ma.compania = '"+compania+"' AND ma.codigo = '"+productoDAO.codigo+"' AND almacen = "+ almacen +"";

                double existenciaalmacen = 0.0d;
                ArrayList<DatabaseRecordEntity> extalm = ds.collection(sql2);
                for (DatabaseRecordEntity record : extalm) {
                    existenciaalmacen = record.getDouble("existencia");
                }
                
                AjusteInventarioDetalleDAO ajusteInventarioDetalleDAO = new AjusteInventarioDetalleDAO();
                ajusteInventarioDetalleDAO.idajuste = Integer.parseInt(idajuste);
                ajusteInventarioDetalleDAO.compania = compania;
                ajusteInventarioDetalleDAO.almacen = Integer.parseInt(almacen);
                ajusteInventarioDetalleDAO.codigo = productoDAO.codigo;
                ajusteInventarioDetalleDAO.descripcion = productoDAO.descripcion;
                ajusteInventarioDetalleDAO.motivoajuste = motivo;
                ajusteInventarioDetalleDAO.cantidad = Double.parseDouble(cantidad);
                ajusteInventarioDetalleDAO.existenciainicialalmacen = existenciaalmacen;
                ajusteInventarioDetalleDAO.existenciatotalinicial = productoDAO.existencia;
                ajusteInventarioDetalleDAO.existenciafinalalmacen = Double.parseDouble(cantidad);
                ajusteInventarioDetalleDAO.existenciatotalfinal = 0.0;
                
                ds.insert(ajusteInventarioDetalleDAO);
                
                multialmacenDAO.existencia = Double.parseDouble(cantidad);
                multialmacenDAO.ubicacion = ubicacion;
                
                ds.update(multialmacenDAO, new String[] {"existencia","ubicacion"});
                
                String sql1 ="SELECT IFNULL(SUM(ma.existencia),0) AS existencia FROM multialmacen ma " +
                            "WHERE ma.compania = '"+compania+"' AND ma.codigo = '"+productoDAO.codigo+"' AND almacen NOT IN ('2')";

                double existenciatotalfinal = 0.0d;
                ArrayList<DatabaseRecordEntity> multialmacenes1 = ds.collection(sql1);
                for (DatabaseRecordEntity record : multialmacenes1) {
                    existenciatotalfinal = record.getDouble("existencia");
                }
                
                productoDAO.existencia = existenciatotalfinal;
                
                ds.update(productoDAO, new String[] {"existencia"});
                
                ajusteInventarioDetalleDAO.existenciatotalfinal = existenciatotalfinal;
                
                ds.update(ajusteInventarioDetalleDAO, new String[] {"existenciatotalfinal"});
                
                KardexProductoDAO kardexProductoDAO = new KardexProductoDAO();
                kardexProductoDAO.compania = productoDAO.compania;
                kardexProductoDAO.codigo = productoDAO.codigo;
                kardexProductoDAO.id = System.currentTimeMillis();
                kardexProductoDAO.tipomovimiento = "AJU";
                kardexProductoDAO.femovimiento = new Date();
                kardexProductoDAO.existencia = ajusteInventarioDetalleDAO.existenciatotalinicial;
                kardexProductoDAO.cantidad = Double.parseDouble(cantidad);
                kardexProductoDAO.existenciafinal = existenciatotalfinal;
                kardexProductoDAO.referencia = idajuste;
                kardexProductoDAO.usuario = usuario;

                ds.insert(kardexProductoDAO);
                
                AjusteInventarioBitacoraDAO ajusteInventarioBitacoraDAO = new AjusteInventarioBitacoraDAO();
                ajusteInventarioBitacoraDAO.idajuste = Integer.parseInt(idajuste);
                ajusteInventarioBitacoraDAO.compania = compania;
                ajusteInventarioBitacoraDAO.codigo = productoDAO.codigo;
                ajusteInventarioBitacoraDAO.usuario = usuario;
                ajusteInventarioBitacoraDAO.fechaajuste = new Date();
                
                ds.insert(ajusteInventarioBitacoraDAO);
                
                FolioDAO folioDAO = new FolioDAO();
                folioDAO.compania = compania;
                folioDAO.tipo = "flajuste";
                
                if (!ds.exists(folioDAO)) {
                    folioDAO.tipo = "flajuste";
                    folioDAO.folio = Integer.parseInt(idajuste);
                    
                    ds.insert(folioDAO);
                } else {
                    folioDAO.folio = Integer.parseInt(idajuste);
                    
                    ds.update(folioDAO, new String[] {"folio"});
                }  
                
                if (numerrores == 0) {
                    errores = "";
                    
                    ajusteInventarioDAO.status = "FI";
                    ds.update(ajusteInventarioDAO, new String[] {"status"});
                }
            } catch(Exception e) {
                log.error(e.getMessage(), e);
                throw e;
            } finally {
                log.debug("Cierro Conexion ASPEL ...");
            }

            MensajeTO mensajeTO = new MensajeTO();
            mensajeTO.msg = "OK";
            mensajeTO.wrn = errores;

            try (PrintWriter out = response.getWriter()) {
                JSON.writeObject(out, mensajeTO);
            }

        } catch(WebException e) {
            ErrorTO errorTO = new ErrorTO();
            errorTO.fromException(e);

            try {
                PrintWriter out = response.getWriter();
                JSON.writeObject(out, errorTO);
                out.close();

            } catch(Exception ex) {
                throw new WebException(ex.getMessage());
            }

        } catch(Exception e) {
            log.error(e.getMessage(), e);

            ErrorTO errorTO = new ErrorTO();
            errorTO.fromException(e);

            try {
                PrintWriter out = response.getWriter();
                JSON.writeObject(out, errorTO);
                out.close();

            } catch(Exception ex) {
                throw new WebException(ex.getMessage());
            }
        }
    }
}
