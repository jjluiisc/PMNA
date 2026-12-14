package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import java.util.ArrayList;
import java.util.Date;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDetalleDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDetalleDAO;
import mx.com.quezada.web.dao.entity.PedidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.dao.entity.VerificadorDAO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author joelbecerram
 */
public class GeneraContenedoresSurtido {
    static Logger log = Logger.getLogger(GeneraContenedoresSurtido.class);
    private DatabaseServices ds;
    private ArrayList contenedores;

    public void setDatabaseServices(DatabaseServices ds) {
        this.ds = ds;
    }

    public void genera(String registros, String usuario, String equipo) throws Exception {
        //
        // Valida Verificador
        //
        VerificadorDAO verificadorDAO = (VerificadorDAO)ds.first(new VerificadorDAO(), "equipo = '"+equipo+"' AND estado = 'A'");
        if (verificadorDAO==null)
            throw new WebException("No hay ningun Verificador de este equipo de Verificacion ["+equipo+"]");

        contenedores = new ArrayList();

        String[] tokens = registros.split("\\|");
        for (String token : tokens) {
            if (token.isEmpty())
                continue;
            String[] tokensD = token.split(";");
            if (tokensD.length<2)
                continue;

            PedidoDAO pedidoDAO = new PedidoDAO();
            pedidoDAO.compania = tokensD[0];
            pedidoDAO.flpedido = Numero.getIntFromString(tokensD[1]);
            if (!ds.exists(pedidoDAO))
                throw new WebException("No existe este Pedido ["+pedidoDAO+"]");

            OrdenSurtidoDAO ordenSurtidoDAO = (OrdenSurtidoDAO)ds.first(new OrdenSurtidoDAO(),
                    pedidoDAO.getWhere()+" AND status = '"+Constantes.ESTADO_TERMINADO_SURTIR+"'");
            if (ordenSurtidoDAO==null)
                throw new WebException("No existe esta Orden de Surtido para este Pedido ["+pedidoDAO+"]");

            generaContenedoresSurtido(pedidoDAO, ordenSurtidoDAO, usuario, equipo);

            //
            //
            //
            ordenSurtidoDAO.status = Constantes.ESTADO_TERMINADO;
            ordenSurtidoDAO.fechastatus = new Date();
            ds.update(ordenSurtidoDAO, new String[] {"status", "fechastatus"});

            OrdenSurtidoBitacoraDAO ordenSurtidoBitacoraDAO = new OrdenSurtidoBitacoraDAO();
            Reflector.copyAllFields(ordenSurtidoDAO, ordenSurtidoBitacoraDAO);
            ordenSurtidoBitacoraDAO.id = null;
            ordenSurtidoBitacoraDAO.fechabitacora = new Date();
            ordenSurtidoBitacoraDAO.usuario = usuario;
            ordenSurtidoBitacoraDAO.status = Constantes.ESTADO_TERMINADO;

            ds.insert(ordenSurtidoBitacoraDAO);

            //
            //
            //
            pedidoDAO.status = Constantes.ESTADO_PORVERIFICAR;
            ds.update(pedidoDAO, new String[] {"status"});

            PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
            Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
            pedidoBitacoraDAO.status = Constantes.ESTADO_PORVERIFICAR;
            pedidoBitacoraDAO.fechabitacora = new Date();
            pedidoBitacoraDAO.usuario = usuario;

            ds.insert(pedidoBitacoraDAO);
        }
    }

