var parametros = {
        datafields: [
            {name: "direccion", type: "string"},
            {name: "calle", type: "string"},
            {name: "noexterior", type: "string"},
            {name: "nointerior", type: "string"},
            {name: "colonia", type: "string"},
            {name: "dscolonia", type: "string"},
            {name: "poblacion", type: "string"},
            {name: "dspoblacion", type: "string"},
            {name: "entidadfederativa", type: "string"},
            {name: "dsentidadfederativa", type: "string"},
            {name: "pais", type: "string"},
            {name: "dspais", type: "string"},
            {name: "codigopostal", type: "string"}
        ],
        columns: [
            {text: "Calle", datafield: "calle", width: "20%", cellclassname: ""},
            {text: "Ext.", datafield: "noexterior", width: "5%", cellclassname: ""},
            {text: "Int.", datafield: "nointerior", width: "5%", cellclassname: ""},
            {text: "Colonia", datafield: "dscolonia", width: "20%", cellclassname: ""},
            {text: "Poblacion", datafield: "dspoblacion", width: "20%", cellclassname: ""},
            {text: "Estado", datafield: "dsentidadfederativa", width: "15%", cellclassname: ""},
            {text: "Pais", datafield: "dspais", width: "10%", cellclassname: ""},
            {text: "C.P.", datafield: "codigopostal", width: "5%", cellclassname: ""}
        ],
    };

var m_sourceDetail = {
        localdata: [],
        id: "l_direccion",
        datafields: parametros.datafields,
        datatype: "array"
    };

function initGridDetalle() {    
    
    var dataAdapter = new $.jqx.dataAdapter(m_sourceDetail);
    var $grid = $("#grid-direcciones");
    $grid.jqxGrid({
        width: "100%",
        height: 200,
        altrows: true,
        sortable: true,
        source: dataAdapter,
        columns: parametros.columns
    });
};

function buscaDirecciones(cliente) {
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
        //limpiaMultialmacenes();
    };
    var onComplete = function(response) {
        m_sourceDetail.localdata = response;

        var $grid = $("#grid-direcciones");
        $grid.jqxGrid("updatebounddata", "cells");
        $grid.jqxGrid("clearselection");


        notify_info("Listo.");
    };
    notify_info("Buscando los registros ...");
        
    var where = "cd.compania = '"+$("#datos [name=compania]").val()+"' AND cd.cliente = '"+cliente+"'";

    coleccion("mx.com.quezada.web.collection.ClienteDireccionesCollection", where,
        onComplete, onError, onFail);
};

function limpiaDirecciones() {
    var $direccion = $("#datos [name=direccion]");
    var $descripcion_direccion = $("#datos [name=descripcion_direccion]");
    $direccion.val("");
    $descripcion_direccion.val("");
    
    m_sourceDetail.localdata = [];

    var $grid = $("#grid-direcciones");
    $grid.jqxGrid("clear");
    $grid.jqxGrid("clearselection");
};

