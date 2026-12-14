
function initVerifica() {
    creaGridDetalles();

    var $contenedor = $("#contenedorsurtidodetalle [name=contenedor]");
    $contenedor.keydown(function(e) {
        var key = e.keyCode;
        switch(key) {
            case 13:
                $codigo.focus();
                $codigo.select();
                return false;
            case 27:
                limpiarDetalle();
                return false;
        }
    });

    var $codigo = $("#contenedorsurtidodetalle [name=codigo]");
    $codigo.keydown(function(e) {
        var key = e.keyCode;
        switch(key) {
            case 13:
                buscaProducto();
                return false;
            case 27:
                limpiarDetalle();
                return false;
        }
    });

    buscaContenedoresVerificandose();

    notify_info("Listo.");
}

var sourceGrid;

function creaGridDetalles() {
    sourceGrid = {
        localdata: [],
        id: "fldcontenedor",
        datafields: [
            {name: "compania", type: "string"},
            {name: "flcontenedor", type: "int"},
            {name: "fldcontenedor", type: "int"},
            {name: "status", type: "string"},
            {name: "codigo", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "ubicacion", type: "string"},
            {name: "contenedor", type: "string"},
            {name: "surtidas", type: "number"},
            {name: "precio", type: "number"},
            {name: "total", type: "number"},
            {name: "verificadas", type: "number"}
        ],
        datatype: "array"
    };
    var cellclass = function (row, columnfield, value) {
        var validacion = sourceGrid.localdata[row].validacion;
        return "";
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
    var $grid = $("<div id=\"grid_detalles\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "400px",
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Linea", datafield: "fldcontenedor", width: "4%", cellclassname: cellclass},
            {text: "Ubicacion", datafield: "ubicacion", width: "15%", cellclassname: cellclass},
            {text: "Contenedor", datafield: "contenedor", width: "15%", cellclassname: cellclass},
            {text: "Codigo", datafield: "codigo", width: "10%", cellclassname: cellclass},
            {text: "Descripcion", datafield: "descripcion", width: "40%", cellclassname: cellclass},
            {text: "Surtidas", datafield: "surtidas", width: "8%", cellsformat: "f0", cellsalign: "right", cellclassname: cellclass},
            {text: "Verificadas", datafield: "verificadas", width: "8%", cellsformat: "f0", cellsalign: "right", cellclassname: cellclass}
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
            //pasaValoresForma("#pedido-datos", rowdata);

            //$("#pedido-datos input[name=piezas]").val(formatNumber(rowdata.piezasreasignadas));
            //$("#pedido-datos input[name=total]").val(formatMoney(rowdata.total));
        }
    });

    $("#detalles").append($grid);
}

function buscaContenedoresVerificandose() {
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
        buscaContenedores();
    };
    var onComplete = function(response) {
        notify_info("Listo.");

        if (response.length===0) {
            buscaContenedores();
            return;
        }

        var rowdata = response[0];
        var cancelar = function() {
        };
        var aceptar = function() {
            procesaContenedor("VerificaContenedorSurtido", rowdata);
        };
        pregunta("Tiene un Contenedor Surtido <span class=\"f_size_large\"><b>["+rowdata.flcontenedor+"]</b></span> que esta Verificandose."
                +"&iquest;Desea recuperar este Contenedor Surtido?", aceptar, cancelar);
    };

    var where = "cs.compania = '"+usuario.compania+"' AND cs.status = 'VF' AND cs.verificador = '"+usuario.usuario+"'";

    notify_secondary("Buscando Contenedores que se estan Verificando ...");
    coleccion("mx.com.quezada.web.collection.surtido.ContenedoresSurtidoCollection", where,
        onComplete, onError, onFail);
}

function buscaContenedores() {
    var onAceptar = function() {
    };
    var onFail = function(err) {
        var mensaje = "Error al Buscar el Verificador.<br><b>("+err.status+") "+err.statusText+"</b>";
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
        var onCompleteII = function(response) {
            procesaContenedor("ProcesaContenedorSurtido", response);
            notify_info("Listo.");
        };
        notify_secondary("Buscando Contenedores Pendientes de Verificar ...");
        busquedaContenedoresPendientes(response.compania, response.equipo, onCompleteII, onError);
    };
    registro("mx.com.quezada.web.dao.entity.VerificadorDAO", usuario.compania+"|"+usuario.usuario,
         onComplete, onError, onFail);
}

