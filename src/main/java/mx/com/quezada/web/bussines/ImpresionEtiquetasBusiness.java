package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.F;
import com.atcloud.util.Numero;
import com.atcloud.web.WebException;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.net.Socket;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.HashMap;
import mx.com.quezada.web.dao.entity.CompraDetalleDAO;
import mx.com.quezada.web.dao.entity.ConfiguracionDAO;
import mx.com.quezada.web.dao.entity.InventarioConteoDAO;
import mx.com.quezada.web.dao.entity.PaqueteDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author joelbecerramiranda
 */
public class ImpresionEtiquetasBusiness {
    static Logger log = Logger.getLogger(ImpresionEtiquetasBusiness.class.getName());

    private final String TAG_PREFIX = "504D4E41474E";

    private DatabaseServices ds;
    private boolean primera_etiquetaZPL = false;
    private String primera_zpl = null;
    private String primera_zpl_servidor;
    private String primera_zpl_impresoraip;
    private String primera_zpl_impresorapuerto;
    private boolean segunda_etiquetaZPL = false;
    private String segunda_zpl = null;
    private String segunda_zpl_servidor;
    private String segunda_zpl_impresoraip;
    private String segunda_zpl_impresorapuerto;

    public void setDatabaseServices(DatabaseServices ds) {
        this.ds = ds;
    }

    public void makePrintJob(String compania, ArrayList<Integer> etiquetas, ArrayList<String> productos) throws Exception {
        ConfiguracionDAO configuracionDAO = new ConfiguracionDAO(compania);
        if (!ds.exists(configuracionDAO))
            throw new WebException("No existe el archivo de Configuracion.");

        JSONObject configuracion = (JSONObject)JSONValue.parse(configuracionDAO.configuracion);
        String activa = (String)configuracion.get("1ra_activa");
        if (activa!=null&&activa.compareTo("1")==0) {
            String etiquetapaquete = (String)configuracion.get("1ra_etiquetapaquete");
            primera_zpl_servidor = (String)configuracion.get("1ra_etiquetapaquete_zpl_servidor");
            primera_zpl_impresoraip = (String)configuracion.get("1ra_etiquetapaquete_zpl_impresoraip");
            primera_zpl_impresorapuerto = (String)configuracion.get("1ra_etiquetapaquete_zpl_impresorapuerto");
            boolean tagrfid = ((String)configuracion.get("1ra_etiquetapaquete_zpl_tagrfid")).compareTo("1")==0;
            int copias = Numero.getIntFromString((String)configuracion.get("1ra_etiquetapaquete_zpl_copias"), 1);

            primera_etiquetaZPL = etiquetapaquete!=null&&etiquetapaquete.compareTo("ZPL")==0;

            if (primera_etiquetaZPL) {
                log.debug("Primera: Tag RFID: "+tagrfid+" Copias: "+copias);

                primera_zpl = makeZPL(compania, etiquetas, productos);
            }
        }
        activa = (String)configuracion.get("2da_activa");
        if (activa!=null&&activa.compareTo("1")==0) {
            String etiquetapaquete = (String)configuracion.get("2da_etiquetapaquete");
            segunda_zpl_servidor = (String)configuracion.get("2da_etiquetapaquete_zpl_servidor");
            segunda_zpl_impresoraip = (String)configuracion.get("2da_etiquetapaquete_zpl_impresoraip");
            segunda_zpl_impresorapuerto = (String)configuracion.get("2da_etiquetapaquete_zpl_impresorapuerto");
            boolean tagrfid = ((String)configuracion.get("2da_etiquetapaquete_zpl_tagrfid")).compareTo("1")==0;
            int copias = Numero.getIntFromString((String)configuracion.get("2da_etiquetapaquete_zpl_copias"), 1);

            segunda_etiquetaZPL = etiquetapaquete!=null&&etiquetapaquete.compareTo("ZPL")==0;

            if (segunda_etiquetaZPL) {
                log.debug("Segunda: Tag RFID: "+tagrfid+" Copias: "+copias);

                segunda_zpl = makeZPL(compania, etiquetas, productos);
            }
        }

    }