    private void generaContenedoresSurtido(PedidoDAO pedidoDAO, OrdenSurtidoDAO ordenSurtidoDAO, String usuario, String equipo) throws Exception {
        ContenedorSurtidoDAO contenedorSurtidoDAO = new ContenedorSurtidoDAO();
        Reflector.copyAllFields(pedidoDAO, contenedorSurtidoDAO);
        Reflector.copyAllFields(ordenSurtidoDAO, contenedorSurtidoDAO);
        contenedorSurtidoDAO.flcontenedor = GenericDAO.obtenerSiguienteFolio(ds, contenedorSurtidoDAO.compania, Constantes.FOLIO_CONTENEDORSURTIDO);
        contenedorSurtidoDAO.florden = contenedorSurtidoDAO.flcontenedor;
        contenedorSurtidoDAO.status = Constantes.ESTADO_PENDIENTE;
        contenedorSurtidoDAO.fechastatus = new Date();
        contenedorSurtidoDAO.usuario = usuario;
        contenedorSurtidoDAO.fecha = new Date();
        contenedorSurtidoDAO.tiempo = System.currentTimeMillis();
        contenedorSurtidoDAO.equipo = equipo;
        contenedorSurtidoDAO.verificador = "";
        contenedorSurtidoDAO.fechainicio = null;
        contenedorSurtidoDAO.fechatermino = null;
        contenedorSurtidoDAO.surtidas = 0.0;
        contenedorSurtidoDAO.total = 0.0;
        contenedorSurtidoDAO.verificadas = 0.0;
        contenedorSurtidoDAO.observaciones = null;

        ds.insert(contenedorSurtidoDAO);

        ContenedorSurtidoBitacoraDAO contenedorSurtidoBitacoraDAO = new ContenedorSurtidoBitacoraDAO();
        Reflector.copyAllFields(contenedorSurtidoDAO, contenedorSurtidoBitacoraDAO);
        contenedorSurtidoBitacoraDAO.id = null;
        contenedorSurtidoBitacoraDAO.fechabitacora = new Date();
        contenedorSurtidoBitacoraDAO.usuario = usuario;
        contenedorSurtidoBitacoraDAO.status = Constantes.ESTADO_PENDIENTE;

        ds.insert(contenedorSurtidoBitacoraDAO);

        int fldcontenedor = 1;
        ArrayList<OrdenSurtidoDetalleDAO> detalles = ds.select(new OrdenSurtidoDetalleDAO(), ordenSurtidoDAO.getWhere());
        for(OrdenSurtidoDetalleDAO ordenSurtidoDetalleDAO : detalles) {
            ContenedorSurtidoDetalleDAO contenedorSurtidoDetalleDAO = new ContenedorSurtidoDetalleDAO();
            Reflector.copyAllFields(ordenSurtidoDetalleDAO, contenedorSurtidoDetalleDAO);

            //
            // Solo Detalles de Surtido con Surtidas
            //
            // Cambio: 15 Junio, 2021
            // Se pasan todas las lineas, no importa si tienen piezas surtidas o no.
            // Ellos quieren ver todas las lineas del Pedido en el Contenedor, para saber todas las Piezas Solicitadas
            // 
            //if (ordenSurtidoDetalleDAO.surtidas==0.0)
            //    continue;

            // Verificamos la cantidad surtida
            contenedorSurtidoDetalleDAO.surtidas = ordenSurtidoDetalleDAO.surtidas;

            //
            // Solo Detalles de Surtido con Piezas Positivas
            //
            // Cambio: 15 Junio, 2021
            // Se pasan todas las lineas, no importa si tienen piezas surtidas o no.
            // Ellos quieren ver todas las lineas del Pedido en el Contenedor, para saber todas las Piezas Solicitadas
            // 
            //if (contenedorSurtidoDetalleDAO.surtidas<=0.0)
            //    continue;

            contenedorSurtidoDetalleDAO.flcontenedor = contenedorSurtidoDAO.flcontenedor;
            contenedorSurtidoDetalleDAO.fldcontenedor = fldcontenedor++;
            contenedorSurtidoDetalleDAO.status = "PE";
            contenedorSurtidoDetalleDAO.verificadas = 0.0;
            contenedorSurtidoDetalleDAO.total = Numero.redondea(contenedorSurtidoDetalleDAO.surtidas * contenedorSurtidoDetalleDAO.precio);

            ds.insert(contenedorSurtidoDetalleDAO);

            contenedorSurtidoDAO.surtidas += contenedorSurtidoDetalleDAO.surtidas;
            contenedorSurtidoDAO.total += contenedorSurtidoDetalleDAO.total;
        }

        ds.update(contenedorSurtidoDAO, new String[] {"surtidas", "total"});

        contenedores.add(contenedorSurtidoDAO);
    }

    public ArrayList getContenedores() {
        return contenedores;
    }
}
