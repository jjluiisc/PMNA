
function initAsignaSurtido() {
    creaGridPedidos();
    creaGridDetallesPedido();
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

    if (aplica)
        $input.attr("disabled", true);
    else
        $input.removeAttr("disabled");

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
        limpiaValoresForma("#pedido-datos");
    };
    var onComplete = function(response) {
        muestraPedidos(response);
        notify_info("Listo.");
    };

    var where = "p.compania = '"+usuario.compania+"' AND p.status = 'FI' AND p.validacion = 'VA'";

    var properties = getProperties(filtros);
    properties.forEach(function(element) {
        if (filtros[element])
            where += " AND p."+element+" LIKE '%"+filtros[element]+"%'";
    });

    notify_secondary("Buscando los registros de Pedido ...");
    coleccion("mx.com.quezada.web.collection.PedidosCollection", where,
        onComplete, onError, onFail);
}

var sourceGrid;

function creaGridPedidos() {
    sourceGrid = {
        localdata: [],
        datafields: [
            {name: "compania", type: "string"},
            {name: "flpedido", type: "number"},
            {name: "vendedor", type: "string"},
            {name: "cliente", type: "string"},
            {name: "nombrecliente", type: "string"},
            {name: "clasificacion", type: "string"},
            {name: "fecreacion", type: "string"},
            {name: "fechavalidado", type: "string"},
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
            {name: "direccion", type: "string"},
            {name: "enlazado", type: "string"},
            {name: "detalles", type: "number"},
            {name: "cantidad", type: "number"},
            {name: "total", type: "number"}
        ],
        datatype: "array"
    };
    var cellclass = function (row, columnfield, value) {
        var validacion = sourceGrid.localdata[row].validacion;
        return "";
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
    var $grid = $("<div id=\"grid_pedidos\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "400px",
        altrows: true,
        sortable: true,
        selectionmode: "multiplerows",
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Compania", datafield: "compania", width: "5%", cellclassname: cellclass},
            {text: "Pedido", datafield: "flpedido", width: "8%", cellclassname: cellclass},
            {text: "Clasificacion", datafield: "clasificacion", width: "5%", cellclassname: cellclass},
            {text: "Vendedor", datafield: "vendedor", width: "8%", cellclassname: cellclass},
            {text: "Cliente", datafield: "cliente", width: "9%", cellclassname: cellclass},
            {text: "Nombre", datafield: "nombrecliente", width: "20%", cellclassname: cellclass},
            {text: "Fecha", datafield: "fecreacion", width: "15%", cellclassname: cellclass},
            {text: "Fecha Validado", datafield: "fechavalidado", width: "15%", cellclassname: cellclass},
            {text: "Referencia", datafield: "referencia", width: "10%", cellclassname: cellclass},
            {text: "Val.", datafield: "validacion", width: "5%", cellclassname: cellclass},
            {text: "Enl.", datafield: "enlazado", width: "5%", cellsalign: "center", cellclassname: cellclass},
            {text: "Documento", datafield: "documento", width: "10%", cellclassname: cellclass},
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

            $("#pedido-datos input[name=piezas]").val(formatNumber(rowdata.piezasreasignadas));
            $("#pedido-datos input[name=total]").val(formatMoney(rowdata.total));

            direccionEnvio(rowdata);

            var $btn = $("#btn-detalles");
            if ($btn.hasClass("active"))
                consultaDetalles(rowdata);
        }
    });

    $("#pedidos").append($grid);
}

var sourceGridDetalles;

function percentageformatter(value, columnproperties) {
    return "<span style=\"margin: 4px; margin-top: 8px; float: "+columnproperties.cellsalign + ";\">"+formatPercentage(value)+"</span>";
}

