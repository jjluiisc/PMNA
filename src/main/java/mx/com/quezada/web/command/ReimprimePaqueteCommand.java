package mx.com.quezada.web.command;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.to.ErrorTO;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import mx.com.quezada.web.bussines.ImpresionEtiquetasBusiness;
import mx.com.quezada.web.collection.EtiquetasCollection;
import mx.com.quezada.web.dao.entity.CompraDAO;
import mx.com.quezada.web.dao.entity.PaqueteDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.to.UsuarioTO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class ReimprimePaqueteCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ReimprimePaqueteCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            int porigen = Integer.parseInt(request.getParameter("origen"));
            String compania = request.getParameter("compania");
            String idpaquete = "0";
            String flcompra = "0";
            String clavelinea = "";
            String codigo = "";
            String descripcion = "";
            
            log.debug("Origen: "+porigen);
            
            if(porigen == 1){
                flcompra = request.getParameter("flcompra");
            }else if(porigen == 2){
                flcompra = request.getParameter("flcompra");
                codigo = request.getParameter("codigo");
            }else if(porigen == 3){
                clavelinea = request.getParameter("clavelinea");
                codigo = request.getParameter("codigo");
                descripcion = request.getParameter("descripcion");
            }else{
                idpaquete = request.getParameter("idpaquete");
            }

            HttpSession sesion = request.getSession();

            UsuarioTO usuarioTO = (UsuarioTO)sesion.getAttribute("usuario");
            if (usuarioTO==null)
                throw new WebException("No hay sesion del usuario.");
            
            ArrayList<Integer> paquetesAImprimir = new ArrayList<>();
            ArrayList<String> productosAImprimir = new ArrayList<>();

            if(porigen == 1){
                
                CompraDAO compraDAO = new CompraDAO();
                compraDAO.compania = compania;
                compraDAO.flcompra = Integer.parseInt(flcompra);
                if (!ds.exists(compraDAO))
                    throw new WebException("No existe este Compra ["+compraDAO+"].");
                
                String sqlV = "SELECT p.idpaquete FROM Paquete p " +
                        "INNER JOIN PaqueteKardex pk ON p.codigo =  pk.codigo  AND p.compania =  pk.compania AND p.idpaquete = pk.idpaquete " +
                        "WHERE pk.movimiento = 'CO' AND p.compania = '"+compraDAO.compania+"' AND pk.referencia = '"+compraDAO.documento+"' " +
                        "ORDER BY p.codigo, p.idpaquete ";

                ArrayList<DatabaseRecordEntity> paquetesExistentes = ds.collection(sqlV);
                for (DatabaseRecordEntity recordV : paquetesExistentes) {
                    paquetesAImprimir.add(recordV.getInt("idpaquete"));
                }
            
            }else if(porigen == 2){
                CompraDAO compraDAO = new CompraDAO();
                compraDAO.compania = compania;
                compraDAO.flcompra = Integer.parseInt(flcompra);
                if (!ds.exists(compraDAO))
                    throw new WebException("No existe este Compra ["+compraDAO+"].");
                
                String sqlV = "SELECT p.idpaquete FROM Paquete p " +
                        "INNER JOIN PaqueteKardex pk ON p.codigo =  pk.codigo  AND p.compania =  pk.compania AND p.idpaquete = pk.idpaquete " +
                        "WHERE pk.movimiento = 'CO' AND  p.codigo = '"+codigo+"' AND p.compania = '"+compraDAO.compania+"' AND pk.referencia = '"+compraDAO.documento+"' "+
                        "ORDER BY p.idpaquete ";

                ArrayList<DatabaseRecordEntity> paquetesExistentes = ds.collection(sqlV);
                for (DatabaseRecordEntity recordV : paquetesExistentes) {
                    paquetesAImprimir.add(recordV.getInt("idpaquete"));
                }
                
            }else if(porigen == 3){
                
                EtiquetasCollection etiquetasCollection = new EtiquetasCollection();
                
                String sqlWhere = " AND p.codigo like '"+codigo+"' " + " AND p.clavelinea like '"+clavelinea+"' "+ " AND p.descripcion like '"+descripcion+"' AND p.existencia > 0 ";

                ArrayList<DatabaseRecordEntity> paquetesExistentes = ds.collection(etiquetasCollection.getSQL(sqlWhere));
                for (DatabaseRecordEntity recordV : paquetesExistentes) {
                    int idpaqueteRegistro = recordV.getInt("idpaquete");
                    if(idpaqueteRegistro > 0)
                        paquetesAImprimir.add(idpaqueteRegistro);
                    else
                        productosAImprimir.add(recordV.getString("codigo"));
                }
                
            }else{
                PaqueteDAO paqueteDAO = new PaqueteDAO();
                paqueteDAO.idpaquete = Integer.parseInt(idpaquete);
                paqueteDAO.compania = compania;

                if (!ds.exists(paqueteDAO))
                    throw new WebException("No existe este Paquete ["+paqueteDAO+"].");
                
                paquetesAImprimir.add(paqueteDAO.idpaquete);
            }
            
            //
            //
            //
            try {
                ImpresionEtiquetasBusiness impresionEtiquetas = new ImpresionEtiquetasBusiness();
                impresionEtiquetas.setDatabaseServices(ds);
                impresionEtiquetas.makePrintJob(compania, paquetesAImprimir, productosAImprimir);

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
            
            log.debug("Impresion OK");

            MensajeTO mensajeTO = new MensajeTO();
            mensajeTO.msg = "OK";
            mensajeTO.wrn = String.valueOf("");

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
