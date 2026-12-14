
function initReporte() {
    notify_info("Listo.");
    
    var $notify = $("#notificacion");
    var $clavelinea = $("input[name=clavelinea]");
    var $nombrelinea = $("input[name=nombrelinea]");

    var completeL = function(record) {
        $clavelinea.val(record.linea);
        $nombrelinea.val(record.descripcion);
    };
    var errorL = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            notify_warning(response.mensaje, $notify);
        } else {
            notify_error(response.exception, $notify);
        }
    };
    autoBusquedaLinea($clavelinea, completeL, errorL);

    $clavelinea.focus();
    
    /////////////////////////////////////////////////////////////////////

    var $codigo = $("input[name=codigo]");

    var complete = function(record) {
        $("input[name=codigo]").val(record.codigo);
        $("input[name=descripcioncorta]").val(record.descripcion);
    };
    
    autoBusquedaCodigo($codigo, complete);
    $codigo.focus();    

    notify_info("Listo.");
}

function imprimir() {
        
    var clavelinea = $("input[name=clavelinea]").val();
    var codigo = $("input[name=codigo]").val();
    var descripcion = $("input[name=descripcioncorta]").val();
    
    var pclavelinea = (clavelinea === undefined || clavelinea === "" ? "%%": clavelinea);
    var pcodigo = (codigo === undefined || codigo === ""  ? "%%": codigo);
    var pdescripcion = (descripcion === undefined || descripcion === ""  ? "%%": descripcion);

    
    var onAceptar = function(err) {
       
    };
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            notify_warning(response.mensaje);
        } else {
            notify_error(response.exception);
        }
    };
    var onFailII = function(err) {
        error("Error al obtener la lista de registros.<br><br><b>("+
            err.status+") "+err.statusText+"</b>");
    };
    var onErrorII = function(response) {
        if (onError) {
            onError(response);
        } else {
            if (response.exception.indexOf("WebException")!==-1) {
                precaucion(response.mensaje, onAceptar);
                notify_warning(response.mensaje);
            } else {
                error(response.exception, onAceptar);
                notify_error(response.exception);
            }
        }
    };
    var onCompleteIII = function(response) {
        notify_success("Registro impreso correctamente.");
    };

    var data = {
        id: "ReimprimePaquete",
        clavelinea: pclavelinea,
        codigo: pcodigo,
        descripcion: pdescripcion,
        compania:usuario.compania,
        origen:"3"
    };
    mvc(data, onCompleteIII, onFailII, onErrorII);
    
}

function verDatos() {
    
    var parametros;

    parametros = {
        coleccion: "mx.com.quezada.web.collection.EtiquetasCollection",
        where: getWhereEtiquetas(),
        height: 370,
        title: "Pedidos backorder",
        
        datafields: [
            {name: "codigo", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "precio", type: "number"},
            {name: "clavelinea", type: "string"},
            {name: "rfid", type: "string"},
            {name: "idpaquete", type: "number"},
            {name: "existencia", type: "number"}
        ],
        columns: [
            {text: "Codigo", datafield: "codigo", width: "10%"},
            {text: "Descripcion", datafield: "descripcion", width: "30%"},
            {text: "Precio", datafield: "precio", width: "10%", cellsalign: "right"},
            {text: "Familia", datafield: "clavelinea", width: "15%"},
            {text: "IdPaquete", datafield: "idpaquete", width: "10%"},
            {text: "Existencia", datafield: "existencia", width: "10%", cellsalign: "right"}
        ]
    };
    
    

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

function generarPaquetes(){
    var clavelinea = $("input[name=clavelinea]").val();
    var codigo = $("input[name=codigo]").val();
    var descripcion = $("input[name=descripcioncorta]").val();
    
    var pclavelinea = (clavelinea === undefined || clavelinea === "" ? "%%": clavelinea);
    var pcodigo = (codigo === undefined || codigo === ""  ? "%%": codigo);
    var pdescripcion = (descripcion === undefined || descripcion === ""  ? "%%": descripcion);

    
    var onAceptar = function(err) {
       
    };
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            notify_warning(response.mensaje);
        } else {
            notify_error(response.exception);
        }
    };
    var onFailII = function(err) {
        error("Error al obtener la lista de registros.<br><br><b>("+
            err.status+") "+err.statusText+"</b>");
    };
    var onErrorII = function(response) {
        if (onError) {
            onError(response);
        } else {
            if (response.exception.indexOf("WebException")!==-1) {
                precaucion(response.mensaje, onAceptar);
                notify_warning(response.mensaje);
            } else {
                error(response.exception, onAceptar);
                notify_error(response.exception);
            }
        }
    };
    var onCompleteIII = function(response) {
        notify_success("Registro generado correctamente.");
    };

    var data = {
        id: "GeneraPaquete",
        clavelinea: pclavelinea,
        codigo: pcodigo,
        descripcion: pdescripcion,
        compania:usuario.compania
    };
    mvc(data, onCompleteIII, onFailII, onErrorII);
}

var sourceGrid;

function getWhereEtiquetas() {
    var parametros = {};
    
    var clavelinea = $("input[name=clavelinea]").val();
    var codigo = $("input[name=codigo]").val();
    var descripcion = $("input[name=descripcioncorta]").val();
    
    parametros["clavelinea"] = (clavelinea === undefined || clavelinea === "" ? "%%": clavelinea);
    parametros["codigo"] = (codigo === undefined || codigo === ""  ? "%%": codigo);
    parametros["descripcion"] = (descripcion === undefined || descripcion === ""  ? "%%": descripcion);
    
    var wherePedidos = "";
    wherePedidos += "AND p.codigo like '"+parametros.codigo+"' " + " AND p.clavelinea like '"+parametros.clavelinea+"' "
    + " AND p.descripcion like '"+parametros.descripcion+"' AND p.existencia > 0 ";
    
    return wherePedidos;
}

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