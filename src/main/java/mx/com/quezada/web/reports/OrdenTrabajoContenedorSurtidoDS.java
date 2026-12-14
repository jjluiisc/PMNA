package mx.com.quezada.web.reports;

import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDAO;
import mx.com.quezada.web.dao.entity.DireccionFiscalDAO;
import mx.com.quezada.web.dao.entity.ObservacionesDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.to.OrdenTrabajoContenedorDetalleTO;
import mx.com.quezada.web.to.DireccionTO;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRField;
import org.apache.log4j.Logger;

public class OrdenTrabajoContenedorSurtidoDS extends ReporteadorDS {
    static Logger log = Logger.getLogger(OrdenTrabajoContenedorSurtidoDS.class.getName());

    public DireccionTO direccionTO = null;
    public DireccionTO direccionEnvioTO = null;
    public PedidoDAO pedidoDAO = null;
    public ClienteDAO clienteDAO = null;
    public ObservacionesDAO observacionesDAO = null;

    public void getDataTicket(DatabaseServices ds, String compania, String flcontenedor, String contenedor) throws Exception {
        StringBuilder sql = new StringBuilder();

        sql.append("SELECT cs.compania, cs.flcontenedor, cs.flpedido, cs.florden, cs.referencia, cs.status, cs.fechastatus, cs.documento, ")
            .append("cs.usuario, cs.fecha, cs.tiempo, cs.equipo, cs.verificador, cs.fechainicio, cs.fechatermino, ")
            .append("cs.tiempo, cs.equipo, cs.verificador, cs.fechainicio, cs.fechatermino, ")
            .append("csd.fldcontenedor, csd.codigo, csd.descripcion, csd.ubicacion, csd.contenedor, ")
            .append("csd.surtidas, csd.precio, csd.total, csd.verificadas, (csd.verificadas * p.peso) AS peso, (csd.verificadas * p.volumen) AS volumen, ")
            .append("u.nombre AS nombreusuario, v.nombre AS nombreverificador, s.nombre AS nombresurtidor, ")
            .append("c.razonsocial, c.nombre AS nombrecompania, c.rfc, c.telefono, IF(rs.placas IS NULL,'', rs.placas) AS placas, IF(rs.unidad IS NULL,'', rs.unidad) AS unidad, IF(rs.chofer IS NULL,'', rs.chofer) AS chofer ")
            .append("FROM ContenedorSurtido cs ")
            .append("INNER JOIN OrdenSurtido os ON os.compania = cs.compania AND os.flsurtido = cs.flsurtido ")
            .append("INNER JOIN ContenedorSurtidoDetalle csd ON csd.compania = cs.compania AND csd.flcontenedor = cs.flcontenedor ")
            .append("INNER JOIN Producto p ON p.compania = csd.compania AND p.codigo = csd.codigo ")
            .append("LEFT OUTER JOIN ReferenciasSurtido rs ON os.flsurtido = rs.flsurtido AND os.compania = rs.compania ")
            .append("LEFT JOIN Usuario u ON u.usuario = cs.usuario ")
            .append("LEFT JOIN Verificador v ON v.compania = cs.compania AND v.verificador = cs.verificador ")
            .append("LEFT JOIN Surtidor s ON s.compania = cs.compania AND s.surtidor = os.surtidor ")
            .append("INNER JOIN Compania c ON c.compania = cs.compania ");
        sql.append("WHERE cs.compania = '").append(compania).append("' ")
            .append("AND cs.flcontenedor = ").append(flcontenedor).append(" ");
        if (contenedor!=null)
            sql.append("AND csd.contenedor = '").append(contenedor).append("' ");
        sql.append("AND csd.verificadas > 0 ");
        sql.append("ORDER BY cs.compania, cs.flcontenedor, csd.fldcontenedor");

        datos = ds.collection(new OrdenTrabajoContenedorDetalleTO(), sql.toString());
                
        companiaDAO = new CompaniaDAO(compania);
        ds.exists(companiaDAO);

        sql = new StringBuilder();
        sql.append("SELECT d.direccion, d.calle, d.noexterior, d.nointerior, d.colonia, d.poblacion, d.entidadfederativa, d.pais, d.codigopostal, ")
            .append("c.nombre AS nombrecolonia, p.nombre AS nombrepoblacion, e.nombre AS nombreentidadfederativa, pa.nombre AS nombrepais ")
            .append("FROM Direccion d ")
            .append("INNER JOIN Colonia c ON c.colonia = d.colonia ")
            .append("INNER JOIN Poblacion p ON p.poblacion = d.poblacion ")
            .append("INNER JOIN EntidadFederativa e ON e.entidadfederativa = d.entidadfederativa ")
            .append("INNER JOIN Pais pa ON pa.pais = d.pais ");
        sql.append("WHERE d.direccion = '").append(companiaDAO.direccion).append("' ");

        ArrayList direcciones = ds.collection(new DireccionTO(), sql.toString());
        if (direcciones.isEmpty())
            direccionTO = new DireccionTO();
        else
            direccionTO = (DireccionTO)direcciones.get(0);

        ContenedorSurtidoDAO contenedorSurtidoDAO = new ContenedorSurtidoDAO(compania, Numero.getIntFromString(flcontenedor));
        ds.exists(contenedorSurtidoDAO);

        if (contenedorSurtidoDAO.observaciones==null)
            contenedorSurtidoDAO.observaciones = -1;
        observacionesDAO = new ObservacionesDAO(compania, contenedorSurtidoDAO.observaciones);
        ds.exists(observacionesDAO);

        pedidoDAO = new PedidoDAO(compania, contenedorSurtidoDAO.flpedido);
        ds.exists(pedidoDAO);

        clienteDAO = new ClienteDAO(compania, pedidoDAO.cliente);
        ds.exists(clienteDAO);
        
        if(clienteDAO.nombre == null){
           clienteDAO.nombre = pedidoDAO.nombrecliente;
        }

        direccionEnvioTO = null;
        // La direccion del Pedido del Cliente
        if (pedidoDAO.direccion!=null&&!pedidoDAO.direccion.isEmpty()) {
            sql = new StringBuilder();
            sql.append("SELECT d.direccion, d.calle, d.noexterior, d.nointerior, d.colonia, d.poblacion, d.entidadfederativa, d.pais, d.codigopostal, ")
                .append("c.nombre AS nombrecolonia, p.nombre AS nombrepoblacion, e.nombre AS nombreentidadfederativa, pa.nombre AS nombrepais ")
                .append("FROM Direccion d ")
                .append("INNER JOIN Colonia c ON c.colonia = d.colonia ")
                .append("INNER JOIN Poblacion p ON p.poblacion = d.poblacion ")
                .append("INNER JOIN EntidadFederativa e ON e.entidadfederativa = d.entidadfederativa ")
                .append("INNER JOIN Pais pa ON pa.pais = d.pais ");
            sql.append("WHERE d.direccion = '").append(pedidoDAO.direccion).append("' ");

            direcciones = ds.collection(new DireccionTO(), sql.toString());
            if (!direcciones.isEmpty())
                direccionEnvioTO = (DireccionTO)direcciones.get(0);
        }
        // La primera Direccion de Envio del Cliente
        if (direccionEnvioTO==null) {
            sql = new StringBuilder();
            sql.append("SELECT d.direccion, d.calle, d.noexterior, d.nointerior, d.colonia, d.poblacion, d.entidadfederativa, d.pais, d.codigopostal, ")
                .append("c.nombre AS nombrecolonia, p.nombre AS nombrepoblacion, e.nombre AS nombreentidadfederativa, pa.nombre AS nombrepais ")
                .append("FROM ClienteDireccion cli ")
                .append("INNER JOIN Direccion d ON d.direccion = cli.direccion ")
                .append("INNER JOIN Colonia c ON c.colonia = d.colonia ")
                .append("INNER JOIN Poblacion p ON p.poblacion = d.poblacion ")
                .append("INNER JOIN EntidadFederativa e ON e.entidadfederativa = d.entidadfederativa ")
                .append("INNER JOIN Pais pa ON pa.pais = d.pais ");
            sql.append("WHERE cli.compania = '").append(clienteDAO.compania).append("' ")
                .append("AND cli.cliente = '").append(clienteDAO.cliente).append("' ");

            direcciones = ds.collection(new DireccionTO(), sql.toString());
            if (!direcciones.isEmpty())
                direccionEnvioTO = (DireccionTO)direcciones.get(0);
        }
        
        DireccionFiscalDAO direccionFiscalDAO = new DireccionFiscalDAO();
        direccionFiscalDAO.direccion = clienteDAO.direccion;
        
        // La Direccion Fiscal del Cliente
        if (direccionEnvioTO==null) {
            direccionEnvioTO = new DireccionTO();
            direccionEnvioTO.direccion = "";
            direccionEnvioTO.calle = direccionFiscalDAO.calle;
            direccionEnvioTO.noexterior = direccionFiscalDAO.noexterior;
            direccionEnvioTO.nointerior = direccionFiscalDAO.nointerior;
            direccionEnvioTO.colonia = direccionFiscalDAO.colonia;
            direccionEnvioTO.poblacion = direccionFiscalDAO.poblacion;
            direccionEnvioTO.entidadfederativa = direccionFiscalDAO.entidadfederativa;
            direccionEnvioTO.pais = direccionFiscalDAO.pais;
            direccionEnvioTO.codigopostal = direccionFiscalDAO.codigopostal;
            direccionEnvioTO.nombrecolonia = direccionFiscalDAO.colonia;
            direccionEnvioTO.nombrepoblacion = direccionFiscalDAO.poblacion;
            direccionEnvioTO.nombreentidadfederativa = direccionFiscalDAO.entidadfederativa;
            direccionEnvioTO.nombrepais = direccionFiscalDAO.pais;
        }
        // La Direccion de la Compania
        if (direccionEnvioTO==null) {
            direccionEnvioTO = new DireccionTO();
            Reflector.copyAllFields(direccionTO, direccionEnvioTO);
        }
        // Si no hay datos de direccion  de envio
        if(direccionEnvioTO!=null){
            if(direccionEnvioTO.calle == null)
                direccionEnvioTO.calle = "";
            if(direccionEnvioTO.noexterior == null)
                direccionEnvioTO.noexterior = "";
            if(direccionEnvioTO.nointerior == null)
                direccionEnvioTO.nointerior = "";
            if(direccionEnvioTO.nombrecolonia == null)
                direccionEnvioTO.nombrecolonia = "";
            if(direccionEnvioTO.nombrepoblacion == null)
                direccionEnvioTO.nombrepoblacion = "";
            if(direccionEnvioTO.entidadfederativa == null)
                direccionEnvioTO.entidadfederativa = "";
            if(direccionEnvioTO.codigopostal == null)
                direccionEnvioTO.codigopostal = "";
        }
    }
    
