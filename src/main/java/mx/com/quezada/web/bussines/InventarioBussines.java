package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.util.StringUtilities;
import com.atcloud.web.WebException;
import java.util.ArrayList;
import java.util.Date;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.dao.entity.InventarioCapturaDAO;
import mx.com.quezada.web.dao.entity.InventarioConteoDAO;
import mx.com.quezada.web.dao.entity.InventarioDAO;
import mx.com.quezada.web.dao.entity.InventarioDetalleDAO;
import mx.com.quezada.web.dao.entity.InventarioUbicacionDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.util.Constantes;
import java.sql.Connection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import mx.com.quezada.web.dao.engine.DatabaseDataSource;
import mx.com.quezada.web.dao.entity.AlmacenDAO;
import mx.com.quezada.web.dao.entity.InventarioCapturaDetalleDAO;
import mx.com.quezada.web.dao.entity.InventarioCapturaDetallePaqueteDAO;
import mx.com.quezada.web.dao.entity.InventarioConteoUbicacionDAO;
import mx.com.quezada.web.dao.entity.LineaDAO;
import mx.com.quezada.web.dao.entity.PaqueteDAO;
import mx.com.quezada.web.dao.entity.UbicacionDAO;
import mx.com.quezada.web.to.EnviaInventarioAlmacenResponse;
import mx.com.quezada.web.to.InventarioAlmacenResponse;
import mx.com.quezada.web.to.InventarioCapturaDetallePaqueteTo;
import mx.com.quezada.web.to.InventarioCapturaDetalleTo;
import mx.com.quezada.web.util.Configuracion;
import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

public class InventarioBussines {
    static Logger log = Logger.getLogger(InventarioBussines.class.getName());
    private static final int LONGITUD_DESCRIPCION = 120;
    
    private DatabaseServices ds;
    private String avisoCarga = "";
    
    public void setDatabaseServices(DatabaseServices ds) {
        this.ds = ds;
    }

    public String getAvisoCarga() {
        return avisoCarga==null ? "" : avisoCarga;
    }

    public InventarioAlmacenResponse obtenInventarioAlmacen(String usuario, String compania, String almacen) throws Exception {
        AlmacenDAO almacenDAO = new AlmacenDAO(compania, Integer.parseInt(almacen));
        if (!ds.exists(almacenDAO))
            throw new WebException("No existe este Almacen ["+almacenDAO+"].");

        InventarioDAO inventarioDAO = buscaInventario(ds,compania/*, almacen*/);
        if (inventarioDAO==null)
            throw new WebException("No existe Inventario PE de la Compania y Almacen ["+compania+";"+almacen+"].");

        InventarioAlmacenResponse response = new InventarioAlmacenResponse();
        response.almacenDAO = almacenDAO;
        response.inventarioDAO = inventarioDAO;
        response.ubicaciones = ds.select(new UbicacionDAO(), "compania = '"+compania+"' AND almacen = '"+almacen+"'");

        return response;
    }
    
