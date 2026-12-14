
function initCaptura() {
    notify_info("Listo.");
}

function validaSubirPedido() {
    var $form = $("#datos");
    var pass = validaDatosForma($form);
    if (!pass) {
        notify_error("Hay errores con los datos, favor de corregirlos.");
        return false;
    }

    if (!validateEmptyField($("#datos input[name=archivo]")))
        return false;

    return true;
}

function subirPedido() {
    if (!validaSubirPedido())
        return;

    var $form = $("#datos");
    $form.submit(function(e) {
        wm();

        var formURL = $form.attr("action");
        var formData = new FormData($form[0]);
        $.ajax({
            url: formURL,
            type: "post",
            data: formData,
            mimeType: "multipart/form-data",
            contentType: false,
            cache: false,
            processData: false,
            success: function(data, textStatus, jqXHR) {
                cwm();
                var response = JSON.parse(data);
                //console.log(response);
                if (response.error) {
                    error("Error al Subir el Pedido: "+response.mensaje);
                } else {
                    pasaValoresForma("#valida-datos", response);

                    var clase = response.clase;
                    if (clase==="Desconocido") {
                        notify_warning("Archivo con formato Desconocido.");
                        precaucion("<b>Archivo con formato Desconocido.</b>", aceptar);

                    } else {
                        notify_info("Carga de Pedidos Terminada Correctamente.");
                        var aceptar = function() {
                            $("#btn-subir-pedido").attr("disabled", true);

                            $("#btn-valida-pedido").removeAttr("disabled");
                        };
                        mensaje("<b>Carga de Pedidos <span class=\"f_size_large\">"+clase+"</span> Terminada Correctamente.</b>", aceptar);
                    }
                }
            },
            error: function(jqXHR, textStatus, errorThrown) {
                cwm();
                var descripcion = textStatus+" "+JSON.stringify(errorThrown);
                error(descripcion);
            }
        });
        e.preventDefault();
        $form.unbind();
    });
    $form.submit();
    return true;
}

function validaSubePedidos() {
    var $btn = $("#btn-valida-pedido");

    var data = getValoresForma("#valida-datos");

    data["id"] = "ValidaSubePedido";
    data["compania"] = usuario.compania;
    data["usuario"] = usuario.usuario;

    var onAceptar = function(err) {
        $btn.focus();
    };
    var onFail = function(err) {
        var mensaje = "Error al Validar el Pedido.<br><b>("+err.status+") "+err.statusText+"</b>";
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
        notify_info("Validaci&oacute;n de Pedido Terminada Correctamente.");
        var aceptar = function() {
            $btn.attr("disabled", true);

            totales(response);
        };
        mensaje("<b>Validaci&oacute;n de Pedido Terminada Correctamente.</b>", aceptar);
    };
    notify_secondary("Validando el Pedido ...");
    mvc(data, onComplete, onFail, onError);
}

var hayInconsistencias;

function totales(response) {
    totalesPrePedidos(response);
    totalesInconsistencias(response);

    hayInconsistencias = false;
    for(var i=0; i<response.inconsistencias.length; i++) {
        if (response.inconsistencias[i].tipo==="InconsistenciaTipoCliente") {
            hayInconsistencias = true;
        }
        if (response.inconsistencias[i].tipo==="InconsistenciaTipoSKU") {
            hayInconsistencias = true;
            break;
        }
    }

    $("#btn-genera-pedidos").removeAttr("disabled");
}

function totalesPrePedidos(response) {
    var source = {
        localdata: response.pedidos,
        datafields: [
            {name: "compania", type: "string"},
            {name: "flprepedido", type: "int"},
            {name: "flsubepedido", type: "int"},
            {name: "status", type: "string"},
            {name: "fecha", type: "string"},
            {name: "tiempo", type: "number"},
            {name: "clase", type: "string"},
            {name: "cliente", type: "string"},
            {name: "nombrecliente", type: "string"},
            {name: "referencia", type: "string"},
            {name: "prcomision", type: "number"},
            {name: "piezas", type: "number"}
        ],
        datatype: "array"
    };
    var dataAdapter = new $.jqx.dataAdapter(source);
    var $grid = $("<div id=\"grid_pre_pedidos\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "200px",
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Cliente", datafield: "cliente", width: "20%"},
            {text: "Nombre", datafield: "nombrecliente", width: "40%"},
            {text: "Referencia", datafield: "referencia", width: "20%"},
            {text: "Piezas", datafield: "piezas", cellsalign: "right", cellsformat: "f0", width: "20%"}
        ]
    });
    $grid.on("rowselect", function (event) {
        var selectedrowindex = event.args.rowindex;
        if (selectedrowindex===-1)
            return;

        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
            //console.log(rowdata);
            pasaValoresForma("#pedido-datos", rowdata);
        }
    });

    $("#pre-pedidos").append($grid);
}

