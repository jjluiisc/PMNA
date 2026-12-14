function initReporte() {
    var hoy = getISODateTime();
    hoy = hoy.substring(0,10);
    //$("#parametros [name=fechainicial]").val(hoy);
    //$("#parametros [name=fechafinal]").val(hoy);

    notify_info("Listo.");
}

function validaParametrosReporte() {
    var $form = $("#parametros");
    var pass = validaDatosForma($form);
    if (!pass)
        notify_error("Hay errores con los par&aacute;metros, favor de corregirlos.");
    return pass;
}

function getWhereReporte() {
    var parametros = getValoresForma("#parametros");
    parametros["compania"] = usuario.compania;
    parametros["usuario"] = usuario.usuario;

    var wherereporte = "";
    wherereporte += "sd.compania = '"+parametros.compania+"' ";
    if (parametros.cliente!=="")
        wherereporte += "AND sd.cliente = '"+parametros.cliente+"' ";
    if (parametros.documento!=="")
        wherereporte += "AND sd.documento = '"+parametros.documento+"' ";

    return wherereporte;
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

    if (reporte==="detallessaldo") {
        parametros = {
            coleccion: "mx.com.quezada.web.collection.SaldoDetalleCollection",
            where: getWhereReporte(),
            height: 370,
            title: "Detalle Saldo Documento",
            datafields: [
                {name: "compania", type: "string"},
                {name: "cliente", type: "string"},
                {name: "documento", type: "string"},
                {name: "saldoinicial", type: "number"},
                {name: "aplicado", type: "number"},
                {name: "saldofinal", type: "number"},
                {name: "saldocliente", type: "number"},
                {name: "motivo", type: "string"},
                {name: "usuario", type: "string"},
                {name: "fecha", type: "date"}
            ],
            columns: [
                {text: "Cliente", datafield: "cliente", width: "10%"},
                {text: "Documento", datafield: "documento", width: "10%"},
                {text: "Fecha", datafield: "fecha", width: "15%", cellsformat: "d/M/yyyy HH:mm:ss"},
                {text: "S. Inicial", datafield: "saldoinicial", width: "10%"},
                {text: "Importe", datafield: "aplicado", width: "10%"},
                {text: "S. Final", datafield: "saldofinal", width: "10%", cellsalign: "right"},
                {text: "Saldo Cliente", datafield: "saldocliente", width: "10%", cellsalign: "right"},
                {text: "Motivo", datafield: "motivo", width: "10%"},
                {text: "Usuario", datafield: "usuario", width: "10%"}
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

    var reporte = $("input[name='reporte']:checked").val();

    notify_secondary("Generando Reporte ...");

    var complete = function() {
        notify_success("Reporte Generado.");
    };
    download("ExportadorExcel?export="+reporte+getValoresParametros(parametros), complete);
}