    public void print() {
        if (primera_etiquetaZPL) {
            log.debug("Primera: Servidor: "+primera_zpl_servidor);
            log.debug("Primera: Impresora: "+primera_zpl_impresoraip+" Puerto: "+primera_zpl_impresorapuerto);

            //
            try {
                Socket socket = new Socket(primera_zpl_impresoraip, Numero.getIntFromString(primera_zpl_impresorapuerto));
                socket.setSoTimeout(1000 * 10);
                try (DataOutputStream dos = new DataOutputStream(socket.getOutputStream())) {
                    dos.write(primera_zpl.getBytes());
                }
            } catch(IOException IOe) {
                log.error(IOe.getMessage(), IOe);
            }
        }
        if (segunda_etiquetaZPL) {
            log.debug("Segunda: Servidor: "+segunda_zpl_servidor);
            log.debug("Segunda: Impresora: "+segunda_zpl_impresoraip+" Puerto: "+segunda_zpl_impresorapuerto);

            //
            try {
                Socket socket = new Socket(segunda_zpl_impresoraip, Numero.getIntFromString(segunda_zpl_impresorapuerto));
                socket.setSoTimeout(1000 * 10);
                try (DataOutputStream dos = new DataOutputStream(socket.getOutputStream())) {
                    dos.write(segunda_zpl.getBytes());
                }
            } catch(IOException IOe) {
                log.error(IOe.getMessage(), IOe);
            }
        }
    }

    private String makeZPL(String compania, ArrayList<Integer> paquetes, ArrayList<String> productos) throws Exception {
        StringBuilder sb = new StringBuilder();
        for (int idpaquete : paquetes) {
            String zplEtiqueta = makeZPLPaquete(idpaquete, true, 1);
            log.debug(zplEtiqueta);
            sb.append(zplEtiqueta);
        }
        for (String codigo : productos) {
            
            String zplEtiqueta = makeZPLProducto(compania, codigo);
            log.debug(zplEtiqueta);
            sb.append(zplEtiqueta);
        }
        return sb.toString();
    }

    private String makeZPLPaquete(int idpaquete, boolean tagrfid, int copias) throws Exception {
        PaqueteDAO paqueteDAO = new PaqueteDAO(idpaquete);
        if (!ds.exists(paqueteDAO))
            throw new WebException("No existe este Paquete ["+paqueteDAO+"].");

        String paquete = F.f(paqueteDAO.idpaquete, 12, F.ZF);
        String descri1 = paqueteDAO.descripcion.length()<30 ? paqueteDAO.descripcion : paqueteDAO.descripcion.substring(0, 30);
        String descri2 = paqueteDAO.descripcion.length()>30 ?
                paqueteDAO.descripcion.length()>60 ? paqueteDAO.descripcion.substring(30, 60) :
                    paqueteDAO.descripcion.substring(30) : "";

        DecimalFormatSymbols simbolosPrecio = new DecimalFormatSymbols();
        simbolosPrecio.setGroupingSeparator(',');
        simbolosPrecio.setDecimalSeparator('.');
        String precio = new DecimalFormat("#,##0.00", simbolosPrecio).format(paqueteDAO.precio);

        StringBuilder sb = new StringBuilder();
        for (int count=0; count<copias; count++) {            
            int posicion = 590;
            if(paqueteDAO.codigo.length()==2){
                posicion = 580;
            }else if(paqueteDAO.codigo.length()==3){
                posicion = 570;
            }else if(paqueteDAO.codigo.length()==4){
                posicion = 560;
            }else if(paqueteDAO.codigo.length()==5){
                posicion = 550;
            }else if(paqueteDAO.codigo.length()==6){
                posicion = 540;
            }else if(paqueteDAO.codigo.length()==7){
                posicion = 530;
            }else if(paqueteDAO.codigo.length()==8){
                posicion = 520;
            }else if(paqueteDAO.codigo.length()==9){
                posicion = 510;
            }else if(paqueteDAO.codigo.length()==10){
                posicion = 500;
            }else if(paqueteDAO.codigo.length()==11){
                posicion = 490;
            }else if(paqueteDAO.codigo.length()==12){
                posicion = 480;
            }else if(paqueteDAO.codigo.length()==13){
                posicion = 460;
            }else if(paqueteDAO.codigo.length()>=14){
                posicion = 440;
            }
            
            sb.append("^XA");
            if (tagrfid){
                sb.append("^RS8");
                sb.append("^FO440,70^A0N,25,25^FB400,1,0,C^FD").append("ID:"+paqueteDAO.idpaquete).append("^FS");
            }
            sb.append("^FO440,100^A0N,20,20^FB400,1,0,C^FD").append(descri1).append("^FS");
            sb.append("^FO440,120^A0N,20,20^FB400,1,0,C^FD").append(descri2).append("^FS");
            sb.append("^FO"+posicion+",150^BCN,80,Y,N,N^FD").append(paqueteDAO.codigo).append("^FS");
            sb.append("^FO440,265^A0N,25,25^FB400,1,0,C^FD").append("$").append(precio).append("^FS");
            if (tagrfid)
                sb.append("^RFW,H^FD").append(TAG_PREFIX).append(paquete).append("^FS");
            sb.append("^XZ");          
           
        }

        return sb.toString();
    }