function creaGridDetallesPedido() {
    sourceGridDetalles = {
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
            {name: "clasificacion", type: "string"},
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
            {name: "direccion", type: "string"},
            {name: "enlazado", type: "string"},
            {name: "codigo", type: "string"},
            {name: "clave", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "costo", type: "number"},
            {name: "cantidad", type: "number"},
            {name: "precio", type: "number"},
            {name: "importe", type: "number"},
            {name: "prdescuento", type: "number"},
            {name: "descuento", type: "number"},
            {name: "prieps", type: "number"},
            {name: "ieps", type: "number"},
            {name: "priva", type: "number"},
            {name: "iva", type: "number"},
            {name: "total", type: "number"},
            {name: "surtidas", type: "number"}
        ],
        datatype: "array"
    };

    var dataAdapter = new $.jqx.dataAdapter(sourceGridDetalles);
    var $grid = $("<div id=\"grid_detalles\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "280px",
        altrows: true,
        sortable: true,
        columnsresize: true,
        showstatusbar: true,
        statusbarheight: 30,
        showaggregates: true,
        source: dataAdapter,
        columns: [
            {text: "Pedido", datafield: "flpedido", width: "8%"},
            {text: "Codigo", datafield: "codigo", width: "8%"},
            {text: "Clave", datafield: "clave", width: "8%"},
            {text: "Descripcion", datafield: "descripcion", width: "25%"},
            {text: "Cantidad", datafield: "cantidad", cellsalign: "right", width: "7%",
                aggregates: [
                    {"T":
                        function (aggregatedValue, currentValue) {
                            return aggregatedValue+currentValue;
                        }
                    }
                ],
                aggregatesrenderer: function (aggregates, column, element, summaryData) {
                    var renderstring = "<div class='jqx-widget-content style='float: left; width: 100%; height: 100%;'>";
                    $.each(aggregates, function (key, value) {
                        var name = key==="T" ? "" : key+":";
                        var margin = key==="T" ? "margin-top" : "margin-bottom";
                        renderstring += '<div style="position: relative; '+margin+': 6px; margin-left: 6px; margin-right: 6px; text-align: right; overflow: hidden;"><b>'
                                +name+'&nbsp;'+value+'</b></div>';
                    });
                    renderstring += "</div>";
                    return renderstring;
                }
            },
            {text: "Precio", datafield: "precio", cellsalign: "right", cellsformat: "c2", width: "8%"},
            {text: "Importe", datafield: "importe", cellsalign: "right", cellsformat: "c2", width: "10%",
                aggregates: [
                    {"T":
                        function (aggregatedValue, currentValue) {
                            return aggregatedValue+currentValue;
                        }
                    }
                ],
                aggregatesrenderer: function (aggregates, column, element, summaryData) {
                    var renderstring = "<div class='jqx-widget-content style='float: left; width: 100%; height: 100%;'>";
                    $.each(aggregates, function (key, value) {
                        var name = key==="T" ? "" : key+":";
                        var margin = key==="T" ? "margin-top" : "margin-bottom";
                        renderstring += '<div style="position: relative; '+margin+': 6px; margin-left: 6px; margin-right: 6px; text-align: right; overflow: hidden;"><b>'
                                +name+'&nbsp;'+value+'</b></div>';
                    });
                    renderstring += "</div>";
                    return renderstring;
                }
            },
            {text: "%Desc.", datafield: "prdescuento", cellsalign: "right", width: "8%",
                cellsrenderer: function (row, columnfield, value, defaulthtml, columnproperties) {
                    return percentageformatter(value, columnproperties);
                }
            },
            {text: "%IVA", datafield: "priva", cellsalign: "right", width: "8%",
                cellsrenderer: function (row, columnfield, value, defaulthtml, columnproperties) {
                    return percentageformatter(value, columnproperties);
                }
            },
            {text: "Total", datafield: "total", cellsalign: "right", cellsformat: "c2", width: "10%",
                aggregates: [
                    {"T":
                        function (aggregatedValue, currentValue) {
                            return aggregatedValue+currentValue;
                        }
                    }
                ],
                aggregatesrenderer: function (aggregates, column, element, summaryData) {
                    var renderstring = "<div class='jqx-widget-content style='float: left; width: 100%; height: 100%;'>";
                    $.each(aggregates, function (key, value) {
                        var name = key==="T" ? "" : key+":";
                        var margin = key==="T" ? "margin-top" : "margin-bottom";
                        renderstring += '<div style="position: relative; '+margin+': 6px; margin-left: 6px; margin-right: 6px; text-align: right; overflow: hidden;"><b>'
                                +name+'&nbsp;'+value+'</b></div>';
                    });
                    renderstring += "</div>";
                    return renderstring;
                }
            }
        ],
        ready: function() {
            //$grid.jqxGrid("selectrow", 0);
            //$grid.jqxGrid("focus");
        }
    });

    $("#detalles").append($grid);
}

