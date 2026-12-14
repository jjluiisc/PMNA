
function initGenera() {
    creaGridContenedoresSurtido();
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
            {name: "cliente", type: "string"},
            {name: "nombrecliente", type: "string"},
            {name: "fecreacion", type: "string"},
            {name: "femodificacion", type: "string"},
            {name: "piezas", type: "number"},
            {name: "surtidas", type: "number"},
            {name: "total", type: "number"},
            {name: "verificadas", type: "surtidas"},
            {name: "enlazado", type: "string"}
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
        selectionmode: "multiplerows",
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Pedido", datafield: "flpedido", width: "8%", cellclassname: cellclass},
            {text: "Contenedor", datafield: "flcontenedor", width: "8%", cellclassname: cellclass},
            {text: "No Cli", datafield: "cliente", width: "8%", cellclassname: cellclass},
            {text: "Cliente", datafield: "nombrecliente", width: "12%", cellclassname: cellclass},
            {text: "Fecha", datafield: "fecha", width: "14%", cellclassname: cellclass},
            {text: "Enl.", datafield: "enlazado", width: "5%", cellsalign: "center", cellclassname: cellclass},
            {text: "Solicitadas", datafield: "piezas", cellsalign: "right", cellsformat: "f0", width: "8%", cellclassname: cellclass},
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

    var where = "cs.compania = '"+usuario.compania+"' AND cs.status = 'TE'";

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
    coleccion("mx.com.quezada.web.collection.surtido.ContenedoresSurtidoCollection", where,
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

function facturaManual() {
    var $grid = $("#grid_contenedoressurtido");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun contenedor.";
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
            registros = registros+rowdata.compania+";"+rowdata.flcontenedor+"|";
        }
    }

    if (documentos.length===0) {
        var msg = "No hay información de Contenedores seleccionados.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var onAceptar = function() {
        facturaManualConfirmado(registros);
    };
    pregunta("&iquest;Esta seguro <b>DE FACTURAR MANUALMENTE</b> estos Pedidos <b>["+documentos+"]</b>?", onAceptar);
}

function facturaManualConfirmado(registros) {
    var $btn = $("#btn-factura-manual");
    $btn.attr("disabled", true);

    var data = {
        id: "FacturasManuales",
        compania: usuario.compania,
        usuario: usuario.usuario,
        registros: registros
    };

    var onAceptar = function(err) {
        $btn.removeAttr("disabled");
        $btn.focus();
    };
    var onFail = function(err) {
        var mensaje = "Error al Generar las Facturas.<br><b>("+err.status+") "+err.statusText+"</b>";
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
        var aceptar = function() {
            onAceptar();
            obtenContenedoresSurtido();
        };

        if (response.archivo&&response.archivo!=="")
            download("Descarga?archivo="+response.archivo);

        notify_info("Generaci&oacute;n de Facturas terminado Correctamente.");
        if (response.wrn!=="") {
            precaucion("<b>Generaci&oacute;n de Facturas Terminado con errores.</b><br>"
                +response.wrn, aceptar);
        } else {
            mensaje("<b>Generaci&oacute;n de Facturas Terminado Correctamente.</b>", aceptar);
        }
    };
    notify_secondary("Generando Facturas ...");
    mvc(data, onComplete, onFail, onError);
}

function generaFacturas() {
    var $grid = $("#grid_contenedoressurtido");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun contenedor.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }
    
    var esMismoCliente = true;
    var nombrecliente = "";
    if(rowindexes.length > 0){
        var selectedrowindex = rowindexes[0];
        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata){
            nombrecliente = rowdata.cliente;
        }
    }
    
    var documentos = "";
    var registros = "";
    for(var indx=0; indx<rowindexes.length; indx++) {
        var selectedrowindex = rowindexes[indx];
        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
            if(nombrecliente !== rowdata.cliente)
                esMismoCliente = false;
            documentos = documentos+rowdata.flpedido+";";
            registros = registros+rowdata.compania+";"+rowdata.flcontenedor+"|";
            nombrecliente = rowdata.cliente;
        }
    }
    
    if(esMismoCliente== false){
        var msg = "Es recomendable que los contenedores sean del mismo cliente.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    if (documentos.length===0) {
        var msg = "No hay información de Contenedores seleccionados.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }
    
    var onCancel = function() {
    };
    var onSelected = function(response) {
        var onAceptar = function() {
            generaFacturasConfirmado(registros, response.metodo, response.forma, response.uso);
        };
        pregunta("&iquest;Esta seguro <b>DE FACTURAR</b> estos Pedidos <b>["+documentos+"]</b>?", onAceptar);
    };
    seleccionaMetodoYFormaPago(onSelected, onCancel);
}

function generaFacturasConfirmado(registros, metodo, forma, uso) {
    var $btn = $("#btn-genera-facturas");
    $btn.attr("disabled", true);
    
    console.log(metodo+" "+forma);

    var data = {
        id: "GeneraFacturas",
        compania: usuario.compania,
        usuario: usuario.usuario,
        registros: registros,
        metodoPago: metodo,
        formaPago: forma,
        usoDeCFDI: uso
    };

    var onAceptar = function(err) {
        $btn.removeAttr("disabled");
        $btn.focus();
    };
    var onFail = function(err) {
        var mensaje = "Error al Generar las Facturas.<br><b>("+err.status+") "+err.statusText+"</b>";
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
        var aceptar = function() {
            onAceptar();
            obtenContenedoresSurtido();
        };
        notify_info("Generaci&oacute;n de Facturas terminado Correctamente.");
        if (response.wrn!=="") {
            precaucion("<b>Generaci&oacute;n de Facturas Terminado con errores.</b><br>"
                +response.wrn, aceptar);
        } else {
            mensaje("<b>Generaci&oacute;n de Facturas Terminado Correctamente.</b>", aceptar);
        }
    };
    notify_secondary("Generando Facturas ...");
    mvc(data, onComplete, onFail, onError);
}

