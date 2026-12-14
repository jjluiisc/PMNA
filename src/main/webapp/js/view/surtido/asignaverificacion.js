
function initAsignaVerificacion() {
    creaGridOrdenesSurtido();
    creaGridDetallesSurtido();
    obtenOrdenesSurtido();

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

    var $input = $("#ordenesurtido-datos input[name="+campo+"]");
    filtros[campo] = aplica ? $input.val() : null;

    if (aplica)
        $input.attr("disabled", true);
    else
        $input.removeAttr("disabled");

    obtenOrdenesSurtido();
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
        limpiaValoresForma("#ordenesurtido-datos");
    };
    var onComplete = function(response) {
        muestraOrdenesSurtido(response);
        notify_info("Listo.");
    };

    var where = "os.compania = '"+usuario.compania+"' AND os.status = 'TS'";

    var properties = getProperties(filtros);
    properties.forEach(function(element) {
        if (filtros[element]) {
            var prefix = "os.";
            if (element==="cliente")
                prefix = "p.";
            where += " AND "+prefix+element+" LIKE '%"+filtros[element]+"%'";
        }
    });

    notify_secondary("Buscando los registros de Ordenes de Surtido ...");
    coleccion("mx.com.quezada.web.collection.surtido.OrdenesSurtidoCollection", where,
        onComplete, onError, onFail);
}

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
        var validacion = sourceGrid.localdata[row].validacion;
        return "";
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
    var $grid = $("<div id=\"grid_ordenessurtido\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "400px",
        altrows: true,
        sortable: true,
        selectionmode: "multiplerows",
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Pedido", datafield: "flpedido", width: "8%", cellclassname: cellclass},
            {text: "Documento SAE", datafield: "documento", width: "8%", cellclassname: cellclass},
            {text: "Surtido", datafield: "flsurtido", width: "8%", cellclassname: cellclass},
            {text: "Cliente", datafield: "nombrecliente", width: "19%", cellclassname: cellclass},
            {text: "Fecha", datafield: "fecha", width: "10%", cellclassname: cellclass},
            {text: "Enl.", datafield: "enlazado", width: "5%", cellsalign: "center", cellclassname: cellclass},
            {text: "Piezas", datafield: "piezas", cellsalign: "right", cellsformat: "f0", width: "8%", cellclassname: cellclass},
            {text: "Total", datafield: "total", cellsalign: "right", cellsformat: "c2", width: "8%", cellclassname: cellclass},
            {text: "Surtidas", datafield: "surtidas", cellsalign: "right", cellsformat: "f0", width: "8%", cellclassname: cellclass},
            {text: "Equipo", datafield: "equipo", width: "9%", cellclassname: cellclass},
            {text: "Surtidor", datafield: "surtidor", width: "9%", cellclassname: cellclass}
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
            pasaValoresForma("#ordenesurtido-datos", rowdata);

            $("#ordenesurtido-datos input[name=fecha]").val(rowdata.fecha.substring(0,10));

            direccionEnvio(rowdata);

            var $btn = $("#btn-detalles");
            if ($btn.hasClass("active"))
                consultaDetalles(rowdata);
        }
    });

    $("#ordenessurtido").append($grid);
}

var sourceGridDetalles;