function muestraPedidos(response) {
    sourceGrid.localdata = response;

    var $grid = $("#grid_pedidos");
    $grid.jqxGrid("updatebounddata", "cells");

    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function direccionEnvio(rowdata) {
    var data = {
        id: "DireccionEnvioPedido",
        compania: rowdata.compania,
        pedido: rowdata.flpedido,
    };

    var onAceptar = function(err) {
    };
    var onFail = function(err) {
        var mensaje = "Error al Obtener la Direccion de Envio.<br><b>("+err.status+") "+err.statusText+"</b>";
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
        var $direccion = $("#pedido-datos [name=direccion]");
        $direccion.val(response.direccion.direccion);
        var $descripcion_direccion = $("#pedido-datos [name=descripcion_direccion]");
        $descripcion_direccion.val(response.direccion.descripcion);
        notify_info("Listo.");
    };
    notify_secondary("Obteniendo Direccion de Envio ...");
    mvc(data, onComplete, onFail, onError);
}

function enviaSurtidoAsignado() {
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
            documentos = documentos+rowdata.documento+";";
            registros = registros+rowdata.compania+";"+rowdata.flpedido+"|";
        }
    }

    if (documentos.length===0) {
        var msg = "No hay información de Pedidos seleccionados.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var onCancel = function() {
    };
    var onSelected = function(response) {
        enviaEquipoSurtido(documentos, registros, response.equipo);
    };
    seleccionaEquipoSurtido(onSelected, onCancel);
}

function enviaEquipoSurtido(documentos, registros, equipo) {
    var onAceptar = function() {
        enviaSurtido(registros, equipo);
    };
    pregunta("&iquest;Esta seguro de <b>INICIAR EL SURTIDO</b> de estos Pedidos <b>["+documentos+"]</b>"
        +"con este <b>EQUIPO DE SURTIDO</b> <span class=\"f_size_large\">"+equipo+"</span>?", onAceptar);
}

function enviaSurtido(registros, equipo) {
    var $btn = $("#btn-equipo-surtido");
    $btn.attr("disabled", true);

    var data = {
        id: "GeneraOrdenesSurtido",
        compania: usuario.compania,
        usuario: usuario.usuario,
        registros: registros,
        equipo: equipo
    };

    var onAceptar = function(err) {
        $btn.removeAttr("disabled");
        $btn.focus();
    };
    var onFail = function(err) {
        var mensaje = "Error al Generar las Ordenes de Surtido.<br><b>("+err.status+") "+err.statusText+"</b>";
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
        notify_info("Generaci&oacute;n de Ordenes de Surtido Terminada Correctamente.");
        var aceptar = function() {
            onAceptar();
            obtenPedidos();
        };
        mensaje("<b>Generaci&oacute;n de Ordenes de Surtido Terminada Correctamente.</b>", aceptar);
    };
    notify_secondary("Generando Ordenes de Surtido ...");
    mvc(data, onComplete, onFail, onError);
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

function ocultaDetalles() {
    var $div = $("#div-detalles");
    $div.addClass("invisible");
}

function limpiaDetalles() {
    sourceGridDetalles.localdata = [];

    var $grid = $("#grid_detalles");
    $grid.jqxGrid("clear");
}

function consultaDetalles(rowdata) {
    var onFail = function(err) {
        var msg = "Error al buscar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(msg);
    };
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            notify_warning(response.mensaje);
        } else {
            notify_error(response.exception);
        }
        limpiaDetalles();
    };
    var onComplete = function(response) {
        muestraDetalles(response);
        notify_info("Listo.");
    };

    var where = "p.compania = '"+rowdata.compania+"' AND p.flpedido = '"+rowdata.flpedido+"'";

    notify_secondary("Buscando los Detalles del Pedido ...");
    coleccion("mx.com.quezada.web.collection.PedidosDetalleCollection", where,
        onComplete, onError, onFail);
}

function muestraDetalles(response) {
    sourceGridDetalles.localdata = response;

    var $grid = $("#grid_detalles");
    $grid.jqxGrid("updatebounddata", "cells");

    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function detallePedido() {
    var $btn = $("#btn-detalles");
    if ($btn.hasClass("active")) {
        ocultaDetalles();
        $btn.removeClass("active");
        return;
    }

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

    $btn.addClass("active");

    var $div = $("#div-detalles");
    $div.removeClass("invisible");

    $(window).scrollTop($div.position().top);

    consultaDetalles(rowdata);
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
