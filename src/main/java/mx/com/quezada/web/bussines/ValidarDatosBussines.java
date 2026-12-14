
package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.F;
import com.atcloud.web.WebException;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Date;
import javax.naming.InitialContext;
import javax.sql.DataSource;
import mx.com.quezada.web.dao.entity.ClaveAlternaDAO;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.ClienteDireccionDAO;
import mx.com.quezada.web.dao.entity.DireccionDAO;
import mx.com.quezada.web.dao.entity.DireccionFiscalDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import org.apache.log4j.Logger;

/**
 *
 * @author Usuario
 */
public class ValidarDatosBussines {
    
    static Logger log = Logger.getLogger(ValidarDatosBussines.class.getName());
    
    public ClienteDAO guardacliente(DatabaseServices ds, String compania, String cliente, String status, String nombre, String rfc, String direccion, String telefono, String email, String credito,
            Integer plazo, String regimenfiscal, Double limitecredito, Double saldo, Double prdescuento, String vendedor, Integer listaprecio, String clavepais, String metododepago, String formadepago,
            String usocfdi, Double ventasacumuladas, Date modificacion, Integer idcliente) throws Exception {
        
        String RFCcliente = "";
        String CLIENTEcliente = "";
        String NOMBREcliente = "";
        
        ClienteDAO clienteDAO = new ClienteDAO();
        clienteDAO.compania = compania;
        clienteDAO.cliente = cliente;

        if (ds.exists(clienteDAO)){
            ArrayList<DatabaseRecordEntity> rfcs =
                    ds.collection("SELECT  cliente, nombre, rfc "
                            +"FROM cliente where compania = '"+compania+"' AND cliente = '"+cliente+"' AND rfc = '"+rfc+"' AND nombre = '"+nombre+"'");
            log.debug("Datos a buscar; " + cliente + "|" + rfc + "|" + nombre);
            log.debug("Registros: " + rfcs.size());
            
            if (rfcs.size()>0) {
                clienteDAO.compania = compania;
                clienteDAO.cliente = cliente;
                clienteDAO.status = status;
                clienteDAO.nombre = nombre;
                clienteDAO.rfc = rfc;
                clienteDAO.direccion = direccion;
                clienteDAO.telefono = telefono;
                clienteDAO.email = email;
                clienteDAO.credito = credito;
                clienteDAO.plazo = plazo;
                clienteDAO.regimenfiscal = regimenfiscal;
                clienteDAO.limitecredito = limitecredito;
                clienteDAO.saldo = saldo;
                clienteDAO.prdescuento = prdescuento;
                clienteDAO.vendedor = vendedor;
                clienteDAO.listaprecio = listaprecio;
                clienteDAO.clavepais = clavepais;
                clienteDAO.metododepago = metododepago;
                clienteDAO.formadepago = formadepago;
                clienteDAO.usocfdi = usocfdi;
                clienteDAO.ventasacumuladas = ventasacumuladas;
                clienteDAO.modificacion = modificacion;
                clienteDAO.idcliente = idcliente;
                
                ds.update(clienteDAO);
            } else {
                log.debug("Rfc a buscar: " + rfc);
                if (!rfc.equals("XAXX010101000")){
                    ArrayList<DatabaseRecordEntity> rfcsI =
                            ds.collection("SELECT  cliente, nombre, rfc "
                                    +"FROM cliente where compania = '"+compania+"' AND rfc = '"+rfc+"'");
                    
                    log.debug("Rfc encontrado: " + rfcsI.size());
                    if (rfcsI.size()>0) {
                        for (DatabaseRecordEntity record : rfcsI) {
                            CLIENTEcliente = record.getString("cliente");
                            NOMBREcliente = record.getString("nombre");
                            RFCcliente = record.getString("rfc");
                            break;
                        }

                        log.debug("Cliente a actualizar: " + cliente + " Cliente encontrado: " + CLIENTEcliente);
                        if (clienteDAO.cliente == cliente){
                            throw new WebException("Otro cliente ya tiene este RFC ["+CLIENTEcliente+"|"+NOMBREcliente+"|"+RFCcliente+"].");
                        }
                    }
                }
                
                ArrayList<DatabaseRecordEntity> nombres =
                        ds.collection("SELECT  cliente, nombre, rfc "
                                +"FROM cliente where compania = '"+compania+"' AND nombre = '"+nombre+"'");
                
                log.debug("Nombres encontrados: " + nombres.size());
                if (nombres.size()>0) {
                    for (DatabaseRecordEntity record : nombres) {
                        CLIENTEcliente = record.getString("cliente");
                        NOMBREcliente = record.getString("nombre");
                        RFCcliente = record.getString("rfc");
                        break;
                    }

                    log.debug("Cliente a actualizar: " + cliente + " Cliente encontrado: " + CLIENTEcliente);
                    if (clienteDAO.cliente == cliente){
                        throw new WebException("Otro cliente ya tiene este NOMBRE ["+CLIENTEcliente+"|"+NOMBREcliente+"|"+RFCcliente+"].");
                    }
                }
                
                clienteDAO.compania = compania;
                clienteDAO.cliente = cliente;
                clienteDAO.status = status;
                clienteDAO.nombre = nombre;
                clienteDAO.rfc = rfc;
                clienteDAO.direccion = direccion;
                clienteDAO.telefono = telefono;
                clienteDAO.email = email;
                clienteDAO.credito = credito;
                clienteDAO.plazo = plazo;
                clienteDAO.regimenfiscal = regimenfiscal;
                clienteDAO.limitecredito = limitecredito;
                clienteDAO.saldo = saldo;
                clienteDAO.prdescuento = prdescuento;
                clienteDAO.vendedor = vendedor;
                clienteDAO.listaprecio = listaprecio;
                clienteDAO.clavepais = clavepais;
                clienteDAO.metododepago = metododepago;
                clienteDAO.formadepago = formadepago;
                clienteDAO.usocfdi = usocfdi;
                clienteDAO.ventasacumuladas = ventasacumuladas;
                clienteDAO.modificacion = modificacion;
                clienteDAO.idcliente = idcliente;
                
                ds.update(clienteDAO);
            }    
        } else {
            if (!rfc.equals("XAXX010101000")){
                ArrayList<DatabaseRecordEntity> rfcs =
                        ds.collection("SELECT  cliente, nombre, rfc "
                                +"FROM cliente where compania = '"+compania+"' AND rfc = '"+rfc+"'");

                if (rfcs.size()>0) {
                    for (DatabaseRecordEntity record : rfcs) {
                        CLIENTEcliente = record.getString("cliente");
                        NOMBREcliente = record.getString("nombre");
                        RFCcliente = record.getString("rfc");
                        break;
                    }

                    throw new WebException("Otro cliente ya tiene este RFC ["+CLIENTEcliente+"|"+NOMBREcliente+"|"+RFCcliente+"].");
                }
            }
            
            ArrayList<DatabaseRecordEntity> nombres =
                    ds.collection("SELECT  cliente, nombre, rfc "
                            +"FROM cliente where compania = '"+compania+"' AND nombre = '"+nombre+"'");
            
            if (nombres.size()>0) {
                for (DatabaseRecordEntity record : nombres) {
                    CLIENTEcliente = record.getString("cliente");
                    NOMBREcliente = record.getString("nombre");
                    RFCcliente = record.getString("rfc");
                    break;
                }
                
                throw new WebException("Otro cliente ya tiene este NOMBRE ["+CLIENTEcliente+"|"+NOMBREcliente+"|"+RFCcliente+"].");
            }
            
            long count = (Long)ds.aggregate(new DireccionFiscalDAO(), "COUNT", "direccion") + 1; 
            String direcc = F.f(count, 10, F.ZF);
            log.debug("Direccion Generada al Cliente: "+direcc);
            
            clienteDAO.compania = compania;
            clienteDAO.cliente = cliente;
            clienteDAO.status = status;
            clienteDAO.nombre = nombre;
            clienteDAO.rfc = rfc;
            clienteDAO.direccion = direcc;
            clienteDAO.telefono = telefono;
            clienteDAO.email = email;
            clienteDAO.credito = credito;
            clienteDAO.plazo = plazo;
            clienteDAO.regimenfiscal = regimenfiscal;
            clienteDAO.limitecredito = limitecredito;
            clienteDAO.saldo = saldo;
            clienteDAO.prdescuento = prdescuento;
            clienteDAO.vendedor = vendedor;
            clienteDAO.listaprecio = listaprecio;
            clienteDAO.clavepais = clavepais;
            clienteDAO.metododepago = metododepago;
            clienteDAO.formadepago = formadepago;
            clienteDAO.usocfdi = usocfdi;
            clienteDAO.ventasacumuladas = ventasacumuladas;
            clienteDAO.modificacion = modificacion;
            clienteDAO.idcliente = idcliente;
            
            ds.insert(clienteDAO);
            
            ClienteDAO clienteDAOI = new ClienteDAO();
            clienteDAOI.compania = compania;
            clienteDAOI.cliente = cliente;
            
            clienteDAOI.direccion = direcc;
            
            ds.update(clienteDAOI, new String[] {"direccion"});
            
            log.debug(clienteDAOI.toString());
            
            DireccionFiscalDAO direccionfiscalDAOI = new DireccionFiscalDAO();
            direccionfiscalDAOI.direccion = clienteDAO.direccion;
            direccionfiscalDAOI.calle = "";
            direccionfiscalDAOI.noexterior = "";
            direccionfiscalDAOI.nointerior = "";
            direccionfiscalDAOI.colonia = "";
            direccionfiscalDAOI.entidadfederativa = "";
            direccionfiscalDAOI.pais = "";
            direccionfiscalDAOI.poblacion = "";
            direccionfiscalDAOI.codigopostal = "";
            
            ds.insert(direccionfiscalDAOI);
        }
        
        return clienteDAO;
    }
    
