
function initOrdenesSurtido() {
    creaGridOrdenesSurtido();
    obtenOrdenesSurtido();

    notify_info("Listo.");
}

var currentOrder;
var selectedRows;
var sourceGrid;

function creaGridOrdenesSurtido() {
    sourceGrid = {
        localdata: [],
        datafields: [
            {name: "compania", type: "string"},
            {name: "flsurtido", type: "number"},
            {name: "flpedido", type: "number"},
            {name: "florden", type: "number"},
            {name: "ordencompra", type: "string"},
            {name: "status", type: "string"},
            {name: "fechastatus", type: "string"},
            {name: "usuario", type: "string"},
            {name: "fecha", type: "string"},
            {name: "tiempo", type: "number"},
            {name: "equipo", type: "string"},
            {name: "surtidor", type: "string"},
            {name: "fechainicio", type: "string"},
            {name: "fechatermino", type: "string"},
            {name: "documento", type: "string"},
            {name: "cliente", type: "string"},
            {name: "nombrecliente", type: "string"},
            {name: "fecreacion", type: "string"},
            {name: "femodificacion", type: "string"},
            {name: "validacion", type: "string"},
            {name: "observaciones", type: "number"},
            {name: "observacionesprecios", type: "number"},
            {name: "observacionescredito", type: "number"},
            {name: "prcomision", type: "number"},
            {name: "direccion", type: "string"},
            {name: "enlazado", type: "string"},
            {name: "piezas", type: "number"},
            {name: "total", type: "number"},
            {name: "surtidas", type: "number"}
        ],
        datatype: "array"
    };
    var cellclass = function (row, columnfield, value) {
        var selected = selectedRows.get(row);
        var status = sourceGrid.localdata[row].status;
        if (status==="SU")
            return selected ? "row-dark-green" : "row-green";
        return "";
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
    var $grid = $("<div id=\"grid_ordenessurtido\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "400px",
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Pedido", datafield: "flpedido", width: "8%", cellclassname: cellclass},
            {text: "Servicio", datafield: "flsurtido", width: "8%", cellclassname: cellclass},
            {text: "Cliente", datafield: "nombrecliente", width: "20%", cellclassname: cellclass},
            {text: "Fecha", datafield: "fecha", width: "14%", cellclassname: cellclass},
            {text: "Piezas", datafield: "piezas", cellsalign: "right", cellsformat: "f0", width: "8%", cellclassname: cellclass},
            {text: "Total", datafield: "total", cellsalign: "right", cellsformat: "c2", width: "8%", cellclassname: cellclass},
            {text: "Surtidas", datafield: "surtidas", cellsalign: "right", cellsformat: "f0", width: "8%", cellclassname: cellclass},
            {text: "Almacen", datafield: "equipo", width: "9%", cellclassname: cellclass},
            {text: "Chofer", datafield: "surtidor", width: "9%", cellclassname: cellclass}
        ],
        ready: function() {
            //$grid.jqxGrid("selectrow", 0);
            //$grid.jqxGrid("focus");
        }
    });
    $grid.on("rowunselect", function (event) {
        var unselectedrowindex = event.args.rowindex;

        selectedRows.put(unselectedrowindex, false);
        $grid.jqxGrid("refresh");
    });
    $grid.on("rowselect", function (event) {
        var selectedrowindex = event.args.rowindex;
        if (selectedrowindex===-1)
            return;

        selectedRows.put(selectedrowindex, true);
        $grid.jqxGrid("refresh");

        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
            pasaValoresForma("#ordensurtido-datos", rowdata);

            //$("#ordensurtido-datos input[name=piezas]").val(rowdata.piezas);
            //$("#ordensurtido-datos input[name=total]").val(formatMoney(rowdata.total));
        }
    });

    $("#ordenessurtido").append($grid);
}