function procesaContenedor(id, rowdata) {
    var data = {
        id: id,
        compania: usuario.compania,
        usuario: usuario.usuario,
        foliocontenedor: rowdata.flcontenedor
    };

    var onAceptar = function(err) {
    };
    var onFail = function(err) {
        var mensaje = "Error al Procesar el Contenedor Surtido.<br><b>("+err.status+") "+err.statusText+"</b>";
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
        pasaValoresForma("#contenedorsurtido", response.contenedor);

        var $flcontenedor = $("#contenedorsurtido [name=flcontenedor]");
        $flcontenedor.attr("data-record", JSON.stringify(response.contenedor));

        var $contenedor = $("#contenedorsurtidodetalle [name=contenedor]");
        $contenedor.attr("data-record", JSON.stringify(response.contenedoresasignados));

        muestraDetalles(response.detalles);

        if (response.direccion) {
            var $direccion = $("#contenedorsurtido [name=direccion]");
            $direccion.val(response.direccion.direccion);
            var $descripcion_direccion = $("#contenedorsurtido [name=descripcion_direccion]");
            $descripcion_direccion.val(response.direccion.descripcion);
        }

        notify_info("Listo.");
    };
    notify_secondary("Procesando el Contenedor Surtido ...");
    mvc(data, onComplete, onFail, onError);
}

function muestraDetalles(response) {
    sourceGrid.localdata = response;

    var $grid = $("#grid_detalles");
    $grid.jqxGrid("updatebounddata", "cells");

    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function limpiarDetalle() {
    var $form = $("#contenedorsurtidodetalle");

    limpiaValoresForma($form);

    var $contenedor = $("#contenedorsurtidodetalle [name=contenedor]");
    $contenedor.focus();
}

function buscaProducto() {
    var $codigo = $("#contenedorsurtidodetalle [name=codigo]");
    var codigo = $codigo.val();
    if (codigo==="") {
        $codigo.focus();
        return;
    }

    var onAceptar = function(err) {
        $codigo.select();
        $codigo.focus();
    };
    var onFail = function(err) {
        var msg = "Error al buscar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        error(msg, onAceptar);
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
        tengoProducto(response);
        notify_info("Listo.");
    };
    notify_secondary("Buscando Producto ...");
    registro("mx.com.quezada.web.dao.entity.ProductoDAO", usuario.compania+"|"+codigo,
        onComplete, onError, onFail);
}

function tengoProducto(record) {
    var $contenedor = $("#contenedorsurtidodetalle [name=contenedor]");
    var contenedor = $contenedor.val();
    if (contenedor==="") {
        $contenedor.focus();
        return;
    }

    var $codigo = $("#contenedorsurtidodetalle [name=codigo]");
    $codigo.val(record.codigo);
    $codigo.attr("data-record", JSON.stringify(record));

    $("#contenedorsurtidodetalle [name=descripcion]").val(record.descripcion);

    aceptaContenedor(contenedor, $codigo, 1);
}

function cantidadVerificada() {
    var $contenedor = $("#contenedorsurtidodetalle [name=contenedor]");
    var contenedor = $contenedor.val();
    if (contenedor==="") {
        $contenedor.focus();
        return;
    }

    var $codigo = $("#contenedorsurtidodetalle [name=codigo]");

    var $grid = $("#grid_detalles");

    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        var msg = "No ha seleccionado ningun Detalle del Contenedor Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

    if (rowdata.surtidas < 15) {
        precaucion("Este detalle no acepta captura de cantidad.");
        return;
    }

    var canceled = function() {
        $codigo.val("");
        $codigo.focus();
    };
    var selected = function(response) {
        $codigo.val(rowdata.codigo);
        aceptaContenedor(contenedor, $codigo, parseFloat(response.cantidad));
    };
    seleccionaCantidad(selected, canceled);
}

function aceptaContenedor(contenedor, $codigo, cantidad) {
    var codigo = $codigo.val();

    var onAceptar = function() {
        $codigo.select();
        $codigo.focus();
    };

    // Busco el producto en la lista primero por el Conenedor
    var rowdata = buscaDetalleContenedor(contenedor, codigo);
    if (!rowdata) {
        // Busco el producto en la lista con Contenedor vacio '' y por el Codigo
        rowdata = buscaDetalleContenedor("", codigo);
        if (!rowdata) {
            var msg = "No encontre este Producto ["+codigo+"] en la lista con este Contenedor ["+contenedor+"].";

            notify_warning(msg);
            precaucion(msg, onAceptar);

            return;
        }
    }

    //
    // Valido que no me pase de las piezas Surtidas
    //
    var cantidadFinal = cantidad + rowdata.verificadas;
    //console.log("Cantidad "+cantidad+" Verificada "+rowdata.verificadas+" CantidadFinal "+cantidadFinal);

    if (cantidadFinal > rowdata.surtidas) {
        var msg = "Cantidad Verificada ["+parseInt(cantidadFinal)+"] mayor a la Surtida ["+parseInt(rowdata.surtidas)+"].";

        notify_warning(msg);
        precaucion(msg, onAceptar);

        return;
    }

    // Actualiza el Detalle de Contenedor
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
    };
    var onComplete = function(response) {
        // Actualizo cantidad verificada
        rowdata.contenedor = contenedor;
        rowdata.verificadas = cantidadFinal;

        var $grid = $("#grid_detalles");

        var commit = $grid.jqxGrid("updaterow", rowdata.fldcontenedor, rowdata);
        $grid.jqxGrid("ensurerowvisible", rowdata.boundindex);

        // Limpio el Detalle
        $("#contenedorsurtidodetalle [name=descripcion]").val("");

        $codigo.val("");
        $codigo.focus();

        //
        verificaContenedorCompleto();

        notify_info("Listo.");
    };
    var valores = {
        compania: rowdata.compania,
        flcontenedor: rowdata.flcontenedor,
        fldcontenedor: rowdata.fldcontenedor,
        contenedor: contenedor,
        verificadas: cantidadFinal
    };
    accion("mx.com.quezada.web.dao.entity.ContenedorSurtidoDetalleDAO", "verificadas", JSON.stringify(valores),
        onComplete, onError, onFail);
}