    public DireccionFiscalDAO altadireccionenvio(DatabaseServices ds, String compania, String direccion, String calle, String noexterior, String nointerior, String colonia, String poblacion, 
            String entidadfederativa, String pais, String codigopostal) throws Exception {
        
        String cliente = "";
        String direccionenvio = "";
        
        ArrayList<DatabaseRecordEntity> clientes =
                ds.collection("SELECT  cliente "
                        +"FROM cliente where compania = '"+compania+"' AND direccion = '"+direccion+"'");
                
        log.debug("Cliente encontrados: " + clientes.size());
        if (clientes.size()>0) {
            for (DatabaseRecordEntity record : clientes) {
                cliente = record.getString("cliente");
                break;
            }
        }
        
        ArrayList<DatabaseRecordEntity> direccionescliente =
                ds.collection("SELECT  direccion "
                        +"FROM clientedireccion where compania = '"+compania+"' AND cliente = '"+cliente+"' ORDER BY direccion ASC");
                
        log.debug("Cliente encontrados: " + direccionescliente.size());
        DireccionDAO direccionDAO = new DireccionDAO();
        if (direccionescliente.size()<=0) {
            long count = (Long)ds.aggregate(new DireccionDAO(), "COUNT", "direccion") + 1; 
        
            ClienteDireccionDAO clientedireccionDAO = new ClienteDireccionDAO();
            clientedireccionDAO.compania = compania;
            clientedireccionDAO.cliente = cliente;
            clientedireccionDAO.direccion = F.f(count, 10, F.ZF);

            ds.insert(clientedireccionDAO);

            direccionDAO.direccion = F.f(count, 10, F.ZF);
            direccionDAO.calle = calle;
            direccionDAO.noexterior = noexterior;
            direccionDAO.nointerior = nointerior;
            direccionDAO.colonia = colonia;
            direccionDAO.entidadfederativa = entidadfederativa;
            direccionDAO.pais = pais;
            direccionDAO.poblacion = poblacion;
            direccionDAO.codigopostal = codigopostal;

            ds.insert(direccionDAO);
        } else {
            for (DatabaseRecordEntity record : direccionescliente) {
                direccionenvio = record.getString("direccion");
                break;
            }
            
            direccionDAO.direccion = direccionenvio;
            direccionDAO.calle = calle;
            direccionDAO.noexterior = noexterior;
            direccionDAO.nointerior = nointerior;
            direccionDAO.colonia = colonia;
            direccionDAO.entidadfederativa = entidadfederativa;
            direccionDAO.pais = pais;
            direccionDAO.poblacion = poblacion;
            direccionDAO.codigopostal = codigopostal;

            ds.update(direccionDAO);
        }

        DireccionFiscalDAO direccionfiscalDAO = new DireccionFiscalDAO(direccion);
        
        return direccionfiscalDAO;
    }
    
