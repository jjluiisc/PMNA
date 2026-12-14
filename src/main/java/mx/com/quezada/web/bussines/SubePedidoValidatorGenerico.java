package mx.com.quezada.web.bussines;

import com.atcloud.util.F;
import com.atcloud.util.Numero;
import com.atcloud.web.WebException;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import mx.com.quezada.web.bussines.entity.ClasePedido;
import mx.com.quezada.web.bussines.entity.InconsistenciaTipo;
import mx.com.quezada.web.bussines.entity.SubePedidoCifras;
import mx.com.quezada.web.bussines.entity.SubePedidoInconsistencia;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.entity.ClaveAlternaDAO;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.ListaPrecioDAO;
import mx.com.quezada.web.dao.entity.PrePedidoDAO;
import mx.com.quezada.web.dao.entity.PrePedidoDetalleDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.dao.entity.SubePedidoDAO;
import mx.com.quezada.web.to.PromocionTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 *
 * @author joelbecerram
 */
public class SubePedidoValidatorGenerico extends SubePedidoValidator {
    static Logger log = Logger.getLogger(SubePedidoValidatorGenerico.class);

    @Override
    public void validate(SubePedidoDAO subePedidoDAO) throws Exception {
        cifras = new SubePedidoCifras();
        inconsistencias = new ArrayList<>();

        ClasePedido clasePedido = ClasePedido.Generico;
        HashMap<String, ClaveAlternaDAO> claves = getClavesAlternas(subePedidoDAO.compania);
        HashMap<String, ProductoDAO> productos = getProductos(subePedidoDAO.compania);
        HashMap<String, ListaPrecioDAO> precios = new HashMap<>();

        try (ByteArrayInputStream bis = new ByteArrayInputStream(subePedidoDAO.datos)) {
            Workbook workBook = WorkbookFactory.create(bis);
            Sheet sheet = workBook.getSheetAt(0);

            String a1 = getCellValue(sheet, 0, 0);
            String b1 = getCellValue(sheet, 0, 1);
            String c1 = getCellValue(sheet, 0, 2);
            String d1 = getCellValue(sheet, 0, 3);
            String e1 = getCellValue(sheet, 0, 4);
            String f1 = getCellValue(sheet, 0, 5);
            String g1 = getCellValue(sheet, 0, 6);
            String h1 = getCellValue(sheet, 0, 7);
            String i1 = getCellValue(sheet, 0, 8);
            String j1 = getCellValue(sheet, 0, 9);
            String k1 = getCellValue(sheet, 0, 10);
            String l1 = getCellValue(sheet, 0, 11);

            if (!(a1!=null&&b1!=null&&c1!=null&&d1!=null&&e1!=null&&f1!=null&&g1!=null&&h1!=null&&i1!=null
                    &&a1.compareTo("compania")==0
                    &&b1.compareTo("cliente")==0&&c1.compareTo("orden de compra")==0&&d1.compareTo("sku")==0&&e1.compareTo("descripcion")==0
                    &&f1.compareTo("cantidad")==0&&g1.compareTo("precio")==0&&h1.compareTo("% descuento")==0&&i1.compareTo("% comision")==0
                    &&j1.compareTo("preciopromocion")==0&&k1.compareTo("% descuentopromocion")==0)&&l1.compareTo("almacen")==0)
                throw new WebException("El encabezado del Pedido no es Generico");

            ClienteDAO clienteDAO = new ClienteDAO();

            PrePedidoDAO prePedidoDAO = new PrePedidoDAO();
            String cliente = "";
            String ordenCompra = "";
            int partida = 0;

            for(int indx=1; ; indx++) {
                Row row = sheet.getRow(indx);
                if (row==null)
                    break;

                Cell cellCompania = row.getCell(0);
                if (cellCompania==null)
                    break;
                Cell cellCliente = row.getCell(1);
                if (cellCliente==null)
                    break;

                String valueCompania = getCellValue(cellCompania);
                if (valueCompania==null||valueCompania.isEmpty()) {
                    continue;
                }
                String valueCliente = getCellValue(cellCliente);
                if (valueCliente==null||valueCliente.isEmpty()) {
                    continue;
                }
                String valueOrdenCompra = getCellValue(row.getCell(2));
                if (valueOrdenCompra==null||valueOrdenCompra.isEmpty()) {
                    valueOrdenCompra = "";
                }

                if (valueCompania.compareTo(subePedidoDAO.compania)!=0) {
                    inconsistencias.add(new SubePedidoInconsistencia(InconsistenciaTipo.InconsistenciaTipoCliente,
                            "La Compania ["+valueCompania+"] es incorrecta."));
                    continue;
                }

                String sku = getCellValue(row.getCell(3));
                String descripcion = getCellValue(row.getCell(4));
                if (descripcion==null)
                    descripcion = "";
                String piezas = getCellValue(row.getCell(5));
                String precio = getCellValue(row.getCell(6));
                String prdescuento = getCellValue(row.getCell(7));
                String prcomision = getCellValue(row.getCell(8));
                String preciopromocion = getCellValue(row.getCell(9));
                String prdescuentopromocion = getCellValue(row.getCell(10));
                

                cifras.lineasCorrectas ++;

                String clienteACT = Numero.getDoubleFromString(valueCliente)>0.0 ?
                    String.valueOf((long)Double.parseDouble(valueCliente)) : valueCliente;
                String ordenCompraACT = Numero.getDoubleFromString(valueOrdenCompra)>0.0 ?
                    String.valueOf((long)Double.parseDouble(valueOrdenCompra)) : valueOrdenCompra;

                if (clienteACT.compareTo(cliente)!=0||ordenCompraACT.compareTo(ordenCompra)!=0) {
                    cifras.ordenesCompra ++;
                    cliente = clienteACT;
                    ordenCompra = ordenCompraACT;
                    partida = 1;

                    prePedidoDAO = new PrePedidoDAO();
                    prePedidoDAO.compania = subePedidoDAO.compania;
                    prePedidoDAO.flprepedido = GenericDAO.obtenerSiguienteFolio(ds, prePedidoDAO.compania, "flprepedido");
                    prePedidoDAO.flsubepedido = subePedidoDAO.flsubepedido;
                    prePedidoDAO.status = Constantes.ESTADO_PENDIENTE;
                    prePedidoDAO.fecha = new Date();
                    prePedidoDAO.tiempo = System.currentTimeMillis();
                    prePedidoDAO.clase = clasePedido.name();
                    prePedidoDAO.cliente = cliente;
                    prePedidoDAO.referencia = ordenCompra;
                    prePedidoDAO.prcomision = Numero.getDoubleFromString(prcomision);
                    if (prePedidoDAO.prcomision > 1.0)
                        prePedidoDAO.prcomision = Numero.redondea2(prePedidoDAO.prcomision / 100.0);
                    prePedidoDAO.piezas = 0.0d;

                    //
                    // Cliente
                    //
                    if (prePedidoDAO.cliente.matches("\\d+"))
                        prePedidoDAO.cliente = F.f(prePedidoDAO.cliente, 10, F.RJ);

                    clienteDAO = new ClienteDAO();
                    clienteDAO.compania = subePedidoDAO.compania;
                    clienteDAO.cliente = prePedidoDAO.cliente;
                    if (!ds.exists(clienteDAO)) {
                        inconsistencias.add(new SubePedidoInconsistencia(InconsistenciaTipo.InconsistenciaTipoCliente,
                                "El Cliente ["+cliente+"] no existe."));
                    }
                    if (clienteDAO.prdescuento==null)
                        clienteDAO.prdescuento = 0.0d;

                    prePedidoDAO.nombrecliente = clienteDAO.nombre;
                    prePedidoDAO.clavepais = clienteDAO.clavepais;

                    // Generico no tiene lista de precios
                    precios = getPrecios(clienteDAO);

                    ds.insert(prePedidoDAO);
                }

                if (prdescuento==null||prdescuento.isBlank())
                    prdescuento = String.valueOf(clienteDAO.prdescuento);

                ClaveAlternaDAO claveAlternaDAO = claves.get(sku);
                if (claveAlternaDAO!=null)
                    sku = claveAlternaDAO.codigo;

                ProductoDAO productoDAO = productos.get(sku);
                if (productoDAO==null) {
                    inconsistencias.add(new SubePedidoInconsistencia(InconsistenciaTipo.InconsistenciaTipoSKU,
                            "La Clave de Producto ["+sku+"] no existe."));
                } else {
                    descripcion = productoDAO.descripcion;
                    sku = productoDAO.codigo;

                    //if (!(productoDAO.clasificacion!=null&&productoDAO.clasificacion.compareTo("V")==0)) {
                    //    inconsistencias.add(new SubePedidoInconsistencia(InconsistenciaTipo.InconsistenciaTipoSKU,
                    //            "Este producto ["+sku+"] no tiene la clasificacion de Venta."));
                    //}
                }

                ListaPrecioDAO listaPrecioDAO = precios.get(sku);
                if (listaPrecioDAO==null) {
                    inconsistencias.add(new SubePedidoInconsistencia(InconsistenciaTipo.InconsistenciaTipoPrecio,
                                "La Clave de Producto ["+sku+"] no esta definida en la Lista de Precios del Cliente."));
                } else {
                    if (precio==null||precio.isBlank())
                        precio = String.valueOf(listaPrecioDAO.precio);

                    if (listaPrecioDAO.precio<=0.0)
                        inconsistencias.add(new SubePedidoInconsistencia(InconsistenciaTipo.InconsistenciaTipoPrecio,
                                "El Precio de Lista de este Producto ["+sku+"] es menor o igual a cero ["+Numero.getMoneda(listaPrecioDAO.precio)+"]."));
                    else if (listaPrecioDAO.precio > Numero.getDoubleFromString(precio))
                        inconsistencias.add(new SubePedidoInconsistencia(InconsistenciaTipo.InconsistenciaTipoPrecio,
                                "El Precio de Lista del Producto ["+sku+";"+Numero.getMoneda(listaPrecioDAO.precio)
                                +"] es mayor al Precio ["+precio+"] del Pedido."));
                }

                PrePedidoDetalleDAO prePedidoDetalleDAO = new PrePedidoDetalleDAO();
                prePedidoDetalleDAO.compania = subePedidoDAO.compania;
                prePedidoDetalleDAO.flprepedido = prePedidoDAO.flprepedido;
                prePedidoDetalleDAO.sku = sku;
                prePedidoDetalleDAO.descripcion = descripcion;
                prePedidoDetalleDAO.precio = Numero.getDoubleFromString(precio);
                prePedidoDetalleDAO.prdescuento = Numero.getDoubleFromString(prdescuento);
                if (prePedidoDetalleDAO.prdescuento > 1.0)
                    prePedidoDetalleDAO.prdescuento = Numero.redondea2(prePedidoDetalleDAO.prdescuento / 100.0);
                prePedidoDetalleDAO.prcomision = Numero.getDoubleFromString(prcomision);
                if (prePedidoDetalleDAO.prcomision > 1.0)
                    prePedidoDetalleDAO.prcomision = Numero.redondea2(prePedidoDetalleDAO.prcomision / 100.0);

                // Promocion
                prePedidoDetalleDAO.flpromocion = 0;
                prePedidoDetalleDAO.tipopromocion = "";
                if (preciopromocion!=null&&!preciopromocion.isBlank()) {
                    prePedidoDetalleDAO.tipopromocion = "P";
                    prePedidoDetalleDAO.valorpromocion = Numero.getDoubleFromString(preciopromocion);
                }
                if (prdescuentopromocion!=null&&!prdescuentopromocion.isBlank()) {
                    prePedidoDetalleDAO.tipopromocion = "D";
                    prePedidoDetalleDAO.valorpromocion = Numero.getDoubleFromString(prdescuentopromocion);
                    if (prePedidoDetalleDAO.valorpromocion > 1.0)
                        prePedidoDetalleDAO.valorpromocion = Numero.redondea2(prePedidoDetalleDAO.valorpromocion / 100.0);
                }
                if (!prePedidoDetalleDAO.tipopromocion.isBlank()) {
                    ArrayList<PromocionTO> promociones = (ArrayList<PromocionTO>)ds.collection(new PromocionTO(),
                            "SELECT * FROM Promocion WHERE compania = '"+prePedidoDAO.compania
                            +"' AND (cliente IS NULL OR cliente = '"+prePedidoDAO.cliente+"') AND codigo = '"+prePedidoDetalleDAO.sku
                            +"' AND status = 'PE' AND feiniciovigencia <= now() AND (fefinvigencia IS NULL OR fefinvigencia >= now()) "
                            +" AND tipo = '"+prePedidoDetalleDAO.tipopromocion+"' "
                            +"ORDER BY escala DESC");
                    if (promociones.isEmpty()) {
                        inconsistencias.add(new SubePedidoInconsistencia(InconsistenciaTipo.InconsistenciaTipoPromocion,
                                "El Producto ["+sku+"] no tiene Promocion de tipo ["+prePedidoDetalleDAO.tipopromocion+"] que solicita el Pedido."));
                        prePedidoDetalleDAO.tipopromocion = "";
                        prePedidoDetalleDAO.valorpromocion = 0.0;
                    } else {
                        for (PromocionTO promocionTO : promociones) {
                            if (promocionTO.tipo.compareTo("P")==0) {
                                if (promocionTO.precio==prePedidoDetalleDAO.valorpromocion) {
                                    prePedidoDetalleDAO.flpromocion = promocionTO.flpromocion;
                                    break;
                                }
                            }
                            else if (promocionTO.tipo.compareTo("D")==0) {
                                if (promocionTO.prdescuento==prePedidoDetalleDAO.valorpromocion) {
                                    prePedidoDetalleDAO.flpromocion = promocionTO.flpromocion;
                                    prePedidoDetalleDAO.valorpromocion = Numero.redondea(promocionTO.prdescuento * 100.0);
                                    break;
                                }
                            }
                        }
                        if (prePedidoDetalleDAO.flpromocion==0) {
                            inconsistencias.add(new SubePedidoInconsistencia(InconsistenciaTipo.InconsistenciaTipoPromocion,
                                    "El Producto ["+sku+"] tiene Promociones, pero no hay una Promocion de ["
                                            +prePedidoDetalleDAO.tipopromocion+";"+prePedidoDetalleDAO.valorpromocion+"] que solicita el Pedido."));
                            prePedidoDetalleDAO.tipopromocion = "";
                            prePedidoDetalleDAO.valorpromocion = 0.0;
                        }
                    }
                }

                if (ds.exists(prePedidoDetalleDAO)) {
                    prePedidoDetalleDAO.piezas += Numero.getDoubleFromString(piezas);

                    ds.update(prePedidoDetalleDAO, new String[] {"piezas"});

                } else {
                    prePedidoDetalleDAO.piezas = Numero.getDoubleFromString(piezas);

                    ds.insert(prePedidoDetalleDAO);
                }

                prePedidoDAO.piezas += Numero.getDoubleFromString(piezas);

                ds.update(prePedidoDAO, new String[] {"piezas"});
            }

            bis.close();

            // Obtiene los PrePedidos
            pedidos = ds.select(new PrePedidoDAO(), subePedidoDAO.getWhere(), "tiempo");
        }
    }
}
