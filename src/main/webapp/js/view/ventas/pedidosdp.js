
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
    var where = "p.compania = '"+usuario.compania+"' AND p.status NOT IN ('CA') AND p.validacion = 'DP' ";

    var properties = getProperties(filtros);
    properties.forEach(function(element) {
        if (filtros[element])
            where += " AND p."+element+" LIKE '%"+filtros[element]+"%'";
    });

    notify_secondary("Buscando los registros de Pedido ...");
    coleccion("mx.com.quezada.web.collection.PedidosCollection", where,
        onComplete, onError, onFail);
}

function obtenDetallesPedido(rowdata) {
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
        muestraDetallePedido(array);
    };
    var onComplete = function(response) {
        var $form = $("#utilidad-pedido-detalle");
        limpiaValoresForma($form);
        muestraDetallePedido(response);
        notify_info("Listo.");
    };

    var where = "compania = '"+rowdata.compania+"' AND flpedido = "+rowdata.flpedido;

    notify_secondary("Buscando los Detalles del Pedido ...");
    lista("mx.com.quezada.web.dao.entity.PedidoDetalleDAO", where, "descripcion",
        onComplete, onError, onFail);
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
    creaGridDetallePedido();

    $("#btn-imprimir-utilidad").click(function() {
        imprimirUtilidad();
    });
}

var compania;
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
            obtenDetallesPedido(rowdata);
            var complete = function(response) {
                compania = response;
            };
            buscarCompania(rowdata.compania, complete);
        }
    });

    $("#pedidos").append($grid);
}

var selectedRowsDetalle;
var sourceGridDetalle;

function percentageformatter(value, columnproperties) {
    return "<span style=\"margin: 4px; margin-top: 8px; float: "+columnproperties.cellsalign + ";\">"+formatPercentage(value)+"</span>";
}

function creaGridDetallePedido() {
    sourceGridDetalle = {
        localdata: [],
        datafields: [
            {name: "compania", type: "string"},
            {name: "flpedido", type: "int"},
            {name: "codigo", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "costo", type: "number"},
            {name: "cantidad", type: "number"},
            {name: "preciolista", type: "number"},
            {name: "precio", type: "number"},
            {name: "importe", type: "number"},
            {name: "prdescuentocomercial", type: "number"},
            {name: "prdescuento", type: "number"},
            {name: "descuento", type: "number"},
            {name: "prieps", type: "number"},
            {name: "ieps", type: "number"},
            {name: "priva", type: "number"},
            {name: "iva", type: "number"},
            {name: "total", type: "number"},
            {name: "femodificacion", type: "string"},
            {name: "precioespecial", type: "string"}
        ],
        datatype: "array"
    };
    var cellclass = function (row, columnfield, value) {
        var precioespecial = sourceGridDetalle.localdata[row].precioespecial;
        if (precioespecial==="1") {
            var selected = selectedRowsDetalle.get(row);
            return typeof selected==="undefined" ?
                "row-yellow" : selected ? "row-dark-yellow" : "row-yellow";
        }
        return "";
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGridDetalle);
    var $grid = $("<div id=\"grid_detalle_pedidos\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "400px",
        altrows: true,
        sortable: true,
        columnsresize: true,
        showstatusbar: true,
        statusbarheight: 30,
        showaggregates: true,
        source: dataAdapter,
        columns: [
            {text: "Pedido", datafield: "flpedido", width: "8%", cellclassname: cellclass},
            {text: "Codigo", datafield: "codigo", width: "10%",
                aggregates: [
                    {"C":
                        function (aggregatedValue, currentValue) {
                            return aggregatedValue+1;
                        }
                    }
                ],
                aggregatesrenderer: function (aggregates, column, element, summaryData) {
                    var renderstring = "<div class='jqx-widget-content style='float: left; width: 100%; height: 100%;'>";
                    $.each(aggregates, function (key, value) {
                        var name = key==="C" ? "Cuenta:" : key+":";
                        var margin = key==="C" ? "margin-top" : "margin-bottom";
                        renderstring += '<div style="position: relative; '+margin+': 6px; margin-left: 6px; margin-right: 6px; text-align: right; overflow: hidden;"><b>'
                                +name+'&nbsp;'+formatNumber(value)+'</b></div>';
                    });
                    renderstring += "</div>";
                    return renderstring;
                },
                cellclassname: cellclass
            },
            {text: "Descripci&oacute;n", datafield: "descripcion", width: "25%", cellclassname: cellclass},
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
                                +name+'&nbsp;'+formatNumber(value)+'</b></div>';
                    });
                    renderstring += "</div>";
                    return renderstring;
                },
                cellclassname: cellclass
            },
            {text: "Precio", datafield: "precio", cellsalign: "right", cellsformat: "c2", width: "10%", cellclassname: cellclass},
            {text: "Importe", datafield: "importe", cellsalign: "right", cellsformat: "c2", width: "12%",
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
                },
                cellclassname: cellclass
            },
            {text: "%Desc.", datafield: "prdescuento", cellsalign: "right", width: "8%",
                cellsrenderer: function (row, columnfield, value, defaulthtml, columnproperties) {
                    return percentageformatter(value, columnproperties);
                },
                cellclassname: cellclass
            },
            {text: "%IVA", datafield: "priva", cellsalign: "right", width: "8%",
                cellsrenderer: function (row, columnfield, value, defaulthtml, columnproperties) {
                    return percentageformatter(value, columnproperties);
                },
                cellclassname: cellclass
            },
            {text: "Total", datafield: "total", cellsalign: "right", cellsformat: "c2", width: "12%",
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
                },
                cellclassname: cellclass
            }
        ],
        ready: function() {
            //$grid.jqxGrid("selectrow", 0);
            //$grid.jqxGrid("focus");
        }
    });
    $grid.on("rowunselect", function (event) {
        var unselectedrowindex = event.args.rowindex;

        selectedRowsDetalle.put(unselectedrowindex, false);
        $grid.jqxGrid("refresh");
    });
    $grid.on("rowselect", function (event) {
        var selectedrowindex = event.args.rowindex;
        if (selectedrowindex===-1)
            return;

        selectedRowsDetalle.put(selectedrowindex, true);
        $grid.jqxGrid("refresh");

        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
            utilidadPedidoDetalle(rowdata);
        }
    });

    $("#pedido-detalle").append($grid);
}