    public String getZPL2Ticket(String leyendacontenedor){
        String code = "";
        
        String strDateFormat = "yyyy-mm-dd hh:mm:ss";
        SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
        String fecha = "", nombreusuario="", nombreverificador="", nombresurtidor="";
        OrdenTrabajoContenedorDetalleTO detalle = (OrdenTrabajoContenedorDetalleTO)datos.get(0);
        fecha = sdf.format(detalle.fecha);
        nombreusuario = detalle.nombreusuario;
        nombreverificador= detalle.nombreverificador;
        nombresurtidor=detalle.nombresurtidor;
        
        code =   "^XA"+"\n"
                +"^PON"+"\n"
                +"^FO100,100^A0N,20,30^FD"+companiaDAO.razonsocial +"^FS"+"\n"
                +"^FO100,120^A0N,20,30^FD"+"RFC:"+companiaDAO.rfc+"^FS"+"\n"
                +"^FO100,140^A0N,20,30^FD"+direccionTO.calle+" "+direccionTO.noexterior+" "+direccionTO.nointerior+"^FS"+"\n"
                +"^FO100,160^A0N,20,30^FD"+direccionTO.nombrecolonia+" "+direccionTO.nombrepoblacion+", "+direccionTO.entidadfederativa+"^FS"+"\n"
                +"^FO100,180^A0N,20,30^FD"+"C.P. "+direccionTO.codigopostal+" Tel.: 0"+"^FS"+"\n"
                +"^FO100,200^A0N,20,30^FD"+"Ticket de Certificacion"+"^FS"+"\n"
                
                +"^FO100,220^A0N,20,30^FD"+"Cliente: "+clienteDAO.nombre+"^FS"+"\n"
                +"^FO100,240^A0N,20,30^FD"+"D.SAE: "+pedidoDAO.documento+"^FS"+"\n"
                +"^FO100,260^A0N,20,30^FD"+"Referencia: "+pedidoDAO.referencia+"^FS"+"\n"
                +"^FO100,280^A0N,20,30^FD"+"Fecha: "+fecha+"^FS"+"\n"
                +"^FO100,300^A0N,20,30^FD"+"Pedido: "+pedidoDAO.flpedido+"^FS"+"\n"
                
                +"^FO100,320^A0N,20,30^FD"+"Direccion de envio: "+"^FS"+"\n"
                +"^FO100,340^A0N,20,30^FD"+direccionEnvioTO.calle+" "+direccionEnvioTO.noexterior+" "+direccionEnvioTO.nointerior+"^FS"+"\n"
                +"^FO100,360^A0N,20,30^FD"+direccionEnvioTO.nombrecolonia+" "+direccionEnvioTO.nombrepoblacion+", "+direccionEnvioTO.entidadfederativa+"^FS"+"\n"
                +"^FO100,380^A0N,20,30^FD"+"C.P. "+direccionEnvioTO.codigopostal+"^FS"+"\n"
                
                +"^FO100,400^A0N,20,30^FD"+"Usuario: "+nombreusuario+"^FS"+"\n"
                +"^FO100,420^A0N,20,30^FD"+"Verificador: "+nombreverificador+"^FS"+"\n"
                +"^FO100,440^A0N,20,30^FD"+"Surtido: "+nombresurtidor+"^FS"+"\n"
                
                +"^FO100,460^A0N,20,30^FD"+"DESCRIPCION                        VERIFICADAS"+"^FS"+"\n";
        int origen = 460;
        String partidas = "";
        double productos =0, verificadas=0;
        double peso =0, volumen=0;
        Date fechaactual = new Date();
        String sfechaactual = sdf.format(fechaactual);
        for(int x=0;x<datos.size();x++){
            OrdenTrabajoContenedorDetalleTO contenedorDetalleTO = (OrdenTrabajoContenedorDetalleTO)datos.get(x);        
            origen+=20;
            partidas+="^FO100,"+origen+"^A0N,20,30^FD"+contenedorDetalleTO.codigo+"^FS"+"\n";
            origen+=20;
            partidas+="^FO100,"+origen+"^A0N,20,30^FD"+contenedorDetalleTO.descripcion+"^FS"+"\n";
            origen+=20;
            partidas+="^FO100,"+origen+"^A0N,20,30^FD"+contenedorDetalleTO.contenedor+"^FS"+"\n";
            origen+=20;
            partidas+="^FO100,"+origen+"^A0N,20,30^FD"+"                                          "+contenedorDetalleTO.verificadas+"^FS"+"\n";
            productos++;
            verificadas+=contenedorDetalleTO.verificadas;
            peso+=contenedorDetalleTO.peso;
            volumen+=contenedorDetalleTO.volumen;
        }
        
        code = code + partidas;
        code = code + "^FO100,"+(origen+20) +"^A0N,20,30^FD"+"Productos:  Verificadas:        Peso:      Volumen:"+"^FS"+"\n"
                    + "^FO100,"+(origen+40) +"^A0N,20,30^FD"+"      "+productos+"          "+verificadas+"      "+Numero.redondea2(peso)+"      "+Numero.redondea2(volumen)+"^FS"+"\n"
                    + "^FO100,"+(origen+60) +"^A0N,20,30^FD"+leyendacontenedor+"^FS"+"\n"
                    + "^FO100,"+(origen+80) +"^A0N,20,30^FD"+sfechaactual+"^FS"+"\n"   
                    + "^FO100,"+(origen+100)+"^A0N,20,30^FD"+"********************************************************"+"^FS"+"\n"
                    + "^FO100,"+(origen+120)+"^A0N,20,30^FD"+"Observaciones:"+(pedidoDAO.observaciones!=null?pedidoDAO.observaciones:"      ")+"^FS"+"\n"
                    + "^FO100,"+(origen+140)+"^A0N,20,30^FD"+"* ESTE TICKET NO ES UN COMPROBANTE FISCAL"+"^FS"+"\n"
                    + "^PQ1"+"\n"
                    + "^XZ";
        return code;
    }
    
