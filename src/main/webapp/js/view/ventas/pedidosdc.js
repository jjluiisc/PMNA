
function initCaptura() {
    creaGrids();
    obtenPedidos();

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

    var $input = $("#pedido-datos input[name="+campo+"]");
    filtros[campo] = aplica ? $input.val() : null;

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

    // Todos los pedidos, CA = Cancelados
    var where = "p.compania = '"+usuario.compania+"' AND p.status NOT IN ('CA') AND p.validacion = 'DC' ";

    var properties = getProperties(filtros);
    properties.forEach(function(element) {
        if (filtros[element])
            where += " AND p."+element+" LIKE '%"+filtros[element]+"%'";
    });

    notify_secondary("Buscando los registros de Pedido ...");
    coleccion("mx.com.quezada.web.collection.PedidosCollection", where,
        onComplete, onError, onFail);
}

function obtenDocumentos(rowdata) {
    var data = {
        id: "DocumentosCliente",
        compania: usuario.compania,
        cliente: rowdata.cliente,
    };

    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al buscar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(msg);
    };
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            //precaucion(response.mensaje, onAceptar);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptar);
            notify_error(response.exception);
        }
        var array = {};
        muestraDocumentos(array);
    };
    var onComplete = function(response) {
        muestraDocumentos(response);
        notify_info("Listo.");
    };

    notify_secondary("Buscando los Documentos del Cliente ...");
    mvc(data, onComplete, onFail, onError);
}

function datosCliente(rowdata) {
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
    };
    var onComplete = function(response) {
        pasaValoresForma("#cliente-datos", response);
        $("#cliente-datos [name=saldo]").val(formatMoney(response.saldo));
        $("#cliente-datos [name=limitecredito]").val(formatMoney(response.limitecredito));
        notify_info("Listo.");
    };

    notify_secondary("Buscando Datos de Cliente ...");
    registro("mx.com.quezada.web.dao.entity.ClienteDAO", rowdata.compania+"|"+rowdata.cliente,
        onComplete, onError, onFail);
}

function creaGrids() {
    creaGridPedidos();
    creaGridDocumentos();
}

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
            {name: "total", type: "number"}
        ],
        datatype: "array"
    };
    var cellclass = function (row, columnfield, value) {
        return "";
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
    var $grid = $("<div id=\"grid_pedidos\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "200px",
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Pedido", datafield: "flpedido", width: "5%", cellclassname: cellclass},
            {text: "Vendedor", datafield: "vendedor", width: "5%", cellclassname: cellclass},
            {text: "Nombre", datafield: "nombrevendedor", width: "20%", cellclassname: cellclass},
            {text: "Cliente", datafield: "cliente", width: "5%", cellclassname: cellclass},
            {text: "Nombre", datafield: "nombrecliente", width: "20%", cellclassname: cellclass},
            {text: "Fecha", datafield: "fecreacion", width: "15%", cellclassname: cellclass},
            {text: "Referencia", datafield: "referencia", width: "10%", cellclassname: cellclass},
            {text: "Cantidad", datafield: "cantidad", width: "10%", cellsformat: "f2", cellsalign: "right", cellclassname: cellclass},
            {text: "Total", datafield: "total", width: "10%", cellsformat: "c2", cellsalign: "right", cellclassname: cellclass}
        ],
        ready: function() {
            //$grid.jqxGrid("selectrow", 0);
            //$grid.jqxGrid("focus");
        }
    });
    $grid.on("rowselect", function (event) {
        var selectedrowindex = event.args.rowindex;
        if (selectedrowindex===-1)
            return;

        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
            pasaValoresForma("#pedido-datos", rowdata);
            datosCliente(rowdata);
            obtenDocumentos(rowdata);
        }
    });

    $("#pedidos").append($grid);
}

var selectedRowsDocumentos;
var sourceGridDocumentos;

