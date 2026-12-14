function initComprobantesPago() {
    creaGridComprobantesPago();
    obtenComprobantesPago();

    notify_info("Listo.");
}

var filterColor = "#FFFECF";
var filtros = {};

function filtroCampo(button, campo) {
    if (button.style.backgroundColor)
        button.style.removeProperty("background-color");
    else
        button.style.backgroundColor = filterColor;
    var aplica = button.style.backgroundColor ? true : false;

    var $input = $("#comprobantespago-datos [name="+campo+"]");
    filtros[campo] = aplica ? $input.val() : null;

    obtenComprobantesPago();
}

function aplicaFiltro(campo) {
    var $input = $("#comprobantespago-datos [name="+campo+"]");
    filtros[campo] = $input.val();

    obtenComprobantesPago();
}

var sourceGrid;

function creaGridComprobantesPago() {
    sourceGrid = {
        localdata: [],
        datafields: [
            {name: "compania", type: "string"},
            {name: "cliente", type: "string"},
            {name: "nombre", type: "string"},
            {name: "documento", type: "string"},
            {name: "fecreacion", type: "string"},
            {name: "numpago", type: "number"},
            {name: "pago", type: "number"},
            {name: "uuid", type: "string"}
        ],
        datatype: "array"
    };
    var cellclass = function (row, columnfield, value) {
        var status = sourceGrid.localdata[row].status;
        return "";
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
    var $grid = $("<div id=\"grid_comprobantespago\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "400px",
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Cliente", datafield: "cliente", width: "10%", cellclassname: cellclass},
            {text: "Nombre", datafield: "nombre", width: "15%", cellclassname: cellclass},
            {text: "Factura Orig.", datafield: "documento", width: "7%", cellclassname: cellclass},
            {text: "Fecha", datafield: "fecreacion", width: "14%", cellclassname: cellclass},
            {text: "Num. Pago", datafield: "numpago", cellsalign: "right", cellsformat: "f0", width: "10%", cellclassname: cellclass},
            {text: "Pago", datafield: "pago", cellsalign: "right", cellsformat: "f0", width: "10%", cellclassname: cellclass},
            {text: "UUID", datafield: "uuid", width: "34%", cellclassname: cellclass}
        ],
        ready: function() {
            //$grid.jqxGrid("selectrow", 0);
            //$grid.jqxGrid("focus");
        }
    });
    $grid.on("rowunselect", function (event) {
        var unselectedrowindex = event.args.rowindex;

        $grid.jqxGrid("refresh");
    });
    $grid.on("rowselect", function (event) {
        var selectedrowindex = event.args.rowindex;
        if (selectedrowindex===-1)
            return;

        $grid.jqxGrid("refresh");

        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
            pasaValoresForma("#comprobantespago-datos", rowdata);

            var $btn = $("#btn-detalles");
            if ($btn.hasClass("active"))
                consultaDetalles(rowdata);
        }
    });

    $("#comprobantespago").append($grid);
}

function obtenComprobantesPago() {
    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al buscar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(msg);
    };
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            precaucion(response.mensaje, onAceptar);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptar);
            notify_error(response.exception);
        }
        var array = {};
        muestraComprobantesPago(array);
    };
    var onComplete = function(response) {
        muestraComprobantesPago(response);
        notify_info("Listo.");
    };

    var where = "cps.compania = '"+usuario.compania+"' AND cps.uuid IS NOT NULL ";

    var properties = getProperties(filtros);
    properties.forEach(function(element) {
        if (filtros[element]) {
            if (element==="cliente"){
                var $cliente = $("#comprobantespago-datos [name=cliente]");
                var cliente = $cliente.val();
                where += "AND cps.cliente = '"+cliente+"' ";
            }
            if (element==="documento"){
                var $documento = $("#comprobantespago-datos [name=documento]");
                var documento = $documento.val();
                where += "AND cp.documento = '"+documento+"' ";
            }
            if (element==="uuid"){
                var $uuid = $("#comprobantespago-datos [name=uuid]");
                var uuid = $uuid.val();
                where += "AND cps.uuid = '"+uuid+"' ";
            }
        }
    });

    notify_secondary("Buscando los registros de Contenedores Surtido ...");
    coleccion("mx.com.quezada.web.collection.ComprobantesPagoCollection", where,
        onComplete, onError, onFail);
}

function muestraComprobantesPago(response) {
    sourceGrid.localdata = response;

    var $grid = $("#grid_comprobantespago");
    $grid.jqxGrid("updatebounddata", "cells");
    $grid.jqxGrid("removesort");
    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function xmlComprobantePago() {
    var $grid = $("#grid_comprobantespago");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun Comprobante de Pago.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var selectedrowindex = rowindexes[0];
    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
    
    var parametros = {};
    parametros["compania"] = rowdata.compania;
    parametros["cliente"] = rowdata.cliente;
    parametros["documento"] = rowdata.documento;
    parametros["uuid"] = rowdata.uuid;

    var complete = function() {
        notify_success("Reporte Generado.");
    };
    download("DownloadsXML?"+getValoresParametros(parametros), complete);
    cwm();
}

function pdfComprobantePago() {
    var $grid = $("#grid_comprobantespago");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun Comprobante de Pago.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var selectedrowindex = rowindexes[0];
    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
    
    var parametros = {};
    parametros["compania"] = rowdata.compania;
    parametros["uuid"] = rowdata.uuid;
    ejecutaReporte('Comprobante','compania='+rowdata.compania+'&uuid='+rowdata.uuid);   
}

function validaParametrosReporte() {
    var $form = $("#comprobantespago-datos");
    var pass = validaDatosForma($form);
    if (!pass)
        notify_error("Hay errores con los par&aacute;metros, favor de corregirlos.");
    return pass;
}

function generarReporte() {
    if (!validaParametrosReporte())
        return;
    
    var where = "";
    
    var properties = getProperties(filtros);
    properties.forEach(function(element) {
        if (filtros[element]) {
            if (element==="cliente"){
                var $cliente = $("#comprobantespago-datos [name=cliente]");
                var cliente = $cliente.val();
                where += "AND cps.cliente = '"+cliente+"' ";
            }
            if (element==="documento"){
                var $documento = $("#comprobantespago-datos [name=documento]");
                var documento = $documento.val();
                where += "AND cp.documento = '"+documento+"' ";
            }
            if (element==="uuid"){
                var $uuid = $("#comprobantespago-datos [name=uuid]");
                var uuid = $uuid.val();
                where += "AND cps.uuid = '"+uuid+"' ";
            }
        }
    });

    var parametros = getValoresForma("#comprobantespago-datos");
    parametros["compania"] = usuario.compania;
    parametros["usuario"] = usuario.usuario;
    parametros["where"] = where;

    var reporte = "ComprobantesPago";

    notify_secondary("Generando Reporte ...");

    var complete = function() {
        notify_success("Reporte Generado.");
    };
    download("ExportadorExcel?export="+reporte+getValoresParametros(parametros), complete);
}


