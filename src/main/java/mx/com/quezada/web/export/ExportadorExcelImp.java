package mx.com.quezada.web.export;

import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.servlets.ExportadorClass;
import com.atcloud.util.Numero;
import com.atcloud.web.WebException;
import java.awt.Color;
import java.math.BigDecimal;
import java.sql.Connection;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import javax.servlet.ServletContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import mx.com.quezada.web.collection.AjustesInventarioCollection;
import mx.com.quezada.web.collection.CuentasPorCobrarPagosCollection;
import mx.com.quezada.web.collection.CxcCollection;
import mx.com.quezada.web.collection.CxpCollection;
import mx.com.quezada.web.collection.ExistenciasCollection;
import mx.com.quezada.web.collection.PedidosDetalleCollection;
import mx.com.quezada.web.collection.PedidosPorFechasCollection;
import mx.com.quezada.web.collection.PedidosPorStatusCollection;
import mx.com.quezada.web.collection.SaldoDetalleCollection;
import mx.com.quezada.web.dao.engine.DatabaseDataSource;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.dao.entity.InventarioConteoDAO;
import mx.com.quezada.web.dao.entity.InventarioConteoUbicacionDAO;
import mx.com.quezada.web.dao.entity.InventarioDAO;
import mx.com.quezada.web.dao.entity.InventarioDetalleDAO;
import mx.com.quezada.web.dao.entity.PedidoDetalleDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.dao.entity.PromocionDAO;
import mx.com.quezada.web.util.Configuracion;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFDataFormat;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExportadorExcelImp implements ExportadorClass {
    static Logger log = Logger.getLogger(ExportadorExcelImp.class);
    private DatabaseServices ds = null;
    private DatabaseServices dsASPEL = null;

    @Override
    public void setConnection(Connection connection) {
    }

    @Override
    public void setDatabaseServices(DatabaseServices databaseServices) {
        this.ds = databaseServices;
    }

    public void setDatabaseServicesASPEL(DatabaseServices databaseServicesASPEL) {
        this.dsASPEL = databaseServicesASPEL;
    }

    @Override
    public void setServletContext(ServletContext servletContext) {
    }

    public void exportadetallessaldo(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"DetalleSaldo.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String cliente = request.getParameter("cliente");
        String documento = request.getParameter("documento");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("pedidos");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        String[] headers = {
            "Compania", "Cliente", "Documento", "Saldo Inicial", "Aplicado", "Saldo Final", "Saldo Final Cliente", "Motivo", "Usuario", "Fecha"
        };

        int rowNo = 0;

        row = sheet.createRow(rowNo++);

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        XSSFDataFormat df = wb.createDataFormat();

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        monedaStyle.setDataFormat(df.getFormat("$#,##0.00;[Red]$-#,##0.00"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        numeroStyle.setDataFormat(df.getFormat("#,##0;[Red]-#,##0"));

        XSSFCellStyle datetimeStyle = wb.createCellStyle();
        datetimeStyle.setDataFormat(df.getFormat("d/m/yy h:mm:ss"));

        StringBuilder whereSaldoDetalle = new StringBuilder();
        whereSaldoDetalle.append("sd.compania = '").append(compania).append("' ");
        if (cliente!=null)
            whereSaldoDetalle.append("AND sd.cliente = '").append(cliente).append("' ");
        if (documento!=null)
            whereSaldoDetalle.append("AND sd.documento = '").append(documento).append("' ");

        SaldoDetalleCollection saldodetalleCollection = new SaldoDetalleCollection();
        ArrayList<SaldoDetalleCollection> saldodetalle = ds.collection(new SaldoDetalleCollection(),
                saldodetalleCollection.getSQL(whereSaldoDetalle.toString()));

        /////////////////////////////
        /////////////////////////////
        for(SaldoDetalleCollection saldosdetalle : saldodetalle) {
            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(saldosdetalle.compania);
            cell = row.createCell(colNo++);
            cell.setCellValue(saldosdetalle.cliente);
            cell = row.createCell(colNo++);
            cell.setCellValue(saldosdetalle.documento);
            cell = row.createCell(colNo++);
            cell.setCellValue(saldosdetalle.saldoinicial);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(saldosdetalle.aplicado);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(saldosdetalle.saldofinal);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(saldosdetalle.saldocliente);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(saldosdetalle.motivo);
            cell = row.createCell(colNo++);
            cell.setCellValue(saldosdetalle.usuario);
            cell = row.createCell(colNo++);
            cell.setCellValue(saldosdetalle.fecha);
            cell.setCellStyle(datetimeStyle);
            
            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }
    
    public void exportaCuentasporCobrar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"CXC.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String usuario = request.getParameter("usuario");
        String cliente = request.getParameter("cliente");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("CXC");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        String[] headers = {
            "Compania", "Cliente", "Nombre", "Estado", "Plazo", "Corte a 15 dias", "Corte a 30 dias", "Corte a 45 dias", "Corte a 60 dias", "Corte a 90 dias", "Vencido", "Saldo Cliente"
        };

        int rowNo = 0;

        row = sheet.createRow(rowNo++);

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        XSSFDataFormat df = wb.createDataFormat();

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        monedaStyle.setDataFormat(df.getFormat("$#,##0.00;[Red]$-#,##0.00"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        numeroStyle.setDataFormat(df.getFormat("#,##0;[Red]-#,##0"));

        XSSFCellStyle datetimeStyle = wb.createCellStyle();
        datetimeStyle.setDataFormat(df.getFormat("d/m/yy h:mm:ss"));

        StringBuilder whereCXC = new StringBuilder();
        whereCXC.append("cl.compania = '").append(compania).append("' ");
        if (cliente!=null)
            whereCXC.append("AND cl.cliente = '").append(cliente).append("' ");

        CxcCollection cxcCollection = new CxcCollection();
        ArrayList<CxcCollection> cxcs = ds.collection(new CxcCollection(),
                cxcCollection.getSQL(whereCXC.toString()));

        /////////////////////////////
        /////////////////////////////
        for(CxcCollection cxc : cxcs) {
            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(cxc.compania);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxc.cliente);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxc.nombre);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxc.status);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxc.plazo);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxc.vence15dias);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxc.vence30dias);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxc.vence45dias);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxc.vence60dias);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxc.vence90dias);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxc.vencidas);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxc.saldo);
            cell.setCellStyle(monedaStyle);
            
            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }
    
    public void exportaCuentasporPagar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"CXP.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String usuario = request.getParameter("usuario");
        String proveedor = request.getParameter("proveedor");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("CXP");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        String[] headers = {
            "Compania", "Proveedor", "Nombre", "Plazo", "Corte a 15 dias", "Corte a 30 dias", "Corte a 45 dias", "Corte a 60 dias", "Corte a 90 dias", "Vencido", "Saldo"
        };

        int rowNo = 0;

        row = sheet.createRow(rowNo++);

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        XSSFDataFormat df = wb.createDataFormat();

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        monedaStyle.setDataFormat(df.getFormat("$#,##0.00;[Red]$-#,##0.00"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        numeroStyle.setDataFormat(df.getFormat("#,##0;[Red]-#,##0"));

        XSSFCellStyle datetimeStyle = wb.createCellStyle();
        datetimeStyle.setDataFormat(df.getFormat("d/m/yy h:mm:ss"));

        StringBuilder whereCXP = new StringBuilder();
        whereCXP.append("pv.compania = '").append(compania).append("' ");
        if (proveedor!=null)
            whereCXP.append("AND pv.proveedor = '").append(proveedor).append("' ");

        CxpCollection cxpCollection = new CxpCollection();
        ArrayList<CxpCollection> cxps = ds.collection(new CxpCollection(),
                cxpCollection.getSQL(whereCXP.toString()));

        /////////////////////////////
        /////////////////////////////
        for(CxpCollection cxp : cxps) {
            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(cxp.compania);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxp.proveedor);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxp.nombre);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxp.plazo);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxp.vence15dias);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxp.vence30dias);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxp.vence45dias);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxp.vence60dias);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxp.vence90dias);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxp.vencidas);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxp.saldo);
            cell.setCellStyle(monedaStyle);
            
            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }
    
    public void exportaPedidosDetalle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"PedidosBackorder.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String fechainicial = request.getParameter("fechainicial");
        String fechafinal = request.getParameter("fechafinal");
        String flpedido = request.getParameter("flpedido");
        String vendedor = request.getParameter("vendedor");
        String vendedorUsuario = request.getParameter("vendedorUsuario");
        String cliente = request.getParameter("cliente");
        String documentoPedido = request.getParameter("documentoPedido");
        String condicionVendedor = "";
        if(vendedorUsuario != "" && vendedorUsuario != "undefined" && vendedorUsuario!=null && vendedorUsuario!="null"){
            condicionVendedor = "AND p.vendedor = '"+vendedorUsuario+"' ";
        }

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("pedidos");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        String[] headers = {
            "Pedido", "Estado", "Fecha", "Vendedor", "Nombre", "Cliente", "Nombre", "Codigo", "Descripcion",
            "Cantidad", "Surtidas", "No Surtidas", "Precio", "Total", "Documento SAE", "# Factura", "Existencia"
        };

        int rowNo = 0;

        row = sheet.createRow(rowNo++);

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        XSSFDataFormat df = wb.createDataFormat();

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        monedaStyle.setDataFormat(df.getFormat("$#,##0.00;[Red]$-#,##0.00"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        numeroStyle.setDataFormat(df.getFormat("#,##0;[Red]-#,##0"));

        XSSFCellStyle datetimeStyle = wb.createCellStyle();
        datetimeStyle.setDataFormat(df.getFormat("d/m/yy h:mm:ss"));

        StringBuilder wherePedidos = new StringBuilder();
        wherePedidos.append("p.compania = '").append(compania).append("' ").append("AND p.status = 'FA' ").append(condicionVendedor);
        if (fechainicial!=null)
            wherePedidos.append("AND p.fecreacion >= '").append(fechainicial).append("' ");
        if (fechafinal!=null)
            wherePedidos.append("AND p.fecreacion <= '").append(fechafinal).append(" 23:59:59' ");
        if (flpedido!=null)
            wherePedidos.append("AND p.flpedido = '").append(flpedido).append("' ");
        if (vendedor!=null)
            wherePedidos.append("AND p.vendedor LIKE '%").append(vendedor).append("%' ");
        if (cliente!=null)
            wherePedidos.append("AND p.cliente LIKE '%").append(cliente).append("%' ");
        if (documentoPedido!=null)
            wherePedidos.append("AND p.documento LIKE '%").append(documentoPedido).append("%' ");

        PedidosDetalleCollection pedidosDetalleCollection = new PedidosDetalleCollection();
        ArrayList<PedidosDetalleCollection> pedidosdetalles = ds.collection(new PedidosDetalleCollection(),
                pedidosDetalleCollection.getSQL(wherePedidos.toString()));

        /////////////////////////////
        if(pedidosdetalles.size()>0){
            
            String referenciaAnterior = "", documentoFactura=""; 
            log.debug("Conectando a ASPEL ...");
            DatabaseDataSource databaseDataSource = new DatabaseDataSource(compania);
            Connection connection = databaseDataSource.getConnection();
            DatabaseServices dsA = new DatabaseServices(connection);

            String catalogos = Configuracion.getInstance().getProperty(compania+".aspel.catalogos");
            if (catalogos==null)
                catalogos = compania;
            
            for(PedidosDetalleCollection pedidoDetalle : pedidosdetalles) {
                if(!referenciaAnterior.equals(pedidoDetalle.documentoPedido)){
                    ArrayList<DatabaseRecordEntity> documentos = dsA.collection(
                    "SELECT DOC_SIG "
                    +"FROM FACTP"+catalogos+" "
                    +"WHERE CVE_DOC = '"+pedidoDetalle.documentoPedido+"' ");

                    if (documentos.isEmpty()){
                        documentoFactura = "";
                    }else{
                        String CVE_DOC = documentos.get(0).getString("DOC_SIG");
                        documentoFactura = CVE_DOC;
                        pedidoDetalle.documentoFactura = documentoFactura;
                    }
                }else{
                    pedidoDetalle.documentoFactura = documentoFactura;
                }
                referenciaAnterior = pedidoDetalle.documentoPedido;
            }
            connection.close();
            databaseDataSource.close();
        }
        /////////////////////////////
        for(PedidosDetalleCollection pedidoDetalle : pedidosdetalles) {
            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.flpedido);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.status);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.fecreacion);
            cell.setCellStyle(datetimeStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.vendedor);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.nombrevendedor);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.cliente);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.nombrecliente);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.codigo);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.descripcion);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.cantidad);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.surtidas);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.cantidad - pedidoDetalle.surtidas);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.precio);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.precio);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.documentoPedido);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.documentoFactura);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.existencia);
            cell.setCellStyle(numeroStyle);
                       
            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }
    
    public void exportaPedidosPorStatus(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"PedidosRecibidos.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String fechainicial = request.getParameter("fechainicial");
        String fechafinal = request.getParameter("fechafinal");
        String flpedido = request.getParameter("flpedido");
        String vendedor = request.getParameter("vendedor");
        String cliente = request.getParameter("cliente");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("pedidos");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        String[] headers = {
            "Fecha", "Total", "Cancelados", "Por Surtir", "Surtiendose", "Por Verificar", "Verificados", "Facturados"
        };

        int rowNo = 0;

        row = sheet.createRow(rowNo++);

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        XSSFDataFormat df = wb.createDataFormat();

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        monedaStyle.setDataFormat(df.getFormat("$#,##0.00;[Red]$-#,##0.00"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        numeroStyle.setDataFormat(df.getFormat("#,##0;[Red]-#,##0"));

        XSSFCellStyle datetimeStyle = wb.createCellStyle();
        datetimeStyle.setDataFormat(df.getFormat("d/m/yy h:mm:ss"));

        StringBuilder wherePedidos = new StringBuilder();
        wherePedidos.append("p.compania = '").append(compania).append("' ");
        if (fechainicial!=null)
            wherePedidos.append("AND p.fecreacion >= '").append(fechainicial).append("' ");
        if (fechafinal!=null)
            wherePedidos.append("AND p.fecreacion <= '").append(fechafinal).append(" 23:59:59' ");
        if (flpedido!=null)
            wherePedidos.append("AND p.flpedido = '").append(flpedido).append("' ");
        if (vendedor!=null)
            wherePedidos.append("AND p.vendedor LIKE '%").append(vendedor).append("%' ");
        if (cliente!=null)
            wherePedidos.append("AND p.cliente LIKE '%").append(cliente).append("%' ");
        

        PedidosPorStatusCollection pedidosPorStatusCollection = new PedidosPorStatusCollection();
        ArrayList<PedidosPorStatusCollection> pedidosPorStatus = ds.collection(new PedidosPorStatusCollection(),
                pedidosPorStatusCollection.getSQL(wherePedidos.toString()));

        
        for(PedidosPorStatusCollection pedidoDetalle : pedidosPorStatus) {
            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.fecha);
            cell.setCellStyle(datetimeStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.total);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.cancelados);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.porsurtir);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.surtiendose);
            cell.setCellStyle(numeroStyle);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.porverificar);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.verificados);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.facturados);
            cell.setCellStyle(numeroStyle);
                       
            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }
    
    public void exportaComprobantesPago(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"ComprobantesPago.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String usuario = request.getParameter("usuario");
        String cliente = request.getParameter("cliente");
        String documento = request.getParameter("documento");
        String uuid = request.getParameter("uuid");
        String where = request.getParameter("where");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("comprobantespago");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        String[] headers = {
            "Cliente", "Nombre", "Documento", "Fecha Creacion", "Numero Pago", "Pago", "Saldo Inicial", "Saldo Final", "UUID Documento"
        };

        int rowNo = 0;

        row = sheet.createRow(rowNo++);

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        XSSFDataFormat df = wb.createDataFormat();

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        monedaStyle.setDataFormat(df.getFormat("$#,##0.00;[Red]$-#,##0.00"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        numeroStyle.setDataFormat(df.getFormat("#,##0;[Red]-#,##0"));

        XSSFCellStyle datetimeStyle = wb.createCellStyle();
        datetimeStyle.setDataFormat(df.getFormat("d/m/yy h:mm:ss"));

        StringBuilder wherePago = new StringBuilder();
        wherePago.append("cps.compania = '").append(compania).append("' AND cps.uuid IS NOT NULL ");
        if (where!=null)
            wherePago.append(where);
        

        CuentasPorCobrarPagosCollection cuentasporcobrarpagosCollection = new CuentasPorCobrarPagosCollection();
        ArrayList<CuentasPorCobrarPagosCollection> cxcpagos = ds.collection(new CuentasPorCobrarPagosCollection(),
                cuentasporcobrarpagosCollection.getSQL(wherePago.toString()));

        
        for(CuentasPorCobrarPagosCollection cxcpago : cxcpagos) {
            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.cliente);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.nombre);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.documento);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.fecreacion);
            cell.setCellStyle(datetimeStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.numpago);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.pago);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.saldoinicial);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.saldo);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.uuid);
                       
            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }
    
    public void exportaDevolucionesCliente(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"DevolucionesCliente.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String usuario = request.getParameter("usuario");
        String cliente = request.getParameter("cliente");
        String documento = request.getParameter("documento");
        String uuid = request.getParameter("uuid");
        String where = request.getParameter("where");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("comprobantespago");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        String[] headers = {
            "Cliente", "Nombre", "Documento", "Fecha Creacion", "Numero Pago", "Pago", "Saldo Inicial", "Saldo Final", "UUID Documento"
        };

        int rowNo = 0;

        row = sheet.createRow(rowNo++);

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        XSSFDataFormat df = wb.createDataFormat();

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        monedaStyle.setDataFormat(df.getFormat("$#,##0.00;[Red]$-#,##0.00"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        numeroStyle.setDataFormat(df.getFormat("#,##0;[Red]-#,##0"));

        XSSFCellStyle datetimeStyle = wb.createCellStyle();
        datetimeStyle.setDataFormat(df.getFormat("d/m/yy h:mm:ss"));

        StringBuilder wherePago = new StringBuilder();
        wherePago.append("cps.compania = '").append(compania).append("' AND cps.uuid IS NOT NULL ");
        if (where!=null)
            wherePago.append(where);
        

        CuentasPorCobrarPagosCollection cuentasporcobrarpagosCollection = new CuentasPorCobrarPagosCollection();
        ArrayList<CuentasPorCobrarPagosCollection> cxcpagos = ds.collection(new CuentasPorCobrarPagosCollection(),
                cuentasporcobrarpagosCollection.getSQL(wherePago.toString()));

        
        for(CuentasPorCobrarPagosCollection cxcpago : cxcpagos) {
            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.cliente);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.nombre);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.documento);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.fecreacion);
            cell.setCellStyle(datetimeStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.numpago);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.pago);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.saldoinicial);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.saldo);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(cxcpago.uuid);
                       
            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }

    public void exportaPedidosPorFechas(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"PedidosPorStatus.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String fechainicial = request.getParameter("fechainicial");
        String fechafinal = request.getParameter("fechafinal");
        String flpedido = request.getParameter("flpedido");
        String vendedor = request.getParameter("vendedor");
        String cliente = request.getParameter("cliente");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("pedidos");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        String[] headers = {
            "Pedido", "D. SAE", "Cliente", "Estado", "Fecha", "Fecha finalizado", "Fecha validado", "Fecha por surtir",
            "Fecha surtido", "Fecha por verificar", "Fecha verificado", "Fecha factura"
        };

        int rowNo = 0;

        row = sheet.createRow(rowNo++);

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        XSSFDataFormat df = wb.createDataFormat();

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        monedaStyle.setDataFormat(df.getFormat("$#,##0.00;[Red]$-#,##0.00"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        numeroStyle.setDataFormat(df.getFormat("#,##0;[Red]-#,##0"));

        XSSFCellStyle datetimeStyle = wb.createCellStyle();
        datetimeStyle.setDataFormat(df.getFormat("d/m/yy h:mm:ss"));

        StringBuilder wherePedidos = new StringBuilder();
        wherePedidos.append("p.compania = '").append(compania).append("' ");
        if (fechainicial!=null)
            wherePedidos.append("AND p.fecreacion >= '").append(fechainicial).append("' ");
        if (fechafinal!=null)
            wherePedidos.append("AND p.fecreacion <= '").append(fechafinal).append(" 23:59:59' ");
        if (flpedido!=null)
            wherePedidos.append("AND p.flpedido = '").append(flpedido).append("' ");
        if (vendedor!=null)
            wherePedidos.append("AND p.vendedor LIKE '%").append(vendedor).append("%' ");
        if (cliente!=null)
            wherePedidos.append("AND p.cliente LIKE '%").append(cliente).append("%' ");
        

        PedidosPorFechasCollection pedidosPorStatusCollection = new PedidosPorFechasCollection();
        ArrayList<PedidosPorFechasCollection> pedidosPorFechas = ds.collection(new PedidosPorFechasCollection(),
                pedidosPorStatusCollection.getSQL(wherePedidos.toString()));

        
        for(PedidosPorFechasCollection pedidoDetalle : pedidosPorFechas) {
            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.flpedido);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.documento);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.nombrecliente);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.status);
            cell = row.createCell(colNo++);
            cell.setCellValue(pedidoDetalle.fecreacion);
            cell.setCellStyle(datetimeStyle);
            if(pedidoDetalle.fechafinalizado != null){
                cell = row.createCell(colNo++);
                cell.setCellValue(pedidoDetalle.fechafinalizado);
                cell.setCellStyle(datetimeStyle);         
            }else{
                cell = row.createCell(colNo++);
                cell.setCellValue("");
            }            
            if(pedidoDetalle.fechavalidado != null){
                cell = row.createCell(colNo++);
                cell.setCellValue(pedidoDetalle.fechavalidado);
                cell.setCellStyle(datetimeStyle);
            }else{
                cell = row.createCell(colNo++);
                cell.setCellValue("");
            }            
            if(pedidoDetalle.fechaporsurtir != null){
                cell = row.createCell(colNo++);
                cell.setCellValue(pedidoDetalle.fechaporsurtir);
                cell.setCellStyle(datetimeStyle);            
            }else{
                cell = row.createCell(colNo++);
                cell.setCellValue("");
            }            
            if(pedidoDetalle.fechasurtido != null){
                cell = row.createCell(colNo++);
                cell.setCellValue(pedidoDetalle.fechasurtido);
                cell.setCellStyle(datetimeStyle);            
            }else{
                cell = row.createCell(colNo++);
                cell.setCellValue("");
            }            
            if(pedidoDetalle.fechaporverificar != null){
                cell = row.createCell(colNo++);
                cell.setCellValue(pedidoDetalle.fechaporverificar);
                cell.setCellStyle(datetimeStyle);            
            }else{
                cell = row.createCell(colNo++);
                cell.setCellValue("");
            }            
            if(pedidoDetalle.fechaverificado != null){
                cell = row.createCell(colNo++);
                cell.setCellValue(pedidoDetalle.fechaverificado);
                cell.setCellStyle(datetimeStyle);            
            }else{
                cell = row.createCell(colNo++);
                cell.setCellValue("");
            }            
            if(pedidoDetalle.fechafacturado != null){
                cell = row.createCell(colNo++);
                cell.setCellValue(pedidoDetalle.fechafacturado);
                cell.setCellStyle(datetimeStyle);            
            }else{
                cell = row.createCell(colNo++);
                cell.setCellValue("");
            }
            
            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }
    
    public void exportaExistencias(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"Existencias.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String codigo = request.getParameter("codigo");
        String clave = request.getParameter("clave");
        String descripcion = request.getParameter("descripcion");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("existencias");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        String[] headers = {
            "Codigo", "Clave", "Descripcion", "Fisica", "Reservada", "Disponible"
        };

        int rowNo = 0;

        row = sheet.createRow(rowNo++);

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        XSSFDataFormat df = wb.createDataFormat();

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        numeroStyle.setDataFormat(df.getFormat("#,##0;[Red]-#,##0"));


        StringBuilder whereExistencias = new StringBuilder();
        whereExistencias.append("P.compania = '").append(compania).append("' ");
        if (codigo!=null)
            whereExistencias.append("AND P.codigo LIKE '%").append(codigo).append("%' ");
        if (clave!=null)
            whereExistencias.append("AND CA.clave LIKE '%").append(clave).append("%' ");
        if (descripcion!=null)
            whereExistencias.append("AND P.descripcion LIKE '%").append(descripcion).append("%' ");
        
        ExistenciasCollection existenciasCollection = new ExistenciasCollection();
        ArrayList<ExistenciasCollection> existencias = ds.collection(new ExistenciasCollection(),
                existenciasCollection.getSQL(whereExistencias.toString()));

        
        for(ExistenciasCollection detalleExistencia : existencias) {
            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(detalleExistencia.codigo);
            cell = row.createCell(colNo++);
            cell.setCellValue(detalleExistencia.clave);
            cell = row.createCell(colNo++);
            cell.setCellValue(detalleExistencia.descripcion);
            cell = row.createCell(colNo++);
            cell.setCellValue(detalleExistencia.fisica);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(detalleExistencia.reservada);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(detalleExistencia.disponible);
            cell.setCellStyle(numeroStyle);
                       
            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }
    
    public void exportaPromociones(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"Promociones.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("promociones");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        row = sheet.createRow(0);
        String[] headers = {
            "Clave", "Descripcion", "Inicio Vigencia", "Fin Vigencia", "Cliente", "Nombre",
            "Tipo", "Escala", "Precio", "%Desc."
        };

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        int rowNo = 1;

        XSSFDataFormat df = wb.createDataFormat();

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        monedaStyle.setDataFormat(df.getFormat("$#,##0.00"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        numeroStyle.setDataFormat(df.getFormat("#,##0.00"));

        XSSFCellStyle dateStyle = wb.createCellStyle();
        dateStyle.setDataFormat(df.getFormat("d/m/yy"));

        XSSFCellStyle porcentajeStyle = wb.createCellStyle();
        porcentajeStyle.setDataFormat(df.getFormat("#,##0.000000%;[Red]-#,##0.000000%"));

        ArrayList promociones = ds.select(new PromocionDAO(),
                "compania = '"+compania+"' "
                +"AND status = 'PE' AND feiniciovigencia <= now() AND (fefinvigencia IS NULL OR fefinvigencia >= now())", "flpromocion");

        for(Object object : promociones) {
            PromocionDAO promocionDAO = (PromocionDAO)object;

            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(promocionDAO.codigo);
            cell = row.createCell(colNo++);
            cell.setCellValue(promocionDAO.descripcion);
            cell = row.createCell(colNo++);
            cell.setCellValue(promocionDAO.feiniciovigencia);
            cell.setCellStyle(dateStyle);
            cell = row.createCell(colNo++);
            if (promocionDAO.fefinvigencia!=null) {
                cell.setCellValue(promocionDAO.fefinvigencia);
                cell.setCellStyle(dateStyle);
            }
            cell = row.createCell(colNo++);
            cell.setCellValue(promocionDAO.cliente);
            cell = row.createCell(colNo++);
            cell.setCellValue(promocionDAO.nombre);
            cell = row.createCell(colNo++);
            cell.setCellValue(promocionDAO.tipo);
            cell = row.createCell(colNo++);
            cell.setCellValue(promocionDAO.escala);
            cell = row.createCell(colNo++);
            cell.setCellValue(promocionDAO.precio);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(promocionDAO.prdescuento);
            cell.setCellStyle(porcentajeStyle);

            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }

    public void exportaUtilidadPedidoDetalle(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"UtilidadPedidoDetalle.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String flpedido = request.getParameter("flpedido");
        String codigo = request.getParameter("codigo");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("utilidad-producto");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        XSSFDataFormat dfMoneda = wb.createDataFormat();
        monedaStyle.setDataFormat(dfMoneda.getFormat("$#,##0.00"));

        XSSFCellStyle percentageStyle = wb.createCellStyle();
        XSSFDataFormat dfPercentaje = wb.createDataFormat();
        percentageStyle.setDataFormat(dfPercentaje.getFormat("#,##0.00%"));

        int rowNo = 0;

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        cell.setCellValue("Codigo");
        cell.setCellStyle(headerStyle);

        cell = row.createCell(2);
        cell.setCellValue("Descripcion");
        cell.setCellStyle(headerStyle);

        PedidoDetalleDAO pedidoDetalleDAO = new PedidoDetalleDAO(compania, Numero.getIntFromString(flpedido), codigo,"");
        ds.exists(pedidoDetalleDAO);

        CompaniaDAO companiaDAO = new CompaniaDAO(compania);
        ds.exists(companiaDAO);

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        cell.setCellValue(pedidoDetalleDAO.codigo);

        cell = row.createCell(2);
        cell.setCellValue(pedidoDetalleDAO.descripcion);

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        cell.setCellValue("Costo");
        cell.setCellStyle(headerStyle);

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        cell.setCellValue(pedidoDetalleDAO.costo);
        cell.setCellStyle(monedaStyle);

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        cell.setCellValue("Precio Lista");
        cell.setCellStyle(headerStyle);

        cell = row.createCell(2);
        cell.setCellValue("Precio");
        cell.setCellStyle(headerStyle);

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        cell.setCellValue(pedidoDetalleDAO.preciolista);
        cell.setCellStyle(monedaStyle);

        cell = row.createCell(2);
        cell.setCellValue(pedidoDetalleDAO.precio);
        cell.setCellStyle(monedaStyle);

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        cell.setCellValue("% Descuento Comercial");
        cell.setCellStyle(headerStyle);

        cell = row.createCell(2);
        cell.setCellValue("% Descuento");
        cell.setCellStyle(headerStyle);

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        cell.setCellValue(pedidoDetalleDAO.prdescuentocomercial);
        cell.setCellStyle(percentageStyle);

        cell = row.createCell(2);
        cell.setCellValue(pedidoDetalleDAO.prdescuento);
        cell.setCellStyle(percentageStyle);

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        cell.setCellValue("% Pronto Pago");
        cell.setCellStyle(headerStyle);

        cell = row.createCell(2);
        cell.setCellValue("% Comisión");
        cell.setCellStyle(headerStyle);

        cell = row.createCell(4);
        cell.setCellValue("% Costo Empaque");
        cell.setCellStyle(headerStyle);

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        cell.setCellValue(companiaDAO.prdescuentopp);
        cell.setCellStyle(percentageStyle);

        cell = row.createCell(2);
        cell.setCellValue(companiaDAO.prcomision);
        cell.setCellStyle(percentageStyle);

        cell = row.createCell(4);
        cell.setCellValue(companiaDAO.prcostoempaque);
        cell.setCellStyle(percentageStyle);

        //
        //
        //
        double costo = Numero.redondea(pedidoDetalleDAO.preciolista * (1.0 - pedidoDetalleDAO.prdescuentocomercial));
        costo = Numero.redondea(costo * (1.0 - companiaDAO.prdescuentopp));
        costo = Numero.redondea(costo * (1.0 - companiaDAO.prcomision));
        costo = Numero.redondea(costo * (1.0 - companiaDAO.prcostoempaque));
        double utilidad = Numero.redondea(costo - pedidoDetalleDAO.costo);
        double prutilidad = pedidoDetalleDAO.costo==0 ? 0.0 : Numero.redondea2((costo / pedidoDetalleDAO.costo) -1.0);

        double costopedido = Numero.redondea(pedidoDetalleDAO.precio * (1.0 - pedidoDetalleDAO.prdescuento));
        //
        // Vicky Mejia:
        // Únicamente para el calcular el margen del precio solicitado por vendedor no tomar en cuenta el descuento por pronto pago. Ejemplo:
        //
        ////costopedido = Numero.redondea(costopedido * (1.0 - companiaDAO.prdescuentopp));
        //
        costopedido = Numero.redondea(costopedido * (1.0 - companiaDAO.prcomision));
        costopedido = Numero.redondea(costopedido * (1.0 - companiaDAO.prcostoempaque));
        double utilidadpedido = Numero.redondea(costopedido - pedidoDetalleDAO.costo);
        double prutilidadpedido = pedidoDetalleDAO.costo==0 ? 0.0 : Numero.redondea2((costopedido / pedidoDetalleDAO.costo) -1.0);
        //
        //
        //

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        cell.setCellValue("Costo Neto");
        cell.setCellStyle(headerStyle);

        cell = row.createCell(2);
        cell.setCellValue("Costo Pedido Neto");
        cell.setCellStyle(headerStyle);

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        cell.setCellValue(costo);
        cell.setCellStyle(monedaStyle);

        cell = row.createCell(2);
        cell.setCellValue(costopedido);
        cell.setCellStyle(monedaStyle);

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        cell.setCellValue("Utilidad");
        cell.setCellStyle(headerStyle);

        cell = row.createCell(2);
        cell.setCellValue("Utilidad Pedido");
        cell.setCellStyle(headerStyle);

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        cell.setCellValue(utilidad);
        cell.setCellStyle(monedaStyle);

        cell = row.createCell(2);
        cell.setCellValue(utilidadpedido);
        cell.setCellStyle(monedaStyle);

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        cell.setCellValue("% Utilidad");
        cell.setCellStyle(headerStyle);

        cell = row.createCell(2);
        cell.setCellValue("% Utilidad Pedido");
        cell.setCellStyle(headerStyle);

        rowNo ++;
        row = sheet.createRow(rowNo);

        cell = row.createCell(0);
        if (pedidoDetalleDAO.costo!=0) {
            cell.setCellValue(prutilidad);
            cell.setCellStyle(percentageStyle);
        } else {
            cell.setCellValue(Double.POSITIVE_INFINITY);
        }

        cell = row.createCell(2);
        if (pedidoDetalleDAO.costo!=0) {
            cell.setCellValue(prutilidadpedido);
            cell.setCellStyle(percentageStyle);
        } else {
            cell.setCellValue(Double.POSITIVE_INFINITY);
        }

        //
        sheet.setColumnWidth(0, 5000);
        sheet.setColumnWidth(2, 5000);
        sheet.setColumnWidth(4, 5000);

        //
        //
        //

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }

    public void exportaABCClientes(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"ABCClientes.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String fechainicial = request.getParameter("fechainicial");
        String fechafinal = request.getParameter("fechafinal");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("clientes");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        String[] headers = {
            "CLAVE", "NOMBRE", "COSTO UNITARIO", "CANTIDAD",
            "COSTO", "TOTAL", "% COSTO",
            "VENTA", "TOTAL VENTA", "% VENTA",
            "% V.ACU.", "CLASIFICACION"
        };

        int rowNo = 0;

        row = sheet.createRow(rowNo++);

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        XSSFDataFormat df = wb.createDataFormat();

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        monedaStyle.setDataFormat(df.getFormat("$#,##0.00;[Red]$-#,##0.00"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        numeroStyle.setDataFormat(df.getFormat("#,##0;[Red]-#,##0"));

        XSSFCellStyle porcentajeStyle = wb.createCellStyle();
        porcentajeStyle.setDataFormat(df.getFormat("#,##0.00%;[Red]-#,##0.00%"));

        XSSFCellStyle centerStyle = wb.createCellStyle();
        centerStyle.setAlignment(HorizontalAlignment.CENTER);

        ArrayList<DatabaseRecordEntity> array = makeDataABCClientes(compania, fechainicial, fechafinal);

        for(DatabaseRecordEntity record : array) {
            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(record.getString("CLAVE"));
            cell = row.createCell(colNo++);
            cell.setCellValue(record.getString("NOMBRE"));
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("COSTO_PIEZA"),0d));
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("CANT"),0d));
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("COSTO"),0d));
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("TOTAL"),0d));
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("PRC"),0d));
            cell.setCellStyle(porcentajeStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("VENTA"),0d));
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("TOTAL_VENTA"),0d));
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("PRC_VENTA"),0d));
            cell.setCellStyle(porcentajeStyle);
            cell = row.createCell(colNo++);
            cell.setCellType(XSSFCell.CELL_TYPE_FORMULA);
            cell.setCellFormula("J"+(rowNo+1)+(rowNo>1 ? "+K"+rowNo : ""));
            cell.setCellStyle(porcentajeStyle);
            cell = row.createCell(colNo++);
            cell.setCellType(XSSFCell.CELL_TYPE_FORMULA);
            cell.setCellFormula("IF(K"+(rowNo+1)+"<0.8,\"A\",IF(K"+(rowNo+1)+"<0.95,\"B\",\"C\"))");
            cell.setCellStyle(centerStyle);

            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        // Hiding Columns
        sheet.setColumnHidden(2, true);
        sheet.setColumnHidden(3, true);
        sheet.setColumnHidden(4, true);
        sheet.setColumnHidden(5, true);
        sheet.setColumnHidden(6, true);
        sheet.setColumnHidden(8, true);
        sheet.setColumnHidden(10, true);

        //
        //
        //

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }

    public void exportaABCProductos(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"ABCProductos.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String fechainicial = request.getParameter("fechainicial");
        String fechafinal = request.getParameter("fechafinal");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("productos");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        String[] headers = {
            "CLAVE", "DESCRIPCION", "COSTO PIEZA", "CANTIDAD",
            "COSTO", "TOTAL", "% COSTO",
            "VENTA", "TOTAL VENTA", "% VENTA",
            "UTILIDAD $", "% UTILIDAD"
        };

        int rowNo = 0;

        row = sheet.createRow(rowNo++);

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        XSSFDataFormat df = wb.createDataFormat();

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        monedaStyle.setDataFormat(df.getFormat("$#,##0.00;[Red]$-#,##0.00"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        numeroStyle.setDataFormat(df.getFormat("#,##0;[Red]-#,##0"));

        XSSFCellStyle porcentajeStyle = wb.createCellStyle();
        porcentajeStyle.setDataFormat(df.getFormat("#,##0.00%;[Red]-#,##0.00%"));

        ArrayList<DatabaseRecordEntity> array = makeDataABCProductos(compania, fechainicial, fechafinal);

        for(DatabaseRecordEntity record : array) {
            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(record.getString("CVE_ART"));
            cell = row.createCell(colNo++);
            cell.setCellValue(record.getString("DESCR"));
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("COSTO_PIEZA"),0d));
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("CANT"),0d));
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("COSTO"),0d));
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("TOTAL"),0d));
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("PRC"),0d));
            cell.setCellStyle(porcentajeStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("VENTA"),0d));
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("TOTAL_VENTA"),0d));
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("PRC_VENTA"),0d));
            cell.setCellStyle(porcentajeStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("UTILIDAD"),0d));
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(nullOrValue(record.getBigDecimal("PRC_UTILIDAD"),0d));
            cell.setCellStyle(porcentajeStyle);

            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        // Hiding Columns
        sheet.setColumnHidden(5, true);
        sheet.setColumnHidden(8, true);

        //
        //
        //

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }

    public void exportaDiferenciasInventarioConteo(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"DiferenciasInventarioConteo.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String flinventario = request.getParameter("flinventario");
        int conteo = Numero.getIntFromString(request.getParameter("conteo"));

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("diferencias");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        row = sheet.createRow(0);
        String[] headers = {
            "Clave", "Linea", "Descripcion", "Costo", "Ubicaciones", "Existencia", "Conteo", "Diferencia", "Valor"
        };

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        int rowNo = 1;

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        XSSFDataFormat dfMoneda = wb.createDataFormat();
        monedaStyle.setDataFormat(dfMoneda.getFormat("$#,##0.00;[Red]($#,##0.00)"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        XSSFDataFormat dfNumero = wb.createDataFormat();
        numeroStyle.setDataFormat(dfMoneda.getFormat("#,##0.00;[Red](#,##0.00)"));

        ArrayList<DatabaseRecordEntity> arrayubicaciones = ds.collection(
                "SELECT codigo, GROUP_CONCAT(DISTINCT ubicacion ORDER BY ubicacion DESC SEPARATOR '  ') AS ubicaciones "
                        +"FROM InventarioConteoUbicacion where flinventario = "+flinventario+" "
                        +"GROUP BY codigo;");
        HashMap<String, String> ubicaciones = new HashMap<>();
        for(DatabaseRecordEntity record : arrayubicaciones) {
            ubicaciones.put(record.getString("codigo"), record.getString("ubicaciones"));
        }

        ArrayList productos = ds.select(new InventarioConteoDAO(), "compania = '"+compania+"' AND flinventario = "+flinventario, "descripcion");

        for(Object object : productos) {
            InventarioConteoDAO inventarioConteoDAO = (InventarioConteoDAO)object;
            
            String dsLin = "";
            ProductoDAO productoDAO = new ProductoDAO(compania,inventarioConteoDAO.codigo);
            if (!ds.exists(productoDAO))
                dsLin = "";
            else
                dsLin = productoDAO.clavelinea;

            double existencia = 0.0;
            double conteoExistencia = 0.0;
            double diferenciaExistencia = 0.0;
            double valor = 0.0;
            switch(conteo) {
                case 1:
                    existencia = inventarioConteoDAO.existencia;
                    conteoExistencia = inventarioConteoDAO.existencia1;
                    diferenciaExistencia = conteoExistencia - existencia;
                    valor = diferenciaExistencia * inventarioConteoDAO.costo;
                    break;
                case 2:
                    existencia = inventarioConteoDAO.existencia1;
                    conteoExistencia = inventarioConteoDAO.existencia2;
                    diferenciaExistencia = conteoExistencia - existencia;
                    valor = diferenciaExistencia * inventarioConteoDAO.costo;
                    break;
                case 3:
                    existencia = inventarioConteoDAO.existencia2;
                    conteoExistencia = inventarioConteoDAO.existencia3;
                    diferenciaExistencia = conteoExistencia - existencia;
                    valor = diferenciaExistencia * inventarioConteoDAO.costo;
                    break;
            }

            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(inventarioConteoDAO.codigo);
            cell = row.createCell(colNo++);
            cell.setCellValue(dsLin);
            cell = row.createCell(colNo++);
            cell.setCellValue(inventarioConteoDAO.descripcion);
            cell = row.createCell(colNo++);
            cell.setCellValue(inventarioConteoDAO.costo);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(ubicaciones.get(inventarioConteoDAO.codigo));
            cell = row.createCell(colNo++);
            cell.setCellValue(existencia);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(conteoExistencia);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(diferenciaExistencia);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(Numero.redondea(valor));
            cell.setCellStyle(monedaStyle);

            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }

    public void exportaValuacionInventarioConteo(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"ValuacionInventarioConteo.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String flinventario = request.getParameter("flinventario");
        int conteo = Numero.getIntFromString(request.getParameter("conteo"));

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("valuacion");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        row = sheet.createRow(0);
        String[] headers = {
            "Clave", "Descripcion", "Ubicaciones", "Existencia", "Costo", "Valor"
        };

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        int rowNo = 1;

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        XSSFDataFormat dfMoneda = wb.createDataFormat();
        monedaStyle.setDataFormat(dfMoneda.getFormat("$#,##0.00"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        XSSFDataFormat dfNumero = wb.createDataFormat();
        numeroStyle.setDataFormat(dfNumero.getFormat("#,##0.00"));

        ArrayList<DatabaseRecordEntity> arrayubicaciones = ds.collection(
                "SELECT codigo, GROUP_CONCAT(DISTINCT ubicacion ORDER BY ubicacion DESC SEPARATOR '  ') AS ubicaciones "
                        +"FROM InventarioConteoUbicacion where flinventario = "+flinventario+" "
                        +"GROUP BY codigo;");
        HashMap<String, String> ubicaciones = new HashMap<>();
        for(DatabaseRecordEntity record : arrayubicaciones) {
            ubicaciones.put(record.getString("codigo"), record.getString("ubicaciones"));
        }

        ArrayList productos = ds.select(new InventarioConteoDAO(), "compania = '"+compania+"' AND flinventario = "+flinventario, "descripcion");

        for(Object object : productos) {
            InventarioConteoDAO inventarioConteoDAO = (InventarioConteoDAO)object;

            double existencia = 0.0;
            double valor = 0.0;
            switch(conteo) {
                case 1:
                    existencia = inventarioConteoDAO.existencia1;
                    valor = existencia * inventarioConteoDAO.costo;
                    break;
                case 2:
                    existencia = inventarioConteoDAO.existencia2;
                    valor = existencia * inventarioConteoDAO.costo;
                    break;
                case 3:
                    existencia = inventarioConteoDAO.existencia3;
                    valor = existencia * inventarioConteoDAO.costo;
                    break;
            }

            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(inventarioConteoDAO.codigo);
            cell = row.createCell(colNo++);
            cell.setCellValue(inventarioConteoDAO.descripcion);
            cell = row.createCell(colNo++);
            cell.setCellValue(ubicaciones.get(inventarioConteoDAO.codigo));
            cell = row.createCell(colNo++);
            cell.setCellValue(existencia);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(inventarioConteoDAO.costo);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(Numero.redondea(valor));
            cell.setCellStyle(monedaStyle);

            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }

    public void exportaValuacionInventario(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"ValuacionInventario.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String flinventario = request.getParameter("flinventario");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("valuacion");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        row = sheet.createRow(0);
        String[] headers = {
            "Clave", "Descripcion", "Existencia", "Ubicacion", "Costo", "Valor"
        };

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        int rowNo = 1;

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        XSSFDataFormat dfMoneda = wb.createDataFormat();
        monedaStyle.setDataFormat(dfMoneda.getFormat("$#,##0.00"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        XSSFDataFormat dfNumero = wb.createDataFormat();
        numeroStyle.setDataFormat(dfNumero.getFormat("#,##0.00"));

        ArrayList productos = ds.select(new InventarioDetalleDAO(), "compania = '"+compania+"' AND flinventario = "+flinventario, "descripcion");

        for(Object object : productos) {
            InventarioDetalleDAO inventarioDetalleDAO = (InventarioDetalleDAO)object;

            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(inventarioDetalleDAO.codigo);
            cell = row.createCell(colNo++);
            cell.setCellValue(inventarioDetalleDAO.descripcion);
            cell = row.createCell(colNo++);
            cell.setCellValue(inventarioDetalleDAO.existencia);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(inventarioDetalleDAO.ubicacion);
            cell = row.createCell(colNo++);
            cell.setCellValue(inventarioDetalleDAO.costo);
            cell.setCellStyle(monedaStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(Numero.redondea(inventarioDetalleDAO.costo * inventarioDetalleDAO.existencia));
            cell.setCellStyle(monedaStyle);

            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }

    public void exportaArchivoInventario(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"Inventario.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String flinventario = request.getParameter("flinventario");

        //
        InventarioDAO inventarioDAO = new InventarioDAO();
        inventarioDAO.compania = compania;
        inventarioDAO.flinventario = Integer.parseInt(flinventario);
        if (!ds.exists(inventarioDAO))
            throw new WebException("No existe este inventario ["+inventarioDAO+"].");

        if (inventarioDAO.fase==null)
            throw new WebException("No se ha realizado la Carga del Inventario ["+Constantes.ESTADO_INVENTARIO_CARGAINICIAL+"].");
        if (!(inventarioDAO.fase.compareTo(Constantes.ESTADO_INVENTARIO_AFECTADO)==0))
            throw new WebException("Solo se puede Finalizar el Inventario con el estado ["+Constantes.ESTADO_INVENTARIO_AFECTADO+"].");
        //

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("inventario");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        row = sheet.createRow(0);
        String[] headers = {
            "Clave", "Ubicaciones", "Existencias"
        };

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        int rowNo = 1;

        DecimalFormat df = new DecimalFormat("#0.00");

        DataFormat fmt = wb.createDataFormat();
        CellStyle textCellStyle = wb.createCellStyle();
        textCellStyle.setDataFormat(fmt.getFormat("@"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        XSSFDataFormat dfNumero = wb.createDataFormat();
        numeroStyle.setDataFormat(dfNumero.getFormat("#,##0.00"));

        // Obtengo las Ubicaciones
        ArrayList<DatabaseRecordEntity> arrayubicaciones = ds.collection(
                "SELECT codigo, GROUP_CONCAT(DISTINCT ubicacion ORDER BY ubicacion DESC SEPARATOR '  ') AS ubicaciones "
                        +"FROM InventarioConteoUbicacion where flinventario = "+flinventario+" "
                        +"GROUP BY codigo;");
        HashMap<String, String> ubicaciones = new HashMap<>();
        for(DatabaseRecordEntity record : arrayubicaciones) {
            ubicaciones.put(record.getString("codigo"), record.getString("ubicaciones"));
        }

        // Obtengo los registros de inventario
        ArrayList<InventarioConteoDAO> array = ds.select(new InventarioConteoDAO(), "compania = '"+compania+"' AND flinventario = "+flinventario);

        for(InventarioConteoDAO inventarioConteoDAO : array) {

            if (inventarioConteoDAO.existencia3==0.0)
                continue;

            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(inventarioConteoDAO.codigo);
            cell = row.createCell(colNo++);
            cell.setCellValue(ubicaciones.get(inventarioConteoDAO.codigo));
            cell = row.createCell(colNo++);
            cell.setCellValue(df.format(inventarioConteoDAO.existencia3));
            cell.setCellStyle(numeroStyle);

            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        //
        //
        //

        XSSFSheet sheet1 = wb.createSheet("ubicaciones");
        sheet1.setSelected(true);

        XSSFRow row1;
        XSSFCell cell1;

        row1 = sheet1.createRow(0);
        headers = new String[] {
            "Codigo", "Ubicacion", "Existencia"
        };

        colNo = 0;
        for(String header : headers) {
            cell1 = row1.createCell(colNo++);
            cell1.setCellValue(header);
            cell1.setCellStyle(headerStyle);

            sheet1.setColumnWidth(0, (header.length()*1 * 450));
        }

        rowNo = 1;

        // Obtengo los registros de inventario por ubicacion
        ArrayList<InventarioConteoUbicacionDAO> arrayU = ds.select(new InventarioConteoUbicacionDAO(), "compania = '"+compania+"' AND flinventario = "+flinventario);

        for(InventarioConteoUbicacionDAO inventarioConteoUbicacionDAO : arrayU) {
            row1 = sheet1.createRow(rowNo);
            colNo = 0;
            cell1 = row1.createCell(colNo++);
            cell1.setCellValue(inventarioConteoUbicacionDAO.codigo);
            cell1 = row1.createCell(colNo++);
            cell1.setCellValue(inventarioConteoUbicacionDAO.ubicacion);
            cell1 = row1.createCell(colNo++);
            cell1.setCellValue(inventarioConteoUbicacionDAO.existencia3);
            cell1.setCellStyle(numeroStyle);

            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet1.autoSizeColumn(colNo++);
        }

        //
        //
        //

        try (ServletOutputStream out = response.getOutputStream()) {
            wb.write(out);
        }
    }
    
    public void exportaProductividadSurtido(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"ProductividadSurtido.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String fechainicial = request.getParameter("fechainicial");
        String fechafinal = request.getParameter("fechafinal");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("productividad");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        row = sheet.createRow(0);
        String[] headers = {
            "Fecha pedido", "Fecha surtido", "# pedido", "Partidas", "Total partes",
            "Fecha inicio surtido", "Inicio surtido", "Fecha fin surtido", "Fin surtido", "Surtidor", 
            "Fecha inicio verificado", "Inicio verificado", "Fecha fin verificado", "Fin verificado",
            "Verificador", "Cliente"
        };

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        int rowNo = 1;
        
        XSSFDataFormat df = wb.createDataFormat();
        
        XSSFCellStyle dateStyle = wb.createCellStyle();
        dateStyle.setDataFormat(df.getFormat("dd/mm/yyyy"));
        
        XSSFCellStyle timeStyle = wb.createCellStyle();
        timeStyle.setDataFormat(df.getFormat("hh:mm"));
        
        //XSSFCellStyle datetimeStyle = wb.createCellStyle();
        //datetimeStyle.setDataFormat(df.getFormat("d/m/yy h:mm:ss"));
        //datetimeStyle.setDataFormat(df.getFormat("d/m/yy h:mm:ss"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        XSSFDataFormat dfNumero = wb.createDataFormat();
        numeroStyle.setDataFormat(dfNumero.getFormat("#,##0.00"));

        ArrayList<DatabaseRecordEntity> arraydatos = ds.collection(
                "SELECT p.fecreacion AS fechaPedido, os.fecha AS fechaSurtido, p.documento AS documentoSAE, p.flpedido AS numeroPedido, " +
                "		 IFNULL((SELECT COUNT(pd.flpedido) FROM PedidoDetalle pd WHERE pd.flpedido = p.flpedido),0) AS partidas, IFNULL(SUM(csd.surtidas),0) AS surtidas, " +
                "		 os.fechainicio AS inicioSurtido, os.fechatermino AS finSurtido, s.nombre AS surtidor, " +
                "		 cs.fechainicio AS inicioVerificado, cs.fechatermino AS finVerificado, v.nombre AS verificador, p.nombrecliente " +
                "FROM   ContenedorSurtido cs " +
                "       INNER JOIN Pedido p ON cs.compania = p.compania AND cs.flpedido = p.flpedido " +
                "       LEFT OUTER JOIN OrdenSurtido os ON os.flsurtido = cs.flsurtido AND os.compania = cs.compania AND os.flpedido = cs.flpedido " +
                "       LEFT OUTER JOIN ContenedorSurtidoDetalle csd ON cs.compania = csd.compania AND cs.flcontenedor = csd.flcontenedor " +
                "       LEFT OUTER JOIN Surtidor s ON os.surtidor = s.surtidor AND os.compania = s.compania " +
                "       LEFT OUTER JOIN Verificador v ON cs.verificador = v.verificador AND cs.compania = v.compania " +
                "WHERE  cs.compania = '"+compania+"' "+
                "       AND os.fechainicio between '"+fechainicial+" 00:00:00' AND '"+fechafinal+" 23:59:59' " +
                //"            OR os.fechainicio between '"+fechainicial+" 00:00:00' AND '"+fechafinal+" 23:59:59'" +
                //"            OR os.fechatermino between '"+fechainicial+" 00:00:00' AND '"+fechafinal+" 23:59:59'" +
                //"            OR cs.fechainicio between '"+fechainicial+" 00:00:00' AND '"+fechafinal+" 23:59:59'" +
                //"            OR cs.fechatermino between '"+fechainicial+" 00:00:00' AND '"+fechafinal+" 23:59:59'" +
                //"           )"+        
                "GROUP  BY cs.compania, cs.flcontenedor " +
                "ORDER  BY cs.florden");
        
        long totalPartidas = 0; 
        double totalPartes = 0;
        for(DatabaseRecordEntity record : arraydatos) {

            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(record.getDate("fechaPedido"));
            cell.setCellStyle(dateStyle);
            
            cell = row.createCell(colNo++);
            cell.setCellValue(record.getDate("fechaSurtido"));
            cell.setCellStyle(dateStyle);
            
            cell = row.createCell(colNo++);
            cell.setCellValue(record.getInt("numeroPedido"));
            
            cell = row.createCell(colNo++);
            totalPartidas += record.getLong("partidas");
            cell.setCellValue(record.getLong("partidas"));
            
            cell = row.createCell(colNo++);
            totalPartes += record.getDouble("surtidas");
            cell.setCellValue(record.getDouble("surtidas"));
            
            if(record.get("inicioSurtido")!=null){
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("inicioSurtido"));
                cell.setCellStyle(dateStyle);

                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("inicioSurtido"));
                cell.setCellStyle(timeStyle);
            }else{
                colNo++;
                colNo++;
            }
            
            if(record.get("finSurtido")!=null){
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("finSurtido"));
                cell.setCellStyle(dateStyle);

                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("finSurtido"));
                cell.setCellStyle(timeStyle);
            }else{
                colNo++;
                colNo++;
            }
            
            if(record.get("surtidor")!=null){
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getString("surtidor"));
            }else{
                colNo++;
            }
            
            if(record.get("inicioVerificado")!=null){
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("inicioVerificado"));
                cell.setCellStyle(dateStyle);
            
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("inicioVerificado"));
                cell.setCellStyle(timeStyle);
            }else{
                colNo++;
                colNo++;
            }
            
            if(record.get("finVerificado")!=null){
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("finVerificado"));
                cell.setCellStyle(dateStyle);
            
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("finVerificado"));
                cell.setCellStyle(timeStyle);
            }else{
                colNo++;
                colNo++;
            }
            
            if(record.getString("verificador")!=null){
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getString("verificador"));
            }else{
                colNo++;
            }
            
            cell = row.createCell(colNo++);
            cell.setCellValue(record.getString("nombrecliente"));

            rowNo++;
        }
        
        rowNo=rowNo+2;
        row = sheet.createRow(rowNo);
        
        cell = row.createCell(2);
        cell.setCellValue("Resultado:");
                
        cell = row.createCell(3);
        cell.setCellValue(totalPartidas);
                
        cell = row.createCell(4);
        cell.setCellValue(totalPartes);
        

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }
    
    public void exportaProductividadVerificador(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"ProductividadVerificador.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String fechainicial = request.getParameter("fechainicial");
        String fechafinal = request.getParameter("fechafinal");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("productividad");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        row = sheet.createRow(0);
        String[] headers = {
            "Fecha pedido", "Fecha surtido", "# pedido", "Partidas", "Total partes",
            "Fecha inicio surtido", "Inicio surtido", "Fecha fin surtido", "Fin surtido", "Surtidor", 
            "Fecha inicio verificado", "Inicio verificado", "Fecha fin verificado", "Fin verificado",
            "Verificador", "Cliente"
        };

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        int rowNo = 1;
        
        XSSFDataFormat df = wb.createDataFormat();
        
        XSSFCellStyle dateStyle = wb.createCellStyle();
        dateStyle.setDataFormat(df.getFormat("dd/mm/yyyy"));
        
        XSSFCellStyle timeStyle = wb.createCellStyle();
        timeStyle.setDataFormat(df.getFormat("hh:mm"));
        
        //XSSFCellStyle datetimeStyle = wb.createCellStyle();
        //datetimeStyle.setDataFormat(df.getFormat("d/m/yy h:mm:ss"));
        //datetimeStyle.setDataFormat(df.getFormat("d/m/yy h:mm:ss"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        XSSFDataFormat dfNumero = wb.createDataFormat();
        numeroStyle.setDataFormat(dfNumero.getFormat("#,##0.00"));

        ArrayList<DatabaseRecordEntity> arraydatos = ds.collection(
                "SELECT p.fecreacion AS fechaPedido, os.fecha AS fechaSurtido, p.documento AS documentoSAE, p.flpedido AS numeroPedido, " +
                "		 IFNULL((SELECT COUNT(pd.flpedido) FROM PedidoDetalle pd WHERE pd.flpedido = p.flpedido),0) AS partidas, IFNULL(SUM(csd.surtidas),0) AS surtidas, " +
                "		 os.fechainicio AS inicioSurtido, os.fechatermino AS finSurtido, s.nombre AS surtidor, " +
                "		 cs.fechainicio AS inicioVerificado, cs.fechatermino AS finVerificado, v.nombre AS verificador, p.nombrecliente " +
                "FROM   ContenedorSurtido cs " +
                "       INNER JOIN Pedido p ON cs.compania = p.compania AND cs.flpedido = p.flpedido " +
                "       LEFT OUTER JOIN OrdenSurtido os ON os.flsurtido = cs.flsurtido AND os.compania = cs.compania AND os.flpedido = cs.flpedido " +
                "       LEFT OUTER JOIN ContenedorSurtidoDetalle csd ON cs.compania = csd.compania AND cs.flcontenedor = csd.flcontenedor " +
                "       LEFT OUTER JOIN Surtidor s ON os.surtidor = s.surtidor AND os.compania = s.compania " +
                "       LEFT OUTER JOIN Verificador v ON cs.verificador = v.verificador AND cs.compania = v.compania " +
                "WHERE  cs.compania = '"+compania+"' "+
                "       AND cs.fechainicio between '"+fechainicial+" 00:00:00' AND '"+fechafinal+" 23:59:59' " +
                //"            OR os.fechainicio between '"+fechainicial+" 00:00:00' AND '"+fechafinal+" 23:59:59'" +
                //"            OR os.fechatermino between '"+fechainicial+" 00:00:00' AND '"+fechafinal+" 23:59:59'" +
                //"            OR cs.fechainicio between '"+fechainicial+" 00:00:00' AND '"+fechafinal+" 23:59:59'" +
                //"            OR cs.fechatermino between '"+fechainicial+" 00:00:00' AND '"+fechafinal+" 23:59:59'" +
                //"           )"+        
                "GROUP  BY cs.compania, cs.flcontenedor " +
                "ORDER  BY cs.florden");
        
        long totalPartidas = 0; 
        double totalPartes = 0;
        for(DatabaseRecordEntity record : arraydatos) {

            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(record.getDate("fechaPedido"));
            cell.setCellStyle(dateStyle);
            
            cell = row.createCell(colNo++);
            cell.setCellValue(record.getDate("fechaSurtido"));
            cell.setCellStyle(dateStyle);
            
            cell = row.createCell(colNo++);
            cell.setCellValue(record.getInt("numeroPedido"));
            
            cell = row.createCell(colNo++);
            totalPartidas += record.getLong("partidas");
            cell.setCellValue(record.getLong("partidas"));
            
            cell = row.createCell(colNo++);
            totalPartes += record.getDouble("surtidas");
            cell.setCellValue(record.getDouble("surtidas"));
            
            if(record.get("inicioSurtido")!=null){
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("inicioSurtido"));
                cell.setCellStyle(dateStyle);

                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("inicioSurtido"));
                cell.setCellStyle(timeStyle);
            }else{
                colNo++;
                colNo++;
            }
            
            if(record.get("finSurtido")!=null){
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("finSurtido"));
                cell.setCellStyle(dateStyle);

                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("finSurtido"));
                cell.setCellStyle(timeStyle);
            }else{
                colNo++;
                colNo++;
            }
            
            if(record.get("surtidor")!=null){
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getString("surtidor"));
            }else{
                colNo++;
            }
            
            if(record.get("inicioVerificado")!=null){
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("inicioVerificado"));
                cell.setCellStyle(dateStyle);
            
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("inicioVerificado"));
                cell.setCellStyle(timeStyle);
            }else{
                colNo++;
                colNo++;
            }
            
            if(record.get("finVerificado")!=null){
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("finVerificado"));
                cell.setCellStyle(dateStyle);
            
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getDate("finVerificado"));
                cell.setCellStyle(timeStyle);
            }else{
                colNo++;
                colNo++;
            }
            
            if(record.getString("verificador")!=null){
                cell = row.createCell(colNo++);
                cell.setCellValue(record.getString("verificador"));
            }else{
                colNo++;
            }
            
            cell = row.createCell(colNo++);
            cell.setCellValue(record.getString("nombrecliente"));

            rowNo++;
        }
        
        rowNo=rowNo+2;
        row = sheet.createRow(rowNo);
        
        cell = row.createCell(2);
        cell.setCellValue("Resultado:");
                
        cell = row.createCell(3);
        cell.setCellValue(totalPartidas);
                
        cell = row.createCell(4);
        cell.setCellValue(totalPartes);
        

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }
    
    public void exportaAjustesInventario(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Content-Disposition", "attachment;filename=\"AjustesInventarios.xlsx\"");
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String fechainicial = request.getParameter("fechainicial");
        String fechafinal = request.getParameter("fechafinal");
        String personal = request.getParameter("personal");
        String codigo = request.getParameter("codigo");

        XSSFWorkbook wb = new XSSFWorkbook();

        XSSFSheet sheet = wb.createSheet("Ajustes");
        sheet.setSelected(true);

        XSSFRow row;
        XSSFCell cell;

        XSSFCellStyle headerStyle = wb.createCellStyle();
        XSSFFont fontHeader = wb.createFont();
        fontHeader.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
        fontHeader.setColor(new XSSFColor(Color.white));
        headerStyle.setFont(fontHeader);
        headerStyle.setFillPattern(XSSFCellStyle.SOLID_FOREGROUND);
        headerStyle.setFillForegroundColor(new XSSFColor(Color.lightGray));

        String[] headers = {
            "Usuario", "Motivo Ajuste", "Fecha Ajuste", "Codigo", "Almacen", "Cantidad Ajustada", "Exist Ini Alm", "Exist Fin Alm", "Exist Ini Prod", "Exist Fin Prod"
        };

        int rowNo = 0;

        row = sheet.createRow(rowNo++);

        int colNo = 0;
        for(String header : headers) {
            cell = row.createCell(colNo++);
            cell.setCellValue(header);
            cell.setCellStyle(headerStyle);

            sheet.setColumnWidth(0, (header.length()*1 * 450));
        }

        XSSFDataFormat df = wb.createDataFormat();

        XSSFCellStyle monedaStyle = wb.createCellStyle();
        monedaStyle.setDataFormat(df.getFormat("$#,##0.00;[Red]$-#,##0.00"));

        XSSFCellStyle numeroStyle = wb.createCellStyle();
        numeroStyle.setDataFormat(df.getFormat("#,##0;[Red]-#,##0"));

        XSSFCellStyle datetimeStyle = wb.createCellStyle();
        datetimeStyle.setDataFormat(df.getFormat("d/m/yy h:mm:ss"));

        StringBuilder whereAjustes = new StringBuilder();
        whereAjustes.append("ai.compania = '").append(compania).append("' ");
        if (fechainicial!=null)
            whereAjustes.append("AND ai.fechaajuste >= '").append(fechainicial).append(" 00:00:00' ");
        if (fechafinal!=null)
            whereAjustes.append("AND ai.fechaajuste <= '").append(fechafinal).append(" 23:59:59' ");
        if (personal!=null)
            whereAjustes.append("AND ai.usuario = '").append(personal).append("' ");
        if (codigo!=null)
            whereAjustes.append("AND aid.codigo LIKE '%").append(codigo).append("%' ");
        

        AjustesInventarioCollection ajustesInventarioCollection = new AjustesInventarioCollection();
        ArrayList<AjustesInventarioCollection> ajustesInventario = ds.collection(new AjustesInventarioCollection(),
                ajustesInventarioCollection.getSQL(whereAjustes.toString()));

        
        for(AjustesInventarioCollection ajustes : ajustesInventario) {
            row = sheet.createRow(rowNo);
            colNo = 0;
            cell = row.createCell(colNo++);
            cell.setCellValue(ajustes.usuario);
            cell = row.createCell(colNo++);
            cell.setCellValue(ajustes.motivoajuste);
            cell = row.createCell(colNo++);
            cell.setCellValue(ajustes.fechaajuste);
            cell.setCellStyle(datetimeStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(ajustes.codigo);
            cell = row.createCell(colNo++);
            cell.setCellValue(ajustes.almacen);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(ajustes.cantidad);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(ajustes.existenciainicialalmacen);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(ajustes.existenciafinalalmacen);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(ajustes.existenciatotalinicial);
            cell.setCellStyle(numeroStyle);
            cell = row.createCell(colNo++);
            cell.setCellValue(ajustes.existenciatotalfinal);
            cell.setCellStyle(numeroStyle);
                       
            rowNo++;
        }

        colNo = 0;
        for(String header : headers) {
            sheet.autoSizeColumn(colNo++);
        }

        ServletOutputStream out = response.getOutputStream();
        wb.write(out);
        out.close();
    }

    private double nullOrValue(BigDecimal value, double defValue) {
        if (value==null)
            return defValue;
        return value.doubleValue();
    }

    private ArrayList<DatabaseRecordEntity> makeDataABCClientes(String compania, String fechainicial, String fechafinal) throws Exception {
        ArrayList<DatabaseRecordEntity> array = new ArrayList<>();

        log.debug("Conectando a ASPEL ...");
        DatabaseDataSource databaseDataSource = new DatabaseDataSource(compania);
        Connection connection = databaseDataSource.getConnection();
        DatabaseServices dsA = new DatabaseServices(connection);

        String catalogos = Configuracion.getInstance().getProperty(compania+".aspel.catalogos");
        if (catalogos==null)
            catalogos = compania;

        try {
            dsA.beginTransaction();
            dsA.update("recreate table VENTAS"+catalogos+" "
                    + "(TIP_DOC VARCHAR(1), CVE_DOC VARCHAR(20), STATUS VARCHAR(1), CVE_CLPV VARCHAR(10), CVE_VEND VARCHAR(5), CVE_PEDI VARCHAR(20), FECHA_DOC TIMESTAMP, "
                    + "NUM_PAR	INTEGER, CVE_ART VARCHAR(16), UNI_VENTA	VARCHAR(10), COST DECIMAL(18,4), CANT DECIMAL(18,4), PREC DECIMAL(18,4), TOT_PARTIDA DECIMAL(18,4), "
                    + "DESC1 DECIMAL(18,4), TOT_DESC1 DECIMAL(18,4), IMPU4 DECIMAL(18,4), TOTIMP4 DECIMAL(18,4), TOTAL_SIMP DECIMAL(18,4), "
                    + "TOTAL DECIMAL(18,4), TOTAL_COSTO DECIMAL(18,4));");
            dsA.commit();

            dsA.beginTransaction();
            dsA.update("insert into VENTAS"+catalogos+" "
                    + "select f.TIP_DOC, f.CVE_DOC, f.STATUS, f.CVE_CLPV, f.CVE_VEND, f.CVE_PEDI, f.FECHA_DOC, "
                    + "fp.NUM_PAR, fp.CVE_ART, fp.UNI_VENTA, fp.COST, fp.CANT, fp.PREC, fp.TOT_PARTIDA, "
                    + "fp.DESC1, (fp.TOT_PARTIDA*(fp.DESC1/100.0)) AS TOT_DESC1, fp.IMPU4, fp.TOTIMP4, "
                    + "(fp.TOT_PARTIDA-(fp.TOT_PARTIDA*(fp.DESC1/100.0))) AS TOTAL_SIMP, "
                    + "(fp.TOT_PARTIDA-(fp.TOT_PARTIDA*(fp.DESC1/100.0))+fp.TOTIMP4) AS TOTAL, "
                    + "(fp.COST*fp.CANT) AS TOTAL_COSTO "
                    + "from FACTF"+catalogos+" f inner join PAR_FACTF"+catalogos+" fp ON f.CVE_DOC = fp.CVE_DOC "
                    + "where f.FECHA_DOC between '"+fechainicial+" 00:00:00' AND '"+fechafinal+" 00:00:00' "
                    + "and f.STATUS not in ('C');");
            dsA.commit();

            dsA.beginTransaction();
            dsA.update("recreate table CABC"+catalogos+" "
                    + "(CLAVE VARCHAR(10), NOMBRE VARCHAR(120), CANT DECIMAL(18,4), "
                    + "COSTO DECIMAL(18,4), COSTO_PIEZA DECIMAL(18,4), "
                    + "VENTA DECIMAL (18,4), VENTA_PIEZA DECIMAL(18,4), "
                    + "TOTAL DECIMAL(18,4), PRC DECIMAL(18,10),"
                    + "TOTAL_VENTA DECIMAL(18,4), PRC_VENTA DECIMAL(18,10));");
            dsA.commit();

            dsA.beginTransaction();
            dsA.update("insert into CABC"+catalogos+" "
                    + "select v.CVE_CLPV, c.NOMBRE, SUM(CANT) AS CANT, SUM(TOTAL_COSTO) AS COSTO, 0, SUM(TOTAL_SIMP) AS VENTA, 0, 0, 0, 0, 0 "
                    + "from VENTAS"+catalogos+" v left join CLIE"+catalogos+" c on v.CVE_CLPV = c.CLAVE "
                    + "group by v.CVE_CLPV, c.NOMBRE;");
            dsA.commit();

            dsA.collection("select rdb$set_context('USER_SESSION', 'TOTAL', "
                    + "(select sum(COSTO) from CABC"+catalogos+")) "
                    + "from rdb$database;");
            dsA.collection("select rdb$set_context('USER_SESSION', 'TOTAL_VENTA', "
                    + "(select sum(VENTA) from CABC"+catalogos+")) "
                    + "from rdb$database;");

            dsA.beginTransaction();
            dsA.update("update CABC"+catalogos+" set TOTAL = CAST(rdb$get_context('USER_SESSION', 'TOTAL') AS DECIMAL(18,4));");
            dsA.update("update CABC"+catalogos+" set TOTAL_VENTA = CAST(rdb$get_context('USER_SESSION', 'TOTAL_VENTA') AS DECIMAL(18,4));");
            dsA.update("update CABC"+catalogos+" set COSTO_PIEZA = COSTO / CANT where CANT <> 0;");
            dsA.update("update CABC"+catalogos+" set VENTA_PIEZA = VENTA / CANT where CANT <> 0;");
            dsA.update("update CABC"+catalogos+" set PRC = COSTO / TOTAL;");
            dsA.update("update CABC"+catalogos+" set PRC_VENTA = VENTA / TOTAL_VENTA;");
            dsA.commit();

            array = dsA.collection("select CLAVE, NOMBRE, COSTO_PIEZA, CANT, COSTO, PRC, TOTAL, VENTA, TOTAL_VENTA, PRC_VENTA "
                    + "from CABC"+catalogos+" "
                    + "order by PRC_VENTA desc;");

        } catch(Exception e) {
            dsA.rollback();

            log.error(e.getMessage(), e);
        } finally {
            log.debug("Cierro conexion ...");
            connection.close();
            databaseDataSource.close();
        }

        return array;
    }

    private ArrayList<DatabaseRecordEntity> makeDataABCProductos(String compania, String fechainicial, String fechafinal) throws Exception {
        ArrayList<DatabaseRecordEntity> array = new ArrayList<>();

        log.debug("Conectando a ASPEL ...");
        DatabaseDataSource databaseDataSource = new DatabaseDataSource(compania);
        Connection connection = databaseDataSource.getConnection();
        DatabaseServices dsA = new DatabaseServices(connection);

        String catalogos = Configuracion.getInstance().getProperty(compania+".aspel.catalogos");
        if (catalogos==null)
            catalogos = compania;

        try {
            dsA.beginTransaction();
            dsA.update("recreate table VENTAS"+catalogos+" "
                    + "(TIP_DOC VARCHAR(1), CVE_DOC VARCHAR(20), STATUS VARCHAR(1), CVE_CLPV VARCHAR(10), CVE_VEND VARCHAR(5), CVE_PEDI VARCHAR(20), FECHA_DOC TIMESTAMP, "
                    + "NUM_PAR	INTEGER, CVE_ART VARCHAR(16), UNI_VENTA	VARCHAR(10), COST DECIMAL(18,4), CANT DECIMAL(18,4), PREC DECIMAL(18,4), TOT_PARTIDA DECIMAL(18,4), "
                    + "DESC1 DECIMAL(18,4), TOT_DESC1 DECIMAL(18,4), IMPU4 DECIMAL(18,4), TOTIMP4 DECIMAL(18,4), TOTAL_SIMP DECIMAL(18,4), "
                    + "TOTAL DECIMAL(18,4), TOTAL_COSTO DECIMAL(18,4));");
            dsA.commit();

            dsA.beginTransaction();
            dsA.update("insert into VENTAS"+catalogos+" "
                    + "select f.TIP_DOC, f.CVE_DOC, f.STATUS, f.CVE_CLPV, f.CVE_VEND, f.CVE_PEDI, f.FECHA_DOC, "
                    + "fp.NUM_PAR, fp.CVE_ART, fp.UNI_VENTA, fp.COST, fp.CANT, fp.PREC, fp.TOT_PARTIDA, "
                    + "fp.DESC1, (fp.TOT_PARTIDA*(fp.DESC1/100.0)) AS TOT_DESC1, fp.IMPU4, fp.TOTIMP4, "
                    + "(fp.TOT_PARTIDA-(fp.TOT_PARTIDA*(fp.DESC1/100.0))) AS TOTAL_SIMP, "
                    + "(fp.TOT_PARTIDA-(fp.TOT_PARTIDA*(fp.DESC1/100.0))+fp.TOTIMP4) AS TOTAL, "
                    + "(fp.COST*fp.CANT) AS TOTAL_COSTO "
                    + "from FACTF"+catalogos+" f inner join PAR_FACTF"+catalogos+" fp ON f.CVE_DOC = fp.CVE_DOC "
                    + "where f.FECHA_DOC between '"+fechainicial+" 00:00:00' AND '"+fechafinal+" 00:00:00' "
                    + "and f.STATUS not in ('C');");
            dsA.commit();

            dsA.beginTransaction();
            dsA.update("recreate table CABC"+catalogos+" "
                    + "(CVE_ART VARCHAR(16), DESCR VARCHAR(40), CANT DECIMAL(18,4), "
                    + "COSTO DECIMAL(18,4), COSTO_PIEZA DECIMAL(18,4), "
                    + "VENTA DECIMAL (18,4), VENTA_PIEZA DECIMAL(18,4), "
                    + "TOTAL DECIMAL(18,4), PRC DECIMAL(18,10),"
                    + "TOTAL_VENTA DECIMAL(18,4), PRC_VENTA DECIMAL(18,10),"
                    + "UTILIDAD DECIMAL(18,4), PRC_UTILIDAD DECIMAL(18,10));");
            dsA.commit();

            dsA.beginTransaction();
            dsA.update("insert into CABC"+catalogos+" "
                    + "select v.CVE_ART, i.DESCR, SUM(CANT) AS CANT, SUM(TOTAL_COSTO) AS COSTO, 0, SUM(TOTAL_SIMP) AS VENTA, 0, 0, 0, 0, 0, 0, 0 "
                    + "from VENTAS"+catalogos+" v left join INVE"+catalogos+" i on v.CVE_ART = i.CVE_ART "
                    + "group by v.CVE_ART, i.DESCR;");
            dsA.commit();

            dsA.collection("select rdb$set_context('USER_SESSION', 'TOTAL', "
                    + "(select sum(COSTO) from CABC"+catalogos+")) "
                    + "from rdb$database;");
            dsA.collection("select rdb$set_context('USER_SESSION', 'TOTAL_VENTA', "
                    + "(select sum(VENTA) from CABC"+catalogos+")) "
                    + "from rdb$database;");

            dsA.beginTransaction();
            dsA.update("update CABC"+catalogos+" set TOTAL = CAST(rdb$get_context('USER_SESSION', 'TOTAL') AS DECIMAL(18,4));");
            dsA.update("update CABC"+catalogos+" set TOTAL_VENTA = CAST(rdb$get_context('USER_SESSION', 'TOTAL_VENTA') AS DECIMAL(18,4));");
            dsA.update("update CABC"+catalogos+" set COSTO_PIEZA = COSTO / CANT where CANT <> 0;");
            dsA.update("update CABC"+catalogos+" set VENTA_PIEZA = VENTA / CANT where CANT <> 0;");
            dsA.update("update CABC"+catalogos+" set PRC = COSTO / TOTAL;");
            dsA.update("update CABC"+catalogos+" set PRC_VENTA = VENTA / TOTAL_VENTA;");
            dsA.update("update CABC"+catalogos+" set UTILIDAD = VENTA - COSTO;");
            dsA.update("update CABC"+catalogos+" set PRC_UTILIDAD = UTILIDAD / COSTO where COSTO <> 0;");
            dsA.commit();

            array = dsA.collection("select CVE_ART, DESCR, COSTO_PIEZA, CANT, COSTO, PRC, TOTAL, VENTA, TOTAL_VENTA, PRC_VENTA, UTILIDAD, PRC_UTILIDAD "
                    + "from CABC"+catalogos+" "
                    + "order by PRC_VENTA desc;");

        } catch(Exception e) {
            dsA.rollback();

            log.error(e.getMessage(), e);
        } finally {
            log.debug("Cierro conexion ...");
            connection.close();
            databaseDataSource.close();
        }

        return array;
    }
}