function buscaDetalleContenedor(contenedor, codigo) {
    var $grid = $("#grid_detalles");
    var rows = $grid.jqxGrid("getrows");

    var rowdata = null;
    for(var indx=0; indx<rows.length; indx++) {
        var _rowdata = $grid.jqxGrid("getrowdata", indx);

        if (_rowdata.contenedor===contenedor&&_rowdata.codigo===codigo) {
            rowdata = _rowdata;
            break;
        }
    }

    return rowdata;
}

function agregarContenedor() {
    var $grid = $("#grid_detalles");

    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        var msg = "No ha seleccionado ningun Detalle del Contenedor Surtido.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

    if (rowdata.contenedor==="") {
        precaucion("Debe de haber capturado por lo menos un Contenedor en el Detalle para agregar otro.");
        return;
    }

    var piezasPorVerificar = rowdata.surtidas - rowdata.verificadas;
    if (piezasPorVerificar===0) {
        precaucion("Este Detalle de Contenedor ya se termino de verificar.");
        return;
    }

    var aceptar = function() {
        agregarContenedorConfirmado(rowdata);
    };
    pregunta("Agregar otro contenedor para el producto <b>"+rowdata.descripcion+"</b>. &iquest;Esta seguro?", aceptar);
}

function agregarContenedorConfirmado(rowdata) {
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
    };
    var onComplete = function(response) {
        procesaContenedor("VerificaContenedorSurtido", response);
        limpiarDetalle();
        notify_info("Listo.");
    };
    var valores = {
        compania: rowdata.compania,
        flcontenedor: rowdata.flcontenedor,
        fldcontenedor: rowdata.fldcontenedor
    };
    accion("mx.com.quezada.web.dao.entity.ContenedorSurtidoDetalleDAO", "agregaContenedor", JSON.stringify(valores),
        onComplete, onError, onFail);
}

function cancelarVerificacion() {
    var $flcontenedor = $("#contenedorsurtido [name=flcontenedor]");
    if ($flcontenedor.val()==="")
        return;

    var rowdata = JSON.parse($flcontenedor.attr("data-record"));

    var aceptar = function() {
        cancelarVerificacionConfirmado(rowdata);
    };
    pregunta("&iquest;Realmente desea Cancelar LA VERIFICACION DEL Contenedor Surtido <b>["+rowdata.flcontenedor+"]</b>?<br>"
        +"<b>Tenga en cuenta que SI SE ESTA VERIFICANDO en alguna terminal, la Contenedor Surtido quedara inconsistente en la terminal.</b><br>"
        +"&iquest;Realmente esta seguro?", aceptar);
}

