var parametros = {
        datafields: [
            {name: "compania", type: "string"},
            {name: "codigo", type: "string"},
            {name: "idpaquete", type: "number"},
            {name: "movimiento", type: "string"},
            {name: "referencia", type: "string"},
            {name: "femovimiento", type: "string"}
        ],
        columns: [
            {text: "Codigo", datafield: "codigo", width: "20%"},
            {text: "Movimiento", datafield: "movimiento", width: "20%"},
            {text: "Folio", datafield: "referencia", width: "10%"},
            {text: "Fecha", datafield: "femovimiento", width: "20%"}
        ]
    };

var m_sourceDetail = {
        localdata: [],
        id: "codigo",
        datafields: parametros.datafields,
        datatype: "array"
    };

function initGridDetalle() {    
    
    var dataAdapter = new $.jqx.dataAdapter(m_sourceDetail);
    var $grid = $("#grid-kardex");
    $grid.jqxGrid({
        width: "100%",
        height: 200,
        altrows: true,
        sortable: true,
        source: dataAdapter,
        columns: parametros.columns
    });
};

function buscaMovimientos(id) {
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
        limpiaMovimientos();
    };
    var onComplete = function(response) {
        m_sourceDetail.localdata = response;

        var $grid = $("#grid-kardex");
        $grid.jqxGrid("updatebounddata", "cells");
        $grid.jqxGrid("clearselection");

        notify_info("Listo.");
    };
    notify_info("Buscando los registros ...");
    lista("mx.com.quezada.web.dao.entity.PaqueteKardexDAO", "compania = '"+usuario.compania+"' "
        +" AND idpaquete LIKE '%"+id+"%'", "femovimiento DESC",
        onComplete, onError, onFail);
};

function limpiaMovimientos() {
    m_sourceDetail.localdata = [];

    var $grid = $("#grid-kardex");
    $grid.jqxGrid("clear");
    $grid.jqxGrid("clearselection");
};


function initCatalogo() {
    var _catalogo;
    var catalogo = new catalogoABC();
    catalogo.registroCatalogo = "mx.com.quezada.web.dao.entity.PaqueteDAO";

    catalogo.initialize = function() {
        var $compania = $("#datos [name=compania]");
        $compania.val(usuario.compania);
        $compania.attr("disabled", true);
        
        var $notify = $("#notificacion");

        ////////////////////////////////////////////////////////////////////////

        notify_info("Listo.");
    };

    catalogo.buscarRegistrosValores = function() {
        var $idpaquete = $("#datos [name=idpaquete]");
        var idpaquete = $idpaquete.val();
        if (idpaquete==="") {
            $idpaquete.focus();
            return;
        }

        return idpaquete+"|";
    };
    
    catalogo.buscarRegistrosOnComplete = function(response) {
        pasaValoresForma("#datos", response);
        notify_info("Listo.");
        
    };

    catalogo.buscarRegistrosBusqueda = function(complete, error) {
        buscarPaquete(complete, error);
    };

    catalogo.buscarRegistrosOnAceptar = function() {
        var $idpaquete = $("#datos [name=idpaquete]");
        $idpaquete.select();
        $idpaquete.focus();
    };

    catalogo.buscarRegistrosOnComplete = function(response) {
        pasaValoresForma("#datos", response);
        notify_info("Listo.");
    };

    catalogo.getValoresRegistro = function() {
        var valores = getValoresForma("#datos");
        return JSON.stringify(valores);
    };

    catalogo.guardarRegistroOnComplete = function(response) {
        notify_success("Registro guardado correctamente.");
    };

    catalogo.borrarRegistroConfirmadoOnComplete = function(response) {
        notify_success("Registro borrado correctamente.");

        _catalogo.limpiarRegistro();
        limpiaMovimientos();
    };

    catalogo.limpiarRegistroInit = function() {
        var $idpaquete = $("#datos [name=idpaquete]");
        limpiaMovimientos();
        $idpaquete.focus();
    };

    catalogo.reportesRegistro = function() {
        /*var opciones = [
            {nombre: "Cat&aacute;logo de Productos", funcion: "ejecutaReporte('Productos','compania="+usuario.compania+"'); return false;"},
            {nombre: "Cat&aacute;logo de Productos con Existencia", funcion: "ejecutaReporte('Productos','compania="+usuario.compania+"&soloexistencia=true'); return false;"},
            {nombre: "Valuaci&oacute;n de Inventario", funcion: "ejecutaReporte('ValuacionInventario','compania="+usuario.compania+"'); return false;"},
            {nombre: "Movimientos de Inventario", funcion: "ejecutaReporte('MovimientosInventario','compania="+usuario.compania+"'); return false;"},
            {nombre: "Kardex", funcion: "ejecutaReporte('Kardex','compania="+usuario.compania+"'); return false;"},
            {nombre: "Cuenta por Cobrar", funcion: "ejecutaReporte('CuentaPorCobrar','compania="+usuario.compania+"'); return false;"},
            {nombre: "Cuenta por Pagar", funcion: "ejecutaReporte('CuentaPorPagar','compania="+usuario.compania+"'); return false;"}
        ];
        abreOpciones("Reportes de Compa&ntilde;ia", opciones);*/

        /*
        var onComplete = function() {
            var onCompleteII = function() {
                initReportes();
            };
            loadScript("js/view/catalogos/companias-reportes.js", onCompleteII);
        };
        loadMainPage("view/catalogos/companias-reportes.html", onComplete);
        */
       
        var idpaquete = $("#datos [name=idpaquete]").val();
        var compania = $("#datos [name=compania]").val();
        
        if(idpaquete != null && idpaquete != undefined && idpaquete != ""){
            
            var onAceptar = function(err) {
                var $idpaquete = $("#datos [name=idpaquete]");
                $idpaquete.select();
                $idpaquete.focus();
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
                idpaquete: idpaquete,
                compania:compania,
                origen:'paquete'
            };
            mvc(data, onCompleteIII, onFailII, onErrorII);
        }
       
    };
    

    catalogo.initCaptura();

    _catalogo = catalogo;

    var onComplete = function(response) {
        _catalogo.buscarRegistrosOnComplete(response);
    };
    
    var $idpaquete = $("#datos [name=idpaquete]");
    $idpaquete.keypress(function(e) {
        if (e.keyCode===13) {
            _catalogo.buscarRegistros();
            if($("#datos [name=idpaquete]").val() != "" && $("#datos [name=idpaquete]").val() != undefined)
            {
                buscaMovimientos($("#datos [name=idpaquete]").val());
            }
        }
    });
    
    initGridDetalle();
    //buscarPaquete($("#datos [name=idpaquete]").val(), onComplete);
}