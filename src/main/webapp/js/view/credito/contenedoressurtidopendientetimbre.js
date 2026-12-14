
function initContenedoresSurtidoPendienteTimbre() {
    creaGridContenedoresSurtidoPendienteTimbre();
    obtenContenedoresSurtidoPendienteTimbre();
    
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

    var $input = $("#contenedorsurtidopendientetimbre-datos [name="+campo+"]");
    filtros[campo] = aplica ? $input.val() : null;

    obtenContenedoresSurtidoPendienteTimbre();
}

function aplicaFiltro(campo) {
    var $input = $("#contenedorsurtidopendientetimbre-datos [name="+campo+"]");
    filtros[campo] = $input.val();

    obtenContenedoresSurtidoPendienteTimbre();
}

var sourceGrid;

function creaGridContenedoresSurtidoPendienteTimbre() {
    sourceGrid = {
        localdata: [],
        datafields: [
            {name: "compania", type: "string"},
            {name: "id", type: "number"},
            {name: "flcontenedor", type: "number"},
            {name: "flpedido", type: "number"},
            {name: "florden", type: "number"},
            {name: "status", type: "string"},
            {name: "fechastatus", type: "string"},
            {name: "usuario", type: "string"},
            {name: "fecha", type: "string"},
            {name: "tiempo", type: "number"},
            {name: "equipo", type: "string"},
            {name: "verificador", type: "string"},
            {name: "fechainicio", type: "string"},
            {name: "fechatermino", type: "string"},
            {name: "documento", type: "string"},
            {name: "observaciones", type: "number"},
            {name: "cliente", type: "string"},
            {name: "nombrecliente", type: "string"},
            {name: "fecreacion", type: "string"},
            {name: "femodificacion", type: "string"},
            {name: "piezas", type: "number"},
            {name: "surtidas", type: "number"},
            {name: "total", type: "number"},
            {name: "verificadas", type: "surtidas"},
            {name: "enlazado", type: "string"},
            {name: "serieFactura", type: "string"},
            {name: "folioFactura", type: "number"},
            {name: "error", type: "string"}
        ],
        datatype: "array"
    };
    var cellclass = function (row, columnfield, value) {
        var status = sourceGrid.localdata[row].status;
        return "";
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
    var $grid = $("<div id=\"grid_contenedoressurtidopendientetimbre\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "400px",
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Pedido", datafield: "flpedido", width: "8%", cellclassname: cellclass},
            {text: "D.SAE", datafield: "documento", width: "8%", cellclassname: cellclass},
            {text: "Serie", datafield: "serieFactura", width: "4%", cellclassname: cellclass},
            {text: "Folio", datafield: "folioFactura", width: "8%", cellclassname: cellclass},
            {text: "Contenedor", datafield: "flcontenedor", width: "8%", cellclassname: cellclass},
            {text: "Cliente", datafield: "nombrecliente", width: "12%", cellclassname: cellclass},
            {text: "Fecha", datafield: "fecha", width: "14%", cellclassname: cellclass},
            {text: "Enl.", datafield: "enlazado", width: "5%", cellsalign: "center", cellclassname: cellclass},
            {text: "Solicitadas", datafield: "piezas", cellsalign: "right", cellsformat: "f0", width: "8%", cellclassname: cellclass},
            {text: "Surtidas", datafield: "surtidas", cellsalign: "right", cellsformat: "f0", width: "8%", cellclassname: cellclass},
            {text: "Total", datafield: "total", cellsalign: "right", cellsformat: "c2", width: "8%", cellclassname: cellclass},
            {text: "Verificadas", datafield: "verificadas", cellsalign: "right", cellsformat: "f0", width: "8%", cellclassname: cellclass},
            {text: "Equipo", datafield: "equipo", width: "9%", cellclassname: cellclass},
            {text: "Verificador", datafield: "verificador", width: "9%", cellclassname: cellclass},
            {text: "Error", datafield: "error", width: "20%", cellclassname: cellclass}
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

        /*var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
            pasaValoresForma("#contenedorsurtidopendientetimbre-datos", rowdata);

            var $btn = $("#btn-detalles");
            if ($btn.hasClass("active"))
                consultaDetalles(rowdata);
        }*/
    });

    $("#contenedoressurtidopendientetimbre").append($grid);
}