    @Override
    public Object getFieldValue(JRField jrField) throws JRException {
        String name = jrField.getName();

        try {

            Field field = detalleTO.getClass().getField(name);
            Object value = field.get(detalleTO);
            return value;

        } catch(NoSuchFieldException e) {

            try {

                Field field = CompaniaDAO.class.getField(name);
                Object value = field.get(companiaDAO);
                return value;

            } catch(NoSuchFieldException eex) {

                try {
                    if (name.endsWith("cliente")) {
                        name = name.substring(0, name.length() - "cliente".length());
                        Field field = ClienteDAO.class.getField(name);
                        Object value = field.get(clienteDAO);
                        return value;
                    } else if (name.endsWith("pedido")) {
                        name = name.substring(0, name.length() - "pedido".length());
                        Field field = PedidoDAO.class.getField(name);
                        Object value = field.get(pedidoDAO);
                        return value;
                    } else if (name.endsWith("direccionenvio")) {
                        name = name.substring(0, name.length() - "direccionenvio".length());
                        Field field = DireccionTO.class.getField(name);
                        Object value = field.get(direccionEnvioTO);
                        return value;
                    } else if (name.endsWith("observaciones")) {
                        name = name.substring(0, name.length() - "observaciones".length());
                        Field field = ObservacionesDAO.class.getField(name);
                        Object value = field.get(observacionesDAO);
                        return value;
                    } else {
                        Field field = DireccionTO.class.getField(name);
                        Object value = field.get(direccionTO);
                        return value;
                    }

                } catch(Exception eeex) {
                }

            } catch(Exception eex) {
            }

        } catch(Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
