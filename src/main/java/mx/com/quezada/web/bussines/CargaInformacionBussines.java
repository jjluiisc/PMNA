package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.F;
import com.atcloud.util.Fecha;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Date;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.entity.AjusteInventarioBitacoraDAO;
import mx.com.quezada.web.dao.entity.AjusteInventarioDAO;
import mx.com.quezada.web.dao.entity.AjusteInventarioDetalleDAO;
import mx.com.quezada.web.dao.entity.AlmacenDAO;
import mx.com.quezada.web.dao.entity.ClaveAlternaDAO;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.dao.entity.FolioDAO;
import mx.com.quezada.web.dao.entity.KardexProductoDAO;
import mx.com.quezada.web.dao.entity.MultialmacenDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.dao.entity.PromocionDAO;
import mx.com.quezada.web.dao.entity.UbicacionDAO;
import mx.com.quezada.web.to.CargaInformacionTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 *
 * @author joelbecerramiranda
 */
public class CargaInformacionBussines {
    static Logger log = Logger.getLogger(CargaInformacionBussines.class.getName());

    public CargaInformacionTO cargaUbicaciones(DatabaseServices ds, String compania, String usuario, byte[] data) throws Exception {
        CargaInformacionTO cargaInformacionTO = new CargaInformacionTO();

        CompaniaDAO companiaDAO = new CompaniaDAO(compania);
        if (!ds.exists(companiaDAO))
            throw new WebException("No existe esta Compania ["+compania+"].");

        ByteArrayInputStream bis = new ByteArrayInputStream(data);

        Workbook workBook = WorkbookFactory.create(bis);
        Sheet sheet = workBook.getSheetAt(0);

        int lastRowNum = sheet.getLastRowNum();
        Row row0 = sheet.getRow(0);

        for (int i=1; i<=lastRowNum; i++) {
            Row row = sheet.getRow(i);
            if (row==null)
                continue;

            cargaInformacionTO.registros ++;

            compania = getCellValue(row.getCell(0));
            if (compania==null) {
                cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] la Compania no tiene valor.");
                continue;
            }
            if (compania.endsWith(".0"))
                compania = String.valueOf((long)Double.parseDouble(compania));
            if (compania.compareTo(companiaDAO.compania)!=0) {
                cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] la Compania ["+compania+"] no es la misma ["+companiaDAO.compania+"].");
                continue;
            }

            try {
                String ubicacion = getCellValue(row.getCell(1));
                if (ubicacion==null||ubicacion.isEmpty()) {
                    cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] la Ubicacion no tiene valor.");
                    continue;
                }

                String descripcion = getCellValue(row.getCell(2));
                if (descripcion==null||descripcion.isEmpty()) {
                    descripcion = "";
                }

                UbicacionDAO ubicacionDAO = new UbicacionDAO(compania, ubicacion);
                boolean existe = ds.exists(ubicacionDAO);

                ubicacionDAO.descripcion = descripcion;

                log.debug(Reflector.toStringAllFields(ubicacionDAO));

