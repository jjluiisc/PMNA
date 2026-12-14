
function initContenedoresSurtido() {
    creaGridContenedoresSurtido();
    obtenContenedoresSurtido();

    notify_info("Listo.");
}

var currentOrder;
var selectedRows;
var sourceGrid;

function creaGridContenedoresSurtido() {
    sourceGrid = {
        localdata: [],
        datafields: [
            {name: "compania", type: "string"},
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
            {name: "validacion", type: "string"},
            {name: "observacionespedido", type: "number"},
            {name: "observacionesprecios", type: "number"},
            {name: "observacionescredito", type: "number"},
            {name: "prcomision", type: "number"},
            {name: "direccion", type: "string"},
            {name: "enlazado", type: "string"},
            {name: "surtidas", type: "number"},
            {name: "total", type: "number"},
            {name: "verificadas", type: "surtidas"}
        ],
        datatype: "array"
    };
    var cellclass = function (row, columnfield, value) {
        var selected = selectedRows.get(row);
        var status = sourceGrid.localdata[row].status;
        if (status==="VF")
            return selected ? "row-dark-green" : "row-green";
        return "";
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
    var $grid = $("<div id=\"grid_contenedoressurtido\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "400px",
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Pedido", datafield: "flpedido", width: "8%", cellclassname: cellclass},
            {text: "Documento SAE", datafield: "documento", width: "8%", cellclassname: cellclass},
            {text: "Contenedor", datafield: "flcontenedor", width: "8%", cellclassname: cellclass},
            {text: "Cliente", datafield: "nombrecliente", width: "19%", cellclassname: cellclass},
            {text: "Fecha", datafield: "fecha", width: "10%", cellclassname: cellclass},
            {text: "Enl.", datafield: "enlazado", width: "5%", cellsalign: "center", cellclassname: cellclass},
            {text: "Surtidas", datafield: "surtidas", cellsalign: "right", cellsformat: "f0", width: "8%", cellclassname: cellclass},
            {text: "Total", datafield: "total", cellsalign: "right", cellsformat: "c2", width: "8%", cellclassname: cellclass},
            {text: "Verificadas", datafield: "verificadas", cellsalign: "right", cellsformat: "f0", width: "8%", cellclassname: cellclass},
            {text: "Equipo", datafield: "equipo", width: "9%", cellclassname: cellclass},
            {text: "Verificador", datafield: "verificador", width: "9%", cellclassname: cellclass}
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
            pasaValoresForma("#contenedorsurtido-datos", rowdata);

            //$("#contenedorsurtido-datos input[name=surtidas]").val(rowdata.surtidas);
            //$("#contenedorsurtido-datos input[name=total]").val(formatMoney(rowdata.total));
        }
    });

    $("#contenedoressurtido").append($grid);
}

function obtenContenedoresSurtido() {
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
        muestraContenedoresSurtido(array);
    };
    var onComplete = function(response) {
        muestraContenedoresSurtido(response);
        notify_info("Listo.");
    };

    var where = "cs.compania = '"+usuario.compania+"' AND cs.status IN ('PE','VF')";

    notify_secondary("Buscando los registros de Contenedores Surtido ...");
    coleccion("mx.com.quezada.web.collection.surtido.ContenedoresSurtidoCollection", where,
        onComplete, onError, onFail);
}

