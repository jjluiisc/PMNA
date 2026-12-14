package mx.com.quezada.web.command;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import java.util.ArrayList;
import java.util.Date;
import mx.com.quezada.web.collection.OrdenesTraspasoDetallesCollection;
import static mx.com.quezada.web.command.TerminaTraspasoSalienteCommand.log;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.dao.entity.KardexProductoDAO;
import mx.com.quezada.web.dao.entity.MultialmacenDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.dao.entity.TraspasoBitacoraDAO;
import mx.com.quezada.web.dao.entity.TraspasoDAO;
import mx.com.quezada.web.dao.entity.TraspasoDetalleDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
/**
 *
 * @author jbecerra
 */
public class TerminaTraspasoEntranteCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(TerminaTraspasoEntranteCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String fltraspaso = request.getParameter("fltraspaso");
            String usuario = request.getParameter("usuario");
            String detalles = request.getParameter("detalles");
            
            log.debug(detalles);
            JSONArray array = (JSONArray)JSONValue.parse(detalles);
            
            TraspasoDAO traspasoDAO = new TraspasoDAO();
            traspasoDAO.compania = compania;
            traspasoDAO.fltraspaso = Numero.getIntFromString(fltraspaso);
            if (!ds.exists(traspasoDAO))
                throw new Exception("Este traspaso ["+traspasoDAO+"] no existe.");
            

            //
            //
            //
            ds.beginTransaction();

            try {
                //
                // Se coloca ESTADO_VERIFICANDO al Pedido desde que se surte las Orden(es) de Surtido
                //
                traspasoDAO.status = Constantes.ESTADO_TRASPASO_REALIZADO;
                traspasoDAO.femodificacion = new Date();
                ds.update(traspasoDAO, new String[] {"status", "femodificacion"});
                
                double totRecibidas = 0.0d;

                for (int i=0; i<array.size(); i++) {
                    JSONObject detalle = (JSONObject)array.get(i);
                    
                    TraspasoDetalleDAO traspasoDetalleDAO = new TraspasoDetalleDAO();
                    traspasoDetalleDAO.compania = compania;
                    traspasoDetalleDAO.fltraspaso = Numero.getIntFromString(detalle.get("fltraspaso").toString());
                    traspasoDetalleDAO.codigo = detalle.get("codigo").toString();

                    if (!ds.exists(traspasoDetalleDAO))
                        throw new WebException("No existe este Detalle de traspaso ["+traspasoDetalleDAO+"].");
                
                    double recibidos = Numero.getDoubleFromString(detalle.get("recibido").toString());
                    totRecibidas += recibidos;                                       

                    if (recibidos > 0.00) {
                        traspasoDetalleDAO.recibido += recibidos;
                        ds.update(traspasoDetalleDAO, new String[] {"recibido"});
                    
                        // Afecta existencia  almacen origen 
                        MultialmacenDAO multialmacenOrigenDAO = new MultialmacenDAO();
                        multialmacenOrigenDAO.codigo = detalle.get("codigo").toString();
                        multialmacenOrigenDAO.almacen = traspasoDAO.numalmacenorigen;
                        multialmacenOrigenDAO.compania = traspasoDAO.compania;
                        if (!ds.exists(multialmacenOrigenDAO))
                            throw new Exception("Este multialmacen ["+multialmacenOrigenDAO+"] no existe.");

                        if(multialmacenOrigenDAO.existencia < Numero.getIntFromString(detalle.get("recibido").toString()))
                            throw new Exception("La existencia no es suficiente ["+multialmacenOrigenDAO+"] existencia ["+multialmacenOrigenDAO.existencia+"]. piezas ["+Numero.getIntFromString(detalle.get("recibido").toString())+"]");
                        
                        //CompaniaDAO companiaDAO = new CompaniaDAO();
                        //companiaDAO.compania =  traspasoDAO.compania;
                        //if (!ds.exists(companiaDAO))
                        //    throw new WebException("No existe esta compania ["+companiaDAO+"]");
                        
                        //if (companiaDAO.almacen == traspasoDAO.numalmacenorigen){
                        // Afecta existencia global de forma negativa
                        ProductoDAO productoDAO = new ProductoDAO(traspasoDAO.compania, detalle.get("codigo").toString());
                        if (!ds.exists(productoDAO))
                            throw new WebException("No existe este Producto ["+productoDAO+"]");

                        double existenciaInicialSalida = Numero.redondea2(productoDAO.existencia);
                        productoDAO.existencia = Numero.redondea2(productoDAO.existencia - Numero.getIntFromString(detalle.get("recibido").toString()));
                        productoDAO.feultmovimiento = new Date();
                        double ajusteSalida = Numero.redondea2(Numero.getIntFromString(detalle.get("recibido").toString()));     

                        ds.update(productoDAO, new String[] {"existencia", "feultmovimiento"});
                        
                        KardexProductoDAO kardexProductoDAO = new KardexProductoDAO();
                        kardexProductoDAO.compania = productoDAO.compania;
                        kardexProductoDAO.codigo = productoDAO.codigo;
                        kardexProductoDAO.id = System.currentTimeMillis();
                        kardexProductoDAO.tipomovimiento = "TRA";
                        kardexProductoDAO.femovimiento = new Date();
                        kardexProductoDAO.existencia = existenciaInicialSalida;
                        kardexProductoDAO.cantidad = ajusteSalida;
                        kardexProductoDAO.existenciafinal = productoDAO.existencia;
                        kardexProductoDAO.referencia = String.valueOf(traspasoDAO.fltraspaso);
                        kardexProductoDAO.usuario = usuario;

                        ds.insert(kardexProductoDAO);
                        
                        // End afecta existencia global
                        //}

                        multialmacenOrigenDAO.existencia = multialmacenOrigenDAO.existencia - Numero.getIntFromString(detalle.get("recibido").toString());
                        ds.update(multialmacenOrigenDAO, new String[] {"existencia"});
                        

                        // Afecta existencia  almacen origen 
                        MultialmacenDAO multialmacenDestinoDAO = new MultialmacenDAO();
                        multialmacenDestinoDAO.codigo = detalle.get("codigo").toString();
                        multialmacenDestinoDAO.almacen = traspasoDAO.numalmacendestino;
                        multialmacenDestinoDAO.compania = traspasoDAO.compania;
                        if (!ds.exists(multialmacenDestinoDAO)){
                            multialmacenDestinoDAO.existencia =  Numero.getDoubleFromString(detalle.get("recibido").toString());
                            multialmacenDestinoDAO.status = "A";
                            multialmacenDestinoDAO.descripcion = multialmacenOrigenDAO.descripcion;
                            multialmacenDestinoDAO.ubicacion = "Traspaso automatico";
                            ds.insert(multialmacenDestinoDAO);
                        }else{
                            multialmacenDestinoDAO.existencia = multialmacenDestinoDAO.existencia + Numero.getIntFromString(detalle.get("recibido").toString());
                            ds.update(multialmacenDestinoDAO, new String[] {"existencia"});
                        }
                        
                        //if (companiaDAO.almacen == traspasoDAO.numalmacendestino){
                        // Afecta existencia global de forma positiva
                        ProductoDAO productoDAO_Entra = new ProductoDAO(traspasoDAO.compania, detalle.get("codigo").toString());
                        if (!ds.exists(productoDAO_Entra))
                            throw new WebException("No existe este Producto ["+productoDAO_Entra+"]");

                        double existenciaInicialEntra = Numero.redondea2(productoDAO_Entra.existencia);
                        productoDAO_Entra.existencia = Numero.redondea2(productoDAO_Entra.existencia + Numero.getIntFromString(detalle.get("recibido").toString()));
                        productoDAO_Entra.feultmovimiento = new Date();
                        double ajusteEntrada = Numero.redondea2(Numero.getIntFromString(detalle.get("recibido").toString()));     

                        ds.update(productoDAO_Entra, new String[] {"existencia", "feultmovimiento"});
                        
                        KardexProductoDAO kardexProductoDAO_Entra = new KardexProductoDAO();
                        kardexProductoDAO_Entra.compania = productoDAO_Entra.compania;
                        kardexProductoDAO_Entra.codigo = productoDAO_Entra.codigo;
                        kardexProductoDAO_Entra.id = System.currentTimeMillis();
                        kardexProductoDAO_Entra.tipomovimiento = "TRA";
                        kardexProductoDAO_Entra.femovimiento = new Date();
                        kardexProductoDAO_Entra.existencia = existenciaInicialEntra
                                ;
                        kardexProductoDAO_Entra.cantidad = ajusteEntrada;
                        kardexProductoDAO_Entra.existenciafinal = productoDAO_Entra.existencia;
                        kardexProductoDAO_Entra.referencia = String.valueOf(traspasoDAO.fltraspaso);
                        kardexProductoDAO_Entra.usuario = usuario;

                        ds.insert(kardexProductoDAO_Entra);
                        
                        //}
                    
                    }
                }
                
                /*
                StringBuilder whereOrdenTraspaso = new StringBuilder();
                whereOrdenTraspaso.append("td.compania = '").append(compania).append("' ").append("AND td.fltraspaso = ").append(fltraspaso).append(" ");
        
                OrdenesTraspasoDetallesCollection ordenesTraspasoDetallesCollection = new OrdenesTraspasoDetallesCollection();
                ArrayList<OrdenesTraspasoDetallesCollection> ordenestraspaso = ds.collection(new OrdenesTraspasoDetallesCollection(),
                ordenesTraspasoDetallesCollection.getSQL(whereOrdenTraspaso.toString()));
        
                for(OrdenesTraspasoDetallesCollection traspasosDetalles : ordenestraspaso){
                    
                }*/                               

                /*
                TraspasoBitacoraDAO traspasoBitacoraDAO = new TraspasoBitacoraDAO();
                Reflector.copyAllFields(traspasoDAO, traspasoBitacoraDAO);
                traspasoBitacoraDAO.status = Constantes.ESTADO_TRASPASO_REALIZADO;
                traspasoBitacoraDAO.fechabitacora = new Date();
                traspasoBitacoraDAO.usuario = usuario;

                ds.insert(traspasoBitacoraDAO);
                */

                //
                
                ds.commit();
            } catch(Exception e) {
                ds.rollback();
                log.error(e.getMessage(), e);
                throw e;
            }

            MensajeTO mensajeTO = new MensajeTO();
            mensajeTO.msg = "OK";
            
            try (PrintWriter out = response.getWriter()) {
                out.write("{");
                out.write("\"mensaje\": ");
                JSON.writeObject(out, mensajeTO);
                out.write("}");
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