
function initCaptura() {
    creaGridPedidos();

    if (usuario.vendedor!=="") {
        var $vendedor = $("#pedido-datos [name=vendedor]");
        $vendedor.val(usuario.vendedor);
        $vendedor.attr("readonly", "true");

        var $button = $("#button-vendedor");
        $button.attr("disabled", "true");

        filtroCampo($button[0], "vendedor");

    } else {
        obtenPedidos();
    }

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

    var $input = $("#pedido-datos [name="+campo+"]");
    filtros[campo] = aplica ? $input.val() : null;

    obtenPedidos();
}

function aplicaFiltro(campo) {
    var $input = $("#pedido-datos [name="+campo+"]");
    filtros[campo] = $input.val();

    obtenPedidos();
}

function obtenPedidos() {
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
        muestraPedidos(array);
    };
    var onComplete = function(response) {
        muestraPedidos(response);
        notify_info("Listo.");
    };

    // Todos los pedidos
    var where = "p.compania = '"+usuario.compania+"'";

    var properties = getProperties(filtros);
    properties.forEach(function(element) {
        if (filtros[element])
            where += " AND p."+element+" LIKE '%"+filtros[element]+"%'";
    });

    notify_secondary("Buscando los registros de Pedido ...");
    coleccion("mx.com.quezada.web.collection.PedidosCollection", where,
        onComplete, onError, onFail);
}

var selectedRows;
var sourceGrid;

function creaGridPedidos() {
    sourceGrid = {
        localdata: [],
        datafields: [
            {name: "compania", type: "string"},
            {name: "flpedido", type: "number"},
            {name: "vendedor", type: "string"},
            {name: "nombrevendedor", type: "string"},
            {name: "cliente", type: "string"},
            {name: "nombrecliente", type: "string"},
            {name: "clavepais", type: "string"},
            {name: "validarprecios", type: "string"},
            {name: "fecreacion", type: "string"},
            {name: "status", type: "string"},
            {name: "femodificacion", type: "string"},
            {name: "usuario", type: "string"},
            {name: "referencia", type: "string"},
            {name: "validacion", type: "string"},
            {name: "documento", type: "string"},
            {name: "observaciones", type: "number"},
            {name: "observacionesprecios", type: "number"},
            {name: "observacionescredito", type: "number"},
            {name: "prcomision", type: "number"},
            {name: "detalles", type: "number"},
            {name: "cantidad", type: "number"},
            {name: "total", type: "number"},
            {name: "surtidor", type: "string"}
        ],
        datatype: "array"
    };
    var cellclass = function (row, columnfield, value) {
        var status = sourceGrid.localdata[row].status;
        if (status==="AS") {
            var selected = selectedRows.get(row);
            return typeof selected==="undefined" ?
                "row-green" : selected ? "row-dark-green" : "row-green";
        }
        else if (status==="SU") {
            var selected = selectedRows.get(row);
            return typeof selected==="undefined" ?
                "row-yellow" : selected ? "row-dark-yellow" : "row-yellow";
        }
        else if (status==="EN") {
            var selected = selectedRows.get(row);
            return typeof selected==="undefined" ?
                "row-blue" : selected ? "row-dark-blue" : "row-blue";
        }
        return "";
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
    var $grid = $("<div id=\"grid_pedidos\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "400px",
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Compania", datafield: "compania", width: "5%", cellclassname: cellclass},
            {text: "Servicio", datafield: "flpedido", width: "5%", cellclassname: cellclass},
            {text: "Estado", datafield: "status", width: "5%", cellclassname: cellclass},
            {text: "Vendedor", datafield: "vendedor", width: "5%", cellclassname: cellclass},
            {text: "Nombre", datafield: "nombrevendedor", width: "15%", cellclassname: cellclass},
            {text: "Cliente", datafield: "cliente", width: "5%", cellclassname: cellclass},
            {text: "Nombre", datafield: "nombrecliente", width: "15%", cellclassname: cellclass},
            {text: "Fecha", datafield: "fecreacion", width: "15%", cellclassname: cellclass},
            {text: "Referencia", datafield: "referencia", width: "5%", cellclassname: cellclass},
            {text: "Documento", datafield: "documento", width: "5%", cellclassname: cellclass},
            {text: "Val.", datafield: "validacion", width: "5%", cellclassname: cellclass},
            {text: "Mecanico", datafield: "surtidor", width: "10%", cellclassname: cellclass},
            {text: "Cantidad", datafield: "cantidad", width: "5%", cellsformat: "f2", cellsalign: "right", cellclassname: cellclass},
            {text: "Total", datafield: "total", width: "10%", cellsformat: "c2", cellsalign: "right", cellclassname: cellclass}
        ],
        ready: function() {
            //$grid.jqxGrid("selectrow", 0);
            //$grid.jqxGrid("focus");
        },
        handlekeyboardnavigation: function(event) {
            var key = event.charCode ? event.charCode :
                event.keyCode ? event.keyCode : 0;
            if (key===13) {
                revisaPedido();
                return true;
            }
            return false;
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
    });

    $("#pedidos").append($grid);
}