function creaGridDocumentos() {
    sourceGridDocumentos = {
        localdata: [],
        datafields: [
            {name: "compania", type: "string"},
            {name: "cliente", type: "string"},
            {name: "referencia", type: "string"},
            {name: "concepto", type: "int"},
            {name: "cargo", type: "int"},
            {name: "documento", type: "string"},
            {name: "fecha", type: "string"},
            {name: "vencimiento", type: "string"},
            {name: "importe", type: "number"},
            {name: "pagos", type: "number"},
            {name: "saldo", type: "number"}
        ],
        datatype: "array"
    };
    var cellclass = function (row, columnfield, value) {
        var vencimiento = sourceGridDocumentos.localdata[row].vencimiento;
        var fevencimiento = parseDate(vencimiento);
        var diff = (new Date()).getTime() - fevencimiento.getTime();
        if (diff > 0) {
            var selected = selectedRowsDocumentos.get(row);
            return typeof selected==="undefined" ?
                "row-yellow" : selected ? "row-dark-yellow" : "row-yellow";
        }
        return "";
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGridDocumentos);
    var $grid = $("<div id=\"grid_documentos\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "400px",
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Compania", datafield: "compania", width: "5%", cellclassname: cellclass},
            {text: "Cliente", datafield: "cliente", width: "10%", cellclassname: cellclass},
            {text: "Documento", datafield: "documento", width: "10%", cellclassname: cellclass},
            {text: "Fecha", datafield: "fecha", width: "15%", cellclassname: cellclass},
            {text: "Vencimiento", datafield: "vencimiento", width: "15%", cellclassname: cellclass},
            {text: "Importe", datafield: "importe", cellsalign: "right", cellsformat: "c2", width: "15%", cellclassname: cellclass},
            {text: "Pagos", datafield: "pagos", cellsalign: "right", cellsformat: "c2", width: "15%", cellclassname: cellclass},
            {text: "Saldo", datafield: "saldo", cellsalign: "right", cellsformat: "c2", width: "15%", cellclassname: cellclass}
        ],
        ready: function() {
            //$grid.jqxGrid("selectrow", 0);
            //$grid.jqxGrid("focus");
        }
    });
    $grid.on("rowunselect", function (event) {
        var unselectedrowindex = event.args.rowindex;

        selectedRowsDocumentos.put(unselectedrowindex, false);
        $grid.jqxGrid("refresh");
    });
    $grid.on("rowselect", function (event) {
        var selectedrowindex = event.args.rowindex;
        if (selectedrowindex===-1)
            return;

        selectedRowsDocumentos.put(selectedrowindex, true);
        $grid.jqxGrid("refresh");

        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
        }
    });

    $("#documentos").append($grid);
}

function muestraPedidos(response) {
    sourceGrid.localdata = response;

    var detenidos = 0;
    for(var indx=0; indx<response.length; indx++) {
        if (response[indx].validacion==="DC")
            detenidos++;
    }

    $("#pedidos-totales input[name=tdetenidos]").val(detenidos);

    var $grid = $("#grid_pedidos");
    $grid.jqxGrid("updatebounddata", "cells");

    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function muestraDocumentos(response) {
    sourceGridDocumentos.localdata = response;
    selectedRowsDocumentos = new Map();

    var $grid = $("#grid_documentos");
    $grid.jqxGrid("updatebounddata", "cells");

    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function observacionesPedido(campo, editable) {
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
    dialogoObservacionesPedido(rowdata, campo, editable, complete);
}

function regresarPedidos() {
    if (!validaPermiso("pedidosRegresar"))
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
            if (rowdata.status!=="FI") {
                var msg = "Este Pedido ["+rowdata.flpedido+"] no esta con estado FI.";
                precaucion(msg);
                notify_warning(msg);
                return;
            }
            documentos = documentos+rowdata.flpedido+";";
            registros = registros+rowdata.compania+";"+rowdata.flpedido+"|";
        }
    }

    var cancelar = function() {
    };
    var aceptar = function() {
        regresarPedidosConfirmado(registros);
    };
    pregunta("&iquest;Realmente desea Regresar los Pedidos <b>["+documentos+"]</b>", aceptar, cancelar);
}

function regresarPedidosConfirmado(registros) {
    var data = {
        id: "RegresarPedidos",
        compania: usuario.compania,
        usuario: usuario.usuario,
        registros: registros
    };

    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al regresar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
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
        mensaje("<b>Regreso de Pedidos terminado correctamente.</b>", complete);
        notify_info("Listo.");
    };

    mvc(data, onComplete, onFail, onError);
}

function cancelarPedidos() {
    if (!validaPermiso("pedidosCancelar"))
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
            if (rowdata.status!=="FI") {
                var msg = "Este Pedido ["+rowdata.flpedido+"] no esta con estado FI.";
                precaucion(msg);
                notify_warning(msg);
                return;
            }
            documentos = documentos+rowdata.flpedido+";";
            registros = registros+rowdata.compania+";"+rowdata.flpedido+"|";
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

function autorizarPedidos() {
    if (!validaPermiso("pedidosAutorizarCredito"))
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
            if (rowdata.status!=="FI") {
                var msg = "Este Pedido ["+rowdata.flpedido+"] no esta con estado FI.";
                precaucion(msg);
                notify_warning(msg);
                return;
            }
            documentos = documentos+rowdata.flpedido+";";
            registros = registros+rowdata.compania+";"+rowdata.flpedido+"|";
        }
    }

    var cancelar = function() {
    };
    var aceptar = function() {
        autorizarPedidosConfirmado(registros);
    };
    pregunta("&iquest;Realmente desea Autorizar los Pedidos <b>["+documentos+"]</b>", aceptar, cancelar);
}

function autorizarPedidosConfirmado(registros) {
    var data = {
        id: "AutorizarCreditoPedido",
        compania: usuario.compania,
        usuario: usuario.usuario,
        registros: registros
    };

    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al autorizar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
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
            var array = {};
            muestraDocumentos(array);

            obtenPedidos();
        };
        mensaje("<b>Autorizacion de Pedidos terminada correctamente.</b>", complete);
        notify_info("Listo.");
    };

    mvc(data, onComplete, onFail, onError);
}