function creaGridDetallesSurtido() {
    sourceGridDetalles = {
        localdata: [],
        datafields: [
            {name: "compania", type: "string"},
            {name: "flsurtido", type: "number"},
            {name: "flpedido", type: "number"},
            {name: "florden", type: "number"},
            {name: "fldsurtido", type: "number"},
            {name: "referencia", type: "string"},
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
            {name: "codigo", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "ubicacion", type: "string"},
            {name: "piezas", type: "number"},
            {name: "precio", type: "number"},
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
            {text: "Pedido", datafield: "flpedido", width: "10%"},
            {text: "Documento SAE", datafield: "documento", width: "10%"},
            {text: "Surtido", datafield: "flsurtido", width: "10%"},
            {text: "Codigo", datafield: "codigo", width: "10%"},
            {text: "Descripcion", datafield: "descripcion", width: "40%"},
            {text: "Cantidad", datafield: "piezas", cellsalign: "right", width: "10%",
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
            {text: "Surtida", datafield: "surtidas", cellsalign: "right", width: "10%",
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
        var $direccion = $("#ordenesurtido-datos [name=direccion]");
        $direccion.val(response.direccion.direccion);
        var $descripcion_direccion = $("#ordenesurtido-datos [name=descripcion_direccion]");
        $descripcion_direccion.val(response.direccion.descripcion);

        notify_info("Listo.");        
    };
    notify_secondary("Obteniendo Direccion de Envio ...");
    mvc(data, onComplete, onFail, onError);
}

function muestraOrdenesSurtido(response) {
    sourceGrid.localdata = response;

    var $grid = $("#grid_ordenessurtido");
    $grid.jqxGrid("updatebounddata", "cells");

    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function enviaVerficadorAsignado() {
    var $grid = $("#grid_ordenessurtido");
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
        var msg = "No hay información de Ordenes de Surtido seleccionados.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var onCancel = function() {
    };
    var onSelected = function(response) {
        enviaEquipoVerificacion(documentos, registros, response.equipo);
    };
    seleccionaEquipoVerficacion(onSelected, onCancel);
}

function enviaEquipoVerificacion(documentos, registros, equipo) {
    var onAceptar = function() {
        enviaVerificacion(registros, equipo);
    };
    pregunta("&iquest;Esta seguro de <b>INICIAR LA VERIFICACI&Oacute;N</b> de estos Pedidos <b>["+documentos+"]</b>"
        +"con este <b>EQUIPO DE VERIFICACION</b> <span class=\"f_size_large\">"+equipo+"</span>?", onAceptar);
}

function enviaVerificacion(registros, equipo) {
    var $btn = $("#btn-equipo-verificacion");
    $btn.attr("disabled", true);

    var data = {
        id: "GeneraContenedoresSurtido",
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
        var mensaje = "Error al Generar los Contenedores de Surtido.<br><b>("+err.status+") "+err.statusText+"</b>";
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
        notify_info("Generaci&oacute;n de Contenedores Terminada Correctamente.");
        var aceptar = function() {
            onAceptar();
            obtenOrdenesSurtido();
        };
        mensaje("<b>Generaci&oacute;n de Contenedores Terminada Correctamente.</b>", aceptar);
    };
    notify_secondary("Generando Contenedores de Surtido ...");
    mvc(data, onComplete, onFail, onError);
}

function observacionesPedido(campo) {
    var $grid = $("#grid_ordenessurtido");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ninguna Orden de Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var selectedrowindex = rowindexes[0];
    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

    var complete = function(response) {
    };
    dialogoObservacionesPedido(rowdata, campo, false, complete);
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

    var where = "osd.compania = '"+rowdata.compania+"' AND osd.flsurtido = '"+rowdata.flsurtido+"'";

    notify_secondary("Buscando los Detalles de la Orden de Surtido ...");
    coleccion("mx.com.quezada.web.collection.surtido.OrdenesSurtidoDetalleCollection", where,
        onComplete, onError, onFail);
}

function muestraDetalles(response) {
    sourceGridDetalles.localdata = response;

    var $grid = $("#grid_detalles");
    $grid.jqxGrid("updatebounddata", "cells");

    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function detalleOrdenSurtido() {
    var $btn = $("#btn-detalles");
    if ($btn.hasClass("active")) {
        ocultaDetalles();
        $btn.removeClass("active");
        return;
    }

    var $gridc = $("#grid_ordenessurtido");
    var selectedrowindex = $gridc.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        var msg = "No ha seleccionado ninguna Orden de Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var rowdata = $gridc.jqxGrid("getrowdata", selectedrowindex);

    $btn.addClass("active");

    var $div = $("#div-detalles");
    $div.removeClass("invisible");

    $(window).scrollTop($div.position().top);

    consultaDetalles(rowdata);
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

    if (rowdata.status==="TS") {
        var cancelar = function() {
        };
        var aceptar = function() {
            cancelaTerminoOrdenSurtidoConfirmado(rowdata);
        };
        pregunta("&iquest;Realmente desea Cancelar EL TERMINO DE SURTIDO de la Orden de Surtido <b>["+rowdata.flsurtido+"]</b>?", aceptar, cancelar);
    }
    else {
        var msg = "Estado ["+rowdata.status+"] incorrecto de la Orden de Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }
}

function cancelaTerminoOrdenSurtidoConfirmado(rowdata) {
    var data = {
        id: "CancelaTerminoOrdenSurtido",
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