function initCatalogo() {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.ClienteDAO";

    catalogo.initialize = function() {
        var $compania = $("#datos [name=compania]");
        $compania.val(usuario.compania);
        var onComplete = function(response) {
            var $razonsocial = $("#datos [name=compania_razonsocial]");
            $razonsocial.val(response.razonsocial);
        };
        buscarCompania(usuario.compania, onComplete);
        
        //////////////////////////////////////////////////
        var $notify = $("#notificacion");
        
        var $direccion = $("#datos [name=direccion]");
        $direccion.attr("disabled", true);

        var $descripcion_direccion = $("#datos [name=descripcion_direccion]");
        $descripcion_direccion.attr("disabled", true);

        $("#btn-direccion").click(function() {
            _catalogo.modificaDireccion();
        });
        
        var $clavevendedor = $("#datos [name=vendedor]");
        var $nombrevendedor = $("#datos [name=nombrevendedor]");
        
        var completeV = function(record) {
            $clavevendedor.val(record.vendedor);
            $nombrevendedor.val(record.nombre);
        };
        var errorV = function(response) {
            if (response.exception.indexOf("WebException")!==-1) {
                notify_warning(response.mensaje, $notify);
            } else {
                notify_error(response.exception, $notify);
            }
        };
        autoBusquedaVendedor($clavevendedor, completeV, errorV);

        $clavevendedor.focus();
        //////////////////////////////////////////////////
        
        $("#nuevo-span").click(function() {
            _catalogo.nuevoRegistro();
        });

        var $cliente = $("#datos [name=cliente]");
        $cliente.keypress(function(e) {
            if (e.keyCode===13) {
                _catalogo.buscarRegistros();
            }
        });
        $cliente.focus();
        
        initGridDetalle();
        
        notify_info("Listo.");
    };
    
    catalogo.nuevoRegistroValores = function() {
        var $compania = $("#datos [name=compania]");
        var compania = $compania.val();
        if (compania==="") {
            $compania.focus();
            return;
        }

        var valores = {
            compania: compania
        };
        return JSON.stringify(valores);
    };

    catalogo.nuevoRegistroOnComplete = function(response) {
        var $idcliente = $("#datos [name=idcliente]");
        var $cliente = $("#datos [name=cliente]");
        $idcliente.val(response.idcliente);
        $cliente.val(response.cliente);
        
        deshabilitaCliente();

        notify_info("Listo.");
    };

    catalogo.buscarRegistrosValores = function() {
        var $cliente = $("#datos [name=cliente]");
        var cliente = $cliente.val();
        
        deshabilitaCliente();

        return usuario.compania+"|"+cliente;
    };
    
    catalogo.buscarRegistrosOnComplete = function(response) {
        pasaValoresForma("#datos", response);
        notify_info("Listo.");
        
        ///////////////////////////////////////////////////////////
        var $clavevendedor = $("#datos [name=vendedor]");
        var $nombrevendedor = $("#datos [name=nombrevendedor]");
        busquedaReferencias("VendedorDAO", $clavevendedor, $nombrevendedor);
        ///////////////////////////////////////////////////////////
        
        buscaDirecciones($("#datos [name=cliente]").val());
        
        var $direccion = $("#datos [name=direccion]");
        $direccion = response.direccion;
        
        _catalogo.buscarDireccion();
        
        deshabilitaCliente();
        
        notify_info("Listo.");
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        var $cliente = $("#datos [name=cliente]");
        
        deshabilitaCliente();

        busquedaClientes(usuario.compania, $cliente.val(), complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $cliente = $("#datos [name=cliente]");
        $cliente.select();
        $cliente.focus();
        
        deshabilitaCliente();
    };

    catalogo.guardarRegistroOnComplete = function(response) {
        notify_success("Registro guardado correctamente.");
    };

    catalogo.borrarRegistroConfirmadoOnComplete = function(response) {
        notify_success("Registro borrado correctamente.");

        _catalogo.limpiarRegistro();
    };

    catalogo.limpiarRegistroInit = function() {
        var $cliente = $("#datos [name=cliente]");
        $cliente.val("");
        $cliente.focus();
        
        var $direccion = $("#datos [name=direccion]");
        $direccion.val("");
        
        habilitaCliente();
        
        limpiaDirecciones();
    };
    
    var direccion = new direccionfiscalABC();
    catalogo.modificaDireccion = direccion.modificaDireccion;
    catalogo.buscarDireccion = direccion.buscarDireccion;
    catalogo.buscarColonia = direccion.buscarColonia;
    catalogo.pasaValoresDireccion = direccion.pasaValoresDireccion;

    catalogo.initCaptura();

    _catalogo = catalogo;
}

function busquedaReferencias(entity, $clave, $claveDescripcion){
    var onAceptar = function(err) {
        $clave.select();
        $clave.focus();
    };
    
    var $notify = $("#notificacion");
    
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            notify_warning(response.mensaje, $notify);
        } else {
            notify_error(response.exception, $notify);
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
    
    var onCompleteII = function(response) {
        //ondata(response);
        if(entity == "VendedorDAO"){
            $clave.val(response[0].vendedor);
            $claveDescripcion.val(response[0].nombre);
        }
    };
    var where = "", orden = "";        
    if(entity == "VendedorDAO"){
        where = "compania = '"+usuario.compania+"' AND vendedor = '"+$clave.val()+"'";
        orden = "vendedor"
    }
    
    lista("mx.com.quezada.web.dao.entity."+entity, where, orden,
        onCompleteII, onErrorII, onFailII);
};

function deshabilitaCliente(){
    $("#datos [name=cliente]").attr("disabled", true);
}

function habilitaCliente(){
    $("#datos [name=cliente]").attr("disabled", false);
}

function generarReporteCXC(){
    var $cliente = $("#datos [name=cliente]");
    var cliente = $cliente.val();
    
    var parametros = getValoresForma("#datos");;
    parametros["compania"] = usuario.compania;
    parametros["usuario"] = usuario.usuario;
    parametros["cliente"] = cliente;
    
    var reporte = "CuentasporCobrar";

    notify_secondary("Generando Reporte ...");

    var complete = function() {
        notify_success("Reporte Generado.");
    };
    download("ExportadorExcel?export="+reporte+getValoresParametros(parametros), complete);
}