    public ProductoDAO guardaproducto(DatabaseServices ds, String compania, String codigo, String descripcion, String descripcioncorta, String clavealterna, String clavealternados, String clavelinea, 
            String unidadmedida, Double unidadventa, String status, String ubicacionpricipal, Double peso, Double volumen, Double existencia, Double costopromedio, Double ultimocosto, String tipoproducto, 
            Double iva, Double ieps, String claveunidadsat, String claveproductoservicio, String materialpeligroso, String clavematerialpeligroso, String embalaje, String descrpcionembalaje, 
            Date modificacion, Date fechaalta, Double minimo, Double maximo, Double reservada, String marca, Date feultmovimiento, String clasificacion, Integer idproducto ) throws Exception {
        
        String PRODUCTOcodigo = "";
        String PRODUCTOdescripcion = "";
        String PRODUCTOdescripcioncorta = "";
        String PRODUCTOclavealterna = "";
        
        ProductoDAO productoDAO = new ProductoDAO();
        productoDAO.compania = compania;
        productoDAO.codigo = codigo;
        
        if (ds.exists(productoDAO)){
            ArrayList<DatabaseRecordEntity> codigos =
                    ds.collection("SELECT  codigo, descripcion, descripcioncorta, clavealterna "
                            +"FROM producto where compania = '"+compania+"' AND codigo = '"+codigo+"' AND descripcion = '"+descripcion+"' AND descripcioncorta = '"+descripcioncorta+"' AND clavealterna = '"+clavealterna+"' AND clavealternados = '"+clavealternados+"'");
            log.debug("Datos a buscar; " + codigo + "|" + descripcion + "|" + descripcioncorta + "|" + clavealterna);
            log.debug("Registros: " + codigos.size());
            
            if (codigos.size()>0){
                log.debug("Actualizando datos de producto existente");
                productoDAO.compania = compania;
                productoDAO.codigo = codigo;
                productoDAO.descripcion = descripcion;
                productoDAO.descripcioncorta = descripcioncorta;
                productoDAO.clavealterna = clavealterna;
                productoDAO.clavealternados = clavealternados;
                productoDAO.clavelinea = clavelinea;
                productoDAO.unidadmedida = unidadmedida;
                productoDAO.unidadventa = unidadventa;
                productoDAO.status = status;
                productoDAO.ubicacionpricipal = ubicacionpricipal;
                productoDAO.peso = peso;
                productoDAO.volumen = volumen;
                productoDAO.existencia = existencia;
                productoDAO.costopromedio = costopromedio;
                productoDAO.ultimocosto = ultimocosto;
                productoDAO.tipoproducto = tipoproducto;
                productoDAO.iva = iva;
                productoDAO.ieps = ieps;
                productoDAO.claveunidadsat = claveunidadsat;
                productoDAO.claveproductoservicio = claveproductoservicio;
                productoDAO.materialpeligroso = materialpeligroso;
                productoDAO.clavematerialpeligroso = clavematerialpeligroso;
                productoDAO.embalaje = embalaje;
                productoDAO.descrpcionembalaje = descrpcionembalaje;
                productoDAO.modificacion = modificacion;
                productoDAO.fechaalta = fechaalta;
                productoDAO.minimo = minimo;
                productoDAO.maximo = maximo;
                productoDAO.reservada = reservada;
                productoDAO.marca = marca;
                productoDAO.feultmovimiento = feultmovimiento;
                productoDAO.clasificacion = clasificacion;
                productoDAO.idproducto = idproducto;
                
                ds.update(productoDAO);
                
                ClaveAlternaDAO clavealternaDAO = new ClaveAlternaDAO();
                
                log.debug("Clave alterna: "+clavealterna);
                
                if (clavealterna==null||"".equals(clavealterna)) {
                    log.debug("Clave Alterna vacia");
                    ArrayList<DatabaseRecordEntity> claveI =
                        ds.collection("SELECT  codigo, clave "
                             +"FROM clavealterna where compania = '"+compania+"' AND codigo = '"+codigo+"'");
                    
                    if (claveI.size() > 0){
                        clavealternaDAO.compania = compania;
                        clavealternaDAO.codigo = codigo;
                        clavealternaDAO.clave = clavealterna;
                        clavealternaDAO.modificacion = new Date();

                        ds.update(clavealternaDAO, new String[] {"clave","modificacion"});
                    }
                } else {
                    ArrayList<DatabaseRecordEntity> claveI =
                        ds.collection("SELECT  codigo, clave "
                             +"FROM clavealterna where compania = '"+compania+"' AND codigo = '"+codigo+"'");
                    
                    if (claveI.size() > 0){
                        clavealternaDAO.compania = compania;
                        clavealternaDAO.codigo = codigo;
                        clavealternaDAO.clave = clavealterna;
                        clavealternaDAO.modificacion = new Date();

                        ds.update(clavealternaDAO, new String[] {"clave","modificacion"});
                    } else {
                        clavealternaDAO.compania = compania;
                        clavealternaDAO.codigo = codigo;
                        clavealternaDAO.clave = clavealterna;
                        clavealternaDAO.modificacion = new Date();

                        ds.insert(clavealternaDAO);
                    }
                }
                
            } else {
                log.debug("validando datos de producto existente pero con algunas modificaciones");
                ArrayList<DatabaseRecordEntity> codigosI =
                        ds.collection("SELECT  codigo, descripcion, descripcioncorta, clavealterna "
                                +"FROM producto where compania = '"+compania+"' AND descripcion = '"+descripcion+"' AND codigo NOT IN ('"+codigo+"')");
                log.debug("Datos a buscar; " + descripcion);
                log.debug("Registros: " + codigosI.size());
                
                if (codigosI.size()>0){
                    for (DatabaseRecordEntity record : codigosI) {
                        PRODUCTOcodigo = record.getString("codigo");
                        PRODUCTOdescripcion = record.getString("descripcion");
                        PRODUCTOdescripcioncorta = record.getString("descripcioncorta");
                        PRODUCTOclavealterna = record.getString("clavealterna");
                        break;
                    }
                
                    throw new WebException("Otro Producto ya tiene esta Descripcion ["+PRODUCTOcodigo+"|"+PRODUCTOdescripcion+"].");
                }
                
                ArrayList<DatabaseRecordEntity> codigosII =
                        ds.collection("SELECT  codigo, descripcion, descripcioncorta, clavealterna "
                                +"FROM producto where compania = '"+compania+"' AND descripcioncorta = '"+descripcioncorta+"' AND codigo NOT IN ('"+codigo+"')");
                log.debug("Datos a buscar; " + descripcioncorta);
                log.debug("Registros: " + codigosII.size());
                
                if (codigosII.size()>0){
                    for (DatabaseRecordEntity record : codigosII) {
                        PRODUCTOcodigo = record.getString("codigo");
                        PRODUCTOdescripcion = record.getString("descripcion");
                        PRODUCTOdescripcioncorta = record.getString("descripcioncorta");
                        PRODUCTOclavealterna = record.getString("clavealterna");
                        break;
                    }
                
                    throw new WebException("Otro Producto ya tiene esta Descripcion Comercial ["+PRODUCTOcodigo+"|"+PRODUCTOdescripcioncorta+"].");
                }
                
                log.debug("Clave alterna: "+clavealterna);
                if (clavealterna==null||"".equals(clavealterna)) {
                    log.debug("Clave Alterna vacia");
                } else {
                    ArrayList<DatabaseRecordEntity> codigosIII =
                            ds.collection("SELECT  codigo, descripcion, descripcioncorta, clavealterna "
                                    +"FROM producto where compania = '"+compania+"' AND (clavealterna = '"+clavealterna+"' OR clavealternados = '"+clavealterna+"') AND codigo NOT IN ('"+codigo+"')");
                    log.debug("Datos a buscar; " + clavealterna);
                    log.debug("Registros: " + codigosIII.size());

                    if (codigosIII.size()>0){
                        for (DatabaseRecordEntity record : codigosIII) {
                            PRODUCTOcodigo = record.getString("codigo");
                            PRODUCTOdescripcion = record.getString("descripcion");
                            PRODUCTOdescripcioncorta = record.getString("descripcioncorta");
                            PRODUCTOclavealterna = record.getString("clavealterna");
                            break;
                        }

                        throw new WebException("Otro Producto ya tiene esta Clave Alterna ["+PRODUCTOcodigo+"|"+PRODUCTOclavealterna+"].");
                    }
                }
                
                log.debug("Clave alterna: "+clavealternados);
                if (clavealternados==null||"".equals(clavealternados)) {
                    log.debug("Clave Alterna dos vacia");
                } else {
                    ArrayList<DatabaseRecordEntity> codigosIV =
                            ds.collection("SELECT  codigo, descripcion, descripcioncorta, clavealterna "
                                    +"FROM producto where compania = '"+compania+"' AND (clavealternados = '"+clavealternados+"' OR clavealterna = '"+clavealternados+"') AND codigo NOT IN ('"+codigo+"')");
                    log.debug("Datos a buscar; " + clavealternados);
                    log.debug("Registros: " + codigosIV.size());

                    if (codigosIV.size()>0){
                        for (DatabaseRecordEntity record : codigosIV) {
                            PRODUCTOcodigo = record.getString("codigo");
                            PRODUCTOdescripcion = record.getString("descripcion");
                            PRODUCTOdescripcioncorta = record.getString("descripcioncorta");
                            PRODUCTOclavealterna = record.getString("clavealterna");
                            break;
                        }

                        throw new WebException("Otro Producto ya tiene esta Clave Alterna ["+PRODUCTOcodigo+"|"+PRODUCTOclavealterna+"].");
                    }
                }
                
                productoDAO.compania = compania;
                productoDAO.codigo = codigo;
                productoDAO.descripcion = descripcion;
                productoDAO.descripcioncorta = descripcioncorta;
                productoDAO.clavealterna = clavealterna;
                productoDAO.clavealternados = clavealternados;
                productoDAO.clavelinea = clavelinea;
                productoDAO.unidadmedida = unidadmedida;
                productoDAO.unidadventa = unidadventa;
                productoDAO.status = status;
                productoDAO.ubicacionpricipal = ubicacionpricipal;
                productoDAO.peso = peso;
                productoDAO.volumen = volumen;
                productoDAO.existencia = existencia;
                productoDAO.costopromedio = costopromedio;
                productoDAO.ultimocosto = ultimocosto;
                productoDAO.tipoproducto = tipoproducto;
                productoDAO.iva = iva;
                productoDAO.ieps = ieps;
                productoDAO.claveunidadsat = claveunidadsat;
                productoDAO.claveproductoservicio = claveproductoservicio;
                productoDAO.materialpeligroso = materialpeligroso;
                productoDAO.clavematerialpeligroso = clavematerialpeligroso;
                productoDAO.embalaje = embalaje;
                productoDAO.descrpcionembalaje = descrpcionembalaje;
                productoDAO.modificacion = modificacion;
                productoDAO.fechaalta = fechaalta;
                productoDAO.minimo = minimo;
                productoDAO.maximo = maximo;
                productoDAO.reservada = reservada;
                productoDAO.marca = marca;
                productoDAO.feultmovimiento = feultmovimiento;
                productoDAO.clasificacion = clasificacion;
                productoDAO.idproducto = idproducto;
                
                ds.update(productoDAO);
                
                ClaveAlternaDAO clavealternaDAOI = new ClaveAlternaDAO();
                
                log.debug("Clave alterna: "+clavealterna);
                
                if (clavealterna==null||"".equals(clavealterna)) {
                    log.debug("Clave Alterna vacia");
                    ArrayList<DatabaseRecordEntity> claveI =
                        ds.collection("SELECT  codigo, clave "
                             +"FROM clavealterna where compania = '"+compania+"' AND codigo = '"+codigo+"'");
                    
                    if (claveI.size() > 0){
                        clavealternaDAOI.compania = compania;
                        clavealternaDAOI.codigo = codigo;
                        clavealternaDAOI.clave = clavealterna;
                        clavealternaDAOI.modificacion = new Date();

                        ds.update(clavealternaDAOI, new String[] {"clave","modificacion"});
                    }
                } else {
                    ArrayList<DatabaseRecordEntity> claveII =
                        ds.collection("SELECT  codigo, clave "
                             +"FROM clavealterna where compania = '"+compania+"' AND codigo = '"+codigo+"'");
                    
                    if (claveII.size() > 0){
                        clavealternaDAOI.compania = compania;
                        clavealternaDAOI.codigo = codigo;
                        clavealternaDAOI.clave = clavealterna;
                        clavealternaDAOI.modificacion = new Date();

                        ds.update(clavealternaDAOI, new String[] {"clave","modificacion"});
                    } else {
                        clavealternaDAOI.compania = compania;
                        clavealternaDAOI.codigo = codigo;
                        clavealternaDAOI.clave = clavealterna;
                        clavealternaDAOI.modificacion = new Date();

                        ds.insert(clavealternaDAOI);
                    }
                }
            }
            
        } else {
            log.debug("Validando datos de producto inexistente");
            ArrayList<DatabaseRecordEntity> codigosIV =
                    ds.collection("SELECT  codigo, descripcion, descripcioncorta, clavealterna "
                            +"FROM producto where compania = '"+compania+"' AND descripcion = '"+descripcion+"'");
            log.debug("Datos a buscar; " + descripcion);
            log.debug("Registros: " + codigosIV.size());
                
            if (codigosIV.size()>0){
                for (DatabaseRecordEntity record : codigosIV) {
                    PRODUCTOcodigo = record.getString("codigo");
                    PRODUCTOdescripcion = record.getString("descripcion");
                    PRODUCTOdescripcioncorta = record.getString("descripcioncorta");
                    PRODUCTOclavealterna = record.getString("clavealterna");
                    break;
                }
                
                throw new WebException("Otro Producto ya tiene esta Descripcion ["+PRODUCTOcodigo+"|"+PRODUCTOdescripcion+"].");
            }
                
            ArrayList<DatabaseRecordEntity> codigosV =
                    ds.collection("SELECT  codigo, descripcion, descripcioncorta, clavealterna "
                            +"FROM producto where compania = '"+compania+"' AND descripcioncorta = '"+descripcioncorta+"'");
            log.debug("Datos a buscar; " + descripcioncorta);
            log.debug("Registros: " + codigosV.size());
                
            if (codigosV.size()>0){
                for (DatabaseRecordEntity record : codigosV) {
                    PRODUCTOcodigo = record.getString("codigo");
                    PRODUCTOdescripcion = record.getString("descripcion");
                    PRODUCTOdescripcioncorta = record.getString("descripcioncorta");
                    PRODUCTOclavealterna = record.getString("clavealterna");
                    break;
                }
                
                throw new WebException("Otro Producto ya tiene esta Descripcion Comercial ["+PRODUCTOcodigo+"|"+PRODUCTOdescripcioncorta+"].");
            }
            
            log.debug("Clave alterna: "+clavealterna);
            if (clavealterna==null||"".equals(clavealterna)) {
                    log.debug("Clave Alterna vacia");
                } else {
                ArrayList<DatabaseRecordEntity> codigosVI =
                        ds.collection("SELECT  codigo, descripcion, descripcioncorta, clavealterna "
                                +"FROM producto where compania = '"+compania+"' AND (clavealterna = '"+clavealterna+"' OR clavealternados = '"+clavealterna+"')");
                log.debug("Datos a buscar; " + clavealterna);
                log.debug("Registros: " + codigosVI.size());

                if (codigosVI.size()>0){
                    for (DatabaseRecordEntity record : codigosVI) {
                        PRODUCTOcodigo = record.getString("codigo");
                        PRODUCTOdescripcion = record.getString("descripcion");
                        PRODUCTOdescripcioncorta = record.getString("descripcioncorta");
                        PRODUCTOclavealterna = record.getString("clavealterna");
                        break;
                    }

                    throw new WebException("Otro Producto ya tiene esta Clave Alterna ["+PRODUCTOcodigo+"|"+PRODUCTOclavealterna+"].");
                }
            }
            
            log.debug("Clave alterna dos: "+clavealternados);
            if (clavealternados==null||"".equals(clavealternados)) {
                    log.debug("Clave Alterna dos vacia");
                } else {
                ArrayList<DatabaseRecordEntity> codigosVII =
                        ds.collection("SELECT  codigo, descripcion, descripcioncorta, clavealterna "
                                +"FROM producto where compania = '"+compania+"' AND (clavealterna = '"+clavealternados+"' OR clavealternados = '"+clavealternados+"')");
                log.debug("Datos a buscar; " + clavealternados);
                log.debug("Registros: " + codigosVII.size());

                if (codigosVII.size()>0){
                    for (DatabaseRecordEntity record : codigosVII) {
                        PRODUCTOcodigo = record.getString("codigo");
                        PRODUCTOdescripcion = record.getString("descripcion");
                        PRODUCTOdescripcioncorta = record.getString("descripcioncorta");
                        PRODUCTOclavealterna = record.getString("clavealterna");
                        break;
                    }

                    throw new WebException("Otro Producto ya tiene esta Clave Alterna ["+PRODUCTOcodigo+"|"+PRODUCTOclavealterna+"].");
                }
            }
                
            productoDAO.compania = compania;
            productoDAO.codigo = codigo;
            productoDAO.descripcion = descripcion;
            productoDAO.descripcioncorta = descripcioncorta;
            productoDAO.clavealterna = clavealterna;
            productoDAO.clavealternados = clavealternados;
            productoDAO.clavelinea = clavelinea;
            productoDAO.unidadmedida = unidadmedida;
            productoDAO.unidadventa = unidadventa;
            productoDAO.status = status;
            productoDAO.ubicacionpricipal = ubicacionpricipal;
            productoDAO.peso = peso;
            productoDAO.volumen = volumen;
            productoDAO.existencia = existencia;
            productoDAO.costopromedio = costopromedio;
            productoDAO.ultimocosto = ultimocosto;
            productoDAO.tipoproducto = tipoproducto;
            productoDAO.iva = iva;
            productoDAO.ieps = ieps;
            productoDAO.claveunidadsat = claveunidadsat;
            productoDAO.claveproductoservicio = claveproductoservicio;
            productoDAO.materialpeligroso = materialpeligroso;
            productoDAO.clavematerialpeligroso = clavematerialpeligroso;
            productoDAO.embalaje = embalaje;
            productoDAO.descrpcionembalaje = descrpcionembalaje;
            productoDAO.modificacion = modificacion;
            productoDAO.fechaalta = fechaalta;
            productoDAO.minimo = minimo;
            productoDAO.maximo = maximo;
            productoDAO.reservada = 0.0;
            productoDAO.marca = marca;
            productoDAO.feultmovimiento = feultmovimiento;
            productoDAO.clasificacion = "V";
            productoDAO.idproducto = idproducto;
                
            ds.insert(productoDAO);
            
            ClaveAlternaDAO clavealternaDAOII = new ClaveAlternaDAO();
                
                log.debug("Clave alterna: "+clavealterna);
                
                if (clavealterna==null||"".equals(clavealterna)) {
                    log.debug("Clave Alterna vacia");
                    ArrayList<DatabaseRecordEntity> claveI =
                        ds.collection("SELECT  codigo, clave "
                             +"FROM clavealterna where compania = '"+compania+"' AND codigo = '"+codigo+"'");
                    
                    if (claveI.size() > 0){
                        clavealternaDAOII.compania = compania;
                        clavealternaDAOII.codigo = codigo;
                        clavealternaDAOII.clave = clavealterna;
                        clavealternaDAOII.modificacion = new Date();

                        ds.update(clavealternaDAOII, new String[] {"clave","modificacion"});
                    }
                } else {
                    ArrayList<DatabaseRecordEntity> claveIII =
                        ds.collection("SELECT  codigo, clave "
                             +"FROM clavealterna where compania = '"+compania+"' AND codigo = '"+codigo+"'");
                    
                    if (claveIII.size() > 0){
                        clavealternaDAOII.compania = compania;
                        clavealternaDAOII.codigo = codigo;
                        clavealternaDAOII.clave = clavealterna;
                        clavealternaDAOII.modificacion = new Date();

                        ds.update(clavealternaDAOII, new String[] {"clave","modificacion"});
                    } else {
                        clavealternaDAOII.compania = compania;
                        clavealternaDAOII.codigo = codigo;
                        clavealternaDAOII.clave = clavealterna;
                        clavealternaDAOII.modificacion = new Date();

                        ds.insert(clavealternaDAOII);
                    }
                }
        }
        
        return productoDAO;
    }
}
