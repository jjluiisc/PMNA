
function initReporte() {
    var hoy = getISODateTime();
    hoy = hoy.substring(0,10);
    //$("#parametros [name=fechainicial]").val(hoy);
    //$("#parametros [name=fechafinal]").val(hoy);
    
    $('input[type=radio][name=reporte]').change(function() {
        if (this.value == 'PedidosPorStatus' || this.value == 'PedidosPorFechas'  || this.value == 'PedidosDetalle' ) {
            verContenedorPedios();
        }
        else if (this.value == 'Existencias') {
            verContenedorExistencias();
        }
    });

    notify_info("Listo.");
}

function validaParametrosReporte() {
    var $form = $("#parametros");
    var pass = validaDatosForma($form);
    if (!pass)
        notify_error("Hay errores con los par&aacute;metros, favor de corregirlos.");
    return pass;
}

function getWherePedidos() {
    var parametros = getValoresForma("#parametros");
    parametros["compania"] = usuario.compania;
    parametros["usuario"] = usuario.usuario;

    var reporte = $("input[name='reporte']:checked").val();
    var condicionReporte = "", condicionVendedor="";
    if(reporte=="PedidosDetalle"){
        condicionReporte = "AND p.status = 'FA' ";
        if(usuario.vendedor != "" && usuario.vendedor != "undefined"){
            condicionVendedor = "AND p.vendedor = '"+usuario.vendedor+"' ";
        }
    }

    var wherePedidos = "";
    wherePedidos += "p.compania = '"+parametros.compania+"' "+condicionReporte + condicionVendedor;
    if (parametros.fechainicial!=="")
        wherePedidos += "AND p.fecreacion >= '"+parametros.fechainicial+"' ";
    if (parametros.fechafinal!=="")
        wherePedidos += "AND p.fecreacion <= '"+parametros.fechafinal+" 23:59:59' ";
    if (parametros.flpedido!=="")
        wherePedidos += "AND p.flpedido = '"+parametros.flpedido+"' ";
    if (parametros.vendedor!=="")
        wherePedidos += "AND p.vendedor LIKE '%"+parametros.vendedor+"%' ";
    if (parametros.cliente!=="")
        wherePedidos += "AND p.cliente LIKE '%"+parametros.cliente+"%' ";
    if (parametros.documentoPedido!=="")
        wherePedidos += "AND p.documento LIKE '%"+parametros.documentoPedido+"%' ";

    if(reporte=="Existencias"){
       wherePedidos = " P.compania = '"+parametros.compania+"' ";
       if (parametros.codigo!=="")
        wherePedidos += "AND P.codigo LIKE '%"+parametros.codigo+"%' ";
       if (parametros.clave!=="")
        wherePedidos += "AND CA.clave LIKE '%"+parametros.clave+"%' ";
       if (parametros.descipcion!=="")
        wherePedidos += "AND P.descripcion LIKE '%"+parametros.descripcion+"%' ";
    }
    return wherePedidos;
}

function verContenedorPedios() {
    $("#divContenedorExistencias").hide();
    $("#divContenedorPedidos").show();
    $("input[name='codigo']").val("");
    $("input[name='clave']").val("");
    $("input[name='descripcion']").val("");
}

function verContenedorExistencias() {
    $("#divContenedorExistencias").show();
    $("#divContenedorPedidos").hide();
    $("input[name='codigo']").val("");
    $("input[name='clave']").val("");
    $("input[name='descripcion']").val("");
}