                if (existe) {
                    cargaInformacionTO.registrosActualizados ++;
                    ds.update(ubicacionDAO);
                } else {
                    cargaInformacionTO.registrosNuevos ++;
                    ds.insert(ubicacionDAO);
                }

            } catch(Exception e) {
                log.error(e.getMessage(), e);
                cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] hay un error ["+e.getMessage()+"].");
            }
        }

        return cargaInformacionTO;
    }

    public CargaInformacionTO cargaPromociones(DatabaseServices ds, String compania, String usuario, byte[] data) throws Exception {
        CargaInformacionTO cargaInformacionTO = new CargaInformacionTO();

        CompaniaDAO companiaDAO = new CompaniaDAO(compania);
        if (!ds.exists(companiaDAO))
            throw new WebException("No existe esta Compania ["+compania+"].");

        /*
        HashMap<String, LineaDAO> lineas = new HashMap<>();
        HashMap<String, FamiliaDAO> familias = new HashMap<>();
        HashMap<String, UnidadMedidaDAO> unidadesmedida = new HashMap<>();
        HashMap<String, FabricanteDAO> fabricantes = new HashMap<>();
        HashMap<String, MarcaDAO> marcas = new HashMap<>();
        */

        ByteArrayInputStream bis = new ByteArrayInputStream(data);

        Workbook workBook = WorkbookFactory.create(bis);
        Sheet sheet = workBook.getSheetAt(0);

        int lastRowNum = sheet.getLastRowNum();
        Row row0 = sheet.getRow(0);

        for (int i=1; i<=lastRowNum; i++) {
            Row row = sheet.getRow(i);
            if (row==null)
                continue;

            cargaInformacionTO.registros ++;

            compania = getCellValue(row.getCell(0));
            if (compania==null) {
                cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] la Compania no tiene valor.");
                continue;
            }
            if (compania.endsWith(".0"))
                compania = String.valueOf((long)Double.parseDouble(compania));
            if (compania.compareTo(companiaDAO.compania)!=0) {
                cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] la Compania ["+compania+"] no es la misma ["+companiaDAO.compania+"].");
                continue;
            }

            try {
                String codigo = getCellValue(row.getCell(1));
                if (codigo==null||codigo.isEmpty()) {
                    cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] el Codigo no tiene valor.");
                    continue;
                }

                ProductoDAO productoDAO = new ProductoDAO();
                productoDAO.compania = companiaDAO.compania;
                productoDAO.codigo = codigo;

                if (!ds.exists(productoDAO)) {
                    ClaveAlternaDAO claveAlternaDAO = (ClaveAlternaDAO)ds.first(new ClaveAlternaDAO(), "compania = '"+companiaDAO.compania+"' AND clave = '"+codigo+"'");
                    if (claveAlternaDAO==null) {
                        cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] el Codigo ["+codigo+"] no existe.");
                        continue;
                    }
                    productoDAO = new ProductoDAO();
                    productoDAO.compania = claveAlternaDAO.compania;
                    productoDAO.codigo = claveAlternaDAO.codigo;
                    if (!ds.exists(productoDAO)) {
                        cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] el Codigo ["+codigo+"] no existe.");
                        continue;
                    }
                }

                ClienteDAO clienteDAO = null;

                String cliente = getCellValue(row.getCell(2));
                if (cliente==null||cliente.isEmpty()) {
                    cliente = null;
                } else {
                    cliente = Numero.getDoubleFromString(cliente)>0.0 ?
                        String.valueOf((long)Double.parseDouble(cliente)) : cliente;

                    if (cliente.matches("\\d+"))
                        cliente = F.f(cliente, 10, F.RJ);

                    clienteDAO = new ClienteDAO();
                    clienteDAO.compania = companiaDAO.compania;
                    clienteDAO.cliente = cliente;

                    if (!ds.exists(clienteDAO)) {
                        cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] el Cliente ["+cliente+"] no existe.");
                        continue;
                    }
                }

                String tipo = getCellValue(row.getCell(3));
                if (tipo==null||tipo.isEmpty()) {
                    cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] el Tipo no tiene valor.");
                    continue;
                }
                if (tipo.compareTo("P")!=0&&tipo.compareTo("D")!=0) {
                    cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] el Tipo no es P o D.");
                    continue;
                }

                String _feiniciovigencia = getCellValue(row.getCell(4));
                if (_feiniciovigencia==null||_feiniciovigencia.isEmpty()) {
                    cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] la Fecha de Inicio de Vigencia no tiene valor.");
                    continue;
                }

                Date feiniciovigencia = null;
                try {
                    feiniciovigencia = Fecha.getFecha(_feiniciovigencia);
                } catch(Exception e) {
                    cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] la Fecha de Inicio de Vigencia no tiene el formato correcto.");
                    continue;
                }

                Date fefinvigencia = null;
                String _fefinvigencia = getCellValue(row.getCell(5));
                if (_fefinvigencia==null||_fefinvigencia.isEmpty()) {
                    _fefinvigencia = null;
                } else {
                    try {
                        fefinvigencia = Fecha.getFecha(_fefinvigencia);
                    } catch(Exception e) {
                        cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] la Fecha de Fin de Vigencia no tiene el formato correcto.");
                        continue;
                    }
                }

                //
                // Precio
                //
                double precio = 0.0d;
                String _precio = getCellValue(row.getCell(6));
                if (tipo.compareTo("P")==0) {
                    if (_precio==null||_precio.isEmpty()) {
                        cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] el Precio no tiene valor.");
                        continue;
                    }
                    try {
                        precio = Double.parseDouble(_precio);
                    } catch(NumberFormatException nfe) {
                        cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] el Precio ["+_precio+"] no se puede interpretar como numerico.");
                        continue;
                    }
                }

                //
                // Precio
                //
                double prdescuento = 0.0d;
                String _prdescuento = getCellValue(row.getCell(7));
                if (tipo.compareTo("D")==0) {
                    if (_prdescuento==null||_prdescuento.isEmpty()) {
                        cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] el % de Descuento no tiene valor.");
                        continue;
                    }
                    try {
                        prdescuento = Double.parseDouble(_prdescuento);
                    } catch(NumberFormatException nfe) {
                        cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] el % de Descuento ["+_prdescuento+"] no se puede interpretar como numerico.");
                        continue;
                    }
                    if (prdescuento>1.0)
                        prdescuento = Numero.getBigDecimal2(prdescuento / 100.0, 8).doubleValue();
                }

                //
                //
                //
                boolean existe = false;

                String where = "compania = '"+compania+"' AND codigo = '"+codigo+"' AND tipo = '"+tipo+"'";
                if (cliente==null)
                    where += " AND cliente IS NULL";
                else
                    where += " AND cliente = '"+cliente+"'";

                PromocionDAO promocionDAO = (PromocionDAO)ds.first(new PromocionDAO(), where);
                if (promocionDAO==null) {
                    existe = false;
                    promocionDAO = new PromocionDAO();
                    promocionDAO.compania = compania;
                    promocionDAO.flpromocion = GenericDAO.obtenerSiguienteFolio(ds, compania, Constantes.FOLIO_PROMOCION);
                    promocionDAO.fecreacion = new Date();
                    promocionDAO.status = "PE";
                } else {
                    existe = true;
                }

                promocionDAO.femodificacion = new Date();
                promocionDAO.usuario = usuario;

                promocionDAO.codigo = productoDAO.codigo;
                promocionDAO.descripcion = productoDAO.descripcion;

                promocionDAO.feiniciovigencia = feiniciovigencia;
                promocionDAO.fefinvigencia = fefinvigencia;

                if (clienteDAO==null) {
                    promocionDAO.cliente = null;
                    promocionDAO.nombre = null;
                } else {
                    promocionDAO.cliente = clienteDAO.cliente;
                    promocionDAO.nombre = clienteDAO.nombre;
                }

                promocionDAO.tipo = tipo;
                promocionDAO.escala = 1.0d;

                promocionDAO.precio = Numero.redondea(precio);
                promocionDAO.prdescuento = Numero.getBigDecimal2(prdescuento, 8).doubleValue();

                log.debug(Reflector.toStringAllFields(promocionDAO));

                if (existe) {
                    cargaInformacionTO.registrosActualizados ++;
                    ds.update(promocionDAO);

                    if (fefinvigencia==null)
                        ds.updateNULL(promocionDAO, "fefinvigencia");
                    if (cliente==null) {
                        ds.updateNULL(promocionDAO, "cliente");
                        ds.updateNULL(promocionDAO, "nombre");
                    }

                } else {
                    cargaInformacionTO.registrosNuevos ++;
                    ds.insert(promocionDAO);
                }

            } catch(Exception e) {
                log.error(e.getMessage(), e);
                cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] hay un error ["+e.getMessage()+"].");
            }
        }

        return cargaInformacionTO;
    }

    public CargaInformacionTO cargaAjustes(DatabaseServices ds, String compania, String usuario, String tipo, byte[] data) throws Exception {
        CargaInformacionTO cargaInformacionTO = new CargaInformacionTO();
        
        int flajuste = 0;

        CompaniaDAO companiaDAO = new CompaniaDAO(compania);
        if (!ds.exists(companiaDAO))
            throw new WebException("No existe esta Compania ["+compania+"].");
        
        FolioDAO folioDAO = new FolioDAO();
        folioDAO.compania = compania;
        folioDAO.tipo = "flajuste";
        
        if (ds.exists(folioDAO)) {
            flajuste = folioDAO.folio + 1;
        } else {
            flajuste = 1;
            
            folioDAO.compania = compania;
            folioDAO.tipo = "flajuste";
            folioDAO.folio = 1;
            
            ds.insert(folioDAO);
        }
        
        AjusteInventarioDAO ajusteInventarioDAO = new AjusteInventarioDAO();
        ajusteInventarioDAO.compania = compania;
        ajusteInventarioDAO.idajuste = flajuste;
        ajusteInventarioDAO.tipo = tipo;
        ajusteInventarioDAO.status = "PE";
        ajusteInventarioDAO.usuario = usuario;
        ajusteInventarioDAO.fechaajuste = new Date();
        
        ds.insert(ajusteInventarioDAO);
        
        ByteArrayInputStream bis = new ByteArrayInputStream(data);

        Workbook workBook = WorkbookFactory.create(bis);
        Sheet sheet = workBook.getSheetAt(0);

        int lastRowNum = sheet.getLastRowNum();
        Row row0 = sheet.getRow(0);

        for (int i=1; i<=lastRowNum; i++) {
            Row row = sheet.getRow(i);
            if (row==null)
                continue;

            cargaInformacionTO.registros ++;

            compania = getCellValue(row.getCell(0));
            if (compania==null) {
                cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] la Compania no tiene valor.");
                continue;
            }
            if (compania.endsWith(".0"))
                compania = String.valueOf((long)Double.parseDouble(compania));
            if (compania.compareTo(companiaDAO.compania)!=0) {
                cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] la Compania ["+compania+"] no es la misma ["+companiaDAO.compania+"].");
                continue;
            }

            try {
                String almacen = getCellValue(row.getCell(1));
                if (almacen==null||almacen.isEmpty()) {
                    cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] el almacen no tiene valor.");
                    continue;
                }
                
                AlmacenDAO almacenDAO = new AlmacenDAO();
                almacenDAO.compania = compania;
                almacenDAO.almacen = Integer.parseInt(almacen);
                
                log.debug(Reflector.toStringAllFields(almacenDAO));
                
                if (!ds.exists(almacenDAO)) {
                    cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] el almacen no existe.");
                    continue;
                }

                String codigo = getCellValue(row.getCell(2));
                if (codigo==null||codigo.isEmpty()) {
                    cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] el codigo no tiene valor.");
                    continue;
                }
                
                ProductoDAO productoDAO = new ProductoDAO();
                productoDAO.compania = compania;
                productoDAO.codigo = codigo;

                log.debug(Reflector.toStringAllFields(productoDAO));

                if (!ds.exists(productoDAO)) {
                    cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] el codigo no existe.");
                    continue;
                }
                
                MultialmacenDAO multialmacenDAO = new MultialmacenDAO();
                multialmacenDAO.compania = compania;
                multialmacenDAO.codigo = productoDAO.codigo;
                multialmacenDAO.almacen = Integer.parseInt(almacen);
                
                if (!ds.exists(multialmacenDAO)) {
                    MultialmacenDAO multialmacenDAO1 = new MultialmacenDAO();
                    multialmacenDAO1.compania = compania;
                    multialmacenDAO1.codigo = productoDAO.codigo;
                    multialmacenDAO1.almacen = Integer.parseInt(almacen);
                    multialmacenDAO1.existencia = 0.0;
                    multialmacenDAO1.ubicacion = "Ajuste Inventario";
                    multialmacenDAO1.status = "A";
                    
                    ds.insert(multialmacenDAO1);
                }
                
                String cantidad = getCellValue(row.getCell(3));
                if (cantidad==null||cantidad.isEmpty()) {
                    cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] la cantidad no tiene valor.");
                    continue;
                }
                
                String motivo = getCellValue(row.getCell(4));
                if (motivo==null||motivo.isEmpty()) {
                    cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] el motivo no tiene valor.");
                    continue;
                }
                
                String ubicacion = getCellValue(row.getCell(5));
                
                MultialmacenDAO multialmacenDAOII = new MultialmacenDAO();
                multialmacenDAOII.compania = compania;
                multialmacenDAOII.codigo = productoDAO.codigo;
                multialmacenDAOII.almacen = Integer.parseInt(almacen);
                
                multialmacenDAOII.ubicacion = ubicacion;
                ds.update(multialmacenDAOII, new String[] {"ubicacion"});
                log.debug("Ubicacion a actualizar: "+ubicacion+"|"+productoDAO.codigo+"|"+almacen);
                
                String sql ="SELECT IFNULL(SUM(ma.existencia),0) AS existencia FROM multialmacen ma " +
                    "WHERE ma.compania = '"+compania+"' AND ma.codigo = '"+productoDAO.codigo+"'";

                double existenciatotal = 0.0d;
                ArrayList<DatabaseRecordEntity> multialmacenes = ds.collection(sql);
                for (DatabaseRecordEntity record : multialmacenes) {
                    existenciatotal = record.getDouble("existencia");
                }
                
                String sql2 ="SELECT IFNULL(SUM(ma.existencia),0) AS existencia FROM multialmacen ma " +
                    "WHERE ma.compania = '"+compania+"' AND ma.codigo = '"+productoDAO.codigo+"' AND almacen = "+ almacen +"";

                double existenciaalmacen = 0.0d;
                ArrayList<DatabaseRecordEntity> extalm = ds.collection(sql2);
                for (DatabaseRecordEntity record : extalm) {
                    existenciaalmacen = record.getDouble("existencia");
                }
                
                AjusteInventarioDetalleDAO ajusteInventarioDetalleDAO = new AjusteInventarioDetalleDAO();
                ajusteInventarioDetalleDAO.idajuste = flajuste;
                ajusteInventarioDetalleDAO.compania = compania;
                ajusteInventarioDetalleDAO.almacen = Integer.parseInt(almacen);
                ajusteInventarioDetalleDAO.codigo = productoDAO.codigo;
                ajusteInventarioDetalleDAO.descripcion = productoDAO.descripcion;
                ajusteInventarioDetalleDAO.motivoajuste = motivo;
                ajusteInventarioDetalleDAO.cantidad = Double.parseDouble(cantidad);
                ajusteInventarioDetalleDAO.existenciainicialalmacen = existenciaalmacen;
                ajusteInventarioDetalleDAO.existenciatotalinicial = productoDAO.existencia;
                ajusteInventarioDetalleDAO.existenciafinalalmacen = Double.parseDouble(cantidad);
                ajusteInventarioDetalleDAO.existenciatotalfinal = 0.0;
                
                ds.insert(ajusteInventarioDetalleDAO);
                
                multialmacenDAO.existencia = Double.parseDouble(cantidad);
                
                ds.update(multialmacenDAO, new String[] {"existencia"});
                
                String sql1 ="SELECT IFNULL(SUM(ma.existencia),0) AS existencia FROM multialmacen ma " +
                            "WHERE ma.compania = '"+compania+"' AND ma.codigo = '"+productoDAO.codigo+"'";

                double existenciatotalfinal = 0.0d;
                ArrayList<DatabaseRecordEntity> multialmacenes1 = ds.collection(sql1);
                for (DatabaseRecordEntity record : multialmacenes1) {
                    existenciatotalfinal = record.getDouble("existencia");
                }
                
                productoDAO.existencia = existenciatotalfinal;
                
                ds.update(productoDAO, new String[] {"existencia"});
                
                ajusteInventarioDetalleDAO.existenciatotalfinal = existenciatotalfinal;
                
                ds.update(ajusteInventarioDetalleDAO, new String[] {"existenciatotalfinal"});
                
                KardexProductoDAO kardexProductoDAO = new KardexProductoDAO();
                kardexProductoDAO.compania = productoDAO.compania;
                kardexProductoDAO.codigo = productoDAO.codigo;
                kardexProductoDAO.id = System.currentTimeMillis();
                kardexProductoDAO.tipomovimiento = "AJU";
                kardexProductoDAO.femovimiento = new Date();
                kardexProductoDAO.existencia = ajusteInventarioDetalleDAO.existenciatotalinicial;
                kardexProductoDAO.cantidad = Double.parseDouble(cantidad);
                kardexProductoDAO.existenciafinal = existenciatotalfinal;
                kardexProductoDAO.referencia = String.valueOf(flajuste);
                kardexProductoDAO.usuario = usuario;

                ds.insert(kardexProductoDAO);
                
                AjusteInventarioBitacoraDAO ajusteInventarioBitacoraDAO = new AjusteInventarioBitacoraDAO();
                ajusteInventarioBitacoraDAO.idajuste = flajuste;
                ajusteInventarioBitacoraDAO.compania = compania;
                ajusteInventarioBitacoraDAO.codigo = productoDAO.codigo;
                ajusteInventarioBitacoraDAO.usuario = usuario;
                ajusteInventarioBitacoraDAO.fechaajuste = new Date();
                
                ds.insert(ajusteInventarioBitacoraDAO);
                
                folioDAO.folio = flajuste;
                
                ds.update(folioDAO, new String[] {"folio"});
                
                cargaInformacionTO.registrosActualizados ++;
                
            } catch(Exception e) {
                log.error(e.getMessage(), e);
                cargaInformacionTO.agregaError("En el renglon ["+(row.getRowNum()+1)+"] hay un error ["+e.getMessage()+"].");
            }
        }
        
        ajusteInventarioDAO.status = "FI";
        
        ds.update(ajusteInventarioDAO, new String[] {"status"});

        return cargaInformacionTO;
    }
    
    private String getCellValue(Cell cell) {
        String value = null;
        if (cell==null)
            return value;
        switch (cell.getCellType()) {
            case Cell.CELL_TYPE_NUMERIC:
                value = String.valueOf(cell.getNumericCellValue());
                break;
            case Cell.CELL_TYPE_FORMULA:
                value = String.valueOf(cell.getCellFormula());
                break;
            case Cell.CELL_TYPE_STRING:
                value = String.valueOf(cell.getRichStringCellValue().getString());
                break;
            default:
                value = cell.toString();
                break;
        }
        log.debug("Cell ["+cell.getRowIndex()+","+cell.getColumnIndex()+"] ;"+value);
        return value.trim();
    }
}