function totalesInconsistencias(response) {
    var source = {
        localdata: response.inconsistencias,
        datafields: [
            {name: "inconsistencia", type: "string"}
        ],
        datatype: "array"
    };
    var dataAdapter = new $.jqx.dataAdapter(source);
    var $grid = $("<div id=\"grid_inconsistencias\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "400px",
        altrows: true,
        sortable: true,
        source: dataAdapter,
        columns: [
            {text: "Inconsistencia", datafield: "inconsistencia", width: "100%"}
        ]
    });

    $("#pre-pedidos").append($grid);
}

function generaPedidos() {
    if (hayInconsistencias) {
        var msg = "Hay Inconsistencias, no puede Generar los Pedidos.";
        notify_warning(msg);
        precaucion(msg);
        return;
    }

    var onAceptar = function() {
        generaPedidosConfirmado();
    };
    pregunta("&iquest;Esta seguro de <b>SUBIR ESTOS PEDIDOS</b>?", onAceptar);
}

function generaPedidosConfirmado() {
    var $btn = $("#btn-genera-pedidos");
    $btn.attr("disabled", true);

    var data = getValoresForma("#valida-datos");

    data["id"] = "GeneraSubePedido";
    data["compania"] = usuario.compania;
    data["usuario"] = usuario.usuario;

    var onAceptar = function(err) {
        $btn.removeAttr("disabled");
        $btn.focus();
    };
    var onFail = function(err) {
        var mensaje = "Error al Generar los Pedidos.<br><b>("+err.status+") "+err.statusText+"</b>";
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
        notify_info("Generaci&oacute;n de Pedidos Terminada Correctamente.");
        var aceptar = function() {
            $btn.attr("disabled", true);

            muestraPedidos(response);
        };
        mensaje("<b>Generaci&oacute;n de Pedidos Terminada Correctamente.</b>", aceptar);
    };
    notify_secondary("Generando Pedidos ...");
    mvc(data, onComplete, onFail, onError);
}

function muestraPedidos(response) {
    totalesPedidos(response);

    $("#btn-envia-pedidos").removeAttr("disabled");
}

var selectedRows;
var sourceGrid;

function totalesPedidos(response) {
    sourceGrid = {
        localdata: response,
        datafields: [
            {name: "compania", type: "string"},
            {name: "flpedido", type: "number"},
            {name: "cliente", type: "string"},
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
        var validacion = sourceGrid.localdata[row].validacion;
        if (validacion==="DP") {
            var selected = selectedRows.get(row);
            return typeof selected==="undefined" ?
                "row-green" : selected ? "row-dark-green" : "row-green";
        }
        else if (validacion==="DC") {
            var selected = selectedRows.get(row);
            return typeof selected==="undefined" ?
                "row-yellow" : selected ? "row-dark-yellow" : "row-yellow";
        }
        else if (validacion==="VA") {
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
        source: dataAdapter,
        columns: [
            {text: "Compania", datafield: "compania", width: "10%", cellclassname: cellclass},
            {text: "Pedido", datafield: "flpedido", width: "10%", cellclassname: cellclass},
            {text: "Estado", datafield: "status", width: "5%", cellclassname: cellclass},
            {text: "Cliente", datafield: "cliente", width: "10%", cellclassname: cellclass},
            {text: "Fecha", datafield: "fecreacion", width: "20%", cellclassname: cellclass},
            {text: "Referencia", datafield: "referencia", width: "10%", cellclassname: cellclass},
            {text: "Val.", datafield: "validacion", width: "5%", cellclassname: cellclass},
            {text: "Documento", datafield: "documento", width: "10%", cellclassname: cellclass},
            {text: "Cantidad", datafield: "cantidad", width: "10%", cellsformat: "f2", cellsalign: "right", cellclassname: cellclass},
            {text: "Total", datafield: "total", width: "10%", cellsformat: "c2", cellsalign: "right", cellclassname: cellclass}
        ]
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