    private String makeZPLProducto(String compania, String codigo) throws Exception {
        ProductoDAO productoDAO = new ProductoDAO(compania, codigo);
        if (!ds.exists(productoDAO))
            throw new WebException("No existe este Producto ["+productoDAO+"].");

        
        String descri1 = productoDAO.descripcion.length()<30 ? productoDAO.descripcion : productoDAO.descripcion.substring(0, 30);
        String descri2 = productoDAO.descripcion.length()>30 ?
                productoDAO.descripcion.length()>60 ? productoDAO.descripcion.substring(30, 60) :
                    productoDAO.descripcion.substring(30) : "";

        StringBuilder sb = new StringBuilder();
        
        if (productoDAO.existencia > 0){
            for (int count=0; count<productoDAO.existencia; count++) {            
                int posicion = 590;
                if(productoDAO.codigo.length()==2){
                    posicion = 580;
                }else if(productoDAO.codigo.length()==3){
                    posicion = 570;
                }else if(productoDAO.codigo.length()==4){
                    posicion = 560;
                }else if(productoDAO.codigo.length()==5){
                    posicion = 550;
                }else if(productoDAO.codigo.length()==6){
                    posicion = 540;
                }else if(productoDAO.codigo.length()==7){
                    posicion = 530;
                }else if(productoDAO.codigo.length()==8){
                    posicion = 520;
                }else if(productoDAO.codigo.length()==9){
                    posicion = 510;
                }else if(productoDAO.codigo.length()==10){
                    posicion = 500;
                }else if(productoDAO.codigo.length()==11){
                    posicion = 490;
                }else if(productoDAO.codigo.length()==12){
                    posicion = 480;
                }else if(productoDAO.codigo.length()==13){
                    posicion = 460;
                }else if(productoDAO.codigo.length()>=14){
                    posicion = 440;
                }

                sb.append("^XA");
                sb.append("^FO440,100^A0N,20,20^FB400,1,0,C^FD").append(descri1).append("^FS");
                sb.append("^FO440,120^A0N,20,20^FB400,1,0,C^FD").append(descri2).append("^FS");
                sb.append("^FO"+posicion+",150^BCN,80,Y,N,N^FD").append(productoDAO.codigo).append("^FS");
                sb.append("^FO440,265^A0N,25,25^FB400,1,0,C^FD").append("$"+productoDAO.precio).append("^FS");
                sb.append("^XZ");          
            }
        }else{
            log.debug("["+productoDAO+"] existencia 0.");
        }

        return sb.toString();
    }
    
