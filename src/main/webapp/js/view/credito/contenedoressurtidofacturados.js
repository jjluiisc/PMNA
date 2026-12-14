
function initContenedoresSurtido() {
    creaGridContenedoresSurtido();
    creaGridDetallesContenedorSurtido();
    obtenContenedoresSurtido();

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

    var $input = $("#contenedorsurtido-datos [name="+campo+"]");
    filtros[campo] = aplica ? $input.val() : null;

    obtenContenedoresSurtido();
}

function aplicaFiltro(campo) {
    var $input = $("#contenedorsurtido-datos [name="+campo+"]");
    filtros[campo] = $input.val();

    obtenContenedoresSurtido();
}

var sourceGrid;

function creaGridContenedoresSurtido() {
    sourceGrid = {
        localdata: [],
        datafields: [
            {name: "compania", type: "string"},
            {name: "flpedido", type: "number"},
            {name: "documento", type: "string"},
            {name: "flcontenedor", type: "number"},
            {name: "cliente", type: "string"},
            {name: "nombrecliente", type: "string"},
            {name: "fecha", type: "string"},
            {name: "piezas", type: "number"},
            {name: "surtidas", type: "number"},
            {name: "verificadas", type: "surtidas"},
            {name: "total", type: "number"},
            {name: "flfactura", type: "number"},
            {name: "equipo", type: "string"},
            {name: "verificador", type: "string"},
            {name: "uuid", type: "string"}
        ],
        datatype: "array"
    };
    var cellclass = function (row, columnfield, value) {
        var status = sourceGrid.localdata[row].status;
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
            {text: "Servicio", datafield: "flpedido", width: "8%", cellclassname: cellclass},
            {text: "Docto.", datafield: "documento", width: "8%", cellclassname: cellclass},
            {text: "Contenedor", datafield: "flcontenedor", width: "8%", cellclassname: cellclass},
            {text: "Cliente", datafield: "nombrecliente", width: "12%", cellclassname: cellclass},
            {text: "Fecha", datafield: "fecha", width: "14%", cellclassname: cellclass},
            {text: "Solicitadas", datafield: "piezas", cellsalign: "right", cellsformat: "f0", width: "8%", cellclassname: cellclass},
            {text: "Surtidas", datafield: "surtidas", cellsalign: "right", cellsformat: "f0", width: "8%", cellclassname: cellclass},
            {text: "Verificadas", datafield: "verificadas", cellsalign: "right", cellsformat: "f0", width: "8%", cellclassname: cellclass},
            {text: "Total", datafield: "total", cellsalign: "right", cellsformat: "c2", width: "8%", cellclassname: cellclass},
            {text: "Equipo", datafield: "equipo", width: "9%", cellclassname: cellclass},
            {text: "Verificador", datafield: "verificador", width: "9%", cellclassname: cellclass},
            {text: "UUID", datafield: "uuid", width: "15%", cellclassname: cellclass}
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
            pasaValoresForma("#contenedorsurtido-datos", rowdata);

            var $btn = $("#btn-detalles");
            if ($btn.hasClass("active"))
                consultaDetalles(rowdata);
        }
    });

    $("#contenedoressurtido").append($grid);
}

var sourceGridDetalles;