var sourceGridDetalles;

function obtenContenedoresSurtidoPendienteTimbre() {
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
        muestraContenedoresSurtidoPendienteTimbre(array);
    };
    var onComplete = function(response) {
        muestraContenedoresSurtidoPendienteTimbre(response);
        notify_info("Listo.");
    };

    var where = "cs.compania = '"+usuario.compania+"' AND bf.status = 'PT' AND bf.veces >= 1 ";

    var properties = getProperties(filtros);
    properties.forEach(function(element) {
        if (filtros[element]) {
            var prefix = "cs";
            if (element==="cliente")
                prefix = "p"
            where += " AND "+prefix+"."+element+" LIKE '%"+filtros[element]+"%'";
        }
    });

    notify_secondary("Buscando los registros de Contenedores Surtido ...");
    coleccion("mx.com.quezada.web.collection.surtido.ContenedoresSurtidoCollectionPendienteTimbre", where,
        onComplete, onError, onFail);
}

function muestraContenedoresSurtidoPendienteTimbre(response) {
    sourceGrid.localdata = response;

    var $grid = $("#grid_contenedoressurtidopendientetimbre");
    $grid.jqxGrid("updatebounddata", "cells");
    $grid.jqxGrid("removesort");
    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function omiteTimbreFacturadoContenedorSurtido() {
    if (!validaPermiso("contenedoresSurtidoOmiteTimbre"))
        return false;

    var $grid = $("#grid_contenedoressurtidopendientetimbre");

    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        var msg = "No ha seleccionado ningun Contenedor Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

    if (rowdata.status==="PT") {
        var cancelar = function() {
        };
        var aceptar = function() {
            omiteTimbreFacturadoContenedorSurtidoConfirmado(rowdata);
        };
        pregunta("&iquest;Realmente desea omitir LA FACTURA DEL Contenedor Surtido <b>["+rowdata.id+"]</b> ?", aceptar, cancelar);
    }
    else {
        var msg = "Estado ["+rowdata.status+"] incorrecto de la Contenedor Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }
}

function omiteTimbreFacturadoContenedorSurtidoConfirmado(rowdata) {
    var data = {
        id: "OmiteTimbreFacturaContenedorSurtido",
        compania: rowdata.compania,
        usuario: usuario.usuario,
        idbitacora: rowdata.id,
        flpedido: rowdata.flpedido,
        flcontenedor: rowdata.flcontenedor
    };

    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al omitir los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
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
    };
    var onComplete = function(response) {
        obtenContenedoresSurtidoPendienteTimbre();
        notify_info("Listo.");
    };

    mvc(data, onComplete, onFail, onError);
}


function reTimbreFacturadoContenedorSurtido() {
    if (!validaPermiso("contenedoresSurtidoOmiteTimbre"))
        return false;

    var $grid = $("#grid_contenedoressurtidopendientetimbre");

    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        var msg = "No ha seleccionado ningun Contenedor Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

    if (rowdata.status==="PT") {
        var cancelar = function() {
        };
        var aceptar = function() {
            reTimbreFacturadoContenedorSurtidoConfirmado(rowdata);
        };
        pregunta("&iquest;Realmente desea intentar timbrar LA FACTURA DEL Contenedor Surtido <b>["+rowdata.id+"]</b> ?", aceptar, cancelar);
    }
    else {
        var msg = "Estado ["+rowdata.status+"] incorrecto de la Contenedor Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }
}

function reTimbreFacturadoContenedorSurtidoConfirmado(rowdata) {
    var data = {
        id: "ReTimbreFacturaContenedorSurtido",
        compania: rowdata.compania,
        usuario: usuario.usuario,
        idbitacora: rowdata.id,
        flpedido: rowdata.flpedido,
        flcontenedor: rowdata.flcontenedor
    };

    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al reintentar timbrar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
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
    };
    var onComplete = function(response) {
        obtenContenedoresSurtidoPendienteTimbre();
        notify_info("Listo.");
    };

    mvc(data, onComplete, onFail, onError);
}