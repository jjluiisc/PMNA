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
import java.util.ArrayList;
import java.util.Date;
import mx.com.quezada.web.collection.ClienteDireccionesCollection;
import mx.com.quezada.web.collection.surtido.ContenedoresSurtidoCollection;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDetalleDAO;
import mx.com.quezada.web.dao.entity.DireccionFiscalDAO;
import mx.com.quezada.web.dao.entity.PedidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.to.DescripcionDireccionTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;
/**
 *
 * @author jbecerra
 */
public class ProcesaContenedorSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ProcesaContenedorSurtidoCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String foliocontenedor = request.getParameter("foliocontenedor");
            String usuario = request.getParameter("usuario");

            ContenedorSurtidoDAO contenedorSurtidoDAO = new ContenedorSurtidoDAO();
            contenedorSurtidoDAO.compania = compania;
            contenedorSurtidoDAO.flcontenedor = Numero.getIntFromString(foliocontenedor);
            if (!ds.exists(contenedorSurtidoDAO))
                throw new Exception("Este Contenedor Surtido ["+contenedorSurtidoDAO+"] no existe.");

            if (contenedorSurtidoDAO.compania.compareTo(compania)!=0)
                throw new Exception("Este Contenedor Surtido ["+contenedorSurtidoDAO.flcontenedor
                        +"] pertenece a otra Sucursal ["+contenedorSurtidoDAO.compania+"].");

            if (contenedorSurtidoDAO.status.compareTo(Constantes.ESTADO_PENDIENTE)!=0)
                throw new Exception("Este Contenedor Surtido ["+contenedorSurtidoDAO.flcontenedor
                        +"] no esta Pendiente ["+contenedorSurtidoDAO.status+"].");

            PedidoDAO pedidoDAO = new PedidoDAO();
            pedidoDAO.compania = contenedorSurtidoDAO.compania;
            pedidoDAO.flpedido = contenedorSurtidoDAO.flpedido;
            if (!ds.exists(pedidoDAO))
                throw new WebException("No existe este Pedido ["+pedidoDAO+"]");

            DescripcionDireccionTO descripcionDireccionTO = new DescripcionDireccionTO();
            if (pedidoDAO.direccion!=null&&!pedidoDAO.direccion.isEmpty()) {
                descripcionDireccionTO.direccion = pedidoDAO.direccion;

                ClienteDireccionesCollection clienteDireccionesCollection = new ClienteDireccionesCollection();
                ArrayList direcciones = ds.collection(clienteDireccionesCollection, clienteDireccionesCollection.getSQL("d.direccion = '"+pedidoDAO.direccion+"'"));

                if (!direcciones.isEmpty()) {
                    clienteDireccionesCollection = (ClienteDireccionesCollection)direcciones.get(0);
                    descripcionDireccionTO.descripcion = clienteDireccionesCollection.calle
                        +(clienteDireccionesCollection.noexterior.isBlank() ? "" : " No. Ext. "+clienteDireccionesCollection.noexterior)
                        +(clienteDireccionesCollection.nointerior.isBlank() ? "" : " No. Int. "+clienteDireccionesCollection.nointerior);
                    if (clienteDireccionesCollection.colonia!=null) {
                        descripcionDireccionTO.descripcion = descripcionDireccionTO.descripcion
                            +"\n"+clienteDireccionesCollection.dscolonia+", "+clienteDireccionesCollection.dspoblacion
                            +"\n"+clienteDireccionesCollection.dsentidadfederativa+", "+clienteDireccionesCollection.dspais;
                    }
                    descripcionDireccionTO.descripcion = descripcionDireccionTO.descripcion+" C.P.: "+clienteDireccionesCollection.codigopostal;
                }
            }
            if (descripcionDireccionTO.descripcion.isBlank()) {
                ClienteDAO clienteDAO = new ClienteDAO(pedidoDAO.compania, pedidoDAO.cliente);
                if (!ds.exists(clienteDAO))
                    throw new WebException("No existe este Cliente ["+clienteDAO+"]");

                DireccionFiscalDAO direccionFiscalDAO = new DireccionFiscalDAO();
                direccionFiscalDAO.direccion = clienteDAO.direccion;

                descripcionDireccionTO.descripcion = direccionFiscalDAO.calle
                    +(direccionFiscalDAO.noexterior==null||direccionFiscalDAO.noexterior.isBlank() ? "" : " No. Ext. "+direccionFiscalDAO.noexterior)
                    +(direccionFiscalDAO.nointerior==null||direccionFiscalDAO.nointerior.isBlank() ? "" : " No. Int. "+direccionFiscalDAO.nointerior);
                if (direccionFiscalDAO.colonia!=null) {
                    descripcionDireccionTO.descripcion = descripcionDireccionTO.descripcion
                        +"\n"+direccionFiscalDAO.colonia+", "+direccionFiscalDAO.poblacion
                        +"\n"+direccionFiscalDAO.entidadfederativa+", "+direccionFiscalDAO.pais;
                }
                descripcionDireccionTO.descripcion = descripcionDireccionTO.descripcion+" C.P.: "+direccionFiscalDAO.codigopostal;
            }

            StringBuilder whereOrdenSurtido = new StringBuilder();
            whereOrdenSurtido.append("cs.compania = '").append(compania).append("' ")
                .append("AND cs.status = '").append(Constantes.ESTADO_PENDIENTE).append("' ")
                .append("AND cs.flcontenedor = '").append(contenedorSurtidoDAO.flcontenedor).append("' ");

            ContenedoresSurtidoCollection contenedoresSurtidoCollection = new ContenedoresSurtidoCollection();
            ArrayList<ContenedoresSurtidoCollection> contenedoressurtido = ds.collection(new ContenedoresSurtidoCollection(),
                    contenedoresSurtidoCollection.getSQL(whereOrdenSurtido.toString()));
            if (contenedoressurtido.isEmpty())
                throw new Exception("No encontre los datos de la Orden de Surtido ["+contenedorSurtidoDAO+"].");

            contenedoresSurtidoCollection = (ContenedoresSurtidoCollection)contenedoressurtido.get(0);

            ArrayList detalles = null;
            ArrayList contenedores = null;

            //
            //
            //
            ds.beginTransaction();

            try {
                //
                // Se coloca ESTADO_VERIFICANDO al Pedido desde que se surte las Orden(es) de Surtido
                //
                pedidoDAO.status = Constantes.ESTADO_VERIFICANDO;
                pedidoDAO.femodificacion = new Date();
                ds.update(pedidoDAO, new String[] {"status", "femodificacion"});

                PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
                Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
                pedidoBitacoraDAO.status = Constantes.ESTADO_VERIFICANDO;
                pedidoBitacoraDAO.fechabitacora = new Date();
                pedidoBitacoraDAO.usuario = usuario;

                ds.insert(pedidoBitacoraDAO);

                //
                String status = contenedorSurtidoDAO.status;

                contenedorSurtidoDAO.status = Constantes.ESTADO_VERIFICANDO;
                contenedorSurtidoDAO.fechastatus = new Date();
                contenedorSurtidoDAO.fechainicio = new Date();
                contenedorSurtidoDAO.verificador = usuario;
                ds.update(contenedorSurtidoDAO, new String[] {"status", "fechastatus", "fechainicio", "verificador"});

                contenedorSurtidoDAO.status = status;

                ContenedorSurtidoBitacoraDAO contenedorSurtidoBitacoraDAO = new ContenedorSurtidoBitacoraDAO();
                Reflector.copyAllFields(contenedorSurtidoDAO, contenedorSurtidoBitacoraDAO);
                contenedorSurtidoBitacoraDAO.id = null;
                contenedorSurtidoBitacoraDAO.fechabitacora = new Date();
                contenedorSurtidoBitacoraDAO.usuario = usuario;
                contenedorSurtidoBitacoraDAO.status = Constantes.ESTADO_VERIFICANDO;

                ds.insert(contenedorSurtidoBitacoraDAO);

                detalles = ds.select(new ContenedorSurtidoDetalleDAO(), contenedorSurtidoDAO.getWhere());

                ds.commit();
            } catch(Exception e) {
                ds.rollback();
                log.error(e.getMessage(), e);
                throw e;
            }

            try (PrintWriter out = response.getWriter()) {
                out.write("{");
                out.write("\"contenedor\": ");
                JSON.writeObject(out, contenedoresSurtidoCollection);
                out.write(", \"detalles\": ");
                JSON.writeArrayOfObjects(out, detalles);
                out.write(", \"contenedoresasignados\": ");
                JSON.writeArrayOfObjects(out, contenedores);
                out.write(", \"direccion\": ");
                JSON.writeObject(out, descripcionDireccionTO);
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