function cancelarVerificacionConfirmado(rowdata) {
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
        main();
        notify_info("Listo.");
    };

    mvc(data, onComplete, onFail, onError);
}

function guardarVerificacion() {
    var $flcontenedor = $("#contenedorsurtido [name=flcontenedor]");
    if ($flcontenedor.val()==="")
        return;

    var todoContenedor = estaTodoContenedor();

    if (todoContenedor)
        guardarCompleto();
    else
        guardarIncompleto();
}

function verificaContenedorCompleto() {
    var todoContenedor = estaTodoContenedor();

    if (todoContenedor)
        guardarCompleto();
}

function estaTodoContenedor() {
    var todoContenedor = true;

    var $grid = $("#grid_detalles");
    var rows = $grid.jqxGrid("getrows");

    for(var indx=0; indx<rows.length; indx++) {
        var rowdata = $grid.jqxGrid("getrowdata", indx);

        if (rowdata.verificadas < rowdata.surtidas) {
            todoContenedor = false;
            break;
        }
    }

    return todoContenedor;
}

function guardarIncompleto() {
    var aceptar = function() {
        guardarVerificacionConfirmado();
    };
    pregunta("Este Contenedor Surtido esta <span class=\"f_size_large\"><b>INCOMPLETO</b></span>. <b>&iquest;Realmente desea continuar?</b>", aceptar);
}

function guardarCompleto() {
    var aceptar = function() {
        guardarVerificacionConfirmado();
    };
    pregunta("El Contenedor Surtido esta completo. <b>&iquest;Desea finalizarlo?</b>", aceptar);
}

function guardarVerificacionConfirmado() {
    var $flcontenedor = $("#contenedorsurtido [name=flcontenedor]");
    var flcontenedor = $flcontenedor.val();
    if (flcontenedor==="")
        return;

    //var rowdata = JSON.parse($flcontenedor.attr("data-record"));

    var $grid = $("#grid_detalles");
    var rows = $grid.jqxGrid("getrows");

    var detalles = [];
    for(var indx=0; indx<rows.length; indx++) {
        var rowdata = $grid.jqxGrid("getrowdata", indx);

        var detalle = {
            foliocontenedor: rowdata.flcontenedor,
            linea: rowdata.fldcontenedor,
            codigo: rowdata.codigo,
            ubicacion: rowdata.ubicacion,
            contenedor: rowdata.contenedor,
            surtidas: rowdata.surtidas,
            verificadas: rowdata.verificadas
        };
        detalles.push(detalle);
    }

    var data = {
        id: "TerminaContenedorSurtido",
        compania: usuario.compania,
        usuario: usuario.usuario,
        foliocontenedor: flcontenedor,
        detalles: JSON.stringify(detalles)
    };

    var onAceptar = function(err) {
    };
    var onFail = function(err) {
        var mensaje = "Error al Terminar el Contenedor Surtido.<br><b>("+err.status+") "+err.statusText+"</b>";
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
            var params = "compania="+usuario.compania+"&flcontenedor="+flcontenedor;
            top.location = "Reporteador?reporte=ContenedorSurtidoTicket&"+params;

            main();
        };
        var msg = "<b>Contenedor Surtido Terminado Correctamente.</b>";
        mensaje(msg, aceptar);
        notify_success(msg);
    };
    notify_secondary("Terminando el Contenedor Surtido ...");
    mvc_post(data, onComplete, onFail, onError);
}

function observacionesPedido(campo) {
    var $flpedido = $("#contenedorsurtido [name=flpedido]");
    var flpedido = $flpedido.val();
    if (flpedido==="")
        return;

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
    registro("mx.com.quezada.web.dao.entity.PedidoDAO", usuario.compania+"|"+flpedido,
         onComplete, onError, onFail);
}

function observacionesContenedorSurtido(campo) {
    var $flcontenedor = $("#contenedorsurtido [name=flcontenedor]");
    var contenedorsurtido = JSON.parse($flcontenedor.attr("data-record"));

    var complete = function(response) {
        contenedorsurtido["observaciones"] = response.flobservaciones;
        $flcontenedor.attr("data-record", JSON.stringify(contenedorsurtido));
    };
    dialogoObservacionesContenedorSurtido(contenedorsurtido, campo, true, complete);
}