function generaNotaVenta() {
    var $grid = $("#grid_contenedoressurtido");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun contenedor.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }
    
    var esMismoCliente = true;
    var nombrecliente = "";
    if(rowindexes.length > 0){
        var selectedrowindex = rowindexes[0];
        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata){
            nombrecliente = rowdata.cliente;
        }
    }
    
    var documentos = "";
    var registros = "";
    for(var indx=0; indx<rowindexes.length; indx++) {
        var selectedrowindex = rowindexes[indx];
        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
            if(nombrecliente !== rowdata.cliente)
                esMismoCliente = false;
            documentos = documentos+rowdata.flpedido+";";
            registros = registros+rowdata.flcontenedor+",";
            nombrecliente = rowdata.cliente;
        }
    } 
    
    if(esMismoCliente== false){
        var msg = "Es recomendable que los contenedores sean del mismo cliente.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    if (documentos.length===0) {
        var msg = "No hay información de Contenedores seleccionados.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }
    
    var onCancel = function() {
    };
    var onSelected = function(response) {
        var onAceptar = function() {
            generaNotaVentaConfirmado(nombrecliente, registros, response.metodo, response.forma, response.uso);
        };
        pregunta("&iquest;Esta seguro <b>DE GENERAR NOTA DE VENTA</b> de estos Pedidos <b>["+documentos+"]</b>?", onAceptar);
    };
    seleccionaMetodoYFormaPago(onSelected, onCancel);
}

function generaNotaVentaConfirmado(cliente, registros, metodo, forma, uso) {
    var valores = {
        compania: usuario.compania,
        usuario: usuario.usuario,
        cliente: cliente,
        ventas: registros,
        metodo: metodo,
        forma: forma,
        uso: uso
    };
    
    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al ejecutar la accion en el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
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

        //var params = "compania="+usuario.compania+"&uuid="+response.uuid;
        //top.location = "/erp/Reporteador?reporte=Cfdi&"+params;
        var aceptar = function() {
            onAceptar();
            obtenContenedoresSurtido();
        };
        mensaje("<b>Generaci&oacute;n de Notas de Venta Terminado Correctamente.</b>", aceptar);
        notify_info("Listo.");
    };
    notify_secondary("Generando la Factura ...");
    accion("mx.com.quezada.web.dao.entity.CfdiDAO", "generaNotaVenta", JSON.stringify(valores),
        onComplete, onError, onFail);
}

function observacionesPedido(campo) {
    var $grid = $("#grid_contenedoressurtido");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun contenedor.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var selectedrowindex = rowindexes[0];
    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

    var onAceptar = function() {
    };
    var onFail = function(err) {
        var mensaje = "Error al buscar el Pedido.<br><b>("+err.status+") "+err.statusText+"</b>";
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
        var complete = function(response) {
        };
        dialogoObservacionesPedido(response, campo, false, complete);
    };
    registro("mx.com.quezada.web.dao.entity.PedidoDAO", rowdata.compania+"|"+rowdata.flpedido,
         onComplete, onError, onFail);
}

function generaCFDIFactura(){
    var $grid = $("#grid_contenedoressurtido");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun contenedor.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }
    
    var esMismoCliente = true;
    var nombrecliente = "";
    if(rowindexes.length > 0){
        var selectedrowindex = rowindexes[0];
        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata){
            nombrecliente = rowdata.cliente;
        }
    }
    
    var documentos = "";
    var registros = "";
    for(var indx=0; indx<rowindexes.length; indx++) {
        var selectedrowindex = rowindexes[indx];
        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
            if(nombrecliente !== rowdata.cliente)
                esMismoCliente = false;
            documentos = documentos+rowdata.flpedido+";";
            registros = registros+rowdata.flcontenedor+",";
            nombrecliente = rowdata.cliente;
        }
    } 
    
    if(esMismoCliente== false){
        var msg = "Es recomendable que los contenedores sean del mismo cliente.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    if (documentos.length===0) {
        var msg = "No hay información de Contenedores seleccionados.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }
    
    var onCancel = function() {
    };
    var onSelected = function(response) {
        var onAceptar = function() {
            generaCFDIFacturaConfirmado(nombrecliente, registros, response.metodo, response.forma, response.uso);
        };
        pregunta("&iquest;Esta seguro <b>DE FACTURAR</b> estos Pedidos <b>["+documentos+"]</b>?", onAceptar);
    };
    seleccionaMetodoYFormaPago(onSelected, onCancel);
}

function generaCFDIFacturaConfirmado(cliente, registros, metodo, forma, uso){
    
    var valores = {
        compania: usuario.compania,
        usuario: usuario.usuario,
        cliente: cliente,
        ventas: registros,
        metodo: metodo,
        forma: forma,
        uso: uso
    };
    
    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al ejecutar la accion en el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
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

        //var params = "compania="+usuario.compania+"&uuid="+response.uuid;
        //top.location = "/erp/Reporteador?reporte=Cfdi&"+params;
        var aceptar = function() {
            onAceptar();
            obtenContenedoresSurtido();
        };
        mensaje("<b>Generaci&oacute;n de Facturas Terminado Correctamente.</b>", aceptar);
        notify_info("Listo.");
    };
    notify_secondary("Generando la Factura ...");
    accion("mx.com.quezada.web.dao.entity.CfdiDAO", "generaVentasCFDI", JSON.stringify(valores),
        onComplete, onError, onFail);
}