function creaGridDetallesContenedorSurtido() {
    sourceGridDetalles = {
        localdata: [],
        datafields: [
            {name: "compania", type: "string"},
            {name: "flcontenedor", type: "number"},
            {name: "flpedido", type: "number"},
            {name: "florden", type: "number"},
            {name: "fldcontenedor", type: "number"},
            {name: "referencia", type: "string"},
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
            {name: "cliente", type: "string"},
            {name: "nombrecliente", type: "string"},
            {name: "fecreacion", type: "string"},
            {name: "femodificacion", type: "string"},
            {name: "codigo", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "ubicacion", type: "string"},
            {name: "contenedor", type: "string"},
            {name: "piezas", type: "number"},
            {name: "surtidas", type: "number"},
            {name: "precio", type: "number"},
            {name: "total", type: "number"},
            {name: "verificadas", type: "number"},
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
            {text: "D.SAE", datafield: "documento", width: "10%"},
            {text: "Contenedor", datafield: "flcontenedor", width: "10%"},
            {text: "Codigo", datafield: "codigo", width: "10%"},
            {text: "Descripcion", datafield: "descripcion", width: "24%"},
            {text: "Contenedor", datafield: "contenedor", width: "10%"},
            {text: "Solicitadas", datafield: "piezas", cellsalign: "right", width: "8%",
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
            {text: "Surtidas", datafield: "surtidas", cellsalign: "right", width: "8%",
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
            {text: "Verificadas", datafield: "verificadas", cellsalign: "right", width: "8%",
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

    var where = "cs.compania = '"+usuario.compania+"' AND cs.status = 'FA'";

    var properties = getProperties(filtros);
    properties.forEach(function(element) {
        if (filtros[element]) {
            var prefix = "cs";
            if (element==="cliente"){
                prefix = "F";
                element = "CVE_CLPV";
            }
            where += " AND "+prefix+"."+element+" LIKE '%"+filtros[element]+"%'";
        }
    });

    notify_secondary("Buscando los registros de Contenedores Surtido ...");
    coleccion("mx.com.quezada.web.collection.FacturaCollection", where,
        onComplete, onError, onFail);
}

function muestraContenedoresSurtido(response) {
    sourceGrid.localdata = response;

    var $grid = $("#grid_contenedoressurtido");
    $grid.jqxGrid("updatebounddata", "cells");
    $grid.jqxGrid("removesort");
    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function cancelarFacturadoContenedorSurtido() {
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

    if (rowdata.status==="FA") {
        var cancelar = function() {
        };
        var aceptar = function() {
            cancelarFacturadoContenedorSurtidoConfirmado(rowdata);
        };
        pregunta("&iquest;Realmente desea Cancelar LA FACTURA DEL Contenedor Surtido <b>["+rowdata.flcontenedor+"]</b> ?", aceptar, cancelar);
    }
    else {
        var msg = "Estado ["+rowdata.status+"] incorrecto de la Contenedor Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }
}

function cancelarFacturadoContenedorSurtidoConfirmado(rowdata) {
    var data = {
        id: "CancelaFacturaContenedorSurtido",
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

    var where = "csd.compania = '"+rowdata.compania+"' AND csd.flcontenedor = '"+rowdata.flcontenedor+"'";

    notify_secondary("Buscando los Detalles de la Certificacion ...");
    coleccion("mx.com.quezada.web.collection.surtido.ContenedorSurtidoDetalleCollection", where,
        onComplete, onError, onFail);
}

function muestraDetalles(response) {
    sourceGridDetalles.localdata = response;

    var $grid = $("#grid_detalles");
    $grid.jqxGrid("updatebounddata", "cells");

    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function detallesContenedorSurtido() {
    var $btn = $("#btn-detalles");
    if ($btn.hasClass("active")) {
        ocultaDetalles();
        $btn.removeClass("active");
        return;
    }

    var $gridc = $("#grid_contenedoressurtido");
    var selectedrowindex = $gridc.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        var msg = "No ha seleccionado ningun Contenedor Surtido.";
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

function ticketContenedorSurtido() {
    var $gridc = $("#grid_contenedoressurtido");
    var selectedrowindex = $gridc.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        var msg = "No ha seleccionado ningun Contenedor Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var rowdata = $gridc.jqxGrid("getrowdata", selectedrowindex);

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
        var opciones = [];
        //
        var paramsPV = "compania="+usuario.compania+"&flcontenedor="+rowdata.flcontenedor;
        
        var opcionPV = {
                nombre: "Pedido Verificado ["+rowdata.flpedido+"]",
                funcion: "ejecutaReporte('ContenedorSurtidoTicket','"+paramsPV+"'); return false;"
            };
            
        opciones.push(opcionPV);    
        //
        for (var indx=0; indx<response.length; indx++) {
            var params = "compania="+response[indx].compania
                    +"&flcontenedor="+response[indx].flcontenedor
                    +"&contenedor="+response[indx].contenedor;
            var opcion = {
                nombre: "Contenedor ["+response[indx].contenedor+"]",
                funcion: "ejecutaReporte('ContenedorSurtidoTicket','"+params+"'); return false;"
            };
            opciones.push(opcion);
        }
        abreOpciones("Ticket Contenedor Surtido", opciones);

        notify_info("Listo.");
    };

    var where = "csd.compania = '"+rowdata.compania+"' AND csd.flcontenedor = '"+rowdata.flcontenedor+"'";

    notify_secondary("Buscando los Detalles de la Certificacion ...");
    coleccion("mx.com.quezada.web.collection.surtido.ContenedorSurtidoContenedorCollection", where,
        onComplete, onError, onFail);
}

function xmlContenedorSurtido() {
    var $gridc = $("#grid_contenedoressurtido");
    var selectedrowindex = $gridc.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        var msg = "No ha seleccionado ningun Contenedor Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var rowdata = $gridc.jqxGrid("getrowdata", selectedrowindex);
    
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

function reporteOrdenTrabajo(){
    var $gridc = $("#grid_contenedoressurtido");
    var selectedrowindex = $gridc.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        var msg = "No ha seleccionado ninguna Orden de Trabajo.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var rowdata = $gridc.jqxGrid("getrowdata", selectedrowindex);
    
    var parametros = {};
    parametros["compania"] = rowdata.compania;
    parametros["flcontenedor"] = rowdata.flcontenedor;
    ejecutaReporte('OrdenTrabajo','compania='+rowdata.compania+'&flcontenedor='+rowdata.flcontenedor); 
}

function ordenTrabajoContenedorSurtido() {
    var $gridc = $("#grid_contenedoressurtido");
    var selectedrowindex = $gridc.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        var msg = "No ha seleccionado ningun Contenedor Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var rowdata = $gridc.jqxGrid("getrowdata", selectedrowindex);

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
        var opciones = [];
        //
        var paramsPV = "compania="+usuario.compania+"&flcontenedor="+rowdata.flcontenedor;
        
        var opcionPV = {
                nombre: "Pedido Verificado ["+rowdata.flpedido+"]",
                funcion: "ejecutaReporte('OrdenTrabajoContenedorSurtido','"+paramsPV+"'); return false;"
            };
            
        opciones.push(opcionPV);    
        //
        for (var indx=0; indx<response.length; indx++) {
            var params = "compania="+response[indx].compania
                    +"&flcontenedor="+response[indx].flcontenedor
                    +"&contenedor="+response[indx].contenedor;
            var opcion = {
                nombre: "Contenedor ["+response[indx].contenedor+"]",
                funcion: "ejecutaReporte('OrdenTrabajoContenedorSurtido','"+params+"'); return false;"
            };
            opciones.push(opcion);
        }
        abreOpciones("O.T. Contenedor Surtido", opciones);

        notify_info("Listo.");
    };

    var where = "csd.compania = '"+rowdata.compania+"' AND csd.flcontenedor = '"+rowdata.flcontenedor+"'";

    notify_secondary("Buscando los Detalles de la Certificacion ...");
    coleccion("mx.com.quezada.web.collection.surtido.ContenedorSurtidoContenedorCollection", where,
        onComplete, onError, onFail);
}

function observacionesContenedorSurtido(campo) {
    var $grid = $("#grid_contenedoressurtido");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun Contenedor Surtido.";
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
    dialogoObservacionesContenedorSurtido(rowdata, campo, true, complete);
}

function generaBackorderContenedorSurtido() {
    var $gridc = $("#grid_contenedoressurtido");
    var selectedrowindex = $gridc.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        var msg = "No ha seleccionado ningun Contenedor Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var rowdata = $gridc.jqxGrid("getrowdata", selectedrowindex);

    var cancelar = function() {
    };
    var aceptar = function() {
        generaBackorderContenedorSurtidoConfirmado(rowdata);
    };
    pregunta("&iquest;Realmente desea Generar EL BACKORDER DEL Contenedor Surtido <b>["+rowdata.flcontenedor+"]</b> ?", aceptar, cancelar);
}

function generaBackorderContenedorSurtidoConfirmado(rowdata) {
    var data = {
        id: "GeneraBackOrderContenedorSurtido",
        compania: rowdata.compania,
        usuario: usuario.usuario,
        foliocontenedor: rowdata.flcontenedor
    };

    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al generar backorder.<br><br><b>("+err.status+") "+err.statusText+"</b>";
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
        if (response.pedido) {
            mensaje("Se genero el Pedido de BackOrder <b>["+response.pedido.flpedido+"]</b>");
        }
        notify_info("Listo.");
    };

    mvc(data, onComplete, onFail, onError);
}

function enlazarFacturas() {
    var onAceptar = function() {
        enlazarFacturasConfirmado();
    };
    pregunta("&iquest;Esta seguro de ejecutar el proceso de <b>ENLAZAR FACTURAS</b> con las Ordenes de Surtido?", onAceptar);
}

function enlazarFacturasConfirmado() {
    var $btn = $("#btn-enlazar-facturas");
    $btn.attr("disabled", true);

    var data = {
        id: "EnlazarFacturas",
        compania: usuario.compania,
        usuario: usuario.usuario
    };

    var onAceptar = function(err) {
        $btn.removeAttr("disabled");
        $btn.focus();
    };
    var onFail = function(err) {
        var mensaje = "Error al Enlazar las Facturas.<br><b>("+err.status+") "+err.statusText+"</b>";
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
        notify_info("Enlace de Facturas Terminado Correctamente."
            +"<br><b>("+response.length+")</b> Ordenes de Surtido enlazada(s)");
        var aceptar = function() {
            onAceptar();
            obtenFacturas();
        };
        mensaje("<b>Enlace de Facturas Terminado Correctamente.</b>"
            +"<br><b>("+response.length+")</b> Ordenes de Surtido enlazada(s)", aceptar);
    };
    notify_secondary("Enlazando Facturas ...");
    mvc(data, onComplete, onFail, onError);
}

function reporteFacura() {
    var $gridc = $("#grid_contenedoressurtido");
    var selectedrowindex = $gridc.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        var msg = "No ha seleccionado ningun Contenedor Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var rowdata = $gridc.jqxGrid("getrowdata", selectedrowindex);
    
    var parametros = {};
    parametros["compania"] = rowdata.compania;
    parametros["flfactura"] = rowdata.flfactura;
    ejecutaReporte('Factura','compania='+rowdata.compania+'&flfactura='+rowdata.flfactura);   
}

function reporteNotaVenta() {
    var $gridc = $("#grid_contenedoressurtido");
    var selectedrowindex = $gridc.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        var msg = "No ha seleccionado ningun Contenedor Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var rowdata = $gridc.jqxGrid("getrowdata", selectedrowindex);
    
    var parametros = {};
    parametros["compania"] = rowdata.compania;
    parametros["flfactura"] = rowdata.flfactura;
    ejecutaReporte('NotaVenta','compania='+rowdata.compania+'&flfactura='+rowdata.flfactura);   
}