function obtenOrdenesSurtido() {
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
        muestraOrdenesSurtido(array);
    };
    var onComplete = function(response) {
        muestraOrdenesSurtido(response);
        notify_info("Listo.");
    };

    var where = "os.compania = '"+usuario.compania+"' AND os.status IN ('PE','SU')";

    notify_secondary("Buscando los registros de Orden de Surtido ...");
    coleccion("mx.com.quezada.web.collection.surtido.OrdenesSurtidoCollection", where,
        onComplete, onError, onFail);
}

function muestraOrdenesSurtido(response) {
    currentOrder = [];
    sourceGrid.localdata = response;
    selectedRows = new Map();

    var pendientes = 0;
    var surtiendo = 0;
    for(var indx=0; indx<response.length; indx++) {
        currentOrder.push(response[indx].florden);
        if (response[indx].status==="PE")
            pendientes++;
        else if (response[indx].status==="SU")
            surtiendo++;
    }

    $("#ordenessurtido-totales input[name=tpendientes]").val(pendientes);
    $("#ordenessurtido-totales input[name=tsurtiendo]").val(surtiendo);

    var $grid = $("#grid_ordenessurtido");
    $grid.jqxGrid("updatebounddata", "cells");
    $grid.jqxGrid("removesort");
    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function reordenaOrdenesSurtido() {
    var cancelar = function() {
    };
    var aceptar = function() {
        reordenaOrdenesSurtidoConfirmado();
    };
    pregunta("&iquest;Realmente desea <b>REORDENAR LAS ORDENES DE SURTIDO</b> como aparecen en la tabla?", aceptar, cancelar);
}

function reordenaOrdenesSurtidoConfirmado() {
    var $grid = $("#grid_ordenessurtido");
    var rows = $grid.jqxGrid("getrows");

    var currentFolios = [];
    for(var indx=0; indx<rows.length; indx++) {
        currentFolios.push(rows[indx].flsurtido);
    }

    var orden = currentOrder.join(",");
    var folios = currentFolios.join(",");

    var data = {
        id: "ReordenaOrdenesSurtido",
        compania: usuario.compania,
        usuario: usuario.usuario,
        orden: orden,
        folios: folios
    };

    var onAceptar = function() {
        var $btn = $("#btn-reordena-ordenes-surtido");
        $btn.focus();
    };
    var onFail = function(err) {
        var mensaje = "Error al Reordenar las Ordenes de Surtido.<br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
        error(err.responseText, onAceptar);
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
        obtenOrdenesSurtido();
        notify_info("Listo.");
    };
    notify_secondary("Reordena Ordenes de Surtido ...");
    mvc(data, onComplete, onFail, onError);
};

function subeOrdenSurtido(rowindex) {
    var $grid = $("#grid_ordenessurtido");
    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1)
        return;

    if (selectedrowindex===0) {
        notify_warning("Ya esta en el principio de la lista.");
        return;
    }

    var rowdata = sourceGrid.localdata[selectedrowindex];
    if (rowdata) {
        if (rowdata.status==="SU") {
            notify_warning("Esta Orden de Surtido ya esta Surti&eacute;ndose.");
            return;
        }

        var destrowindex = typeof rowindex!=="undefined" ? rowindex : selectedrowindex - 1;
        var rowdata2 = sourceGrid.localdata[destrowindex];

        var data = {
            id: "CambiaOrdenSurtido",
            compania: usuario.compania,
            usuario: usuario.usuario,
            foliosurtido: rowdata.flsurtido,
            foliosurtido2: rowdata2.flsurtido
        };

        var onAceptar = function() {
            var $btn = $("#btn-sube-orden-surtido");
            $btn.focus();
        };
        var onFail = function(err) {
            var mensaje = "Error al Cambiar la Orden de Surtido.<br><b>("+err.status+") "+err.statusText+"</b>";
            notify_error(mensaje);
            error(err.responseText, onAceptar);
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
            sourceGrid.localdata[destrowindex] = rowdata;
            sourceGrid.localdata[selectedrowindex] = rowdata2;
            $grid.jqxGrid("updatebounddata", "cells");

            $grid.jqxGrid({selectedrowindex: destrowindex});
            if (destrowindex===0)
                $grid.jqxGrid("scrolloffset", 0, 0);
            notify_info("Listo.");
        };
        notify_secondary("Cambiando Orden de Surtido ...");
        mvc(data, onComplete, onFail, onError);
    }
}

