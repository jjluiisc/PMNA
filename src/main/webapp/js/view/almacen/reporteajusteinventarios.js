
function initReporte() {
    notify_info("Listo.");
}

function validaParametrosReporte() {
    var $form = $("#parametros");
    var pass = validaDatosForma($form);
    if (!pass)
        notify_error("Hay errores con los par&aacute;metros, favor de corregirlosp.");
    return pass;
}

function getWhereAjustesInventario() {
    var parametros = getValoresForma("#parametros");
    parametros["compania"] = usuario.compania;
    parametros["usuario"] = usuario.usuario;

    var whereAjustesInventario = "";
    whereAjustesInventario += "ai.compania = '"+parametros.compania+"' ";
    if (parametros.fechainicial!=="")
        whereAjustesInventario += "AND ai.fechaajuste >= '"+parametros.fechainicial+" 00:00:00' ";
    if (parametros.fechafinal!=="")
        whereAjustesInventario += "AND ai.fechaajuste <= '"+parametros.fechafinal+" 23:59:59' ";
    if (parametros.personal!=="")
        whereAjustesInventario += "AND ai.usuario = '"+parametros.personal+"' ";
    if (parametros.codigo!=="")
        whereAjustesInventario += "AND codigo = '"+parametros.codigo+"'";
    return whereAjustesInventario;
}

function verDatos() {
    if (!validaParametrosReporte())
        return;

    var parametros;

    parametros = {
        coleccion: "mx.com.quezada.web.collection.AjustesInventarioCollection",
        where: getWhereAjustesInventario(),
        height: 370,
        title: "Ajustes de Inventario",
        datafields: [
            {name: "compania", type: "string"},
            {name: "usuario", type: "string"},
            {name: "motivoajuste", type: "string"},
            {name: "fechaajuste", type: "date"},
            {name: "codigo", type: "string"},
            {name: "almacen", type: "number"},
            {name: "cantidad", type: "number"},
            {name: "existenciainicialalmacen", type: "number"},
            {name: "existenciafinalalmacen", type: "number"},
            {name: "existenciatotalinicial", type: "number"},
            {name: "existenciatotalfinal", type: "number"}
        ],
        
        columns: [
            {text: "Usuario", datafield: "usuario", width: "20%", cellsalign: "right"},
            {text: "Motivo Ajuste", datafield: "motivoajuste", width: "20%", cellsalign: "right"},
            {text: "Fecha Ajuste", datafield: "fechaajuste", width: "20%", cellsformat: "d/M/yyyy HH:mm:ss"},
            {text: "Codigo", datafield: "codigo", width: "15%"},
            {text: "Almacen", datafield: "almacen", width: "10%"},
            {text: "Cantidad Ajustada", datafield: "cantidad", width: "15%", cellsalign: "right"},
            {text: "Exis. Ini. Alm.", datafield: "existenciainicialalmacen", width: "15%", cellsalign: "right"},
            {text: "Exis. Fin. Alm.", datafield: "existenciafinalalmacen", width: "15%", cellsalign: "right"},
            {text: "Exis. Ini. Prod.", datafield: "existenciatotalinicial", width: "15%", cellsalign: "right"},
            {text: "Exis. Fin. Prod.", datafield: "existenciatotalfinal", width: "15%", cellsalign: "right"}
        ]
    };    

    var onFail = function(err) {
        var mensaje = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
    };
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            notify_warning(response.mensaje);
        } else {
            notify_error(response.exception);
        }
    };
    var onComplete = function(response) {
        dibujaTablaDatos(parametros, response);
        notify_info("Listo.");
    };
    coleccion(parametros.coleccion, parametros.where, onComplete, onError, onFail);
}

function dibujaTablaDatos(parametros, response) {
    var source = {
        localdata: response,
        datafields: parametros.datafields,
        datatype: "array"
    };
    var dataAdapter = new $.jqx.dataAdapter(source);
    var $grid = $("<div id=\"grid_datos\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: parametros.height,
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: parametros.columns
    });

    var $datos = $("#datos");
    $datos.empty();
    $datos.append($grid);
}

function generarReporte() {
    if (!validaParametrosReporte())
        return;

    var parametros = getValoresForma("#parametros");
    parametros["compania"] = usuario.compania;
    parametros["usuario"] = usuario.usuario;
    
    var reporte = "AjustesInventario";
    
    notify_secondary("Generando Reporte ...");

    var complete = function() {
        notify_success("Reporte Generado.");
    };
    download("ExportadorExcel?export="+reporte+getValoresParametros(parametros), complete);
}