function verDatos() {
    if (!validaParametrosReporte())
        return;

    var reporte = $("input[name='reporte']:checked").val();

    var fechacellclass = function (row, columnfield, value) {
        var valuecell = sourceGrid.localdata[row][columnfield];
        if (valuecell)
            return "row-green";
        return "row-red";
    };

    var parametros;

    if (reporte==="PedidosDetalle") {
        parametros = {
            coleccion: "mx.com.quezada.web.collection.PedidosDetalleCollection",
            where: getWherePedidos(),
            height: 370,
            title: "Pedidos backorder",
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
                {name: "fecreacion", type: "date"},
                {name: "status", type: "string"},
                {name: "femodificacion", type: "date"},
                {name: "usuario", type: "string"},
                {name: "referencia", type: "string"},
                {name: "validacion", type: "string"},
                {name: "documento", type: "string"},
                {name: "observaciones", type: "string"},
                {name: "observacionesprecios", type: "string"},
                {name: "observacionescredito", type: "string"},
                {name: "documento", type: "string"},
                {name: "prcomision", type: "number"},
                {name: "direccion", type: "string"},
                {name: "enlazado", type: "string"},
                {name: "codigo", type: "string"},
                {name: "clave", type: "string"},
                {name: "descripcion", type: "string"},
                {name: "costo", type: "number"},
                {name: "cantidad", type: "number"},
                {name: "surtidas", type: "number"},
                {name: "precio", type: "number"},
                {name: "importe", type: "number"},
                {name: "prdescuento", type: "number"},
                {name: "descuento", type: "number"},
                {name: "prieps", type: "number"},
                {name: "ieps", type: "number"},
                {name: "priva", type: "number"},
                {name: "iva", type: "number"},
                {name: "total", type: "number"},
                {name: "existencia", type: "number"},
                {name: "documentoPedido", type: "string"},
                {name: "documentoFactura", type: "string"}
            ],
            columns: [
                {text: "Pedido", datafield: "flpedido", width: "10%"},
                {text: "Estado", datafield: "status", width: "5%"},
                {text: "Fecha", datafield: "fecreacion", width: "15%", cellsformat: "d/M/yyyy HH:mm:ss"},
                {text: "Vendedor", datafield: "vendedor", width: "10%"},
                {text: "Nombre", datafield: "nombrevendedor", width: "30%"},
                {text: "Cliente", datafield: "cliente", width: "10%"},
                {text: "Nombre", datafield: "nombrecliente", width: "30%"},
                {text: "Codigo", datafield: "codigo", width: "10%"},
                {text: "Descripcion", datafield: "descripcion", width: "30%"},
                {text: "Cantidad", datafield: "cantidad", width: "10%", cellsalign: "right"},
                {text: "Surtidas", datafield: "surtidas", width: "10%", cellsalign: "right"},
                {text: "No Surtidas", datafield: "nosurtidas", width: "10%", cellsalign: "right", cellsrenderer:
                    function (row, columnname, value, defaulthtml, columnproperties, rowdata) {
                        var value = rowdata.cantidad - rowdata.surtidas;
                        return "<div style=\"margin:4px; margin-top:8px; text-align:"+columnproperties.cellsalign+";\">"+value+"</div>";
                    }},
                {text: "Precio", datafield: "precio", width: "10%", cellsalign: "right", cellsformat: "c2"},
                {text: "Total", datafield: "total", width: "10%", cellsalign: "right", cellsformat: "c2"},
                {text: "Existencia", datafield: "existencia", width: "10%", cellsalign: "right"},
                {text: "Documento SAE", datafield: "documentoPedido", width: "10%"}
            ]
        };
    }
    else if (reporte==="PedidosPorStatus") {
        parametros = {
            coleccion: "mx.com.quezada.web.collection.PedidosPorStatusCollection",
            where: getWherePedidos(),
            height: 370,
            title: "Pedidos recibidos",
            datafields: [
                {name: "fecha", type: "date"},
                {name: "total", type: "number"},
                {name: "cancelados", type: "number"},
                {name: "porsurtir", type: "number"},
                {name: "surtiendose", type: "number"},
                {name: "porverificar", type: "number"},
                {name: "verificados", type: "number"},
                {name: "facturados", type: "number"}
            ],
            columns: [
                {text: "Fecha", datafield: "fecha", width: "15%", cellsformat: "d/M/yyyy HH:mm:ss"},
                {text: "Total", datafield: "total", width: "10%", cellsalign: "right"},
                {text: "Cancelados", datafield: "cancelados", width: "10%", cellsalign: "right"},
                {text: "Por Surtir", datafield: "porsurtir", width: "10%", cellsalign: "right"},
                {text: "Surtiendose", datafield: "surtiendose", width: "10%", cellsalign: "right"},
                {text: "Por Verificar", datafield: "porverificar", width: "10%", cellsalign: "right"},
                {text: "Verificados", datafield: "verificados", width: "10%", cellsalign: "right"},
                {text: "Facturados", datafield: "facturados", width: "10%", cellsalign: "right"}
            ]
        };
    }
    else if (reporte==="PedidosPorFechas") {
        parametros = {
            coleccion: "mx.com.quezada.web.collection.PedidosPorFechasCollection",
            where: getWherePedidos(),
            height: 370,
            title: "Pedidos por status",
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
                {name: "fecreacion", type: "date"},
                {name: "status", type: "string"},
                {name: "femodificacion", type: "date"},
                {name: "usuario", type: "string"},
                {name: "referencia", type: "string"},
                {name: "validacion", type: "string"},
                {name: "documento", type: "string"},
                {name: "observaciones", type: "string"},
                {name: "observacionesprecios", type: "string"},
                {name: "observacionescredito", type: "string"},
                {name: "documento", type: "string"},
                {name: "prcomision", type: "number"},
                {name: "direccion", type: "string"},
                {name: "enlazado", type: "string"},
                {name: "fechafinalizado", type: "date"},
                {name: "fechavalidado", type: "date"},
                {name: "fechaporsurtir", type: "date"},
                {name: "fechasurtido", type: "date"},
                {name: "fechaporverificar", type: "date"},
                {name: "fechaverificado", type: "date"},
                {name: "fechafacturado", type: "date"}
            ],
            columns: [
                {text: "Pedido", datafield: "flpedido", width: "10%"},
                {text: "D.SAE", datafield: "documento", width: "10%"},
                {text: "Cliente", datafield: "nombrecliente", width: "30%"},
                {text: "Estado", datafield: "status", width: "5%"},
                {text: "Fecha", datafield: "fecreacion", width: "15%", cellsformat: "d/M/yyyy HH:mm:ss", cellclassname: fechacellclass},
                {text: "Fecha Finalizado", datafield: "fechafinalizado", width: "15%", cellsformat: "d/M/yyyy HH:mm:ss", cellclassname: fechacellclass},
                {text: "Fecha Validado", datafield: "fechavalidado", width: "15%", cellsformat: "d/M/yyyy HH:mm:ss", cellclassname: fechacellclass},
                {text: "Fecha por Surtir", datafield: "fechaporsurtir", width: "15%", cellsformat: "d/M/yyyy HH:mm:ss", cellclassname: fechacellclass},
                {text: "Fecha Surtido", datafield: "fechasurtido", width: "15%", cellsformat: "d/M/yyyy HH:mm:ss", cellclassname: fechacellclass},
                {text: "Fecha por Verificar", datafield: "fechaporverificar", width: "15%", cellsformat: "d/M/yyyy HH:mm:ss", cellclassname: fechacellclass},
                {text: "Fecha Verificado", datafield: "fechaverificado", width: "15%", cellsformat: "d/M/yyyy HH:mm:ss", cellclassname: fechacellclass},
                {text: "Fecha Factura", datafield: "fechafacturado", width: "15%", cellsformat: "d/M/yyyy HH:mm:ss", cellclassname: fechacellclass}
            ]
        };
    }
    else if (reporte==="Existencias") {
        parametros = {
            coleccion: "mx.com.quezada.web.collection.ExistenciasCollection",
            where: getWherePedidos(),
            height: 370,
            title: "Existencias",
            datafields: [
                {name: "compania", type: "string"},
                {name: "codigo", type: "string"},
                {name: "clave", type: "string"},
                {name: "descripcion", type: "string"},
                {name: "fisica", type: "number"},
                {name: "reservada", type: "number"},
                {name: "disponible", type: "number"}
            ],
            columns: [
                {text: "Codigo", datafield: "codigo", width: "15%"},
                {text: "Clave", datafield: "clave", width: "15%"},
                {text: "Descripcion", datafield: "descripcion", width: "40%"},
                {text: "Fisica", datafield: "fisica", width: "10%", cellsalign: "right"},
                {text: "Reservada", datafield: "reservada", width: "10%", cellsalign: "right"},
                {text: "Disponible", datafield: "disponible", width: "10%", cellsalign: "right"}
            ]
        };
    }

    var onFail = function(err) {
        var mensaje = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
    };
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            notify_warning(response.mensaje);
        } else {
            notify_error(response.exception);
        }
    };
    var onComplete = function(response) {
        dibujaTablaDatos(parametros, response);
        notify_info("Listo.");
    };
    coleccion(parametros.coleccion, parametros.where, onComplete, onError, onFail);
}

var sourceGrid;

function dibujaTablaDatos(parametros, response) {
    sourceGrid = {
        localdata: response,
        datafields: parametros.datafields,
        datatype: "array"
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
    var $grid = $("<div id=\"grid_datos\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: parametros.height,
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: parametros.columns
    });

    var $datos = $("#datos");
    $datos.empty();
    $datos.append($grid);
}

function generarReporte() {
    if (!validaParametrosReporte())
        return;

    var parametros = getValoresForma("#parametros");
    parametros["compania"] = usuario.compania;
    parametros["usuario"] = usuario.usuario;
    parametros["vendedorUsuario"] = usuario.vendedor;

    var reporte = $("input[name='reporte']:checked").val();

    notify_secondary("Generando Reporte ...");

    var complete = function() {
        notify_success("Reporte Generado.");
    };
    download("ExportadorExcel?export="+reporte+getValoresParametros(parametros), complete);
}