function bajaOrdenSurtido() {
    var $grid = $("#grid_ordenessurtido");
    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1)
        return;

    if (selectedrowindex===(sourceGrid.localdata.length-1)) {
        notify_warning("Ya esta en el ultimo lugar de la lista.");
        return;
    }

    var rowdata = sourceGrid.localdata[selectedrowindex];
    if (rowdata) {
        if (rowdata.status==="SU") {
            notify_warning("Esta Orden de Surtido ya esta Surti&eacute;ndose.");
            return;
        }

        var rowdata2 = sourceGrid.localdata[selectedrowindex + 1];

        var data = {
            id: "CambiaOrdenSurtido",
            compania: usuario.compania,
            usuario: usuario.usuario,
            foliosurtido: rowdata.flsurtido,
            foliosurtido2: rowdata2.flsurtido
        };

        var onAceptar = function() {
            var $btn = $("#btn-sube-orden-surtido");
            $btn.focus();
        };
        var onFail = function(err) {
            var mensaje = "Error al Cambiar la Orden de Surtido.<br><b>("+err.status+") "+err.statusText+"</b>";
            notify_error(mensaje);
            error(err.responseText, onAceptar);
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
            sourceGrid.localdata[selectedrowindex + 1] = rowdata;
            sourceGrid.localdata[selectedrowindex] = rowdata2;
            $grid.jqxGrid("updatebounddata", "cells");

            $grid.jqxGrid({selectedrowindex: selectedrowindex + 1});
            notify_info("Listo.");
        };
        notify_secondary("Cambiando Orden de Surtido ...");
        mvc(data, onComplete, onFail, onError);
    }
}

function actualizaOrdenesSurtido() {
    obtenOrdenesSurtido();
}

function cancelarOrdenSurtido() {
    if (!validaPermiso("ordenesSurtidoCancelar"))
        return false;

    var $grid = $("#grid_ordenessurtido");

    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        var msg = "No ha seleccionado ninguna Orden de Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

    if (rowdata.status==="PE") {
        var cancelar = function() {
        };
        var aceptar = function() {
            cancelaPendienteOrdenSurtidoConfirmado(rowdata);
        };
        pregunta("&iquest;Realmente desea Cancelar la Orden de Trabajo <b>["+rowdata.flsurtido+"]</b> ?", aceptar, cancelar);
    }
    else if (rowdata.status==="SU") {
        var cancelarII = function() {
        };
        var aceptarII = function() {
            cancelaPendienteOrdenSurtidoConfirmado(rowdata);
        };
        pregunta("&iquest;Realmente desea Cancelar la Orden de Trabajo <b>["+rowdata.flsurtido+"]</b> que actualmente se esta surtiendo?", aceptarII, cancelarII);
    }
    else {
        var msg = "Estado ["+rowdata.status+"] incorrecto de la Orden de Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }
}

function cancelaSurtidoOrdenSurtidoConfirmado(rowdata) {
    var data = {
        id: "CancelaPendienteOrdenSurtido",
        compania: rowdata.compania,
        usuario: usuario.usuario,
        foliosurtido: rowdata.flsurtido
    };

    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al cancelar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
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
        obtenOrdenesSurtido();
        notify_info("Listo.");
    };

    mvc(data, onComplete, onFail, onError);
}

function cancelaPendienteOrdenSurtidoConfirmado(rowdata) {
    var data = {
        id: "CancelaPendienteOrdenSurtido",
        compania: rowdata.compania,
        usuario: usuario.usuario,
        foliosurtido: rowdata.flsurtido
    };

    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al cancelar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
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
        obtenOrdenesSurtido();
        notify_info("Listo.");
    };

    mvc(data, onComplete, onFail, onError);
}
