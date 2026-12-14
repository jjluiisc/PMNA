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
import javax.servlet.http.HttpSession;
import mx.com.quezada.web.bussines.ImpresionEtiquetasBusiness;
import mx.com.quezada.web.collection.EtiquetasCollection;
import mx.com.quezada.web.dao.entity.CompraDAO;
import mx.com.quezada.web.dao.entity.PaqueteDAO;
import mx.com.quezada.web.dao.entity.PaqueteKardexDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.to.UsuarioTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class GeneraPaqueteCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(GeneraPaqueteCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            
            String compania = request.getParameter("compania");
            String clavelinea = request.getParameter("clavelinea");
            String codigo = request.getParameter("codigo");
            String descripcion = request.getParameter("descripcion");
             

            HttpSession sesion = request.getSession();

            UsuarioTO usuarioTO = (UsuarioTO)sesion.getAttribute("usuario");
            if (usuarioTO==null)
                throw new WebException("No hay sesion del usuario.");
            
            ArrayList<Integer> paquetesAImprimir = new ArrayList<>();
            ArrayList<String> productosAImprimir = new ArrayList<>();

            
            EtiquetasCollection etiquetasCollection = new EtiquetasCollection();
                
            String sqlWhere = " AND p.codigo like '"+codigo+"' " + " AND p.clavelinea like '"+clavelinea+"' "+ " AND p.descripcion like '"+descripcion+"' AND p.existencia > 0 ";

            ArrayList<DatabaseRecordEntity> paquetesExistentes = ds.collection(etiquetasCollection.getSQL(sqlWhere));
            for (DatabaseRecordEntity recordV : paquetesExistentes) {
                int idpaqueteRegistro = recordV.getInt("idpaquete");
                double existencia = recordV.getDouble("existencia");
                String codigoBuscar = recordV.getString("codigo");
                if(idpaqueteRegistro > 0){
                    if(existencia > 0){
                        ArrayList<DatabaseRecordEntity> paquetes = ds.collection("SELECT CONVERT(COUNT(codigo),int) paquetes FROM paquete WHERE codigo = '"+codigoBuscar+"' AND compania = '"+compania+"'");
                        int numpaquetes = (int) paquetes.get(0).getLong("paquetes");
                        if(numpaquetes < existencia){
                            double restante = existencia - numpaquetes;
                            for(int x = 0 ; x < restante ; x++){
                                
                                // Busca ultimo folio
                                PaqueteDAO paqueteFolioDAO = new PaqueteDAO();
                                paqueteFolioDAO.compania = compania;

                                Integer max = (Integer)ds.aggregate(paqueteFolioDAO, "MAX", "idpaquete", "1 = 1");
                                if (max==null)
                                    max = 0;

                                // Crea paquete
                                PaqueteDAO paqueteDAO = new PaqueteDAO();
                                paqueteDAO.compania = compania;
                                paqueteDAO.idpaquete = max + 1;
                                paqueteDAO.codigo = recordV.getString("codigo");
                                paqueteDAO.clavelinea = recordV.getString("clavelinea");
                                paqueteDAO.descripcion = recordV.getString("descripcion");
                                paqueteDAO.precio = recordV.getDouble("precio");
                                paqueteDAO.status = Constantes.MOVIMIENTO_COMPRA;
                                paqueteDAO.femodificacion = new Date();
                                paqueteDAO.usuario = "";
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
                                paqueteKardexDAO.importe = recordV.getDouble("precio");
                                paqueteKardexDAO.referencia = "";
                                paqueteKardexDAO.usuario = "";
                                paqueteKardexDAO.activo = "1";

                                ds.insert(paqueteKardexDAO);
                                
                            }
                        }
                    }
                }
                else{
                    for(int x = 0 ; x < existencia ; x++){
                        // Busca ultimo folio
                        PaqueteDAO paqueteFolioDAO = new PaqueteDAO();
                        paqueteFolioDAO.compania = compania;

                        Integer max = (Integer)ds.aggregate(paqueteFolioDAO, "MAX", "idpaquete", "1 = 1");
                        if (max==null)
                            max = 0;

                        // Crea paquete
                        PaqueteDAO paqueteDAO = new PaqueteDAO();
                        paqueteDAO.compania = compania;
                        paqueteDAO.idpaquete = max + 1;
                        paqueteDAO.codigo = recordV.getString("codigo");
                        paqueteDAO.clavelinea = recordV.getString("clavelinea");
                        paqueteDAO.descripcion = recordV.getString("descripcion");
                        paqueteDAO.precio = recordV.getDouble("precio");
                        paqueteDAO.status = Constantes.STATUS_PAQUETE_ALTA;
                        paqueteDAO.femodificacion = new Date();
                        paqueteDAO.usuario = "";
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
                        paqueteKardexDAO.importe = recordV.getDouble("precio");
                        paqueteKardexDAO.referencia = "";
                        paqueteKardexDAO.usuario = "";
                        paqueteKardexDAO.activo = "1";

                        ds.insert(paqueteKardexDAO);
                    }
                }
            }
            
            //
            //
            //

            log.debug("Generacion OK");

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