function muestraPedidos(response) {
    sourceGrid.localdata = response;
    selectedRows = new Map();

    var pe = 0;
    var as = 0;
    var su = 0;
    var en = 0;
    for(var indx=0; indx<response.length; indx++) {
        if (response[indx].status==="PE")
            pe++;
        else if (response[indx].status==="AS")
            as++;
        else if (response[indx].status==="SU")
            su++;
        else if (response[indx].status==="EN")
            en++;
    }

    $("#pedidos-totales input[name=tpe]").val(pe);
    $("#pedidos-totales input[name=tas]").val(as);
    $("#pedidos-totales input[name=tsu]").val(su);
    $("#pedidos-totales input[name=ten]").val(en);

    var $grid = $("#grid_pedidos");
    $grid.jqxGrid("updatebounddata", "cells");

    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function observacionesPedido(campo) {
    var $grid = $("#grid_pedidos");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun pedido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var selectedrowindex = rowindexes[0];
    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

    var complete = function(response) {
        if (!rowdata[campo]) {
            rowdata[campo] = response.flobservaciones;
            var commit = $grid.jqxGrid("updaterow", null, rowdata);
            $grid.jqxGrid("ensurerowvisible", rowdata.boundindex);
        }
    };
    dialogoObservacionesPedido(rowdata, campo, false, complete);
}

function nuevoPedido() {
    pedidosCaptura();
}

function revisaPedido() {
    var $grid = $("#grid_pedidos");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun pedido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var selectedrowindex = rowindexes[0];
    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

    pedidosCaptura(rowdata);
}

function creaBackOrder() {
    if (!validaPermiso("pedidosCrearBackOrder"))
        return false;

    var $grid = $("#grid_pedidos");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun pedido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var documentos = "";
    var registros = "";
    for(var indx=0; indx<rowindexes.length; indx++) {
        var selectedrowindex = rowindexes[indx];
        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
            if (rowdata.status!=="FA"&&rowdata.status!=="FI") {
                var msg = "Este Pedido ["+rowdata.documento+"] no esta con estado FA o FI.";
                precaucion(msg);
                notify_warning(msg);
                return;
            }
            documentos = documentos+rowdata.documento+";";
            registros = registros+rowdata.compania+";"+rowdata.flpedido+";"+rowdata.ordencompra+"|";
        }
    }

    var cancelar = function() {
    };
    var aceptar = function() {
        creaBackOrderConfirmado(registros);
    };
    pregunta("&iquest;Realmente desea Crear el Back Order de los Pedidos <b>["+documentos+"]</b>", aceptar, cancelar);
}

function creaBackOrderConfirmado(registros) {
    var data = {
        id: "CreaBackOrderPedidos",
        compania: usuario.compania,
        usuario: usuario.usuario,
        registros: registros
    };

    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al crear backorder de los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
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
        var complete = function() {
            obtenPedidos();
        };
        mensaje("<b>BackOrder de Pedidos terminado correctamente.</b>", complete);
        notify_info("Listo.");
    };

    mvc(data, onComplete, onFail, onError);
}

function cancelarPedidos() {
    if (!validaPermiso("pedidosVentaCancelar"))
        return false;

    var $grid = $("#grid_pedidos");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun pedido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var documentos = "";
    var registros = "";
    for(var indx=0; indx<rowindexes.length; indx++) {
        var selectedrowindex = rowindexes[indx];
        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
            if (rowdata.status!=="PE") {
                var msg = "Este Pedido ["+rowdata.documento+"] no esta con estado PE.";
                precaucion(msg);
                notify_warning(msg);
                return;
            }
            documentos = documentos+rowdata.documento+";";
            registros = registros+rowdata.compania+";"+rowdata.flpedido+";"+rowdata.ordencompra+"|";
        }
    }

    var cancelar = function() {
    };
    var aceptar = function() {
        cancelarPedidosConfirmado(registros);
    };
    pregunta("&iquest;Realmente desea Cancelar los Pedidos <b>["+documentos+"]</b>", aceptar, cancelar);
}

function cancelarPedidosConfirmado(registros) {
    var data = {
        id: "CancelarPedidos",
        compania: usuario.compania,
        usuario: usuario.usuario,
        registros: registros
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
        var complete = function() {
            obtenPedidos();
        };
        mensaje("<b>Cancelacion de Pedidos terminada correctamente.</b>", complete);
        notify_info("Listo.");
    };

    mvc(data, onComplete, onFail, onError);
}