function muestraContenedoresSurtido(response) {
    currentOrder = [];
    sourceGrid.localdata = response;
    selectedRows = new Map();

    var pendientes = 0;
    var verificando = 0;
    for(var indx=0; indx<response.length; indx++) {
        currentOrder.push(response[indx].florden);
        if (response[indx].status==="PE")
            pendientes++;
        else if (response[indx].status==="VF")
            verificando++;
    }

    $("#contenedoressurtido-totales input[name=tpendientes]").val(pendientes);
    $("#contenedoressurtido-totales input[name=tverificando]").val(verificando);

    var $grid = $("#grid_contenedoressurtido");
    $grid.jqxGrid("updatebounddata", "cells");
    $grid.jqxGrid("removesort");
    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function reordenaContenedoresSurtido() {
    var cancelar = function() {
    };
    var aceptar = function() {
        reordenaContenedoresSurtidoConfirmado();
    };
    pregunta("&iquest;Realmente desea <b>REORDENAR LAS ORDENES DE SURTIDO</b> como aparecen en la tabla?", aceptar, cancelar);
}

function reordenaContenedoresSurtidoConfirmado() {
    var $grid = $("#grid_contenedoressurtido");
    var rows = $grid.jqxGrid("getrows");

    var currentFolios = [];
    for(var indx=0; indx<rows.length; indx++) {
        currentFolios.push(rows[indx].flcontenedor);
    }

    var orden = currentOrder.join(",");
    var folios = currentFolios.join(",");

    var data = {
        id: "ReordenaContenedoresSurtido",
        compania: usuario.compania,
        usuario: usuario.usuario,
        orden: orden,
        folios: folios
    };

    var onAceptar = function() {
        var $btn = $("#btn-reordena-contenedores-surtido");
        $btn.focus();
    };
    var onFail = function(err) {
        var mensaje = "Error al Reordenar los Contenedores Surtido.<br><b>("+err.status+") "+err.statusText+"</b>";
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
        obtenContenedoresSurtido();
        notify_info("Listo.");
    };
    notify_secondary("Reordena Contenedores Surtido ...");
    mvc(data, onComplete, onFail, onError);
};

function subeContenedorSurtido(rowindex) {
    var $grid = $("#grid_contenedoressurtido");
    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1)
        return;

    if (selectedrowindex===0) {
        notify_warning("Ya esta en el principio de la lista.");
        return;
    }

    var rowdata = sourceGrid.localdata[selectedrowindex];
    if (rowdata) {
        if (rowdata.status==="VF") {
            notify_warning("Este Contenedor Surtido ya esta Verificandose.");
            return;
        }

        var destrowindex = typeof rowindex!=="undefined" ? rowindex : selectedrowindex - 1;
        var rowdata2 = sourceGrid.localdata[destrowindex];

        var data = {
            id: "CambiaContenedorSurtido",
            compania: usuario.compania,
            usuario: usuario.usuario,
            foliocontenedor: rowdata.flcontenedor,
            foliocontenedor2: rowdata2.flcontenedor
        };

        var onAceptar = function() {
            var $btn = $("#btn-sube-contenedor-surtido");
            $btn.focus();
        };
        var onFail = function(err) {
            var mensaje = "Error al Cambiar el Contenedor Surtido.<br><b>("+err.status+") "+err.statusText+"</b>";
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
        notify_secondary("Cambiando Contenedor Surtido ...");
        mvc(data, onComplete, onFail, onError);
    }
}

function bajaContenedorSurtido() {
    var $grid = $("#grid_contenedoressurtido");
    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1)
        return;

    if (selectedrowindex===(sourceGrid.localdata.length-1)) {
        notify_warning("Ya esta en el ultimo lugar de la lista.");
        return;
    }

    var rowdata = sourceGrid.localdata[selectedrowindex];
    if (rowdata) {
        if (rowdata.status==="VF") {
            notify_warning("Esta Contenedor Surtido ya esta Verificandose.");
            return;
        }

        var rowdata2 = sourceGrid.localdata[selectedrowindex + 1];

        var data = {
            id: "CambiaContenedorSurtido",
            compania: usuario.compania,
            usuario: usuario.usuario,
            foliocontenedor: rowdata.flcontenedor,
            foliocontenedor2: rowdata2.flcontenedor
        };

        var onAceptar = function() {
            var $btn = $("#btn-sube-contenedor-surtido");
            $btn.focus();
        };
        var onFail = function(err) {
            var mensaje = "Error al Cambiar el Contenedor Surtido.<br><b>("+err.status+") "+err.statusText+"</b>";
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
        notify_secondary("Cambiando Contenedor Surtido ...");
        mvc(data, onComplete, onFail, onError);
    }
}

function actualizaContenedoresSurtido() {
    obtenContenedoresSurtido();
}

function cancelarContenedorSurtido() {
    if (!validaPermiso("contenedoresSurtidoCancelar"))
        return false;

    var $grid = $("#grid_contenedoressurtido");

    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        var msg = "No ha seleccionado ningun Contenedor Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

    if (rowdata.status==="PE") {
        var cancelar = function() {
        };
        var aceptar = function() {
            cancelaPendienteContenedorSurtidoConfirmado(rowdata);
        };
        pregunta("&iquest;Realmente desea Cancelar el Contenedor Surtido <span class=\"f_size_large\"><b>["+rowdata.flcontenedor+"]</b></span> ?", aceptar, cancelar);
    }
    else if (rowdata.status==="VF") {
        var cancelarII = function() {
        };
        var aceptarII = function() {
            cancelaVerificacionContenedorSurtidoConfirmado(rowdata);
        };
        pregunta("&iquest;Realmente desea Cancelar LA VERIFICACION DEL Contenedor Surtido <span class=\"f_size_large\"><b>["+rowdata.flcontenedor+"]</b></span> ?<br>"
            +"<b>Tenga en cuenta que SI SE ESTA VERIFICANDO en alguna terminal, la Contenedor Surtido quedara inconsistente en la terminal.</b><br>"
            +"&iquest;Realmente esta seguro?", aceptarII, cancelarII);
    }
    else {
        var msg = "Estado ["+rowdata.status+"] incorrecto de la Contenedor Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }
}

function cancelaVerificacionContenedorSurtidoConfirmado(rowdata) {
    var data = {
        id: "CancelaVerificacionContenedorSurtido",
        compania: rowdata.compania,
        usuario: usuario.usuario,
        foliocontenedor: rowdata.flcontenedor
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
        obtenContenedoresSurtido();
        notify_info("Listo.");
    };

    mvc(data, onComplete, onFail, onError);
}

function cancelaPendienteContenedorSurtidoConfirmado(rowdata) {
    var data = {
        id: "CancelaPendienteContenedorSurtido",
        compania: rowdata.compania,
        usuario: usuario.usuario,
        foliocontenedor: rowdata.flcontenedor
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
        obtenContenedoresSurtido();
        notify_info("Listo.");
    };

    mvc(data, onComplete, onFail, onError);
}