function muestraPedidos(response) {
    sourceGrid.localdata = response;

    var detenidos = 0;
    for(var indx=0; indx<response.length; indx++) {
        if (response[indx].validacion==="DP")
            detenidos++;
    }

    $("#pedidos-totales input[name=tdetenidos]").val(detenidos);

    var $grid = $("#grid_pedidos");
    $grid.jqxGrid("updatebounddata", "cells");

    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function muestraDetallePedido(response) {
    sourceGridDetalle.localdata = response;
    selectedRowsDetalle = new Map();

    var $grid = $("#grid_detalle_pedidos");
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
    if (!validaPermiso("pedidosAutorizarPrecio"))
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
        id: "AutorizarPreciosPedido",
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
            muestraDetallePedido(array);

            obtenPedidos();
        };
        mensaje("<b>Autorizacion de Pedidos terminada correctamente.</b>", complete);
        notify_info("Listo.");
    };

    mvc(data, onComplete, onFail, onError);
}

function imprimirUtilidad() {
    var $grid = $("#grid_detalle_pedidos");
    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        notify_warning("Debe de seleccionar un rengl&oacute;n.");
        return;
    }

    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

    var complete = function() {
        notify_success("Reporte Generado.");
    };
    download("ExportadorExcel?export=UtilidadPedidoDetalle"+getValoresParametros(rowdata), complete);
}

function utilidadPedidoDetalle(rowdata) {
    //
    // Vicky Mejia:
    // Solicitaron que el descuento comercial para el cálculo del margen de utilidad siempre sea fijo 59.50%
    // ESTE PUNTO SOLO APLICA PARA LA EMPRESA INDUSTRIAL QUEZADA.(28-09)
    //
    if (rowdata.compania==="01")
        rowdata.prdescuentocomercial = 0.5950;
    //

    pasaValoresForma("#utilidad-pedido-detalle", rowdata);
    $("#utilidad-pedido-detalle [name=costo]").val(formatMoney(rowdata.costo));
    $("#utilidad-pedido-detalle [name=preciolista]").val(formatMoney(rowdata.preciolista));
    $("#utilidad-pedido-detalle [name=precio]").val(formatMoney(rowdata.precio));
    $("#utilidad-pedido-detalle [name=prdescuentocomercial]").val(formatPercentage(rowdata.prdescuentocomercial));
    $("#utilidad-pedido-detalle [name=prdescuento]").val(formatPercentage(rowdata.prdescuento));
    $("#utilidad-pedido-detalle [name=prdescuentopp]").val(formatPercentage(compania.prdescuentopp));
    $("#utilidad-pedido-detalle [name=prcomision]").val(formatPercentage(compania.prcomision));
    $("#utilidad-pedido-detalle [name=prcostoempaque]").val(formatPercentage(compania.prcostoempaque));

    var costo = redondea(rowdata.preciolista * (1.0 - rowdata.prdescuentocomercial));
    costo = redondea(costo * (1.0 - compania.prdescuentopp));
    costo = redondea(costo * (1.0 - compania.prcomision));
    costo = redondea(costo * (1.0 - compania.prcostoempaque));
    var utilidad = redondea(costo - rowdata.costo);
    var prutilidad = redondea((costo / rowdata.costo) - 1.0, 4);

    var costopedido = redondea(rowdata.precio * (1.0 - rowdata.prdescuento));
    //
    // Vicky Mejia:
    // Únicamente para el calcular el margen del precio solicitado por vendedor no tomar en cuenta el descuento por pronto pago. Ejemplo:
    //
    ////costopedido = redondea(costopedido * (1.0 - compania.prdescuentopp));
    //
    costopedido = redondea(costopedido * (1.0 - compania.prcomision));
    costopedido = redondea(costopedido * (1.0 - compania.prcostoempaque));
    var utilidadpedido = redondea(costopedido - rowdata.costo);
    var prutilidadpedido = redondea((costopedido / rowdata.costo) - 1.0, 4);

    $("#utilidad-pedido-detalle [name=costoneto]").val(formatMoney(costo));
    $("#utilidad-pedido-detalle [name=utilidad]").val(formatMoney(utilidad));
    $("#utilidad-pedido-detalle [name=prutilidad]").val(formatPercentage(prutilidad));
    $("#utilidad-pedido-detalle [name=costopedidoneto]").val(formatMoney(costopedido));
    $("#utilidad-pedido-detalle [name=utilidadpedido]").val(formatMoney(utilidadpedido));
    $("#utilidad-pedido-detalle [name=prutilidadpedido]").val(formatPercentage(prutilidadpedido));
}