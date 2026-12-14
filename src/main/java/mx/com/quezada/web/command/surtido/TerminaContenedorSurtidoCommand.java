package mx.com.quezada.web.command.surtido;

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
import java.util.Date;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDetalleDAO;
import mx.com.quezada.web.dao.entity.PedidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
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
public class TerminaContenedorSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(TerminaContenedorSurtidoCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String foliocontenedor = request.getParameter("foliocontenedor");
            String usuario = request.getParameter("usuario");
            String detalles = request.getParameter("detalles");

            log.debug(detalles);
            JSONArray array = (JSONArray)JSONValue.parse(detalles);

            //
            //
            //
            ContenedorSurtidoDAO contenedorSurtidoDAO = new ContenedorSurtidoDAO();
            contenedorSurtidoDAO.compania = compania;
            contenedorSurtidoDAO.flcontenedor = Numero.getIntFromString(foliocontenedor);
            if (!ds.exists(contenedorSurtidoDAO))
                throw new WebException("No existe este Contenedor Surtido ["+foliocontenedor+"].");

            if (contenedorSurtidoDAO.compania.compareTo(compania)!=0)
                throw new WebException("Este Contenedor Surtido ["+contenedorSurtidoDAO+"] no es de esta Sucursal ["+compania+"].");

            if (contenedorSurtidoDAO.status.compareTo(Constantes.ESTADO_VERIFICANDO)!=0)
                throw new WebException("Este Contenedor Surtido ["+contenedorSurtidoDAO+"] no esta En Verificando, su estado es ["+contenedorSurtidoDAO.status+"].");

            PedidoDAO pedidoDAO = new PedidoDAO();
            pedidoDAO.compania = contenedorSurtidoDAO.compania;
            pedidoDAO.flpedido = contenedorSurtidoDAO.flpedido;
            if (!ds.exists(pedidoDAO))
                throw new WebException("No existe el Pedido ["+pedidoDAO+"]");

            try {
                ds.beginTransaction();

                contenedorSurtidoDAO.status = Constantes.ESTADO_TERMINADO;
                contenedorSurtidoDAO.fechastatus = new Date();
                contenedorSurtidoDAO.fechatermino = new Date();
                ds.update(contenedorSurtidoDAO, new String[] {"status", "fechastatus", "fechatermino"});

                ContenedorSurtidoBitacoraDAO contenedorSurtidoBitacoraDAO = new ContenedorSurtidoBitacoraDAO();
                Reflector.copyAllFields(contenedorSurtidoDAO, contenedorSurtidoBitacoraDAO);
                contenedorSurtidoBitacoraDAO.id = null;
                contenedorSurtidoBitacoraDAO.fechabitacora = new Date();
                contenedorSurtidoBitacoraDAO.usuario = usuario;
                contenedorSurtidoBitacoraDAO.status = Constantes.ESTADO_TERMINADO;

                ds.insert(contenedorSurtidoBitacoraDAO);

                //
                // Detalles
                //
                double totVerificadas = 0.0d;

                boolean existenDetallesVerificados = false;
                for (int i=0; i<array.size(); i++) {
                    JSONObject detalle = (JSONObject)array.get(i);

                    if (!detalle.containsKey("surtidas"))
                        throw new WebException("No se envian las surtidas en el Detalle.");

                    ContenedorSurtidoDetalleDAO contenedorSurtidoDetalleDAO = new ContenedorSurtidoDetalleDAO();
                    contenedorSurtidoDetalleDAO.compania = compania;
                    contenedorSurtidoDetalleDAO.flcontenedor = Numero.getIntFromString(detalle.get("foliocontenedor").toString());
                    contenedorSurtidoDetalleDAO.fldcontenedor = Numero.getIntFromString(detalle.get("linea").toString());

                    String codigo = (String)detalle.get("codigo");

                    if (!ds.exists(contenedorSurtidoDetalleDAO)) {
                        // Probablemente es un 'split', busco el detalle por Codigo
                        ContenedorSurtidoDetalleDAO contenedorSurtidoDetalleDAO1 = (ContenedorSurtidoDetalleDAO)ds.first(contenedorSurtidoDetalleDAO,
                                "flcontenedor = "+contenedorSurtidoDetalleDAO.flcontenedor+" AND codigo = '"+codigo+"'");
                        if (contenedorSurtidoDetalleDAO1==null)
                            throw new WebException("No existe este Detalle de Contenedor Surtido ["+contenedorSurtidoDetalleDAO+"].");

                        // Agrego el 'split'
                        contenedorSurtidoDetalleDAO.status = Constantes.ESTADO_PENDIENTE;
                        contenedorSurtidoDetalleDAO.codigo = contenedorSurtidoDetalleDAO1.codigo;
                        contenedorSurtidoDetalleDAO.descripcion = contenedorSurtidoDetalleDAO1.descripcion;
                        contenedorSurtidoDetalleDAO.ubicacion = contenedorSurtidoDetalleDAO1.ubicacion;
                        contenedorSurtidoDetalleDAO.contenedor = "";
                        contenedorSurtidoDetalleDAO.piezas = 0.0; // Se actualiza un poco mas adelante
                        contenedorSurtidoDetalleDAO.surtidas = 0.0; // Se actualiza un poco mas adelante
                        contenedorSurtidoDetalleDAO.precio = contenedorSurtidoDetalleDAO1.precio;
                        contenedorSurtidoDetalleDAO.total = 0.0; // Se actualiza un poco mas adelante
                        contenedorSurtidoDetalleDAO.verificadas = 0.0; // Se actualiza un poco mas adelante

                        ds.insert(contenedorSurtidoDetalleDAO);
                    }

                    if (contenedorSurtidoDetalleDAO.codigo.compareTo(codigo)!=0)
                        throw new WebException("Este Detalle de Contenedor Surtido ["+contenedorSurtidoDetalleDAO+"] no es de este EAN ["+codigo+"].");

                    double surtidas = Numero.getDoubleFromString(detalle.get("surtidas").toString());
                    double verificadas = Numero.getDoubleFromString(detalle.get("verificadas").toString());
                    totVerificadas += verificadas;

                    if (verificadas > 0.00) {
                        contenedorSurtidoDetalleDAO.contenedor = detalle.get("contenedor").toString();
                        contenedorSurtidoDetalleDAO.verificadas = verificadas;

                        ds.update(contenedorSurtidoDetalleDAO, new String[] {"contenedor", "verificadas"});

                        // Actualiza las Piezas
                        if (surtidas!=contenedorSurtidoDetalleDAO.surtidas) {
                            contenedorSurtidoDetalleDAO.piezas = surtidas;
                            contenedorSurtidoDetalleDAO.surtidas = surtidas;
                            contenedorSurtidoDetalleDAO.total = Numero.redondea(contenedorSurtidoDetalleDAO.precio * contenedorSurtidoDetalleDAO.surtidas);

                            ds.update(contenedorSurtidoDetalleDAO, new String[] {"piezas", "surtidas", "total"});
                        }
                        
                        existenDetallesVerificados = true;

                        /*
                        ContenedorAsignadoDAO contenedorAsignadoDAO = (ContenedorAsignadoDAO)ds.first(new ContenedorAsignadoDAO(),
                                "compania = '"+contenedorSurtidoDAO.compania+"' AND flsurtido = "+contenedorSurtidoDAO.flsurtido
                                        +" AND contenedor = '"+contenedorSurtidoDetalleDAO.contenedor+"'");
                        if (contenedorAsignadoDAO!=null) {
                            contenedorAsignadoDAO.status = Constantes.ESTADO_SURTIDO;

                            ds.update(contenedorAsignadoDAO, new String[] {"status"});
                        }
                        */
                    }
                }
                
                if(existenDetallesVerificados == false){                    
                    throw new WebException("Los detalles del contenedor no tienen piezas verificadas.");
                }

                // Piezas Verificadas
                contenedorSurtidoDAO.verificadas += totVerificadas;
                ds.update(contenedorSurtidoDAO, new String[] {"verificadas"});

                //
                // Se coloca ESTADO_TERMINADO al Pedido cuando todas las Ordenes de Surtido del Pedido se han Terminado
                //
                int os = ds.count(contenedorSurtidoDAO, contenedorSurtidoDAO.getWherePedido()+" AND status != '"+Constantes.ESTADO_CANCELADO+"'");
                int ost = ds.count(contenedorSurtidoDAO, contenedorSurtidoDAO.getWherePedido()+" AND status = '"+Constantes.ESTADO_TERMINADO+"'");

                if (os==ost) {
                    pedidoDAO.status = Constantes.ESTADO_TERMINADO;
                    pedidoDAO.femodificacion = new Date();
                    ds.update(pedidoDAO, new String[] {"status", "femodificacion"});

                    PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
                    Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
                    pedidoBitacoraDAO.status = Constantes.ESTADO_TERMINADO;
                    pedidoBitacoraDAO.fechabitacora = new Date();
                    pedidoBitacoraDAO.usuario = usuario;

                    ds.insert(pedidoBitacoraDAO);
                }
                //
                //
                //
                ds.commit();
            } catch(Exception e) {
                ds.rollback();

                throw e;
            }
            //
            //
            //

            MensajeTO mensajeTO = new MensajeTO();
            mensajeTO.msg = "OK";

            PrintWriter out = response.getWriter();
            JSON.writeObject(out, mensajeTO);
            out.close();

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
            e.printStackTrace();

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