    public String getCodigoPaquete(String paquete, PaqueteDAO paqueteDAO) {
        String codigoPaquete = String.join(Constantes.DELIMITADOR_CODIGO_PAQUETE,
                    paquete, paqueteDAO.compania, paqueteDAO.codigo,
                    "1",paqueteDAO.descripcion,paqueteDAO.clavelinea
                );
        return codigoPaquete;
    }

    public ArrayList<String> obtenPaquetesTagsRFID(String usuario, String compania, String tags, String movimiento, int folio) throws Exception {
        ArrayList<String> paquetes = new ArrayList<>();

        BufferedReader in = new BufferedReader(new StringReader(tags));
        String line = null;
        
        HashMap<String,String> detalles =  new HashMap<String,String>();
        
        if(movimiento.equals(Constantes.MOVIMIENTO_INVENTARIO)){
            
            StringBuilder sqlcodigo = new StringBuilder();
            sqlcodigo.append("SELECT MAX(flinventario) AS flinventario FROM inventario WHERE compania = '"+compania+"' AND status = '"+Constantes.ESTADO_PENDIENTE+"'");
            ArrayList<DatabaseRecordEntity> arraycodigo = ds.collection(sqlcodigo.toString());
            int flinventario = 0;
            for(DatabaseRecordEntity record : arraycodigo) {
                flinventario = record.getInt("flinventario");
            }
            
            ArrayList<InventarioConteoDAO> array = ds.select(new InventarioConteoDAO(),
                "compania = '"+compania+"' AND flinventario = "+flinventario);
            for(InventarioConteoDAO inventarioConteoDAO : array) {
                detalles.put(inventarioConteoDAO.codigo, inventarioConteoDAO.codigo);
            }
        }if(movimiento.equals(Constantes.MOVIMIENTO_COMPRA)){
            ArrayList<CompraDetalleDAO> array = ds.select(new CompraDetalleDAO(),
                "compania = '"+compania+"' AND flcompra = "+folio);
            for(CompraDetalleDAO compraDetalleDAO : array) {
                detalles.put(compraDetalleDAO.codigo, compraDetalleDAO.codigo);
            }
        }
        
        while((line=in.readLine())!=null) {
            //
            // Busca los tags en cualquier posicion de la linea,
            //  pueden estar seguidos (sin enter) o mezclados con otras cadenas que no son tags.
            //
            int begin = 0;
            int end = 0;
            while(begin<(line.length()-1)) {
                begin = line.indexOf(TAG_PREFIX, begin);
                if (begin==-1)
                    break;

                end = line.indexOf(TAG_PREFIX, begin+1);
                if (end==-1)
                    end = line.length();

                String tag = line.substring(begin, end);
                if (tag.length()>24)
                    tag = tag.substring(0, 24);

                //
                String idpaquete = tag.substring(12);

                PaqueteDAO paqueteDAO = new PaqueteDAO(Numero.getIntFromString(idpaquete));
                if (ds.exists(paqueteDAO)) {
                    if(movimiento.equals(Constantes.MOVIMIENTO_INVENTARIO)){
                        String valor = detalles.get(paqueteDAO.codigo);
                        if(valor != null){
                            log.debug(paqueteDAO.codigo);
                            if(paqueteDAO.status.equals(Constantes.STATUS_PAQUETE_ALTA)){
                                String codigoPaquete = getCodigoPaquete(idpaquete, paqueteDAO);
                                paquetes.add(codigoPaquete);
                            }
                        }
                    }else if(movimiento.equals(Constantes.MOVIMIENTO_COMPRA)){
                        if(detalles.get(paqueteDAO.codigo)!= null){
                            if(paqueteDAO.status.equals(Constantes.MOVIMIENTO_COMPRA)){
                               String codigoPaquete = getCodigoPaquete(idpaquete, paqueteDAO);
                               paquetes.add(codigoPaquete);
                            }
                        }
                    }else{
                        String codigoPaquete = getCodigoPaquete(idpaquete, paqueteDAO);
                        paquetes.add(codigoPaquete);
                    }
                }
                //

                begin = end;
            }
        }

        in.close();

        return paquetes;
    }
}
