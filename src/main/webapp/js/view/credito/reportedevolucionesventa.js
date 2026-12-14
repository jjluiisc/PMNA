function initDevolucionesCliente() {
    creaGridDevolucionesCliente();
    obtenDevolucionesCliente();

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

    var $input = $("#devolucionescliente-datos [name="+campo+"]");
    filtros[campo] = aplica ? $input.val() : null;

    obtenDevolucionesCliente();
}

function aplicaFiltro(campo) {
    var $input = $("#devolucionescliente-datos [name="+campo+"]");
    filtros[campo] = $input.val();

    obtenDevolucionesCliente();
}

var sourceGrid;

function creaGridDevolucionesCliente() {
    sourceGrid = {
        localdata: [],
        datafields: [
            {name: "compania", type: "string"},
            {name: "flventadevolucion", type: "number"},
            {name: "cliente", type: "string"},
            {name: "nombre", type: "string"},
            {name: "seriedocumento", type: "String"},
            {name: "documento", type: "string"},
            {name: "fecreacion", type: "string"},
            {name: "referencia", type: "String"},
            {name: "almacen", type: "number"},
            {name: "usuario", type: "String"},
            {name: "uuid", type: "string"}
        ],
        datatype: "array"
    };
    var cellclass = function (row, columnfield, value) {
        var status = sourceGrid.localdata[row].status;
        return "";
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
    var $grid = $("<div id=\"grid_devolucionescliente\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "400px",
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Folio", datafield: "flventadevolucion", width: "5%", cellclassname: cellclass},
            {text: "Cliente", datafield: "cliente", width: "10%", cellclassname: cellclass},
            {text: "Nombre", datafield: "nombre", width: "15%", cellclassname: cellclass},
            {text: "Serie Doc.", datafield: "seriedocumento", width: "10%", cellclassname: cellclass},
            {text: "Documento Orig.", datafield: "documento", width: "10%", cellclassname: cellclass},
            {text: "Fecha", datafield: "fecreacion", width: "15%", cellclassname: cellclass},
            {text: "Referencia", datafield: "referencia", cellsalign: "right", cellsformat: "f0", width: "10%", cellclassname: cellclass},
            {text: "UUID", datafield: "uuid", width: "30%", cellclassname: cellclass}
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
            pasaValoresForma("#devolucionescliente-datos", rowdata);

            var $btn = $("#btn-detalles");
            if ($btn.hasClass("active"))
                consultaDetalles(rowdata);
        }
    });

    $("#devolucionescliente").append($grid);
}

function obtenDevolucionesCliente() {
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
        muestraDevolucionesCliente(array);
    };
    var onComplete = function(response) {
        muestraDevolucionesCliente(response);
        notify_info("Listo.");
    };

    var where = "dv.compania = '"+usuario.compania+"' AND dv.status = 'FI'";

    var properties = getProperties(filtros);
    properties.forEach(function(element) {
        if (filtros[element]) {
            if (element==="cliente"){
                var $cliente = $("#devolucionescliente-datos [name=cliente]");
                var cliente = $cliente.val();
                where += " AND dv.cliente = '"+cliente+"' ";
            }
            if (element==="documento"){
                var $documento = $("#devolucionescliente-datos [name=documento]");
                var documento = $documento.val();
                where += " AND dv.documento = '"+documento+"' ";
            }
            if (element==="uuid"){
                var $uuid = $("#devolucionescliente-datos [name=uuid]");
                var uuid = $uuid.val();
                where += "AND dv.uuid = '"+uuid+"' ";
            }
        }
    });

    notify_secondary("Buscando los registros de Devoluciones de Venta ...");
    coleccion("mx.com.quezada.web.collection.DevolucionesVentaCollection", where,
        onComplete, onError, onFail);
}

function muestraDevolucionesCliente(response) {
    sourceGrid.localdata = response;

    var $grid = $("#grid_devolucionescliente");
    $grid.jqxGrid("updatebounddata", "cells");
    $grid.jqxGrid("removesort");
    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function xmlDevolucionCliente() {
    var $grid = $("#grid_devolucionescliente");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun Comprobante de Devolucion.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var selectedrowindex = rowindexes[0];
    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
    
    var serie = rowdata.seriedocumento;
    
    if (serie=="F"){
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
    } else {
        var msg = "Este devolucion no tiene XML asociado.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }
}

function pdfDevolucionCliente() {
    var $grid = $("#grid_devolucionescliente");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun Comprobante de Pago.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var selectedrowindex = rowindexes[0];
    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
    
    var serie = rowdata.seriedocumento;
    
    if (serie=="F"){
        var uuid = rowdata.uuid;
        
        if (uuid==""){
            var msg = "Esta devolucion aun no ha sido Timbrada"
            precaucion(msg);
            notify_warning(msg);
            return;
        } else {
            var parametros = {};
            parametros["compania"] = rowdata.compania;
            parametros["uuid"] = rowdata.uuid;
            ejecutaReporte('DevolucionFactura','compania='+rowdata.compania+'&uuid='+rowdata.uuid);   
        }
    } else if (serie=="NV") {
        var parametros = {};
        parametros["compania"] = rowdata.compania;
        parametros["flventadevolucion"] = rowdata.flventadevolucion;
        ejecutaReporte('DevolucionNotaVenta','compania='+rowdata.compania+'&flventadevolucion='+rowdata.flventadevolucion);
    }
}

function validaParametrosReporte() {
    var $form = $("#devolucionescliente-datos");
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
                var $cliente = $("#devolucionescliente-datos [name=cliente]");
                var cliente = $cliente.val();
                where += "AND dv.cliente = '"+cliente+"' ";
            }
            if (element==="documento"){
                var $documento = $("#devolucionescliente-datos [name=documento]");
                var documento = $documento.val();
                where += "AND dv.documento = '"+documento+"' ";
            }
            if (element==="uuid"){
                var $uuid = $("#devolucionescliente-datos [name=uuid]");
                var uuid = $uuid.val();
                where += "AND cf.uuid = '"+uuid+"' ";
            }
        }
    });

    var parametros = getValoresForma("#devolucionescliente-datos");
    parametros["compania"] = usuario.compania;
    parametros["usuario"] = usuario.usuario;
    parametros["where"] = where;

    var reporte = "DevolucionesCliente";

    notify_secondary("Generando Reporte ...");

    var complete = function() {
        notify_success("Reporte Generado.");
    };
    download("ExportadorExcel?export="+reporte+getValoresParametros(parametros), complete);
}