    public EnviaInventarioAlmacenResponse enviaInventarioAlmacen(String usuario, String compania, JSONObject jsonObject) throws Exception {
        /*
        {
            "almacen":{
                "almacen":"NEXTIPAC","compania":"1000","descripcion":"ALMACEN NEXTIPAC"
            },
            "inventario":{
                "almacen":"NEXTIPAC","compania":"1000","descripcion":"CAPTURA DE INVENTARIO",
                    "fase":"CI","fefase":"2023-11-01 10:29:10","feinicio":"2023-11-01 10:28:50",
                    "flinventario":2,"status":"PE"
            },
            "ubicaciones":[
                {"almacen":"NEXTIPAC","alto":1,"ancho":1,"clasematerial":"0001","compania":"1000","disponible":"1",
                    "idubicacion":6,"largo":1,"pesomaximo":1,"tipoubicacion":"02","ubicacion":"A4-B4-C4","volumenmaximo":1},
                {"almacen":"NEXTIPAC","alto":1,"ancho":1,"clasematerial":"0001","compania":"1000","disponible":"1",
                    "idubicacion":7,"largo":1,"pesomaximo":1,"tipoubicacion":"01","ubicacion":"RN1","volumenmaximo":1},
                {"almacen":"NEXTIPAC","alto":1,"ancho":1,"clasematerial":"0001","compania":"1000","disponible":"1",
                    "idubicacion":9,"largo":1,"pesomaximo":1,"tipoubicacion":"02","ubicacion":"A6-B6-C6","volumenmaximo":1},
                {"almacen":"NEXTIPAC","alto":1,"ancho":1,"clasematerial":"0001","compania":"1000","disponible":"1",
                    "idubicacion":10,"largo":1,"pesomaximo":1,"tipoubicacion":"02","ubicacion":"A7-B7-C7","volumenmaximo":1}
            ],
            "ubicacion":{
                "almacen":"NEXTIPAC","alto":1,"ancho":1,"clasematerial":"0001","compania":"1000","disponible":"1",
                    "idubicacion":6,"largo":1,"pesomaximo":1,"tipoubicacion":"02","ubicacion":"A4-B4-C4","volumenmaximo":1
            },
            "paquetes":[
                {"documento":"OC0000012025","fechaRecibo":"2023-11-13 00:00:00","lote":"LOT1212121","timestamp":1700186237836,
                    "ubicacion":"A4-B4-C4","yaCapuroUbicacion":true,"almacen":"NEXTIPAC","codigo":"MDF00225","compania":"1000",
                    "descripcion":"MDF LIGERO 12 PROTEAK","existencia":50,"femodificacion":"1969-12-31 18:00:00",
                    "idpaquete":31,"idubicacion":6,"status":"","usuario":""},
                {"documento":"OC0000012025","fechaRecibo":"2023-11-13 00:00:00","lote":"LOT32112121","timestamp":1700186221080,
                    "ubicacion":"A4-B4-C4","yaCapuroUbicacion":true,"almacen":"NEXTIPAC","codigo":"MDF00119","compania":"1000",
                    "descripcion":"MDF RANURADO BLANCO 18 1C","existencia":30,"femodificacion":"1969-12-31 18:00:00",
                    "idpaquete":32,"idubicacion":6,"status":"","usuario":""},
                {"documento":"POPOPOPO","fechaRecibo":"2023-11-06 00:00:00","lote":"LOTE3323232","timestamp":1700186193837,
                    "ubicacion":"A4-B4-C4","yaCapuroUbicacion":true,"almacen":"NEXTIPAC","codigo":"TRI00008","compania":"1000",
                    "descripcion":"CIMBRA CDX RS 15","existencia":20,"femodificacion":"1969-12-31 18:00:00",
                    "idpaquete":14,"idubicacion":6,"status":"","usuario":""},
                {"documento":"DOC","fechaRecibo":"2023-11-06 00:00:00","lote":"","timestamp":1700186078442,
                    "ubicacion":"A4-B4-C4","yaCapuroUbicacion":true,"almacen":"NEXTIPAC","codigo":"MAD00056","compania":"1000",
                    "descripcion":"MADERA CUMALA FAS 4\/4","existencia":100,"femodificacion":"1969-12-31 18:00:00",
                    "idpaquete":13,"idubicacion":6,"status":"","usuario":""},
                {"documento":"REERE","fechaRecibo":"2023-11-06 00:00:00","lote":"090910909","timestamp":1700186052788,
                    "ubicacion":"A4-B4-C4","yaCapuroUbicacion":true,"almacen":"NEXTIPAC","codigo":"DIV00049","compania":"1000",
                    "descripcion":"CUBRECANTO BALTICO PVC 0.6 X 18","existencia":80,"femodificacion":"1969-12-31 18:00:00",
                    "idpaquete":12,"idubicacion":6,"status":"","usuario":""},
                {"documento":"","lote":"UIUIU90900","timestamp":1700186029459,
                    "ubicacion":"A4-B4-C4","yaCapuroUbicacion":true,"almacen":"NEXTIPAC","codigo":"MDF00091","compania":"1000",
                    "descripcion":"MDF LIGERO 12 TRUPAN","existencia":10,"femodificacion":"1969-12-31 18:00:00",
                    "idpaquete":7,"idubicacion":6,"status":"","usuario":""}
            ]
        }
        */
        
        log.debug(jsonObject.toString());

        InventarioDAO inventarioDAO = buscaInventario(ds,compania);
        if (inventarioDAO==null)
            throw new WebException("No existe Inventario PE de la Compania  ["+compania+"].");

        if (inventarioDAO.fase==null)
            throw new WebException("No se a realizado la Carga del Inventario ["+inventarioDAO.status+"].");
        if (!(inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_1ERCONTEO)==0
                ||inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_2DOCONTEO)==0
                ||inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_3ERCONTEO)==0))
            throw new WebException("La fase del Inventario es incorrecta ["+inventarioDAO.fase+"].");

        JSONObject jsonInventario = (JSONObject)jsonObject.get("inventario");
        //int flinventario = Numero.getIntFromString(jsonInventario.get("folio").toString());

        //if (inventarioDAO.flinventario!=flinventario)
        //    throw new WebException("El Inventario ["+flinventario+"] es distinto al Inventario Pendiente ["+inventarioDAO+"]");

        EnviaInventarioAlmacenResponse response = new EnviaInventarioAlmacenResponse();

        //
        // Guardo la Captura de Inventario
        //
        
        int flcapturainventario = GenericDAO.obtenerSiguienteFolio(ds, compania, Constantes.FOLIO_CAPTURA_INVENTARIO);
        
        InventarioCapturaDAO inventarioCapturaDAO = new InventarioCapturaDAO();
        inventarioCapturaDAO.flcapturainventario = flcapturainventario;
        inventarioCapturaDAO.flinventario = inventarioDAO.flinventario;
        inventarioCapturaDAO.compania = inventarioDAO.compania;
        inventarioCapturaDAO.fecreacion = new Date();
        inventarioCapturaDAO.status = Constantes.ESTADO_PENDIENTE;
        inventarioCapturaDAO.femodificacion = new Date();
        inventarioCapturaDAO.fetermino = null;
        inventarioCapturaDAO.usuario = usuario;
        inventarioCapturaDAO.terminal = textoJson(jsonInventario, "terminal");
        inventarioCapturaDAO.fase = inventarioDAO.fase;

        ds.insert(inventarioCapturaDAO);

        

        ArrayList<InventarioConteoDAO> array = ds.select(new InventarioConteoDAO(),
                "compania = '"+compania+"' AND flinventario = "+inventarioDAO.flinventario);
        
        HashMap<String,InventarioConteoDAO> detalles =  new HashMap<String,InventarioConteoDAO>();
        for(InventarioConteoDAO inventarioConteoDAO : array) {
            detalles.put(inventarioConteoDAO.codigo, inventarioConteoDAO);
        }
        
        ///////////// Productos //////////
        JSONArray jsonProductos = (JSONArray)jsonObject.get("productos");
        if (jsonProductos!=null) {
        for (int indx=0; indx<jsonProductos.size(); indx++) {
            JSONObject jsonPaquete = (JSONObject)jsonProductos.get(indx);
            
            InventarioCapturaDetalleDAO inventarioCapturaDetalleDAO = new InventarioCapturaDetalleDAO();
            inventarioCapturaDetalleDAO.fldcapturainventario = null;
            inventarioCapturaDetalleDAO.flcapturainventario = inventarioCapturaDAO.flcapturainventario;
            inventarioCapturaDetalleDAO.flinventario = inventarioCapturaDAO.flinventario;
            inventarioCapturaDetalleDAO.compania = inventarioCapturaDAO.compania;
            inventarioCapturaDetalleDAO.status = Constantes.ESTADO_PENDIENTE;
            inventarioCapturaDetalleDAO.codigo = (String)jsonPaquete.get("codigo");
            inventarioCapturaDetalleDAO.descripcion = ajustaDescripcion((String)jsonPaquete.get("descripcion"), new boolean[1]);
            inventarioCapturaDetalleDAO.ubicacion = textoJson(jsonPaquete, "ubicacion");
            inventarioCapturaDetalleDAO.cantidad = Numero.getIntFromString(jsonPaquete.get("cantidad").toString());
            

            ds.insert(inventarioCapturaDetalleDAO);

            inventarioCapturaDetalleDAO.fldcapturainventario = (Integer)ds.aggregate(inventarioCapturaDetalleDAO, "MAX", "fldcapturainventario");
        }
        }
        //////////////////////////////////
        JSONArray jsonPaquetes = (JSONArray)jsonObject.get("paquetes");
        
        HashMap<String,JSONArray> capturasPaquetes =  new HashMap<String,JSONArray>();
        
        
        for (int indx=0; indx<jsonPaquetes.size(); indx++) {
            JSONObject jsonPaquete = (JSONObject)jsonPaquetes.get(indx);
            String codigo = (String)jsonPaquete.get("codigo");
            InventarioConteoDAO inventarioConteoDAO = detalles.get(codigo);
            if(inventarioConteoDAO != null){
                JSONArray jSonArrayBuscar = capturasPaquetes.get(codigo);
                if(jSonArrayBuscar == null){
                    JSONArray jSONArray = new JSONArray();
                    jSONArray.add(jsonPaquete);
                    capturasPaquetes.put(codigo, jSONArray);
                }else{
                    jSonArrayBuscar.add(jsonPaquete);
                }
            }            
        }
        
        List<InventarioCapturaDetalleTo> captura = new ArrayList<InventarioCapturaDetalleTo>();
        HashSet<Integer> paquetesDelConteo = paquetesRegistradosEnConteo(compania, inventarioDAO.flinventario, inventarioDAO.fase);
        
        for (Map.Entry<String,JSONArray> entrada : capturasPaquetes.entrySet()) {
            JSONArray jsonPaquetesAgrupados = entrada.getValue();
            double existencia = 0.0;
            InventarioCapturaDetalleTo inventarioCapturaDetalleTo = new InventarioCapturaDetalleTo();
            inventarioCapturaDetalleTo.fldcapturainventario = null;
            inventarioCapturaDetalleTo.flcapturainventario = inventarioCapturaDAO.flcapturainventario;
            inventarioCapturaDetalleTo.flinventario = inventarioCapturaDAO.flinventario;
            inventarioCapturaDetalleTo.compania = inventarioCapturaDAO.compania;
            inventarioCapturaDetalleTo.status = Constantes.ESTADO_PENDIENTE;

            for (int indx=0; indx<jsonPaquetesAgrupados.size(); indx++) {
                JSONObject jsonPaquete2 = (JSONObject)jsonPaquetesAgrupados.get(indx);

                int idpaquete = Numero.getIntFromString(jsonPaquete2.get("idpaquete").toString());
                String codigo = (String)jsonPaquete2.get("codigo");
                String descripcion = ajustaDescripcion((String)jsonPaquete2.get("descripcion"), new boolean[1]);
                String ubicacion = (String)jsonPaquete2.get("ubicacion");
                
                inventarioCapturaDetalleTo.codigo = codigo;
                inventarioCapturaDetalleTo.descripcion = descripcion;
                inventarioCapturaDetalleTo.ubicacion = ubicacion;

                if (!paquetesDelConteo.add(idpaquete))
                    continue;

                LineaDAO lineaDAO = new LineaDAO(compania, ubicacion);
                if (!ds.exists(lineaDAO))
                    throw new WebException("No existe esta linea ["+lineaDAO+"]");

                PaqueteDAO paqueteDAO = new PaqueteDAO(idpaquete);
                if (!ds.exists(paqueteDAO))
                    throw new WebException("No existe este Paquete ["+paqueteDAO+"]");

                //if (paqueteDAO.almacen.compareTo(almacen)!=0)
                //    throw new WebException("Almacen de Paquete ["+paqueteDAO.almacen+"] distinto al Almacen ["+almacen+"]");
                if (paqueteDAO.codigo.compareTo(codigo)!=0)
                    throw new WebException("Codigo de Paquete ["+paqueteDAO.codigo+"] distinto al Codigo ["+codigo+"]");

                InventarioCapturaDetallePaqueteTo inventarioCapturaDetallePaqueteTo = new InventarioCapturaDetallePaqueteTo();
                inventarioCapturaDetallePaqueteTo.fldcapturainventariopaquete = null;
                inventarioCapturaDetallePaqueteTo.fldcapturainventario = null;
                inventarioCapturaDetallePaqueteTo.flcapturainventario = inventarioCapturaDAO.flcapturainventario;
                inventarioCapturaDetallePaqueteTo.flinventario = inventarioCapturaDAO.flinventario;
                inventarioCapturaDetallePaqueteTo.compania = inventarioCapturaDAO.compania;
                inventarioCapturaDetallePaqueteTo.status = Constantes.ESTADO_PENDIENTE;
                inventarioCapturaDetallePaqueteTo.codigo = codigo;
                inventarioCapturaDetallePaqueteTo.descripcion = descripcion;
                inventarioCapturaDetallePaqueteTo.ubicacion = ubicacion;
                inventarioCapturaDetallePaqueteTo.cantidad = 1;
                inventarioCapturaDetallePaqueteTo.idpaquete = idpaquete;
                inventarioCapturaDetalleTo.paquetes.add(inventarioCapturaDetallePaqueteTo);
                existencia = existencia+1;
            }
            inventarioCapturaDetalleTo.cantidad = existencia;
            captura.add(inventarioCapturaDetalleTo);
        }
        
        for(InventarioCapturaDetalleTo inventarioCapturaDetalleTo: captura){
            
            if(inventarioCapturaDetalleTo.paquetes.size()>0){
                InventarioCapturaDetalleDAO inventarioCapturaDetalleDAO = new InventarioCapturaDetalleDAO();
                inventarioCapturaDetalleDAO.fldcapturainventario = null;
                inventarioCapturaDetalleDAO.flcapturainventario = inventarioCapturaDetalleTo.flcapturainventario;
                inventarioCapturaDetalleDAO.flinventario = inventarioCapturaDetalleTo.flinventario;
                inventarioCapturaDetalleDAO.compania = inventarioCapturaDetalleTo.compania;
                inventarioCapturaDetalleDAO.status = inventarioCapturaDetalleTo.status;
                inventarioCapturaDetalleDAO.codigo = inventarioCapturaDetalleTo.codigo;
                inventarioCapturaDetalleDAO.descripcion = inventarioCapturaDetalleTo.descripcion;
                inventarioCapturaDetalleDAO.ubicacion = inventarioCapturaDetalleTo.ubicacion;
                inventarioCapturaDetalleDAO.cantidad = inventarioCapturaDetalleTo.cantidad;

                ds.insert(inventarioCapturaDetalleDAO);

                inventarioCapturaDetalleDAO.fldcapturainventario = (Integer)ds.aggregate(inventarioCapturaDetalleDAO, "MAX", "fldcapturainventario");

                for(InventarioCapturaDetallePaqueteTo inventarioCapturaDetallePaqueteTo: inventarioCapturaDetalleTo.paquetes){
                    InventarioCapturaDetallePaqueteDAO inventarioCapturaDetallePaqueteDAO = new InventarioCapturaDetallePaqueteDAO();
                    inventarioCapturaDetallePaqueteDAO.fldcapturainventariopaquete = null;
                    inventarioCapturaDetallePaqueteDAO.fldcapturainventario = inventarioCapturaDetalleDAO.fldcapturainventario;
                    inventarioCapturaDetallePaqueteDAO.flcapturainventario = inventarioCapturaDetallePaqueteTo.flcapturainventario;
                    inventarioCapturaDetallePaqueteDAO.flinventario = inventarioCapturaDetallePaqueteTo.flinventario;
                    inventarioCapturaDetallePaqueteDAO.compania = inventarioCapturaDetallePaqueteTo.compania;
                    inventarioCapturaDetallePaqueteDAO.status = inventarioCapturaDetallePaqueteTo.status;
                    inventarioCapturaDetallePaqueteDAO.codigo = inventarioCapturaDetallePaqueteTo.codigo;
                    inventarioCapturaDetallePaqueteDAO.descripcion = inventarioCapturaDetallePaqueteTo.descripcion;
                    inventarioCapturaDetallePaqueteDAO.ubicacion = inventarioCapturaDetallePaqueteTo.ubicacion;
                    inventarioCapturaDetallePaqueteDAO.cantidad = inventarioCapturaDetallePaqueteTo.cantidad;
                    inventarioCapturaDetallePaqueteDAO.idpaquete = inventarioCapturaDetallePaqueteTo.idpaquete;

                    ds.insert(inventarioCapturaDetallePaqueteDAO);
                }
            }
            
        }

        //
        // Termina la Captura de Inventario
        //
        terminaInventarioCaptura(inventarioCapturaDAO, usuario);

        //
        //
        //
        response.msg = "OK";
        response.fecha = new Date();

        return response;
    }
    
    private void terminaInventarioCaptura(InventarioCapturaDAO inventarioCapturaDAO, String usuario) throws Exception {
        InventarioDAO inventarioDAO = new InventarioDAO(inventarioCapturaDAO.compania, inventarioCapturaDAO.flinventario);
        if (!ds.exists(inventarioDAO))
            throw new WebException("No existe este Inventario "+inventarioDAO+".");

        if (inventarioDAO.fase==null)
            throw new WebException("No se a realizado la Carga del Inventario ["+inventarioDAO.status+"].");
        if (!(inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_1ERCONTEO)==0
                ||inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_2DOCONTEO)==0
                ||inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_3ERCONTEO)==0))
            throw new WebException("La fase del Inventario es incorrecta ["+inventarioDAO.fase+"].");

        ArrayList<InventarioCapturaDetalleDAO> detalles = ds.select(new InventarioCapturaDetalleDAO(),
                inventarioCapturaDAO.getWhere()+" AND status = '"+Constantes.ESTADO_PENDIENTE+"'");

        for(InventarioCapturaDetalleDAO inventarioCapturaDetalleDAO : detalles) {
            //
            // Busca el Conteo de Inventario
            //
            InventarioConteoDAO inventarioConteoDAO = (InventarioConteoDAO)ds.first(new InventarioConteoDAO(),
                    "flinventario = "+inventarioCapturaDetalleDAO.flinventario
                            +" AND compania = '"+inventarioCapturaDetalleDAO.compania
                            //+"' AND almacen = '"+inventarioCapturaDetalleDAO.almacen
                            +"' AND codigo = '"+inventarioCapturaDetalleDAO.codigo+"'");
            if (inventarioConteoDAO!=null) {
                String ubicacion = inventarioCapturaDetalleDAO.ubicacion==null ? "" : inventarioCapturaDetalleDAO.ubicacion;
                String ubicacionSql = ubicacion.replace("'", "''");
                InventarioConteoUbicacionDAO inventarioConteoUbicacionDAO = (InventarioConteoUbicacionDAO)ds.first(new InventarioConteoUbicacionDAO(),
                        "compania = '"+inventarioCapturaDetalleDAO.compania+"' AND flinventario = "
                                +inventarioCapturaDetalleDAO.flinventario+" AND codigo = '"+inventarioCapturaDetalleDAO.codigo+"' "
                                +"AND ubicacion = '"+ubicacionSql+"'");
                if (inventarioConteoUbicacionDAO==null) {
                    inventarioConteoUbicacionDAO = new InventarioConteoUbicacionDAO();
                    Reflector.copyAllFields(inventarioConteoDAO, inventarioConteoUbicacionDAO);
                    inventarioConteoUbicacionDAO.ubicacion = ubicacion;
                    inventarioConteoUbicacionDAO.existencia1 = 0;
                    inventarioConteoUbicacionDAO.existencia2 = 0;
                    inventarioConteoUbicacionDAO.existencia3 = 0;
                    inventarioConteoUbicacionDAO.existenciac = 0;
                    ds.insert(inventarioConteoUbicacionDAO);
                    inventarioConteoUbicacionDAO.flduinventario = (Integer)ds.aggregate(inventarioConteoUbicacionDAO, "MAX", "flduinventario");
                }

                //
                // El 1er Conteo Acumula
                //
                if (inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_1ERCONTEO)==0) {
                    inventarioConteoDAO.existencia1 += inventarioCapturaDetalleDAO.cantidad;
                    inventarioConteoDAO.existenciac = inventarioConteoDAO.existencia1;
                    ds.update(inventarioConteoDAO, new String[] {"existencia1", "existenciac"});

                    inventarioConteoUbicacionDAO.existencia1 += inventarioCapturaDetalleDAO.cantidad;
                    inventarioConteoUbicacionDAO.existenciac = inventarioConteoUbicacionDAO.existencia1;
                    ds.update(inventarioConteoUbicacionDAO, new String[] {"existencia1", "existenciac"});
                }
                //
                // El 2do Conteo Acumula
                //
                else if (inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_2DOCONTEO)==0) {
                    inventarioConteoDAO.existencia2 += inventarioCapturaDetalleDAO.cantidad;
                    inventarioConteoDAO.existenciac = inventarioConteoDAO.existencia2;
                    ds.update(inventarioConteoDAO, new String[] {"existencia2", "existenciac"});

                    inventarioConteoUbicacionDAO.existencia2 += inventarioCapturaDetalleDAO.cantidad;
                    inventarioConteoUbicacionDAO.existenciac = inventarioConteoUbicacionDAO.existencia2;
                    ds.update(inventarioConteoUbicacionDAO, new String[] {"existencia2", "existenciac"});
                }
                //
                // El 3er Conteo Acumula
                //
                else if (inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_3ERCONTEO)==0) {
                    inventarioConteoDAO.existencia3 += inventarioCapturaDetalleDAO.cantidad;
                    inventarioConteoDAO.existenciac = inventarioConteoDAO.existencia3;
                    ds.update(inventarioConteoDAO, new String[] {"existencia3", "existenciac"});

                    inventarioConteoUbicacionDAO.existencia3 += inventarioCapturaDetalleDAO.cantidad;
                    inventarioConteoUbicacionDAO.existenciac = inventarioConteoUbicacionDAO.existencia3;
                    ds.update(inventarioConteoUbicacionDAO, new String[] {"existencia3", "existenciac"});
                }
            }

            //
            //
            //
            inventarioCapturaDetalleDAO.status = Constantes.ESTADO_TERMINADO;

            ds.update(inventarioCapturaDetalleDAO, new String[] {"status"});
            terminaPaquetesDetalle(inventarioCapturaDetalleDAO);

        }

        inventarioCapturaDAO.status = Constantes.ESTADO_TERMINADO;
        inventarioCapturaDAO.femodificacion = new Date();
        inventarioCapturaDAO.fetermino = new Date();
        inventarioCapturaDAO.usuario = usuario;

        ds.update(inventarioCapturaDAO, new String[] {"status", "femodificacion", "fetermino", "usuario"});
    }
    
    private HashSet<Integer> paquetesRegistradosEnConteo(String compania, int flinventario, String fase) throws Exception {
        HashSet<Integer> ids = new HashSet<Integer>();
        if (fase==null || fase.isEmpty())
            return ids;

        String companiaSql = compania.replace("'", "''");
        String faseSql = fase.replace("'", "''");
        ArrayList<InventarioCapturaDAO> capturas = ds.select(new InventarioCapturaDAO(),
                "compania = '"+companiaSql+"' AND flinventario = "+flinventario
                        +" AND fase = '"+faseSql+"'"
                        +" AND status NOT IN ('"+Constantes.ESTADO_CANCELADO+"','"+Constantes.ESTADO_BORRADO+"')");
        if (capturas==null || capturas.isEmpty())
            return ids;

        StringBuilder folios = new StringBuilder();
        for (InventarioCapturaDAO captura : capturas) {
            if (folios.length()>0)
                folios.append(",");
            folios.append(captura.flcapturainventario);
        }

        ArrayList<InventarioCapturaDetallePaqueteDAO> paquetes = ds.select(new InventarioCapturaDetallePaqueteDAO(),
                "compania = '"+companiaSql+"' AND flinventario = "+flinventario
                        +" AND flcapturainventario IN ("+folios+")"
                        +" AND status NOT IN ('"+Constantes.ESTADO_CANCELADO+"','"+Constantes.ESTADO_BORRADO+"')");
        if (paquetes==null)
            return ids;
        for (InventarioCapturaDetallePaqueteDAO paquete : paquetes) {
            if (paquete.idpaquete!=null)
                ids.add(paquete.idpaquete);
        }
        return ids;
    }

    private void terminaPaquetesDetalle(InventarioCapturaDetalleDAO inventarioCapturaDetalleDAO) throws Exception {
        if (inventarioCapturaDetalleDAO.fldcapturainventario==null)
            return;

        String codigoDetalle = inventarioCapturaDetalleDAO.codigo==null ? "" : inventarioCapturaDetalleDAO.codigo;
        ArrayList<InventarioCapturaDetallePaqueteDAO> paquetes = ds.select(new InventarioCapturaDetallePaqueteDAO(),
                "compania = '"+inventarioCapturaDetalleDAO.compania+"'"
                        +" AND flcapturainventario = "+inventarioCapturaDetalleDAO.flcapturainventario
                        +" AND fldcapturainventario = "+inventarioCapturaDetalleDAO.fldcapturainventario);

        for (InventarioCapturaDetallePaqueteDAO paquete : paquetes) {
            String codigoPaquete = paquete.codigo==null ? "" : paquete.codigo;
            if (!codigoPaquete.equals(codigoDetalle))
                throw new WebException("El codigo del paquete ["+codigoPaquete+"] no corresponde al codigo del detalle ["+codigoDetalle+"].");

            paquete.status = Constantes.ESTADO_TERMINADO;
            ds.update(paquete, new String[] {"status"});
        }
    }

    private String textoJson(JSONObject json, String campo) {
        if (json==null || json.get(campo)==null)
            return "";
        return json.get(campo).toString();
    }

    public InventarioDAO buscaInventario(DatabaseServices ds, String compania) throws Exception {
        ArrayList<InventarioDAO> array = ds.select(new InventarioDAO(),
                "compania = '"+compania+"' AND status = '"+Constantes.ESTADO_PENDIENTE+"'", "flinventario DESC");
        if (array.isEmpty())
            return null;
        if (array.size()>1)
            throw new WebException("Existe mas de un Inventario PE de la Compania ["+compania+"].");

        return (InventarioDAO)array.get(0);
    }

    public InventarioDAO creaInventario(DatabaseServices ds, String compania, String descripcion) throws Exception {
        ArrayList<InventarioDAO> array = ds.select(new InventarioDAO(),
                "compania = '"+compania+"' AND status = '"+Constantes.ESTADO_PENDIENTE+"'", "flinventario DESC");
        if (!array.isEmpty())
            throw new WebException("Ya existe un Inventario [PE] en esta Compania.");

        int folio = GenericDAO.obtenerSiguienteFolio(ds, compania, Constantes.FOLIO_INVENTARIO);

        InventarioDAO inventarioDAO = new InventarioDAO();
        inventarioDAO.compania = compania;
        inventarioDAO.flinventario = folio;
        inventarioDAO.descripcion = descripcion;
        inventarioDAO.feinicio = new Date();
        inventarioDAO.fetermino = null;
        inventarioDAO.status = Constantes.ESTADO_PENDIENTE;
        inventarioDAO.fase = null;
        inventarioDAO.fefase = null;
        inventarioDAO.feprimerconteo = null;
        inventarioDAO.fesegundoconteo = null;
        inventarioDAO.fetercerconteo = null;

        ds.insert(inventarioDAO);

        return inventarioDAO;
    }

    public void cargaInventario(DatabaseServices ds, InventarioDAO inventarioDAO, String almacen, String productos) throws Exception {
        // Valido el estado del inventario
        if (!(inventarioDAO.fase==null||inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_CARGAINICIAL)==0))
            throw new WebException("Solo se puede hacer la carga del Inventario en la fase inicial o con el estado "+Constantes.ESTADO_INVENTARIO_CARGAINICIAL+".");

        // Actualizo el Catalogo de Productos
        CompaniaDAO companiaDAO = new CompaniaDAO();
        companiaDAO.compania = inventarioDAO.compania;
        if (!ds.exists(companiaDAO))
            throw new WebException("No existe esta compania "+companiaDAO+".");

        StringBuilder sql = new StringBuilder();
        //sql.append("SELECT p.CVE_ART, p.DESCR, p.UNI_MED, p.ULT_COSTO, p.CTRL_ALM, p.EXIST ")
        //    .append("FROM INVE").append(catalogos).append(" p ");
        sql.append("SELECT p.codigo AS CVE_ART,  p.descripcion AS DESCR, p.unidadmedida AS UNI_MED, p.ultimocosto AS ULT_COSTO, p.clavelinea AS CTRL_ALM, p.existencia AS EXIST ")
            .append("FROM producto ").append(" p ")
            .append("WHERE p.status = 'A' AND p.compania = '").append(companiaDAO.compania).append("' ");
        if (!productos.isBlank()) {
            sql.append("AND p.codigo IN (");
            String[] tokensl = productos.split(",");
            for(String token : tokensl) {
                if(token.isEmpty())
                    continue;
                sql.append("'").append(token).append("',");
            }
            if (tokensl.length>0)
                sql.deleteCharAt(sql.length() - 1);
            sql.append(") ");
        }
        log.debug(sql.toString());

        ArrayList<DatabaseRecordEntity> array;

        //
        try {
            array = ds.collection(sql.toString());
        } catch(Exception e) {
            throw e;
        } finally {
            
        }

        log.debug("Son ["+array.size()+"] registros de Inventario");

        persisteCargaInventario(ds, inventarioDAO, array);
    }

    public int cargaProductosInventario(DatabaseServices ds, InventarioDAO inventarioDAO, boolean soloExistencia) throws Exception {
        if (!(inventarioDAO.fase==null||inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_CARGAINICIAL)==0))
            throw new WebException("Solo se puede hacer la carga del Inventario en la fase inicial o con el estado "+Constantes.ESTADO_INVENTARIO_CARGAINICIAL+".");

        CompaniaDAO companiaDAO = new CompaniaDAO();
        companiaDAO.compania = inventarioDAO.compania;
        if (!ds.exists(companiaDAO))
            throw new WebException("No existe esta compania "+companiaDAO+".");

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.codigo AS CVE_ART, p.descripcion AS DESCR, p.unidadmedida AS UNI_MED, p.ultimocosto AS ULT_COSTO, p.clavelinea AS CTRL_ALM, p.existencia AS EXIST ")
            .append("FROM producto p ")
            .append("WHERE p.status = 'A' AND p.clasificacion = 'V' AND p.compania = '").append(companiaDAO.compania).append("' ");
        if (soloExistencia)
            sql.append("AND IFNULL(p.existencia, 0) > 0 ");
        log.debug(sql.toString());

        ArrayList<DatabaseRecordEntity> array = ds.collection(sql.toString());
        log.debug("Son ["+array.size()+"] productos para el detalle del inventario");

        return persisteCargaInventario(ds, inventarioDAO, array);
    }

    public int cargaProductosLineaInventario(DatabaseServices ds, InventarioDAO inventarioDAO, String linea, boolean soloExistencia) throws Exception {
        if (linea==null || linea.isBlank())
            throw new WebException("Debe seleccionar una linea.");

        if (!(inventarioDAO.fase==null||inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_CARGAINICIAL)==0))
            throw new WebException("Solo se puede hacer la carga del Inventario en la fase inicial o con el estado "+Constantes.ESTADO_INVENTARIO_CARGAINICIAL+".");

        CompaniaDAO companiaDAO = new CompaniaDAO();
        companiaDAO.compania = inventarioDAO.compania;
        if (!ds.exists(companiaDAO))
            throw new WebException("No existe esta compania "+companiaDAO+".");

        String lineaSql = linea.trim().replace("'", "''");

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.codigo AS CVE_ART, p.descripcion AS DESCR, p.unidadmedida AS UNI_MED, p.ultimocosto AS ULT_COSTO, p.clavelinea AS CTRL_ALM, p.existencia AS EXIST ")
            .append("FROM producto p ")
            .append("WHERE p.status = 'A' AND p.clavelinea = '").append(lineaSql).append("' AND p.compania = '").append(companiaDAO.compania).append("' ");
        if (soloExistencia)
            sql.append("AND IFNULL(p.existencia, 0) > 0 ");
        log.debug(sql.toString());

        ArrayList<DatabaseRecordEntity> array = ds.collection(sql.toString());
        if (array==null)
            array = new ArrayList<DatabaseRecordEntity>();
        log.debug("Son ["+array.size()+"] productos de la linea ["+linea.trim()+"] para el detalle del inventario");

        return persisteCargaInventario(ds, inventarioDAO, array);
    }

    private int persisteCargaInventario(DatabaseServices ds, InventarioDAO inventarioDAO, ArrayList<DatabaseRecordEntity> array) throws Exception {
        StringUtilities stringUtilities = new StringUtilities();
        int agregados = 0;
        avisoCarga = "";
        ArrayList<String> ajustados = new ArrayList<String>();

        for(DatabaseRecordEntity record : array) {
            String codigo = stringUtilities.ifNullString(record.getString("CVE_ART"));

            boolean nuevo = false;
            InventarioDetalleDAO inventarioDetalleDAO = (InventarioDetalleDAO)ds.first(new InventarioDetalleDAO(),
                    "compania = '"+inventarioDAO.compania+"' AND flinventario = "+inventarioDAO.flinventario+" AND codigo = '"+codigo+"'");
            if (inventarioDetalleDAO==null) {
                nuevo = true;
                inventarioDetalleDAO = new InventarioDetalleDAO();
                inventarioDetalleDAO.fldinventario = null;
            }

            inventarioDetalleDAO.compania = inventarioDAO.compania;
            inventarioDetalleDAO.flinventario = inventarioDAO.flinventario;
            inventarioDetalleDAO.codigo = codigo;
            String descripcion = stringUtilities.ifNullString(record.getString("DESCR"));
            boolean[] ajustada = new boolean[1];
            inventarioDetalleDAO.descripcion = ajustaDescripcion(descripcion, ajustada);
            if (ajustada[0])
                ajustados.add(codigo);
            inventarioDetalleDAO.unidadmedida = stringUtilities.ifNullString(record.getString("UNI_MED"));
            inventarioDetalleDAO.existencia = stringUtilities.ifNullDouble(record.get("EXIST"));
            inventarioDetalleDAO.costo = stringUtilities.ifNullDouble(record.get("ULT_COSTO"));
            inventarioDetalleDAO.ubicacion = stringUtilities.ifNullString(record.getString("CTRL_ALM"));

            try {
                if (nuevo) {
                    ds.insert(inventarioDetalleDAO);
                    agregados++;
                } else
                    ds.update(inventarioDetalleDAO);
            } catch(Exception ex) {
                if (!esDatoInvalido(ex))
                    throw ex;
                inventarioDetalleDAO.descripcion = descripcionSegura(inventarioDetalleDAO.descripcion);
                if (!ajustados.contains(codigo))
                    ajustados.add(codigo);
                try {
                    if (nuevo) {
                        ds.insert(inventarioDetalleDAO);
                        agregados++;
                    } else
                        ds.update(inventarioDetalleDAO);
                } catch(Exception ex2) {
                    log.error("No se cargo el producto ["+codigo+"]", ex2);
                }
            }
        }

        avisoCarga = mensajeDescripciones(ajustados);

        // Parsea las ubicaciones de este Inventario
        ds.delete(new InventarioUbicacionDAO(), inventarioDAO.getWhere());

        InventarioUbicacionDAO inventarioUbicacionDAO = new InventarioUbicacionDAO();
        inventarioUbicacionDAO.compania = inventarioDAO.compania;
        inventarioUbicacionDAO.flinventario = inventarioDAO.flinventario;

        array = ds.collection("SELECT DISTINCT REPLACE(ubicacion, ',', ' ') AS ubicacion FROM InventarioDetalle WHERE "+inventarioDAO.getWhere());
        for(DatabaseRecordEntity record : array) {
            String ubicacionid = record.getString("ubicacion");
            if (ubicacionid==null)
                continue;
            String[] tokens = ubicacionid.split("\\s+");
            for(String ubicacion : tokens) {
                inventarioUbicacionDAO.ubicacion = ubicacion;
                if (!ds.exists(inventarioUbicacionDAO))
                    ds.insert(inventarioUbicacionDAO);
            }
        }

        // Borra la Ubicacion con ASCII(ubicacion) = 0
        ds.delete(new InventarioUbicacionDAO(), inventarioDAO.getWhere()+" AND ASCII(ubicacion) = 0");

        // Cambia el status del inventario
        inventarioDAO.fase = Constantes.ESTADO_INVENTARIO_CARGAINICIAL;
        inventarioDAO.fefase = new Date();

        ds.update(inventarioDAO, new String[]{"fase", "fefase"});

        return agregados;
    }

    private String ajustaDescripcion(String descripcion, boolean[] ajustada) {
        if (descripcion==null)
            descripcion = "";
        StringBuilder sb = new StringBuilder(descripcion.length());
        boolean cambio = false;
        for (int i=0; i<descripcion.length(); i++) {
            char c = descripcion.charAt(i);
            if (c=='\u0091' || c=='\u0092' || c=='\u2018' || c=='\u2019' || c=='\u201A' || c=='\u2032') {
                sb.append('\'');
                cambio = true;
                continue;
            }
            if (c=='\u0093' || c=='\u0094' || c=='\u201C' || c=='\u201D' || c=='\u201E') {
                sb.append('"');
                cambio = true;
                continue;
            }
            if (c=='\u0096' || c=='\u0097' || c=='\u2013' || c=='\u2014') {
                sb.append('-');
                cambio = true;
                continue;
            }
            if (c=='\t' || c=='\n' || c=='\r' || c=='\u0085' || c=='\u00A0') {
                sb.append(' ');
                cambio = true;
                continue;
            }
            if (c<32 || (c>=127 && c<160) || c>255) {
                cambio = true;
                continue;
            }
            sb.append(c);
        }
        String limpia = sb.toString().trim();
        if (limpia.length()>LONGITUD_DESCRIPCION)
            limpia = limpia.substring(0, LONGITUD_DESCRIPCION);
        ajustada[0] = cambio;
        return limpia;
    }

    private String descripcionSegura(String descripcion) {
        if (descripcion==null)
            return "";
        StringBuilder sb = new StringBuilder(descripcion.length());
        for (int i=0; i<descripcion.length(); i++) {
            char c = descripcion.charAt(i);
            if ((c>=32 && c<=126) || (c>=160 && c<=255))
                sb.append(c);
            else if (c=='\'' || c=='"' || c=='-')
                sb.append(c);
            else
                sb.append(' ');
        }
        String limpia = sb.toString().trim();
        if (limpia.length()>LONGITUD_DESCRIPCION)
            limpia = limpia.substring(0, LONGITUD_DESCRIPCION);
        return limpia;
    }

    private boolean esDatoInvalido(Throwable error) {
        Throwable actual = error;
        while (actual!=null) {
            String mensaje = actual.getMessage();
            if (mensaje!=null && (mensaje.indexOf("Incorrect string value")>=0
                    || mensaje.indexOf("Data truncation")>=0
                    || mensaje.indexOf("MysqlDataTruncation")>=0))
                return true;
            actual = actual.getCause();
        }
        return false;
    }

    private String mensajeDescripciones(ArrayList<String> ajustados) {
        if (ajustados==null || ajustados.isEmpty())
            return "";
        StringBuilder msg = new StringBuilder();
        msg.append("Se ajusto la descripcion de ").append(ajustados.size())
                .append(" producto(s) por caracteres que la base no acepta: ");
        int limite = Math.min(ajustados.size(), 40);
        for (int i=0; i<limite; i++) {
            if (i>0)
                msg.append(", ");
            msg.append(ajustados.get(i));
        }
        if (ajustados.size()>limite)
            msg.append(" y ").append(ajustados.size()-limite).append(" mas");
        msg.append(".");
        return msg.toString();
    }

    public void activaPrimerConteo(DatabaseServices ds, InventarioDAO inventarioDAO) throws Exception {
        // Valido el estado del inventario
        if (inventarioDAO.fase==null)
            throw new WebException("No se ha realizado la Carga del Inventario ["+Constantes.ESTADO_INVENTARIO_CARGAINICIAL+"].");
        if (!(inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_CARGAINICIAL)==0))
            throw new WebException("Solo se puede hacer el Primer Conteo del Inventario con el estado ["+Constantes.ESTADO_INVENTARIO_CARGAINICIAL+"].");

        // Paso el 1er conteo
        ds.update("DELETE FROM InventarioConteo WHERE "+inventarioDAO.getWhere());
        ds.update("INSERT INTO InventarioConteo "
               +"SELECT fldinventario, compania, flinventario, codigo, descripcion, costo, existencia, 0, 0, 0, 0, 'PE', '' "
               +"FROM InventarioDetalle WHERE compania = '"+inventarioDAO.compania+"' AND flinventario = "+inventarioDAO.flinventario);

        // Cambia el status del inventario
        inventarioDAO.fase = Constantes.ESTADO_INVENTARIO_1ERCONTEO;
        inventarioDAO.fefase = new Date();
        inventarioDAO.feprimerconteo = new Date();

        ds.update(inventarioDAO, new String[]{"fase", "fefase", "feprimerconteo"});
    }

    public void activaSegundoConteo(DatabaseServices ds, InventarioDAO inventarioDAO) throws Exception {
        // Valido el estado del inventario
        if (inventarioDAO.fase==null)
            throw new WebException("No se ha realizado la Carga del Inventario ["+Constantes.ESTADO_INVENTARIO_CARGAINICIAL+"].");
        if (!(inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_1ERCONTEO)==0))
            throw new WebException("Solo se puede hacer el 2do Conteo del Inventario con el estado ["+Constantes.ESTADO_INVENTARIO_1ERCONTEO+"].");

        int count = ds.count(new InventarioCapturaDAO(), inventarioDAO.getWhere()+" AND status = '"+Constantes.ESTADO_PENDIENTE+"'");
        if (count>0)
            throw new WebException("Existe(n) ("+count+") Conteo(s) de Inventario ["+Constantes.ESTADO_PENDIENTE+"].");
        count = ds.count(new InventarioConteoDAO(), inventarioDAO.getWhere()+" AND status = 'AN'");
        if (count>0)
            throw new WebException("Existe(n) ("+count+") Conteo(s) de Inventario [AN] en Analisis de Diferencias.");

        // Paso el 2do conteo
        ds.update("UPDATE InventarioConteo SET existencia2 = existencia1, existenciac = existencia1 WHERE "+inventarioDAO.getWhere());
        ds.update("UPDATE InventarioConteoUbicacion SET existencia2 = existencia1, existenciac = existencia1 WHERE "+inventarioDAO.getWhere());

        // Cambia el status del inventario
        inventarioDAO.fase = Constantes.ESTADO_INVENTARIO_2DOCONTEO;
        inventarioDAO.fefase = new Date();
        inventarioDAO.fesegundoconteo = new Date();

        ds.update(inventarioDAO, new String[]{"fase", "fefase", "fesegundoconteo"});
    }

    public void activaTercerConteo(DatabaseServices ds, InventarioDAO inventarioDAO) throws Exception {
        // Valido el estado del inventario
        if (inventarioDAO.fase==null)
            throw new WebException("No se ha realizado la Carga del Inventario ["+Constantes.ESTADO_INVENTARIO_CARGAINICIAL+"].");
        if (!(inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_2DOCONTEO)==0))
            throw new WebException("Solo se puede hacer el 3er Conteo del Inventario con el estado ["+Constantes.ESTADO_INVENTARIO_2DOCONTEO+"].");

        int count = ds.count(new InventarioCapturaDAO(), inventarioDAO.getWhere()+" AND status = '"+Constantes.ESTADO_PENDIENTE+"'");
        if (count>0)
            throw new WebException("Existe(n) ("+count+") Conteo(s) de Inventario ["+Constantes.ESTADO_PENDIENTE+"].");
        count = ds.count(new InventarioConteoDAO(), inventarioDAO.getWhere()+" AND status = 'AN'");
        if (count>0)
            throw new WebException("Existe(n) ("+count+") Conteo(s) de Inventario [AN] en Analisis de Diferencias.");

        // Paso el 3er conteo
        // ds.update("UPDATE InventarioConteo SET existencia3 = existencia2, existenciac = existencia2 WHERE "+inventarioDAO.getWhere());
        // ds.update("UPDATE InventarioConteoUbicacion SET existencia3 = existencia2, existenciac = existencia2 WHERE "+inventarioDAO.getWhere());

        // Cambia el status del inventario
        inventarioDAO.fase = Constantes.ESTADO_INVENTARIO_3ERCONTEO;
        inventarioDAO.fefase = new Date();
        inventarioDAO.fetercerconteo = new Date();

        ds.update(inventarioDAO, new String[]{"fase", "fefase", "fetercerconteo"});
    }

    public void afectaInventario(DatabaseServices ds, InventarioDAO inventarioDAO, String usuario) throws Exception {
        // Valido el estado del inventario
        if (inventarioDAO.fase==null)
            throw new WebException("No se ha realizado la Carga del Inventario ["+Constantes.ESTADO_INVENTARIO_CARGAINICIAL+"].");
        if (inventarioDAO.fase.equals(Constantes.ESTADO_INVENTARIO_1ERCONTEO))
            throw new WebException("Solo se puede Finalizar el Inventario con el estado ["+Constantes.ESTADO_INVENTARIO_2DOCONTEO+"] o ["+Constantes.ESTADO_INVENTARIO_3ERCONTEO+"].");

        ArrayList array = ds.select(new InventarioConteoDAO(), inventarioDAO.getWhere());
        log.debug("Son ["+array.size()+"] registros de Inventario");
        
        if(inventarioDAO.fase.equals(Constantes.ESTADO_INVENTARIO_2DOCONTEO)){
            log.debug("Si es segundo conteo pasa la existencia al tercer conteo");
            
            // Paso el 3er conteo
            ds.update("UPDATE InventarioConteo SET existencia3 = existencia2, existenciac = existencia2 WHERE "+inventarioDAO.getWhere());
            ds.update("UPDATE InventarioConteoUbicacion SET existencia3 = existencia2 WHERE "+inventarioDAO.getWhere());
        }

        boolean acumula = false; //inventarioDAO.clacumula.compareTo("1")==0;

        double mntotal = 0.0;
        for (Object object : array) {
            InventarioConteoDAO inventarioConteoDAO = (InventarioConteoDAO)object;

            ProductoDAO productoDAO = new ProductoDAO(inventarioConteoDAO.compania, inventarioConteoDAO.codigo);
            if (!ds.exists(productoDAO))
                throw new WebException("No existe este Producto ["+productoDAO+"].");
            
            /*    
            double existenciaInicial = productoDAO.existencia;
            productoDAO.existencia = acumula ?
                productoDAO.existencia + inventarioConteoDAO.existencia3 :
                inventarioConteoDAO.existencia3;
            double ajuste = productoDAO.existencia - existenciaInicial;

            productoDAO.feultmovimiento = new Date();

            ds.update(productoDAO, new String[] {"feultmovimiento", "existencia"});

            KardexProductoDAO kardexProductoDAO = new KardexProductoDAO();
            kardexProductoDAO.compania = productoDAO.compania;
            kardexProductoDAO.codigo = productoDAO.codigo;
            kardexProductoDAO.id = System.currentTimeMillis();
            kardexProductoDAO.tipomovimiento = "AJI";
            kardexProductoDAO.femovimiento = new Date();
            kardexProductoDAO.existencia = existenciaInicial;
            kardexProductoDAO.cantidad = ajuste;
            kardexProductoDAO.existenciafinal = inventarioConteoDAO.existencia3;
            kardexProductoDAO.referencia = String.valueOf(inventarioDAO.flinventario);
            kardexProductoDAO.usuario = usuario;

            ds.insert(kardexProductoDAO);

            double totalProducto = inventarioConteoDAO.existencia3 * productoDAO.costopromedio;

            if (ajuste > 0)
                mntotal += totalProducto;
            else
                mntotal -= totalProducto;
            */
        }

        mntotal = Numero.redondea(mntotal);

        // Cambia el status del inventario
        inventarioDAO.fase = Constantes.ESTADO_INVENTARIO_AFECTADO;
        inventarioDAO.fefase = new Date();

        ds.update(inventarioDAO, new String[]{"fase", "fefase", "fetermino"});
    }

    public void finalizaInventario(DatabaseServices ds, InventarioDAO inventarioDAO, String usuario) throws Exception {
        // Valido el estado del inventario
        if (inventarioDAO.fase==null)
            throw new WebException("No se ha realizado la Carga del Inventario ["+Constantes.ESTADO_INVENTARIO_CARGAINICIAL+"].");
        if (!(inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_AFECTADO)==0))
            throw new WebException("Solo se puede Finalizar el Inventario con el estado ["+Constantes.ESTADO_INVENTARIO_AFECTADO+"].");

        // Cambia el status del inventario
        inventarioDAO.status = Constantes.ESTADO_FINALIZADO;
        inventarioDAO.fetermino = new Date();

        ds.update(inventarioDAO, new String[]{"status", "fetermino"});
    }
}
